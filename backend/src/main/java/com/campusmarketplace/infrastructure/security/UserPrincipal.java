package com.campusmarketplace.infrastructure.security;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserPrincipal {
    private Long userId;
    private String email;
    private Long tenantId;
    private String role;
}
