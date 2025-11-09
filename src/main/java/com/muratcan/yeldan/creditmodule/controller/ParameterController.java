package com.muratcan.yeldan.creditmodule.controller;

import com.muratcan.yeldan.creditmodule.dto.ParameterDto;
import com.muratcan.yeldan.creditmodule.dto.request.ParameterUpdateRequestDto;
import com.muratcan.yeldan.creditmodule.service.ParameterService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/parameter")
@RequiredArgsConstructor
public class ParameterController {

    private final ParameterService parameterService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ParameterDto> findByName(@RequestParam String name) {
        ParameterDto dto = parameterService.findByName(name);
        return ResponseEntity.ok(dto);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> updateParameter(@RequestBody ParameterUpdateRequestDto parameterDto) {
        parameterService.updateParameter(parameterDto);
        return ResponseEntity.ok("Parameter updated successfully");
    }
}
