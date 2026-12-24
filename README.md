# 👜 Bag Store | Online Handbag Store

<p align="center">
  <img src="https://img.shields.io/badge/React-18.3.1-61DAFB?logo=react&logoColor=black" alt="React" />
  <img src="https://img.shields.io/badge/Spring_Boot-4.1.0-6DB33F?logo=springboot&logoColor=white" alt="Spring Boot" />
  <img src="https://img.shields.io/badge/Java-25-ED8B00?logo=openjdk&logoColor=white" alt="Java" />
  <img src="https://img.shields.io/badge/PostgreSQL-Database-4169E1?logo=postgresql&logoColor=white" alt="PostgreSQL" />
  <img src="https://img.shields.io/badge/React_Router-6-CA4245?logo=reactrouter&logoColor=white" alt="React Router" />
  <img src="https://img.shields.io/badge/Tailwind_CSS-3.4.4-06B6D4?logo=tailwindcss&logoColor=white" alt="Tailwind CSS" />
</p>

<p align="center">
  A full-stack e-commerce platform for handbag shopping, combining elegant design, personalized shopping experiences, and comprehensive store management.
</p>

<p align="center">
  <a href="https://github.com/ensiebah/bag_store">Repository</a>
  ·
  <a href="#features">Features</a>
  ·
  <a href="#screenshots">Screenshots</a>
  ·
  <a href="#installation-and-setup">Installation</a>
</p>

---

## 📸 Screenshots

Explore the design and functionality of Bag Store through the following previews.

> Add your project screenshots to `docs/screenshots/` and use the filenames shown below.

### Homepage

<p align="center">
  <img src="docs/screenshots/homepage.png" alt="Bag Store Homepage" width="95%" />
</p>

### Shopping Experience

| Product Catalog | Product Details |
|:---------------:|:---------------:|
| ![Product Catalog](docs/screenshots/product-catalog.png) | ![Product Details](docs/screenshots/product-details.png) |

| **Category Management** | **Sign Up Page** |
|:---:|:---:|
| ![Shopping Cart](docs/screenshots/cart.png) | ![Checkout](docs/screenshots/checkout.png) |
### Admin Dashboard

<p align="center">
  <img src="docs/screenshots/admin-dashboard.png" alt="Admin Dashboard" width="95%" />
</p>


| Enter Discount Code | Add Product |
|:-------------:|:--------:|
| ![Bag Customizer](docs/screenshots/customizer.png) | ![Wishlist](docs/screenshots/wishlist.png) |





---

## ✨ About The Project

**Bag Store** is a full-stack e-commerce application designed for an online handbag store.

The platform provides a complete shopping experience, allowing customers to explore products, customize selected bags, manage their shopping carts, place orders, and interact with different store features.

Beyond the customer-facing storefront, the application includes an administrative dashboard that allows store administrators to manage products, categories, users, orders, reviews, coupons, blog posts, and website content.

The project follows a client-server architecture, with a React-based frontend communicating with a Spring Boot REST API. PostgreSQL is used for persistent data storage.

The visual design focuses on minimalism, elegance, and a refined shopping experience, with particular attention to product presentation and usability.

## 🚀 Features

### 🛍️ Customer Experience

- Browse and explore handbag collections.
- View detailed product information.
- Search and navigate through the product catalog.
- Register and log in to a customer account.
- Email verification and password recovery.
- Manage personal profile information.
- Manage shipping addresses.
- Add products to the shopping cart.
- Save products to a wishlist.
- Customize supported handbag designs.
- Complete the checkout process.
- View orders and order details.
- Receive notifications.
- Submit product reviews.
- Browse blog posts and articles.
- Contact the store through the contact form.

### 🎨 Product Customization

- Explore available customizable bag models.
- Select customization options for supported products.
- Configure product variations.
- Add customized products to the shopping cart.

### 🔐 Authentication & Security

- JWT-based authentication.
- Spring Security integration.
- Protected customer routes.
- Role-based access control for administrative features.
- Email verification.
- Forgot-password and reset-password workflows.
- Automatic handling of expired or invalid authentication tokens.

### 🛠️ Admin Dashboard

The administrative dashboard provides tools for managing the online store.

- Dashboard and store overview.
- Product management (Create, Read, Update, Delete).
- Category management.
- User management.
- Order management.
- Coupon management.
- Product review moderation.
- Blog post management.
- Website content management.
- Inventory management.

### 💳 Order & Payment Management

- Shopping cart management.
- Checkout workflow.
- Order creation and tracking.
- Order detail management.
- Payment callback handling.
- Mock payment flow for development and testing.

### 📝 Content Management

- Dynamic blog posts.
- Blog administration.
- Product reviews.
- Contact form submissions.
- Dynamic website content management.
- SEO metadata management.

---

## 🧰 Technology Stack

### Frontend

| Technology | Purpose |
|---|---|
| React 18 | Component-based UI development |
| Vite 5 | Development server and build tool |
| JavaScript (ES6+) | Application logic |
| React Router DOM | Client-side routing |
| Axios | HTTP requests and API communication |
| Tailwind CSS | Responsive styling |
| React Helmet Async | SEO and metadata management |
| Context API | Global application state management |

### Backend

| Technology | Purpose |
|---|---|
| Java 25 | Backend programming language |
| Spring Boot 4.1 | Backend application framework |
| Spring Web | REST API development |
| Spring Data JPA | Database access and persistence |
| Hibernate | ORM |
| Spring Security | Authentication and authorization |
| JWT | Token-based authentication |
| PostgreSQL | Relational database |
| Flyway | Database schema migrations |
| Spring Mail | Email verification and password recovery |
| Lombok | Boilerplate code reduction |
| Spring Boot Actuator | Application monitoring |
| Springdoc OpenAPI | API documentation |
| AWS SDK for S3 | Object storage integration |

### Infrastructure & Storage

- PostgreSQL for persistent application data.
- Flyway for database migrations.
- S3-compatible object storage integration with ArvanCloud.
- RESTful communication between frontend and backend.

---

## 🏗️ Project Architecture

Bag Store follows a client-server architecture.

```text
                 BAG STORE
                     |
        +------------+------------+
        |                         |
   FRONTEND                   BACKEND
   React + Vite             Spring Boot
        |                         |
        |       REST API          |
        +-------------------------+
                                  |
                 +----------------+----------------+
                 |                |                |
             PostgreSQL       JWT Security     Object Storage
               Database       Authentication    (S3 / Arvan)
```

The frontend handles the user interface and client-side interactions, while the backend manages business logic, authentication, data persistence, and API operations.

---

## 📂 Project Structure

```text
bag_store/
│
├── bag-store-frontend/
│   │
│   ├── public/
│   │
│   ├── src/
│   │   ├── api/              # API services and Axios configuration
│   │   ├── assets/           # Frontend assets
│   │   ├── components/       # Reusable UI components
│   │   ├── context/          # Global state management
│   │   ├── pages/            # Customer-facing pages
│   │   │   └── admin/        # Admin dashboard pages
│   │   ├── App.jsx
│   │   └── main.jsx
│   │
│   ├── package.json
│   ├── vite.config.js
│   └── .env.example
│
├── bag_store/
│   │
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── com/secondhand/bag_store/
│   │   │   │       ├── adress/
│   │   │   │       ├── ai/
│   │   │   │       ├── auth/
│   │   │   │       ├── blog/
│   │   │   │       ├── cart/
│   │   │   │       ├── category/
│   │   │   │       ├── contact/
│   │   │   │       ├── content/
│   │   │   │       ├── coupon/
│   │   │   │       ├── customization/
│   │   │   │       ├── inventory/
│   │   │   │       ├── notification/
│   │   │   │       ├── order/
│   │   │   │       ├── paymet/
│   │   │   │       ├── product/
│   │   │   │       ├── review/
│   │   │   │       ├── upload/
│   │   │   │       ├── user/
│   │   │   │       └── wishlist/
│   │   │   │
│   │   │   └── resources/
│   │   │       ├── db/migration/
│   │   │       └── application.properties
│   │   │
│   │   ├── build.gradle
│   │   └── settings.gradle
│
├── docs/
│   └── screenshots/
│
└── README.md
```

---

## ⚙️ Installation and Setup

Follow these instructions to run the project locally.

### Prerequisites

Make sure the following tools are installed:

- Node.js and npm
- Java Development Kit (JDK 25)
- PostgreSQL
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/ensiebah/bag_store.git
cd bag_store
```

### 2. Database Configuration

Create a PostgreSQL database:

```sql
CREATE DATABASE bag_store;
```

Configure your database credentials and other required settings in the backend configuration.

The application uses Flyway to manage database migrations.

**Important:** Configure all credentials and secrets through environment variables or a secure local configuration. Never commit database passwords, JWT secrets, email credentials, or cloud storage access keys.

### 3. Backend Setup

Navigate to the backend directory:

```bash
cd bag_store
```

Configure the required application properties, including:

- PostgreSQL connection settings.
- JWT secret.
- Email / SMTP configuration (if email delivery is required).
- Object storage credentials (if cloud uploads are enabled).
- AI API key (if the AI service is enabled).

Run the Spring Boot application:

**Windows:**

```bash
gradlew.bat bootRun
```

**Linux / macOS:**

```bash
./gradlew bootRun
```

The backend runs on:

```text
http://localhost:8080
```

### 4. Frontend Setup

Open another terminal and navigate to:

```bash
cd bag_store/bag-store-frontend
```

Install dependencies:

```bash
npm install
```

Create a local environment file from the provided example:

```bash
cp .env.example .env
```

On Windows Command Prompt:

```cmd
copy .env.example .env
```

Configure the backend API URL in `.env`:

```env
VITE_API_BASE_URL=http://localhost:8080/api
```

Start the frontend development server:

```bash
npm run dev
```

The frontend is typically available at:

```text
http://localhost:5173
```

### 5. Production Build

To create an optimized frontend production build:

```bash
npm run build
```

To preview the production build:

```bash
npm run preview
```

---

## 📖 API Documentation

The backend uses Springdoc OpenAPI for REST API documentation.

When the backend is running, the Swagger UI is typically available at:

```text
http://localhost:8080/swagger-ui/index.html
```

OpenAPI specification:

```text
http://localhost:8080/v3/api-docs
```

---

## 🔒 Security & Configuration

Sensitive configuration should be managed outside the source code.

Before deploying the project:

- Use strong, randomly generated JWT secrets.
- Keep database credentials outside version control.
- Configure SMTP credentials securely.
- Protect cloud storage access keys.
- Configure production frontend and backend URLs.
- Use HTTPS in production.
- Review CORS and authentication settings.

---

## 🖼️ Adding Project Screenshots

To display your own screenshots in this README:

1. Create a folder named `screenshots` inside the `docs` directory.
2. Add your screenshots using the filenames referenced in the Screenshots section.
3. Commit and push the images together with the README.

Example:

```text
docs/
└── screenshots/
    ├── homepage.png
    ├── product-catalog.png
    ├── product-details.png
    ├── cart.png
    ├── checkout.png
    ├── customizer.png
    ├── wishlist.png
    └── admin-dashboard.png
```

You can replace the example images with actual screenshots without changing the rest of the README.

---

## 👩‍💻 Author

**Ensie Bahrevar**

GitHub: [@ensiebah](https://github.com/ensiebah)

---

<p align="center">
  Designed and developed by <strong>Ensie Bahrevar</strong>
</p>

<p align="center">
  ⭐ If you find this project interesting, consider giving it a star!
</p>
