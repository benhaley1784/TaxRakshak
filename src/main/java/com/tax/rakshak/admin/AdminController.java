package com.tax.rakshak.admin;

import com.tax.rakshak.admin.dto.*;
import com.tax.rakshak.aspect.RateLimited;
import com.tax.rakshak.common.response.BaseResponse;
import com.tax.rakshak.user.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * REST API for Admin Dashboard
 * All endpoints require ADMIN role
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    /**
     * Get all users (paginated)
     * GET /api/v1/admin/users?page=0&size=20
     */
    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    @RateLimited(name = "basic")
    public BaseResponse<Page<UserSummaryDto>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("asc") ? 
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<UserSummaryDto> users = adminService.getAllUsers(pageable);

        return BaseResponse.success(users, "Users retrieved successfully");
    }

    /**
     * Search users
     * GET /api/v1/admin/users/search?q=phone_or_email
     */
    @GetMapping("/users/search")
    @PreAuthorize("hasRole('ADMIN')")
    @RateLimited(name = "basic")
    public BaseResponse<List<UserSummaryDto>> searchUsers(@RequestParam String q) {
        List<UserSummaryDto> users = adminService.searchUsers(q);
        return BaseResponse.success(users, "Search results retrieved");
    }

    /**
     * Get user details
     * GET /api/v1/admin/users/{id}
     */
    @GetMapping("/users/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @RateLimited(name = "basic")
    public BaseResponse<UserSummaryDto> getUserDetails(@PathVariable Long id) {
        UserSummaryDto user = adminService.getUserDetails(id);
        return BaseResponse.success(user, "User details retrieved");
    }

    /**
     * Block user
     * POST /api/v1/admin/users/{id}/block
     */
    @PostMapping("/users/{id}/block")
    @PreAuthorize("hasRole('ADMIN')")
    @RateLimited(name = "basic")
    public BaseResponse<UserSummaryDto> blockUser(
            @PathVariable Long id,
            @RequestBody @Valid AdminActionRequest request,
            Authentication authentication) {

        Long adminUserId = ((User) authentication.getPrincipal()).getId();
        UserSummaryDto user = adminService.blockUser(
                id, adminUserId, request.getReason(), request.getDurationDays());

        return BaseResponse.success(user, "User blocked successfully");
    }

    /**
     * Unblock user
     * POST /api/v1/admin/users/{id}/unblock
     */
    @PostMapping("/users/{id}/unblock")
    @PreAuthorize("hasRole('ADMIN')")
    @RateLimited(name = "basic")
    public BaseResponse<UserSummaryDto> unblockUser(
            @PathVariable Long id,
            @RequestBody @Valid AdminActionRequest request,
            Authentication authentication) {

        Long adminUserId = ((User) authentication.getPrincipal()).getId();
        UserSummaryDto user = adminService.unblockUser(id, adminUserId, request.getReason());

        return BaseResponse.success(user, "User unblocked successfully");
    }

    /**
     * Delete user
     * DELETE /api/v1/admin/users/{id}
     */
    @DeleteMapping("/users/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @RateLimited(name = "basic")
    public BaseResponse<Void> deleteUser(
            @PathVariable Long id,
            @RequestBody @Valid AdminActionRequest request,
            Authentication authentication) {

        Long adminUserId = ((User) authentication.getPrincipal()).getId();
        adminService.deleteUser(id, adminUserId, request.getReason());

        return BaseResponse.success(null, "User deleted successfully");
    }

    /**
     * Impersonate user (for support purposes)
     * POST /api/v1/admin/users/{id}/impersonate
     */
    @PostMapping("/users/{id}/impersonate")
    @PreAuthorize("hasRole('ADMIN')")
    @RateLimited(name = "basic")
    public BaseResponse<ImpersonationTokenDto> impersonateUser(
            @PathVariable Long id,
            Authentication authentication) {

        Long adminUserId = ((User) authentication.getPrincipal()).getId();
        ImpersonationTokenDto token = adminService.generateImpersonationToken(id, adminUserId);

        return BaseResponse.success(token, 
                "⚠️ Impersonation token generated. Use responsibly. Valid for 1 hour.");
    }

    /**
     * Get system statistics
     * GET /api/v1/admin/statistics
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    @RateLimited(name = "basic")
    public BaseResponse<SystemStatisticsDto> getStatistics() {
        SystemStatisticsDto stats = adminService.getSystemStatistics();
        return BaseResponse.success(stats, "System statistics retrieved");
    }

    /**
     * Get failed parsings
     * GET /api/v1/admin/failed-parsings?page=0&size=20
     */
    @GetMapping("/failed-parsings")
    @PreAuthorize("hasRole('ADMIN')")
    @RateLimited(name = "basic")
    public BaseResponse<Page<FailedParsingDto>> getFailedParsings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("failedAt").descending());
        Page<FailedParsingDto> failedParsings = adminService.getFailedParsings(pageable);

        return BaseResponse.success(failedParsings, "Failed parsings retrieved");
    }

    /**
     * Retry failed parsing
     * POST /api/v1/admin/failed-parsings/{documentId}/retry
     */
    @PostMapping("/failed-parsings/{documentId}/retry")
    @PreAuthorize("hasRole('ADMIN')")
    @RateLimited(name = "basic")
    public BaseResponse<Void> retryFailedParsing(
            @PathVariable Long documentId,
            Authentication authentication) {

        Long adminUserId = ((User) authentication.getPrincipal()).getId();
        adminService.retryFailedParsing(documentId, adminUserId);

        return BaseResponse.success(null, "Document queued for reprocessing");
    }

    /**
     * Get revenue data
     * GET /api/v1/admin/revenue?startDate=2024-01-01T00:00:00&endDate=2024-12-31T23:59:59
     */
    @GetMapping("/revenue")
    @PreAuthorize("hasRole('ADMIN')")
    @RateLimited(name = "basic")
    public BaseResponse<Map<String, Object>> getRevenue(
            @RequestParam(required = false) LocalDateTime startDate,
            @RequestParam(required = false) LocalDateTime endDate) {

        if (startDate == null) {
            startDate = LocalDateTime.now().minusMonths(1);
        }
        if (endDate == null) {
            endDate = LocalDateTime.now();
        }

        Map<String, Object> revenueData = adminService.getRevenueData(startDate, endDate);

        return BaseResponse.success(revenueData, "Revenue data retrieved");
    }

    /**
     * Get activity logs
     * GET /api/v1/admin/activity-logs?limit=100
     */
    @GetMapping("/activity-logs")
    @PreAuthorize("hasRole('ADMIN')")
    @RateLimited(name = "basic")
    public BaseResponse<List<String>> getActivityLogs(
            @RequestParam(defaultValue = "100") int limit) {

        List<String> logs = adminService.getActivityLogs(limit);

        return BaseResponse.success(logs, "Activity logs retrieved");
    }

    /**
     * Health check for admin dashboard
     * GET /api/v1/admin/health
     */
    @GetMapping("/health")
    @PreAuthorize("hasRole('ADMIN')")
    public BaseResponse<Map<String, String>> healthCheck() {
        return BaseResponse.success(
                Map.of(
                        "status", "UP",
                        "timestamp", LocalDateTime.now().toString(),
                        "module", "Admin Dashboard"
                ),
                "Admin dashboard is operational"
        );
    }
}

