package com.ringivo.controller;

import com.ringivo.dto.IvrLogResponse;
import com.ringivo.dto.PageResponse;
import com.ringivo.service.IvrService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ivr-logs")
@RequiredArgsConstructor
public class IvrController {
    private final IvrService ivrService;

    @GetMapping
    public PageResponse<IvrLogResponse> list(@PageableDefault(sort = "selectedAt") Pageable pageable) {
        return ivrService.list(pageable);
    }
}
