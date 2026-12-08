"""Home Construction & Interior Design Platform - Roomwright Frontend.
Connected to the Spring Boot + MySQL REST backend."""
import json
import os
import urllib.error
import urllib.parse
import urllib.request
from functools import wraps
from flask import Flask, render_template, request, redirect, url_for, session, jsonify, flash, abort
import fallback_store
import gemini_helper
import image_config

app = Flask(__name__)
app.secret_key = os.environ.get("SECRET_KEY", "dev-change-me")
BACKEND_URL = os.environ.get("BACKEND_URL", "").rstrip("/")
if not BACKEND_URL and not os.environ.get("VERCEL"):
    BACKEND_URL = "http://localhost:8080"

ROOMS = ["Living room", "Bedroom", "Kitchen", "Bathroom"]
STYLES = ["Modern", "Minimal", "Luxury", "Boho", "Classic"]


def api_request(method, path, payload=None):
    """Calls Spring Boot REST API when configured/reachable, or falls back to standalone store on Vercel."""
    if not BACKEND_URL:
        return fallback_store.handle(method, path, payload)
    url = f"{BACKEND_URL}{path}"
    data = json.dumps(payload).encode("utf-8") if payload is not None else None
    headers = {"Content-Type": "application/json"} if payload is not None else {}
    req = urllib.request.Request(url, data=data, headers=headers, method=method)
    try:
        with urllib.request.urlopen(req, timeout=10) as resp:
            return resp.status, json.loads(resp.read().decode("utf-8"))
    except urllib.error.HTTPError as e:
        body = e.read().decode("utf-8")
        try:
            parsed = json.loads(body)
        except Exception:
            parsed = {"message": body or "Request failed"}
        return e.code, parsed
    except (urllib.error.URLError, TimeoutError):
        return fallback_store.handle(method, path, payload)


def login_required(f):
    @wraps(f)
    def w(*a, **k):
        if "uid" not in session:
            if request.path.startswith("/api/"):
                return jsonify(error="login"), 401
            return redirect(url_for("login", next=request.path))
        return f(*a, **k)
    return w


def user_marks():
    if "uid" not in session:
        return {"save": set(), "like": set()}
    status, data = api_request("GET", f"/api/users/{session['uid']}/marks")
    if status == 200 and isinstance(data, dict):
        return {
            "save": set(data.get("save", [])) | set(session.get("marks_save", [])),
            "like": set(data.get("like", [])) | set(session.get("marks_like", []))
        }
    return {
        "save": set(session.get("marks_save", [])),
        "like": set(session.get("marks_like", []))
    }


@app.context_processor
def inject():
    return dict(
        user_name=session.get("uname"),
        rooms=ROOMS,
        styles=STYLES,
        marks=user_marks(),
        room_image=image_config.get_room_image
    )


@app.route("/")
def home():
    status, items = api_request("GET", "/api/combinations")
    if status != 200 or not isinstance(items, list):
        items = []
    featured = [
        c for c in items
        if c.get("style") in ("Modern", "Luxury", "Boho") and c.get("room") in ("Bedroom", "Living room")
    ][:4]
    return render_template("home.html", featured=featured)


@app.route("/combinations")
def combinations():
    room = request.args.get("room", "")
    style = request.args.get("style", "")
    params = {}
    if room in ROOMS:
        params["room"] = room
    if style in STYLES:
        params["style"] = style
    query = ("?" + urllib.parse.urlencode(params)) if params else ""
    status, items = api_request("GET", f"/api/combinations{query}")
    if status != 200 or not isinstance(items, list):
        items = []
    return render_template("combinations.html", items=items, room=room, style=style)


@app.route("/combinations/<int:cid>")
def combo(cid):
    status, data = api_request("GET", f"/api/combinations/{cid}")
    if status == 404 or not isinstance(data, dict) or "combination" not in data:
        abort(404)
    return render_template("detail.html", c=data["combination"], more=data.get("more", []))


@app.route("/api/combinations")
def api_list():
    status, items = api_request("GET", "/api/combinations")
    return jsonify(items if status == 200 else []), (200 if status == 200 else status)


@app.route("/api/combinations/<int:cid>/<kind>", methods=["POST"])
@login_required
def api_toggle(cid, kind):
    if kind not in ("save", "like"):
        abort(404)
    status, data = api_request("POST", f"/api/combinations/{cid}/{kind}?userId={session['uid']}")
    if status != 200:
        return jsonify(error=data.get("message", "Could not update")), status
    on = bool(data.get("on", False))
    key = f"marks_{kind}"
    current = set(session.get(key, []))
    if on:
        current.add(cid)
    else:
        current.discard(cid)
    session[key] = list(current)
    return jsonify(on=on)


@app.route("/my-space")
@login_required
def my_space():
    status, data = api_request("GET", f"/api/users/{session['uid']}/my-space")
    saved = data.get("saved", []) if status == 200 and isinstance(data, dict) else []
    liked = data.get("liked", []) if status == 200 and isinstance(data, dict) else []
    return render_template("myspace.html", saved=saved, liked=liked)


@app.route("/visualiser")
def visualiser():
    design_id = request.args.get("designId", type=int)
    _, comb_resp = api_request("GET", "/api/combinations")
    all_combos = comb_resp if isinstance(comb_resp, list) else []
    selected = next((c for c in all_combos if c.get("id") == design_id), None)

    saved_designs = []
    if "uid" in session:
        _, ms_resp = api_request("GET", f"/api/users/{session['uid']}/my-space")
        if isinstance(ms_resp, dict):
            saved_designs = ms_resp.get("saved", [])

    return render_template(
        "visualiser.html",
        all_combos=all_combos,
        saved_designs=saved_designs,
        selected=selected
    )


@app.route("/api/ai/visualize-room", methods=["POST"])
def api_ai_visualize_room():
    payload = request.get_json(silent=True) or {}
    ai_data = gemini_helper.visualize_with_gemini(payload)
    if ai_data is not None:
        return jsonify({"success": True, "message": "Gemini visualisation generated", "data": ai_data}), 200
    status, resp = api_request("POST", "/api/ai/visualize-room", payload)
    return jsonify(resp), status


@app.route("/api/products/filter")
def api_products_filter():
    qs = urllib.parse.urlencode(request.args.to_dict())
    suffix = f"?{qs}" if qs else ""
    status, resp = api_request("GET", f"/api/products/filter{suffix}")
    return jsonify(resp), status


@app.route("/floor-plan-studio")
def floor_plan_studio():
    uid_q = f"?userId={session['uid']}" if "uid" in session else ""
    _, plans_resp = api_request("GET", f"/api/floor-plans{uid_q}")
    saved_plans = plans_resp.get("data", []) if isinstance(plans_resp, dict) else []
    return render_template("floor_plan_studio.html", saved_plans=saved_plans, user_id=session.get("uid"))


@app.route("/api/floor-plans", methods=["GET", "POST"])
def api_floor_plans():
    if request.method == "GET":
        uid_q = f"?userId={session['uid']}" if "uid" in session else ""
        status, resp = api_request("GET", f"/api/floor-plans{uid_q}")
        return jsonify(resp), status
    payload = request.get_json(silent=True) or {}
    if "uid" in session and not payload.get("userId"):
        payload["userId"] = session["uid"]
    status, resp = api_request("POST", "/api/floor-plans", payload)
    return jsonify(resp), status


@app.route("/api/floor-plans/<int:pid>", methods=["GET", "PUT", "DELETE"])
def api_floor_plan_item(pid):
    if request.method == "GET":
        status, resp = api_request("GET", f"/api/floor-plans/{pid}")
        return jsonify(resp), status
    if request.method == "PUT":
        payload = request.get_json(silent=True) or {}
        if "uid" in session and not payload.get("userId"):
            payload["userId"] = session["uid"]
        status, resp = api_request("PUT", f"/api/floor-plans/{pid}", payload)
        return jsonify(resp), status
    status, resp = api_request("DELETE", f"/api/floor-plans/{pid}")
    return jsonify(resp), status


@app.route("/api/floor-plans/match-blueprints", methods=["POST"])
def api_floor_plan_match_blueprints():
    status, resp = api_request("POST", "/api/floor-plans/match-blueprints", request.get_json(silent=True) or {})
    return jsonify(resp), status


@app.route("/api/ai/estimate-budget", methods=["POST"])
def api_ai_estimate_budget():
    status, resp = api_request("POST", "/api/ai/estimate-budget", request.get_json(silent=True) or {})
    return jsonify(resp), status


@app.route("/colour-studio")
def colour_studio():
    _, cat_resp = api_request("GET", "/api/colours/categories")
    _, col_resp = api_request("GET", "/api/colours")
    uid_q = f"?userId={session['uid']}" if "uid" in session else ""
    _, pal_resp = api_request("GET", f"/api/palettes{uid_q}")

    categories = cat_resp.get("data", []) if isinstance(cat_resp, dict) else []
    colours = col_resp.get("data", []) if isinstance(col_resp, dict) else []
    saved_palettes = pal_resp.get("data", []) if isinstance(pal_resp, dict) else []

    return render_template(
        "colour_studio.html",
        categories=categories,
        colours=colours,
        saved_palettes=saved_palettes,
        user_id=session.get("uid")
    )


@app.route("/api/colours/harmonies")
def api_colour_harmonies():
    hex_code = request.args.get("hex", "#D9D4CC")
    status, resp = api_request("GET", "/api/colours/harmonies?" + urllib.parse.urlencode({"hex": hex_code}))
    return jsonify(resp), status


@app.route("/api/colours/recommend-palette", methods=["POST"])
def api_recommend_palette():
    status, resp = api_request("POST", "/api/colours/recommend-palette", request.get_json(silent=True) or {})
    return jsonify(resp), status


@app.route("/api/colours/design-suggestions", methods=["POST"])
def api_design_suggestions():
    status, resp = api_request("POST", "/api/colours/design-suggestions", request.get_json(silent=True) or {})
    return jsonify(resp), status


@app.route("/api/palettes", methods=["GET", "POST"])
def api_palettes():
    if request.method == "GET":
        uid_q = f"?userId={session['uid']}" if "uid" in session else ""
        status, resp = api_request("GET", f"/api/palettes{uid_q}")
        return jsonify(resp), status
    payload = request.get_json(silent=True) or {}
    if "uid" in session and not payload.get("userId"):
        payload["userId"] = session["uid"]
    status, resp = api_request("POST", "/api/palettes", payload)
    return jsonify(resp), status


@app.route("/api/palettes/<int:pid>", methods=["PUT", "DELETE"])
def api_palette_item(pid):
    if request.method == "PUT":
        payload = request.get_json(silent=True) or {}
        if "uid" in session and not payload.get("userId"):
            payload["userId"] = session["uid"]
        status, resp = api_request("PUT", f"/api/palettes/{pid}", payload)
        return jsonify(resp), status
    status, resp = api_request("DELETE", f"/api/palettes/{pid}")
    return jsonify(resp), status


@app.route("/register", methods=["GET", "POST"])
def register():
    if request.method == "POST":
        n = request.form["name"].strip()
        e = request.form["email"].strip().lower()
        p = request.form["password"]
        if not (n and e and len(p) >= 6):
            flash("Enter your name, email and a password of at least 6 characters.")
            return render_template("auth.html", mode="register")
        status, resp = api_request("POST", "/api/auth/register", {"name": n, "email": e, "password": p})
        if status in (200, 201) and isinstance(resp, dict) and resp.get("data"):
            user = resp["data"]
            session.update(uid=user["id"], uname=user["name"])
            return redirect(url_for("combinations"))
        flash(resp.get("message", "Could not create account."))
        return render_template("auth.html", mode="register")
    return render_template("auth.html", mode="register")


@app.route("/login", methods=["GET", "POST"])
def login():
    if request.method == "POST":
        e = request.form["email"].strip().lower()
        p = request.form["password"]
        status, resp = api_request("POST", "/api/auth/login", {"email": e, "password": p})
        if status == 200 and isinstance(resp, dict) and resp.get("data"):
            user = resp["data"]
            session.update(uid=user["id"], uname=user["name"])
            nxt = request.args.get("next", "")
            return redirect(nxt if nxt.startswith("/") and not nxt.startswith("//") else url_for("combinations"))
        flash(resp.get("message", "Email or password is incorrect."))
    return render_template("auth.html", mode="login")


@app.route("/logout")
def logout():
    session.clear()
    return redirect(url_for("home"))


if __name__ == "__main__":
    app.run(debug=True)
