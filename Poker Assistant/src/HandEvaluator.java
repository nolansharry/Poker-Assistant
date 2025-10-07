


/**
 * 
 * 
 * @author nolan
 * @version 1.0.0 2025-09-06 Initial implementation
 *
 */
import java.util.*;

public class HandEvaluator {
    
    public static HandType evaluateHand(List<Card> cards) {
        if (cards.size() < 5) return HandType.HIGH_CARD;
        
        Map<Card.Rank, Integer> rankCounts = new HashMap<>();
        Map<Card.Suit, Integer> suitCounts = new HashMap<>();
        
        for (Card card : cards) {
            rankCounts.put(card.getRank(), rankCounts.getOrDefault(card.getRank(), 0) + 1);
            suitCounts.put(card.getSuit(), suitCounts.getOrDefault(card.getSuit(), 0) + 1);
        }
        
        boolean isFlush = suitCounts.values().stream().anyMatch(count -> count >= 5);
        boolean isStraight = checkStraight(cards);
        
        List<Integer> counts = new ArrayList<>(rankCounts.values());
        counts.sort(Collections.reverseOrder());
        
        if (isFlush && isStraight && hasHighStraight(cards)) return HandType.ROYAL_FLUSH;
        if (isFlush && isStraight) return HandType.STRAIGHT_FLUSH;
        if (counts.get(0) == 4) return HandType.FOUR_OF_KIND;
        if (counts.get(0) == 3 && counts.get(1) >= 2) return HandType.FULL_HOUSE;
        if (isFlush) return HandType.FLUSH;
        if (isStraight) return HandType.STRAIGHT;
        if (counts.get(0) == 3) return HandType.THREE_OF_KIND;
        if (counts.get(0) == 2 && counts.get(1) == 2) return HandType.TWO_PAIR;
        if (counts.get(0) == 2) return HandType.PAIR;
        
        return HandType.HIGH_CARD;
    }
    
    private static boolean checkStraight(List<Card> cards) {
        Set<Integer> ranks = new HashSet<>();
        for (Card card : cards) {
            ranks.add(card.getRank().getValue());
        }
        
        List<Integer> sortedRanks = new ArrayList<>(ranks);
        Collections.sort(sortedRanks);
        
        // Check for regular straights
        for (int i = 0; i <= sortedRanks.size() - 5; i++) {
            boolean straight = true;
            for (int j = 1; j < 5; j++) {
                if (sortedRanks.get(i + j) != sortedRanks.get(i) + j) {
                    straight = false;
                    break;
                }
            }
            if (straight) return true;
        }
        
        // Check for Ace-low straight (A, 2, 3, 4, 5)
        return ranks.contains(14) && ranks.contains(2) && ranks.contains(3) && 
               ranks.contains(4) && ranks.contains(5);
    }
    
    private static boolean hasHighStraight(List<Card> cards) {
        Set<Integer> ranks = new HashSet<>();
        for (Card card : cards) {
            ranks.add(card.getRank().getValue());
        }
        return ranks.contains(10) && ranks.contains(11) && ranks.contains(12) && 
               ranks.contains(13) && ranks.contains(14);
    }
    
    public static double calculateHandEquity(Card hole1, Card hole2, List<Card> community) {
        // Simplified equity calculation - in real application would simulate many hands
        List<Card> allCards = new ArrayList<>();
        allCards.add(hole1);
        allCards.add(hole2);
        allCards.addAll(community);
        
        HandType handType = evaluateHand(allCards);
        
        // Basic equity estimates based on hand type
        switch (handType) {
            case ROYAL_FLUSH: return 1.0;
            case STRAIGHT_FLUSH: return 0.95;
            case FOUR_OF_KIND: return 0.90;
            case FULL_HOUSE: return 0.85;
            case FLUSH: return 0.70;
            case STRAIGHT: return 0.65;
            case THREE_OF_KIND: return 0.55;
            case TWO_PAIR: return 0.45;
            case PAIR: return 0.35;
            default: return 0.25;
        }
    }
}
   // end class HandEvaluator