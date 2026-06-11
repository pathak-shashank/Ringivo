package com.ringivo.config;

import com.ringivo.entity.Appointment;
import com.ringivo.entity.AppointmentStatus;
import com.ringivo.entity.Clinic;
import com.ringivo.entity.ClinicSettings;
import com.ringivo.entity.ClinicStatus;
import com.ringivo.entity.IvrAction;
import com.ringivo.entity.IvrLog;
import com.ringivo.entity.MissedCall;
import com.ringivo.entity.MissedCallStatus;
import com.ringivo.entity.Patient;
import com.ringivo.entity.Role;
import com.ringivo.entity.SubscriptionPlan;
import com.ringivo.entity.UserAccount;
import com.ringivo.repository.AppointmentRepository;
import com.ringivo.repository.ClinicRepository;
import com.ringivo.repository.ClinicSettingsRepository;
import com.ringivo.repository.IvrLogRepository;
import com.ringivo.repository.MissedCallRepository;
import com.ringivo.repository.PatientRepository;
import com.ringivo.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;

@Configuration
@RequiredArgsConstructor
public class SampleDataLoader {
    private final SampleDataProperties sampleDataProperties;
    private final ClinicDefaultsProperties defaults;

    @Bean
    CommandLineRunner seedData(
            ClinicRepository clinicRepository,
            ClinicSettingsRepository clinicSettingsRepository,
            UserAccountRepository userAccountRepository,
            PatientRepository patientRepository,
            AppointmentRepository appointmentRepository,
            MissedCallRepository missedCallRepository,
            IvrLogRepository ivrLogRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            if (!sampleDataProperties.enabled() || clinicRepository.count() > 0) {
                return;
            }

            Clinic clinic = new Clinic();
            clinic.setName(sampleDataProperties.clinicName());
            clinic.setPhone("+911140001001");
            clinic.setWhatsappNumber("+911140001002");
            clinic.setEmail("clinic@ringivo.local");
            clinic.setAddress("Ringivo Demo Street, New Delhi");
            clinic.setTimezone("Asia/Kolkata");
            clinic.setActive(true);
            clinic.setSubscriptionPlan(SubscriptionPlan.TRIAL);
            clinic.setStatus(ClinicStatus.ACTIVE);

            LocalDate now = LocalDate.now();
            clinic.setTrialStartDate(now);
            clinic.setTrialEndDate(now.plusDays(7));

            clinicRepository.save(clinic);

            ClinicSettings settings = new ClinicSettings();
            settings.setClinic(clinic);
            settings.setWorkingHoursStart(defaults.workingHoursStart());
            settings.setWorkingHoursEnd(defaults.workingHoursEnd());
            settings.setSlotDurationMinutes(defaults.slotDurationMinutes());
            settings.setDailyAppointmentLimit(defaults.dailyAppointmentLimit());
            settings.setConcurrentAppointmentLimit(defaults.concurrentAppointmentLimit());
            settings.setGoogleReviewLink(defaults.googleReviewLink());
            clinicSettingsRepository.save(settings);

            UserAccount superAdmin = user("Ringivo Super Admin", sampleDataProperties.superAdminEmail(),
                    sampleDataProperties.superAdminPassword(), Role.SUPER_ADMIN, null, passwordEncoder);
            UserAccount clinicAdmin = user("Clinic Admin", sampleDataProperties.adminEmail(),
                    sampleDataProperties.adminPassword(), Role.CLINIC_ADMIN, clinic, passwordEncoder);
            UserAccount receptionist = user("Reception Desk", "reception@ringivo.local",
                    sampleDataProperties.adminPassword(), Role.RECEPTIONIST, clinic, passwordEncoder);
            userAccountRepository.save(superAdmin);
            userAccountRepository.save(clinicAdmin);
            userAccountRepository.save(receptionist);

            Patient patientOne = patient(clinic, "Aarav Mehta", "+919810000101", "aarav@example.com", "Prefers evening slots");
            Patient patientTwo = patient(clinic, "Nisha Rao", "+919810000102", "nisha@example.com", "Follow-up consultation");
            Patient patientThree = patient(clinic, "Kabir Sen", "+919810000103", "kabir@example.com", "New patient");
            patientRepository.save(patientOne);
            patientRepository.save(patientTwo);
            patientRepository.save(patientThree);

            ZoneId zone = ZoneId.of(clinic.getTimezone());
            LocalDate today = LocalDate.now(zone);
            appointmentRepository.save(appointment(clinic, patientOne, today.atTime(LocalTime.of(10, 0)).atZone(zone).toOffsetDateTime(), AppointmentStatus.CONFIRMED, "Dental cleaning"));
            appointmentRepository.save(appointment(clinic, patientTwo, today.plusDays(1).atTime(LocalTime.of(11, 30)).atZone(zone).toOffsetDateTime(), AppointmentStatus.BOOKED, "Consultation"));
            appointmentRepository.save(appointment(clinic, patientThree, today.minusDays(1).atTime(LocalTime.of(16, 0)).atZone(zone).toOffsetDateTime(), AppointmentStatus.COMPLETED, "Check-up"));

            MissedCall missedCall = new MissedCall();
            missedCall.setClinic(clinic);
            missedCall.setPatientMobile("+919810000104");
            missedCall.setPatientName("Priya Sharma");
            missedCall.setCallSid("sample-call-001");
            missedCall.setReceivedAt(OffsetDateTime.now(zone).minusHours(2));
            missedCall.setStatus(MissedCallStatus.WHATSAPP_SENT);
            missedCall.setRecovered(false);
            missedCall.setWhatsappTriggeredAt(OffsetDateTime.now(zone).minusHours(2).plusMinutes(1));
            missedCallRepository.save(missedCall);

            IvrLog ivrLog = new IvrLog();
            ivrLog.setClinic(clinic);
            ivrLog.setCallerNumber("+919810000105");
            ivrLog.setCallSid("sample-ivr-001");
            ivrLog.setSelection("1");
            ivrLog.setAction(IvrAction.BOOK_APPOINTMENT);
            ivrLog.setSelectedAt(OffsetDateTime.now(zone).minusMinutes(45));
            ivrLogRepository.save(ivrLog);
        };
    }

    private UserAccount user(String name, String email, String password, Role role, Clinic clinic, PasswordEncoder passwordEncoder) {
        UserAccount account = new UserAccount();
        account.setName(name);
        account.setEmail(email);
        account.setPasswordHash(passwordEncoder.encode(password));
        account.setRole(role);
        account.setClinic(clinic);
        account.setActive(true);
        return account;
    }

    private Patient patient(Clinic clinic, String name, String mobile, String email, String notes) {
        Patient patient = new Patient();
        patient.setClinic(clinic);
        patient.setName(name);
        patient.setMobile(mobile);
        patient.setEmail(email);
        patient.setNotes(notes);
        return patient;
    }

    private Appointment appointment(Clinic clinic, Patient patient, OffsetDateTime startAt, AppointmentStatus status, String reason) {
        Appointment appointment = new Appointment();
        appointment.setClinic(clinic);
        appointment.setPatient(patient);
        appointment.setStartAt(startAt);
        appointment.setEndAt(startAt.plusMinutes(defaults.slotDurationMinutes()));
        appointment.setStatus(status);
        appointment.setReason(reason);
        appointment.setNotes("");
        appointment.setGoogleEventId(null);
        appointment.setReminderSent(false);
        appointment.setReviewRequested(false);
        return appointment;
    }
}
