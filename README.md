# 🏢 SyndicApp - Modern Condominium Management System

A full-stack web application for managing condominium syndicates, residents, meetings, and incidents. Built with a modern microservices-ready architecture using **Spring Boot 3** and **Angular 18**.

## 🚀 Tech Stack

### Backend
*   **Framework**: Spring Boot 3.5.3 (Java 21)
*   **Database**: MariaDB 10.11
*   **Security**: Spring Security + JWT (Stateless)
*   **ORM**: Hibernate / Spring Data JPA
*   **Features**: Mail Support, PDF Generation (PDFBox)

### Frontend
*   **Framework**: Angular 18
*   **Styling**: CoreUI, SCSS
*   **Runtime**: Node.js 22

### Infrastructure & DevOps
*   **Containerization**: Docker & Docker Compose
*   **Cloud Provider**: Microsoft Azure
*   **IaC**: Terraform
*   **Web Server**: Nginx (Reverse Proxy)
*   **CI/CD**: GitHub Actions

---

## 🛠️ Getting Started

### Prerequisites
*   **Docker** & **Docker Compose** (Recommended)
*   **Terraform** (For Cloud Deployment)
*   **Azure CLI** (For Cloud Deployment)
*   *Or for local dev*: Java 21 JDK, Node.js 22, MariaDB Server

### 🔐 Configuration (Important)
This project uses environment variables for security.
1.  Copy the example environment file (or create one):
    ```bash
    cp .env.example .env
    ```
    *(Note: If `.env.example` doesn't exist, create a `.env` file in the root directory)*

2.  Edit `.env` with your credentials:
    ```properties
    # Database Configuration
    DB_ROOT_PASSWORD=your_secure_root_password
    DB_DATABASE=syndicdb

    # Mail Configuration (Gmail App Password recommended)
    MAIL_USERNAME=your_email@gmail.com
    MAIL_PASSWORD=your_app_password
    ```

### ☁️ Cloud Deployment (Azure & Terraform)
This project includes a complete Terraform configuration to deploy the stack to Azure (Container Apps + Managed MySQL).

👉 **[See the detailed Deployment Guide](terraform/README.md)** for step-by-step instructions.

### 🐳 Running with Docker (Local)
The easiest way to run the full stack locally (Frontend + Backend + Database):

```bash
# Build and start all services
docker-compose up --build -d

# Check logs
docker-compose logs -f
```

*   **Frontend**: [http://localhost](http://localhost)
*   **Backend API**: [http://localhost:8080](http://localhost:8080)
*   **Database**: Port 3306

### 🧪 Running Tests
The project includes a CI/CD pipeline, but you can run tests locally:

**Backend:**
```bash
cd syndic-appBack
./mvnw test
```

**Frontend:**
```bash
cd syndic-appFront
npm test
```

---

## 🏗️ Architecture

The application follows a containerized N-tier architecture:

1.  **Client Layer**: Angular SPA served by Nginx.
2.  **Proxy Layer**: Nginx handles routing and reverse proxying to the API.
3.  **Application Layer**: Spring Boot REST API running in a Docker container.
4.  **Data Layer**: MariaDB database with persistent volume storage.

### Docker Services
*   `frontend`: Angular app served via Nginx (Port 80).
*   `backend`: Spring Boot API (Port 8080). Waits for DB healthcheck.
*   `database`: MariaDB 10.11. Stores data in `syndic-db-data` volume.

---

## 🔄 CI/CD Pipeline

This repository uses **GitHub Actions** for continuous integration.
*   **Workflow**: `.github/workflows/ci-cd.yml`
*   **Triggers**: Pushes to `master` branch.
*   **Jobs**:
    1.  `build-backend`: Compiles Java code with Maven.
    2.  `build-frontend`: Builds Angular app with Node.js.
    3.  `docker-build`: Verifies Docker image creation.

---

## 📝 License
[MIT](LICENSE) 
