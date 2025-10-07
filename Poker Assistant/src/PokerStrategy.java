


/**
 * 
 * 
 * @author nolan
 * @version 1.0.0 2025-09-06 Initial implementation
 *
 */
import java.util.*;

public class PokerStrategy {
    
    public static class HandStrength {
        public final int level; // 1-5 scale
        public final String category;
        public final String description;
        
        public HandStrength(int level, String category, String description) {
            this.level = level;
            this.category = category;
            this.description = description;
        }
    }
    
    public static HandStrength evaluatePreflopHand(Card hole1, Card hole2, int playersLeft) {
        boolean isPair = hole1.getRank() == hole2.getRank();
        boolean isSuited = hole1.getSuit() == hole2.getSuit();
        
        int highCard = Math.max(hole1.getRank().getValue(), hole2.getRank().getValue());
        int lowCard = Math.min(hole1.getRank().getValue(), hole2.getRank().getValue());
        int gap = highCard - lowCard;
        
        // Premium hands (AA, KK, QQ, AK)
        if ((isPair && highCard >= 12) || (highCard == 14 && lowCard >= 13)) {
            return new HandStrength(5, "PREMIUM", "Top 3% of hands - raise aggressively");
        }
        
        // Very strong hands (JJ, AQ, AJ, KQ)
        if ((isPair && highCard >= 11) || 
            (highCard == 14 && lowCard >= 11) ||
            (highCard == 13 && lowCard >= 12)) {
            return new HandStrength(4, "VERY STRONG", "Top 8% of hands - raise in most positions");
        }
        
        // Strong hands (TT-99, AT, KJ, suited connectors)
        if ((isPair && highCard >= 9) || 
            (highCard == 14 && lowCard >= 10) ||
            (highCard == 13 && lowCard >= 11) ||
            (isSuited && gap <= 1 && highCard >= 8)) {
            return new HandStrength(3, "STRONG", "Top 15% of hands - playable in most situations");
        }
        
        // Decent/Playable hands
        if ((isPair && highCard >= 6) || 
            (isSuited && gap <= 3 && highCard >= 7) ||
            (highCard == 14) ||
            (gap <= 1 && highCard >= 7)) {
            return new HandStrength(2, "PLAYABLE", "Decent hand - position dependent");
        }
        
        // Marginal hands
        if (isPair || (isSuited && gap <= 4) || (gap <= 2 && highCard >= 6)) {
            return new HandStrength(1, "MARGINAL", "Weak hand - fold in early position");
        }
        
        return new HandStrength(0, "WEAK", "Very weak - fold");
    }
    
    public static String generateBettingAdvice(HandStrength strength, int currentBet, 
                                             int pot, int stack, int playersLeft, String round) {
        StringBuilder advice = new StringBuilder();
        
        // Position considerations
        boolean earlyPosition = playersLeft >= 7;
        boolean latePosition = playersLeft <= 3;
        
        advice.append("🎯 HAND STRENGTH: ").append(strength.category).append("\n");
        advice.append("📝 ").append(strength.description).append("\n\n");
        
        // No current bet scenario
        if (currentBet == 0) {
            advice.append("💡 ACTION (No bet to you):\n");
            
            switch (strength.level) {
                case 5:
                case 4:
                    int raiseTo = Math.max(pot / 2, stack / 20);
                    advice.append("✅ RAISE to $").append(raiseTo).append(" - $").append(raiseTo * 2).append("\n");
                    advice.append("   Build the pot with your strong hand!\n");
                    break;
                case 3:
                    if (latePosition || playersLeft <= 5) {
                        advice.append("✅ RAISE to $").append(pot / 3).append("\n");
                        advice.append("   Good hand - take control\n");
                    } else {
                        advice.append("✅ CALL or small RAISE\n");
                        advice.append("   Playable but be cautious in early position\n");
                    }
                    break;
                case 2:
                    if (latePosition) {
                        advice.append("✅ CALL or small RAISE\n");
                    } else {
                        advice.append("🤔 CALL (position dependent)\n");
                    }
                    advice.append("   Decent hand but position matters\n");
                    break;
                case 1:
                    if (latePosition && playersLeft <= 4) {
                        advice.append("🤔 CALL (late position steal)\n");
                    } else {
                        advice.append("❌ FOLD\n");
                    }
                    advice.append("   Marginal hand - very position dependent\n");
                    break;
                default:
                    advice.append("❌ FOLD\n");
                    advice.append("   Too weak to play\n");
            }
        } 
        // Facing a bet
        else {
            advice.append("💡 ACTION (Bet of $").append(currentBet).append(" to you):\n");
            
            double potOdds = (double) pot / currentBet;
            double betSizeRatio = (double) currentBet / pot;
            
            switch (strength.level) {
                case 5:
                    advice.append("✅ CALL or RE-RAISE to $").append(currentBet * 3).append("\n");
                    advice.append("   Premium hand - never fold!\n");
                    break;
                case 4:
                    if (currentBet <= stack / 10) {
                        advice.append("✅ CALL or RE-RAISE\n");
                        advice.append("   Very strong hand - play aggressively\n");
                    } else {
                        advice.append("✅ CALL\n");
                        advice.append("   Strong hand but bet is large\n");
                    }
                    break;
                case 3:
                    if (betSizeRatio <= 0.75) { // Bet is less than 3/4 pot
                        advice.append("✅ CALL\n");
                        advice.append("   Good pot odds for your decent hand\n");
                    } else {
                        advice.append("🤔 CALL/FOLD (close decision)\n");
                        advice.append("   Consider opponent strength and position\n");
                    }
                    break;
                case 2:
                    if (potOdds >= 3.0 && betSizeRatio <= 0.5) {
                        advice.append("🤔 CALL (good pot odds)\n");
                    } else {
                        advice.append("❌ FOLD\n");
                    }
                    advice.append("   Marginal hand - needs good odds\n");
                    break;
                default:
                    advice.append("❌ FOLD\n");
                    advice.append("   Too weak to call any bet\n");
            }
        }
        
        return advice.toString();
    }
}
   // end class PokerStrategy