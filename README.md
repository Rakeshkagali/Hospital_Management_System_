# 🏥 Hospital Management System

![Java](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.4-6DB33F?logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring%20Security-6-6DB33F?logo=springsecurity&logoColor=white)
![MySQL](https://img.shields.io/badge/Database-MySQL-4479A1?logo=mysql&logoColor=white)
![Thymeleaf](https://img.shields.io/badge/View-Thymeleaf-005F0F?logo=thymeleaf&logoColor=white)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36?logo=apachemaven&logoColor=white)
![Status](https://img.shields.io/badge/status-academic%20prototype-blue)

> A server-rendered Spring Boot application for role-aware hospital administration, including patient and doctor records, appointment scheduling, prescriptions, medical history, and prescription-linked billing.

## Table of contents

1. [Project title and purpose](#1-project-title-and-purpose)
2. [Project overview](#2-project-overview)
3. [Project architecture](#3-project-architecture)
4. [Technology stack](#4-technology-stack)
5. [Project folder structure](#5-project-folder-structure)
6. [Database design](#6-database-design)
7. [Implemented modules](#7-implemented-modules)
8. [User roles and permissions](#8-user-roles-and-permissions)
9. [Authentication and error handling](#9-authentication-and-error-handling)
10. [Complete workflows](#10-complete-workflows)
11. [CRUD matrix](#11-crud-matrix)
12. [Web endpoint documentation](#12-web-endpoint-documentation)
13. [UI documentation](#13-ui-documentation)
14. [Dashboard cards](#14-dashboard-cards)
15. [Validation](#15-validation)
16. [Security implementation](#16-security-implementation)
17. [Sequence diagrams](#17-sequence-diagrams)
18. [UML class diagram](#18-uml-class-diagram)
19. [Deployment guide](#19-deployment-guide)
20. [Screenshot placeholders](#20-screenshot-placeholders)
21. [Testing](#21-testing)
22. [Advantages](#22-advantages)
23. [Limitations](#23-limitations)
24. [Future enhancements](#24-future-enhancements)
25. [Project interview questions](#25-project-interview-questions)
26. [Viva questions](#26-viva-questions)
27. [Resume descriptions](#27-resume-descriptions)
28. [GitHub presentation notes](#28-github-presentation-notes)
29. [Conclusion](#29-conclusion)
30. [References](#30-references)

## 1. Project title and purpose

### Professional title

**Hospital Management System — Secure Role-Based Clinical Operations Portal**

### Description

This project is a monolithic Spring Boot MVC web application. It centralizes common hospital record-keeping activities in a MySQL database and exposes them through responsive Thymeleaf pages. Spring Security authenticates local users and limits each workflow by role.

### Objective

The objective is to replace fragmented, manually maintained hospital records with one controlled application through which authorized users can create and manage patient, doctor, appointment, prescription, medical-history, and billing data.

### Problem statement

Paper records and disconnected spreadsheets make information difficult to locate, duplicate work, and expose sensitive operations to the wrong users. Hospital staff need a consistent workflow and patients need limited self-service access without receiving administrative privileges.

### Solution

The application provides:

- form-based account registration and login;
- five application roles with URL and UI-level access control;
- CRUD screens for the main operational records;
- patient-scoped appointment and medical-history views;
- prescriptions connected to existing doctors and patients;
- bills connected to prescriptions; and
- an administrator dashboard with live record totals.

### Need and expected outcome

The system reduces duplicate data entry, makes operational records searchable from one interface, and gives each role only the workflows relevant to it. The expected outcome is a functional academic prototype demonstrating Spring MVC, persistence, relationships, server-side rendering, security, and end-to-end CRUD operations.

> **Implementation scope:** this README documents the source under `src/`. Empty `Report`, `Consultation`, and `Invoice` classes are not treated as working modules. There is no standalone payment transaction, payment gateway, DTO layer, notification service, analytics engine, REST API, or file upload implementation.

## 2. Project overview

### What is this Hospital Management System?

It is a browser-based portal that models a small hospital's core administrative flow: accounts authenticate, staff register patients and doctors, appointments are scheduled, clinicians or authorized pharmacy staff maintain prescriptions, clinicians maintain medical history, and pharmacy/admin users generate bills from prescriptions.

### Users

The role enum contains `ADMIN`, `DOCTOR`, `RECEPTIONIST`, `PHARMACIST`, and `PATIENT`. Public self-registration always assigns `PATIENT`; the current UI does not create staff accounts or change roles.

### High-level workflow

```mermaid
flowchart LR
    Visitor[Visitor] --> Register[Create patient account]
    Visitor --> Login[Sign in]
    Login --> Security{Authenticated role}
    Security --> Dashboard[Role-aware dashboard]
    Dashboard --> Patient[Patient records]
    Dashboard --> Doctor[Doctor records]
    Dashboard --> Appointment[Appointments]
    Dashboard --> Prescription[Prescriptions]
    Dashboard --> History[Medical history]
    Dashboard --> Bill[Patient bills]
    Patient --> Prescription
    Doctor --> Prescription
    Patient --> History
    Prescription --> Bill
```

### Business rules actually implemented

- New web registrations are saved with role `PATIENT` and a BCrypt password.
- Users are authenticated by `userName` through a database-backed `UserDetailsService`.
- A patient appointment is forced to the authenticated user's full name (or username when full name is blank).
- Patient appointment lists are filtered by that same name, while authorized staff see all appointments.
- Patient medical-history lists are filtered by case-insensitive patient name; staff see all histories.
- A prescription must select an existing patient and doctor in the UI.
- A bill must select an existing prescription in the UI.
- The administrator's five counters are computed with repository `count()` operations.
- Access is primarily enforced by ordered Spring Security URL matchers; Thymeleaf security expressions hide unavailable dashboard actions.

### Advantages

Centralized storage, clear layering, role-aware navigation, entity relationships, reusable repositories, server-side rendering, simple deployment, and no separate frontend build are the principal benefits.

### Limitations

This is an academic prototype rather than a production clinical system. Important limitations include minimal server-side validation, name-based patient filtering, no staff/role administration, GET-based deletion, hard-coded local database credentials, no audit log, no pagination/search, and no automated workflow tests. See [Limitations](#23-limitations) for the complete list.

## 3. Project architecture

### MVC and layered architecture

```mermaid
flowchart TB
    B[Browser] -->|HTTP request| SF[Spring Security filter chain]
    SF --> C[Controller layer]
    C --> S[Service layer]
    S --> R[Repository layer]
    R --> H[Hibernate / Spring Data JPA]
    H --> DB[(MySQL: hms)]
    DB --> H --> R --> S --> C
    C -->|Model + view name| T[Thymeleaf templates]
    T -->|Rendered HTML response| B
```

| Layer | Project implementation | Responsibility |
|---|---|---|
| Presentation | `templates/`, `static/` | HTML forms/tables, conditional role UI, Bootstrap styling, JavaScript interactions |
| Controller | `com.hms.controller` | Maps requests, binds form values, builds models, chooses views/redirects |
| Service | `com.hms.service` | Coordinates repository operations and small business rules |
| Persistence | `com.hms.repository` | Spring Data JPA CRUD, counts, latest-five queries, and patient-name filters |
| Domain | `com.hms.entity`, `Role` | JPA entities and role enum |
| Configuration/security | `com.hms.config` | Security chain, authentication provider, password encoder, date conversion, global model attributes |
| Database | MySQL `hms` | Durable relational storage; Hibernate updates the schema |

### Spring Boot architecture

`HospitalApplication` is annotated with `@SpringBootApplication`, which enables auto-configuration, component scanning from `com.hms`, and configuration support. Embedded Tomcat receives requests on port `9198`. Spring MVC dispatches them to controllers. Spring Data supplies repository implementations, and Hibernate maps JPA entities to MySQL tables.

### Frontend and backend

The frontend is server-rendered HTML using Thymeleaf, Bootstrap, custom CSS, JavaScript, Font Awesome, WOW.js, Owl Carousel, Counter-Up, Waypoints, and Tempus Dominus assets. The backend is Java/Spring Boot; it does not expose JSON REST controllers.

### Security layer

The security filter chain permits marketing, registration, login, static, and error resources; authenticates all other requests; checks roles by path; displays `/403` for denied access; and manages login, logout, and invalid-session redirects.

### Request and response flow

```mermaid
sequenceDiagram
    actor U as User
    participant S as Security filters
    participant C as MVC controller
    participant V as Service
    participant R as JPA repository
    participant D as MySQL
    participant T as Thymeleaf
    U->>S: HTTP request
    S->>S: Authenticate / authorize
    S->>C: Allowed request
    C->>V: Invoke use case
    V->>R: CRUD/query
    R->>D: SQL via Hibernate
    D-->>R: Rows/result
    R-->>V: Entity/entities
    V-->>C: Result
    C->>T: View name + model
    T-->>U: Rendered HTML or redirect
```

## 4. Technology stack

| Technology | Version/evidence | Use in this project |
|---|---|---|
| Java | 17 in `pom.xml` | Domain classes, controllers, services, configuration, and tests |
| Spring Boot | 3.2.4 | Dependency management, auto-configuration, embedded server, application lifecycle |
| Spring MVC | via `spring-boot-starter-web` | `@Controller`, route mapping, form binding, model/view rendering |
| Spring Security | Boot-managed Spring Security 6 | Form login, DAO authentication, BCrypt, sessions, role authorization |
| Spring Data JPA | starter | Repository interfaces, derived queries, CRUD, record counts |
| Hibernate | Boot-managed JPA provider | ORM, schema update, SQL generation, entity relationships |
| Thymeleaf | starter + Security 6 extras | Server-rendered templates and `sec:authorize` role conditions |
| Bootstrap | local CSS/SCSS and page assets | Responsive grid, forms, tables, cards, navigation |
| HTML/CSS | templates and `static/css` | Page structure and custom presentation |
| JavaScript | `main.js`, `hms-ui.js`, inline scripts | UI animation, counters, confirmation/messages, client-side bill total |
| MySQL | Connector/J runtime dependency | Relational database at `localhost:3306/hms` |
| Maven | wrapper + `pom.xml` | Repeatable dependency resolution, tests, packaging, execution |
| Git | `.gitignore` present | Intended source-control workflow; this distributed copy contains no `.git` history |
| GitHub | `.github/` metadata present | Repository-hosting/workflow metadata; no application CI workflow is implemented here |
| VS Code | workspace `.vscode/settings.json` | Optional editor configuration; not a runtime dependency |

Development-only/runtime-support dependencies also include Spring Boot DevTools and Spring Boot Test (JUnit 5 through the starter).

## 5. Project folder structure

The tree below reflects the source distribution. Generated `target/` and IDE-compiled `bin/` contents are intentionally collapsed.

```text
HMS_P/
├── .github/                         # Workspace/GitHub metadata
├── .vscode/                         # VS Code workspace settings
└── HMS-master/
    ├── .mvn/                        # Maven Wrapper support
    ├── src/
    │   ├── main/
    │   │   ├── java/com/hms/
    │   │   │   ├── HospitalApplication.java
    │   │   │   ├── config/
    │   │   │   │   ├── DateConverter.java
    │   │   │   │   ├── GlobalModelAttributes.java
    │   │   │   │   ├── SecurityConfig.java
    │   │   │   │   └── WebMvcConfig.java
    │   │   │   ├── controller/
    │   │   │   │   ├── AppointmentController.java
    │   │   │   │   ├── DoctorController.java
    │   │   │   │   ├── ErrorPageController.java
    │   │   │   │   ├── MedicalHistoryController.java
    │   │   │   │   ├── PatientBillController.java
    │   │   │   │   ├── PatientController.java
    │   │   │   │   ├── PrescriptionController.java
    │   │   │   │   ├── UserController.java
    │   │   │   │   └── {Consultation,Report}Controller.java  # Empty placeholders
    │   │   │   ├── entity/
    │   │   │   │   ├── Appointment.java
    │   │   │   │   ├── Doctor.java
    │   │   │   │   ├── MedicalHistory.java
    │   │   │   │   ├── Patient.java
    │   │   │   │   ├── PatientBill.java
    │   │   │   │   ├── Prescription.java
    │   │   │   │   ├── User.java
    │   │   │   │   └── {Consultation,Invoice,Report}.java     # Empty placeholders
    │   │   │   ├── repository/
    │   │   │   │   ├── AppointmentRepo.java
    │   │   │   │   ├── DoctorRepo.java
    │   │   │   │   ├── EmpRepo.java
    │   │   │   │   ├── MedicalHistoryRepo.java
    │   │   │   │   ├── PatientBillRepo.java
    │   │   │   │   ├── PatientRepo.java
    │   │   │   │   ├── PrescriptionRepo.java
    │   │   │   │   └── {Consultation,Invoice,Report}Repo.java # Empty placeholders
    │   │   │   ├── security/Role.java
    │   │   │   └── service/
    │   │   │       ├── AppointmentService.java
    │   │   │       ├── DashboardStatisticsService.java
    │   │   │       ├── DoctorService.java
    │   │   │       ├── MedicalHistoryService.java
    │   │   │       ├── PatientBillService.java
    │   │   │       ├── PatientService.java
    │   │   │       ├── PrescriptionService.java
    │   │   │       ├── UserService.java
    │   │   │       └── {Consultation,Invoice,Report}Service.java # Empty placeholders
    │   │   └── resources/
    │   │       ├── application.properties
    │   │       ├── templates/             # 31 Thymeleaf HTML pages
    │   │       └── static/
    │   │           ├── css/               # Bootstrap and custom styles
    │   │           ├── img/               # Site imagery
    │   │           ├── js/                # Site and HMS UI behavior
    │   │           ├── lib/               # Bundled frontend libraries
    │   │           └── scss/              # Bootstrap SCSS source
    │   └── test/java/com/hms/HospitalApplicationTests.java
    ├── target/                             # Maven build output (generated)
    ├── bin/                                # IDE build output (generated/stale copies)
    ├── er_diagram.png                      # Existing diagram asset
    ├── mvnw / mvnw.cmd                     # Maven Wrapper launchers
    ├── pom.xml
    └── README.md
```

### Package responsibilities

- `controller`: web endpoints, form parameters, models, flash messages, redirects.
- `service`: use-case coordination and repository abstraction.
- `repository`: JPA persistence interfaces. `EmpRepo` is the user repository despite its legacy name.
- `entity`: database-mapped domain objects; three empty classes are explicitly nonpersistent.
- `config`: MVC conversion, global template attributes, and Spring Security beans.
- `security`: the five-value `Role` enum.
- `dto`: **not present**; controllers bind entities directly.
- `templates`: Thymeleaf view pages for public, authentication, dashboard, forms, lists, edits, and errors.
- `static`: CSS, SCSS, JavaScript, images, and third-party browser assets.
- `resources`: configuration plus all templates/static resources.

## 6. Database design

### Entity-relationship diagram

```mermaid
erDiagram
    USER {
        int user_id PK
        string user_name
        string full_name
        string password
        string email
        string designation
        string role
    }
    PATIENT {
        int patient_id PK
        datetime admission_date
        string patient_name
        int age
        string gender
        double patient_amt
    }
    DOCTOR {
        int doctor_id PK
        string d_name
        string d_spacialist
        double consult_charge
        double salary
    }
    APPOINTMENT {
        int appointment_id PK
        string patient_name
        string doctor_name
        date appointment_date
        string appointment_time
        string disease
        string status
    }
    PRESCRIPTION {
        int pid PK
        int patient_id FK
        int doctor_id FK
        string tablet
        string prescription_detail
    }
    MEDICAL_HISTORY {
        int history_id PK
        int patient_id FK
        string disease
        string allergies
        string medications
        string blood_group
        string remarks
    }
    PATIENT_BILL {
        int bill_id PK
        int prescription_id FK
        double medicine_cost
        double room_charge
        double service_charge
        double test_charge
        double total_cost
    }
    PATIENT ||--o{ PRESCRIPTION : receives
    DOCTOR ||--o{ PRESCRIPTION : writes
    PATIENT ||--o{ MEDICAL_HISTORY : has
    PRESCRIPTION ||--o{ PATIENT_BILL : referenced_by
```

`Appointment` stores patient and doctor **names**, not foreign keys, so it is intentionally shown as independent. `User` is also not linked by a database foreign key to `Patient`; patient self-service filtering compares `User.fullName` (or username) with stored patient-name text.

### Keys, relationships, and constraints

| Table/entity | Primary key | Foreign keys / relationships | Important columns and constraints |
|---|---|---|---|
| `USER` | `user_id`, identity | None | `role` is an enum stored as text. No `@Column(unique=true)` exists for username/email; Java fields use default nullable/schema rules. |
| `PATIENT` | `patient_id`, identity | Inverse relations are not mapped | Admission date, name, age, gender, and amount; primitive numeric fields default to zero in Java. |
| `DOCTOR` | `doctor_id`, identity | Inverse relation is not mapped | Name, misspelled source property `dSpacialist`, consultation charge, salary. |
| `appointment` | `appointment_id`, identity | None | Patient/doctor names, local date, time text, disease, and status text. |
| `PRESCRIPTION` | `pid`, identity | `patient_id → PATIENT`; `doctor_id → DOCTOR`; both `@ManyToOne` | Tablet and prescription detail. Join columns are not declared `nullable=false`. |
| `MEDICAL_HISTORY` | `history_id`, identity | `patient_id → PATIENT`, `@ManyToOne` | Disease, allergies, medications, blood group; remarks length is 500. |
| `PATIENT_BILL` | `bill_id`, identity | `prescription_id → PRESCRIPTION`, `@ManyToOne` | Four charge components and stored total. |

Implemented cardinalities are three `ManyToOne` associations. The reverse `OneToMany` sides are conceptually present but are not declared in entity code. There are **no `OneToOne` or `ManyToMany` mappings**. Hibernate's `ddl-auto=update` creates/updates the schema; explicit SQL migrations are not included.

## 7. Implemented modules

| Module | Purpose and workflow | Inputs → outputs | Validation | Data / MVC components | Screens |
|---|---|---|---|---|---|
| User | Register a login identity; authenticate by username | Username, full name, password, email → `USER` row/login principal | HTML `required`/email; BCrypt encoding; no duplicate or confirm-password server check | `User`, `UserController`, `UserService`, `EmpRepo` | `createaccount`, `signin` |
| Role | Supplies authorities and route/UI decisions | Stored enum → `ROLE_<name>` authority | Enum/fallback resolution | `Role`, `User.role`, `UserService` | Dashboard conditions |
| Authentication | Login/logout/session lifecycle | Credentials → session or error redirect | Spring Security password match | `SecurityConfig`, `UserService` | `signin`, `403` |
| Dashboard | Shows allowed modules and admin totals | Repository counts → cards | Authenticated role required | `UserController`, `DashboardStatisticsService`, five repos | `dashboard` |
| Patient | Staff register/list/edit/delete clinical patient records | Date, name, age, gender, amount → patient row/list | Browser-required fields; date converter | `Patient`, controller/service/repo | registration, list, edit |
| Doctor | Admin registers/lists/edits/deletes doctors | Name, specialty, charges, salary → doctor row/list | Browser-required fields | `Doctor`, controller/service/repo | registration, list, edit |
| Appointment | Authorized roles book/view; staff edit/delete; patients see own name-filtered rows | Names, date, time, disease, status → appointment/list | HTML required; patient name overwritten for `PATIENT` | `Appointment`, controller/service/repo | appointment, list, edit |
| Prescription | Authorized users create/list/edit/delete prescriptions linked to doctor/patient | IDs, tablet, detail → prescription/list | Required selections/fields; referenced IDs are looked up | `Prescription`, controller/service/repo plus patient/doctor services | registration, list, edit |
| Medical history | Doctors/admin create/edit/delete; patients read name-filtered history | Patient ID, disease, allergies, medications, blood group, remarks → history/list | Patient selection and disease required in create form | `MedicalHistory`, controller/service/repo | create, list, edit |
| Billing | Admin/pharmacist generate/list/edit/delete a bill linked to a prescription | Prescription ID and charges → bill/list | Required numeric inputs; total calculated in browser but trusted by server | `PatientBill`, controller/service/repo | registration, list, edit |
| Error pages | Friendly 403/404/500 rendering | HTTP error status → HTML page | Status dispatch | `ErrorPageController` | `403`, `404`, `500` |
| Public site | Informational landing/navigation content | Public GET → rendered page | None | `UserController` | home, about, services, contact, feature, team, testimonial |

### Partial or non-implemented modules

| Requested concept | Actual status |
|---|---|
| Payment | **Partial:** billing records and client-side total calculation exist; no payment entity, status, receipt, transaction, or gateway. |
| Reports | **Placeholder only:** `Report`, `ReportController`, `ReportService`, and `ReportRepo` are empty; no route or screen. Dashboard counters and bill summaries are not a report module. |
| Consultation | **Placeholder only:** empty class/controller/service/repository; no route or UI. |
| Invoice | **Placeholder only:** empty class/service/repository; not a JPA entity. |
| Admin | **Role/workflow, not its own module:** the admin uses the shared dashboard and receives the broadest access. |
| Receptionist | **Role/workflow:** manages appointments and patients through shared modules. |
| Pharmacist | **Role/workflow:** manages prescriptions and bills through shared modules. |

## 8. User roles and permissions

| Capability/page | ADMIN | DOCTOR | PATIENT | RECEPTIONIST | PHARMACIST |
|---|:---:|:---:|:---:|:---:|:---:|
| Dashboard | ✅ | ✅ | ✅ | ✅ | ✅ |
| Admin total counters | ✅ | — | — | — | — |
| Book appointment | ✅ | ✅ | ✅ | ✅ | — |
| View appointments | All | All | Own by name | All | — |
| Edit/delete appointments | ✅ | ✅ | — | ✅ | — |
| Register/view/edit/delete patients | ✅ | — | — | ✅ | — |
| Register/view/edit/delete doctors | ✅ | — | — | — | — |
| Register/view/edit/delete prescriptions | ✅ | ✅ | — | — | ✅ |
| Generate/view/edit/delete bills | ✅ | — | — | — | ✅ |
| Create/edit/delete medical history | ✅ | ✅ | — | — | — |
| View medical history | All | All | Own by name | — | — |

All roles can access public pages before login. Restricted pages yield 403 when an authenticated user lacks the required role; unauthenticated users are directed to sign in. Dashboard cards mirror the table, although server-side URL rules—not hidden buttons—are the security boundary.

> No UI or controller assigns `ADMIN`, `DOCTOR`, `RECEPTIONIST`, or `PHARMACIST`. Such accounts must already exist in the database (or be provisioned outside the current application), with valid encoded passwords and role values.

## 9. Authentication and error handling

### Registration

`GET /createaccount` displays the form and `POST /createuser` binds directly to `User`. `UserService.addUser` overwrites the role with `PATIENT`, BCrypt-encodes any password not beginning with `$2`, saves it, and redirects to sign-in. The confirm-password form field is not bound or compared server-side, and username/email uniqueness is not enforced in code.

### Login

`GET /signin` renders the custom form. Spring Security processes `POST /signin` using parameters `userName` and `password`. `DaoAuthenticationProvider` calls `UserService.loadUserByUsername`, which loads the `USER` record and emits one `ROLE_*` authority.

### Password encoding and legacy upgrade

New passwords use `BCryptPasswordEncoder`. The wrapper encoder temporarily accepts non-BCrypt stored plaintext and returns `upgradeEncoding=true`; because `UserService` implements `UserDetailsPasswordService`, a successful legacy login can replace it with the provider's upgraded encoded value. This compatibility behavior should be removed after all legacy credentials are migrated.

### Role mapping

`User.role` is preferred. If it is null, `designation` is uppercased and parsed as a `Role`; invalid/missing values fall back to `PATIENT`. Spring Security receives `ROLE_ADMIN`, `ROLE_DOCTOR`, and so on.

### Sessions, logout, and expiry

On success, the handler stores the username in session attribute `user` and redirects to `/dashboard?loginSuccess`. `GlobalModelAttributes` exposes the username and first authority to every template. `GET /logout` invalidates the session, clears authentication, and redirects to `/signin?logout`. An invalid session redirects to `/signin?expired`. No explicit inactivity timeout is configured in this repository, so the servlet-container default applies.

### Errors

- **403:** Spring Security forwards access denial to `/403`.
- **404:** `/error` examines the servlet status and renders `404`; `/404` is also public.
- **500:** unrecognized error statuses render `500`; `/500` is a public error page.
- There is no domain-specific exception handler, field-level binding error display, or structured error response.

```mermaid
flowchart TD
    A[POST /signin] --> B[Security filter]
    B --> C[UserService loads username]
    C --> D{Password matches?}
    D -- No --> E[/signin?error]
    D -- Yes --> F[Resolve role authority]
    F --> G[Create authenticated session]
    G --> H[/dashboard?loginSuccess]
    H --> I{Authorized route?}
    I -- Yes --> J[Controller]
    I -- No --> K[/403]
```

## 10. Complete workflows

### Application startup

1. Java starts `HospitalApplication`.
2. Spring Boot scans `com.hms`, creates MVC/security/service/repository beans, and starts embedded Tomcat on `9198`.
3. The MySQL driver connects to `jdbc:mysql://localhost:3306/hms` with the configured credentials.
4. Hibernate inspects JPA entities and updates the schema.
5. The application begins serving public pages and protected workflows.

### Registration, login, and role detection

1. A visitor opens `/createaccount` and submits username, full name, password, confirmation, and email.
2. The controller binds recognized `User` fields; the service assigns `PATIENT`, hashes the password, and saves the account.
3. The user submits `/signin`; the security provider retrieves the user and validates the password.
4. The role is read from `role`, legacy `designation`, or the patient fallback.
5. Successful authentication creates a session and loads `/dashboard`.
6. Thymeleaf renders only cards authorized for that role.

### CRUD operations

For each active management module, a GET renders a form or list, a POST saves form-bound data through its service/repository, edit GET loads a record by ID, update POST saves the entity, and delete GET calls `deleteById`. See the exact coverage and exceptions in [CRUD matrix](#11-crud-matrix).

### Appointment booking

1. An allowed user opens `/appointment`.
2. If the role is patient, the controller pre-populates and later overwrites the patient name using the authenticated account.
3. The user supplies doctor name, date, time, disease, and optional/status selection.
4. `POST /appointment/save` persists an `Appointment` and redirects with a success message.
5. `/appointment/list` returns all rows to staff or case-insensitive patient-name matches to a patient.
6. Admin, doctor, and receptionist may edit/delete; patient actions are hidden and blocked.

### Prescription

1. Admin, doctor, or pharmacist opens the prescription form.
2. The controller loads all patients and doctors for dropdowns.
3. Selected IDs are resolved into entities and assigned to the prescription.
4. The prescription is persisted and can later be listed, edited, or deleted by the same allowed roles.

### Medical history

1. Admin or doctor loads all patients and selects one on the history form.
2. The controller resolves the patient and saves disease, allergy, medication, blood-group, and remarks fields.
3. Admin/doctor view all histories and may edit/delete them.
4. Patient users see only records whose associated patient name matches their account full name/username, ignoring case.

### Billing and “payment”

1. Admin or pharmacist opens `/dashboard/payment`.
2. All prescriptions populate a selector.
3. The user enters medicine, test, room, and service charges; browser JavaScript calculates the displayed total.
4. The controller links the selected prescription and stores all submitted amounts.
5. Authorized users can list, edit, and delete bills. No money is transferred and no payment state is recorded.

### Logout and session expiry

1. The user requests `GET /logout`.
2. Spring Security invalidates the HTTP session and clears authentication.
3. The browser is redirected to `/signin?logout`.
4. If an already-invalid session is used, the configured redirect is `/signin?expired`.

```mermaid
stateDiagram-v2
    [*] --> Public
    Public --> Registered: create PATIENT account
    Public --> Authenticated: successful login
    Authenticated --> Dashboard
    Dashboard --> AuthorizedWorkflow: select allowed card
    AuthorizedWorkflow --> Dashboard: save/list completion
    Authenticated --> Forbidden: request disallowed URL
    Forbidden --> Dashboard
    Authenticated --> Public: logout / invalid session
```

## 11. CRUD matrix

| Module | Create | Read | Update | Delete | Notes |
|---|---|---|---|---|---|
| User/account | ✅ public registration | Authentication lookup only | Password upgrade only | ❌ | No user list/profile/admin CRUD |
| Patient | ✅ | ✅ all | ✅ | ✅ | Admin/receptionist only |
| Doctor | ✅ | ✅ all | ✅ | ✅ | Admin only |
| Appointment | ✅ | ✅ all or patient-filtered | ✅ staff | ✅ staff | Names are text, not entity links |
| Prescription | ✅ | ✅ all | ✅ | ✅ | Admin/doctor/pharmacist |
| Medical history | ✅ | ✅ all or patient-filtered | ✅ | ✅ | Mutations admin/doctor only |
| Patient bill | ✅ | ✅ all | ✅ | ✅ | Admin/pharmacist; linked to prescription |
| Report | ❌ | ❌ | ❌ | ❌ | Empty placeholders |
| Consultation | ❌ | ❌ | ❌ | ❌ | Empty placeholders |
| Invoice/payment transaction | ❌ | ❌ | ❌ | ❌ | Billing is the only implemented financial record |

Deletion currently uses GET links. Production systems should use POST/DELETE plus explicit confirmation and CSRF-safe forms.

## 12. Web endpoint documentation

These are MVC web endpoints returning HTML view names or redirects—not a JSON REST API. Form POST bodies use `application/x-www-form-urlencoded` model attributes/request parameters. Spring Security's default CSRF protection applies to POST forms through Thymeleaf integration.

### Public, authentication, dashboard, and errors

| Method | URL | Parameters/body | Response | Role | Validation |
|---|---|---|---|---|---|
| GET | `/` | — | `index` | Public | — |
| GET | `/about` | — | `about` | Public | — |
| GET | `/service` | — | `service` | Public | — |
| GET | `/contact` | — | `contact` | Public | Static contact form only |
| GET | `/feature` | — | `feature` | Public | — |
| GET | `/team` | — | `team` | Public | — |
| GET | `/testimonial` | — | `testimonial` | Public | — |
| GET | `/signin` | query flags may be present | `signin` | Public | — |
| POST | `/signin` | `userName`, `password` | dashboard redirect or `/signin?error` | Public | Security provider |
| GET | `/createaccount` | — | `createaccount` | Public | — |
| POST | `/createuser` | `User` fields | `/signin` redirect | Public | HTML required; service assigns PATIENT/BCrypt |
| GET | `/dashboard` | — | `dashboard` with statistics | Any role | Authenticated |
| GET | `/logout` | — | `/signin?logout` | Any role | Invalidates session |
| GET | `/403` | — | `403` | Public | — |
| GET | `/404` | — | `404` | Public | — |
| GET | `/500` | — | `500` | Public | — |
| ANY | `/error` | servlet error status | `403`, `404`, or `500` | Public | Status switch |

### Patient and doctor

| Method | URL | Parameters/body | Response | Role | Validation |
|---|---|---|---|---|---|
| GET | `/dashboard/pregister` | — | `patientRegistration` | ADMIN, RECEPTIONIST | Session check |
| POST | `/dashboard/pregistersubmit` | `Patient` | dashboard redirect | ADMIN, RECEPTIONIST | Required browser fields/date conversion |
| GET | `/dashboard/patients` | — | `patientList` | ADMIN, RECEPTIONIST | Session check |
| GET | `/dashboard/patient/edit/{id}` | patient `id` | `editPatient` | ADMIN, RECEPTIONIST | No explicit not-found handling |
| POST | `/dashboard/patient/update` | `Patient` | patients redirect | ADMIN, RECEPTIONIST | Form binding |
| GET | `/dashboard/patient/delete/{id}` | patient `id` | patients redirect | ADMIN, RECEPTIONIST | No dependency precheck |
| GET | `/dashboard/history` | — | history-list redirect | ADMIN, DOCTOR, PATIENT | Authorization |
| GET | `/dashboard/dregister` | — | `doctorRegistration` | ADMIN | Session check |
| POST | `/dashboard/dregistersubmit` | `Doctor` | dashboard redirect | ADMIN | Required browser fields |
| GET | `/dashboard/doctors` | — | `doctorList` | ADMIN | Session check |
| GET | `/dashboard/doctor/edit/{id}` | doctor `id` | `editDoctor` | ADMIN | No explicit not-found handling |
| POST | `/dashboard/doctor/update` | `Doctor` | doctors redirect | ADMIN | Form binding |
| GET | `/dashboard/doctor/delete/{id}` | doctor `id` | doctors redirect | ADMIN | No dependency precheck |

### Appointment

| Method | URL | Parameters/body | Response | Role | Validation |
|---|---|---|---|---|---|
| GET | `/appointment` | — | `appointment` | ADMIN, DOCTOR, RECEPTIONIST, PATIENT | Session; patient name prefilled |
| POST | `/appointment/save` | `Appointment` | appointment redirect | Same four roles | Required fields; patient name forced for PATIENT |
| GET | `/appointment/list` | — | `appointmentList` | Same four roles | Patient rows filtered by name |
| GET | `/appointment/edit/{id}` | appointment `id` | `editAppointment` | ADMIN, DOCTOR, RECEPTIONIST | No explicit not-found handling |
| POST | `/appointment/update` | `Appointment` | list redirect | ADMIN, DOCTOR, RECEPTIONIST | Form binding |
| GET | `/appointment/delete/{id}` | appointment `id` | list redirect | ADMIN, DOCTOR, RECEPTIONIST | No ownership/dependency check |

### Prescription, medical history, and billing

| Method | URL | Parameters/body | Response | Role | Validation |
|---|---|---|---|---|---|
| GET | `/dashboard/prescription` | — | `prescriptionRegistration` | ADMIN, DOCTOR, PHARMACIST | Session; loads selectors |
| POST | `/dashboard/prsregistersubmit` | `Prescription`, `patientId`, `doctorId` | dashboard redirect | Same | Required UI fields; ID lookup |
| GET | `/prescription/list` | — | `prescriptionList` | Same | Session check |
| GET | `/prescription/edit/{pid}` | prescription `pid` | `editPrescription` | Same | No explicit not-found handling |
| POST | `/prescription/update` | entity + both IDs | list redirect | Same | Required UI fields; ID lookup |
| GET | `/prescription/delete/{pid}` | prescription `pid` | list redirect | Same | No bill dependency precheck |
| GET | `/dashboard/medicalHistory` | — | `medicalHistory` | ADMIN, DOCTOR | Session; loads patients |
| POST | `/dashboard/saveMedicalHistory` | entity + `patientId` | dashboard redirect | ADMIN, DOCTOR | Patient/disease required in UI |
| GET | `/dashboard/viewMedicalHistory` | — | `medicalHistoryList` | ADMIN, DOCTOR, PATIENT | Patient filtered by name |
| GET | `/dashboard/editMedicalHistory/{id}` | history `id` | `editMedicalHistory` | ADMIN, DOCTOR | No explicit not-found handling |
| POST | `/dashboard/updateMedicalHistory` | entity + `patientId` | list redirect | ADMIN, DOCTOR | ID lookup/form binding |
| GET | `/dashboard/deleteMedicalHistory/{id}` | history `id` | list redirect | ADMIN, DOCTOR | No explicit dependency check |
| GET | `/dashboard/payment` | — | `patientBillRegistration` | ADMIN, PHARMACIST | Session; loads prescriptions |
| POST | `/dashboard/billregistersubmit` | bill + `prescriptionId` | dashboard redirect | ADMIN, PHARMACIST | Required numeric UI inputs |
| GET | `/dashboard/viewBills` | — | `patientBillList` | ADMIN, PHARMACIST | Session check |
| GET | `/dashboard/editBill/{id}` | bill `id` | `editPatientBill` | ADMIN, PHARMACIST | Service uses optional `.get()` |
| POST | `/dashboard/updateBill` | bill + `prescriptionId` | list redirect | ADMIN, PHARMACIST | ID lookup/form binding |
| GET | `/dashboard/deleteBill/{id}` | bill `id` | list redirect | ADMIN, PHARMACIST | No explicit not-found handling |

## 13. UI documentation

| Page/template | Purpose and notable elements |
|---|---|
| `index.html` | Public home page with navigation, carousel, service/about/doctor/testimonial content and appointment links; some displayed statistics are static template values. |
| `about.html` | Public hospital/about and trust content. |
| `service.html` | Public services content; its embedded appointment/contact-style form has no implemented backend action. |
| `contact.html` | Public contact layout; form is static and does not submit to an application controller. |
| `feature.html` | Public feature/benefit content. |
| `team.html` | Public doctor-team presentation; content is static rather than database-driven. |
| `testimonial.html` | Public testimonial presentation; content is static. |
| `signin.html` | Username/password login with query/session feedback. |
| `createaccount.html` | Patient account registration: username, full name, password, confirmation, email. |
| `dashboard.html` | Role-aware cards, username/role chip, admin counters, navigation, sign-out. |
| `appointment.html` | Appointment form; patient name is readonly for patient users. |
| `appointmentList.html`, `editAppointment.html` | Appointment table and staff edit form; patient edit/delete controls are hidden. |
| `patientRegistration.html`, `patientList.html`, `editPatient.html` | Patient create/list/edit interfaces. The “latest patient history” section is present in registration markup, but the active GET controller does not populate `latestPatients`. |
| `doctorRegistration.html`, `doctorList.html`, `editDoctor.html` | Doctor create/list/edit interfaces. A latest-doctors presentation may exist in markup, but the controller does not populate it. |
| `prescriptionRegistration.html`, `prescriptionList.html`, `editPrescription.html` | Prescription create/list/edit pages with patient and doctor selectors. The registration page's latest list is not populated by its active controller. |
| `medicalHistory.html`, `medicalHistoryList.html`, `editMedicalHistory.html` | History create/list/edit pages; mutation actions are hidden for patient users. |
| `patientbillRegistration.html`, `patientBillList.html`, `editPatientBill.html` | Bill create/list/edit pages, charge total UI, bill table and summary cards. The registration page's latest-bill list is not populated by its controller. |
| `403.html`, `404.html`, `500.html` | Access denied, not found, and server error views. |

Forms use Bootstrap classes, required attributes, Thymeleaf binding/actions, tables for record lists, flash-message scripts, navigation bars, and footers inherited by repetition rather than a shared Thymeleaf layout. Public pages retain some original “Klinik” template titles/content.

## 14. Dashboard cards

| Card | Buttons / workflow | Visible to |
|---|---|---|
| Total Patients | Read-only live repository count | ADMIN |
| Total Doctors | Read-only live repository count | ADMIN |
| Total Appointments | Read-only live repository count | ADMIN |
| Total Bills | Read-only live repository count | ADMIN |
| Total Prescriptions | Read-only live repository count | ADMIN |
| Appointment | **Book Appointment**, **View Appointments** | ADMIN, DOCTOR, RECEPTIONIST |
| Book Appointment | Opens patient booking form | PATIENT |
| My Appointments | Opens patient-filtered list | PATIENT |
| Patient Registration | **Register**, **View Patients** | ADMIN, RECEPTIONIST |
| Doctor Registration | **Register**, **View Doctors** | ADMIN |
| Prescription Registration | **Register**, **View Prescriptions** | ADMIN, DOCTOR, PHARMACIST |
| Payment Bill | **Generate**, **View Bills** | ADMIN, PHARMACIST |
| Medical History | **Register Medical History**, **View Medical History** | ADMIN, DOCTOR |
| My Medical History | Read-only patient-filtered history | PATIENT |

## 15. Validation

### Implemented validation

- HTML5 `required` is used on login, account, core registration, appointment, prescription, and bill inputs.
- Account email uses browser `type="email"`; dates/numbers use corresponding input types.
- `DateConverter` parses patient admission dates as `yyyy-MM-dd` and throws for invalid input.
- Thymeleaf/Spring bind request parameters to entities; selected IDs are loaded before relationships are saved.
- Patient appointment names are set server-side from authentication, reducing casual impersonation through that form.
- Security performs authentication/authorization independently of UI visibility.

### Missing or limited validation

- No Jakarta Bean Validation annotations (`@NotNull`, `@Size`, `@Email`, `@Positive`, etc.) or `@Valid` controller parameters are present.
- Confirm password is not checked in Java.
- Username and email have no declared unique constraints and no duplicate check.
- Numeric ranges, future appointment dates, allowed status values, and charge/total consistency are not verified server-side.
- Relationship lookups can return null; missing-record errors are not converted into friendly messages.
- Most errors rely on browser validation, generic error pages, or persistence exceptions; field-level server errors are not rendered.

## 16. Security implementation

- **Authentication:** database-backed `DaoAuthenticationProvider` with `UserService` as `UserDetailsService`.
- **Authorization:** ordered `requestMatchers` assign URL patterns to roles; everything else requires authentication.
- **Role mapping:** one `Role` enum value becomes one `ROLE_*` authority.
- **Passwords:** new accounts use BCrypt; temporary plaintext compatibility and automatic upgrade remain enabled.
- **Public URLs:** home, sign-in, create-account/create-user, public content, errors, and `/css`, `/js`, `/img`, `/lib`, `/scss` resources.
- **Protected URLs:** dashboard and all clinical/administrative routes according to the role matrix.
- **UI security:** `thymeleaf-extras-springsecurity6` hides role-inappropriate cards/actions.
- **CSRF:** not disabled; normal Spring Security protection remains active for state-changing POST forms.
- **Session:** custom login success/failure, invalid-session URL, and session-invalidating logout.

Security caveats: deletion mutates state through GET; patient ownership uses mutable names rather than user/patient IDs; local credentials are committed in properties; legacy plaintext matching remains; and there is no audit trail, rate limiting, MFA, remember-me, password reset, or explicit session concurrency policy.

## 17. Sequence diagrams

### Login

```mermaid
sequenceDiagram
    actor User
    participant Filter as Spring Security
    participant US as UserService
    participant UR as EmpRepo
    participant DB as MySQL
    User->>Filter: POST /signin (userName, password)
    Filter->>US: loadUserByUsername
    US->>UR: findByUserName
    UR->>DB: SELECT USER
    DB-->>UR: User row
    US-->>Filter: UserDetails + ROLE
    Filter->>Filter: BCrypt/legacy match
    alt valid
        Filter-->>User: 302 /dashboard?loginSuccess
    else invalid
        Filter-->>User: 302 /signin?error
    end
```

### Appointment booking

```mermaid
sequenceDiagram
    actor User
    participant AC as AppointmentController
    participant US as UserService
    participant AS as AppointmentService
    participant AR as AppointmentRepo
    User->>AC: GET /appointment
    opt PATIENT
        AC->>US: findByUserName
        US-->>AC: Full name / username
    end
    AC-->>User: Appointment form
    User->>AC: POST /appointment/save
    opt PATIENT
        AC->>AC: Overwrite patientName
    end
    AC->>AS: addAppointment
    AS->>AR: save
    AR-->>AS: persisted row
    AC-->>User: Redirect + success message
```

### Prescription

```mermaid
sequenceDiagram
    actor Staff
    participant PC as PrescriptionController
    participant PS as PatientService
    participant DS as DoctorService
    participant PRS as PrescriptionService
    participant DB as Repositories/MySQL
    Staff->>PC: GET /dashboard/prescription
    PC->>PS: getAllPatients
    PC->>DS: getAllDoctors
    PC-->>Staff: Form with selectors
    Staff->>PC: POST IDs + prescription fields
    PC->>PS: getPatientById
    PC->>DS: getDoctorById
    PC->>PRS: addPrescription(linked entity)
    PRS->>DB: save
    PC-->>Staff: Redirect /dashboard
```

### Billing

```mermaid
sequenceDiagram
    actor Staff
    participant BC as PatientBillController
    participant PS as PrescriptionService
    participant BS as PatientBillService
    participant BR as PatientBillRepo
    Staff->>BC: GET /dashboard/payment
    BC->>PS: getAllPrescriptions
    BC-->>Staff: Bill form
    Staff->>Staff: JavaScript calculates total
    Staff->>BC: POST prescriptionId + charges + total
    BC->>PS: getPrescriptionById
    BC->>BS: addPatientBill
    BS->>BR: save
    BC-->>Staff: Redirect /dashboard
```

### Patient record registration

```mermaid
sequenceDiagram
    actor Staff as Admin/Receptionist
    participant PC as PatientController
    participant PS as PatientService
    participant PR as PatientRepo
    participant DB as MySQL
    Staff->>PC: GET /dashboard/pregister
    PC-->>Staff: Patient form
    Staff->>PC: POST patient fields
    PC->>PS: addPatient
    PS->>PR: save
    PR->>DB: INSERT/UPDATE PATIENT
    DB-->>PR: generated patientId
    PC-->>Staff: Redirect /dashboard + flash success
```

## 18. UML class diagram

```mermaid
classDiagram
    class User {
      int userId
      String userName
      String fullName
      String password
      String email
      String designation
      Role role
    }
    class Role {
      <<enumeration>>
      ADMIN
      DOCTOR
      RECEPTIONIST
      PHARMACIST
      PATIENT
    }
    class Patient {
      int patientId
      Date admissionDate
      String patientName
      int age
      String gender
      double patientAmt
    }
    class Doctor {
      int doctorId
      String dName
      String dSpacialist
      double consultCharge
      double salary
    }
    class Appointment {
      int appointmentId
      String patientName
      String doctorName
      LocalDate appointmentDate
      String appointmentTime
      String disease
      String status
    }
    class Prescription {
      int pid
      String tablet
      String prescriptionDetail
    }
    class MedicalHistory {
      int historyId
      String disease
      String allergies
      String medications
      String bloodGroup
      String remarks
    }
    class PatientBill {
      int billId
      double medicineCost
      double roomCharge
      double serviceCharge
      double testCharge
      double totalCost
    }
    User --> Role
    Prescription "*" --> "1" Patient
    Prescription "*" --> "1" Doctor
    MedicalHistory "*" --> "1" Patient
    PatientBill "*" --> "1" Prescription
```

Each active entity has a matching service and `JpaRepository`, except `User` whose repository is named `EmpRepo`. Controllers depend on services; services depend on repositories. `DashboardStatisticsService` depends on the patient, doctor, appointment, bill, and prescription repositories.

## 19. Deployment guide

### Requirements

- JDK 17
- MySQL server reachable on port 3306
- Maven 3.x **or** the included Maven Wrapper
- A browser
- Git is optional for obtaining/versioning the source

### Database setup

Create the database; Hibernate will update tables at startup:

```sql
CREATE DATABASE hms CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Create a least-privilege application user for non-local use. Do not retain the repository's development password in production.

### Configuration

Current `src/main/resources/application.properties` values are:

```properties
spring.application.name=hospital
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.datasource.url=jdbc:mysql://localhost:3306/hms
spring.datasource.username=root
spring.datasource.password=root
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
logging.level.org.hibernate.SQL=DEBUG
logging.level.org.hibernate.type=TRACE
server.port=9198
```

For deployment, override credentials through environment-specific configuration/secrets, disable SQL/parameter tracing as appropriate, and replace `ddl-auto=update` with reviewed migrations.

### Run and build

From `HMS-master` on Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

On macOS/Linux:

```bash
./mvnw spring-boot:run
```

Build and test:

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd clean package
java -jar target/hospital-0.0.1-SNAPSHOT.jar
```

Open `http://localhost:9198/`. The application requires the database during context startup. The repository does not include Docker, seed SQL, production profiles, or cloud deployment manifests.

### Staff-role provisioning

Self-registration creates only patients. To test staff workflows, provision rows carefully outside the UI with a BCrypt hash and one enum value (`ADMIN`, `DOCTOR`, `RECEPTIONIST`, or `PHARMACIST`). Direct database provisioning is a current limitation, not a recommended production administration design.

## 20. Screenshot placeholders

Add sanitized screenshots to a future `docs/screenshots/` directory and replace each placeholder. Do not expose real patient information or credentials.

| Screen | Placeholder |
|---|---|
| Home | `docs/screenshots/home.png` |
| Login | `docs/screenshots/login.png` |
| Admin dashboard | `docs/screenshots/dashboard-admin.png` |
| Doctor dashboard | `docs/screenshots/dashboard-doctor.png` |
| Patient dashboard | `docs/screenshots/dashboard-patient.png` |
| Receptionist dashboard | `docs/screenshots/dashboard-receptionist.png` |
| Pharmacist dashboard | `docs/screenshots/dashboard-pharmacist.png` |
| Appointment form/list | `docs/screenshots/appointments.png` |
| Patient form/list | `docs/screenshots/patients.png` |
| Doctor form/list | `docs/screenshots/doctors.png` |
| Prescription form/list | `docs/screenshots/prescriptions.png` |
| Medical history form/list | `docs/screenshots/medical-history.png` |
| Billing form/list | `docs/screenshots/billing.png` |

## 21. Testing

### Current automated testing

`HospitalApplicationTests` contains one `@SpringBootTest` method, `contextLoads()`. It verifies that the Spring context can start against the configured environment. There are no unit, repository, controller, security, browser, or workflow test suites in source.

### Recommended test strategy

- **Unit:** service behavior, patient-name fallback/filter logic, role resolution, bill-total validation.
- **MVC:** route status, view/model names, form binding, redirects, flash messages using MockMvc.
- **Repository:** derived queries and mappings with an isolated test database.
- **Security:** every role × protected endpoint, login failure, CSRF, logout, and ownership filtering.
- **Functional/manual:** full create/list/edit/delete workflows and error behavior in a browser.

### Manual/functional test cases

| ID | Scenario | Expected result |
|---|---|---|
| T01 | Open home/about without login | Page renders |
| T02 | Register valid account | PATIENT user saved with BCrypt password; sign-in redirect |
| T03 | Submit invalid credentials | Redirect to `/signin?error` |
| T04 | Login valid role | Session created; dashboard rendered |
| T05 | Patient requests doctor management | 403 page |
| T06 | Admin registers doctor | Doctor appears in list and counter increases |
| T07 | Receptionist registers/edits patient | Changes persist; doctor pages remain forbidden |
| T08 | Patient books appointment with altered patient-name request | Stored name is authenticated full name/username |
| T09 | Patient opens appointments | Only case-insensitive name matches appear; no edit/delete buttons |
| T10 | Doctor edits appointment | Updated row appears in list |
| T11 | Doctor creates prescription with valid patient/doctor | Linked prescription persists |
| T12 | Pharmacist views and edits prescription | Operation succeeds |
| T13 | Patient requests prescriptions | 403 page |
| T14 | Doctor creates medical history | History links to selected patient |
| T15 | Patient views medical history | Only matching patient-name records appear |
| T16 | Pharmacist generates bill | Bill links to prescription and appears in list |
| T17 | Submitted total differs from components | Current system accepts it (documents validation gap) |
| T18 | Delete record referenced by another row | Verify database exception/error behavior; no cascade policy is declared |
| T19 | Logout | Session invalidated; sign-in page shown |
| T20 | Unknown URL / forced error | Appropriate 404/500 page renders |

## 22. Advantages

- Clear controller/service/repository separation.
- Spring Boot convention reduces configuration overhead.
- MySQL persistence and JPA relationships for key clinical links.
- Five-role authorization and role-aware UI.
- BCrypt for newly registered passwords.
- Patient-specific appointment and history views.
- Responsive server-rendered UI without a separate SPA toolchain.
- Dashboard statistics derived from live data.
- Maven Wrapper improves build reproducibility.
- Friendly 403, 404, and 500 pages.

## 23. Limitations

- Public registration creates only `PATIENT`; staff and role administration are absent.
- Accounts and clinical `Patient` rows have no foreign-key relationship.
- Patient ownership filtering is name-based and can collide or drift after name changes.
- Appointments store patient/doctor names rather than entity relationships.
- No Bean Validation, duplicate checks, robust not-found handling, or transaction-level business validation.
- Bill totals are calculated client-side and trusted by the backend.
- “Payment” records no transaction, payment method, payment status, or receipt.
- Reports, consultations, and invoices are empty placeholders.
- No appointment availability, doctor schedules, approval/rejection, or status workflow rules.
- Deletions use GET and lack explicit dependency/cascade handling.
- Database credentials and verbose SQL logging are in the default properties file.
- Legacy plaintext password matching remains supported.
- No audit logs, encryption-at-rest controls, MFA, password reset, rate limiting, or compliance tooling.
- No pagination, search, sorting controls, exports, uploads, email/SMS, or external integrations.
- Public marketing/contact forms and several figures are static.
- Some “latest records” methods/markup exist but active controllers do not populate their model attributes.
- The billing controller returns `patientBillRegistration`, while the source template is named `patientbillRegistration.html`; this works on a case-insensitive filesystem but can fail on a case-sensitive Linux deployment.
- Only a context-load automated test exists.
- No seed data, migration scripts, Docker setup, CI workflow, production profile, or cloud manifest.

## 24. Future enhancements

The following are roadmap ideas and **are not implemented**:

1. Replace name-based ownership with explicit `User ↔ Patient` and appointment entity relationships.
2. Add staff account/role administration, password reset, MFA, account locking, and audit logs.
3. Add Bean Validation, domain exceptions, centralized error handling, and server-verified bill totals.
4. Replace GET deletes with CSRF-safe POST/DELETE workflows and dependency checks.
5. Implement doctor schedules, appointment slots, approval/status transitions, and conflict detection.
6. Implement real reports, filtering, charts, PDF/CSV export, and operational analytics.
7. Implement payment gateway transactions, receipts, refunds, and reconciliation.
8. Add email and SMS notifications for appointments, prescriptions, and bills.
9. Add online consultation and secure video calling.
10. Add an AI chatbot for navigation/FAQ support with clinical-safety boundaries.
11. Build a mobile application or responsive PWA backed by a versioned REST API.
12. Add cloud deployment, managed secrets, backups, observability, and CI/CD.
13. Add comprehensive unit, integration, security, and end-to-end tests.

## 25. Project interview questions

The answers below describe this repository as implemented, including its limitations.

| # | Question | Project-specific answer |
|---:|---|---|
| 1 | What does this project solve? | It centralizes hospital users, patients, doctors, appointments, prescriptions, medical histories, and bills behind role-aware web pages. |
| 2 | Which architecture does it use? | A layered Spring MVC monolith: template → controller → service → repository → MySQL. |
| 3 | Why use Spring Boot? | It supplies auto-configuration, embedded Tomcat, starter dependency management, and component scanning with little setup. |
| 4 | What starts the application? | `HospitalApplication.main()` calls `SpringApplication.run`; `@SpringBootApplication` drives scanning and auto-configuration. |
| 5 | Which Java and Spring Boot versions are used? | Java 17 and Spring Boot 3.2.4, both declared in `pom.xml`. |
| 6 | Is this a REST API? | No. Controllers return Thymeleaf view names and redirects; forms submit URL-encoded data. |
| 7 | What are the persistent entities? | `User`, `Patient`, `Doctor`, `Appointment`, `Prescription`, `MedicalHistory`, and `PatientBill`. |
| 8 | Which classes are only placeholders? | `Report`, `Consultation`, and `Invoice`, plus their empty supporting classes where present. |
| 9 | How is persistence implemented? | Spring Data `JpaRepository` interfaces are backed by Hibernate and MySQL. |
| 10 | What is `EmpRepo`? | Despite its name, it is `JpaRepository<User,Integer>` and finds users by `userName`. |
| 11 | What is the database name and application port? | MySQL database `hms`; HTTP port `9198`. |
| 12 | What does `ddl-auto=update` do here? | Hibernate compares entity metadata with the database and updates the schema at startup. |
| 13 | How are IDs generated? | Every active JPA entity uses an integer primary key with `GenerationType.IDENTITY`. |
| 14 | Which JPA relationships exist? | `Prescription → Patient`, `Prescription → Doctor`, `MedicalHistory → Patient`, and `PatientBill → Prescription`, all `ManyToOne`. |
| 15 | Are there `OneToOne` relationships? | No; `PatientBill` imports `OneToOne` but its actual mapping is `ManyToOne`. |
| 16 | Why is appointment modeling limited? | It stores patient and doctor names as strings, so the database cannot enforce references to patient/doctor rows. |
| 17 | What roles exist? | `ADMIN`, `DOCTOR`, `RECEPTIONIST`, `PHARMACIST`, and `PATIENT`. |
| 18 | How does registration choose a role? | `UserService.addUser` always overwrites the role with `PATIENT`. |
| 19 | How are staff accounts created? | They are not created by the current UI; they must already be provisioned outside it. |
| 20 | How does login work? | Spring Security posts to `/signin`, loads a user from `EmpRepo`, verifies the password, creates an authority, and redirects to the dashboard. |
| 21 | How are passwords protected? | New passwords are BCrypt hashes. A compatibility wrapper can match and upgrade legacy plaintext values. |
| 22 | Why implement `UserDetailsPasswordService`? | It lets the authentication provider save an upgraded password after a successful legacy login. |
| 23 | How is a role converted to an authority? | `UserService` creates `SimpleGrantedAuthority("ROLE_" + role.name())`. |
| 24 | What happens if `role` is null? | The service tries to parse `designation`; invalid or absent values become `PATIENT`. |
| 25 | What is stored in the login session? | The success handler stores the authenticated username under session key `user`. |
| 26 | How is global user information shown in templates? | `GlobalModelAttributes` exposes `loggedInUsername` and `loggedInRole` for all controllers. |
| 27 | How is route authorization configured? | `SecurityConfig` uses ordered `requestMatchers` with `hasRole`/`hasAnyRole`, followed by `anyRequest().authenticated()`. |
| 28 | How does UI authorization work? | Dashboard and action elements use Thymeleaf Security 6 `sec:authorize` expressions. |
| 29 | Why is hiding a button insufficient security? | A user can request a URL directly; the Spring Security filter chain is the actual enforcement point. |
| 30 | How are patient appointments isolated? | The controller derives the patient's full name/username and queries case-insensitive `patientName` matches. |
| 31 | Can a patient change their name in an appointment request? | The server overwrites `patientName` during save for `ROLE_PATIENT`. |
| 32 | How is patient medical history isolated? | It queries `MedicalHistory.patient.patientName` by the authenticated account full name/username, ignoring case. |
| 33 | What risk remains in patient isolation? | Names are not unique stable IDs, and `User` is not linked to `Patient`, so collisions or mismatches are possible. |
| 34 | How is a prescription created? | The controller resolves submitted patient and doctor IDs, assigns both entities, then saves through `PrescriptionService`. |
| 35 | How is a bill connected to clinical data? | `PatientBill` has a `ManyToOne` link to the selected `Prescription`, which links onward to patient and doctor. |
| 36 | Does billing process a payment? | No. It stores charge values and a total; it has no transaction, gateway, receipt, or status. |
| 37 | Where is the bill total calculated? | JavaScript in the browser calculates it; the server persists the submitted total without recalculation. |
| 38 | What dashboard statistics exist? | Admin-only counts for patients, doctors, appointments, bills, and prescriptions. |
| 39 | How are those counts obtained? | `DashboardStatisticsService` calls `count()` on five repositories and returns a `Map`. |
| 40 | What validation library is used? | No Jakarta Bean Validation rules are declared; validation is mainly HTML5 required/type controls and form binding. |
| 41 | Is confirm password validated? | No. The form contains it, but `User` has no field and the controller does not compare it. |
| 42 | Are usernames unique? | Not by any explicit entity annotation or service check in this source. |
| 43 | How are admission dates converted? | `DateConverter` parses `yyyy-MM-dd`, registered through `WebMvcConfig`. |
| 44 | How are errors rendered? | Access denial uses `/403`; `ErrorPageController` maps servlet 403/404 and defaults other errors to `500`. |
| 45 | What is the logout workflow? | A GET `/logout` invalidates the session, clears authentication, and redirects to `/signin?logout`. |
| 46 | What security weakness exists in deletion? | Delete endpoints use GET, which violates safe-method semantics and makes accidental/cross-site triggering riskier. |
| 47 | What automated tests are present? | Only a Spring Boot context-load test. |
| 48 | Why might that test need MySQL? | It starts the full application context with the configured datasource and Hibernate schema behavior. |
| 49 | What frontend model is used? | Server-rendered Thymeleaf pages styled with Bootstrap/custom assets; there is no SPA framework. |
| 50 | What would you improve first? | Link users to patient IDs, add Bean Validation and staff administration, remove plaintext compatibility/GET deletes, verify bill totals, and add security/workflow tests. |

## 26. Viva questions

These concise answers can be expanded during a viva with examples from the diagrams and endpoint tables above.

| # | Viva question | Short answer |
|---:|---|---|
| 1 | What is MVC? | Separation of domain/model data, request-handling controllers, and rendered views. |
| 2 | Where is the model in this project? | JPA entity objects and controller `Model` attributes passed to Thymeleaf. |
| 3 | Where is the view? | HTML files under `src/main/resources/templates`. |
| 4 | Where is the controller? | Classes annotated `@Controller` under `com.hms.controller`. |
| 5 | What does `@SpringBootApplication` combine? | Configuration, auto-configuration, and component scanning. |
| 6 | What is dependency injection? | Spring supplies required collaborating beans, here mostly through `@Autowired` or constructors. |
| 7 | What is a Spring bean? | An object created and managed by the Spring application context. |
| 8 | What does `@Controller` do? | Registers a class as an MVC handler whose methods return views/redirects. |
| 9 | What does `@Service` communicate? | The class represents application/business service logic and is component-scanned. |
| 10 | What does `@Repository` communicate? | The interface/class belongs to persistence and participates in exception translation. |
| 11 | What does `@Entity` do? | Marks a Java class for JPA persistence mapping. |
| 12 | What is ORM? | Mapping between object fields/relationships and relational tables/keys. |
| 13 | Why use `JpaRepository`? | It provides standard CRUD, paging infrastructure, and derived-query support without implementation boilerplate. |
| 14 | What is a derived query? | A repository method whose name expresses the query, such as `findByPatientNameIgnoreCase`. |
| 15 | What does `GenerationType.IDENTITY` mean? | The database generates each numeric primary key on insert. |
| 16 | What does `@ManyToOne` mean? | Many child rows may reference one parent, such as many prescriptions for one patient. |
| 17 | What is a foreign key here? | A join column such as `PRESCRIPTION.patient_id` referencing `PATIENT.patient_id`. |
| 18 | Why use `EnumType.STRING`? | It stores readable stable role names instead of fragile numeric ordinals. |
| 19 | What is Thymeleaf? | A server-side Java template engine that renders HTML using model values. |
| 20 | What does `th:object` do? | Selects the form-backing object used by `th:field`. |
| 21 | What does `th:each` do? | Iterates over a model collection to generate repeated markup such as table rows. |
| 22 | What does `sec:authorize` do? | Conditionally renders markup according to the authenticated user's authorities. |
| 23 | What is form binding? | Spring populates an object from matching request parameter names. |
| 24 | What does `@ModelAttribute` do here? | Binds submitted form fields to an entity parameter. |
| 25 | What does `@RequestParam` do? | Reads a named scalar form/query value such as `patientId`. |
| 26 | What does `@PathVariable` do? | Reads a value embedded in the URL path, usually a record ID. |
| 27 | Why redirect after POST? | Post/Redirect/Get prevents accidental form resubmission on refresh. |
| 28 | What is a flash attribute? | Temporary redirect-scoped data used here for success messages. |
| 29 | What is authentication? | Establishing the user's identity from credentials. |
| 30 | What is authorization? | Deciding whether the authenticated identity may perform a request. |
| 31 | What is BCrypt? | A salted adaptive password-hashing algorithm used for new account passwords. |
| 32 | Why should passwords not be plaintext? | A database leak would immediately reveal reusable user credentials. |
| 33 | What is `UserDetailsService`? | Spring Security's interface for loading a user principal by username. |
| 34 | What is `DaoAuthenticationProvider`? | A provider that uses `UserDetailsService` and `PasswordEncoder` to authenticate credentials. |
| 35 | What is an authority? | A granted permission string; this project supplies one `ROLE_*` authority per user. |
| 36 | What is an HTTP session? | Server-associated state across browser requests, including authenticated security context. |
| 37 | What happens on invalid session? | Security redirects to `/signin?expired`. |
| 38 | What is CSRF? | Forging a state-changing request from another site using a victim's session; Spring Security protection remains enabled for POST. |
| 39 | Why should DELETE not use GET? | GET should be safe/idempotent for navigation and can be prefetched or triggered unintentionally. |
| 40 | What does `ddl-auto=update` do? | Automatically adjusts the database schema based on mapped entities. |
| 41 | Why avoid it in mature production deployments? | Automatic changes are less reviewable/repeatable than versioned migrations. |
| 42 | What is the role of Maven? | Resolving dependencies, compiling, testing, packaging, and running the app. |
| 43 | What is the Maven Wrapper? | Checked-in launchers that download/use the project's Maven distribution consistently. |
| 44 | What is embedded Tomcat? | The servlet web server packaged and started by the Spring Boot web application. |
| 45 | Why is server-side validation necessary? | Browser checks can be bypassed by crafted requests. |
| 46 | Why use a DTO? | To validate and constrain request/response fields without exposing persistence entities directly; this project lacks DTOs. |
| 47 | What is a transaction? | A unit of database work that succeeds or rolls back atomically; explicit workflow transaction design is minimal here. |
| 48 | What is a context-load test? | A test that verifies Spring can create the configured application context. |
| 49 | What is the main data-model weakness? | User/patient and appointment parties are not connected through stable foreign keys. |
| 50 | Is the system production-ready? | No; it is a working academic CRUD/security prototype with documented validation, security, testing, and operational gaps. |

## 27. Resume descriptions

### Short version

Built a role-based Hospital Management System using Java 17, Spring Boot, Spring MVC, Spring Security, Thymeleaf, JPA/Hibernate, and MySQL, supporting protected CRUD workflows for patients, doctors, appointments, prescriptions, medical history, and billing.

### Medium version

Developed a full-stack, server-rendered Hospital Management System with Java 17 and Spring Boot 3.2.4. Implemented layered MVC architecture, MySQL persistence through Spring Data JPA/Hibernate, BCrypt form authentication, five role-based dashboards, patient-scoped appointment/history views, prescription relationships, billing CRUD, admin statistics, and responsive Thymeleaf/Bootstrap interfaces.

### Long version

Designed and implemented an academic Hospital Management System as a Spring Boot MVC monolith. Structured the application into controller, service, repository, entity, configuration, and security layers; modeled seven persistent entities and four JPA relationships in MySQL; built complete CRUD screens for patient, doctor, appointment, prescription, medical-history, and bill workflows; and added a database-backed Spring Security login with BCrypt, session handling, five roles, URL authorization, and Thymeleaf role-aware components. Added live administrator counters, patient-specific name-filtered views, Maven packaging, custom error pages, responsive Bootstrap styling, and baseline context testing while documenting production-hardening opportunities.

## 28. GitHub presentation notes

This README is formatted for GitHub with badges, linked contents, tables, Mermaid architecture/ER/UML/sequence diagrams, deployment commands, test cases, and screenshot slots. Before publishing:

1. Initialize or restore Git history; this workspace copy currently has no `.git` metadata.
2. Replace screenshot placeholders with sanitized images.
3. Add the real repository URL only after it is known; do not use a placeholder clone URL.
4. Add a license only after the owner chooses and commits one—none is present now.
5. Remove secrets from properties and rotate any credential that has been shared.
6. Add CI only after tests can use an isolated database; no active GitHub Actions application workflow is present.
7. Keep generated `target/` and IDE `bin/` output out of commits.

## 29. Conclusion

The Hospital Management System demonstrates a coherent Spring Boot MVC application from browser forms through secured controllers and service/repository layers to a relational MySQL model. Its implemented strength is a clear, role-aware set of hospital CRUD workflows with connected prescriptions, histories, and bills. Its boundaries are equally important: reporting, consultation, invoicing, and real payment processing are not implemented, and production use would require stronger identity relationships, validation, testing, auditing, secrets management, and operational controls.

## 30. References

- [Java SE 17 documentation](https://docs.oracle.com/en/java/javase/17/)
- [Spring Boot reference documentation](https://docs.spring.io/spring-boot/reference/)
- [Spring Framework Web MVC documentation](https://docs.spring.io/spring-framework/reference/web/webmvc.html)
- [Spring Security reference documentation](https://docs.spring.io/spring-security/reference/)
- [Spring Data JPA reference documentation](https://docs.spring.io/spring-data/jpa/reference/)
- [Hibernate ORM user guide](https://docs.jboss.org/hibernate/orm/current/userguide/html_single/Hibernate_User_Guide.html)
- [Thymeleaf documentation](https://www.thymeleaf.org/documentation)
- [Bootstrap 5 documentation](https://getbootstrap.com/docs/5.0/getting-started/introduction/)
- [MySQL 8.0 reference manual](https://dev.mysql.com/doc/refman/8.0/en/)
- [Apache Maven guides](https://maven.apache.org/guides/)
- [Git documentation](https://git-scm.com/doc)
- [GitHub documentation](https://docs.github.com/)
- [Visual Studio Code documentation](https://code.visualstudio.com/docs)

---

**Documentation verification:** prepared from the active Java source, Maven configuration, application properties, Thymeleaf templates, static assets, and test source in this project. Generated `target/`/`bin/` copies were not treated as the source of truth. Feature ideas are labeled as future enhancements, and empty placeholders are labeled non-implemented.
