package com.ringivo.mapper;

import com.ringivo.dto.PatientResponse;
import com.ringivo.entity.Patient;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PatientMapper {
    PatientResponse toResponse(Patient patient);
}
