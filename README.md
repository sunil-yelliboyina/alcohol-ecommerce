# LiquorLux — Premium Alcohol E-Commerce

Full-stack alcohol e-commerce website with **Spring Boot**, **MySQL**, and a premium dark-themed frontend.

---

## Project Location

```
c:\Users\SunilYelliboyina\Downloads\SUNIL\AI_1\alcohol-ecommerce
```

---

## Architecture

```
alcohol-ecommerce/
├── pom.xml                          # Maven / Spring Boot 3.2
├── .env / .env.example              # Environment variables
├── run.bat                          # Windows quick-start script
├── sql/schema.sql                   # MySQL schema
├── src/main/java/com/liquorlux/
│   ├── LiquorLuxApplication.java
│   ├── config/          Security, Web, DataSeeder (24 products)
│   ├── controller/      Auth, Product, Cart, Payment REST APIs
│   ├── dto/             Request/Response objects
│   ├── entity/          User, Product, CartItem, Order
│   ├── exception/       Global error handling
│   ├── repository/      JPA repositories
│   ├── security/        JWT + BCrypt
│   └── service/         Business logic
└── src/main/resources/
    ├── application.properties
    └── static/          Frontend (HTML, CSS, JS)
        ├── index.html       → Auth (Sign In / Sign Up)
        ├── dashboard.html   → Category homepage
        ├── category.html    → Product catalog
        ├── cart.html        → Shopping cart
        └── checkout.html    → Payment gateway
```

---

## Features

| # | Feature | Details |
|---|---------|---------|
| 1 | **Authentication** | Toggle Sign-In / Sign-Up on one page; BCrypt password hashing |
| 2 | **Login** | Single field accepts **Email OR Phone** + Password |
| 3 | **Dashboard** | Luxury dark theme; 6 categories: Beers, Whisky, Rum, Vodka, Brandy, Gin |
| 4 | **Products** | Name, ABV, Rating, Origin, Ingredients, Price from MySQL |
| 5 | **Cart** | Real-time badge; Add/Remove; quantity +/- controls |
| 6 | **Checkout** | Mock payment: UPI, Net Banking, Credit/Debit Card |

---

## Step-by-Step Setup

### Step 1 — Install Prerequisites

| Tool | Version | Download |
|------|---------|----------|
| Java JDK | 17+ | https://adoptium.net/ |
| Maven | 3.8+ | https://maven.apache.org/download.cgi |
| MySQL | 8.0+ | https://dev.mysql.com/downloads/mysql/ |

Verify in PowerShell:

```powershell
java -version
mvn -version
mysql --version
```

### Step 2 — Open Project Folder

```powershell
cd c:\Users\SunilYelliboyina\Downloads\SUNIL\AI_1\alcohol-ecommerce
```

### Step 3 — Configure Database

Edit `.env` and set your MySQL password:

```env
DB_USERNAME=root
DB_PASSWORD=YOUR_MYSQL_PASSWORD
```

Load environment variables in PowerShell:

```powershell
Get-Content .env | ForEach-Object {
  if ($_ -match '^([^#=]+)=(.*)$') {
    [Environment]::SetEnvironmentVariable($matches[1].Trim(), $matches[2].Trim(), 'Process')
  }
}
```

**Alternative:** Edit `src/main/resources/application.properties` directly.

### Step 4 — Create Database (Optional)

Spring Boot auto-creates the database. For manual setup:

```powershell
mysql -u root -p < sql\schema.sql
```

### Step 5 — Build the Project

```powershell
mvn clean install -DskipTests
```

### Step 6 — Run the Application

```powershell
mvn spring-boot:run
```

Or double-click `run.bat` (loads `.env` automatically).

Wait for: **`Started LiquorLuxApplication`**

### Step 7 — Open in Browser

```
http://localhost:8080
```

---

## How to Use the App

1. **Sign Up** — Email, 10-digit Phone, Password, Confirm Password → auto-redirect to Dashboard
2. **Sign In** — Enter Email **or** Phone + Password
3. **Browse** — Click a category card (Beers, Whisky, etc.)
4. **Add to Cart** — Click **Add to Cart**; badge updates instantly
5. **Cart** — Adjust quantities with **+ / −**; view total price
6. **Pay** — Click **Make Payment** → choose UPI / Net Banking / Card → complete mock checkout

---

## API Endpoints

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | `/api/auth/register` | No | Register user |
| POST | `/api/auth/login` | No | Login (email or phone) |
| GET | `/api/categories/meta` | No | Category list with icons |
| GET | `/api/products/category/{cat}` | No | Products by category |
| GET | `/api/cart` | JWT | Full cart summary |
| GET | `/api/cart/count` | JWT | Badge count |
| POST | `/api/cart/add/{productId}` | JWT | Add to cart |
| PUT | `/api/cart/{productId}?quantity=N` | JWT | Update quantity |
| DELETE | `/api/cart/{productId}` | JWT | Remove item |
| POST | `/api/payment/checkout` | JWT | Mock payment |

---

## Database Schema

Run `sql/schema.sql` for manual setup. Tables:

- **users** — email, phone, BCrypt password
- **products** — catalog (24 items seeded on first run)
- **cart_items** — user cart with quantities
- **orders** — payment records with transaction ID

---

## Troubleshooting

| Problem | Fix |
|---------|-----|
| `Access denied for user 'root'` | Set correct `DB_PASSWORD` in `.env` |
| `Port 8080 in use` | Change `SERVER_PORT=8081` in `.env` |
| `mvn not recognized` | Add Maven to PATH or use IDE (IntelliJ/Eclipse) |
| Cart badge not updating | Hard refresh (Ctrl+F5); check JWT in DevTools → Local Storage |
| Blank page | Ensure server is running; visit `http://localhost:8080/index.html` |

---

## Tech Stack

- **Backend:** Java 17, Spring Boot 3.2, Spring Security, JWT, JPA/Hibernate
- **Database:** MySQL 8
- **Frontend:** HTML5, CSS3 (custom luxury theme), Vanilla JavaScript
- **Security:** BCrypt hashing, JWT bearer tokens
