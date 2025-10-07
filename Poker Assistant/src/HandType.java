


/**
 * 
 * 
 * @author nolan
 * @version 1.0.0 2025-09-06 Initial implementation
 *
 */
// HandType.java
public enum HandType {
    HIGH_CARD(1, "High Card"), 
    PAIR(2, "Pair"), 
    TWO_PAIR(3, "Two Pair"), 
    THREE_OF_KIND(4, "Three of a Kind"), 
    STRAIGHT(5, "Straight"),
    FLUSH(6, "Flush"), 
    FULL_HOUSE(7, "Full House"), 
    FOUR_OF_KIND(8, "Four of a Kind"), 
    STRAIGHT_FLUSH(9, "Straight Flush"), 
    ROYAL_FLUSH(10, "Royal Flush");
    
    private final int strength;
    private final String name;
    
    HandType(int strength, String name) { 
        this.strength = strength; 
        this.name = name; 
    }
    
    public int getStrength() { return strength; }
    public String getName() { return name; }
    
    @Override
    public String toString() { return name; }
}
   // end class HandType