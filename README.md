# University Web Application (Angular + Spring Boot + JWT)

A web application for **University management** that handles **students, teachers, subjects, and grades**.  
It is built with **Angular** (frontend) and **Spring Boot** (backend) and secured with **JWT authentication**.

---

## 🎯 Features

- **Student**:
  - Log in with credentials.
  - View **only their own subjects**.
  - Check **grades** for each subject.

- **Teacher (System Administrator)**:
  - Log in with credentials.
  - **Create new subjects**.
  - **Assign grades** to students.
  - Manage subjects and users.

- **Security**:
  - JWT Authentication for login & signup.
  - Role-based access control (`ROLE_STUDENT`, `ROLE_TEACHER`).

---

## 👤 Demo Accounts (for testing)

**Teacher (ROLE_TEACHER / Admin)**  
- Username: `admin1`  
- Password: `admin1`  

**Student (ROLE_STUDENT)**  
- Username: `user1`  
- Password: `user11`  

---

## 🛠️ Tech Stack

- **Frontend**: Angular 16+, TypeScript, Bootstrap / CSS
- **Backend**: Spring Boot 3, Spring Security, Spring Data JPA
- **Database**: H2 (dev), PostgreSQL/MySQL (prod)
- **Auth**: JSON Web Tokens (JWT)
- **Build Tools**: Maven, Node.js + Angular CLI

---

## ⚙️ Project Structure

university-app/
│
├── backend/ # Spring Boot REST API
│ ├── src/
│ └── pom.xml
│
├── frontend/ # Angular Application
│ ├── src/
│ └── package.json
│
├── README.md
└── .gitignore

yaml
Copy code

---

## 🚀 How to Run

### Backend (Spring Boot)
```bash
cd backend
mvn spring-boot:run
API available at: http://localhost:8080

Frontend (Angular)
bash
Copy code
cd frontend
npm install
ng serve
App available at: http://localhost:4200

🔒 Authentication Flow
User logs in via Angular login form.

Angular frontend calls /auth/signin on the backend.

Backend validates credentials and returns a JWT token.

Angular stores the token and attaches it to every HTTP request.

Guards restrict routes based on user role.

📚 Future Improvements
Docker support for frontend + backend.

Unit tests & integration tests.

CI/CD pipeline with GitHub Actions.

📖 License
This project is for educational purposes at Lodz University of Technology.
Feel free to use and adapt.