"""Centralized photorealistic interior image configuration for Build Nest."""

LOCAL_FALLBACK = "/static/images/rooms/living-modern.jpg"
BATHROOM_LOCAL = "/static/images/rooms/bathroom-modern.jpg"

ROOM_STYLE_IMAGES = {
    # Living rooms
    ("Living room", "Modern"): {
        "url": "/static/images/rooms/living-modern.jpg",
        "fallback": LOCAL_FALLBACK,
        "alt": "Modern Indian residential living room with soft greige walls, light oak-look tile flooring, walnut TV console, and teal-accented sofa"
    },
    ("Living room", "Minimal"): {
        "url": "https://images.unsplash.com/photo-1616486338812-3dadae4b4ace?auto=format&fit=crop&w=1000&q=85",
        "fallback": LOCAL_FALLBACK,
        "alt": "Minimalist living room with chalk-white walls, pale ash wood flooring, and clean open floor space"
    },
    ("Living room", "Luxury"): {
        "url": "https://images.unsplash.com/photo-1600607687939-ce8a6c25118c?auto=format&fit=crop&w=1000&q=85",
        "fallback": LOCAL_FALLBACK,
        "alt": "Luxury suite living room with dark architectural accents, marble flooring, and warm brass lighting"
    },
    ("Living room", "Boho"): {
        "url": "https://images.unsplash.com/photo-1586023492125-27b2c045efd7?auto=format&fit=crop&w=1000&q=85",
        "fallback": LOCAL_FALLBACK,
        "alt": "Boho retreat living room with warm earthy plaster tones, natural cane, and woven textures"
    },
    ("Living room", "Classic"): {
        "url": "https://images.unsplash.com/photo-1618221195710-dd6b41faaea6?auto=format&fit=crop&w=1000&q=85",
        "fallback": LOCAL_FALLBACK,
        "alt": "Classic heritage living room with wainscot wall panelling, warm wood flooring, and timeless furniture"
    },

    # Bedrooms
    ("Bedroom", "Modern"): {
        "url": "https://images.unsplash.com/photo-1616594039964-ae9021a400a0?auto=format&fit=crop&w=1000&q=85",
        "fallback": LOCAL_FALLBACK,
        "alt": "Modern master bedroom with upholstered headboard, soft neutral walls, and warm cove lighting"
    },
    ("Bedroom", "Minimal"): {
        "url": "https://images.unsplash.com/photo-1595526114035-0d45ed16cfbf?auto=format&fit=crop&w=1000&q=85",
        "fallback": LOCAL_FALLBACK,
        "alt": "Minimalist bedroom with crisp white walls, pale timber bed frame, and natural morning light"
    },
    ("Bedroom", "Luxury"): {
        "url": "https://images.unsplash.com/photo-1617325247661-675ab4b64ae2?auto=format&fit=crop&w=1000&q=85",
        "fallback": LOCAL_FALLBACK,
        "alt": "Luxury hotel-suite bedroom with fluted wall panels, layered lighting, and plush upholstered bed"
    },
    ("Bedroom", "Boho"): {
        "url": "https://images.unsplash.com/photo-1540518614846-7eded433c457?auto=format&fit=crop&w=1000&q=85",
        "fallback": LOCAL_FALLBACK,
        "alt": "Boho bedroom retreat with natural teak furniture, woven textiles, and warm terracotta accents"
    },
    ("Bedroom", "Classic"): {
        "url": "https://images.unsplash.com/photo-1505693416388-ac5ce068fe85?auto=format&fit=crop&w=1000&q=85",
        "fallback": LOCAL_FALLBACK,
        "alt": "Classic heritage bedroom with panelled walls, stained mahogany woodwork, and warm table lamps"
    },

    # Kitchens
    ("Kitchen", "Modern"): {
        "url": "https://images.unsplash.com/photo-1556911220-bff31c812dba?auto=format&fit=crop&w=1000&q=85",
        "fallback": LOCAL_FALLBACK,
        "alt": "Modern modular kitchen with walnut cabinetry, quartz countertop island, and recessed LED lighting"
    },
    ("Kitchen", "Minimal"): {
        "url": "https://images.unsplash.com/photo-1556909114-f6e7ad7d3136?auto=format&fit=crop&w=1000&q=85",
        "fallback": LOCAL_FALLBACK,
        "alt": "Minimalist kitchen with handleless chalk-white and light ash cabinetry and clean stone counters"
    },
    ("Kitchen", "Luxury"): {
        "url": "https://images.unsplash.com/photo-1600585154340-be6161a56a0c?auto=format&fit=crop&w=1000&q=85",
        "fallback": LOCAL_FALLBACK,
        "alt": "Luxury island kitchen with polished marble-look finishes, brass fixtures, and designer pendants"
    },
    ("Kitchen", "Boho"): {
        "url": "https://images.unsplash.com/photo-1565538810643-b5bdb714032a?auto=format&fit=crop&w=1000&q=85",
        "fallback": LOCAL_FALLBACK,
        "alt": "Boho kitchen with natural teak open shelving, earthy ceramic accents, and warm daylight"
    },
    ("Kitchen", "Classic"): {
        "url": "https://images.unsplash.com/photo-1556912172-45b7abe8b7e1?auto=format&fit=crop&w=1000&q=85",
        "fallback": LOCAL_FALLBACK,
        "alt": "Classic heritage kitchen with raised-panel cabinetry, granite countertops, and pendant lighting"
    },

    # Bathrooms
    ("Bathroom", "Modern"): {
        "url": "/static/images/rooms/bathroom-modern.jpg",
        "fallback": BATHROOM_LOCAL,
        "alt": "Modern spa-style bathroom with matte stone tiles, floating walnut vanity, backlit mirror, and walk-in glass shower"
    },
    ("Bathroom", "Minimal"): {
        "url": "https://images.unsplash.com/photo-1552321554-5fefe8c9ef14?auto=format&fit=crop&w=1000&q=85",
        "fallback": BATHROOM_LOCAL,
        "alt": "Minimalist bathroom with clean white ceramic tiles, compact floating vanity, and soft diffused lighting"
    },
    ("Bathroom", "Luxury"): {
        "url": "https://images.unsplash.com/photo-1620626011761-996317b8d101?auto=format&fit=crop&w=1000&q=85",
        "fallback": BATHROOM_LOCAL,
        "alt": "Luxury marble bathroom with freestanding soaking tub, gold brass fittings, and warm chandelier glow"
    },
    ("Bathroom", "Boho"): {
        "url": "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?auto=format&fit=crop&w=1000&q=85",
        "fallback": BATHROOM_LOCAL,
        "alt": "Boho bathroom with natural wood vanity, terracotta accents, and indoor greenery"
    },
    ("Bathroom", "Classic"): {
        "url": "https://images.unsplash.com/photo-1507652313519-d4e9174996dd?auto=format&fit=crop&w=1000&q=85",
        "fallback": BATHROOM_LOCAL,
        "alt": "Classic heritage bathroom with stone-look tiles, beveled mirror, and antique brass fixtures"
    },
}


def get_room_image(combo):
    """Return photorealistic image URL, fallback URL, and descriptive alt text for a room design."""
    if not combo:
        return {"url": LOCAL_FALLBACK, "fallback": LOCAL_FALLBACK, "alt": "Modern residential interior design"}
    room = combo.get("room", "Living room")
    style = combo.get("style", "Modern")
    entry = ROOM_STYLE_IMAGES.get((room, style))
    if entry:
        return entry
    # Fallback by room type
    for (r, _), val in ROOM_STYLE_IMAGES.items():
        if r.lower() == str(room).lower():
            return val
    return {
        "url": LOCAL_FALLBACK,
        "fallback": LOCAL_FALLBACK,
        "alt": f"{combo.get('name', 'Interior')} — {style} {room} design"
    }
