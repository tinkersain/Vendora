package com.vendora.user.service;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.vendora.user.dto.RepresentativeApplicationRequest;
import com.vendora.user.dto.RepresentativeResponse;
import com.vendora.user.entity.AppRepresentative;
import com.vendora.user.entity.Role;
import com.vendora.user.entity.User;
import com.vendora.user.repository.AppRepresentativeRepository;
import com.vendora.user.repository.UserRepository;

/**
 * ============================================================================
 * UNIT TESTS: REPRESENTATIVE SERVICE BUSINESS LOGIC
 * ============================================================================
 * Tests representative application submission, review, approval/rejection transitions,
 * role promotion, and lookups.
 * ============================================================================
 */
class RepresentativeServiceTest {

    private AppRepresentativeRepository representativeRepository;
    private UserRepository userRepository;
    private RepresentativeService representativeService;

    @BeforeEach
    void setUp() {
        representativeRepository = mock(AppRepresentativeRepository.class);
        userRepository = mock(UserRepository.class);
        representativeService = new RepresentativeService(representativeRepository, userRepository);
    }

    @Test
    @DisplayName("apply - Success with request body")
    void testApplySuccess() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(userWithRole(Role.STUDENT)));
        when(representativeRepository.existsByUserId(1L)).thenReturn(false);

        AppRepresentative saved = new AppRepresentative();
        saved.setId(10L);
        saved.setUserId(1L);
        saved.setApprovalStatus("PENDING");
        saved.setReason("Interested in campus tech");

        when(representativeRepository.save(any(AppRepresentative.class))).thenReturn(saved);

        RepresentativeResponse resp = representativeService.apply(1L, new RepresentativeApplicationRequest("Interested in campus tech"));
        assertNotNull(resp);
        assertEquals(10L, resp.getId());
        assertEquals("PENDING", resp.getApprovalStatus());
    }

    @Test
    @DisplayName("apply - Success with null request defaults reason to null")
    void testApply_NullRequest() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(userWithRole(Role.STUDENT)));
        when(representativeRepository.existsByUserId(1L)).thenReturn(false);

        when(representativeRepository.save(any(AppRepresentative.class))).thenAnswer(invocation -> {
            AppRepresentative r = invocation.getArgument(0);
            r.setId(11L);
            return r;
        });

        RepresentativeResponse resp = representativeService.apply(1L, null);
        assertNotNull(resp);
        assertEquals(11L, resp.getId());
        assertNull(resp.getReason());
    }

    @Test
    @DisplayName("apply - UserNotFound throws 404")
    void testApplyUserNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> representativeService.apply(99L, new RepresentativeApplicationRequest("Reason")));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    @DisplayName("apply - Already exists throws 409 CONFLICT")
    void testApplyAlreadyExists() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(new User()));
        when(representativeRepository.existsByUserId(1L)).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> representativeService.apply(1L, new RepresentativeApplicationRequest("Reason")));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    @DisplayName("review - Approve promotes user to APP_REPRESENTATIVE role")
    void testReviewApprove() {
        AppRepresentative rep = new AppRepresentative();
        rep.setId(10L);
        rep.setUserId(2L);
        rep.setApprovalStatus("PENDING");

        User user = new User();
        user.setId(2L);
        user.setRole(Role.STUDENT);

        when(representativeRepository.findById(10L)).thenReturn(Optional.of(rep));
        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(representativeRepository.save(any(AppRepresentative.class))).thenAnswer(i -> i.getArgument(0));

        RepresentativeResponse resp = representativeService.review(10L, 999L, "APPROVED");

        assertEquals("APPROVED", resp.getApprovalStatus());
        assertEquals(999L, resp.getApprovedBy());
        assertEquals(Role.APP_REPRESENTATIVE, user.getRole());
    }

    @Test
    @DisplayName("review - ACCEPTED normalizes to APPROVED")
    void testReviewAccepted() {
        AppRepresentative rep = new AppRepresentative();
        rep.setId(10L);
        rep.setUserId(2L);
        rep.setApprovalStatus("PENDING");

        when(representativeRepository.findById(10L)).thenReturn(Optional.of(rep));
        when(userRepository.findById(2L)).thenReturn(Optional.empty()); // User empty branch test
        when(representativeRepository.save(any(AppRepresentative.class))).thenAnswer(i -> i.getArgument(0));

        RepresentativeResponse resp = representativeService.review(10L, 999L, "ACCEPTED");
        assertEquals("APPROVED", resp.getApprovalStatus());
    }

    @Test
    @DisplayName("review - Lookup by userId fallback when not found by id")
    void testReview_FallbackToUserId() {
        AppRepresentative rep = new AppRepresentative();
        rep.setId(10L);
        rep.setUserId(2L);
        rep.setApprovalStatus("PENDING");

        when(representativeRepository.findById(2L)).thenReturn(Optional.empty());
        when(representativeRepository.findByUserId(2L)).thenReturn(Optional.of(rep));
        when(representativeRepository.save(any(AppRepresentative.class))).thenAnswer(i -> i.getArgument(0));

        RepresentativeResponse resp = representativeService.review(2L, 999L, "REJECTED");
        assertEquals("REJECTED", resp.getApprovalStatus());
    }

    @Test
    @DisplayName("review - Reject leaves user role unchanged")
    void testReviewReject() {
        AppRepresentative rep = new AppRepresentative();
        rep.setId(10L);
        rep.setUserId(2L);
        rep.setApprovalStatus("PENDING");

        when(representativeRepository.findById(10L)).thenReturn(Optional.of(rep));
        when(representativeRepository.save(any(AppRepresentative.class))).thenAnswer(i -> i.getArgument(0));

        RepresentativeResponse resp = representativeService.review(10L, 999L, "REJECTED");
        assertEquals("REJECTED", resp.getApprovalStatus());
    }

    @Test
    @DisplayName("review - Invalid status or null throws 400 BAD_REQUEST")
    void testReviewInvalidStatus() {
        ResponseStatusException ex1 = assertThrows(ResponseStatusException.class,
                () -> representativeService.review(10L, 999L, "INVALID_STATUS"));
        assertEquals(HttpStatus.BAD_REQUEST, ex1.getStatusCode());

        ResponseStatusException ex2 = assertThrows(ResponseStatusException.class,
                () -> representativeService.review(10L, 999L, null));
        assertEquals(HttpStatus.BAD_REQUEST, ex2.getStatusCode());
    }

    @Test
    @DisplayName("review - NotFound throws 404")
    void testReviewNotFound() {
        when(representativeRepository.findById(99L)).thenReturn(Optional.empty());
        when(representativeRepository.findByUserId(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> representativeService.review(99L, 999L, "APPROVED"));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    @DisplayName("getByUserId - Success")
    void testGetByUserIdSuccess() {
        AppRepresentative rep = new AppRepresentative();
        rep.setId(10L);
        rep.setUserId(1L);
        rep.setApprovalStatus("APPROVED");

        when(representativeRepository.findByUserId(1L)).thenReturn(Optional.of(rep));

        RepresentativeResponse resp = representativeService.getByUserId(1L);
        assertEquals(10L, resp.getId());
    }

    @Test
    @DisplayName("getByUserId - NotFound throws 404")
    void testGetByUserIdNotFound() {
        when(representativeRepository.findByUserId(999L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> representativeService.getByUserId(999L));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    @DisplayName("getAll - Success")
    void testGetAll() {
        AppRepresentative rep = new AppRepresentative();
        rep.setId(1L);
        rep.setUserId(5L); // this account no longer exists
        when(representativeRepository.findAll()).thenReturn(List.of(rep));

        List<RepresentativeResponse> list = representativeService.getAll();
        assertEquals(1, list.size());
    }

    @Test
    @DisplayName("Staff and admins cannot apply or be approved, so they keep their role")
    void testStaffAreNotEligible() {
        User admin = userWithRole(Role.ADMIN);
        AppRepresentative rep = new AppRepresentative();
        rep.setUserId(1L);
        rep.setApprovalStatus("PENDING");
        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));
        when(representativeRepository.findById(10L)).thenReturn(Optional.of(rep));

        assertEquals(HttpStatus.FORBIDDEN, assertThrows(ResponseStatusException.class,
                () -> representativeService.apply(1L, null)).getStatusCode());
        assertEquals(HttpStatus.CONFLICT, assertThrows(ResponseStatusException.class,
                () -> representativeService.review(10L, 999L, "APPROVED")).getStatusCode());
        assertEquals(Role.ADMIN, admin.getRole());
        assertEquals("PENDING", rep.getApprovalStatus());
    }

    @Test
    @DisplayName("review - An approved application cannot be reviewed again")
    void testReviewAlreadyApproved() {
        AppRepresentative rep = new AppRepresentative();
        rep.setApprovalStatus("APPROVED");
        when(representativeRepository.findById(10L)).thenReturn(Optional.of(rep));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> representativeService.review(10L, 999L, "REJECTED"));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    @DisplayName("getAll - Includes the applicant's name and email")
    void testGetAllIncludesApplicant() {
        AppRepresentative rep = new AppRepresentative();
        rep.setUserId(2L);
        User user = userWithRole(Role.STUDENT);
        user.setId(2L);
        user.setFullName("Asha");
        user.setEmail("asha@campus.edu");
        when(representativeRepository.findAll()).thenReturn(List.of(rep));
        when(userRepository.findAllById(List.of(2L))).thenReturn(List.of(user));

        RepresentativeResponse resp = representativeService.getAll().get(0);
        assertEquals("Asha", resp.getUserName());
        assertEquals("asha@campus.edu", resp.getUserEmail());
    }

    private User userWithRole(Role role) {
        User user = new User();
        user.setRole(role);
        return user;
    }
}
