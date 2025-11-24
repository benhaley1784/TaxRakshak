package com.tax.rakshak.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository for User entity
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // FIXED: Changed from findByPhone to findByPhoneNumber to match entity field
    Optional<User> findByPhoneNumber(String phoneNumber);

    Optional<User> findByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    boolean existsByEmail(String email);

    boolean existsByUsername(String username);

    // FIXED: Changed query to use phoneNumber instead of phone
    @Query("SELECT u FROM User u WHERE u.phoneNumber = :identifier OR u.email = :identifier")
    Optional<User> findByPhoneOrEmail(@Param("identifier") String identifier);

    // Admin dashboard queries
    long countByStatus(User.UserStatus status);

    // FIXED: Changed from countByCreatedAtAfter to countByCreatedDateAfter to match entity field
    long countByCreatedDateAfter(LocalDateTime date);

    // FIXED: Changed to use phoneNumber field instead of phone
    @Query("SELECT u FROM User u WHERE u.phoneNumber LIKE %:phone% OR u.email LIKE %:email%")
    List<User> findByPhoneContainingOrEmailContaining(@Param("phone") String phone, @Param("email") String email);

    List<User> findByStatus(User.UserStatus status);

    Optional<User> findByUsername(String username);

    @Query("SELECT u FROM User u WHERE u.otpExpiry IS NOT NULL AND u.otpExpiry < :now")
    List<User> findUsersWithExpiredOtp(@Param("now") LocalDateTime now);

    @Query("SELECT u FROM User u WHERE u.lockedUntil IS NOT NULL AND u.lockedUntil < :now AND u.accountNonLocked = false")
    List<User> findLockedAccountsToUnlock(@Param("now") LocalDateTime now);
}