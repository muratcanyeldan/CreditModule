package com.muratcan.yeldan.creditmodule.service;

import com.muratcan.yeldan.creditmodule.dto.request.CustomerCreateRequestDto;
import com.muratcan.yeldan.creditmodule.dto.response.CustomerResponseDto;
import com.muratcan.yeldan.creditmodule.entity.Customer;

public interface CustomerService {

    Customer getCustomerEntity(Long id);

    CustomerResponseDto register(CustomerCreateRequestDto request);

    Customer findByUsername(String username);
}
