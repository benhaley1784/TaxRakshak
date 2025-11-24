package com.tax.rakshak.sms;

import com.tax.rakshak.notification.NotificationService;
import com.tax.rakshak.sms.dto.InvestmentTracker;
import com.tax.rakshak.user.User;
import com.tax.rakshak.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;
import java.util.List;

/**
 * Scheduled service to send investment reminders to users
 * Sends reminders in April, May, June (start of financial year)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class InvestmentReminderScheduler {

    private final InvestmentTrackerService investmentTrackerService;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    /**
     * Send daily reminders at 10 AM
     * Active only in April, May, June
     */
    @Scheduled(cron = "0 0 10 * * *")  // Every day at 10:00 AM
    public void sendDailyReminders() {
        LocalDate today = LocalDate.now();
        Month currentMonth = today.getMonth();

        // Only send reminders in April, May, June (start of FY)
        if (currentMonth != Month.APRIL && 
            currentMonth != Month.MAY && 
            currentMonth != Month.JUNE) {
            log.info("Not in reminder period (current month: {})", currentMonth);
            return;
        }

        log.info("Sending investment reminders for {}", today);

        List<User> activeUsers = userRepository.findAll().stream()
                .filter(u -> u.getStatus() == User.UserStatus.ACTIVE)
                .toList();
        int remindersSent = 0;

        for (User user : activeUsers) {
            try {
                boolean sent = sendReminderToUser(user);
                if (sent) {
                    remindersSent++;
                }
            } catch (Exception e) {
                log.error("Error sending reminder to user: {}", user.getId(), e);
            }
        }

        log.info("Sent {} investment reminders", remindersSent);
    }

    /**
     * Send quarterly summary - End of Q1 (June 30)
     */
    @Scheduled(cron = "0 0 10 30 6 *")  // June 30 at 10:00 AM
    public void sendQ1Summary() {
        log.info("Sending Q1 investment summary to all users");

        List<User> activeUsers = userRepository.findAll().stream()
                .filter(u -> u.getStatus() == User.UserStatus.ACTIVE)
                .toList();
        int summariesSent = 0;

        for (User user : activeUsers) {
            try {
                sendQ1SummaryToUser(user);
                summariesSent++;
            } catch (Exception e) {
                log.error("Error sending Q1 summary to user: {}", user.getId(), e);
            }
        }

        log.info("Sent {} Q1 summaries", summariesSent);
    }

    /**
     * Send year-end reminder - December 15, 30, January 15, 31
     */
    @Scheduled(cron = "0 0 10 15,30 12 *")  // Dec 15, 30
    @Scheduled(cron = "0 0 10 15,31 1 *")   // Jan 15, 31
    public void sendYearEndReminders() {
        log.info("Sending year-end investment reminders");

        List<User> activeUsers = userRepository.findAll().stream()
                .filter(u -> u.getStatus() == User.UserStatus.ACTIVE)
                .toList();
        int remindersSent = 0;

        for (User user : activeUsers) {
            try {
                sendYearEndReminderToUser(user);
                remindersSent++;
            } catch (Exception e) {
                log.error("Error sending year-end reminder to user: {}", user.getId(), e);
            }
        }

        log.info("Sent {} year-end reminders", remindersSent);
    }

    /**
     * Send reminder to individual user
     */
    private boolean sendReminderToUser(User user) {
        InvestmentTracker tracker = investmentTrackerService.getOrCreateTracker(user.getId().toString());

        BigDecimal remaining80C = tracker.getSection80C().getRemaining();
        BigDecimal utilization = tracker.getSection80C().getUtilizationPercentage();

        // Only send if user has significant remaining amount (> ₹10,000)
        if (remaining80C.compareTo(new BigDecimal("10000")) < 0) {
            log.debug("User {} has minimal remaining 80C (₹{}), skipping reminder", 
                    user.getId(), remaining80C);
            return false;
        }

        // Create personalized message
        String message = createReminderMessage(user, tracker);

        // Send via email
        try {
            notificationService.sendCustomEmail(
                    user,
                    "💰 TaxRakshak: Investment Reminder for FY " + tracker.getFinancialYear(),
                    message
            );
        } catch (Exception e) {
            log.error("Failed to send email to user: {}", user.getId(), e);
        }

        // Send via WebSocket if user is online
        try {
            notificationService.sendCustomWebSocketNotification(
                    user,
                    "INVESTMENT_REMINDER",
                    String.format("You can still save ₹%.2f in taxes! (%.1f%% 80C used)", 
                            remaining80C, utilization)
            );
        } catch (Exception e) {
            log.debug("Failed to send WebSocket notification to user: {}", user.getId(), e);
        }

        log.info("Sent reminder to user: {} (remaining 80C: ₹{})", user.getId(), remaining80C);
        return true;
    }

    /**
     * Create personalized reminder message
     */
    private String createReminderMessage(User user, InvestmentTracker tracker) {
        StringBuilder message = new StringBuilder();
        
        message.append(String.format("Hi %s,\n\n", user.getEmail()));
        message.append("Here's your tax-saving investment summary:\n\n");

        // Section 80C
        InvestmentTracker.Section80CTracker section80C = tracker.getSection80C();
        message.append(String.format("📊 Section 80C:\n"));
        message.append(String.format("   Invested: ₹%.2f / ₹%.2f (%.1f%%)\n",
                section80C.getTotalInvested(),
                section80C.getLimit(),
                section80C.getUtilizationPercentage()));
        message.append(String.format("   Remaining: ₹%.2f\n\n",
                section80C.getRemaining()));

        // Breakdown
        if (section80C.getPpf().compareTo(BigDecimal.ZERO) > 0) {
            message.append(String.format("   - PPF: ₹%.2f\n", section80C.getPpf()));
        }
        if (section80C.getElss().compareTo(BigDecimal.ZERO) > 0) {
            message.append(String.format("   - ELSS: ₹%.2f\n", section80C.getElss()));
        }
        if (section80C.getEpf().compareTo(BigDecimal.ZERO) > 0) {
            message.append(String.format("   - EPF: ₹%.2f\n", section80C.getEpf()));
        }
        if (section80C.getLic().compareTo(BigDecimal.ZERO) > 0) {
            message.append(String.format("   - LIC: ₹%.2f\n", section80C.getLic()));
        }

        message.append("\n");

        // Section 80CCD(1B)
        if (tracker.getSection80CCD1B().compareTo(BigDecimal.ZERO) < 50000) {
            BigDecimal remaining = new BigDecimal("50000").subtract(tracker.getSection80CCD1B());
            message.append(String.format("💡 NPS: Invest ₹%.2f more for additional 80CCD(1B) deduction\n", remaining));
        }

        // Section 80D
        if (tracker.getSection80D().compareTo(BigDecimal.ZERO) < 25000) {
            BigDecimal remaining = new BigDecimal("25000").subtract(tracker.getSection80D());
            message.append(String.format("🏥 Health Insurance: ₹%.2f more for 80D deduction\n", remaining));
        }

        message.append("\n");

        // Estimated tax saving
        message.append(String.format("💰 Estimated Tax Saving: ₹%.2f\n", tracker.getEstimatedTaxSaving()));

        message.append("\n");

        // Recommendations
        if (tracker.getRecommendations() != null && !tracker.getRecommendations().isEmpty()) {
            message.append("📌 Recommendations:\n");
            for (String rec : tracker.getRecommendations()) {
                message.append(String.format("   • %s\n", rec));
            }
        }

        message.append("\n");
        message.append("Visit TaxRakshak to track your investments and maximize your tax savings!\n");
        message.append("\nBest regards,\nTaxRakshak Team");

        return message.toString();
    }

    /**
     * Send Q1 summary
     */
    private void sendQ1SummaryToUser(User user) {
        InvestmentTracker tracker = investmentTrackerService.getOrCreateTracker(user.getId().toString());

        String message = String.format(
                "Hi %s,\n\n" +
                "Q1 FY %s Investment Summary:\n\n" +
                "Total Tax-Saving Investments: ₹%.2f\n" +
                "Section 80C: ₹%.2f (%.1f%% utilized)\n" +
                "Estimated Tax Saving: ₹%.2f\n\n" +
                "Keep investing to maximize your tax savings!\n\n" +
                "Best regards,\nTaxRakshak Team",
                user.getEmail(),
                tracker.getFinancialYear(),
                tracker.getTotalTaxSavingInvestments(),
                tracker.getSection80C().getTotalInvested(),
                tracker.getSection80C().getUtilizationPercentage(),
                tracker.getEstimatedTaxSaving()
        );

        try {
            notificationService.sendCustomEmail(
                    user,
                    "Q1 Investment Summary - TaxRakshak",
                    message
            );
        } catch (Exception e) {
            log.error("Failed to send Q1 summary email to user: {}", user.getId(), e);
        }

        log.info("Sent Q1 summary to user: {}", user.getId());
    }

    /**
     * Send year-end reminder
     */
    private void sendYearEndReminderToUser(User user) {
        InvestmentTracker tracker = investmentTrackerService.getOrCreateTracker(user.getId().toString());

        BigDecimal remaining80C = tracker.getSection80C().getRemaining();

        // Only send if user has remaining amount
        if (remaining80C.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        String message = String.format(
                "Hi %s,\n\n" +
                "⏰ URGENT: Financial Year Ending Soon!\n\n" +
                "You still have ₹%.2f remaining under Section 80C.\n" +
                "This can save you ₹%.2f in taxes (30%% bracket).\n\n" +
                "Act now before March 31!\n\n" +
                "Quick options:\n" +
                "• PPF deposit\n" +
                "• ELSS mutual fund\n" +
                "• Tax-saving FD\n" +
                "• LIC premium payment\n\n" +
                "Best regards,\nTaxRakshak Team",
                user.getEmail(),
                remaining80C,
                remaining80C.multiply(new BigDecimal("0.30"))
        );

        try {
            notificationService.sendCustomEmail(
                    user,
                    "⏰ URGENT: Complete Your Tax-Saving Investments!",
                    message
            );
        } catch (Exception e) {
            log.error("Failed to send year-end email to user: {}", user.getId(), e);
        }

        try {
            notificationService.sendCustomWebSocketNotification(
                    user,
                    "YEAR_END_REMINDER",
                    String.format("⏰ Complete ₹%.2f 80C investment before March 31!", remaining80C)
            );
        } catch (Exception e) {
            log.debug("Failed to send year-end WebSocket notification to user: {}", user.getId(), e);
        }

        log.info("Sent year-end reminder to user: {}", user.getId());
    }
}

