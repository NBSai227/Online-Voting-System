# 🗳️ VoteSecure — Spring Boot Online Voting System

A full-stack online voting system built with **Spring Boot 3.2** (Java 17), **Spring Security + JWT**, **Spring Data JPA**, and **MySQL**. Includes an optional Python face-recognition microservice.

---

## 📁 Project Structure

```
votesecure/
├── pom.xml
├── face_service/
│   ├── app.py                  # Python Flask face-recognition service
│   └── requirements.txt
├── uploads/faces/              # Uploaded voter face photos (auto-created)
└── src/
    ├── main/
    │   ├── java/com/votesecure/
    │   │   ├── VoteSecureApplication.java
    │   │   ├── config/
    │   │   │   ├── SecurityConfig.java       # Spring Security + JWT filter chain
    │   │   │   ├── WebConfig.java            # CORS + static resource config
    │   │   │   └── ElectionScheduler.java    # Auto-updates election status every 60s
    │   │   ├── controller/
    │   │   │   ├── AuthController.java       # POST /api/auth/register|login, GET /api/auth/profile
    │   │   │   ├── ElectionController.java   # CRUD /api/elections
    │   │   │   ├── CandidateController.java  # CRUD /api/candidates
    │   │   │   ├── VoteController.java       # POST /api/votes, GET /api/votes/results|status
    │   │   │   ├── FaceController.java       # POST /api/face/register-photo|verify
    │   │   │   └── AdminController.java      # GET /api/admin/dashboard|voters, DELETE /api/admin/voters/{id}
    │   │   ├── dto/
    │   │   │   └── Dtos.java                 # All request/response DTOs in one file
    │   │   ├── entity/
    │   │   │   ├── User.java
    │   │   │   ├── Election.java
    │   │   │   ├── Candidate.java
    │   │   │   └── Vote.java
    │   │   ├── exception/
    │   │   │   └── GlobalExceptionHandler.java
    │   │   ├── repository/
    │   │   │   ├── UserRepository.java
    │   │   │   ├── ElectionRepository.java
    │   │   │   ├── CandidateRepository.java
    │   │   │   └── VoteRepository.java
    │   │   ├── security/
    │   │   │   ├── JwtUtil.java
    │   │   │   ├── JwtFilter.java
    │   │   │   └── UserDetailsServiceImpl.java
    │   │   └── service/
    │   │       ├── AuthService.java
    │   │       ├── ElectionService.java
    │   │       ├── CandidateService.java
    │   │       ├── VoteService.java
    │   │       ├── FaceService.java
    │   │       └── AdminService.java
    │   └── resources/
    │       ├── application.properties
    │       ├── data.sql                      # Seed admin user + sample election
    │       └── static/                       # Frontend (HTML/CSS/JS)
    │           ├── index.html
    │           ├── css/style.css
    │           ├── js/app.js
    │           └── pages/
    │               ├── voter-dashboard.html
    │               ├── vote.html
    │               ├── results.html
    │               ├── admin-dashboard.html
    │               ├── admin-elections.html
    │               ├── admin-candidates.html
    │               └── admin-voters.html
    └── test/java/com/votesecure/
        └── VoteSecureApplicationTests.java
```

---

## ⚙️ Prerequisites

| Tool | Version |
|------|---------|
| Java | 17+ |
| Maven | 3.8+ |
| MySQL | 8.0+ |
| Python (optional) | 3.8+ (face recognition) |

---

## 🚀 Setup & Run

### 1. Configure MySQL

Create a database (or let Spring auto-create it):
```sql
CREATE DATABASE voting_system;
```

Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/voting_system?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD
```

### 2. Seed Admin User

After first run (tables are auto-created), execute `data.sql`:
```bash
mysql -u root -p voting_system < src/main/resources/data.sql
```

Default admin credentials:
- **Email:** `admin@vote.com`
- **Password:** `Admin@123`

### 3. Run Spring Boot

```bash
mvn spring-boot:run
```

App starts at: **http://localhost:8080**

### 4. (Optional) Start Face Recognition Service

```bash
cd face_service
pip install -r requirements.txt
python app.py
```

Face service runs at: **http://localhost:5001**

---

## 🔌 REST API Endpoints

### Auth
| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| POST | `/api/auth/register` | Public | Register new voter |
| POST | `/api/auth/login` | Public | Login, returns JWT |
| GET | `/api/auth/profile` | Voter/Admin | Get current user profile |

### Elections
| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| GET | `/api/elections` | Authenticated | List all elections |
| GET | `/api/elections/{id}` | Authenticated | Get election by ID |
| POST | `/api/elections` | Admin | Create election |
| PUT | `/api/elections/{id}` | Admin | Update election |
| DELETE | `/api/elections/{id}` | Admin | Delete election |

### Candidates
| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| GET | `/api/candidates?election_id={id}` | Authenticated | List candidates |
| POST | `/api/candidates` | Admin | Add candidate |
| PUT | `/api/candidates/{id}` | Admin | Update candidate |
| DELETE | `/api/candidates/{id}` | Admin | Delete candidate |

### Votes
| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| POST | `/api/votes` | Voter | Cast a vote |
| GET | `/api/votes/results?election_id={id}` | Authenticated | Get results |
| GET | `/api/votes/status?election_id={id}` | Voter | Check if voted |

### Face Recognition
| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| POST | `/api/face/register-photo` | Voter | Upload registration photo |
| POST | `/api/face/verify` | Voter | Verify face before voting |

### Admin
| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| GET | `/api/admin/dashboard` | Admin | Stats + recent votes |
| GET | `/api/admin/voters` | Admin | All voters list |
| DELETE | `/api/admin/voters/{id}` | Admin | Remove voter |

---

## 🔐 JWT Authentication

Send the token in every protected request header:
```
Authorization: Bearer <your_jwt_token>
```

Token expires in **24 hours** (configurable via `app.jwt.expiration`).

---

## 🛠️ Key Configuration (`application.properties`)

```properties
# JWT secret (change in production!)
app.jwt.secret=VoteSecure_SuperSecret_JWT_Key_Change_This_In_Production_2024
app.jwt.expiration=86400000

# Face photo upload directory
app.upload.dir=uploads/faces

# Python face service URL
app.face.service.url=http://localhost:5001
```

---

## 🏗️ Tech Stack

- **Backend:** Spring Boot 3.2, Spring Security, Spring Data JPA
- **Auth:** JWT (jjwt 0.12.3), BCrypt password encoding
- **Database:** MySQL 8 (Hibernate auto DDL)
- **Frontend:** Vanilla HTML/CSS/JS (served as static resources)
- **Face Recognition:** Python Flask + DeepFace (separate microservice)
- **Scheduling:** Spring `@Scheduled` for auto election status updates
- **Build:** Maven
