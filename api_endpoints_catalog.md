# STRATA Backend API Endpoints Catalog

This document lists all available REST endpoints of the STRATA backend to assist in Next.js frontend integration.

All relative paths are relative to the root URL (e.g. `http://localhost:8080`).

---

## Authentication & Session Management

### 1. Register User
* **Endpoint:** `POST /api/auth/register`
* **Access:** Public
* **Description:** Register a new user with default role `TENANT`, active subscription `FREE`, and status `ACTIVE`.
* **Request Body:**
  ```json
  {
    "firstName": "John",
    "lastName": "Doe",
    "email": "johndoe@example.com",
    "phone": "+971501234567",
    "password": "Password123"
  }
  ```
* **Success Response (200 OK):**
  ```json
  {
    "success": true,
    "message": "User registered successfully",
    "data": {
      "id": "e30cb703-9d0b-4171-8bc6-52c6f1a8c5eb",
      "firstName": "John",
      "lastName": "Doe",
      "email": "johndoe@example.com",
      "phone": "+971501234567",
      "status": "ACTIVE",
      "organizationId": null,
      "profileImage": null,
      "emailVerified": false,
      "lastLogin": null,
      "roles": ["TENANT"],
      "subscriptionPlan": "FREE"
    },
    "errors": null
  }
  ```

---

### 2. User Login
* **Endpoint:** `POST /api/auth/login`
* **Access:** Public
* **Description:** Validate user credentials and retrieve access & refresh tokens.
* **Request Body:**
  ```json
  {
    "email": "johndoe@example.com",
    "password": "Password123"
  }
  ```
* **Success Response (200 OK):**
  ```json
  {
    "success": true,
    "message": "Login successful",
    "data": {
      "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
      "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
      "tokenType": "Bearer",
      "expiresIn": 3600
    },
    "errors": null
  }
  ```

---

### 3. Rotate Refresh Token
* **Endpoint:** `POST /api/auth/refresh`
* **Access:** Public
* **Description:** Exchange a valid refresh token for a fresh access token and a rotated refresh token.
* **Request Body:**
  ```json
  {
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
  }
  ```
* **Success Response (200 OK):**
  ```json
  {
    "success": true,
    "message": "Token refreshed successfully",
    "data": {
      "accessToken": "newAccessJwToken...",
      "refreshToken": "newRotatedRefreshJwToken...",
      "tokenType": "Bearer",
      "expiresIn": 3600
    },
    "errors": null
  }
  ```

---

### 4. Logout User
* **Endpoint:** `POST /api/auth/logout`
* **Access:** Authenticated (Bearer Token required)
* **Description:** Revoke all session refresh tokens for the authenticated user, logging them out of all devices.
* **Headers:** `Authorization: Bearer <accessToken>`
* **Success Response (200 OK):**
  ```json
  {
    "success": true,
    "message": "Logged out successfully",
    "data": null,
    "errors": null
  }
  ```

---

### 5. Get User Profile
* **Endpoint:** `GET /api/auth/me`
* **Access:** Authenticated (Bearer Token required)
* **Description:** Retrieve current authenticated user profile context.
* **Headers:** `Authorization: Bearer <accessToken>`
* **Success Response (200 OK):**
  ```json
  {
    "success": true,
    "message": "User profile retrieved successfully",
    "data": {
      "id": "e30cb703-9d0b-4171-8bc6-52c6f1a8c5eb",
      "firstName": "John",
      "lastName": "Doe",
      "email": "johndoe@example.com",
      "phone": "+971501234567",
      "status": "ACTIVE",
      "organizationId": null,
      "profileImage": null,
      "emailVerified": false,
      "lastLogin": "2026-06-19T15:32:00",
      "roles": ["TENANT"],
      "subscriptionPlan": "FREE"
    },
    "errors": null
  }
  ```

---

### 6. Update User Profile
* **Endpoint:** `PUT /api/auth/profile`
* **Access:** Authenticated (Bearer Token required)
* **Description:** Modify user basic details.
* **Headers:** `Authorization: Bearer <accessToken>`
* **Request Body:**
  ```json
  {
    "firstName": "Johnny",
    "lastName": "Doe Updated",
    "phone": "+971507654321",
    "profileImage": "https://example.com/avatar.jpg"
  }
  ```
* **Success Response (200 OK):**
  ```json
  {
    "success": true,
    "message": "User profile updated successfully",
    "data": {
      "id": "e30cb703-9d0b-4171-8bc6-52c6f1a8c5eb",
      "firstName": "Johnny",
      "lastName": "Doe Updated",
      "email": "johndoe@example.com",
      "phone": "+971507654321",
      "status": "ACTIVE",
      "organizationId": null,
      "profileImage": "https://example.com/avatar.jpg",
      "emailVerified": false,
      "lastLogin": "2026-06-19T15:32:00",
      "roles": ["TENANT"],
      "subscriptionPlan": "FREE"
    },
    "errors": null
  }
  ```

---

### 7. Change Password
* **Endpoint:** `PUT /api/auth/change-password`
* **Access:** Authenticated (Bearer Token required)
* **Description:** Change password after validating current old password.
* **Headers:** `Authorization: Bearer <accessToken>`
* **Request Body:**
  ```json
  {
    "oldPassword": "Password123",
    "newPassword": "NewPassword789"
  }
  ```
* **Success Response (200 OK):**
  ```json
  {
    "success": true,
    "message": "Password changed successfully",
    "data": null,
    "errors": null
  }
  ```

---

## Agent Verification & Approval

### 8. Submit Agent License Verification
* **Endpoint:** `POST /api/verification/submit`
* **Access:** Authenticated (Bearer Token required)
* **Description:** Submit RERA license information for verification. Status initializes as `PENDING`.
* **Headers:** `Authorization: Bearer <accessToken>`
* **Request Body:**
  ```json
  {
    "reraNumber": "RERA-98765-ABC",
    "licenseDocument": "https://strata.gov.ae/documents/license_98765.pdf"
  }
  ```
* **Success Response (200 OK):**
  ```json
  {
    "success": true,
    "message": "Agent verification submitted successfully",
    "data": null,
    "errors": null
  }
  ```

---

### 9. Approve Agent Verification
* **Endpoint:** `POST /api/verification/{id}/approve`
* **Access:** Admin (Bearer Token with `ADMIN` role required)
* **Description:** Approve an agent verification request. Upgrades the user's role to `AGENT` and maps subscription to `AGENT`.
* **Headers:** `Authorization: Bearer <accessToken>`
* **Path Variables:** `id` (UUID of the AgentVerification record)
* **Success Response (200 OK):**
  ```json
  {
    "success": true,
    "message": "Agent verification approved successfully",
    "data": null,
    "errors": null
  }
  ```

---

### 10. Reject Agent Verification
* **Endpoint:** `POST /api/verification/{id}/reject`
* **Access:** Admin (Bearer Token with `ADMIN` role required)
* **Description:** Reject an agent verification request. Keep user status and roles unchanged.
* **Headers:** `Authorization: Bearer <accessToken>`
* **Path Variables:** `id` (UUID of the AgentVerification record)
* **Success Response (200 OK):**
  ```json
  {
    "success": true,
    "message": "Agent verification rejected successfully",
    "data": null,
    "errors": null
  }
  ```

---

## AI Orchestration & Chat

### 11. AI Query Orchestrate Engine
* **Endpoint:** `POST /api/orchestrate`
* **Access:** Public (Authorization optional)
* **Description:** Central entry point for all natural language real estate query types (search, recommendation, analytics, comparisons).
* **Request Body:**
  ```json
  {
    "query": "Show me 3 bedroom apartments under 5M AED in Downtown"
  }
  ```
* **Success Response (200 OK):** Returns unified `OrchestratorResponse` structure.

---

### 12. Standard AI Chat
* **Endpoint:** `POST /api/chat`
* **Access:** Public (Authorization optional)
* **Description:** Process basic generic chat requests.
* **Request Body:**
  ```json
  {
    "message": "Hello, what DLD transactions happened in Downtown Dubai?"
  }
  ```
* **Success Response (200 OK):** Returns mapped `ChatResponse`.

---

### 13. SSE Streaming AI Chat
* **Endpoint:** `POST /api/chat/stream`
* **Access:** Public (Authorization optional)
* **Description:** Streams conversational response tokens in real-time as Server-Sent Events (SSE).
* **Request Body:** Same as Chat request.
* **Success Response (200 OK):** Content Type: `text/event-stream` returning data packets until `[DONE]`.

---

### 14. Hybrid Natural Language Search
* **Endpoint:** `GET /api/search`
* **Access:** Public (Authorization optional)
* **Description:** Execute hybrid natural language search across transactions database and vector embeddings.
* **Request Parameters:**
  - `q` (string, required): Search query parameter
* **Success Response (200 OK):** Returns list of matched projects or properties.

---

## Analytics

All analytics endpoints are under `/api/analytics` and accessible publicly.

* **`GET /api/analytics/top-communities`**: Fetch list of communities sorted by highest transaction count.
* **`GET /api/analytics/average-price`**: Get double representing overall transaction average price.
* **`GET /api/analytics/community-stats?community=Downtown`**: Detailed statistics summary for a community.
* **`GET /api/analytics/market-trends`**: Returns aggregate values of transactions and average per-sqft price.
* **`GET /api/analytics/top-projects`**: Returns top projects by transaction volume.
* **`GET /api/analytics/bedroom-distribution`**: Lists breakdown of transactions by bedrooms count.
* **`GET /api/analytics/yearly-growth`**: Returns historical yearly average pricing data.
* **`GET /api/analytics/price-trends`**: Lists per-sqft average pricing trend over years.
* **`GET /api/analytics/community-growth`**: Retrieves performance indicators of communities.

---

## DLD Transactions Database

* **`GET /api/transactions`**: Get paginated transactions.
  - Query parameters: `community` (optional), `page` (default 0), `size` (default 20).
* **`GET /api/transactions/{id}`**: Get single transaction details.
