# 🏦 Customer Onboarding & KYC Backend Workflow

A backend microservices project simulating customer onboarding for a banking application.  
Built with **Spring Boot**, **Oracle DB**, and **React + Tailwind CSS** for the frontend,  
this system enables secure customer registration, KYC document handling, verification,  
and account creation via RESTful APIs.

---


## 📌 Project Overview
Developed for a **code contest & presentation**, this includes:
- ✅ Customer registration with validation
- 📁 KYC document submission and verification
- 🏦 Account creation post-KYC
- 🔐 Role-based access: `ADMIN` and `CUSTOMER`
- 📊 API testing via Postman & Swagger UI

---

## 🖥️ Local Setup Guide
### 🔧 Prerequisites
- Java 17+
- Maven
- Oracle DB (local or remote)
- Node.js + npm

**Frontend Setup**
cd ../frontend
npm install 
npm start

**Backend Microservices Setup**
Each backend service (customer-service, kyc-service, account-service) is a separate Spring Boot project registered with Eureka.

Example (for customer-service):

bash
Copy code
cd ../customer-service && mvn clean install && mvn spring-boot:run
Repeat for:

kyc-service

account-service

Make sure to configure application.properties for each service with:

properties
Copy code
spring.application.name=service-name
eureka.client.service-url.defaultZone=http://localhost:8761/eureka/
spring.datasource.url=jdbc:oracle:thin:@localhost:1521/FREE
spring.datasource.username=SYSTEM
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update


---


## 🧱 Architecture
| Service          | Responsibility                                     |
|------------------|-----------------------------------------------------|
| CustomerService  | Register customers, validate input, store data      |
| KYCService       | Handle document uploads, verification status        |
| AccountService   | Create and link bank accounts post-KYC               |

**Flow:** Frontend (React + Tailwind) → REST APIs (Spring Boot) → Oracle DB.

<img width="940" height="513" alt="image" src="https://github.com/user-attachments/assets/c95c4c42-d8a6-430d-bc02-652f7e318cd9" />

---

## 🚀 Tech Stack
| Layer      | Technology                  |
|------------|------------------------------|
| Frontend   | React + Tailwind CSS         |
| Backend    | Java + Spring Boot           |
| Database   | Oracle DB                    |
| API Docs   | Swagger / OpenAPI            |
| Testing    | Postman                      |
| Auth       | JWT-based authentication     |

---

## 📂 Functional Scope
**1️⃣ Customer Registration** → `POST /api/customers/register` → Validates email, phone, DOB, PAN, Aadhaar → Returns `customerId`.  
**2️⃣ KYC Submission** → `POST /api/kyc/upload` → Accepts PAN, Aadhaar, Photograph → Base64 or metadata.  
**3️⃣ KYC Verification** → `POST /api/kyc/verify/{customerId}` → Admin verifies/rejects → `GET /api/kyc/status/{customerId}` for status.  
**4️⃣ Account Creation** → `POST /api/accounts/create` → Only after VERIFIED KYC → Generates mock account number.

---

## 🔐 Role-Based Access
- `CUSTOMER`: Register, upload docs, check KYC status  
- `ADMIN`: Verify/reject KYC, create accounts  
- JWT authentication with role checks.

---

## 🧪 API Testing
- Swagger UI → `/swagger-ui.html`  
- Postman collection with sample requests.

---

## 🗃️ Database Design
Entities:
- **Customer** → personal info  
- **KYC** → document metadata & status  
- **Account** → account details linked to customer  
ER diagram in `/docs/db-design.md`.

---

