# HomeBuild Backend — REST API Documentation

Base URL: `http://localhost:8080`

All responses use a standard wrapper:
```json
{
  "success": true,
  "message": "Descriptive message",
  "data": {},
  "timestamp": "2026-11-29T21:45:00"
}
```

---

## 1. Land Availability APIs (`/api/lands`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/lands?page=0&size=10&sortBy=id` | Get paginated available lands |
| `GET` | `/api/lands/{id}` | Get land details by ID |
| `GET` | `/api/lands/search?city=Bengaluru&location=Whitefield` | Search lands by city/location |
| `GET` | `/api/lands/filter?city=Bengaluru&minPrice=5000000&maxPrice=15000000&minArea=1000&maxArea=2500&landType=RESIDENTIAL` | Filter lands |
| `POST` | `/api/lands` | Add a new land listing |
| `PUT` | `/api/lands/{id}` | Update land listing |
| `PATCH` | `/api/lands/{id}/status?status=SOLD` | Mark land as SOLD / AVAILABLE / RESERVED |
| `DELETE` | `/api/lands/{id}` | Delete land listing |

### Example `POST /api/lands` Request
```json
{
  "title": "East Facing Plot in Indiranagar",
  "location": "Indiranagar",
  "city": "Bengaluru",
  "state": "Karnataka",
  "address": "100 Feet Road, Indiranagar, Bengaluru 560038",
  "latitude": 12.9784,
  "longitude": 77.6408,
  "plotAreaSqFt": 1500.0,
  "price": 18000000,
  "landType": "RESIDENTIAL",
  "description": "Prime BDA residential plot",
  "sellerName": "Karthik Rao",
  "sellerPhone": "+91-9845098765",
  "sellerEmail": "karthik@example.in",
  "imageUrls": ["https://images.unsplash.com/photo-1500382017468-9049fed747ef"]
}
```

---

## 2. Home Blueprint Planning APIs (`/api/blueprints`, `/api/blueprint-requests`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/blueprints?page=0&size=10` | Get paginated blueprint designs |
| `GET` | `/api/blueprints/{id}` | Get blueprint by ID |
| `POST` | `/api/blueprints` | Add a new blueprint design |
| `POST` | `/api/blueprints/recommend` | Save user requirements & return ranked blueprint recommendations |
| `POST` | `/api/blueprint-requests` | Save a blueprint request |
| `GET` | `/api/blueprint-requests` | List all submitted blueprint requests |

### Example `POST /api/blueprints/recommend` Request
```json
{
  "plotLengthFt": 30,
  "plotWidthFt": 40,
  "floors": 2,
  "bedrooms": 3,
  "bathrooms": 3,
  "kitchenType": "OPEN",
  "livingRoomRequired": true,
  "parkingRequired": true,
  "balconyRequired": true,
  "budget": 4500000,
  "preferredArchitecturalStyle": "MODERN",
  "preferredOrientation": "EAST",
  "specialRequirements": "Pooja room and natural lighting"
}
```

---

## 3. Interior Design Recommendation APIs (`/api/interiors`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/interiors?page=0&size=10` | Get paginated interior designs |
| `GET` | `/api/interiors/{id}` | Get interior design by ID |
| `POST` | `/api/interiors` | Add a new interior design combination |
| `POST` | `/api/interiors/recommend` | Recommend interior designs with match score & reasons |

### Example `POST /api/interiors/recommend` Request
```json
{
  "roomType": "LIVING_ROOM",
  "roomDimensions": "16x12 ft",
  "flooringType": "TILES",
  "flooringColour": "WHITE",
  "wallColourPreference": "Ivory",
  "furniturePreference": "L-shaped grey sofa",
  "woodworkPreference": "Walnut TV unit",
  "budget": 200000,
  "interiorStyle": "MODERN",
  "preferredMaterials": "Vitrified tiles, BWR plywood"
}
```

---

## 4. Product & Supplier Marketplace APIs (`/api/products`, `/api/suppliers`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/products?page=0&size=10` | Get paginated products |
| `GET` | `/api/products/{id}` | Get product by ID |
| `GET` | `/api/products/search?name=Tile` | Search products by name |
| `GET` | `/api/products/category/{category}` | Filter by category (`TILES`, `PAINTS`, `CEMENT`, etc.) |
| `GET` | `/api/products/availability?city=Bengaluru&location=Whitefield` | Check in-stock products in a city/location |
| `GET` | `/api/products/filter?category=TILES&colour=White&city=Bengaluru&minPrice=50&maxPrice=200` | Multi-criteria product filter |
| `POST` | `/api/products` | Add product |
| `PUT` | `/api/products/{id}` | Update product |
| `PATCH` | `/api/products/{id}/stock?stockQuantity=50` | Update product stock & availability status |
| `DELETE` | `/api/products/{id}` | Delete product |
| `GET` | `/api/suppliers` | Get all suppliers |
| `GET` | `/api/suppliers/city/{city}` | Get suppliers by city |
| `POST` | `/api/suppliers` | Add supplier |

---

## 5. Construction Professionals Marketplace APIs (`/api/professionals`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/professionals?page=0&size=10` | Get paginated professionals |
| `GET` | `/api/professionals/{id}` | Get professional profile by ID |
| `GET` | `/api/professionals/search?city=Bengaluru&category=ARCHITECT&minExperience=5&availability=AVAILABLE` | Search & filter professionals |
| `POST` | `/api/professionals/recommend` | Recommend professionals sorted by relevance score |
| `POST` | `/api/professionals` | Add professional profile |
| `PUT` | `/api/professionals/{id}` | Update professional profile |
| `DELETE` | `/api/professionals/{id}` | Delete professional profile |

### Example `POST /api/professionals/recommend` Request
```json
{
  "category": "ARCHITECT",
  "city": "Bengaluru",
  "location": "Koramangala",
  "minExperienceYears": 5,
  "availableOnly": true,
  "maxBudget": 300000,
  "specialization": "Villa"
}
```
