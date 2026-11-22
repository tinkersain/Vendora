package com.vendora.user.dto;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.vendora.user.entity.AccountStatus;
import com.vendora.user.entity.AppRepresentative;
import com.vendora.user.entity.Role;
import com.vendora.user.entity.User;

/**
 * ============================================================================
 * UNIT TESTS: USER SERVICE ENTITIES AND DTOS
 * ============================================================================
 * Tests getters, setters, lifecycle callbacks, and enum mapping for User and
 * AppRepresentative entities and all DTOs.
 * ============================================================================
 */
class UserDtoAndEntityTest {

    @Test
    @DisplayName("User Entity - test getters, setters, and onCreate/onUpdate lifecycle")
    void testUserEntity() throws Exception {
        User user = new User();
        user.setId(1L);
        user.setFullName("Aarav");
        user.setEmail("aarav@campus.edu");
        user.setPhone("9999999999");
        user.setRegistrationNumber("REG-1");
        user.setPasswordHash("hash123");
        user.setRole(Role.STUDENT);
        user.setAccountStatus(AccountStatus.ACTIVE);

        assertEquals(1L, user.getId());
        assertEquals("Aarav", user.getFullName());
        assertEquals("aarav@campus.edu", user.getEmail());
        assertEquals("9999999999", user.getPhone());
        assertEquals("REG-1", user.getRegistrationNumber());
        assertEquals("hash123", user.getPasswordHash());
        assertEquals(Role.STUDENT, user.getRole());
        assertEquals(AccountStatus.ACTIVE, user.getAccountStatus());

        // Test onCreate with existing status
        java.lang.reflect.Method onCreate = User.class.getDeclaredMethod("onCreate");
        onCreate.setAccessible(true);
        onCreate.invoke(user);
        assertNotNull(user.getCreatedAt());
        assertEquals(AccountStatus.ACTIVE, user.getAccountStatus());

        // Test onCreate with null status (defaults to ACTIVE)
        User newUser = new User();
        onCreate.invoke(newUser);
        assertEquals(AccountStatus.ACTIVE, newUser.getAccountStatus());

        // Test onUpdate
        java.lang.reflect.Method onUpdate = User.class.getDeclaredMethod("onUpdate");
        onUpdate.setAccessible(true);
        onUpdate.invoke(user);
        assertNotNull(user.getUpdatedAt());
    }

    @Test
    @DisplayName("AppRepresentative Entity - test getters, setters, and onCreate lifecycle")
    void testAppRepresentativeEntity() throws Exception {
        AppRepresentative rep = new AppRepresentative();
        rep.setId(5L);
        rep.setUserId(10L);
        rep.setApprovalStatus("APPROVED");
        rep.setApprovedBy(1L);
        rep.setApprovedAt(LocalDateTime.now());
        rep.setReason("Good student");
        rep.setCreatedAt(LocalDateTime.now());

        assertEquals(5L, rep.getId());
        assertEquals(10L, rep.getUserId());
        assertEquals("APPROVED", rep.getApprovalStatus());
        assertEquals(1L, rep.getApprovedBy());
        assertNotNull(rep.getApprovedAt());
        assertEquals("Good student", rep.getReason());
        assertNotNull(rep.getCreatedAt());

        // Test onCreate with existing status
        java.lang.reflect.Method onCreate = AppRepresentative.class.getDeclaredMethod("onCreate");
        onCreate.setAccessible(true);
        onCreate.invoke(rep);
        assertEquals("APPROVED", rep.getApprovalStatus());

        // Test onCreate with null status (defaults to PENDING)
        AppRepresentative newRep = new AppRepresentative();
        onCreate.invoke(newRep);
        assertEquals("PENDING", newRep.getApprovalStatus());
        assertNotNull(newRep.getCreatedAt());
    }

    @Test
    @DisplayName("DTOs - test all getters, setters, and constructors")
    void testDtos() {
        UserRegistrationRequest reg = new UserRegistrationRequest();
        reg.setFullName("Name");
        reg.setEmail("email@campus.edu");
        reg.setPhone("1234567890");
        reg.setRegistrationNumber("REG");
        reg.setPassword("Pass@123");

        assertEquals("Name", reg.getFullName());
        assertEquals("email@campus.edu", reg.getEmail());
        assertEquals("1234567890", reg.getPhone());
        assertEquals("REG", reg.getRegistrationNumber());
        assertEquals("Pass@123", reg.getPassword());

        UserProfileUpdateRequest update = new UserProfileUpdateRequest();
        update.setFullName("New Name");
        update.setPhone("0987654321");

        assertEquals("New Name", update.getFullName());
        assertEquals("0987654321", update.getPhone());

        RepresentativeApplicationRequest repReq = new RepresentativeApplicationRequest();
        repReq.setReason("Good reason");
        assertEquals("Good reason", repReq.getReason());

        RepresentativeResponse repResp = new RepresentativeResponse(1L, 2L, "PENDING", null, null, "Reason", LocalDateTime.now());
        repResp.setApprovedBy(99L);
        repResp.setApprovedAt(LocalDateTime.now());
        assertEquals(1L, repResp.getId());
        assertEquals(2L, repResp.getUserId());
        assertEquals("PENDING", repResp.getApprovalStatus());
        assertEquals(99L, repResp.getApprovedBy());
        assertNotNull(repResp.getApprovedAt());

        UserResponse userResp = new UserResponse(1L, "User", "user@campus.edu", "9999999999", "REG-1", Role.STUDENT, AccountStatus.ACTIVE, LocalDateTime.now());
        userResp.setCreatedAt(null);
        userResp.setPhone("8888888888");
        userResp.setRegistrationNumber("REG-2");
        userResp.setRole(Role.ADMIN);
        userResp.setAccountStatus(AccountStatus.SUSPENDED);
        assertEquals(1L, userResp.getId());
        assertEquals("User", userResp.getFullName());
        assertEquals("user@campus.edu", userResp.getEmail());
        assertEquals("8888888888", userResp.getPhone());
        assertEquals("REG-2", userResp.getRegistrationNumber());
        assertEquals(Role.ADMIN, userResp.getRole());
        assertEquals(AccountStatus.SUSPENDED, userResp.getAccountStatus());
        assertNull(userResp.getCreatedAt());

        AuthUserDetailsResponse authResp = new AuthUserDetailsResponse(2L, "auth@campus.edu", "h", "ADMIN", "ACTIVE");
        assertEquals(2L, authResp.getId());
        assertEquals("auth@campus.edu", authResp.getEmail());
        assertEquals("h", authResp.getPasswordHash());
        assertEquals("ADMIN", authResp.getRole());
        assertEquals("ACTIVE", authResp.getAccountStatus());
    }

    @Test
    @DisplayName("Enums - test Role and AccountStatus values")
    void testEnums() {
        assertEquals(Role.STUDENT, Role.valueOf("STUDENT"));
        assertEquals(Role.FACULTY, Role.valueOf("FACULTY"));
        assertEquals(Role.RESIDENT, Role.valueOf("RESIDENT"));
        assertEquals(Role.APP_REPRESENTATIVE, Role.valueOf("APP_REPRESENTATIVE"));
        assertEquals(Role.ADMIN, Role.valueOf("ADMIN"));
        assertEquals(Role.MAINTENANCE_STAFF, Role.valueOf("MAINTENANCE_STAFF"));
        assertEquals(Role.COLLECTION_STAFF, Role.valueOf("COLLECTION_STAFF"));

        assertEquals(AccountStatus.ACTIVE, AccountStatus.valueOf("ACTIVE"));
        assertEquals(AccountStatus.INACTIVE, AccountStatus.valueOf("INACTIVE"));
        assertEquals(AccountStatus.SUSPENDED, AccountStatus.valueOf("SUSPENDED"));
    }
}
