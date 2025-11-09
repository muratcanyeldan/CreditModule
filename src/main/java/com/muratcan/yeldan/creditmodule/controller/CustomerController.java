package com.muratcan.yeldan.creditmodule.controller;

import com.muratcan.yeldan.creditmodule.dto.request.CustomerCreateRequestDto;
import com.muratcan.yeldan.creditmodule.dto.request.LoginRequest;
import com.muratcan.yeldan.creditmodule.dto.response.AuthResponse;
import com.muratcan.yeldan.creditmodule.dto.response.CustomerResponseDto;
import com.muratcan.yeldan.creditmodule.entity.Customer;
import com.muratcan.yeldan.creditmodule.security.JwtService;
import com.muratcan.yeldan.creditmodule.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/customer")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @PostMapping("/register")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CustomerResponseDto> register(@Valid @RequestBody CustomerCreateRequestDto request) {
        CustomerResponseDto response = customerService.register(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        Customer customer = customerService.findByUsername(request.username());
        String token = jwtService.generateToken(customer);
        return ResponseEntity.ok(new AuthResponse(token));
    }
}
