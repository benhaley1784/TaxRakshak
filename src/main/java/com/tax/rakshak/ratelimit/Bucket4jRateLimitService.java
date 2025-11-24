package com.tax.rakshak.ratelimit;

import com.tax.rakshak.user.User;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.BucketConfiguration;
import io.github.bucket4j.distributed.ExpirationAfterWriteStrategy;
import io.github.bucket4j.redis.lettuce.cas.LettuceBasedProxyManager;
import io.lettuce.core.RedisClient;
import io.lettuce.core.api.StatefulRedisConnection;
import io.lettuce.core.codec.ByteArrayCodec;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Bucket4j-based rate limiting service with Redis backend (fallback to in-memory)
 * <p>
 * Features: - Subscription-based limits (FREE vs PRO) - Bot detection (high TPS from Indian IPs) - Distributed rate
 * limiting via Redis (if available) - In-memory fallback when Redis is unavailable - Automatic cleanup of expired
 * buckets
 */
@Slf4j
@Service
public class Bucket4jRateLimitService {

  private final Map<String, Bucket> localCache = new ConcurrentHashMap<>();
  private LettuceBasedProxyManager<byte[]> proxyManager;  // Made nullable
  private boolean redisAvailable = false;

  @Value("${app.rate-limit.bot-detection.enabled:true}")
  private boolean botDetectionEnabled;

  @Value("${app.rate-limit.bot-detection.indian-ip-threshold:50}")
  private int botDetectionThreshold; // Requests per minute from Indian IPs

  @Value("${app.rate-limit.redis.enabled:true}")
  private boolean redisEnabled;

  /**
   * Constructor - Redis connection is optional
   */
  @Autowired(required = false)
  public Bucket4jRateLimitService(RedisClient redisClient) {
    if (redisClient != null && redisEnabled) {
      try {
        // Use ByteArrayCodec for Bucket4j (it works with byte arrays)
        StatefulRedisConnection<byte[], byte[]> connection = redisClient.connect(ByteArrayCodec.INSTANCE);

        // Get async commands from connection
        this.proxyManager = LettuceBasedProxyManager.builderFor(connection.async())
          .withExpirationStrategy(ExpirationAfterWriteStrategy.basedOnTimeForRefillingBucketUpToMax(Duration.ofHours(1)))
          .build();

        this.redisAvailable = true;
        log.info("✅ Bucket4j rate limiting using Redis (distributed)");
      } catch (Exception e) {
        log.warn("⚠️ Redis connection failed, falling back to in-memory rate limiting: {}", e.getMessage());
        this.redisAvailable = false;
      }
    } else {
      log.info("ℹ️ Bucket4j rate limiting using in-memory storage (Redis not configured)");
      this.redisAvailable = false;
    }
  }

  /**
   * Fallback constructor when Redis is not available
   */
  public Bucket4jRateLimitService() {
    log.info("ℹ️ Bucket4j rate limiting using in-memory storage (Redis not available)");
    this.redisAvailable = false;
  }

  /**
   * Get or create bucket for a rate limit key
   */
  public Bucket getBucket(String key, RateLimitType type, User user) {
    String cacheKey = buildCacheKey(key, type, user);

    // Check local cache first
    Bucket cached = localCache.get(cacheKey);
    if (cached != null) {
      return cached;
    }

    // Get subscription-based bandwidth
    Bandwidth bandwidth = getBandwidth(type, user);

    Bucket bucket;

    if (redisAvailable && proxyManager != null) {
      try {
        // Create bucket configuration for Redis
        BucketConfiguration configuration = BucketConfiguration.builder()
          .addLimit(bandwidth)
          .build();

        // Create or get bucket from Redis (convert String to byte[])
        bucket = proxyManager.builder()
          .build(cacheKey.getBytes(), () -> configuration);
      } catch (Exception e) {
        log.warn("Redis operation failed, using in-memory bucket: {}", e.getMessage());
        // Fallback to in-memory
        bucket = Bucket.builder()
          .addLimit(bandwidth)
          .build();
      }
    } else {
      // Use in-memory bucket
      bucket = Bucket.builder()
        .addLimit(bandwidth)
        .build();
    }

    // Cache locally for faster access
    localCache.put(cacheKey, bucket);

    return bucket;
  }

  /**
   * Check if request is allowed
   *
   * @return true if allowed, false if rate limited
   */
  public boolean tryConsume(String key, RateLimitType type, User user) {
    Bucket bucket = getBucket(key, type, user);
    boolean allowed = bucket.tryConsume(1);

    if (!allowed) {
      log.warn("🚫 Rate limit exceeded: key={}, type={}, user={}", key, type, user != null ? user.getId() : "anonymous");
    }

    return allowed;
  }

  /**
   * Get remaining tokens
   */
  public long getAvailableTokens(String key, RateLimitType type, User user) {
    Bucket bucket = getBucket(key, type, user);
    return bucket.getAvailableTokens();
  }

  /**
   * Get subscription-based bandwidth
   */
  private Bandwidth getBandwidth(RateLimitType type, User user) {
    boolean isPro = user != null && user.getRoles().stream()
      .anyMatch(role -> role.name().equals("PREMIUM") || role.name().equals("PRO"));

    return switch (type) {
      case DOCUMENT_UPLOAD -> isPro
        ? Bandwidth.simple(100, Duration.ofHours(1))  // PRO: 100/hour
        : Bandwidth.simple(10, Duration.ofHours(1));   // FREE: 10/hour

      case ITR_FILING -> isPro
        ? Bandwidth.simple(1000, Duration.ofDays(1)) // PRO: 1000/day (unlimited)
        : Bandwidth.simple(3, Duration.ofDays(1));        // FREE: 3/day

      case API_REQUEST -> isPro
        ? Bandwidth.simple(1000, Duration.ofHours(1)) // PRO: 1000/hour
        : Bandwidth.simple(100, Duration.ofHours(1));   // FREE: 100/hour

      case OTP_REQUEST -> Bandwidth.simple(5, Duration.ofHours(1)); // 5/hour per phone

      case LOGIN_ATTEMPT -> Bandwidth.simple(10, Duration.ofHours(1)); // 10/hour per IP

      case BOT_DETECTION -> Bandwidth.simple(
        botDetectionThreshold,
        Duration.ofMinutes(1)
      ); // High threshold for bot detection
    };
  }

  /**
   * Get subscription-based bucket configuration (for Redis)
   */
  private BucketConfiguration getBucketConfiguration(RateLimitType type, User user) {
    Bandwidth bandwidth = getBandwidth(type, user);
    return BucketConfiguration.builder()
      .addLimit(bandwidth)
      .build();
  }

  /**
   * Build cache key for rate limiting
   */
  private String buildCacheKey(String key, RateLimitType type, User user) {
    String userId = user != null ? user.getId().toString() : "anonymous";
    String userType = user != null && user.getRoles().stream()
      .anyMatch(role -> role.name().equals("PREMIUM") || role.name().equals("PRO"))
      ? "PRO" : "FREE";

    return String.format("ratelimit:%s:%s:%s:%s", type.name(), userType, userId, key);
  }

  /**
   * Check if IP is from India (for bot detection)
   */
  public boolean isIndianIP(String ipAddress) {
    // Simple check - in production, use GeoIP database
    // Indian IP ranges: 1.0.0.0 - 1.255.255.255, 14.0.0.0 - 14.255.255.255, etc.
    if (ipAddress == null) {
      return false;
    }

    // Check if IP starts with known Indian ranges
    return ipAddress.startsWith("1.") ||
      ipAddress.startsWith("14.") ||
      ipAddress.startsWith("27.") ||
      ipAddress.startsWith("49.") ||
      ipAddress.startsWith("103.") ||
      ipAddress.startsWith("106.") ||
      ipAddress.startsWith("117.") ||
      ipAddress.startsWith("180.");
  }

  /**
   * Detect bot behavior (high TPS from Indian IPs)
   */
  public boolean isBot(String ipAddress, String key, RateLimitType type) {
    if (!botDetectionEnabled) {
      return false;
    }

    if (!isIndianIP(ipAddress)) {
      return false;
    }

    // Check if requests exceed bot threshold
    Bucket botBucket = getBucket(key + ":bot", RateLimitType.BOT_DETECTION, null);
    boolean isBot = !botBucket.tryConsume(1);

    if (isBot) {
      log.warn("🤖 Bot detected: IP={}, key={}, type={}", ipAddress, key, type);
    }

    return isBot;
  }

  /**
   * Clear rate limit for a key (admin function)
   */
  public void clearRateLimit(String key, RateLimitType type, User user) {
    String cacheKey = buildCacheKey(key, type, user);
    localCache.remove(cacheKey);
    // Redis bucket will expire automatically
    log.info("🗑️ Cleared rate limit: key={}, type={}", key, type);
  }
}