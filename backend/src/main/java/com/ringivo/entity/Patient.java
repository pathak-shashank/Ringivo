package com.ringivo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "patients", indexes = {
        @Index(name = "idx_patients_clinic_mobile", columnList = "clinic_id,mobile", unique = true),
        @Index(name = "idx_patients_clinic_name", columnList = "clinic_id,name")
})
public class Patient extends BaseAuditEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "clinic_id", nullable = false)
    private Clinic clinic;

    @Column(nullable = false, length = 140)
    private String name;

    @Column(nullable = false, length = 30)
    private String mobile;

    @Column(length = 180)
    private String email;

    @Column(length = 2000)
    private String notes;
}
