package com.ringivo.repository;

import com.ringivo.entity.DoctorAwayTime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DoctorAwayTimeRepository extends JpaRepository<DoctorAwayTime, UUID> {
    List<DoctorAwayTime> findAllByClinicIdOrderByStartAtDesc(UUID clinicId);

    @Query("SELECT d FROM DoctorAwayTime d WHERE d.clinic.id = :clinicId AND d.startAt < :end AND d.endAt > :start")
    List<DoctorAwayTime> findOverlapping(@Param("clinicId") UUID clinicId, @Param("start") OffsetDateTime start, @Param("end") OffsetDateTime end);

    Optional<DoctorAwayTime> findByIdAndClinicId(UUID id, UUID clinicId);
}
