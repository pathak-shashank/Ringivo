package com.ringivo.mapper;

import com.ringivo.dto.MissedCallEventResponse;
import com.ringivo.dto.MissedCallResponse;
import com.ringivo.entity.MissedCall;
import com.ringivo.entity.MissedCallEvent;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MissedCallMapper {
    MissedCallResponse toResponse(MissedCall missedCall);

    MissedCallEventResponse toResponse(MissedCallEvent event);
}
