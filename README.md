<div align="center">

# Mamo Pay: Distributed Payment Switch & Ledger Engine

**Append-Only Double-Entry Ledger · Orchestrated Saga Switch · ISO 8583 & PCI-Vault**

<p align="center">
  <img src="https://img.shields.io/badge/Java%2025%20LTS-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 25"/>
  <img src="https://img.shields.io/badge/Spring%20Boot%204.2-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" alt="Spring Boot 4.2"/>
  <img src="https://img.shields.io/badge/PostgreSQL%20ACID-4169E1?style=for-the-badge&logo=postgresql&logoColor=white" alt="PostgreSQL"/>
  <img src="https://img.shields.io/badge/Apache%20Kafka-231F20?style=for-the-badge&logo=apachekafka&logoColor=white" alt="Apache Kafka"/>
  <img src="https://img.shields.io/badge/Redis%20Idempotency-DC382D?style=for-the-badge&logo=redis&logoColor=white" alt="Redis"/>
  <img src="https://img.shields.io/badge/jPOS%20ISO%208583-0F172A?style=for-the-badge&logo=visa&logoColor=white" alt="jPOS ISO 8583"/>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Ledger%20·%20Zero--Sum%20Append--Only-10B981?style=flat-square" alt="Double-Entry Ledger"/>
  <img src="https://img.shields.io/badge/Concurrency%20Target%20·%201%2C000%20Tx%2Fs-06B6D4?style=flat-square" alt="Concurrency Target"/>
  <img src="https://img.shields.io/badge/Consistency%20·%20Saga%20%2B%20VOID%20Rollback-3B82F6?style=flat-square" alt="Saga Orchestration"/>
  <img src="https://img.shields.io/badge/Webhooks%20·%20HMAC%20SHA--256-F97316?style=flat-square" alt="HMAC Webhooks"/>
  <img src="https://img.shields.io/badge/Runtime%20·%20Spring%20Framework%207.1-A855F7?style=flat-square" alt="Spring Framework 7.1"/>
  <img src="https://img.shields.io/badge/Status%20·%20Sprint%201%20Active-EC4899?style=flat-square" alt="Build Status"/>
</p>
</div>

---

**Mamo Pay** is a fault-tolerant, concurrent payment switch engineered from scratch in **Java 25** and **Spring Boot 4.2** (Spring Framework 7.1, no Lombok). It combines an **edge Redis idempotency layer**, an **orchestrated Saga state machine**, an **append-only PostgreSQL double-entry ledger**, **asynchronous Kafka webhook delivery** with HMAC SHA-256 signing, an **isolated PCI-Vault**, and **jPOS ISO 8583** binary banking translation.

---

## How It Works

Payment infrastructure fails under two conditions: concurrent race conditions that corrupt balances (double-spends) and partial network failures across distributed services (e.g., a bank authorizes a charge, but the local ledger crashes before committing).

Mamo Pay enforces financial correctness through five core mechanisms:

- **Edge Idempotency & Gateway Validation (`gateway/`):** Validates merchant API keys, enforces strict currency/amount invariants, generates cryptographically secure `order_id` identifiers, and caches `Idempotency-Key` states in Redis to block duplicate network retries before they hit the switch.
- **Append-Only Double-Entry Ledger (`ledger/`):** Never mutates a balance column in place. Every financial movement appends immutable debit and credit rows across `accounts`, `transactions`, and `entries` inside a single `@Transactional` boundary with PostgreSQL row-level locking (`SELECT ... FOR UPDATE`).
- **Orchestrated Saga & Compensating Rollbacks (`switch/`):** Drives each payment through a deterministic state machine (`INITIATED → AUTHORIZED → CAPTURED`). If ledger persistence fails after bank authorization, the orchestrator publishes a compensating `VOID` event to reverse the upstream hold.
- **Decoupled Event Streaming (`webhooks/`):** Publishes `PaymentCaptured` events to Apache Kafka so slow or unreachable merchant endpoints never block the core switch. An independent consumer dispatches HTTP POST webhooks signed with HMAC SHA-256.
- **PCI Isolation & ISO 8583 Translation (`vault/`, `bank/`):** Isolates raw 16-digit PANs in a dedicated PCI-Vault database behind internal tokens and uses `jPOS` to pack/unpack bitmap-driven ISO 8583 binary frames against a local bank simulator.

---

## Architecture

```mermaid
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#ffffff', 'primaryTextColor': '#000000', 'primaryBorderColor': '#000000', 'lineColor': '#000000', 'clusterBkg': '#ffffff', 'clusterBorder': '#000000'}}}%%
graph LR
    M["&laquo;client&raquo;<br>Merchant Server"]
    GW["&laquo;gateway&raquo;<br>API Gateway<br>Spring WebMVC + Security 7"]
    RD["&laquo;cache&raquo;<br>Redis<br>Idempotency Layer"]

    subgraph CORE ["Core Payment Switch"]
        SG["&laquo;orchestrator&raquo;<br>Saga State Machine<br>INITIATED / AUTH / CAPTURED"]
        LD["&laquo;ledger&raquo;<br>Double-Entry Service<br>PostgreSQL + Row Locks"]
    end

    PCI["&laquo;vault&raquo;<br>PCI-Vault<br>Isolated PAN Store"]
    ISO["&laquo;protocol&raquo;<br>jPOS Adapter<br>ISO 8583 Binary"]
    BK["&laquo;external&raquo;<br>Bank Simulator"]
    KF["&laquo;broker&raquo;<br>Apache Kafka<br>PaymentCaptured / VOID"]
    WH["&laquo;consumer&raquo;<br>Webhook Dispatcher<br>HMAC SHA-256"]

    M -->|"POST /v1/orders"| GW
    GW <-->|"Check/Lock Key"| RD
    GW --> SG
    SG -->|"Tokenize PAN"| PCI
    SG -->|"Auth / Void"| ISO
    ISO <-->|"Binary Frame"| BK
    SG -->|"ACID Debit/Credit"| LD
    SG -->|"Publish Event"| KF
    SG -.->|"Ledger Crash -> VOID"| KF
    KF --> WH
    WH -->|"Signed POST"| M

    classDef uml fill:#ffffff,stroke:#000000,stroke-width:1.5px,color:#000000;
    class M,GW,RD,SG,LD,PCI,ISO,BK,KF,WH uml;

```

### Built With

| Component | Tools & Libraries | Role |
| --- | --- | --- |
| **Runtime & Web** | Java 25 LTS (`record` DTOs), Spring Boot `4.2.0`, Spring WebMVC | Modular HTTP gateway, native validation, zero-Lombok codebase |
| **Ledger Storage** | PostgreSQL, Spring Data JPA (Hibernate), `@Transactional` | Append-only double-entry schema with pessimistic row-level locks |
| **State & Idempotency** | Spring State Machine, Redis (Docker) | Saga lifecycle orchestration, compensating rollbacks, retry deduplication |
| **Event Streaming** | Apache Kafka (Docker), Spring Kafka | Decoupled `PaymentCaptured` and `VOID` event propagation |
| **Security & Vault** | Spring Security `7.2`, HMAC SHA-256, Isolated PostgreSQL | Merchant API key authentication, webhook signatures, PAN tokenization |
| **Banking Protocol** | `jPOS` (ISO 8583) | Bitmap-driven binary message packing/unpacking against bank simulator |

---

## Mathematical Invariants & State Semantics

### 1. Double-Entry Conservation Law

For every committed transaction $t \in \mathcal{T}$ consisting of ledger entries $E_t$, the sum of signed amounts must equal zero (no funds created or destroyed):

$$\sum_{e \in E_t} s(e) \cdot a(e) = 0, \qquad s(e) \in \{+1\ (\text{CREDIT}),\ -1\ (\text{DEBIT})\}, \quad a(e) \in \mathbb{Z}_{>0}$$

All monetary values $a(e)$ are stored in **minor integer units** (e.g., paise / cents) to eliminate IEEE-754 floating-point drift. Account balance at time $\tau$ is a deterministic projection over immutable entries:

$$B(u, \tau) = \sum_{\substack{e \in E(u) \\ \text{ts}(e) \le \tau}} s(e) \cdot a(e)$$

### 2. Idempotency & Saga Compensation

* **Idempotency:** For any request $r$ with key $k$ and payload hash $h(r)$, concurrent or repeated calls within TTL window $\Delta t$ resolve to the exact stored response $R(k)$ without re-executing downstream state transitions.
* **Compensation:** If $\text{State}(t) = \text{AUTHORIZED}$ and $\text{Commit}_{\text{Ledger}}(t)$ throws an exception, the orchestrator transitions $t \to \text{VOID\_PENDING}$ and emits a compensating ISO 8583 reversal (`0400` / `VOID`) to restore bank-side consistency.

---

## Verification & Stress-Test Targets

Benchmarks will be populated as each sprint merges into `main`.

| Verification Suite | Target Metric | Scope | Status |
| --- | --- | --- | --- |
| **Gateway Validation** | 100% malformed payload rejection | JUnit 6 + `MockMvc` (`/v1/orders`) | *In Progress (Sprint 1)* |
| **Double-Spend Stress Test** | 1,000 concurrent tx · **0** balance drift | PostgreSQL row-level locking (`FOR UPDATE`) | *Scheduled (Sprint 2)* |
| **Webhook Throughput & Auth** | Decoupled async delivery · 100% HMAC match | Kafka consumer + merchant mock server | *Scheduled (Sprint 3)* |
| **Saga Fault Injection** | 100% automated `VOID` on simulated DB crash | Saga orchestrator + Redis idempotency | *Scheduled (Sprint 4)* |
| **ISO 8583 Round-Trip** | Valid bitmap pack/unpack + PAN isolation | `jPOS` simulator + isolated PCI-Vault | *Scheduled (Sprint 5)* |

---

## 60-Day Build Roadmap (Competitive Collaboration)

Built by two engineers at **2 hours/day** using an **Alternating Merge Protocol**: both developers branch off `main` and implement the identical module independently each day, conducting side-by-side PR reviews for ACID compliance, concurrency safety, and code cleanliness (Odd days: Dev A leads merge; Even days: Dev B leads merge; Sprint-end Merge Clashes on Days 12, 24, 36, 48, 60).

| Sprint | Days | Module | Core Deliverables |
| --- | --- | --- | --- |
| **Sprint 1** | 1–12 | **API Gateway Foundation** | Spring Boot 4.2 setup, `/v1/orders`, strict DTO validation, secure `order_id`, JUnit 6 suite |
| **Sprint 2** | 13–24 | **Double-Entry Ledger** | PostgreSQL append-only schema, `@Transactional` atomicity, 1,000-concurrency stress test |
| **Sprint 3** | 25–36 | **Kafka & Webhooks** | Dockerized Kafka, `PaymentCaptured` producer, decoupled consumer, HMAC SHA-256 signing |
| **Sprint 4** | 37–48 | **Saga & Idempotency** | Saga state machine, automated `VOID` rollback on ledger crash, Redis edge deduplication |
| **Sprint 5** | 49–60 | **Banking Core & PCI** | Spring Security API keys, isolated PCI-Vault tokenization, jPOS ISO 8583 simulator routing |

---

## Repository Structure

```text
mamo-pay-core/
├── docker-compose.yml                  # PostgreSQL (Ledger + PCI-Vault), Apache Kafka, Redis
├── pom.xml                             # Maven build (Java 25, Spring Boot 4.2.0)
├── src/
│   ├── main/
│   │   ├── java/com/mamopay/
│   │   │   ├── MamoPayApplication.java # Application entry point
│   │   │   ├── gateway/                # /v1/orders controller, validation, API key filters
│   │   │   ├── idempotency/            # Redis key locking & response replay interceptor
│   │   │   ├── orchestrator/           # Saga state machine & compensating VOID handlers
│   │   │   ├── ledger/                 # Append-only Accounts, Transactions, Entries & locks
│   │   │   ├── webhook/                # Kafka producer/consumer & HMAC SHA-256 signer
│   │   │   ├── vault/                  # Isolated PCI-Vault PAN tokenization service
│   │   │   └── iso8583/                # jPOS binary packer/unpacker & simulator client
│   │   └── resources/
│   │       └── application.yml         # Externalized Spring Boot 4 YAML configuration
│   └── test/
│       └── java/com/mamopay/           # JUnit 6 unit, MockMvc, and 1,000-tx concurrency tests
└── docs/                               # 60-day build plan & architecture notes

```

---

## Quickstart

```bash
# 1. Clone the repository
git clone [https://github.com/Asmit159/mamo-pay-core.git](https://github.com/Asmit159/mamo-pay-core.git)
cd mamo-pay-core

# 2. Start infrastructure services (required from Sprint 2 onwards)
docker compose up -d

# 3. Run unit & integration tests
./mvnw clean test

# 4. Boot the API Gateway (http://localhost:8080)
./mvnw spring-boot:run

```
