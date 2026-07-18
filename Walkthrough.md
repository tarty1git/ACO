# Walkthrough

This document guides you through setting up, running, testing, and verifying the Financial Message Processing Web Application.

## Prerequisites

- **Java Development Kit (JDK) 21** or higher
- **Apache Maven 3.8+**
- **Docker** and **Docker Compose**
- **Kubernetes (Minikube / k3s)** (optional, for cluster testing)

---

## 1. Local Run and Execution

To run the application locally on your host environment with an in-memory database configuration (H2):

```bash
# Clean previous builds and run test cases
mvn clean test

# Package the application as a standalone runnable jar
mvn package -DskipTests

# Run the springboot application
mvn spring-boot:run
```

Once running, the web application will bind to port `8080`.

- Access **Swagger UI Interactive Dashboard**: `http://localhost:8080/swagger-ui/index.html`
- Access **H2 DB Interactive Console**: `http://localhost:8080/h2-console`
- Access **OpenAPI JSON specification**: `http://localhost:8080/v3/api-docs`

---

## 2. Walkthrough: REST Endpoints Usage

### A. Registering a New Account
- **Endpoint**: `POST /api/auth/register`
- **Payload**:
  ```json
  {
    "username": "financial_user",
    "password": "strongpassword123",
    "email": "user@financial.com"
  }
  ```
- **Response** (on success):
  - Status Code: `201 Created`
  - Body: Complete JSON of user profile mapping (with encrypted password).

### B. Authenticating Login
- **Endpoint**: `POST /api/auth/login`
- **Payload**:
  ```json
  {
    "username": "financial_user",
    "password": "strongpassword123"
  }
  ```
- **Response** (on success):
  - Status Code: `200 OK`
  - Body: `"User authenticated successfully using configured auth mode."`

### C. Processing ISO20022/XML Financial Messages
> **Note**: To use this endpoint, pass basic authentication header or register a user session.

- **Endpoint**: `POST /api/messages/process`
- **Headers**:
  - `Content-Type`: `application/xml`
  - `Authorization`: `Basic <base64 encoded user:pass>` (or active login context)

#### Scenario 1: Standard ISO 20022 Message Processing
- **Input Payload**:
  ```xml
  <?xml version="1.0" encoding="UTF-8"?>
  <Document xmlns="urn:iso:std:iso:20022:tech:xsd:pain.001.001.08">
    <CstmrCdtTrfInitn>
      <GrpHdr>
        <MsgId>ISO-99999</MsgId>
      </GrpHdr>
    </CstmrCdtTrfInitn>
  </Document>
  ```
- **Response Output**:
  - Auto-detected Standard: `ISO20022`
  - Response standard returned: `ISO20022` (specifically, mapping standard status code `ACTC` / accepted technical validation within pain.002.001.10 schema).
  - Body:
    ```xml
    <?xml version="1.0" encoding="UTF-8"?>
    <Document xmlns="urn:iso:std:iso:20022:tech:xsd:pain.002.001.10">
      <CstmrPmtStsRpt>
        <GrpHdr>
          <MsgId>MSG-1718143259</MsgId>
          <CreDtTm>2026-07-18T14:32:59.231</CreDtTm>
        </GrpHdr>
        <OrgnlGrpInfAndSts>
          <OrgnlMsgId>ISO-99999</OrgnlMsgId>
          <OrgnlMsgNmId>Document</OrgnlMsgNmId>
          <GrpSts>ACTC</GrpSts>
        </OrgnlGrpInfAndSts>
      </CstmrPmtStsRpt>
    </Document>
    ```

#### Scenario 2: General XML Financial Message Processing
- **Input Payload**:
  ```xml
  <?xml version="1.0" encoding="UTF-8"?>
  <PaymentInitiation>
    <Header>
      <MessageId>XML-12345</MessageId>
    </Header>
    <Amount>1000.00</Amount>
  </PaymentInitiation>
  ```
- **Response Output**:
  - Auto-detected Standard: `XML`
  - Body:
    ```xml
    <?xml version="1.0" encoding="UTF-8"?>
    <PaymentInitiationResponse>
      <ResponseHeader>
        <MessageId>RESP-1718143259</MessageId>
        <Status>SUCCESS</Status>
        <Timestamp>2026-07-18T14:32:59.231</Timestamp>
      </ResponseHeader>
      <OriginalMessageRoot>PaymentInitiation</OriginalMessageRoot>
    </PaymentInitiationResponse>
    ```
