package com.ringivo.mapper;

import com.ringivo.dto.ClinicResponse;
import com.ringivo.dto.ClinicSettingsResponse;
import com.ringivo.entity.Clinic;
import com.ringivo.entity.ClinicSettings;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ClinicMapper {
    ClinicResponse toResponse(Clinic clinic);

    @Mapping(target = "clinicId", source = "clinic.id")
    ClinicSettingsResponse toResponse(ClinicSettings settings);
}
