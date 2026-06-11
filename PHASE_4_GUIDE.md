# Phase 4: User Management - Implementation Guide

## Objective
Enable clinic admins to manage their team members (staff, receptionists).

---

## User Management Flow

```
CLINIC_ADMIN views /team
    ↓
See all RECEPTIONIST users for this clinic
    ↓
Actions:
  - Add new user
  - Edit user details
  - Disable/enable user
  - Reset password
  - Delete user (soft)
```

---

## New DTOs

### CreateUserRequest.java
```java
public record CreateUserRequest(
    @NotBlank @Size(max = 140) String name,
    @NotBlank @Email @Size(max = 180) String email,
    @NotBlank @Size(min = 8, max = 100) String password,
    
    @NotNull Role role  // RECEPTIONIST or CLINIC_ADMIN
) {}
```

### UserResponse.java
```java
public record UserResponse(
    UUID id,
    String name,
    String email,
    Role role,
    boolean active,
    LocalDateTime lastLogin,
    LocalDateTime createdAt
) {}
```

### UpdateUserRequest.java
```java
public record UpdateUserRequest(
    @NotBlank @Size(max = 140) String name,
    @NotBlank @Email @Size(max = 180) String email
) {}
```

### PasswordResetRequest.java
```java
public record PasswordResetRequest(
    @UUID UUID userId,
    @NotBlank @Size(min = 8, max = 100) String newPassword
) {}
```

---

## Update Entity: Add lastLogin tracking

```java
// UserAccount.java - Add field
@Column
private LocalDateTime lastLogin;

// Update JwtAuthenticationFilter to set lastLogin
```

### V4 Flyway Migration
```sql
-- V4__add_user_last_login.sql
ALTER TABLE user_accounts ADD COLUMN last_login timestamptz;
CREATE INDEX idx_user_accounts_clinic_active ON user_accounts(clinic_id, active);
```

---

## New Service: UserManagementService

```java
@Service
@RequiredArgsConstructor
public class UserManagementService {
    private final UserAccountRepository userAccountRepository;
    private final TenantService tenantService;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    
    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        // Only CLINIC_ADMIN and SUPER_ADMIN can create users
        // Can only create RECEPTIONIST users (CLINIC_ADMIN cannot create another CLINIC_ADMIN)
        
        if (request.role() != Role.RECEPTIONIST) {
            throw new BadRequestException("Only RECEPTIONIST role can be created");
        }
        
        // Check email uniqueness
        if (userAccountRepository.findByEmailIgnoreCase(request.email()).isPresent()) {
            throw new BadRequestException("Email already exists");
        }
        
        Clinic clinic = tenantService.currentClinic();
        
        UserAccount user = new UserAccount();
        user.setClinic(clinic);
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(Role.RECEPTIONIST);
        user.setActive(true);
        
        userAccountRepository.save(user);
        
        // Send welcome email with login credentials
        try {
            emailService.sendUserWelcomeEmail(request.email(), request.name(), clinic.getName());
        } catch (Exception e) {
            log.warn("Failed to send user welcome email", e);
        }
        
        return toResponse(user);
    }
    
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> listClinicUsers(Pageable pageable) {
        Clinic clinic = tenantService.currentClinic();
        return PageResponse.from(
            userAccountRepository.findByClinicAndRoleNot(clinic, Role.SUPER_ADMIN, pageable)
                .map(this::toResponse)
        );
    }
    
    @Transactional(readOnly = true)
    public UserResponse getUser(UUID userId) {
        Clinic clinic = tenantService.currentClinic();
        UserAccount user = userAccountRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        if (!user.getClinic().getId().equals(clinic.getId())) {
            throw new BadRequestException("Cannot access user from another clinic");
        }
        
        return toResponse(user);
    }
    
    @Transactional
    public UserResponse updateUser(UUID userId, UpdateUserRequest request) {
        Clinic clinic = tenantService.currentClinic();
        UserAccount user = userAccountRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        if (!user.getClinic().getId().equals(clinic.getId())) {
            throw new BadRequestException("Cannot update user from another clinic");
        }
        
        // Check email uniqueness (if changed)
        if (!user.getEmail().equalsIgnoreCase(request.email())) {
            if (userAccountRepository.findByEmailIgnoreCase(request.email()).isPresent()) {
                throw new BadRequestException("Email already exists");
            }
        }
        
        user.setName(request.name());
        user.setEmail(request.email());
        userAccountRepository.save(user);
        
        return toResponse(user);
    }
    
    @Transactional
    public void disableUser(UUID userId) {
        Clinic clinic = tenantService.currentClinic();
        UserAccount user = userAccountRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        if (!user.getClinic().getId().equals(clinic.getId())) {
            throw new BadRequestException("Cannot disable user from another clinic");
        }
        
        if (user.getRole() == Role.CLINIC_ADMIN && 
            countActiveAdmins(clinic) <= 1) {
            throw new BadRequestException("Cannot disable last admin user");
        }
        
        user.setActive(false);
        userAccountRepository.save(user);
    }
    
    @Transactional
    public void enableUser(UUID userId) {
        Clinic clinic = tenantService.currentClinic();
        UserAccount user = userAccountRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        if (!user.getClinic().getId().equals(clinic.getId())) {
            throw new BadRequestException("Cannot enable user from another clinic");
        }
        
        user.setActive(true);
        userAccountRepository.save(user);
    }
    
    @Transactional
    public void resetPassword(UUID userId, String newPassword) {
        Clinic clinic = tenantService.currentClinic();
        UserAccount user = userAccountRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        if (!user.getClinic().getId().equals(clinic.getId())) {
            throw new BadRequestException("Cannot reset password for user from another clinic");
        }
        
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userAccountRepository.save(user);
        
        // Send password reset email
        try {
            emailService.sendPasswordResetNotification(user.getEmail(), user.getName());
        } catch (Exception e) {
            log.warn("Failed to send password reset email", e);
        }
    }
    
    private long countActiveAdmins(Clinic clinic) {
        return userAccountRepository.countByClinicAndRoleAndActive(clinic, Role.CLINIC_ADMIN, true);
    }
    
    private UserResponse toResponse(UserAccount user) {
        return new UserResponse(
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getRole(),
            user.isActive(),
            user.getLastLogin(),
            user.getCreatedAt()
        );
    }
}
```

---

## New Repository Methods

### UserAccountRepository enhancements
```java
@Repository
public interface UserAccountRepository extends JpaRepository<UserAccount, UUID> {
    Optional<UserAccount> findByEmailIgnoreCase(String email);
    
    Page<UserAccount> findByClinicAndRoleNot(Clinic clinic, Role role, Pageable pageable);
    
    Page<UserAccount> findByClinic(Clinic clinic, Pageable pageable);
    
    long countByClinicAndRoleAndActive(Clinic clinic, Role role, boolean active);
}
```

---

## New Controller: UserController

```java
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserManagementService userService;
    
    /**
     * List all users in current clinic
     * CLINIC_ADMIN can view their clinic users
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('CLINIC_ADMIN', 'SUPER_ADMIN')")
    public PageResponse<UserResponse> list(@PageableDefault(size = 20) Pageable pageable) {
        return userService.listClinicUsers(pageable);
    }
    
    /**
     * Create new user (CLINIC_ADMIN only - creates RECEPTIONIST)
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('CLINIC_ADMIN')")
    public UserResponse create(@Valid @RequestBody CreateUserRequest request) {
        return userService.createUser(request);
    }
    
    /**
     * Get user details
     */
    @GetMapping("/{userId}")
    @PreAuthorize("hasAnyRole('CLINIC_ADMIN', 'SUPER_ADMIN')")
    public UserResponse get(@PathVariable UUID userId) {
        return userService.getUser(userId);
    }
    
    /**
     * Update user
     */
    @PutMapping("/{userId}")
    @PreAuthorize("hasRole('CLINIC_ADMIN')")
    public UserResponse update(
            @PathVariable UUID userId,
            @Valid @RequestBody UpdateUserRequest request) {
        return userService.updateUser(userId, request);
    }
    
    /**
     * Disable user (soft delete)
     */
    @PutMapping("/{userId}/disable")
    @PreAuthorize("hasRole('CLINIC_ADMIN')")
    public ResponseEntity<MessageResponse> disable(@PathVariable UUID userId) {
        userService.disableUser(userId);
        return ResponseEntity.ok(new MessageResponse("User disabled"));
    }
    
    /**
     * Re-enable user
     */
    @PutMapping("/{userId}/enable")
    @PreAuthorize("hasRole('CLINIC_ADMIN')")
    public ResponseEntity<MessageResponse> enable(@PathVariable UUID userId) {
        userService.enableUser(userId);
        return ResponseEntity.ok(new MessageResponse("User enabled"));
    }
    
    /**
     * Reset user password (CLINIC_ADMIN can reset own users)
     */
    @PostMapping("/{userId}/reset-password")
    @PreAuthorize("hasRole('CLINIC_ADMIN')")
    public ResponseEntity<MessageResponse> resetPassword(
            @PathVariable UUID userId,
            @Valid @RequestBody PasswordResetRequest request) {
        userService.resetPassword(userId, request.newPassword());
        return ResponseEntity.ok(new MessageResponse("Password reset successfully"));
    }
}
```

---

## Treat Update AuthService to Track lastLogin

```java
// In AuthService.login() after successful authentication
private AuthResponse response(UserPrincipal principal, String refreshToken) {
    UserAccount account = userAccountRepository.findByEmailIgnoreCase(principal.email())
        .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));
    
    // Update last login timestamp
    account.setLastLogin(LocalDateTime.now());
    userAccountRepository.save(account);
    
    // ... rest of code
}
```

---

## Frontend: User Management Page

```jsx
// pages/Team.jsx
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { 
  Table, TableBody, TableCell, TableContainer, TableHead, TableRow,
  Paper, Button, Dialog, TextField, Box, Chip
} from '@mui/material';
import { useState } from 'react';
import { usersApi } from '../api/users.js';

export default function Team() {
  const queryClient = useQueryClient();
  const [openDialog, setOpenDialog] = useState(false);
  const [formData, setFormData] = useState({ name: '', email: '', password: '', role: 'RECEPTIONIST' });
  
  const { data: users, isLoading } = useQuery({
    queryKey: ['users'],
    queryFn: () => usersApi.list()
  });
  
  const createMutation = useMutation({
    mutationFn: (data) => usersApi.create(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['users'] });
      setOpenDialog(false);
      setFormData({ name: '', email: '', password: '', role: 'RECEPTIONIST' });
    }
  });
  
  const disableMutation = useMutation({
    mutationFn: (userId) => usersApi.disable(userId),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['users'] })
  });

  const handleSubmit = (e) => {
    e.preventDefault();
    createMutation.mutate(formData);
  };

  if (isLoading) return <div>Loading...</div>;

  return (
    <Box sx={{ p: 3 }}>
      <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 3 }}>
        <h2>Team Members</h2>
        <Button variant="contained" onClick={() => setOpenDialog(true)}>
          Add Team Member
        </Button>
      </Box>

      <TableContainer component={Paper}>
        <Table>
          <TableHead sx={{ backgroundColor: '#f5f5f5' }}>
            <TableRow>
              <TableCell>Name</TableCell>
              <TableCell>Email</TableCell>
              <TableCell>Role</TableCell>
              <TableCell>Status</TableCell>
              <TableCell>Last Login</TableCell>
              <TableCell>Actions</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {users?.data.map(user => (
              <TableRow key={user.id}>
                <TableCell>{user.name}</TableCell>
                <TableCell>{user.email}</TableCell>
                <TableCell>{user.role}</TableCell>
                <TableCell>
                  <Chip 
                    label={user.active ? 'Active' : 'Disabled'}
                    color={user.active ? 'success' : 'default'}
                    size="small"
                  />
                </TableCell>
                <TableCell>{user.lastLogin ? new Date(user.lastLogin).toLocaleDateString() : 'Never'}</TableCell>
                <TableCell>
                  {user.active ? (
                    <Button 
                      size="small" 
                      onClick={() => disableMutation.mutate(user.id)}
                    >
                      Disable
                    </Button>
                  ) : (
                    <Button 
                      size="small" 
                      onClick={() => usersApi.enable(user.id)}
                    >
                      Enable
                    </Button>
                  )}
                </TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </TableContainer>

      <Dialog open={openDialog} onClose={() => setOpenDialog(false)} maxWidth="sm" fullWidth>
        <Box sx={{ p: 3 }}>
          <h3>Add Team Member</h3>
          <form onSubmit={handleSubmit} style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
            <TextField
              label="Name"
              value={formData.name}
              onChange={(e) => setFormData({ ...formData, name: e.target.value })}
              required
            />
            <TextField
              label="Email"
              type="email"
              value={formData.email}
              onChange={(e) => setFormData({ ...formData, email: e.target.value })}
              required
            />
            <TextField
              label="Password"
              type="password"
              value={formData.password}
              onChange={(e) => setFormData({ ...formData, password: e.target.value })}
              required
            />
            <Box sx={{ display: 'flex', gap: 1 }}>
              <Button onClick={() => setOpenDialog(false)}>Cancel</Button>
              <Button type="submit" variant="contained" disabled={createMutation.isPending}>
                Add User
              </Button>
            </Box>
          </form>
        </Box>
      </Dialog>
    </Box>
  );
}
```

### Update API Client
```javascript
// frontend/src/api/users.js
export const usersApi = {
  list: (page = 0, size = 20) => 
    apiClient.get('/api/users', { params: { page, size } }).then(r => r.data),
  
  create: (data) => 
    apiClient.post('/api/users', data).then(r => r.data),
  
  get: (userId) => 
    apiClient.get(`/api/users/${userId}`).then(r => r.data),
  
  update: (userId, data) => 
    apiClient.put(`/api/users/${userId}`, data).then(r => r.data),
  
  disable: (userId) => 
    apiClient.put(`/api/users/${userId}/disable`).then(r => r.data),
  
  enable: (userId) => 
    apiClient.put(`/api/users/${userId}/enable`).then(r => r.data),
  
  resetPassword: (userId, newPassword) => 
    apiClient.post(`/api/users/${userId}/reset-password`, { newPassword }).then(r => r.data)
};
```

---

## RBAC Rules

| Action | SUPER_ADMIN | CLINIC_ADMIN | RECEPTIONIST |
|--------|:-----------:|:------------:|:------------:|
| View team | ✅ (their clinic) | ✅ (own clinic) | ❌ |
| Add user | ❌ | ✅ (only RECEPTIONIST) | ❌ |
| Edit user | ✅ | ✅ (own clinic only) | ❌ |
| Disable user | ✅ | ✅ (own clinic only) | ❌ |
| Reset password | ✅ | ✅ (own clinic only) | ❌ |
| Delete user | ❌ | ❌ | ❌ |

---

## Testing Phase 4

### Test 1: Create User
```bash
POST http://localhost:8080/api/users
{
  "name": "John Receptionist",
  "email": "john@clinic.com",
  "password": "SecurePass123!",
  "role": "RECEPTIONIST"
}

# Expected: 201 Created
```

### Test 2: List Users
```bash
GET http://localhost:8080/api/users?page=0&size=20

# Expected: 200 OK with paginated user list
```

### Test 3: Disable User
```bash
PUT http://localhost:8080/api/users/{userId}/disable

# Expected: 200 OK, user.active = false
```

### Test 4: Verify Disabled User Cannot Login
```bash
POST http://localhost:8080/api/auth/login
{
  "email": "john@clinic.com",
  "password": "SecurePass123!"
}

# Expected: 401 Unauthorized
```

---

## Implementation Order

1. Update UserAccount entity with lastLogin
2. Create V4 Flyway migration
3. Create DTOs
4. Create UserManagementService
5. Add repository methods
6. Create UserController
7. Update AuthService to track lastLogin
8. Create frontend Team page
9. Update API client
10. Test end-to-end

---

## Estimated Timeline: 1-2 hours


