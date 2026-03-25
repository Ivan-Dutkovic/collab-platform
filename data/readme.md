# Collab Platform – Backend

A multi-tenant collaborative task management backend built with Spring Boot.
The platform provides secure authentication using JWT access tokens and refresh tokens, authorization for tenants and projects, and task workflows designed for real-world collaboration use cases.

---

## 🔑 Key Features

- JWT-based authentication
    - Short-lived access tokens
    - Refresh tokens stored in the database
    - Refresh tokens delivered via HTTP-only cookies
- Stateless security
    - No server-side sessions
    - Fully RESTful architecture
- Role & ownership-based authorization
    - Tenant and project access control
    - Admin override support
- Multi-tenant architecture
    - Users can belong to multiple tenants/projects
- Task & checklist management
    - Ordered task items with automatic position shifting
    - Safe reordering, insertion, and deletion
- Secure password handling
    - BCrypt hashing
    - Password change invalidates refresh tokens
- Clean error handling
    - Proper HTTP status codes (401, 403, 404, 400)
- Swagger / OpenAPI support
- Transaction-safe database operations

---

## 🛠 Tech Stack

- Java 17+
- Spring Boot
- Spring Security
- Spring Data JPA (Hibernate)
- JWT (jjwt)
- PostgreSQL
- Maven
- Lombok
- Swagger / OpenAPI

---

## 🔒 Authentication Overview

**Access Token**
- Short-lived JWT
- Sent via `Authorization: Bearer <token>` header

**Refresh Token**
- Stored in the database
- Sent via HTTP-only cookie
- Used only to obtain a new access token
- Invalidated on logout or password change

---

## 🌐 API Overview

### `/auth`
Handles authentication and token lifecycle.
- User registration
- Login with email and password
- Access token refresh using refresh token
- Logout (refresh token invalidation)

---

### `/users`
User account management.
- Fetch user profile data
- Update user details
- Change password (invalidates refresh tokens)
- User-specific authorization checks

---

### `/tenants`
Multi-tenant organization management.
- Create and manage tenants
- Invite users to tenants
- Assign tenant-level roles
- Remove users from tenants

---

### `/projects`
Project-level collaboration.
- Create and manage projects inside a tenant
- Assign users to projects
- Enforce project-level permissions
- Track project ownership and creators

---

### `/projects/categories`
Task organization within projects.
- Create, rename, and delete categories
- Ordered category positions
- Automatic position shifting on changes

---

### `/tasks`
Core task management.
- Create, update, and delete tasks
- Assign tasks to users
- Move tasks between categories
- Reorder tasks within categories
- Due dates and status management

---

### `/tasks/{taskId}/items`
Checklist-style task items.
- Add task items with ordered positions
- Update description and completion state
- Reorder items safely
- Delete items with automatic position reindexing