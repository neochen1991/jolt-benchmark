# Payment Transaction Spring Boot Implementation Plan

> **For Claude:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Create a runnable Spring Boot payment transaction backend with realistic benchmark review targets.

**Architecture:** Build a Maven Spring Boot service with REST controllers, DTOs, JPA entities, repositories, services, and integration tests. Keep the code compact but domain-complete enough for payment review evaluation.

**Tech Stack:** Java 17, Spring Boot 3, Maven, Spring Web, Spring Data JPA, Validation, H2, JUnit 5, MockMvc.

---

### Task 1: Project Skeleton and Failing Tests

**Files:**
- Create: `pom.xml`
- Create: `src/test/java/com/joltbenchmark/payment/PaymentFlowIntegrationTest.java`
- Create: `src/test/resources/application-test.yml`

**Steps:**
1. Add Maven dependencies and test configuration.
2. Add integration tests for payment creation, confirmation, idempotency, insufficient funds, refund, and webhook handling.
3. Run `mvn test`.
4. Expected: tests fail because the Spring Boot application and endpoints do not exist yet.

### Task 2: Domain Model and Repositories

**Files:**
- Create JPA entities under `src/main/java/com/joltbenchmark/payment/domain`.
- Create enums under `src/main/java/com/joltbenchmark/payment/domain`.
- Create repositories under `src/main/java/com/joltbenchmark/payment/repository`.

**Steps:**
1. Implement merchant, account, payment order, payment transaction, refund order, risk record, webhook event, and idempotency record entities.
2. Implement repository interfaces.
3. Run `mvn test`.

### Task 3: DTOs, Services, Controllers, and Seed Data

**Files:**
- Create DTOs under `src/main/java/com/joltbenchmark/payment/api/dto`.
- Create controllers under `src/main/java/com/joltbenchmark/payment/api`.
- Create services under `src/main/java/com/joltbenchmark/payment/service`.
- Create application class and seed data.

**Steps:**
1. Implement payment, refund, account, webhook, risk, and idempotency services.
2. Implement REST controllers.
3. Seed demo merchants and accounts.
4. Run `mvn test`.
5. Expected: all tests pass.

### Task 4: Final Verification

**Steps:**
1. Run `mvn test`.
2. Run `mvn -q -DskipTests package`.
3. Inspect `git status --short`.
