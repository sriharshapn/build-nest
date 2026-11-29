# Roomwright: Homepage + Feature 1 (Ready-made Combinations)

## Run
    python -m venv venv && source venv/bin/activate   # Windows: venv\Scripts\activate
    pip install -r requirements.txt
    python app.py
Open http://127.0.0.1:5000

## What is included
- Homepage, Combinations browser (room/style filters), design detail page
- Sign up / log in, Like and Save, My Space page
- SQLite database (platform.db, auto-created and seeded with 20 designs: 4 rooms x 5 styles)
- REST endpoints: GET /api/combinations, POST /api/combinations/<id>/save|like
- Room images are generated SVG illustrations. To use photos, add files to static/ and replace the `room()` macro in templates/base.html with an <img>.

## Next steps
- Replace SQLite with MySQL (change the connection in app.py db() and init_db()).
- Set SECRET_KEY as an environment variable before deploying.
- Feature 2, 3 and 4 plug in via the existing /visualiser placeholder and the navigation.
