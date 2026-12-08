"""Serverless store using Neon Postgres (when DATABASE_URL is set on Vercel) or SQLite fallback."""
import colorsys
import json
import os
import sqlite3
from werkzeug.security import generate_password_hash, check_password_hash

try:
    import psycopg2
    import psycopg2.extras
except ImportError:
    psycopg2 = None

DATABASE_URL = os.environ.get("DATABASE_URL") or os.environ.get("POSTGRES_URL")
DB_PATH = "/tmp/buildnest_cloud.db" if os.name != "nt" else os.path.join(os.path.dirname(__file__), "cloud_fallback.db")

ROOMS = ["Living room", "Bedroom", "Kitchen", "Bathroom"]
STYLES = {
    "Modern": ("#d9d4cc", "#f4f2ee", "#b9a58c", "#8a6a4a", "#2f6f6a",
               "Soft greige matte paint", "Simple flat false ceiling with cove lighting",
               "Large-format light oak-look tiles", "Warm walnut veneer with slim handles",
               "Warm recessed spots and one pendant",
               "Calm neutrals, clean lines and one teal accent.", "₹1.5 Lakh - ₹2.5 Lakh"),
    "Minimal": ("#ecebe7", "#fafafa", "#d8d3c8", "#c9b79c", "#1f1f1f",
                "Chalk-white paint, no pattern", "Plain POP ceiling, no cut-outs",
                "Pale ash laminate planks", "Handle-less light ash cabinetry",
                "Concealed strip lights",
                "Pale woods, white walls and plenty of open floor.", "₹1.2 Lakh - ₹2.0 Lakh"),
    "Luxury": ("#2c3a3a", "#ebe6da", "#a89f91", "#4a3426", "#c19a4b",
               "Deep green-grey textured finish with fluted panels", "Layered gypsum ceiling with gold-edge profile",
               "Polished marble-look tiles", "Dark walnut with brass inlay",
               "Chandelier, wall washers and brass sconces",
               "Dark walls, polished stone and brass details.", "₹4.0 Lakh - ₹7.0 Lakh"),
    "Boho": ("#e3cdb4", "#f3ece1", "#c6a27a", "#9a6b43", "#b4533c",
             "Sandy plaster with a rust accent wall", "Exposed-look timber beams on plain ceiling",
             "Terracotta-toned tiles", "Cane-front cabinets in natural teak",
             "Rattan pendants and string lights",
             "Layered textures, cane and rattan, earthy clay and rust tones.", "₹1.8 Lakh - ₹3.0 Lakh"),
    "Classic": ("#cfd8d6", "#f6f4ef", "#8f8576", "#5c4332", "#8a2f3a",
                "Pale sage paint with wainscot panelling", "Ornate cornice with ceiling rose",
                "Herringbone wood-look flooring", "Raised-panel cabinetry in stained mahogany",
                "Crystal-style pendant and table lamps",
                "Panelled walls, cornices and herringbone floors.", "₹2.5 Lakh - ₹4.5 Lakh"),
}

CATEGORIES = [
    "Whites & Neutrals", "Beige & Cream", "Grey", "Browns & Wooden Tones",
    "Blues", "Greens", "Reds & Terracotta", "Yellows", "Pastels", "Dark & Luxury Shades"
]

SEED_COLOURS = [
    ("Pure Alabaster", "#FAFAFA", "rgb(250, 250, 250)", "Whites & Neutrals"),
    ("Chalk White", "#ECEBE7", "rgb(236, 235, 231)", "Whites & Neutrals"),
    ("Warm Ivory", "#F4F2EE", "rgb(244, 242, 238)", "Whites & Neutrals"),
    ("Cotton Whisper", "#F6F4EF", "rgb(246, 244, 239)", "Whites & Neutrals"),
    ("Soft Greige", "#D9D4CC", "rgb(217, 212, 204)", "Whites & Neutrals"),
    ("Sandalwood Cream", "#EBE6DA", "rgb(235, 230, 218)", "Beige & Cream"),
    ("Warm Sand", "#D8D3C8", "rgb(216, 211, 200)", "Beige & Cream"),
    ("Sandy Plaster", "#E3CDB4", "rgb(227, 205, 180)", "Beige & Cream"),
    ("Almond Milk", "#F3ECE1", "rgb(243, 236, 225)", "Beige & Cream"),
    ("Natural Linen", "#C9B79C", "rgb(201, 183, 156)", "Beige & Cream"),
    ("Pebble Grey", "#C5C6C7", "rgb(197, 198, 199)", "Grey"),
    ("Stone Taupe", "#A89F91", "rgb(168, 159, 145)", "Grey"),
    ("Slate Mist", "#8F8576", "rgb(143, 133, 118)", "Grey"),
    ("Graphite Ash", "#54585A", "rgb(84, 88, 90)", "Grey"),
    ("Charcoal Ink", "#1F1F1F", "rgb(31, 31, 31)", "Grey"),
    ("Light Oak", "#B9A58C", "rgb(185, 165, 140)", "Browns & Wooden Tones"),
    ("Golden Teak", "#C6A27A", "rgb(198, 162, 122)", "Browns & Wooden Tones"),
    ("Warm Walnut", "#8A6A4A", "rgb(138, 106, 74)", "Browns & Wooden Tones"),
    ("Natural Cane", "#9A6B43", "rgb(154, 107, 67)", "Browns & Wooden Tones"),
    ("Deep Mahogany", "#5C4332", "rgb(92, 67, 50)", "Browns & Wooden Tones"),
    ("Nordic Sky", "#BFD7EA", "rgb(191, 215, 234)", "Blues"),
    ("Coastal Teal", "#2F6F6A", "rgb(47, 111, 106)", "Blues"),
    ("Aegean Slate", "#4A6FA5", "rgb(74, 111, 165)", "Blues"),
    ("Midnight Indigo", "#1D3557", "rgb(29, 53, 87)", "Blues"),
    ("Prussian Blue", "#1B2A4A", "rgb(27, 42, 74)", "Blues"),
    ("Pale Sage", "#CFD8D6", "rgb(207, 216, 214)", "Greens"),
    ("Eucalyptus Leaf", "#A3B18A", "rgb(163, 177, 138)", "Greens"),
    ("Olive Grove", "#6B705C", "rgb(107, 112, 92)", "Greens"),
    ("Deep Forest", "#2C3A3A", "rgb(44, 58, 58)", "Greens"),
    ("Emerald Velvet", "#1B4332", "rgb(27, 67, 50)", "Greens"),
    ("Sunbaked Terracotta", "#B4533C", "rgb(180, 83, 60)", "Reds & Terracotta"),
    ("Burnt Sienna", "#A44A3F", "rgb(164, 74, 63)", "Reds & Terracotta"),
    ("Wine Heritage", "#8A2F3A", "rgb(138, 47, 58)", "Reds & Terracotta"),
    ("Coral Clay", "#D97A6C", "rgb(217, 122, 108)", "Reds & Terracotta"),
    ("Crimson Velvet", "#6E1E2A", "rgb(110, 30, 42)", "Reds & Terracotta"),
    ("Buttercream", "#F6E7CB", "rgb(246, 231, 203)", "Yellows"),
    ("Marigold Glow", "#E9B44C", "rgb(233, 180, 76)", "Yellows"),
    ("Mustard Ochre", "#C8963E", "rgb(200, 150, 62)", "Yellows"),
    ("Antique Brass", "#C19A4B", "rgb(193, 154, 75)", "Yellows"),
    ("Saffron Honey", "#D99B26", "rgb(217, 155, 38)", "Yellows"),
    ("Blush Rose", "#EED6D3", "rgb(238, 214, 211)", "Pastels"),
    ("Mint Whisper", "#D8EFE6", "rgb(216, 239, 230)", "Pastels"),
    ("Lavender Mist", "#E2DCEB", "rgb(226, 220, 235)", "Pastels"),
    ("Peach Sorbet", "#F7D9C4", "rgb(247, 217, 196)", "Pastels"),
    ("Powder Periwinkle", "#D6E2F0", "rgb(214, 226, 240)", "Pastels"),
    ("Espresso Walnut", "#4A3426", "rgb(74, 52, 38)", "Dark & Luxury Shades"),
    ("Obsidian Matte", "#16181D", "rgb(22, 24, 29)", "Dark & Luxury Shades"),
    ("Royal Plum", "#3D2645", "rgb(61, 38, 69)", "Dark & Luxury Shades"),
    ("Deep Teal Velvet", "#123C42", "rgb(18, 60, 66)", "Dark & Luxury Shades"),
    ("Bronze Umber", "#3B2F2F", "rgb(59, 47, 47)", "Dark & Luxury Shades"),
]


class _Db:
    def __init__(self):
        self.pg = bool(DATABASE_URL and psycopg2)
        if self.pg:
            self.conn = psycopg2.connect(DATABASE_URL)
            self.cur = self.conn.cursor(cursor_factory=psycopg2.extras.RealDictCursor)
            self.cur.execute("""
            CREATE TABLE IF NOT EXISTS users(id SERIAL PRIMARY KEY, name TEXT, email TEXT UNIQUE, pw TEXT);
            CREATE TABLE IF NOT EXISTS actions(user_id INTEGER, combo_id INTEGER, kind TEXT, PRIMARY KEY(user_id, combo_id, kind));
            CREATE TABLE IF NOT EXISTS palettes(
                id SERIAL PRIMARY KEY, "paletteName" TEXT, "userId" INTEGER, "roomType" TEXT, "interiorStyle" TEXT,
                budget DOUBLE PRECISION, "wallsHex" TEXT, "ceilingHex" TEXT, "flooringHex" TEXT,
                "doorsHex" TEXT, "woodworkHex" TEXT, "furnitureHex" TEXT, "accentHex" TEXT
            );
            CREATE TABLE IF NOT EXISTS floor_plans(
                id SERIAL PRIMARY KEY, "planName" TEXT, "userId" INTEGER, "plotLengthFt" DOUBLE PRECISION,
                "plotWidthFt" DOUBLE PRECISION, "totalAreaSqFt" DOUBLE PRECISION, floors INTEGER,
                "planJson" TEXT, "roomMetadataJson" TEXT, "estimatedBudgetInr" DOUBLE PRECISION
            );
            """)
            self.conn.commit()
        else:
            self.conn = sqlite3.connect(DB_PATH)
            self.conn.row_factory = sqlite3.Row
            self.conn.executescript("""
            CREATE TABLE IF NOT EXISTS users(id INTEGER PRIMARY KEY, name TEXT, email TEXT UNIQUE, pw TEXT);
            CREATE TABLE IF NOT EXISTS actions(user_id INTEGER, combo_id INTEGER, kind TEXT, PRIMARY KEY(user_id, combo_id, kind));
            CREATE TABLE IF NOT EXISTS palettes(id INTEGER PRIMARY KEY, paletteName TEXT, userId INTEGER, roomType TEXT, interiorStyle TEXT,
              budget REAL, wallsHex TEXT, ceilingHex TEXT, flooringHex TEXT, doorsHex TEXT, woodworkHex TEXT, furnitureHex TEXT, accentHex TEXT);
            CREATE TABLE IF NOT EXISTS floor_plans(id INTEGER PRIMARY KEY, planName TEXT, userId INTEGER, plotLengthFt REAL, plotWidthFt REAL,
              totalAreaSqFt REAL, floors INTEGER, planJson TEXT, roomMetadataJson TEXT, estimatedBudgetInr REAL);
            """)

    def _sql(self, q):
        return q.replace("?", "%s") if self.pg else q

    def execute(self, q, params=()):
        if self.pg:
            self.cur.execute(self._sql(q), params)
            return self.cur
        return self.conn.execute(q, params)

    def insert_id(self, q, params=()):
        if self.pg:
            self.cur.execute(self._sql(q) + " RETURNING id", params)
            return self.cur.fetchone()["id"]
        cur = self.conn.execute(q, params)
        return cur.lastrowid

    def fetchall(self, q, params=()):
        return [dict(r) for r in self.execute(q, params).fetchall()]

    def fetchone(self, q, params=()):
        r = self.execute(q, params).fetchone()
        return dict(r) if r else None

    def commit(self):
        self.conn.commit()

    def close(self):
        self.conn.close()


def _con():
    return _Db()


def get_combinations(room="", style=""):
    items = []
    cid = 1
    furn = {
        "Living room": "Three-seater sofa, accent chair, low coffee table",
        "Bedroom": "Queen bed with upholstered headboard, bedside tables",
        "Kitchen": "Modular base and wall units, island or breakfast counter",
        "Bathroom": "Wall-hung vanity, framed mirror, walk-in shower",
    }
    adj = {"Modern": "Elegance", "Minimal": "Haven", "Luxury": "Suite", "Boho": "Retreat", "Classic": "Heritage"}
    for r in ROOMS:
        for s, val in STYLES.items():
            cw, cc, cf, ck, ca, wall, ceil, flr, wood, light, desc, budget = val
            if (not room or r == room) and (not style or s == style):
                items.append({
                    "id": cid, "name": f"{s} {adj[s]} {r.split()[0]}", "room": r, "style": s,
                    "description": desc, "wall": wall, "ceiling": ceil, "flooring": flr,
                    "woodwork": wood, "furniture": furn[r], "lighting": light,
                    "c_wall": cw, "c_ceiling": cc, "c_floor": cf, "c_wood": ck, "c_accent": ca,
                    "budgetRangeLabel": budget
                })
            cid += 1
    return items


def get_colours():
    return [
        {"id": i + 1, "colourName": n, "hexCode": h, "rgbValue": rgb, "category": cat}
        for i, (n, h, rgb, cat) in enumerate(SEED_COLOURS)
    ]


def _hex_to_hsl(hex_str):
    h = hex_str.lstrip("#")
    r, g, b = [int(h[i:i+2], 16) / 255.0 for i in (0, 2, 4)]
    hue, lit, sat = colorsys.rgb_to_hls(r, g, b)
    return hue, sat, lit


def _hsl_to_hex(hue, sat, lit):
    r, g, b = colorsys.hls_to_rgb(hue % 1.0, max(0.08, min(0.95, lit)), max(0.0, min(1.0, sat)))
    return "#{:02X}{:02X}{:02X}".format(int(r * 255), int(g * 255), int(b * 255))


def get_harmonies(hex_str):
    h, s, l = _hex_to_hsl(hex_str if hex_str.startswith("#") and len(hex_str) == 7 else "#2F6F6A")
    def wrap(hex_list):
        return [{"computedHex": hx, "colour": {"colourName": hx, "hexCode": hx}} for hx in hex_list]
    return {
        "baseHex": hex_str.upper(),
        "complementary": wrap([_hsl_to_hex(h + 0.5, s, l)]),
        "monochromatic": wrap([_hsl_to_hex(h, s, min(0.9, l + 0.22)), _hsl_to_hex(h, s, max(0.15, l - 0.18))]),
        "analogous": wrap([_hsl_to_hex(h - 1/12, s, l), _hsl_to_hex(h + 1/12, s, l)]),
        "triadic": wrap([_hsl_to_hex(h + 1/3, s, l), _hsl_to_hex(h + 2/3, s, l)]),
    }


def handle(method, path, payload=None):
    if path == "/api/combinations" or path.startswith("/api/combinations?"):
        from urllib.parse import urlparse, parse_qs
        qs = parse_qs(urlparse(path).query)
        return 200, get_combinations(qs.get("room", [""])[0], qs.get("style", [""])[0])

    if path.startswith("/api/combinations/") and path.count("/") == 3:
        cid = int(path.split("/")[3])
        all_c = get_combinations()
        found = next((c for c in all_c if c["id"] == cid), None)
        if not found:
            return 404, {"message": "Not found"}
        more = [c for c in all_c if c["room"] == found["room"] and c["id"] != cid][:3]
        return 200, {"combination": found, "more": more}

    if path.startswith("/api/combinations/") and path.count("/") == 4:
        parts = path.split("/")
        cid = int(parts[3])
        kind = parts[4].split("?")[0]
        uid = int(path.split("userId=")[1]) if "userId=" in path else 1
        con = _con()
        row = con.fetchone("SELECT 1 FROM actions WHERE user_id=? AND combo_id=? AND kind=?", (uid, cid, kind))
        if row:
            con.execute("DELETE FROM actions WHERE user_id=? AND combo_id=? AND kind=?", (uid, cid, kind))
            on = False
        else:
            con.execute("INSERT INTO actions VALUES(?,?,?)", (uid, cid, kind))
            on = True
        con.commit(); con.close()
        return 200, {"on": on}

    if path.startswith("/api/users/") and path.endswith("/marks"):
        uid = int(path.split("/")[3])
        con = _con()
        rows = con.fetchall("SELECT combo_id, kind FROM actions WHERE user_id=?", (uid,))
        con.close()
        return 200, {"save": [r["combo_id"] for r in rows if r["kind"] == "save"],
                     "like": [r["combo_id"] for r in rows if r["kind"] == "like"]}

    if path.startswith("/api/users/") and path.endswith("/my-space"):
        uid = int(path.split("/")[3])
        con = _con()
        rows = con.fetchall("SELECT combo_id, kind FROM actions WHERE user_id=?", (uid,))
        con.close()
        all_c = {c["id"]: c for c in get_combinations()}
        return 200, {"saved": [all_c[r["combo_id"]] for r in rows if r["kind"] == "save" and r["combo_id"] in all_c],
                     "liked": [all_c[r["combo_id"]] for r in rows if r["kind"] == "like" and r["combo_id"] in all_c]}

    if path == "/api/auth/register" and method == "POST":
        con = _con()
        try:
            uid = con.insert_id("INSERT INTO users(name,email,pw) VALUES(?,?,?)",
                                (payload["name"], payload["email"].lower(), generate_password_hash(payload["password"])))
            con.commit()
        except Exception:
            con.close()
            return 400, {"message": "That email already has an account. Log in instead."}
        con.close()
        return 201, {"data": {"id": uid, "name": payload["name"], "email": payload["email"]}}

    if path == "/api/auth/login" and method == "POST":
        con = _con()
        u = con.fetchone("SELECT * FROM users WHERE email=?", (payload["email"].lower(),))
        con.close()
        if u and check_password_hash(u["pw"], payload["password"]):
            return 200, {"data": {"id": u["id"], "name": u["name"], "email": u["email"]}}
        return 400, {"message": "Email or password is incorrect."}

    if path == "/api/colours/categories":
        return 200, {"data": CATEGORIES}

    if path == "/api/colours":
        return 200, {"data": get_colours()}

    if path.startswith("/api/colours/harmonies"):
        from urllib.parse import urlparse, parse_qs
        hx = parse_qs(urlparse(path).query).get("hex", ["#2F6F6A"])[0]
        return 200, {"data": get_harmonies(hx)}

    if path == "/api/colours/recommend-palette":
        room = (payload or {}).get("roomType", "Living room")
        style = (payload or {}).get("style", "Modern")
        items = get_combinations(room, style) or get_combinations()
        recs = [{
            "paletteName": c["name"] + " Palette",
            "budgetRange": c["budgetRangeLabel"],
            "colours": {"walls": c["c_wall"], "ceiling": c["c_ceiling"], "flooring": c["c_floor"],
                        "doors": c["c_wood"], "woodwork": c["c_wood"], "furniture": c["c_accent"], "accent": c["c_accent"]}
        } for c in items[:5]]
        return 200, {"data": recs}

    if path == "/api/colours/design-suggestions":
        room = (payload or {}).get("roomType", "Living room")
        style = (payload or {}).get("style", "Modern")
        c = (get_combinations(room, style) or get_combinations())[0]
        return 200, {"data": {"recommendedDesigns": [{"design": {
            "designName": c["name"], "budgetRangeLabel": c["budgetRangeLabel"],
            "furnitureRecommendations": c["furniture"], "woodworkDesign": c["woodwork"],
            "flooringColour": "", "flooringType": c["flooring"],
            "lightingSuggestions": c["lighting"], "decorSuggestions": c["description"]
        }}]}}

    if path.startswith("/api/palettes"):
        con = _con()
        if method == "GET":
            rows = con.fetchall("SELECT * FROM palettes ORDER BY id DESC")
            con.close()
            return 200, {"data": rows}
        if method == "POST":
            pid = con.insert_id(
                'INSERT INTO palettes("paletteName","userId","roomType","interiorStyle",budget,"wallsHex","ceilingHex","flooringHex","doorsHex","woodworkHex","furnitureHex","accentHex") VALUES(?,?,?,?,?,?,?,?,?,?,?,?)',
                (payload.get("paletteName"), payload.get("userId"), payload.get("roomType"), payload.get("interiorStyle"),
                 payload.get("budget"), payload.get("wallsHex"), payload.get("ceilingHex"), payload.get("flooringHex"),
                 payload.get("doorsHex"), payload.get("woodworkHex"), payload.get("furnitureHex"), payload.get("accentHex")))
            con.commit(); con.close()
            return 201, {"data": {"id": pid, **payload}}
        if method == "DELETE":
            pid = int(path.split("/")[3])
            con.execute("DELETE FROM palettes WHERE id=?", (pid,))
            con.commit(); con.close()
            return 200, {"success": True}

    if path.startswith("/api/floor-plans/match-blueprints"):
        len_ft = float((payload or {}).get("plotLengthFt", 40))
        wid_ft = float((payload or {}).get("plotWidthFt", 30))
        beds = int((payload or {}).get("bedrooms", 2))
        return 200, {"data": [{"matchScore": 92, "blueprint": {
            "blueprintName": f"Modern {beds}BHK {int(wid_ft)}x{int(len_ft)} Plan",
            "plotDimensions": f"{int(wid_ft)}x{int(len_ft)} ft", "bedrooms": beds,
            "floors": int((payload or {}).get("floors", 1)), "estimatedCost": int(len_ft * wid_ft * 2050 * 0.75)
        }}]}

    if path.startswith("/api/ai/visualize-room"):
        room = (payload or {}).get("roomType", "Living room")
        style = (payload or {}).get("style", "Modern").upper()
        wall_col = (payload or {}).get("wallColour", "")
        flr_type = (payload or {}).get("flooringType", "vitrified tile")
        notes = (payload or {}).get("notes", "")
        st = STYLES.get(style.title(), STYLES["Modern"])
        palette = {"wall": st[0], "ceiling": st[1], "floor": st[2], "wood": st[3], "accent": st[4]}
        return 200, {"data": {
            "mode": "RULE_BASED_FALLBACK",
            "aiReady": True,
            "roomType": room,
            "style": style,
            "palette": palette,
            "redesignSuggestions": [
                f"Apply {wall_col or st[5]} on primary walls for balanced daylight reflection.",
                f"Pair with {flr_type.lower()} flooring and {st[9].lower()}.",
                f"Coordinate cabinetry with {st[8].lower()}."
            ],
            "notesApplied": notes
        }}

    if path.startswith("/api/products/filter"):
        sample_products = [
            {"id": 1, "productName": "Asian Paints Royale Luxury Emulsion", "category": "PAINTS", "brand": "Asian Paints", "price": 680, "unit": "litre", "colour": "Ivory"},
            {"id": 2, "productName": "Kajaria Eternity Glossy Vitrified Tile", "category": "TILES", "brand": "Kajaria", "price": 85, "unit": "sq.ft", "colour": "White"},
            {"id": 3, "productName": "CenturyPly Architect Ply BWP 19mm", "category": "PLYWOOD", "brand": "CenturyPly", "price": 145, "unit": "sq.ft", "colour": "Natural"},
            {"id": 4, "productName": "Philips Recessed LED Downlight 15W", "category": "LIGHTING", "brand": "Philips", "price": 750, "unit": "piece", "colour": "Warm White"}
        ]
        return 200, {"data": {"content": sample_products}}

    if path.startswith("/api/ai/estimate-budget"):
        area = float((payload or {}).get("builtUpAreaSqFt", 1200))
        total = int(area * 2050)
        return 200, {"data": {"estimatedTotalCostInr": total, "costBreakdownInr": {
            "foundationAndStructure": int(total * 0.42), "brickworkAndPlastering": int(total * 0.16),
            "flooringAndTiles": int(total * 0.12), "electricalAndPlumbing": int(total * 0.11)
        }}}

    if path.startswith("/api/floor-plans"):
        con = _con()
        if method == "GET" and path.count("/") == 2:
            rows = con.fetchall("SELECT * FROM floor_plans ORDER BY id DESC")
            con.close()
            return 200, {"data": rows}
        if method == "GET" and path.count("/") == 3:
            pid = int(path.split("/")[3])
            row = con.fetchone("SELECT * FROM floor_plans WHERE id=?", (pid,))
            con.close()
            return (200, {"data": row}) if row else (404, {"message": "Not found"})
        if method == "POST":
            area = float(payload.get("totalAreaSqFt") or (float(payload.get("plotLengthFt", 40)) * float(payload.get("plotWidthFt", 30))))
            floors = int(payload.get("floors") or 1)
            est = int(area * floors * 0.75 * 2050)
            pid = con.insert_id(
                'INSERT INTO floor_plans("planName","userId","plotLengthFt","plotWidthFt","totalAreaSqFt",floors,"planJson","roomMetadataJson","estimatedBudgetInr") VALUES(?,?,?,?,?,?,?,?,?)',
                (payload.get("planName"), payload.get("userId"), payload.get("plotLengthFt"), payload.get("plotWidthFt"),
                 area, floors, payload.get("planJson"), payload.get("roomMetadataJson"), est))
            con.commit(); con.close()
            return 201, {"data": {"id": pid, "estimatedBudgetInr": est, **payload}}
        if method == "PUT":
            pid = int(path.split("/")[3])
            area = float(payload.get("totalAreaSqFt") or (float(payload.get("plotLengthFt", 40)) * float(payload.get("plotWidthFt", 30))))
            floors = int(payload.get("floors") or 1)
            est = int(area * floors * 0.75 * 2050)
            con.execute(
                'UPDATE floor_plans SET "planName"=?,"plotLengthFt"=?,"plotWidthFt"=?,"totalAreaSqFt"=?,floors=?,"planJson"=?,"roomMetadataJson"=?,"estimatedBudgetInr"=? WHERE id=?',
                (payload.get("planName"), payload.get("plotLengthFt"), payload.get("plotWidthFt"),
                 area, floors, payload.get("planJson"), payload.get("roomMetadataJson"), est, pid))
            con.commit(); con.close()
            return 200, {"data": {"id": pid, "estimatedBudgetInr": est, **payload}}
        if method == "DELETE":
            pid = int(path.split("/")[3])
            con.execute("DELETE FROM floor_plans WHERE id=?", (pid,))
            con.commit(); con.close()
            return 200, {"success": True}

    return 404, {"message": "Not found"}
