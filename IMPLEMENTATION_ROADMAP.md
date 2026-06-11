# Ringivo SaaS Platform - Implementation Roadmap

## Current Status Analysis

### ✅ Already Implemented
- Clinic & UserAccount entities with multi-tenant foundation
- TenantContext for thread-local tenant isolation
- JWT authentication integrated with TenantContext
- Role enum (SUPER_ADMIN, CLINIC_ADMIN, RECEPTIONIST)
- BaseAuditEntity (UUID PK, createdAt/updatedAt, createdBy/updatedBy)
- ClinicSettings entity for per-clinic configuration
- Appointment, Patient, MissedCall, IvrLog entities
- Flyway migrations infrastructure
- Core repositories, services, controllers pattern
- DTO-based API pattern
- RBAC with @PreAuthorize

### ⚠️ Needs Enhancement
- Subscription/trial tracking (no subscription fields on Clinic entity yet)
- Public registration flow (no registration endpoint)
- User management (no user CRUD endpoints yet)
- Subscription validation middleware (blocks expired trials/subscriptions)
- Email verification system
- Password reset flow
- User impersonation (for SUPER_ADMIN)
- Support ticket system
- UI for all modules

---

## Phase Implementation Strategy

### Phase 1: Multi-Tenant Foundation Enhancements
**Objective:** Add subscription and trial tracking to Clinic entity. Implement subscription validation logic.

**Files to Modify:**
- `Clinic.java` entity: Add status, trial dates, subscription fields
- `V2__add_subscription.sql`: Flyway migration
- `ClinicService`: Add subscription logic
- Create `SubscriptionService`
- Create `SubscriptionValidator` middleware
- Update `AuthService` to validate subscription on login

**Deliverables:**
- Clinic entity with subscription fields
- SubscriptionPlan enum (TRIAL, STARTER, PROFESSIONAL, ENTERPRISE)
- ClinicStatus enum (ACTIVE, SUSPENDED, EXPIRED_TRIAL, INACTIVE)
- Subscription validation logic
- Updated schema

**Timeline:** 1-2 hours

---

### Phase 2: Super Admin Portal
**Objective:** Create admin dashboard with clinic, trial, and subscription management.

**Components:**
- `ClinicAdminController` (new): List/view clinics for SUPER_ADMIN
- `SubscriptionController` (new): Manage subscriptions
- `TrialController` (new): Manage trials
- Frontend pages for admin portal

**Timeline:** 2-3 hours

---

### Phase 3: Public Registration
**Objective:** Self-service clinic signup with automatic trial activation.

**Components:**
- `RegistrationController` (new): POST /api/auth/register
- `RegistrationService` (new): Create clinic, admin user, trial
- Email verification (optional for MVP)
- Frontend registration page

**Timeline:** 2-3 hours

---

### Phase 4: User Management
**Objective:** CRUD operations for clinic users.

**Components:**
- `UserController` (new): Create/edit/delete/activate users
- `UserService` enhancements
- User list page in frontend

**Timeline:** 1-2 hours

---

### Phase 5-9: Core Module Enhancements
**Appointment, Patient, Missed Call, IVR, WhatsApp, Exotel, Google Calendar**

Most of this is already scaffolded. Focus on:
- Complete CRUD operations
- Advanced filtering/search
- Webhook integrations
- Calendar sync automation

**Timeline:** 4-6 hours per module

---

### Phase 10-16: Advanced Features
- Dashboard enhancements with Recharts
- Notifications system
- Audit logging
- Security hardening
- UI modernization
- Code quality improvements

**Timeline:** 5-8 hours

---

## Implementation Priority

**CRITICAL (Do First):**
1. Phase 1: Subscription foundation
2. Phase 3: Public registration
3. Phase 4: User management
4. Phase 2: Super admin portal

**HIGH (Do Next):**
5. Phase 5-7: Core CRUD completeness
6. Phase 8-10: Integration setups

**NORMAL (Polish):**
7. Phase 11-16: UI/UX, notifications, audit

---

## Database Migration Strategy

All schema changes use Flyway versioning:
- `V1__init_schema.sql` ✅ (existing)
- `V2__add_subscription.sql` (Phase 1)
- `V3__add_registration_fields.sql` (Phase 3)
- `V4__add_support_tickets.sql` (Phase 2)
- `V5__add_audit_logs.sql` (Phase 13)
- etc.

---

## Key Architecture Decisions

1. **Multi-Tenancy:** Thread-local TenantContext → all global filters automatically scoped to clinic_id
2. **RBAC:** Spring @PreAuthorize("hasRole(...)") at controller/service level
3. **Subscription Validation:** Custom annotation `@RequireActiveSubscription` to intercept calls
4. **DTOs:** Strict DTO mapping via MapStruct
5. **Webhooks:** Public, stateless, UUID-based call references
6. **External Providers:** Feature toggle pattern (enabled=false → simulated responses)

---

## Current Estimate

- **Phase 1-4 (MVP Foundations):** 8-12 hours of implementation + testing
- **Phase 5-10 (Core Features):** 10-15 hours
- **Phase 11-16 (Polish & Advanced):** 8-12 hours
- **Total Estimated Effort:** 30-40 hours for production-ready MVP

---

## Next Steps

1. Execute Phase 1: Multi-tenant subscription foundation
2. Execute Phase 3: Public registration
3. Execute Phase 4: User management
4. Then loop through remaining phases based on priority

**Recommended:** Complete Phase 1 → Phase 3 → Phase 4 as a cohesive "user onboarding flow" MVP.

