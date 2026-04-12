# 🔑 Identity Service Agent Instructions

## 🎯 Service Scope
This service is the **Source of Truth** for User Identity, Authentication, and Authorization.
- **Owned Data**: `UserAccount` aggregate, JWT Tokens, Blacklisted Tokens.
- **Key Responsibilities**: Registration, Authentication (Login), Session Management (Logout/Blacklist), and Profile retrieval.

## 🛠 Tech Stack
- **Language**: Java 21 (Adoptium/Temurin).
- **Framework**: Spring Boot 4.x, Spring Security (JWT-based).
- **Database**: PostgreSQL (Schema: `identity_db`).
- **Communication**: 
  - **External**: REST API via Gateway (Port 8081 internally, 8080 via Gateway).
  - **Internal**: Published JWT for other services to verify.

## 🧠 Domain Logic & Rules (DDD)
- **Aggregate Root**: `UserAccount`.
- **Domain Attributes**: email, password hash, role list.
- **Invariants (Business Rules)**:
  - Email and Username must be unique across the system.
  - Passwords MUST be hashed using BCrypt before entering the Infrastructure layer.
  - On Logout, the token JTI must be added to a **Blacklist** until expiration.
- **State Management**: New users are `ACTIVE` by default.

## 📄 API Contract
- **Spec Location**: `../../docs/api-specs/identity-service.yaml`
- **Response Format**: Wrap all results in `ApiResponse {code, message, result}`.
- **Security**: All endpoints except `/register` and `/login` require `Bearer Auth`.

## 🏗 Layered Architecture Rules (Tactical DDD)
Strictly follow the 4-layer structure to ensure logic isolation:
1. **Domain Layer**: 
   - POJOs only. Zero dependencies on Spring, JPA, or Web frameworks. 
   - Contains Entities and Repository Interfaces.
2. **Application Layer**: 
   - Contains `@Service` classes (Use Cases). 
   - Orchestrates domain objects and converts between Entities and DTOs (using MapStruct).
3. **Infrastructure Layer**: 
   - Implementation of Repository interfaces (Spring Data JPA).
   - Security configurations (JWT Filter, AuthenticationProvider).
4. **Interfaces Layer**: 
   - REST Controllers and Exception Handlers. 
   - Translates DTOs/Requests into Application service calls.

## 🌐 Networking & Environment
- **Service Host**: `identity-service:8081` (Internal Docker DNS).
- **DB Host**: `identity-db`.
- **Secrets**: Read `JWT_SECRET`, `DB_PASSWORD` from environment variables, never hardcode.

---
> **Context Awareness**: Always check `../../docs/analysis-and-design-ddd.md` for specific aggregate data models before generating code.