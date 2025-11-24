package com.tax.rakshak.sms;

import com.tax.rakshak.sms.dto.BankTransaction;
import com.tax.rakshak.sms.dto.InvestmentTracker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Service to track investments and calculate tax savings
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InvestmentTrackerService {

    private final RedisTemplate<String, Object> redisTemplate;
    
    private static final BigDecimal SECTION_80C_LIMIT = new BigDecimal("150000");
    private static final BigDecimal SECTION_80CCD1B_LIMIT = new BigDecimal("50000");
    private static final BigDecimal SECTION_80D_LIMIT = new BigDecimal("25000");
    private static final BigDecimal SECTION_80D_SENIOR_LIMIT = new BigDecimal("50000");

    /**
     * Add transaction to investment tracker
     */
    public InvestmentTracker addTransaction(String userId, BankTransaction transaction) {
        log.info("Adding transaction for user: {}, amount: {}, category: {}", 
                userId, transaction.getAmount(), transaction.getCategory());

        String key = getTrackerKey(userId);
        InvestmentTracker tracker = getInvestmentTracker(userId);

        if (tracker == null) {
            tracker = initializeTracker(userId);
        }

        // Add transaction
        if (tracker.getTransactions() == null) {
            tracker.setTransactions(new ArrayList<>());
        }
        tracker.getTransactions().add(transaction);

        // Update section-wise investments
        updateSectionTotals(tracker, transaction);

        // Calculate recommendations
        generateRecommendations(tracker);

        // Save to Redis (expires after 1 year)
        redisTemplate.opsForValue().set(key, tracker, 365, TimeUnit.DAYS);

        log.info("Updated investment tracker for user: {}, total 80C: {}", 
                userId, tracker.getSection80C().getTotalInvested());

        return tracker;
    }

    /**
     * Get investment tracker for user
     */
    public InvestmentTracker getInvestmentTracker(String userId) {
        String key = getTrackerKey(userId);
        Object obj = redisTemplate.opsForValue().get(key);
        
        if (obj instanceof InvestmentTracker) {
            return (InvestmentTracker) obj;
        }
        
        return null;
    }

    /**
     * Get or create investment tracker
     */
    public InvestmentTracker getOrCreateTracker(String userId) {
        InvestmentTracker tracker = getInvestmentTracker(userId);
        if (tracker == null) {
            tracker = initializeTracker(userId);
            String key = getTrackerKey(userId);
            redisTemplate.opsForValue().set(key, tracker, 365, TimeUnit.DAYS);
        }
        return tracker;
    }

    /**
     * Initialize new tracker for financial year
     */
    private InvestmentTracker initializeTracker(String userId) {
        String fy = getCurrentFinancialYear();
        
        InvestmentTracker.Section80CTracker section80C = InvestmentTracker.Section80CTracker.builder()
                .totalInvested(BigDecimal.ZERO)
                .limit(SECTION_80C_LIMIT)
                .remaining(SECTION_80C_LIMIT)
                .utilizationPercentage(BigDecimal.ZERO)
                .ppf(BigDecimal.ZERO)
                .epf(BigDecimal.ZERO)
                .elss(BigDecimal.ZERO)
                .lic(BigDecimal.ZERO)
                .nsc(BigDecimal.ZERO)
                .fixedDeposit(BigDecimal.ZERO)
                .tuitionFee(BigDecimal.ZERO)
                .homeLoanPrincipal(BigDecimal.ZERO)
                .others(BigDecimal.ZERO)
                .build();

        return InvestmentTracker.builder()
                .userId(userId)
                .financialYear(fy)
                .lastUpdated(LocalDateTime.now())
                .section80C(section80C)
                .section80CCD1B(BigDecimal.ZERO)
                .section80D(BigDecimal.ZERO)
                .section80E(BigDecimal.ZERO)
                .section80G(BigDecimal.ZERO)
                .totalTaxSavingInvestments(BigDecimal.ZERO)
                .estimatedTaxSaving(BigDecimal.ZERO)
                .transactions(new ArrayList<>())
                .recommendations(new ArrayList<>())
                .upcomingReminders(new ArrayList<>())
                .build();
    }

    /**
     * Update section-wise totals
     */
    private void updateSectionTotals(InvestmentTracker tracker, BankTransaction transaction) {
        if (!Boolean.TRUE.equals(transaction.getTaxSaving())) {
            return;
        }

        BigDecimal amount = transaction.getAmount();
        
        // Update based on tax section
        switch (transaction.getTaxSection()) {
            case SECTION_80C:
                updateSection80C(tracker, transaction, amount);
                break;
            case SECTION_80CCD_1B:
                tracker.setSection80CCD1B(tracker.getSection80CCD1B().add(amount));
                break;
            case SECTION_80D:
            case SECTION_80D_SENIOR:
                tracker.setSection80D(tracker.getSection80D().add(amount));
                break;
            case SECTION_80E:
                tracker.setSection80E(tracker.getSection80E().add(amount));
                break;
            case SECTION_80G:
                tracker.setSection80G(tracker.getSection80G().add(amount));
                break;
            default:
                break;
        }

        // Update total
        tracker.setTotalTaxSavingInvestments(
                tracker.getSection80C().getTotalInvested()
                        .add(tracker.getSection80CCD1B())
                        .add(tracker.getSection80D())
                        .add(tracker.getSection80E())
                        .add(tracker.getSection80G())
        );

        // Calculate estimated tax saving (assuming 30% tax bracket)
        BigDecimal section80CUsed = tracker.getSection80C().getTotalInvested().min(SECTION_80C_LIMIT);
        BigDecimal section80CCD1BUsed = tracker.getSection80CCD1B().min(SECTION_80CCD1B_LIMIT);
        BigDecimal section80DUsed = tracker.getSection80D().min(SECTION_80D_LIMIT);
        
        BigDecimal totalDeductions = section80CUsed.add(section80CCD1BUsed).add(section80DUsed);
        tracker.setEstimatedTaxSaving(totalDeductions.multiply(new BigDecimal("0.30")));

        tracker.setLastUpdated(LocalDateTime.now());
    }

    /**
     * Update Section 80C breakdown
     */
    private void updateSection80C(InvestmentTracker tracker, BankTransaction transaction, BigDecimal amount) {
        InvestmentTracker.Section80CTracker section80C = tracker.getSection80C();

        switch (transaction.getCategory()) {
            case PPF:
                section80C.setPpf(section80C.getPpf().add(amount));
                break;
            case EPF:
                section80C.setEpf(section80C.getEpf().add(amount));
                break;
            case ELSS:
                section80C.setElss(section80C.getElss().add(amount));
                break;
            case LIC:
                section80C.setLic(section80C.getLic().add(amount));
                break;
            case NSC:
                section80C.setNsc(section80C.getNsc().add(amount));
                break;
            case FIXED_DEPOSIT:
                section80C.setFixedDeposit(section80C.getFixedDeposit().add(amount));
                break;
            case TUITION_FEE:
                section80C.setTuitionFee(section80C.getTuitionFee().add(amount));
                break;
            case HOUSING_LOAN_PRINCIPAL:
            case HOME_LOAN:
                section80C.setHomeLoanPrincipal(section80C.getHomeLoanPrincipal().add(amount));
                break;
            default:
                section80C.setOthers(section80C.getOthers().add(amount));
                break;
        }

        // Update total
        BigDecimal total = section80C.getPpf()
                .add(section80C.getEpf())
                .add(section80C.getElss())
                .add(section80C.getLic())
                .add(section80C.getNsc())
                .add(section80C.getFixedDeposit())
                .add(section80C.getTuitionFee())
                .add(section80C.getHomeLoanPrincipal())
                .add(section80C.getOthers());

        section80C.setTotalInvested(total);
        section80C.setRemaining(SECTION_80C_LIMIT.subtract(total).max(BigDecimal.ZERO));

        // Calculate utilization percentage
        BigDecimal utilizationPct = total.divide(SECTION_80C_LIMIT, 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"));
        section80C.setUtilizationPercentage(utilizationPct);
    }

    /**
     * Generate personalized recommendations
     */
    private void generateRecommendations(InvestmentTracker tracker) {
        List<String> recommendations = new ArrayList<>();

        InvestmentTracker.Section80CTracker section80C = tracker.getSection80C();
        BigDecimal remaining80C = section80C.getRemaining();

        // 80C recommendations
        if (remaining80C.compareTo(BigDecimal.ZERO) > 0) {
            recommendations.add(String.format(
                    "You can still save ₹%.2f under Section 80C (%.1f%% utilized)",
                    remaining80C, section80C.getUtilizationPercentage()
            ));

            if (section80C.getPpf().compareTo(BigDecimal.ZERO) == 0) {
                recommendations.add("Consider opening a PPF account (8.2% interest + tax-free)");
            }

            if (section80C.getElss().compareTo(BigDecimal.ZERO) == 0) {
                recommendations.add("ELSS mutual funds offer tax savings with potential higher returns");
            }
        } else {
            recommendations.add("✅ Section 80C limit fully utilized - well done!");
        }

        // 80CCD(1B) - Additional NPS
        if (tracker.getSection80CCD1B().compareTo(SECTION_80CCD1B_LIMIT) < 0) {
            BigDecimal remaining = SECTION_80CCD1B_LIMIT.subtract(tracker.getSection80CCD1B());
            recommendations.add(String.format(
                    "Invest ₹%.2f more in NPS for additional 80CCD(1B) deduction",
                    remaining
            ));
        }

        // 80D - Health Insurance
        if (tracker.getSection80D().compareTo(SECTION_80D_LIMIT) < 0) {
            BigDecimal remaining = SECTION_80D_LIMIT.subtract(tracker.getSection80D());
            recommendations.add(String.format(
                    "Health insurance premium of ₹%.2f can save additional tax under 80D",
                    remaining
            ));
        }

        tracker.setRecommendations(recommendations);
    }

    /**
     * Get current financial year (e.g., "2024-25")
     */
    private String getCurrentFinancialYear() {
        LocalDateTime now = LocalDateTime.now();
        int year = now.getYear();
        int month = now.getMonthValue();

        if (month >= 4) {
            return String.format("%d-%02d", year, (year + 1) % 100);
        } else {
            return String.format("%d-%02d", year - 1, year % 100);
        }
    }

    /**
     * Get Redis key for tracker
     */
    private String getTrackerKey(String userId) {
        String fy = getCurrentFinancialYear();
        return String.format("investment_tracker:%s:%s", userId, fy);
    }

    /**
     * Get monthly investment summary
     */
    public List<MonthlyInvestmentSummary> getMonthlyBreakdown(String userId) {
        InvestmentTracker tracker = getInvestmentTracker(userId);
        if (tracker == null || tracker.getTransactions() == null) {
            return new ArrayList<>();
        }

        return tracker.getTransactions().stream()
                .filter(t -> Boolean.TRUE.equals(t.getTaxSaving()))
                .collect(Collectors.groupingBy(
                        t -> t.getTransactionDate().getMonth(),
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                BankTransaction::getAmount,
                                BigDecimal::add
                        )
                ))
                .entrySet().stream()
                .map(e -> new MonthlyInvestmentSummary(e.getKey().toString(), e.getValue()))
                .collect(Collectors.toList());
    }

    /**
     * Monthly summary DTO
     */
    public record MonthlyInvestmentSummary(String month, BigDecimal amount) {}
}

