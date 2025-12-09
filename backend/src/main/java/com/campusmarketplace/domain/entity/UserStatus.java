package com.campusmarketplace.domain.entity;

public enum UserStatus {
    PENDING,      // Awaiting email verification or admin approval
    ACTIVE,       // Active user
    SUSPENDED     // Suspended by admin
}
