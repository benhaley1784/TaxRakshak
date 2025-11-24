package com.tax.rakshak.othersources.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Lottery, game shows, gambling winnings
 * Taxed at flat 30% (Section 115BB)
 * NO deductions allowed except winning expense
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LotteryWinningsInput {

    private List<WinningEntry> winnings;
    
    /**
     * Single winning entry
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WinningEntry {
        private String source;
        private WinningType winningType;
        private BigDecimal winningAmount;
        private BigDecimal tdsDeducted;        // TDS @ 30% u/s 194B
        private BigDecimal expenseIncurred;    // Cost of lottery ticket, etc.
        
        public enum WinningType {
            LOTTERY("Lottery"),
            CROSSWORD_PUZZLE("Crossword Puzzle"),
            GAME_SHOW("Game Show/TV Contest"),
            HORSE_RACING("Horse Racing"),
            CARD_GAME("Card Game/Rummy"),
            CASINO("Casino Winnings"),
            BETTING("Betting/Gambling"),
            ONLINE_GAMING("Online Gaming/Fantasy Sports"),
            OTHER("Other Winnings");

            private final String description;

            WinningType(String description) {
                this.description = description;
            }

            public String getDescription() {
                return description;
            }
        }
    }
}

