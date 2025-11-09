package com.muratcan.yeldan.creditmodule.mapper;

import com.muratcan.yeldan.creditmodule.dto.CustomerDto;
import com.muratcan.yeldan.creditmodule.entity.Customer;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper {

    public CustomerDto toDto(Customer customer) {
        if (customer == null) {
            return null;
        }
        return new CustomerDto(
                customer.getId(),
                customer.getName(),
                customer.getSurname(),
                customer.getCreditLimit(),
                customer.getUsedCreditLimit()
        );
    }

    public Customer toEntity(CustomerDto dto) {
        if (dto == null) {
            return null;
        }
        return Customer.builder()
                .id(dto.id())
                .name(dto.name())
                .surname(dto.surname())
                .creditLimit(dto.creditLimit())
                .usedCreditLimit(dto.usedCreditLimit())
                .build();
    }
}
