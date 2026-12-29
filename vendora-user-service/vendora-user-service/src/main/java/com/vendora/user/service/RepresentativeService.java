package com.vendora.user.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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
 * CAMPUS REPRESENTATIVE BUSINESS SERVICE
 * ============================================================================
 * Coordinates the representative application process:
 * 1. Checks applicant existence and prevents duplicate applications.
 * 2. Allows admins to review, approve, or reject applications.
 * 3. Promotes approved users to the APP_REPRESENTATIVE role.
 *
 * Concepts for Beginners:
 * - Transactional Role Escalation: When an application is approved, updating the
 *   application status and promoting the user's role happen inside the same database
 *   transaction, guaranteeing data consistency.
 * ============================================================================
 */
@Service
public class RepresentativeService {

    // Only these roles may become representatives; staff and admins would lose their own role.
    private static final Set<Role> ELIGIBLE_ROLES = Set.of(Role.STUDENT, Role.FACULTY, Role.RESIDENT);

    private final AppRepresentativeRepository representativeRepository;
    private final UserRepository userRepository;

    public RepresentativeService(
            AppRepresentativeRepository representativeRepository,
            UserRepository userRepository) {
        this.representativeRepository = representativeRepository;
        this.userRepository = userRepository;
    }

    /**
     * 1. Submit application for App Representative
     *
     * @param userId Applicant's user ID
     * @param request Application reason request DTO
     * @return RepresentativeResponse
     */
    @Transactional
    public RepresentativeResponse apply(Long userId, RepresentativeApplicationRequest request) {
        // Assert applicant exists
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        // Reject if application already submitted
        if (representativeRepository.existsByUserId(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "An application for this user already exists");
        }

        if (!ELIGIBLE_ROLES.contains(user.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Only students, faculty and residents can apply");
        }

        AppRepresentative rep = new AppRepresentative();
        rep.setUserId(userId);
        rep.setApprovalStatus("PENDING");
        rep.setReason(request != null ? request.getReason() : null);

        AppRepresentative saved = representativeRepository.save(rep);
        return mapToResponse(saved, user);
    }

    /**
     * 2. Admin review (approve or reject)
     *
     * @param representativeId Application ID or Applicant's User ID
     * @param adminId Admin performing review
     * @param newStatus Target status: APPROVED, REJECTED, or ACCEPTED
     * @return Updated RepresentativeResponse
     */
    @Transactional
    public RepresentativeResponse review(Long representativeId, Long adminId, String newStatus) {
        String normalizedStatus = newStatus != null ? newStatus.trim().toUpperCase() : "";
        if ("ACCEPTED".equals(normalizedStatus)) {
            normalizedStatus = "APPROVED";
        }

        if (!"APPROVED".equals(normalizedStatus) && !"REJECTED".equals(normalizedStatus)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Status must be either APPROVED (or ACCEPTED) or REJECTED");
        }

        // Accept either the Application primary ID or the applicant's User ID for convenience
        String finalStatus = normalizedStatus;
        AppRepresentative rep = representativeRepository.findById(representativeId)
                .or(() -> representativeRepository.findByUserId(representativeId))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Representative application not found with ID or User ID: " + representativeId));

        // An approved user already has the new role, so change that from user management instead
        if ("APPROVED".equals(rep.getApprovalStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This application is already approved");
        }

        User user = userRepository.findById(rep.getUserId()).orElse(null);

        // When approved, promote user to APP_REPRESENTATIVE role
        if ("APPROVED".equals(finalStatus) && user != null) {
            if (!ELIGIBLE_ROLES.contains(user.getRole())) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT, "This user's role has changed, so the application cannot be approved");
            }
            user.setRole(Role.APP_REPRESENTATIVE);
            userRepository.save(user);
        }

        rep.setApprovalStatus(finalStatus);
        rep.setApprovedBy(adminId);
        rep.setApprovedAt(LocalDateTime.now());

        return mapToResponse(representativeRepository.save(rep), user);
    }

    /**
     * 3. Get status by user ID
     *
     * @param userId User ID
     * @return RepresentativeResponse
     */
    @Transactional(readOnly = true)
    public RepresentativeResponse getByUserId(Long userId) {
        AppRepresentative rep = representativeRepository.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No representative application found for user ID: " + userId));

        return mapToResponse(rep, userRepository.findById(userId).orElse(null));
    }

    /**
     * 4. Get all applications
     *
     * @return List of all RepresentativeResponse records
     */
    @Transactional(readOnly = true)
    public List<RepresentativeResponse> getAll() {
        List<AppRepresentative> applications = representativeRepository.findAll();

        // Load all applicants with one query instead of one query per application
        Map<Long, User> usersById = userRepository
                .findAllById(applications.stream().map(AppRepresentative::getUserId).toList())
                .stream()
                .collect(Collectors.toMap(User::getId, Function.identity()));

        return applications.stream()
                .map(rep -> mapToResponse(rep, usersById.get(rep.getUserId())))
                .toList();
    }

    /**
     * Helper: Maps AppRepresentative entity to RepresentativeResponse DTO.
     * The user is null when the applicant's account no longer exists.
     */
    private RepresentativeResponse mapToResponse(AppRepresentative rep, User user) {
        RepresentativeResponse response = new RepresentativeResponse(
                rep.getId(),
                rep.getUserId(),
                rep.getApprovalStatus(),
                rep.getApprovedBy(),
                rep.getApprovedAt(),
                rep.getReason(),
                rep.getCreatedAt()
        );
        if (user != null) {
            response.setUserName(user.getFullName());
            response.setUserEmail(user.getEmail());
        }
        return response;
    }
}
