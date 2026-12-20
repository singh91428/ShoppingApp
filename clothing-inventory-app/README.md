# THREADS: Clothing Inventory Manager

A complete starter inventory app using **Spring Boot (Gradle)**, **React (Vite)** and an **H2 file database**.

## Features
- Add clothing products with SKU, name, category, size, color, price and opening quantity.
- Search by item name, SKU or category.
- Edit products and quantities.
- Press **+** to add one unit or **-** to remove one unit; quantity updates immediately after the API request.
- Delete a product (with a confirmation dialog), changing the totals.
- View matching-product count, matching-stock totals, low-stock items and total value.
- Stock cannot go below zero; SKU must be unique.
- Data persists in `backend/data/` between application restarts.

## Requirements
- Java 17+ and Gradle compatible with Spring Boot 3.5 (Gradle 8 recommended).
- Node.js compatible with the included Vite release and npm.
- Internet for initial dependency downloads.

## Start backend
```sh
cd backend
gradle bootRun
```
Backend API: http://localhost:8080/api/items

If you prefer a Gradle Wrapper, generate it once using your installed Gradle: `gradle wrapper` and then use `./gradlew bootRun` (Windows: `gradlew.bat bootRun`). The wrapper files are not included here.

## Start frontend (second terminal)
```sh
cd frontend
npm install
npm run dev
```
Open http://localhost:5173

Vite forwards `/api` requests to the backend at port 8080. Run both servers.

## API routes
| Method | Path | Purpose |
|---|---|---|
| GET | `/api/items?search=shirt` | List/search items |
| POST | `/api/items` | Create item |
| PUT | `/api/items/{id}` | Update item |
| PATCH | `/api/items/{id}/stock` | Adjust stock by delta |
| DELETE | `/api/items/{id}` | Delete item |

Example stock change (subtract 2 units):
```json
{"delta": -2}
```

Example item body for POST:
```json
{"name":"Oxford Shirt","sku":"SHIRT-001","category":"Shirts","size":"M","color":"Blue","price":999.00,"quantity":12}
```

## Notes
- This is a **local, single-user MVP**, not a public-production system. Add authentication, access controls, inventory movements/audit logging, stock transaction history and proper deployment database before exposing it online.
- Delete means remove the entire product record; the - button means remove one physical unit.
- Dashboard totals reflect current search results, not necessarily all items.
- This project was packaged as source code; installation and end-to-end execution were not validated in this environment.
