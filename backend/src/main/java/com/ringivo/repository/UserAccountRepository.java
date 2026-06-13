package com.ringivo.repository;

import com.ringivo.entity.Role;
import com.ringivo.entity.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserAccountRepository extends JpaRepository<UserAccount, UUID> {
    Optional<UserAccount> findByEmailIgnoreCase(String email);
    List<UserAccount> findAllByClinicId(UUID clinicId);
    Optional<UserAccount> findByClinicIdAndRole(UUID clinicId, Role role);
}
