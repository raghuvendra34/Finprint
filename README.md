# FinPrint — Credit Card & BNPL Hidden-Fee X-Ray

**GenAI reads the 20-page MITC fine print. Deterministic Java `BigDecimal` math exposes the debt trap.**

## Why FinPrint?
Borrowers routinely fall into multi-year debt traps hidden inside dense credit card & BNPL terms (grace-period forfeiture on partial payments, 42%+ daily compounding APR, 18% GST on finance charges, and tiered late fees). FinPrint separates **unstructured document extraction** (Apache PDFBox + Gemini Structured JSON) from **financial computation** (Java 21 `BigDecimal`, 95% JaCoCo instruction coverage) so zero numbers are ever hallucinated.

## Architecture ($0 AWS Always Free Serverless)
`React + Bootstrap + Recharts (AWS Amplify)` → `HTTPS Lambda Function URL` → `Java 21 Spring Boot 3 REST API (AWS Lambda ARM64 + Web Adapter + SnapStart)` → `Apache PDFBox + Gemini API` & `Amazon DynamoDB (30-day TTL)`

## Key Engineering Highlights
- **Strict TDD Backend (95% Instruction / 85% Branch Coverage):** 28 JUnit 5 parameterized unit tests, Mockito repository tests, and `@WebMvcTest` integration specs.
- **Zero-Hallucination Guardrails:** Gemini returns strict `application/json` validated via Jakarta Bean Validation (`@DecimalMin`/`@DecimalMax`) before reaching the deterministic `PayoffSimulator`.
- **Interactive Escape-the-Trap UI:** React + TypeScript + React Bootstrap + Recharts + Zod schema validation + Vitest specs.
- **Infrastructure as Code:** One-command serverless deployment via `template.yaml` (AWS SAM) and `amplify.yml`.

## Local Quickstart
```bash
# 1. Run Backend API + Swagger UI (http://localhost:8080/swagger-ui.html)
cd finprint-api && mvn test && mvn spring-boot:run

# 2. Run Frontend UI (http://localhost:5173)
cd finprint-web && npm install && npm test && npm run dev

