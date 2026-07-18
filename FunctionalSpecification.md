# Functional Specification

This specification documents the business and technical design of the Financial Message Processing Application.

---

## 1. System Overview

The Financial Message Processing system acts as a high-performance, secure backend API middleware that digests incoming multi-format financial message specifications (such as general XML payloads and ISO 20022 message types). The platform logs all interactions, verifies message structure integrity, and issues dynamic status tracking replies matching the client's messaging specification model.

```
       +--------------------------------------------------------+
       |                  Client Application                     |
       +--------------------------------------------------------+
             |                                       ^
             | 1. HTTP XML / ISO20022 Payload         | 4. Sync Reply
             v                                       |
+-----------------------------------------------------------------+
|                       Spring Boot Gateway                       |
|  +-----------------------------------------------------------+  |
|  |                     Spring Security                       |  |
|  |        - Supports DB User lookup                          |  |
|  |        - Supports LDAP Bind auth directory verification   |  |
|  +-----------------------------------------------------------+  |
|                                                                 |
|  +-----------------------------------------------------------+  |
|  |                    Message Core Engine                    |  |
|  |        - Auto-detection standard algorithm                |  |
|  |        - XML structure parsing & schema verification     |  |
|  |        - Response generation (XML/ISO20022)               |  |
|  +-----------------------------------------------------------+  |
+-----------------------------------------------------------------+
             |                                       |
             | 2. Persist Message                    | 3. Query/Write
             v                                       v
+--------------------------+             +------------------------+
|    Oracle Database       |             |   LDAP Directory       |
|    - users table         |             |   - user metadata      |
|    - messages audit logs |             |   - org groups         |
+--------------------------+             +------------------------+
```

---

## 2. Main Functional Components

### 2.1 Multi-Format Message Processing Interface
- **Message Types Accepted**: Extensible standard text XML payloads and specialized ISO 20022 standards (e.g. pain.001, pacs.008, camt.053, etc.).
- **Auto-Detection Algorithm**:
  - Scans tags for namespace properties containing structural strings matching ISO20022 namespace attributes (e.g., `urn:iso:std:iso:20022`) or specific root configurations.
- **Dynamic Reply Engine**:
  - Automatically maps and matches response root and internal configurations.
  - Returns appropriate technical validation acknowledgment matching the dynamic format of the incoming envelope.
- **Persist Audit Trail**:
  - Automatically captures and logs details of the incoming flow (source envelope format, direction, payload string) and outgoing replies within database records.

### 2.2 Security, Registration & Dual Authentication Engine
- **Account Registration Endpoint**: Includes robust schema validation rules ensuring passwords meet minimum length criteria, usernames remain unique, and email specifications conform to official conventions.
- **Configurable Mode-switching Identity Provider**:
  - **DATABASE Authentication Mode**: Validates credentials against BCrypt salted password records persisted on the local database schema.
  - **LDAP Authentication Mode**: Binds credentials to an organization's directory repository via standard protocol definitions (LDAPv3).

---

## 3. Class Structure & High-Level Architecture

The application is structured following the standard Clean Architecture/Layered pattern:

1. **Entities (`com.financial.entity`)**:
   - `User`: Represents database registry user accounts.
   - `FinancialMessage`: Stores message direction (INCOMING/OUTGOING), message format (XML/ISO20022), timestamp, and actual XML payload.
2. **Repositories (`com.financial.repository`)**:
   - `UserRepository`: Interface mapping native JPA queries.
   - `FinancialMessageRepository`: Standard CRUD operation mappings.
3. **Services (`com.financial.service`)**:
   - `FinancialMessageService`: Encapsulates validation and reply generation logic.
   - `UserService`: Manages secure account creation, registration limits, and field validation.
   - `CustomUserDetailsService`: Links spring framework security filters to database persistence.
4. **Controllers (`com.financial.controller`)**:
   - `AuthController`: Handles registration and login authentication REST endpoints.
   - `FinancialMessageController`: Accepts financial messages and produces response structures.
5. **Configuration (`com.financial.config`)**:
   - `SecurityConfig`: Manages security layer contexts, basic auth rules, and binds database/LDAP providers depending on properties.
   - `AuthProperties`: Encapsulates customizable key values dynamically injected from system properties or YAML configuration.
   - `OpenApiConfig`: Exports swagger interface interactive capabilities.
