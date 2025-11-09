package com.muratcan.yeldan.creditmodule.service.impl;

import com.muratcan.yeldan.creditmodule.dto.request.CustomerCreateRequestDto;
import com.muratcan.yeldan.creditmodule.dto.response.CustomerResponseDto;
import com.muratcan.yeldan.creditmodule.entity.Customer;
import com.muratcan.yeldan.creditmodule.exception.AuthOperationException;
import com.muratcan.yeldan.creditmodule.exception.CustomerNotFoundException;
import com.muratcan.yeldan.creditmodule.mapper.CustomerMapper;
import com.muratcan.yeldan.creditmodule.repository.CustomerRepository;
import com.muratcan.yeldan.creditmodule.service.CustomerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerMapper mapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Customer getCustomerEntity(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException(id));
    }

    @Override
    public CustomerResponseDto register(CustomerCreateRequestDto request) {
        if (customerRepository.existsByUsername(request.username())) {
            log.info("Customer with username {} already exists", request.username());
            throw new AuthOperationException("Username already in use");
        }

        Customer customer = Customer.builder()
                .name(request.name())
                .surname(request.surname())
                .creditLimit(request.creditLimit())
                .usedCreditLimit(BigDecimal.ZERO)
                .username(request.username().trim())
                .password(passwordEncoder.encode(request.password()))
                .role(request.role())
                .build();
        Customer saved = customerRepository.save(customer);

        log.info("Saved Customer {}", saved);
        return new CustomerResponseDto(saved.getId(), saved.getName(), saved.getSurname(), saved.getCreditLimit(), saved.getUsedCreditLimit(), saved.getUsername(), saved.getRole());
    }

    @Override
    public Customer findByUsername(String username) {
        return customerRepository.findByUsername(username)
                .orElseThrow(() -> new AuthOperationException("User not found"));
    }

}
