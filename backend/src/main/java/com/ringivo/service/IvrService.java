package com.ringivo.service;

import com.ringivo.dto.IvrLogResponse;
import com.ringivo.dto.IvrWebhookRequest;
import com.ringivo.dto.PageResponse;
import com.ringivo.entity.Clinic;
import com.ringivo.entity.IvrAction;
import com.ringivo.entity.IvrLog;
import com.ringivo.mapper.IvrLogMapper;
import com.ringivo.repository.IvrLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class IvrService {
    private final TenantService tenantService;
    private final IvrLogRepository ivrLogRepository;
    private final IvrLogMapper ivrLogMapper;

    @Transactional
    public IvrLogResponse recordSelection(IvrWebhookRequest request) {
        Clinic clinic = tenantService.clinic(request.clinicId());
        IvrLog log = new IvrLog();
        log.setClinic(clinic);
        log.setCallerNumber(request.callerNumber());
        log.setCallSid(request.callSid());
        log.setSelection(request.selection());
        log.setAction(actionFor(request.selection()));
        log.setSelectedAt(request.selectedAt() == null ? OffsetDateTime.now() : request.selectedAt());
        return ivrLogMapper.toResponse(ivrLogRepository.save(log));
    }

    @Transactional(readOnly = true)
    public PageResponse<IvrLogResponse> list(Pageable pageable) {
        return PageResponse.from(ivrLogRepository.findByClinicId(tenantService.currentClinicId(), pageable)
                .map(ivrLogMapper::toResponse));
    }

    private IvrAction actionFor(String selection) {
        return switch (selection) {
            case "1" -> IvrAction.BOOK_APPOINTMENT;
            case "2" -> IvrAction.EMERGENCY;
            case "3" -> IvrAction.TALK_TO_RECEPTIONIST;
            default -> IvrAction.UNKNOWN;
        };
    }
}
