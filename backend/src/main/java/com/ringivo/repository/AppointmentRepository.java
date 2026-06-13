package com.ringivo.repository;

import com.ringivo.entity.Appointment;
import com.ringivo.entity.AppointmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AppointmentRepository extends JpaRepository<Appointment, UUID>, JpaSpecificationExecutor<Appointment> {
    Optional<Appointment> findByIdAndClinicId(UUID id, UUID clinicId);

    Page<Appointment> findByClinicId(UUID clinicId, Pageable pageable);

    List<Appointment> findTop50ByPatientIdAndClinicIdOrderByStartAtDesc(UUID patientId, UUID clinicId);

    List<Appointment> findAllByClinicIdAndStartAtBetweenOrderByStartAtAsc(UUID clinicId, OffsetDateTime from, OffsetDateTime to);

    long countByClinicIdAndStartAtBetween(UUID clinicId, OffsetDateTime from, OffsetDateTime to);

    long countByClinicIdAndStatus(UUID clinicId, AppointmentStatus status);

    @Query("""
            select count(a) from Appointment a
            where a.clinic.id = :clinicId
              and a.status <> com.ringivo.entity.AppointmentStatus.CANCELLED
              and a.startAt >= :from
              and a.startAt < :to
            """)
    long countActiveAppointmentsBetween(
            @Param("clinicId") UUID clinicId,
            @Param("from") OffsetDateTime from,
            @Param("to") OffsetDateTime to);

    List<Appointment> findTop10ByClinicIdAndStartAtAfterAndStatusInOrderByStartAtAsc(
            UUID clinicId,
            OffsetDateTime startAt,
            List<AppointmentStatus> statuses);

    @Query("""
            select count(a) from Appointment a
            where a.clinic.id = :clinicId
              and a.status <> com.ringivo.entity.AppointmentStatus.CANCELLED
              and a.startAt < :endAt
              and a.endAt > :startAt
            """)
    long countOverlappingAppointments(
            @Param("clinicId") UUID clinicId,
            @Param("startAt") OffsetDateTime startAt,
            @Param("endAt") OffsetDateTime endAt);

    @Query("""
            select count(a) from Appointment a
            where a.clinic.id = :clinicId
              and a.id <> :appointmentId
              and a.status <> com.ringivo.entity.AppointmentStatus.CANCELLED
              and a.startAt < :endAt
              and a.endAt > :startAt
            """)
    long countOverlappingAppointmentsExcluding(
            @Param("clinicId") UUID clinicId,
            @Param("appointmentId") UUID appointmentId,
            @Param("startAt") OffsetDateTime startAt,
            @Param("endAt") OffsetDateTime endAt);

    @Query("""
            select a from Appointment a
            where a.clinic.id = :clinicId
              and a.startAt between :from and :to
              and a.status in :statuses
              and a.reminderSent = false
            """)
    List<Appointment> findAppointmentsForReminder(
            @Param("clinicId") UUID clinicId,
            @Param("from") OffsetDateTime from,
            @Param("to") OffsetDateTime to,
            @Param("statuses") List<AppointmentStatus> statuses);

    @Query("""
            select a from Appointment a
            where a.status = com.ringivo.entity.AppointmentStatus.COMPLETED
              and a.reviewRequested = false
              and a.endAt <= :completedBefore
            """)
    List<Appointment> findCompletedAppointmentsNeedingReview(@Param("completedBefore") OffsetDateTime completedBefore);
}
