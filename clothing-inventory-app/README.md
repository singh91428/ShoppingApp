# Daltonganj Local Marketplace

A local marketplace starter built with Spring Boot, Gradle, React, and Vite. Customers can browse shops and products as guests, place pickup or delivery orders, and pay directly to the shop. Shop owners can register, sign in, manage their shop catalog, and maintain stock.

## Backend structure

```text
backend/src/main/java/com/closet/inventory/
  domain/          Shop, Product, Order, Money, and repository ports
  application/     Storefront, owner, catalog, and order handlers
  infrastructure/
    persistence/   JPA records, Spring Data repositories, and adapters
    security/      Password hashing
    web/           REST controllers, session auth, request validation
```

## Run locally with the default H2 database

Terminal 1:

```powershell
cd backend
$env:GRADLE_USER_HOME = "$PWD\.gradle-user-home"
.\gradlew.bat bootRun
```

Terminal 2:

```powershell
cd frontend
npm install
npm run dev
```

Open http://localhost:5173. The default local database is stored under `backend/data/`.

## Use PostgreSQL

PostgreSQL JDBC support is included. Create a PostgreSQL database and login, then start the backend with the `postgres` profile and environment variables:

```powershell
cd backend
$env:GRADLE_USER_HOME = "$PWD\.gradle-user-home"
$env:DB_URL = "jdbc:postgresql://localhost:5432/clothing_inventory"
$env:DB_USERNAME = "clothing_app"
$env:DB_PASSWORD = "your-database-password"
.\gradlew.bat bootRun --args="--spring.profiles.active=postgres"
```

## Main flows

- Guests browse categories and public shop/product listings.
- Shop owners register a shop account and manage product details, picture URLs, prices, discounts, and stock.
- Each shop can store up to 20 JPG, PNG, WEBP, or GIF photos (10 MB each). Owners upload and remove them from the shop photo gallery; customers see the gallery on the shop page.
- Customers can place a pickup or delivery order without a customer account.
- A successful order reduces stock in the same transaction that saves the order. Payment is handled directly with the shop; no payment processor is connected.
- Storefront and owner APIs are under `/api/shops`, `/api/orders`, `/api/owners`, and `/api/owner/products`.

## Current product boundaries

This is an MVP foundation, not yet a hosted multi-tenant service. It does not include online payment, email/SMS verification, customer accounts, order cancellation/refunds, delivery dispatch, or production deployment hardening. Shop photos are stored under `backend/uploads/` by default (set `APP_UPLOAD_DIR` to choose another location); back up this folder with the database. Product images are supplied as URLs. Before selling it as a hosted service, configure HTTPS, secure session-cookie settings, CSRF protection, backups, database migrations, monitoring, and a production authentication review.

Existing H2 clothing records remain in the old `clothing_items` table. They are not automatically attached to a shop account in this version; export or migrate them before relying on the new marketplace catalog.
