package com.muratcan.yeldan.creditmodule.specification;

import com.muratcan.yeldan.creditmodule.dto.LoanFilterDto;
import com.muratcan.yeldan.creditmodule.entity.Loan;
import com.muratcan.yeldan.creditmodule.exception.MissingCustomerIdException;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class LoanSpecification extends BaseSpecification<Loan, LoanFilterDto> {

    private Specification<Loan> getCustomerId(Long customerId) {
        if (customerId == null) {
            throw new MissingCustomerIdException();
        }
        return ((root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("customerId").as(Long.class), customerId));
    }

    private Specification<Loan> getNumberOfInstallments(Integer numberOfInstallments) {
        if (numberOfInstallments == null) {
            return null;
        }
        return ((root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("numberOfInstallments").as(Integer.class), numberOfInstallments));
    }

    private Specification<Loan> getIsPaid(Boolean isPaid) {
        if (isPaid == null) {
            return null;
        }
        return ((root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("isPaid").as(Boolean.class), isPaid));
    }

    @Override
    public Specification<Loan> getFilter(LoanFilterDto request) {
        return Specification.allOf(
                getCustomerId(request.customerId()),
                getNumberOfInstallments(request.numberOfInstallments()),
                getIsPaid(request.isPaid())
        );
    }
}
