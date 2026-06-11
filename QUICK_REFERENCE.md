# Quick Reference Guide - Ringivo Development

Keep this handy during development.

---

## 🚀 Quick Start (5 Minutes)

### Run Locally
```bash
# Start everything
docker compose up --build

# Backend: http://localhost:8080
# Frontend: http://localhost:3000
# Swagger: http://localhost:8080/swagger-ui.html
```

### Test Credentials
```
Email: admin@ringivo.local
Password: Ringivo@12345
Role: CLINIC_ADMIN (connected to sample clinic)

Or:
Email: super@ringivo.local
Password: Ringivo@12345
Role: SUPER_ADMIN (can manage all clinics)
```

### Key Files to Know
```
Backend config: backend/src/main/resources/application.yml
Security: backend/src/main/java/com/ringivo/security/SecurityConfig.java
Tenants: backend/src/main/java/com/ringivo/util/TenantContext.java
Frontend client: frontend/src/api/client.js
```

---

## 🔑 Code Patterns (Copy-Paste Ready)

### Create a New Service

```java
@Service
@RequiredArgsConstructor
public class NewFeatureService {
    private final NewFeatureRepository repository;
    private final TenantService tenantService;
    
    @Transactional
    public FeatureResponse create(FeatureRequest request) {
        Clinic clinic = tenantService.currentClinic();
        
        Feature feature = new Feature();
        feature.setClinic(clinic);
        // Set other fields
        
        repository.save(feature);
        return toResponse(feature);
    }
    
    @Transactional(readOnly = true)
    public List<FeatureResponse> list(Pageable pageable) {
        Clinic clinic = tenantService.currentClinic();
        return repository.findByClinic(clinic, pageable)
            .map(this::toResponse)
            .toList();
    }
    
    private FeatureResponse toResponse(Feature feature) {
        return new FeatureResponse(
            feature.getId(),
            // Map other fields
        );
    }
}
```

### Create a New Controller

```java
@RestController
@RequestMapping("/api/feature")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('CLINIC_ADMIN', 'RECEPTIONIST')")
public class FeatureController {
    private final FeatureService service;
    
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FeatureResponse create(@Valid @RequestBody FeatureRequest request) {
        return service.create(request);
    }
    
    @GetMapping
    public PageResponse<FeatureResponse> list(@PageableDefault(size = 20) Pageable pageable) {
        return service.list(pageable);
    }
    
    @GetMapping("/{id}")
    public FeatureResponse get(@PathVariable UUID id) {
        return service.get(id);
    }
}
```

### Create DTOs (Records)

```java
// Request
public record FeatureRequest(
    @NotBlank String name,
    @NotNull Integer value
) {}

// Response
public record FeatureResponse(
    UUID id,
    UUID clinicId,
    String name,
    Integer value,
    LocalDateTime createdAt
) {}
```

### Create Flyway Migration

```sql
-- File: backend/src/main/resources/db/migration/V{n}__add_feature_table.sql
CREATE TABLE features (
    id UUID PRIMARY KEY,
    clinic_id UUID NOT NULL REFERENCES clinics(id),
    name VARCHAR(100) NOT NULL,
    value INTEGER NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    created_by VARCHAR(120) NOT NULL,
    updated_by VARCHAR(120) NOT NULL
);

CREATE INDEX idx_features_clinic ON features(clinic_id);
```

---

## 📋 Implementation Checklist

When implementing a new feature, go through this:

### Backend
- [ ] Create entity (extends BaseAuditEntity)
- [ ] Create DTOs (Request/Response records)
- [ ] Create repository (extends JpaRepository)
- [ ] Create service with @Transactional
- [ ] Create controller with @PreAuthorize
- [ ] Create Flyway migration
- [ ] Add @Valid annotations on DTOs
- [ ] Inject TenantService for tenant context
- [ ] Add Swagger/JavaDoc comments
- [ ] Test locally

### Frontend
- [ ] Create API client method
- [ ] Create React component/page
- [ ] Add useQuery/useMutation with React Query
- [ ] Add error handling
- [ ] Add loading states
- [ ] Verify auth flow
- [ ] Test with sample data

### Database
- [ ] Name migrations V{n} sequentially
- [ ] Include clinic_id for tenant isolation
- [ ] Add indexes for common queries
- [ ] Use TIMESTAMPTZ for dates
- [ ] Add constraints (NOT NULL, UNIQUE, FK)

---

## 🛡️ Security Checklist

Before committing code:

- [ ] Controller has @PreAuthorize or verified public endpoint
- [ ] Service validates TenantContext or uses TenantService
- [ ] No clinic can access another clinic's data
- [ ] DTOs don't expose passwords or sensitive fields
- [ ] SUPER_ADMIN endpoints blocked from regular users
- [ ] Input validation with @Valid annotations
- [ ] Exception handling doesn't leak sensitive info

---

## 🧪 Testing Checklist

- [ ] Create entity locally
- [ ] Retrieve with correct clinic isolation
- [ ] List with pagination
- [ ] Try to access from other clinic (should fail)
- [ ] Update/delete operations
- [ ] Edge cases (empty lists, null values)

### Quick Test Command
```bash
# Terminal 1: Start backend
cd backend && mvn spring-boot:run

# Terminal 2: Test endpoints
curl -H "Authorization: Bearer <token>" \
  http://localhost:8080/api/endpoint
```

---

## 📁 File Organization

```
backend/
├── controller/       # HTTP endpoints
├── service/         # Business logic
├── repository/      # Data access
├── entity/          # JPA entities
├── dto/             # Request/Response DTOs
├── mapper/          # MapStruct mappers
├── config/          # Configuration
├── security/        # Security filters
├── util/            # Utilities
└── resources/
    └── db/migration/  # Flyway migrations

frontend/
├── pages/           # Full pages
├── components/      # Reusable components
├── api/            # API clients
├── hooks/          # Custom hooks
└── utils/          # Utilities
```

---

## 🔍 Debugging Tips

### Backend

**Log TenantContext:**
```java
System.out.println("Clinic: " + TenantContext.clinicId());
System.out.println("Role: " + TenantContext.role());
```

**Check database directly:**
```bash
psql -h localhost -U ringivo -d ringivo
SELECT * FROM clinics;
SELECT * FROM user_accounts;
```

**Enable SQL logging:**
In `application.yml`:
```yaml
spring:
  jpa:
    properties:
      hibernate:
        format_sql: true
        use_sql_comments: true
logging:
  level:
    org.hibernate.SQL: DEBUG
```

### Frontend

**Check token:**
```javascript
// In browser console
localStorage.getItem('ringivo.accessToken')
localStorage.getItem('ringivo.refreshToken')
localStorage.getItem('ringivo.user')
```

**Mock API calls:**
```javascript
// In MSW (Mock Service Worker) or Postman
```

---

## 🚢 Deployment Checklist

Before deploying:

- [ ] Run `mvn clean compile` successfully
- [ ] Run tests: `mvn test`
- [ ] Check Flyway migrations compile
- [ ] Verify JWT_SECRET is strong in production
- [ ] Set EMAIL_ENABLED if using emails
- [ ] Configure CORS origins
- [ ] Run `npm run build` for frontend
- [ ] Verify no console errors
- [ ] Test in staging first

---

## 📞 Common Issues & Fixes

| Issue | Cause | Fix |
|-------|-------|-----|
| Clinic data leaked to other tenant | Missing clinic_id filter | Add `.findByClinicId(clinicId)` |
| 401 Unauthorized | Token expired | Token refresh happens auto in axios interceptor |
| User can't access resource | Wrong @PreAuthorize | Check role string: `@PreAuthorize("hasRole('ROLE_NAME')")` |
| API returns 403 | Not authenticated | Add `Authorization: Bearer <token>` header |
| Flyway fails | Syntax error | Check SQL against PostgreSQL docs |
| Email not sending | SERVICE disabled | Set `EMAIL_ENABLED=true` in env |
| CORS error | Origin not allowed | Add origin to `CORS_ALLOWED_ORIGINS` |

---

## 🎯 Naming Conventions

### Services
```java
FeatureService
FeatureManagementService (if complex)
```

### Controllers
```java
FeatureController (regular resources)
FeatureManagementController (admin operations)
AdminFeatureController (super admin only)
```

### Repositories
```java
FeatureRepository
```

### DTOs
```java
FeatureRequest (input)
FeatureResponse (output)
FeatureDetailResponse (detailed output)
```

### Entities
```java
Feature (singular)
```

### Enums
```java
FeatureStatus
FeatureType
```

### Tables (SQL)
```sql
features (plural, lowercase)
feature_types (with snake_case)
```

---

## 📚 Quick Lookup

### Where is tenant isolation enforced?
- `TenantContext.java` → ThreadLocal stores clinic
- `SecurityConfig.java` → Populates TenantContext from JWT
- Services use `tenantService.currentClinic()`
- Repositories add `.findByClinic(clinic, ...)`

### Where is RBAC enforced?
- `@PreAuthorize("hasRole(...)")` on controllers
- `CustomUserDetailsService.java` → Loads user details
- `UserPrincipal.java` → Extracts role from user
- Spring Security intercepts requests

### Where is JWT handled?
- `JwtService.java` → Creates/parses tokens
- `JwtAuthenticationFilter.java` → Validates on each request
- `SecurityConfig.java` → Configures filter chain
- Frontend `client.js` → Auto-refreshes on 401

### Where are external providers?
- `ExotelProvider.java` → Telephony
- `MetaCloudWhatsappProvider.java` → WhatsApp
- `GoogleCalendarClient.java` → Calendar
- All have `enabled` flag in `application.yml`

---

## 🎓 Essential Reads (30 minutes)

| Resource | Time | What You Learn |
|----------|------|-----------------|
| AGENTS.md | 5 min | Codebase structure & patterns |
| PHASE_1_COMPLETION.md | 10 min | What's implemented |
| Relevant PHASE_X_GUIDE.md | 15 min | Implementation details |

---

## 🔗 Important URLs

| Component | URL |
|-----------|-----|
| Frontend | http://localhost:3000 |
| Backend | http://localhost:8080 |
| Swagger API Docs | http://localhost:8080/swagger-ui.html |
| Database | localhost:5432 |
| PostgreSQL | psql -h localhost -U ringivo |

---

## 📞 Emergency Contacts

### Backend Hangs
```bash
# Kill old process
lsof -ti:8080 | xargs kill -9

# Restart
cd backend && mvn spring-boot:run
```

### Database Issues
```bash
# Check if postgres running
docker ps | grep postgres

# Check logs
docker logs ringivo-postgres-1

# Reset (caution!)
docker compose down -v && docker compose up --build
```

### Port Already in Use
```bash
# Find process on port
lsof -i:3000
lsof -i:8080

# Kill it
kill -9 <PID>
```

---

## ✨ Pro Tips

1. **Use Postman** for API testing instead of curl
2. **Enable SQL logging** when debugging queries
3. **Check TenantContext** if data is missing
4. **Use @Valid** on all DTOs - catches errors early
5. **Test RBAC** by switching roles in JWT payload
6. **Keep migrations small** - easier to rollback
7. **Use @Transactional(readOnly = true)** for queries
8. **Always commit Flyway migrations** - they're immutable

---

## 🚀 You're Ready!

You have the foundation. Now:

1. Read `PHASE_2_GUIDE.md` (or relevant phase)
2. Copy code patterns from above
3. Follow the implementation checklist
4. Test locally
5. Ask questions (see docs)

**Let's build something great! 🎉**


