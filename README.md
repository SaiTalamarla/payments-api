# Payment Transaction API

A Spring Boot REST API simulating a UPI/IMPS payment transaction system.
Built as the **Week 1 foundation project** for AI-first learning — you will rewrite this in FastAPI as your first Python exercise.

---

## Tech Stack

- Java 17 + Spring Boot 3.2
- Spring Data JPA + H2 (in-memory, zero setup)
- Bean Validation
- Lombok

---

## Run It (30 seconds)

```bash
./mvnw spring-boot:run
```

That's it. H2 starts in memory. Sample data loads automatically.

- API base: `http://localhost:8080/api/v1/transactions`
- H2 Console: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:paymentdb`)

---

## API Endpoints

### Create Transaction
```
POST /api/v1/transactions
Content-Type: application/json

{
  "amount": 5000.00,
  "currency": "INR",
  "senderId": "user@okaxis",
  "receiverId": "merchant@oksbi",
  "type": "UPI",
  "description": "Payment for electronics"
}
```

### Get by ID
```
GET /api/v1/transactions/1
```

### Get by Reference ID
```
GET /api/v1/transactions/ref/TXN-UPI-001
```

### Get all transactions for a user
```
GET /api/v1/transactions/user/user@okaxis
```

### Get by status
```
GET /api/v1/transactions?status=PENDING
```

### Update status (state machine enforced)
```
PATCH /api/v1/transactions/TXN-IMPS-002/status
Content-Type: application/json

{
  "status": "SUCCESS"
}
```

### Get by date range
```
GET /api/v1/transactions/range?from=2026-01-01T00:00:00&to=2026-12-31T23:59:59
```

---

## Transaction States

```
INITIATED → PENDING → SUCCESS → REVERSED
INITIATED → FAILED
PENDING   → FAILED
```

Invalid transitions return 400 with a clear error message.

---

## What This Project Deliberately Does NOT Have
*(Your "AI missed X" log starts here)*

These are production gaps — intentionally left out for you to discover and document:

1. **No authentication** — any caller can create or modify any transaction
2. **No idempotency key** — submitting the same request twice creates two transactions
3. **No audit log** — who changed a status and when? No record.
4. **No amount limit validation** — can you send ₹999,999,999?
5. **No currency validation** — "XYZ" is accepted as a valid currency
6. **No rate limiting** — 10,000 requests/second? Sure.
7. **No async processing** — real payment systems don't process inline
8. **No notification** — sender/receiver have no idea what happened

---

## Week 1 Exercise Instructions

### Day 1
Paste `TransactionController.java` into Claude Code with this prompt:
> "Rewrite this Spring Boot REST controller in FastAPI. Add Python type hints. For every annotation or pattern that has no direct Python equivalent, explain what you used instead and why."

Read the output like a code reviewer. Don't run it yet.

### Day 2
Run the FastAPI version. Then deliberately break it:
- Send a negative amount
- Send missing required fields
- Send an invalid status

Fix each failure without AI.

### Day 3
Ask Claude Code:
> "What would a senior Python engineer change about this FastAPI code? Focus on production readiness."

Apply 2 changes. Note what surprised you.

### Day 4
Write your first "AI missed X" entry:
> "When rewriting the Spring Boot controller to FastAPI, AI missed _______ because _______. A Java/enterprise engineer would never ship without this because _______."

### Day 5 / Weekend
Implement one of the 8 missing production features listed above — in the FastAPI version, not Spring Boot. Your choice which one.

---

## Project Purpose

This project exists as a **translation target** — not a production system. Every design decision here mirrors real fintech patterns (UPI reference IDs, status state machines, sender/receiver model) so your FastAPI rewrite feels meaningful, not synthetic.

By end of Week 1, you will have:
- A running FastAPI service with the same endpoints
- Your first "AI missed X" log entries
- One production gap closed that AI didn't think to mention
