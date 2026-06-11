package com.ringivo.service;

import com.ringivo.config.EmailProperties;
import com.ringivo.dto.MessageResponse;
import com.ringivo.dto.SupportRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SupportService {
    private final EmailProperties emailProperties;

    public MessageResponse submit(SupportRequest request) {
        String status = emailProperties.enabled() ? "queued" : "received";
        return new MessageResponse("Support request " + status);
    }
}
