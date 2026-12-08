"""Optional Gemini API integration for AI Room Visualiser (testing/demo mode).
Uses gemini-3.8-flash via google-genai when GEMINI_API_KEY is configured;
returns None otherwise so BuildNest falls back to its rule-based engine."""
import json
import os


def visualize_with_gemini(payload):
    api_key = os.environ.get("GEMINI_API_KEY", "").strip()
    if not api_key:
        return None
    try:
        from google import genai
        from google.genai import types
    except ImportError:
        return None

    room = (payload or {}).get("roomType", "Living room")
    style = (payload or {}).get("style", "Modern")
    wall_col = (payload or {}).get("wallColour", "")
    floor_type = (payload or {}).get("flooringType", "Vitrified tiles")
    notes = (payload or {}).get("notes", "")

    prompt = (
        f"You are an Indian residential interior designer. Suggest a coordinated 5-colour HEX palette "
        f"and 3 concise redesign tips for a {style} {room} with {floor_type} flooring"
        f"{', preferred wall colour ' + wall_col if wall_col else ''}"
        f"{', notes: ' + notes if notes else ''}. "
        f"Respond strictly as JSON with keys: "
        f"palette (object with wall, ceiling, floor, wood, accent as #RRGGBB hex strings) "
        f"and redesignSuggestions (array of 3 short strings)."
    )

    try:
        client = genai.Client(api_key=api_key, http_options=types.HttpOptions(timeout=8000))
        response = client.models.generate_content(
            model="gemini-3.8-flash",
            contents=prompt,
        )
        raw = (response.text or "").strip()
        if raw.startswith("```"):
            raw = raw.strip("`").replace("json\n", "", 1).strip()
        parsed = json.loads(raw)
        if isinstance(parsed, dict) and "palette" in parsed and "redesignSuggestions" in parsed:
            return {
                "mode": "GEMINI_AI",
                "model": "gemini-3.8-flash",
                "aiReady": True,
                "roomType": room,
                "style": style.upper(),
                "palette": parsed["palette"],
                "redesignSuggestions": parsed["redesignSuggestions"][:3],
                "notesApplied": notes,
            }
    except Exception:
        return None
    return None
