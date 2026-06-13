package com.ringivo.mapper;

import com.ringivo.dto.DoctorAwayTimeResponse;
import com.ringivo.entity.DoctorAwayTime;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface DoctorAwayTimeMapper {
    DoctorAwayTimeResponse toResponse(DoctorAwayTime entity);
}
