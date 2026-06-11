package com.ringivo.mapper;

import com.ringivo.dto.AppointmentResponse;
import com.ringivo.entity.Appointment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AppointmentMapper {

    @Mapping(target = "patientId", source = "patient.id")
    @Mapping(target = "patientName", source = "patient.name")
    @Mapping(target = "patientMobile", source = "patient.mobile")
    AppointmentResponse toResponse(Appointment appointment);
}
