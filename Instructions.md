# Setup and Deployment Instructions

This document provides deployment guidelines, production build instructions, and testing details for the Financial Message Processing Web Application using Docker, Kubernetes, and Oracle database.

---

## 1. Local Development Build

To build and compile the application manually with in-memory resources:

```bash
# Clean, compile, and run the complete Junit test suite
mvn clean test

# Package into a deployable standalone execution package (.jar file)
mvn package -DskipTests
```

---

## 2. Docker & Containerization Orchestration

The application contains a multi-stage `Dockerfile` to optimize execution size, separate compiling assets from execution layers, and guarantee security.

### Build and Run the Application Separately
```bash
# Build the application image
docker build -t financial-message-app:1.0.0 .

# Run the single image locally
docker run -p 8080:8080 financial-message-app:1.0.0
```

### Complete Stack Deployment with Docker Compose
To run the complete production-grade system including **Oracle database (Oracle-Free-21c)** and **LDAP directory server**:

```bash
# Start all dependencies and the application in the background
docker-compose up -d

# Verify running container health
docker-compose ps

# View execution logs of the application
docker-compose logs -f financial-app
```

---

## 3. Kubernetes Deployment Orchestration

We supply production-grade deployment manifests configured with automatic replication, scalability setups, and self-healing mechanisms via health probes.

### Apply Manifests to Cluster
```bash
# Apply ConfigMap configuration profiles
kubectl apply -f kubernetes-manifests.yaml

# Create database secret for Oracle connection
kubectl create secret generic db-credentials --from-literal=password=Password123

# Verify deployment rollout progress
kubectl rollout status deployment/financial-app-deployment
```

### Verify Running Resources
```bash
# Check running pods
kubectl get pods

# Check exposed service endpoints
kubectl get service financial-app-service
```

---

## 4. Configuration Reference Matrix

You can alter application behaviors dynamically by overriding properties via container environment variables or Kubernetes configmaps:

| Property Name | Allowed Values | Default Value | Description |
|---|---|---|---|
| `app.auth.mode` | `DATABASE` or `LDAP` | `DATABASE` | Switch between native database or LDAP server directory lookup. |
| `spring.datasource.url` | Valid JDBC URL | `jdbc:h2:mem:financialdb` | Oracle / Database Connection URL. |
| `app.auth.ldapUrl` | Valid LDAP URI | `ldap://localhost:8389` | Directory URL. |
| `app.auth.ldapBase` | Valid base DN | `dc=financial,dc=com` | Root directory path. |
