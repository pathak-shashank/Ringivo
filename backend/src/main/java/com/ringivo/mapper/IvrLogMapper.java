package com.ringivo.mapper;

import com.ringivo.dto.IvrLogResponse;
import com.ringivo.entity.IvrLog;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface IvrLogMapper {
    IvrLogResponse toResponse(IvrLog ivrLog);
}
