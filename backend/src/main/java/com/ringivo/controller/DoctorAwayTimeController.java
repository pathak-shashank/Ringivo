package com.ringivo.controller;

import com.ringivo.dto.DoctorAwayTimeRequest;
import com.ringivo.dto.DoctorAwayTimeResponse;
import com.ringivo.service.DoctorAwayTimeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/doctor-away-times")
@RequiredArgsConstructor
public class DoctorAwayTimeController {
    private final DoctorAwayTimeService doctorAwayTimeService;

    @GetMapping
    public List<DoctorAwayTimeResponse> getAll() {
        return doctorAwayTimeService.getAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DoctorAwayTimeResponse create(@Valid @RequestBody DoctorAwayTimeRequest request) {
        return doctorAwayTimeService.create(request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        doctorAwayTimeService.delete(id);
    }
}
