package com.muratcan.yeldan.creditmodule.service.impl;

import com.muratcan.yeldan.creditmodule.security.UserPrincipal;
import com.muratcan.yeldan.creditmodule.service.AuthService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component("authService")
public class AuthServiceImpl implements AuthService {
    public boolean canAccessCustomer(Long customerId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UserPrincipal principal)) {
            return false;
        }
        return principal.isAdmin() || (principal.getCustomerId() != null && principal.getCustomerId().equals(customerId));
    }
}
