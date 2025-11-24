package com.tax.rakshak.admin;

import com.tax.rakshak.admin.dto.*;
import com.tax.rakshak.audit.AuditLogService;
import com.tax.rakshak.document.Document;
import com.tax.rakshak.document.DocumentRepository;
import com.tax.rakshak.document.DocumentStatus;
import com.tax.rakshak.exception.ResourceNotFoundException;
import com.tax.rakshak.notice.NoticeRepository;
import com.tax.rakshak.security.JwtService;
import com.tax.rakshak.user.User;
import com.tax.rakshak.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service for admin operations
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final DocumentRepository documentRepository;
    private final NoticeRepository noticeRepository;
    private final AuditLogService auditLogService;
    private final JwtService jwtService;

    /**
     * Get all users (paginated)
     */
    public Page<UserSummaryDto> getAllUsers(Pageable pageable) {
        Page<User> users = userRepository.findAll(pageable);
        
        return users.map(user -> {
            UserSummaryDto dto = UserSummaryDto.fromUser(user);
            
            // Add activity metrics
            long documentsCount = documentRepository.countByUser(user);
            dto.setDocumentsUploaded((int) documentsCount);
            
            long noticesCount = noticeRepository.countPendingNoticesByUserId(user.getId());
            dto.setNoticesProcessed((int) noticesCount);
            
            return dto;
        });
    }

    /**
     * Search users
     */
    public List<UserSummaryDto> searchUsers(String query) {
        List<User> users = userRepository.findByPhoneContainingOrEmailContaining(query, query);
        
        return users.stream()
                .map(UserSummaryDto::fromUser)
                .collect(Collectors.toList());
    }

    /**
     * Get user details
     */
    public UserSummaryDto getUserDetails(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        
        UserSummaryDto dto = UserSummaryDto.fromUser(user);
        
        // Add detailed metrics
        long documentsCount = documentRepository.countByUser(user);
        dto.setDocumentsUploaded((int) documentsCount);
        
        long noticesCount = noticeRepository.countPendingNoticesByUserId(userId);
        dto.setNoticesProcessed((int) noticesCount);
        
        return dto;
    }

    /**
     * Block user
     */
    @Transactional
    public UserSummaryDto blockUser(Long userId, Long adminUserId, String reason, Integer durationDays) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        
        if (user.getRoles().contains(User.Role.ADMIN)) {
            throw new IllegalArgumentException("Cannot block admin users");
        }
        
        user.setStatus(User.UserStatus.BLOCKED);
        
        if (durationDays != null && durationDays > 0) {
            user.setBlockedUntil(LocalDateTime.now().plusDays(durationDays));
        }
        
        userRepository.save(user);
        
        // Log admin action
        auditLogService.logAction(
                String.format("USER_BLOCKED: Admin %d blocked user %d. Reason: %s. Duration: %d days", 
                        adminUserId, userId, reason, durationDays)
        );
        
        log.warn("User {} blocked by admin {}. Reason: {}", userId, adminUserId, reason);
        
        return UserSummaryDto.fromUser(user);
    }

    /**
     * Unblock user
     */
    @Transactional
    public UserSummaryDto unblockUser(Long userId, Long adminUserId, String reason) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        
        user.setStatus(User.UserStatus.ACTIVE);
        user.setBlockedUntil(null);
        user.setLoginAttempts(0);
        
        userRepository.save(user);
        
        // Log admin action
        auditLogService.logAction(
                String.format("USER_UNBLOCKED: Admin %d unblocked user %d. Reason: %s", 
                        adminUserId, userId, reason)
        );
        
        log.info("User {} unblocked by admin {}. Reason: {}", userId, adminUserId, reason);
        
        return UserSummaryDto.fromUser(user);
    }

    /**
     * Delete user (soft delete)
     */
    @Transactional
    public void deleteUser(Long userId, Long adminUserId, String reason) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        
        if (user.getRoles().contains(User.Role.ADMIN)) {
            throw new IllegalArgumentException("Cannot delete admin users");
        }
        
        user.setStatus(User.UserStatus.DELETED);
        userRepository.save(user);
        
        // Log admin action
        auditLogService.logAction(
                String.format("USER_DELETED: Admin %d deleted user %d. Reason: %s", 
                        adminUserId, userId, reason)
        );
        
        log.warn("User {} deleted by admin {}. Reason: {}", userId, adminUserId, reason);
    }

    /**
     * Generate impersonation token for support
     */
    public ImpersonationTokenDto generateImpersonationToken(Long targetUserId, Long adminUserId) {
        User targetUser = userRepository.findById(targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + targetUserId));
        
        User adminUser = userRepository.findById(adminUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Admin not found: " + adminUserId));
        
        // Generate special JWT with impersonation flag
        Map<String, Object> extraClaims = new HashMap<>();
        extraClaims.put("impersonating", true);
        extraClaims.put("originalAdmin", adminUserId);
        extraClaims.put("impersonationTime", LocalDateTime.now().toString());
        
        String token = jwtService.generateToken(extraClaims, targetUser);
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(1); // 1 hour validity
        
        // Log impersonation
        auditLogService.logAction(
                String.format("IMPERSONATION: Admin %d (%s) impersonating user %d (%s)", 
                        adminUserId, adminUser.getEmail(), targetUserId, targetUser.getEmail())
        );
        
        log.warn("Admin {} impersonating user {}", adminUserId, targetUserId);
        
        return ImpersonationTokenDto.builder()
                .impersonationToken(token)
                .targetUserId(targetUserId)
                .targetUserEmail(targetUser.getEmail())
                .adminUserId(adminUserId)
                .adminUserEmail(adminUser.getEmail())
                .expiresAt(expiresAt)
                .message("Impersonation token generated. Valid for 1 hour.")
                .build();
    }

    /**
     * Get system statistics
     */
    public SystemStatisticsDto getSystemStatistics() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfToday = now.toLocalDate().atStartOfDay();
        LocalDateTime startOfWeek = now.minusDays(7);
        LocalDateTime startOfMonth = now.minusDays(30);
        
        // User statistics
        long totalUsers = userRepository.count();
        long activeUsers = userRepository.countByStatus(User.UserStatus.ACTIVE);
        long blockedUsers = userRepository.countByStatus(User.UserStatus.BLOCKED);
        long newUsersToday = userRepository.countByCreatedDateAfter(startOfToday);
        long newUsersThisWeek = userRepository.countByCreatedDateAfter(startOfWeek);
        long newUsersThisMonth = userRepository.countByCreatedDateAfter(startOfMonth);
        
        // Document statistics
        long totalDocuments = documentRepository.count();
        long failedDocuments = documentRepository.countByStatus(DocumentStatus.FAILED);
        long pendingDocuments = documentRepository.countByStatus(DocumentStatus.PENDING);
        
        // Notice statistics
        long totalNotices = noticeRepository.count();
        
        // Calculate success rate
        double successRate = totalDocuments > 0 ? 
                (double) (totalDocuments - failedDocuments) / totalDocuments * 100 : 100.0;
        
        return SystemStatisticsDto.builder()
                .totalUsers(totalUsers)
                .activeUsers(activeUsers)
                .blockedUsers(blockedUsers)
                .newUsersToday(newUsersToday)
                .newUsersThisWeek(newUsersThisWeek)
                .newUsersThisMonth(newUsersThisMonth)
                .totalDocuments(totalDocuments)
                .failedDocuments(failedDocuments)
                .pendingDocuments(pendingDocuments)
                .totalNotices(totalNotices)
                .totalRevenue(BigDecimal.ZERO) // TODO: Implement revenue tracking
                .revenueToday(BigDecimal.ZERO)
                .revenueThisWeek(BigDecimal.ZERO)
                .revenueThisMonth(BigDecimal.ZERO)
                .successRate(successRate)
                .averageProcessingTime(0.0) // TODO: Implement
                .errorCount24Hours(0L) // TODO: Implement
                .build();
    }

    /**
     * Get failed parsings
     */
    public Page<FailedParsingDto> getFailedParsings(Pageable pageable) {
        Page<Document> failedDocs = documentRepository.findByStatus(DocumentStatus.FAILED, pageable);
        
        return failedDocs.map(doc -> {
            User user = userRepository.findById(doc.getUserId()).orElse(null);
            String userEmail = user != null ? user.getEmail() : "Unknown";
            return FailedParsingDto.fromDocument(doc, userEmail);
        });
    }

    /**
     * Retry failed parsing
     */
    @Transactional
    public void retryFailedParsing(Long documentId, Long adminUserId) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found: " + documentId));
        
        if (document.getDocumentStatus() != DocumentStatus.FAILED) {
            throw new IllegalArgumentException("Document is not in FAILED status");
        }
        
        // Reset to PENDING for reprocessing
        document.setDocumentStatus(DocumentStatus.PENDING);
        document.setProcessingError(null);
        documentRepository.save(document);
        
        // Log action
        auditLogService.logAction(
                String.format("RETRY_PARSING: Admin %d triggered retry for document %d", 
                        adminUserId, documentId)
        );
        
        log.info("Admin {} triggered retry for document {}", adminUserId, documentId);
    }

    /**
     * Get revenue data (placeholder - implement based on your payment system)
     */
    public Map<String, Object> getRevenueData(LocalDateTime startDate, LocalDateTime endDate) {
        Map<String, Object> revenueData = new HashMap<>();
        
        // TODO: Implement actual revenue calculation based on your payment system
        revenueData.put("totalRevenue", BigDecimal.ZERO);
        revenueData.put("transactions", 0);
        revenueData.put("averageTransactionValue", BigDecimal.ZERO);
        revenueData.put("period", Map.of(
                "start", startDate,
                "end", endDate
        ));
        
        return revenueData;
    }

    /**
     * Get activity logs
     */
    public List<String> getActivityLogs(int limit) {
        // TODO: Implement proper activity log retrieval
        return List.of(
                "Activity log feature coming soon",
                "Check database audit_logs table for now"
        );
    }
}

