# School ERP — Full Stack Multi-Tenant Microservices

Built according to the **School ERP: Full Stack Development Guide** using:
- **Backend:** Java 21, Spring Boot 4.1.0, Spring Framework 7, Spring Cloud 2025.1.5 (Gateway WebFlux), Virtual Threads
- **Data & Multi-tenancy:** PostgreSQL 17 (database-per-service, Flyway migrations, Row-Level Security via `TenantTransactionManager`), Redis 8
- **Messaging:** Apache Kafka 4.1.0 with Transactional Outbox & Idempotent Consumers
- **Identity & Security:** Keycloak 26.3 (OIDC + PKCE), Spring Security OAuth2 Resource Server (`tenant_id` & `realm_access.roles` claims)
- **Web Frontend:** React 19, TypeScript, Vite, React Router, TanStack Query, React Hook Form + Zod, Material UI, `keycloak-js`
- **Mobile App:** React Native (Expo + TypeScript) for Driver & Parent/Teacher workflows
- **Observability & DevOps:** Zipkin 3, Prometheus, Grafana, Docker Compose, Kubernetes manifests, Jenkinsfile

## Repository Layout
```
school-erp/
  backend/
    pom.xml
    libs/
      common-web/        # RFC 7807 ProblemDetail error handling, pagination
      common-security/   # Keycloak JWT converter, TenantContext, SchoolAccess, TenantTransactionManager
      common-events/     # DomainEvent envelope, Outbox entity & publisher, ProcessedEvent idempotency
    services/
      api-gateway/           (8080)
      tenant-service/        (8081)
      user-service/          (8082)
      student-service/       (8083)
      admission-service/     (8084)
      academic-service/      (8085)
      attendance-service/    (8086)
      fee-service/           (8087)
      exam-service/          (8088)
      transport-service/     (8089)
      hr-service/            (8090)
      communication-service/ (8091)
      library-service/       (8092)
      reporting-service/     (8093)
      audit-service/         (8094)
  web/                   # React + TypeScript + Vite + MUI
  mobile/                # React Native (Expo)
  deploy/                # Docker Compose, Keycloak realm, Postgres init, K8s, Jenkinsfile
```

## Quick Start
1. **Start infrastructure:**
   ```bash
   docker compose -f deploy/docker-compose.yml up -d
   ```
2. **Build & test backend:**
   ```bash
   mvn -f backend/pom.xml test
   ```
3. **Run a service (e.g., api-gateway & tenant-service):**
   ```bash
   mvn -f backend/services/api-gateway/pom.xml spring-boot:run
   mvn -f backend/services/tenant-service/pom.xml spring-boot:run
   ```
4. **Run React web app:**
   ```bash
   cd web && npm install && npm run dev
   ```
