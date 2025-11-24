package com.tax.rakshak.notice;

import com.tax.rakshak.aspect.RateLimited;
import com.tax.rakshak.common.response.BaseResponse;
import com.tax.rakshak.notice.dto.NoticeResponse;
import com.tax.rakshak.notice.dto.NoticeSubmitResponseRequest;
import com.tax.rakshak.notice.dto.NoticeUploadRequest;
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

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST API for IT Notice Handler
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/notices")
@RequiredArgsConstructor
public class NoticeController {

    private final NoticeService noticeService;

    /**
     * Process uploaded notice PDF
     * POST /api/v1/notices/process
     */
    @PostMapping("/process")
    @PreAuthorize("hasRole('USER')")
    @RateLimited(name = "heavy")
    public BaseResponse<NoticeResponse> processNotice(
            @RequestBody @Valid NoticeUploadRequest request,
            Authentication authentication) {

        log.info("Processing notice for user: {}, documentId: {}", 
                authentication.getName(), request.getDocumentId());

        try {
            Long userId = ((User) authentication.getPrincipal()).getId();
            Notice notice = noticeService.processNotice(userId, request.getDocumentId());
            NoticeResponse response = NoticeResponse.fromEntity(notice);

            return BaseResponse.success(response, "Notice processed successfully");

        } catch (Exception e) {
            log.error("Error processing notice", e);
            return BaseResponse.error("Failed to process notice", 
                    new BaseResponse.ErrorDetails("PROCESSING_FAILED", e.getMessage(), null));
        }
    }

    /**
     * Get notice by ID
     * GET /api/v1/notices/{id}
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    @RateLimited(name = "basic")
    public BaseResponse<NoticeResponse> getNotice(
            @PathVariable Long id,
            Authentication authentication) {

        Long userId = ((User) authentication.getPrincipal()).getId();
        Notice notice = noticeService.getNoticeById(id, userId);
        NoticeResponse response = NoticeResponse.fromEntity(notice);

        return BaseResponse.success(response, "Notice retrieved successfully");
    }

    /**
     * Get all notices for user (paginated)
     * GET /api/v1/notices?page=0&size=10&sort=dueDate,asc
     */
    @GetMapping
    @PreAuthorize("hasRole('USER')")
    @RateLimited(name = "basic")
    public BaseResponse<Page<NoticeResponse>> getAllNotices(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "dueDate") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            Authentication authentication) {

        Long userId = ((User) authentication.getPrincipal()).getId();
        
        Sort sort = sortDir.equalsIgnoreCase("asc") ? 
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<Notice> notices = noticeService.getUserNotices(userId, pageable);
        Page<NoticeResponse> response = notices.map(NoticeResponse::fromEntity);

        return BaseResponse.success(response, "Notices retrieved successfully");
    }

    /**
     * Get active notices (pending or under review)
     * GET /api/v1/notices/active
     */
    @GetMapping("/active")
    @PreAuthorize("hasRole('USER')")
    @RateLimited(name = "basic")
    public BaseResponse<List<NoticeResponse>> getActiveNotices(Authentication authentication) {

        Long userId = ((User) authentication.getPrincipal()).getId();
        List<Notice> notices = noticeService.getActiveNotices(userId);
        List<NoticeResponse> response = notices.stream()
                .map(NoticeResponse::fromEntity)
                .collect(Collectors.toList());

        return BaseResponse.success(response, "Active notices retrieved");
    }

    /**
     * Get upcoming due dates
     * GET /api/v1/notices/upcoming?days=7
     */
    @GetMapping("/upcoming")
    @PreAuthorize("hasRole('USER')")
    @RateLimited(name = "basic")
    public BaseResponse<List<NoticeResponse>> getUpcomingDueDates(
            @RequestParam(defaultValue = "7") int days,
            Authentication authentication) {

        Long userId = ((User) authentication.getPrincipal()).getId();
        List<Notice> notices = noticeService.getUpcomingDueDates(userId, days);
        List<NoticeResponse> response = notices.stream()
                .map(NoticeResponse::fromEntity)
                .collect(Collectors.toList());

        return BaseResponse.success(response, 
                String.format("Notices due in next %d days retrieved", days));
    }

    /**
     * Update notice status
     * PATCH /api/v1/notices/{id}/status
     */
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('USER')")
    @RateLimited(name = "basic")
    public BaseResponse<NoticeResponse> updateStatus(
            @PathVariable Long id,
            @RequestParam Notice.NoticeStatus status,
            Authentication authentication) {

        Long userId = ((User) authentication.getPrincipal()).getId();
        Notice notice = noticeService.updateNoticeStatus(id, userId, status);
        NoticeResponse response = NoticeResponse.fromEntity(notice);

        return BaseResponse.success(response, "Notice status updated");
    }

    /**
     * Submit user response
     * POST /api/v1/notices/{id}/submit-response
     */
    @PostMapping("/{id}/submit-response")
    @PreAuthorize("hasRole('USER')")
    @RateLimited(name = "basic")
    public BaseResponse<NoticeResponse> submitResponse(
            @PathVariable Long id,
            @RequestBody @Valid NoticeSubmitResponseRequest request,
            Authentication authentication) {

        Long userId = ((User) authentication.getPrincipal()).getId();
        Notice notice = noticeService.submitUserResponse(
                id, userId, request.getUserResponse(), request.getAcknowledgementNumber());
        NoticeResponse response = NoticeResponse.fromEntity(notice);

        return BaseResponse.success(response, "Response submitted successfully");
    }

    /**
     * Mark notice as resolved
     * POST /api/v1/notices/{id}/resolve
     */
    @PostMapping("/{id}/resolve")
    @PreAuthorize("hasRole('USER')")
    @RateLimited(name = "basic")
    public BaseResponse<NoticeResponse> markAsResolved(
            @PathVariable Long id,
            Authentication authentication) {

        Long userId = ((User) authentication.getPrincipal()).getId();
        Notice notice = noticeService.markAsResolved(id, userId);
        NoticeResponse response = NoticeResponse.fromEntity(notice);

        return BaseResponse.success(response, "Notice marked as resolved");
    }

    /**
     * Escalate notice (needs professional help)
     * POST /api/v1/notices/{id}/escalate
     */
    @PostMapping("/{id}/escalate")
    @PreAuthorize("hasRole('USER')")
    @RateLimited(name = "basic")
    public BaseResponse<NoticeResponse> escalate(
            @PathVariable Long id,
            Authentication authentication) {

        Long userId = ((User) authentication.getPrincipal()).getId();
        Notice notice = noticeService.escalateNotice(id, userId);
        NoticeResponse response = NoticeResponse.fromEntity(notice);

        return BaseResponse.success(response, "Notice escalated");
    }

    /**
     * Get user statistics
     * GET /api/v1/notices/statistics
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('USER')")
    @RateLimited(name = "basic")
    public BaseResponse<NoticeService.NoticeStatistics> getStatistics(
            Authentication authentication) {

        Long userId = ((User) authentication.getPrincipal()).getId();
        NoticeService.NoticeStatistics stats = noticeService.getUserStatistics(userId);

        return BaseResponse.success(stats, "Statistics retrieved");
    }
}

