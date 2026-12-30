O problema foi que, ao copiar da resposta anterior, os blocos de código internos (```) fecharam o bloco principal antes da hora, fazendo com que o resto do texto fosse copiado como texto comum já renderizado em vez de código Markdown puro (perdendo tabelas, listas, cabeçalhos `#` e blocos `text`/`bash`).

Para você conseguir copiar 100% íntegro sem que os blocos internos quebrem o botão de copiar, estou enviando abaixo usando **cerca de quatro crases (` ```` `)** por fora. É só clicar no botão de copiar no canto superior direito do bloco e colar direto no seu `README.md`:

````markdown
# Avy — Livestock Batch Management & Financial Ledger Platform

![Kotlin](https://img.shields.io/badge/Kotlin-2.0+-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![Architecture](https://img.shields.io/badge/Architecture-Hexagonal%20%2B%20Clean-00C853?style=for-the-badge)
![MVI](https://img.shields.io/badge/Pattern-MVI%20%2B%20Orchestrators-FF6D00?style=for-the-badge)
![Firebase](https://img.shields.io/badge/Firebase-Auth%20%7C%20Firestore-FFCA28?style=for-the-badge&logo=firebase&logoColor=black)

**Avy** is a native Android application engineered for high-precision operational and financial management of livestock production batches. Built as a showcase of modern mobile software architecture, it enforces strict domain isolation, immutable financial ledger mechanics, offline-first resilience, and decoupled presentation state management.

---

## 🎯 Architectural Philosophy & Design Goals

Avy was architected from the ground up to eliminate common pitfalls in mobile engineering—such as bloated ViewModels, framework leakage into business rules, floating-point financial inaccuracies, and tightly coupled feature modules.

* **Zero Framework Leakage:** The `:domain` module is pure Kotlin. It has zero knowledge of Android SDKs, Jetpack Compose, or Firebase. Infrastructure can be swapped without touching a single line of business logic.
* **Strict Feature Decoupling:** Feature modules (`:feature:*`) cannot depend on one another. Inter-feature navigation is inverted and orchestrated exclusively at the composition root (`:app`) via type-safe routing callbacks.
* **Separation of Transient UI State vs. Domain State:** By introducing **State Orchestrators** alongside MVI `ViewModels`, form inputs, modal states, and local validations are isolated from reactive domain streams.
* **Offline-First Optimistic Persistence:** Designed for rural field operations with intermittent connectivity, write operations commit locally without blocking on server acknowledgments.

---

## 🏛️ System Architecture & Dependency Topology

The codebase implements **Hexagonal Architecture (Ports & Adapters)** layered over **Clean Architecture** principles. All source code dependencies point strictly inward toward `:domain`.

### Module Dependency Graph

```text
                  ┌───────────────────────────────────────┐
                  │                 :app                  │
                  │ (Composition Root & Nav Orchestrator) │
                  └───────────────────┬───────────────────┘
                                      │ wires all
         ┌────────────────────────────┼────────────────────────────┐
         ▼                            ▼                            ▼
┌─────────────────┐          ┌─────────────────┐          ┌─────────────────┐
│   :feature:*    │          │     :infra      │          │      :data      │
│ (UI / MVI /     │          │ (Firebase / PDF │          │ (Repositories / │
│  Orchestrators) │          │    Adapters)    │          │  DTOs / ACL)    │
└────────┬────────┘          └────────┬────────┘          └────────┬────────┘
         │                            │                            │
         ├──────────────┐             └──────────────┬─────────────┘
         ▼              ▼                            ▼
┌─────────────────┐  ┌──────────────────────────────────────────────────────┐
│      :core      │  │                       :domain                        │
│ (Design System, │  │        (Entities, Domain Ports, Use Cases)            │
│  Routes, Money) │  └──────────────────────────────────────────────────────┘
└─────────────────┘
```

### Multi-Module Breakdown

| Module | Architectural Layer | Responsibilities & Boundaries |
| :--- | :--- | :--- |
| **`:domain`** | Core / Enterprise Rules | Pure Kotlin entities, business invariants, repository interfaces (**Inbound/Outbound Ports**), and atomic `UseCases` (`auth`, `placement`, `rearing`, `outflow`, `yield`). |
| **`:data`** | Interface Adapters | Repository implementations, Data Transfer Objects (DTOs), and bidirectional Mappers acting as an **Anti-Corruption Layer (ACL)** between external schemas and domain models. |
| **`:infra`** | Frameworks & Drivers | Concrete adapters for **Firebase Auth**, **Cloud Firestore** remote data sources, and the native Android **`PdfDocument`** rendering engine (`PdfEngineImpl`). |
| **`:core`** | Shared Kernel | Material 3 Design System components (partial Atomic Design), type-safe navigation route definitions, and integer-based monetary formatters. |
| **`:feature:auth`** | Presentation | Splash session observer, onboarding flow, registration, login, and email verification gatekeeping. |
| **`:feature:main`** | Presentation | Executive batch dashboard combining real-time `Batch` streams with calculated `BatchTotals`, dynamic filtering, and search. |
| **`:feature:placement`** | Presentation | Atomic batch initialization workflow, custom species configuration, and initial capital allocation. |
| **`:feature:rearing`** | Presentation | Daily operational ledger: cost entry pills, mortality/loss tracking, flock arrivals, extra income, and audit history. |
| **`:feature:outflow`** | Presentation | Batch liquidation, final sale recording, status transition, and net yield calculation. |
| **`:app`** | Composition Root | Dependency injection wiring (Hilt), global `NavHost` graphs, and cross-feature navigation decoupling. |

---

## 🧩 Presentation Layer: MVI + State Orchestrator Pattern

To prevent `ViewModels` from becoming monolithic state machines polluted with text-field changes and dialog flags, Avy splits presentation responsibilities into two distinct layers:

1. **Contract (`UiState`, `UiEvent`, `UiEffect`):** Enforces unidirectional data flow (UDF). States are immutable snapshots; side effects (navigation, snackbars, PDF file intents) are emitted via single-consumption streams.
2. **State Orchestrator:** Screens with complex forms or multi-step modals delegate transient UI state and synchronous input validation to a dedicated `*Orchestrator` (e.g., `PlacementOrchestrator`, `RearingOrchestrator`, `RegisterOrchestrator`).
3. **ViewModel:** Remains lean, stateless regarding UI ephemera, and focused exclusively on executing `UseCases` and transforming domain `Flows` into `UiState`.

---

## 🗄️ Domain Invariants & Financial Ledger Engineering

Avy treats livestock management as an auditable financial ledger rather than a simple CRUD app.

### Core Business Rules & Guarantees

* **Zero Floating-Point Arithmetic:** All monetary values are stored and computed strictly in cents as `Long` integers; all timestamps are persisted as UTC epoch milliseconds (`Long`).
* **Append-Only Cost Audit Trail:** Modifying an existing cost entry never mutates the historical record in place. Instead, the system appends a new `CostEntry` and marks the prior entry as superseded (`replacedEntryId`), preserving a complete audit trail while excluding superseded entries from `BatchTotals`.
* **Herd Integrity Invariant:**

$$\text{Live Headcount} = \text{Initial Placement} + \sum \text{Arrivals} - \sum \text{Losses}$$

  The domain strictly rejects mortality/loss entries exceeding the current live headcount. Final batch sales close the lifecycle without distorting historical mortality metrics.

* **Net Yield Computation:**

$$\text{Net Result} = \text{Gross Sale} + \sum \text{Extra Income} - \text{Total Accumulated Cost}$$

* **Diacritic & Case-Insensitive Deduplication:** Cost item catalog entries (`CostItem`) are normalized prior to persistence to prevent duplicate expense categories within the same animal species.
* **Atomic Batch Creation:** Batch initialization writes the root `Batch` aggregate and all `InitialCost` entries within a single Firestore write batch to guarantee data consistency.

### Multi-Tenant Firestore Hierarchy

Data access is strictly partitioned per authenticated producer (`uid`) and enforced via security rules:

```text
users/{uid}/
├── animalTypes/{id}               # Producer-defined and default species
├── costItems/{id}                 # Reusable expense catalog ("pills")
└── batches/{batchId}              # Batch aggregate root, status & sale summary
    └── entries/{entryId}          # Sub-collection ledger (costs, losses, arrivals, income)
```

---

## 📂 Package Structure

```text
io.avy
├── app/
│   ├── di/                        # Root Hilt modules & UseCase providers
│   └── navigation/                # Type-safe NavGraphs & cross-feature routing
├── core/                          # Design System, shared UI primitives, Money utilities
├── domain/
│   └── <bounded-context>/         # auth | placement | rearing | outflow | yield
│       ├── entity/                # Pure domain models & invariants
│       ├── port/                  # Repository & service interfaces
│       └── usecase/               # Single-responsibility business operations
├── data/
│   └── <bounded-context>/
│       ├── model/                 # Persistence DTOs
│       ├── mapper/                # Anti-Corruption Layer mappers
│       ├── di/                    # Repository bindings
│       └── *RepositoryImpl.kt     # Port implementations
├── infra/
│   ├── firebase/
│   │   ├── auth/                  # FirebaseAuthRemoteDataSource
│   │   └── firestore/             # Domain-segmented Firestore data sources
│   └── pdf/                       # Native Android PdfDocument engine (PdfEngineImpl)
└── feature/
    └── <feature-name>/            # auth | main | placement | rearing | outflow
        ├── contract/              # UiState, UiEvent, UiEffect
        ├── orchestrator/          # Transient UI & form validation state holders
        ├── viewmodel/             # Reactive state reducers
        └── ui/                    # Composable screens & Atomic components
```

---

## ✨ Key Product Capabilities

* **Verified Onboarding & Session Gatekeeping:** Automated session observer routing verified users directly to the operational dashboard while restricting unverified accounts.
* **Custom Species & Batch Setup:** Flexible configuration for any livestock category with initial headcount, average weight, target cycle duration, and upfront capital costs.
* **Rapid Ledger Operations:** One-tap expense logging via reusable cost pills, batch movement tracking (losses/arrivals), and non-operational revenue entries.
* **Native PDF Financial Statements:** Generates structured, multi-section batch performance reports directly on-device via `PdfEngineImpl` and exports via Android's Storage Access Framework.

---

## 🚀 Getting Started

### Prerequisites

* **Android Studio** Ladybug (2024.2.1) or newer
* **JDK 17+**
* **Android SDK** targeting API 35 (Min SDK 26)
* A configured **Firebase Project**

### Setup Instructions

1. **Clone the repository:**

   ```bash
   git clone [https://github.com/Avenor-Paiva-Neto/avy-android-.git](https://github.com/Avenor-Paiva-Neto/avy-android-.git)
   cd avy-android-
   ```

2. **Configure Firebase:**
   * Create a project in the [Firebase Console](https://console.firebase.google.com/).
   * Enable **Authentication** (Email/Password sign-in provider).
   * Enable **Cloud Firestore** in production mode.
   * Register an Android app matching the project's `applicationId`, download `google-services.json`, and place it in the `app/` directory.

3. **Build & Run:**
   * Open the project in Android Studio, allow Gradle + KSP synchronization to complete, and deploy to an emulator or physical device.

---

## 🗺️ Architectural Roadmap & Technical Debt Tracking

Transparency is a core pillar of good architecture. The following enhancements are tracked for upcoming iterations:

- [ ] **Automated Test Suite:** Unit tests covering `:domain` use cases and invariants, `:data` ACL mappers, and `:feature` MVI state transitions.
- [ ] **Orchestrator Standardization:** Migrate internal state from `CostSheet` and `MovementSheet` bottom sheets into dedicated Orchestrators for 100% presentation consistency.
- [ ] **Fixed-Cost Amortization Engine:** Proportional dilution of shared farm overhead and capital investments across concurrent active batches.
- [ ] **Domain Access Policy Enforcement:** Propagate `User.canAccessOperationalModules()` checks across all operational ViewModels and implement password recovery flows.
- [ ] **Centralized Monetary Parsing:** Consolidate remaining currency string-to-cents parsing inside `:core` (`Money`) to eliminate duplication in `PlacementOrchestrator`.

---

## 👨‍💻 Author

**Avenor José de Paiva Neto**  
*Software Architect & Android Engineer*  

[![GitHub](https://img.shields.io/badge/GitHub-Avenor--Paiva--Neto-181717?style=for-the-badge&logo=github)](https://github.com/Avenor-Paiva-Neto)
````
