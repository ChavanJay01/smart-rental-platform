# RentEase — Smart Rental Property Management System

A complete guide to what this project is, why it exists, how it's built, and how every
piece fits together — written so someone opening this project for the first time can
understand it without asking anyone else.

---

## 1. The problem this project solves

Renting a property in the real world is normally scattered across WhatsApp messages,
phone calls, cash handovers, and paper agreements. That creates a specific set of
problems:

- **Tenants** don't know if their rent application was even seen, can't track what
  they owe, have no record of when they paid, and have to call someone every time
  something breaks.
- **Property owners** don't have a single place to see which of their properties are
  occupied, how much revenue is coming in, or who's behind on rent.
- **Property managers** (people hired by owners to run the day-to-day operations)
  need to act on an owner's behalf without being able to see or touch the owner's
  full financial picture or unrelated properties.
- **Nobody has a paper trail.** No proof of what was agreed, when rent was paid, or
  what the security deposit deductions were for.

**RentEase's solution**: one system where a property listing, a rental application,
a lease, a bill, a payment, and a maintenance request are all real, linked database
records — not messages that get lost. Every action (approve an application, pay a
bill, mark a repair done) updates a real record that every relevant party can see,
with strict rules about who is allowed to see and touch what.

---

## 2. Technology used, and why

| Layer | Technology | Why this choice |
|---|---|---|
| Backend language | Java 21 | Modern LTS Java release; used with Spring Boot for a mature, well-documented ecosystem |
| Backend framework | Spring Boot 3.3 | Industry-standard for REST APIs; handles dependency injection, web server, and configuration |
| Security | Spring Security + JWT (jjwt) | Stateless authentication — the server doesn't need to remember who's logged in, it just verifies a signed token on every request |
| Password storage | BCrypt | One-way hashing; even if the database is ever leaked, raw passwords are never recoverable |
| Database access | Spring Data JPA + Hibernate | Lets Java classes represent database tables directly ("entities"), so you write Java, not raw SQL, for most operations |
| Database | PostgreSQL (production), H2 (tests only) | PostgreSQL is a robust, free, production-grade relational database. H2 is an in-memory database used **only** when running automated tests, so tests never touch your real data |
| Validation | Jakarta Bean Validation | Rejects bad input (empty names, negative rent, invalid emails) before it ever reaches business logic |
| API documentation | Springdoc OpenAPI (Swagger UI) | Auto-generates a web page listing every API endpoint, so you can test them without writing frontend code |
| PDF generation | OpenPDF | Generates lease agreements and payment receipts as downloadable PDF files |
| Build tool | Maven | Manages Java dependencies and compiles/packages the backend |
| Frontend framework | React 18 | Component-based UI library — the standard choice for building interactive single-page applications |
| Frontend build tool | Vite | Fast dev server and bundler for the React app |
| Styling | Tailwind CSS | Utility-based CSS — styles are defined once as shared classes (`.card`, `.btn-primary`) and reused everywhere, so a single theme change updates the whole app |
| Routing | React Router | Handles page navigation without full page reloads |
| HTTP client | Axios | Makes API calls from the frontend to the backend, with a shared interceptor that automatically attaches the login token to every request |
| Charts | Recharts | (Available for future analytics/reporting visuals) |

**Why backend and frontend are separate projects**: the backend is a pure REST
API — it has no idea what a button or a webpage looks like, it only returns JSON
data. The frontend is a completely independent React app that calls that API. This
means either side can be replaced or scaled independently, and it's the same pattern
used by virtually all modern web applications.

---

## 3. Architecture — how a request actually flows

Every action in this app follows the same path, front to back:

```
Browser (React app, port 3001)
   |  user clicks a button
   v
React component (e.g. Properties.jsx)
   |  calls a function from api/index.js
   v
Axios HTTP request -> attaches JWT token automatically
   |
   v
Spring Boot backend (port 8081)
   |
   v
JwtAuthenticationFilter -> verifies the token, identifies who's making the request
   |
   v
Controller (e.g. PropertyController) -> the URL/HTTP-method entry point
   |
   v
Service (e.g. PropertyService) -> the actual business logic and permission checks live here
   |
   v
Repository (e.g. PropertyRepository) -> Spring Data JPA, generates the SQL automatically
   |
   v
PostgreSQL database -> the data is actually read/written
   |
   v
Response flows back up the same chain as JSON -> React updates the screen
```

**Why the Service layer matters most**: this is where every permission check lives
(e.g. "can this user actually delete this property?"). Controllers never talk to the
database directly, and they never make security decisions — they just route the
request to the right service method.

### Backend folder structure

```
backend/src/main/java/com/rentease/
├── entity/       -> One Java class per database table (User, Property, Lease, Bill, ...)
├── repository/   -> Interfaces that give you database queries almost for free
├── service/      -> All business logic AND all permission/ownership checks
├── controller/   -> REST endpoints (URLs) - thin, just calls the right service method
├── dto/          -> "Data Transfer Objects" - the exact shape of data sent to/from the API
│                    (never expose entities directly - this is what keeps passwords out
│                    of API responses, for example)
├── security/     -> JWT creation/validation, and the filter that runs on every request
├── config/       -> Spring Security rules, CORS, file upload paths, and DataSeeder
└── exception/    -> Turns Java exceptions into clean JSON error responses with correct
                     HTTP status codes (400, 401, 403, 404, 500) instead of raw stack traces
```

### Frontend folder structure

```
frontend/src/
├── api/          -> Every backend call lives here as one small function (index.js),
│                    plus the shared Axios client that attaches the auth token (client.js)
├── context/      -> AuthContext - holds who's currently logged in, available anywhere
├── components/   -> Shared UI: Navbar (changes based on role), toasts, status badges,
│                    loading/error/empty states, the error boundary that catches crashes
├── pages/        -> One file per screen (Dashboard, Properties, Leases, Billing, ...)
└── App.jsx       -> Maps URLs to pages, and protects pages by role
```

---

## 4. Database — what actually gets stored

**Engine**: PostgreSQL, database name `rentease` (see `application.yml` to change the
connection details). Tables are created and updated **automatically** on startup by
Hibernate (`ddl-auto: update`) - you never write `CREATE TABLE` yourself.

| Table | What it stores | Key relationships |
|---|---|---|
| `users` | Every account - admins, owners, managers, tenants | - |
| `properties` | Every listing: address, rent, deposit, bedrooms, amenities, availability | belongs to one owner, optionally one manager |
| `property_images` | Every uploaded photo for a property | belongs to one property; one is marked "primary" |
| `bookings` | Rental applications ("I want to rent this") | belongs to one tenant and one property |
| `leases` | The actual signed agreement once an application is approved | created from one booking; belongs to one tenant and one property |
| `bills` | Rent/electricity/water/maintenance/tax charges | belongs to one lease |
| `payments` | A record of an actual payment made against a bill | belongs to one bill |
| `maintenance_tickets` | Repair requests raised by tenants | belongs to one tenant and one property |
| `maintenance_comments` | Messages exchanged about a specific ticket | belongs to one ticket |
| `notifications` | In-app alerts ("your application was approved") | belongs to one user |

The relationship chain that matters most for security:

```
User (owner) --owns--> Property --has--> Lease --has--> Bill --has--> Payment
User (manager) --assigned to--> Property
User (tenant) --holds--> Lease, Booking, Bill, Maintenance Ticket
```

Every permission check in the backend walks this chain: "does the property this bill
belongs to actually belong to (or is managed by) the person asking?" That's how a
tenant changing a URL from `/leases/12` to `/leases/13` gets blocked if lease 13 isn't
theirs - the check isn't based on trusting what the frontend sends, it's re-verified
against the database on every single request.

---

## 5. Roles - who exists, and what each one can actually do

There are **4 roles**. This is the part that's easy to get wrong (and an earlier
version of this project did) - a manager and an owner having identical permissions
defeats the purpose of having both roles. Here's what's actually enforced:

### ADMIN - full platform control
- Create, view, enable, and disable **any** user account, and change anyone's role
- See platform-wide statistics: total users, total properties, total revenue collected
  across every owner
- Can manage any property regardless of who owns or manages it
- The only role that bypasses all ownership checks

### PROPERTY_OWNER - owns the asset, sees the money
- Full control over **their own** properties only: create, edit, **permanently delete**,
  upload/manage images, change availability
- Approve or reject rental applications for their properties
- Create leases, bills; terminate leases; settle security deposits
- **Sees financial reports** - total revenue collected is visible on their dashboard
- Can optionally delegate day-to-day work to a manager, but retains ultimate control

### PROPERTY_MANAGER - runs day-to-day operations, no financial visibility, no delete rights
- Can manage only the properties an owner has specifically assigned to them
  (`property.manager_id` must match)
- Can create/edit properties, upload images, approve applications, create leases and
  bills, and progress maintenance tickets - same day-to-day operational powers as an
  owner
- **Cannot permanently delete a property** - only deactivate it. Deleting a property
  is treated as an ownership decision, not an operational one; a manager who tries
  gets a 403 Forbidden.
- **Cannot see revenue/financial totals** - the dashboard shows a "Financial reports
  are visible to the property owner only" message instead of a number. A manager
  operates the property; they don't get visibility into what the owner earns from it.
- Cannot touch a property they're not assigned to, even if they're a manager for a
  different one

### TENANT - their own records only, nothing else
- Browse and search all publicly available properties (no login required to browse)
- Apply for a property; cancel their own pending application
- View only their own leases, bills, payments, and maintenance tickets
- Pay a bill; download their own receipts and lease PDF
- Raise a maintenance ticket **only** for a property they currently hold an active
  lease on (you can't file a ticket against a property you don't live in - this is
  checked server-side, not just hidden in the UI)
- Message the property's manager/owner about a specific maintenance ticket
- Cannot see any other tenant's data, even by guessing a URL/ID

### The one universal rule
No matter what the frontend sends, **every ID is re-verified against who's actually
logged in, server-side, on every request.** A tenant can't view another tenant's
lease by editing the URL; a manager can't edit a property they're not assigned to by
guessing its ID. This is enforced primarily by two components:
- `PropertyAccessGuard` - the single place that decides "can this user manage this
  property," reused everywhere a property is touched
- Per-service checks like "is this booking/lease/bill actually associated with the
  logged-in tenant" before returning any data

---

## 6. Everything the app actually does, feature by feature

**Authentication**
Register (tenant/owner self-register; manager/admin accounts are created by an
admin), log in, JWT issued and stored, automatic logout on an expired/invalid token,
disabling a user immediately invalidates their existing session - not just future
logins.

**Properties**
Full CRUD, multiple image upload per property with a primary image and drag-style
reordering, public search with keyword/city/rent range/bedroom filters and sorting,
availability toggling.

**Rental applications**
Tenant applies with a move-in date and notes; owner/manager approves or rejects;
duplicate pending applications for the same property are blocked.

**Leases**
Created from an approved application; renewal (extend end date); termination;
security deposit settlement with automatic refund calculation (deposit minus
deductions); downloadable PDF lease document.

**Billing & payments**
Itemized bills by type (rent, electricity, water, maintenance, tax) with optional
discounts and late fees; simulated payment (no real payment gateway needed for this
project); duplicate-payment prevention; downloadable PDF receipt.

**Maintenance**
Ticket lifecycle PENDING -> ASSIGNED -> IN_PROGRESS -> RESOLVED; priority levels with
automatic SLA due-time calculation; overdue tickets are flagged; a real two-way
message thread per ticket between the tenant and the managing owner/manager.

**Notifications**
In-app alerts fire automatically on key events (application approved/rejected, lease
created, payment received, new maintenance message, etc.), with unread counts shown
in the navbar.

**Dashboards**
Every role sees different, real, aggregated numbers pulled live from the database -
never hardcoded.

---

## 7. Demo accounts

Created automatically the first time the backend starts (see `DataSeeder.java`).
Safe to restart the backend repeatedly - it won't duplicate accounts or demo data.

| Role | Email | Password |
|---|---|---|
| Admin | admin@rentease.com | Admin@123 |
| Property Owner | owner@rentease.com | Owner@123 |
| Property Manager | manager@rentease.com | Manager@123 |
| Tenant (has an active lease + bills) | tenant@rentease.com | Tenant@123 |
| Tenant (has a pending application) | sneha.tenant@rentease.com | Tenant@123 |

The database is also seeded with 40 sample properties (with real generated images)
across major Indian cities, so search/filter/sort all have real data to work with
immediately.

---

## 8. How to run it

**Backend** (port 8081):
1. Create a PostgreSQL database named `rentease`.
2. Import `backend/` into Eclipse as an existing Maven project (or run
   `mvn spring-boot:run` from a terminal).
3. Run `RenteaseApplication`. Tables are created automatically on first start.
4. Swagger UI (browse/test every endpoint): `http://localhost:8081/swagger-ui.html`
5. `mvn test` runs the full integration test suite against an in-memory H2 database -
   it never touches your real Postgres data.

**Frontend** (port 3001), from a terminal - **not** Eclipse, this is a separate
Node.js project:
```
cd frontend
npm install
npm run dev
```
Then open `http://localhost:3001`.

---

## 9. What's honestly not built yet

Vendor/contractor management, SLA breach escalation notifications, move-in/move-out
inspection reports, tenant favorites, side-by-side property comparison, a
recommendation engine, an interactive map view, and real email delivery (only
in-app notifications exist). These are flagged here deliberately rather than left
for you to discover - they were scoped out of this build to keep what does exist
fully real and tested, rather than having everything half-working.
