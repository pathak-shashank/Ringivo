# Phase 2: Super Admin Portal - Implementation Guide

## Objective
Create a dedicated dashboard for SUPER_ADMIN to manage all clinics, trials, subscriptions, and revenue.

---

## Database Queries Needed

### Query 1: Clinic Statistics
```sql
SELECT
    COUNT(*) FILTER (WHERE status = 'ACTIVE') active_count,
    COUNT(*) FILTER (WHERE status = 'SUSPENDED') suspended_count,
    COUNT(*) FILTER (WHERE subscription_plan = 'TRIAL' AND status = 'ACTIVE') trial_active,
    COUNT(*) FILTER (WHERE subscription_plan = 'TRIAL' AND status = 'EXPIRED_TRIAL') trial_expired,
    COUNT(*) FILTER (WHERE subscription_plan != 'TRIAL' AND status = 'ACTIVE') paid_active,
    COUNT(*) total_clinics
FROM clinics;
```

### Query 2: Monthly Revenue
```sql
SELECT
    subscription_plan,
    COUNT(*) count,
    SUM(plan_pricing) total_revenue
FROM clinics
WHERE subscription_plan != 'TRIAL' AND status = 'ACTIVE'
GROUP BY subscription_plan;
```

---

## New Services to Create

### 1. ClinicDashboardService
```java
@Service
@RequiredArgsConstructor
public class ClinicDashboardService {
    private final ClinicRepository clinicRepository;
    private final AppointmentRepository appointmentRepository;
    private final MissedCallRepository missedCallRepository;
    
    public DashboardStatsDto getStats() {
        // Clinic counts
        long active = clinicRepository.countByStatus(ClinicStatus.ACTIVE);
        long suspended = clinicRepository.countByStatus(ClinicStatus.SUSPENDED);
        long trialActive = clinicRepository.countBySubscriptionPlanAndStatus(TRIAL, ACTIVE);
        long trialExpired = clinicRepository.countByStatus(ClinicStatus.EXPIRED_TRIAL);
        
        // Appointment stats
        long totalAppointments = appointmentRepository.count();
        
        // Missed call stats  
        long totalMissedCalls = missedCallRepository.count();
        long recoveredCalls = missedCallRepository.countByRecovered(true);
        
        return new DashboardStatsDto(active, suspended, trialActive, trialExpired, 
                                     totalAppointments, totalMissedCalls, recoveredCalls);
    }
    
    public List<SubscriptionRevenueDto> getRevenueByPlan() {
        // Query and calculate revenue
    }
    
    public List<ClinicExpiringTrialsDto> getExpiringTrials(int daysUntilExpiry) {
        LocalDate cutoff = LocalDate.now().plusDays(daysUntilExpiry);
        return clinicRepository.findBySubscriptionPlanAndTrialEndDateBefore(TRIAL, cutoff);
    }
}
```

### 2. TrialManagementService (extends SubscriptionService)
```java
@Service
@RequiredArgsConstructor
public class TrialManagementService {
    private final ClinicRepository clinicRepository;
    private final EmailService emailService;
    
    // Scheduled job to expire trials
    @Scheduled(cron = "0 0 * * * *") // Daily
    @Transactional
    public void expireExpiredTrials() {
        LocalDate today = LocalDate.now();
        List<Clinic> expiredTrials = clinicRepository
            .findBySubscriptionPlanAndTrialEndDateBeforeAndStatus(TRIAL, today, ACTIVE);
        
        for (Clinic clinic : expiredTrials) {
            clinic.setStatus(ClinicStatus.EXPIRED_TRIAL);
            clinicRepository.save(clinic);
            
            // Send notification email
            emailService.sendTrialExpiredNotification(clinic);
        }
    }
    
    public List<ClinicExpiringTrialsDto> getExpiringIn(int days) {
        LocalDate cutoff = LocalDate.now().plusDays(days);
        return clinicRepository.findByTrialEndDate(cutoff);
    }
}
```

---

## New Controllers to Create

### ClinicManagementController (SUPER_ADMIN only)
```java
@RestController
@RequestMapping("/api/admin/clinics")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class ClinicManagementController {
    private final ClinicService clinicService;
    private final ClinicDashboardService dashboardService;
    
    @GetMapping("/stats")
    public DashboardStatsResponse getStats() {
        return dashboardService.getStats();
    }
    
    @GetMapping("/expiring-trials")
    public List<ClinicExpiringTrialsResponse> getExpiringTrials(
            @RequestParam(defaultValue = "7") int days) {
        return dashboardService.getExpiringTrials(days);
    }
    
    @GetMapping("/revenue")
    public RevenueReportResponse getRevenue() {
        return dashboardService.getRevenueReport();
    }
    
    @GetMapping
    public PageResponse<ClinicResponse> listWithFilters(
            @RequestParam(required = false) ClinicStatus status,
            @RequestParam(required = false) SubscriptionPlan plan,
            Pageable pageable) {
        return clinicService.listWithFilters(status, plan, pageable);
    }
}
```

### TrialManagementController
```java
@RestController
@RequestMapping("/api/admin/trials")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class TrialManagementController {
    private final TrialManagementService trialService;
    
    @GetMapping("/expiring")
    public List<TrialExpiringResponse> getExpiringTrials(
            @RequestParam(defaultValue = "7") int daysUntilExpiry) {
        return trialService.getExpiringTrials(daysUntilExpiry);
    }
    
    @PostMapping("/{clinicId}/extend")
    public ResponseEntity<MessageResponse> extend(
            @PathVariable UUID clinicId,
            @RequestParam int additionalDays) {
        trialService.extendTrial(clinicId, additionalDays);
        return ResponseEntity.ok(new MessageResponse("Trial extended"));
    }
}
```

---

## New DTOs to Create

```java
// DashboardStatsResponse.java
public record DashboardStatsResponse(
    long activeClinics,
    long suspendedClinics,
    long activeTrialClinics,
    long expiredTrialClinics,
    long paidActiveClinics,
    long totalAppointments,
    long totalMissedCalls,
    long recoveredCalls,
    double conversionRate
) {}

// ClinicExpiringTrialsResponse.java
public record ClinicExpiringTrialsResponse(
    UUID clinicId,
    String clinicName,
    LocalDate trialEndDate,
    int daysRemaining
) {}

// RevenueReportResponse.java
public record RevenueReportResponse(
    Map<String, MonthlyRevenue> monthlyRevenue,
    Map<String, Long> revenueByPlan,
    double estimatedMRR,
    double estimatedARR
) {}
```

---

## New Repository Methods

### ClinicRepository enhancements
```java
@Repository
public interface ClinicRepository extends JpaRepository<Clinic, UUID> {
    long countByStatus(ClinicStatus status);
    
    long countBySubscriptionPlanAndStatus(SubscriptionPlan plan, ClinicStatus status);
    
    List<Clinic> findBySubscriptionPlanAndTrialEndDateBefore(SubscriptionPlan plan, LocalDate date);
    
    List<Clinic> findByStatusAndSubscriptionPlan(Pageable pageable, ClinicStatus status, SubscriptionPlan plan);
}
```

---

## Frontend Components Needed

### `/admin/dashboard`
- Cards showing: Active Clinics, Trial Clinics, Suspended Clinics, Paid Revenue
- Charts: Clinic growth over time, subscription plan distribution
- Recent activities: New signups, trial expirations, upgrades

### `/admin/clinics`
- Table: List all clinics with status, plan, trial end date, actions
- Filters: By status, by plan, by creation date
- Actions: View details, suspend, activate, upgrade trial

### `/admin/trials`
- List expiring trials (next 7, 14, 30 days)
- Bulk actions: Extend trial, send reminder email
- Charts: Trial to paid conversion rate

### `/admin/revenue`
- Revenue chart (monthly, yearly)
- Breakdown by subscription plan
- MRR and ARR calculations

---

## Implementation Order

1. Create database queries and test with `psql`
2. Create DTOs
3. Create TrialManagementService
4. Create ClinicDashboardService
5. Add repository methods
6. Create controllers
7. Create frontend components
8. Test with sample data

---

## Estimated Timeline: 2-3 hours


