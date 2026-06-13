package com.ringivo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "clinic_whatsapp_settings")
public class ClinicWhatsappSettings extends BaseAuditEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "clinic_id", nullable = false)
    private Clinic clinic;

    @Column(nullable = false, length = 30)
    private String phoneNumber;

    @Column(length = 120)
    private String phoneNumberId;

    @Column(length = 120)
    private String businessAccountId;

    @Column(columnDefinition = "text")
    private String accessToken;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private WhatsappConnectionStatus status = WhatsappConnectionStatus.NOT_CONNECTED;

    @Column(nullable = false)
    private boolean enabled = false;
}
