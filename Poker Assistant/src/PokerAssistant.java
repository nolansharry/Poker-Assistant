


/**
 * 
 * 
 * @author nolan
 * @version 1.0.0 2025-09-06 Initial implementation
 *
 */
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.*;
import java.util.List;

public class PokerAssistant extends JFrame {
    
    // GUI Components
    private JComboBox<Card.Rank> card1Rank, card2Rank;
    private JComboBox<Card.Suit> card1Suit, card2Suit;
    private JComboBox<Card.Rank>[] communityRanks;
    private JComboBox<Card.Suit>[] communityCards;
    private JTextField potSizeField, currentBetField, playersLeftField, stackSizeField;
    private JTextArea adviceArea;
    private JButton analyzeButton, clearButton, nextRoundButton;
    private JRadioButton preflopBtn, flopBtn, turnBtn, riverBtn;
    private JLabel roundStatus, handDisplay, equityDisplay;
    
    @SuppressWarnings("unchecked")
    public PokerAssistant() {
        setTitle("Live Poker Assistant - Real-time Card Input & Analysis");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        
        initializeComponents();
        setupGUI();
        setupEventHandlers();
        
        setSize(1000, 900);
        setLocationRelativeTo(null);
        setResizable(true);
    }
    
    @SuppressWarnings("unchecked")
    private void initializeComponents() {
        // Initialize card selection components
        card1Rank = new JComboBox<>(Card.Rank.values());
        card1Suit = new JComboBox<>(Card.Suit.values());
        card2Rank = new JComboBox<>(Card.Rank.values());
        card2Suit = new JComboBox<>(Card.Suit.values());
        
        // Initialize community card components
        communityRanks = new JComboBox[5];
        communityCards = new JComboBox[5];
        
        for (int i = 0; i < 5; i++) {
            communityRanks[i] = new JComboBox<>(Card.Rank.values());
            communityCards[i] = new JComboBox<>(Card.Suit.values());
            communityRanks[i].setSelectedIndex(-1);
            communityCards[i].setSelectedIndex(-1);
        }
        
        // Initialize input fields
        potSizeField = new JTextField("100", 8);
        currentBetField = new JTextField("0", 8);
        playersLeftField = new JTextField("6", 8);
        stackSizeField = new JTextField("1000", 8);
        
        // Initialize advice area
        adviceArea = new JTextArea(22, 65);
        adviceArea.setEditable(false);
        adviceArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        adviceArea.setBackground(new Color(248, 248, 248));
        adviceArea.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Initialize buttons
        analyzeButton = new JButton("🎯 GET BETTING ADVICE");
        analyzeButton.setBackground(new Color(34, 139, 34));
        analyzeButton.setForeground(Color.WHITE);
        analyzeButton.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        
        clearButton = new JButton("🔄 NEW HAND");
        clearButton.setBackground(new Color(220, 53, 69));
        clearButton.setForeground(Color.WHITE);
        clearButton.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
        
        nextRoundButton = new JButton("➡️ NEXT ROUND");
        nextRoundButton.setBackground(new Color(0, 123, 255));
        nextRoundButton.setForeground(Color.WHITE);
        nextRoundButton.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
        
        // Initialize radio buttons
        preflopBtn = new JRadioButton("Pre-flop", true);
        flopBtn = new JRadioButton("Flop");
        turnBtn = new JRadioButton("Turn");
        riverBtn = new JRadioButton("River");
        
        ButtonGroup stageGroup = new ButtonGroup();
        stageGroup.add(preflopBtn);
        stageGroup.add(flopBtn);
        stageGroup.add(turnBtn);
        stageGroup.add(riverBtn);
        
        // Initialize status labels
        roundStatus = new JLabel("CURRENT ROUND: PRE-FLOP");
        roundStatus.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        roundStatus.setForeground(new Color(0, 100, 0));
        
        handDisplay = new JLabel("Your Hand: Select cards");
        handDisplay.setFont(new Font(Font.MONOSPACED, Font.BOLD, 14));
        
        equityDisplay = new JLabel("Hand Equity: --");
        equityDisplay.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        equityDisplay.setForeground(new Color(0, 0, 150));
    }
    
    private void setupGUI() {
        // Create main panels
        JPanel topPanel = createTopPanel();
        JPanel middlePanel = createMiddlePanel();
        JPanel bottomPanel = createBottomPanel();
        
        // Add to main frame
        add(topPanel, BorderLayout.NORTH);
        add(middlePanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
        
        // Initial setup
        updateCommunityCardsAvailability();
    }
    
    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout());
        
        // Status panel
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 5, 15));
        statusPanel.add(roundStatus, BorderLayout.WEST);
        
        JPanel rightStatus = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightStatus.add(handDisplay);
        rightStatus.add(Box.createHorizontalStrut(20));
        rightStatus.add(equityDisplay);
        statusPanel.add(rightStatus, BorderLayout.EAST);
        
        // Cards and round panel
        JPanel cardsPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        
        // Hole cards
        JPanel holePanel = new JPanel();
        holePanel.setBorder(BorderFactory.createTitledBorder("🂠 YOUR HOLE CARDS"));
        holePanel.add(new JLabel("Card 1:"));
        holePanel.add(card1Rank);
        holePanel.add(card1Suit);
        holePanel.add(Box.createHorizontalStrut(15));
        holePanel.add(new JLabel("Card 2:"));
        holePanel.add(card2Rank);
        holePanel.add(card2Suit);
        
        // Round control
        JPanel roundPanel = new JPanel();
        roundPanel.setBorder(BorderFactory.createTitledBorder("🎲 BETTING ROUND"));
        roundPanel.add(preflopBtn);
        roundPanel.add(flopBtn);
        roundPanel.add(turnBtn);
        roundPanel.add(riverBtn);
        roundPanel.add(Box.createHorizontalStrut(15));
        roundPanel.add(nextRoundButton);
        
        cardsPanel.add(holePanel);
        cardsPanel.add(roundPanel);
        
        topPanel.add(statusPanel, BorderLayout.NORTH);
        topPanel.add(cardsPanel, BorderLayout.CENTER);
        
        return topPanel;
    }
    
    private JPanel createMiddlePanel() {
        JPanel middlePanel = new JPanel(new BorderLayout());
        
        // Community cards
        JPanel communityPanel = new JPanel();
        communityPanel.setBorder(BorderFactory.createTitledBorder("🃏 COMMUNITY CARDS (BOARD)"));
        communityPanel.setLayout(new GridLayout(3, 5, 10, 8));
        
        String[] labels = {"FLOP 1", "FLOP 2", "FLOP 3", "TURN", "RIVER"};
        for (String label : labels) {
            JLabel cardLabel = new JLabel(label, JLabel.CENTER);
            cardLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 10));
            communityPanel.add(cardLabel);
        }
        
        for (int i = 0; i < 5; i++) {
            communityPanel.add(communityRanks[i]);
        }
        
        for (int i = 0; i < 5; i++) {
            communityPanel.add(communityCards[i]);
        }
        
        // Betting info
        JPanel bettingPanel = new JPanel(new GridBagLayout());
        bettingPanel.setBorder(BorderFactory.createTitledBorder("💰 CURRENT BETTING SITUATION"));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Add betting fields
        gbc.gridx = 0; gbc.gridy = 0;
        bettingPanel.add(new JLabel("💵 Pot Size: $"), gbc);
        gbc.gridx = 1;
        bettingPanel.add(potSizeField, gbc);
        
        gbc.gridx = 2; gbc.gridy = 0;
        bettingPanel.add(new JLabel("🎯 Bet to Call: $"), gbc);
        gbc.gridx = 3;
        bettingPanel.add(currentBetField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        bettingPanel.add(new JLabel("👥 Players in Hand:"), gbc);
        gbc.gridx = 1;
        bettingPanel.add(playersLeftField, gbc);
        
        gbc.gridx = 2; gbc.gridy = 1;
        bettingPanel.add(new JLabel("💳 Your Stack: $"), gbc);
        gbc.gridx = 3;
        bettingPanel.add(stackSizeField, gbc);
        
        middlePanel.add(communityPanel, BorderLayout.NORTH);
        middlePanel.add(bettingPanel, BorderLayout.CENTER);
        
        return middlePanel;
    }
    
    private JPanel createBottomPanel() {
        JPanel bottomPanel = new JPanel(new BorderLayout());
        
        // Action buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(analyzeButton);
        buttonPanel.add(Box.createHorizontalStrut(20));
        buttonPanel.add(clearButton);
        
        // Advice area
        JPanel advicePanel = new JPanel(new BorderLayout());
        advicePanel.setBorder(BorderFactory.createTitledBorder("📊 BETTING STRATEGY & ANALYSIS"));
        JScrollPane scrollPane = new JScrollPane(adviceArea);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        advicePanel.add(scrollPane, BorderLayout.CENTER);
        
        bottomPanel.add(buttonPanel, BorderLayout.NORTH);
        bottomPanel.add(advicePanel, BorderLayout.CENTER);
        
        return bottomPanel;
    }
    
    private void setupEventHandlers() {
        analyzeButton.addActionListener(e -> analyzeCurrentSituation());
        
        clearButton.addActionListener(e -> {
            int result = JOptionPane.showConfirmDialog(this, 
                "Start a new hand? This will clear all current data.", 
                "New Hand Confirmation", JOptionPane.YES_NO_OPTION);
            if (result == JOptionPane.YES_OPTION) {
                startNewHand();
            }
        });
        
        nextRoundButton.addActionListener(e -> advanceToNextRound());
        
        // Stage change handlers
        ActionListener stageListener = e -> {
            updateCommunityCardsAvailability();
            updateDisplays();
        };
        
        preflopBtn.addActionListener(stageListener);
        flopBtn.addActionListener(stageListener);
        turnBtn.addActionListener(stageListener);
        riverBtn.addActionListener(stageListener);
        
        // Card change handlers
        ActionListener cardChangeListener = e -> updateDisplays();
        card1Rank.addActionListener(cardChangeListener);
        card1Suit.addActionListener(cardChangeListener);
        card2Rank.addActionListener(cardChangeListener);
        card2Suit.addActionListener(cardChangeListener);
        
        // Community card handlers
        for (int i = 0; i < 5; i++) {
            communityRanks[i].addActionListener(cardChangeListener);
            communityCards[i].addActionListener(cardChangeListener);
        }
    }
    
    private void updateDisplays() {
        updateRoundStatus();
        updateHandDisplay();
        updateEquityDisplay();
    }
    
    private void updateRoundStatus() {
        String status = "CURRENT ROUND: ";
        if (preflopBtn.isSelected()) status += "PRE-FLOP";
        else if (flopBtn.isSelected()) status += "FLOP";
        else if (turnBtn.isSelected()) status += "TURN";
        else if (riverBtn.isSelected()) status += "RIVER";
        
        roundStatus.setText(status);
    }
    
    private void updateHandDisplay() {
        try {
            Card hole1 = new Card((Card.Rank) card1Rank.getSelectedItem(), 
                                (Card.Suit) card1Suit.getSelectedItem());
            Card hole2 = new Card((Card.Rank) card2Rank.getSelectedItem(), 
                                (Card.Suit) card2Suit.getSelectedItem());
            
            String display = "Your Hand: " + hole1 + " " + hole2;
            
            if (hole1.getRank() == hole2.getRank()) {
                display += " (PAIR)";
            } else if (hole1.getSuit() == hole2.getSuit()) {
                display += " (SUITED)";
            }
            
            handDisplay.setText(display);
            
        } catch (Exception e) {
            handDisplay.setText("Your Hand: Select cards");
        }
    }
    
    private void updateEquityDisplay() {
        try {
            Card hole1 = new Card((Card.Rank) card1Rank.getSelectedItem(), 
                                (Card.Suit) card1Suit.getSelectedItem());
            Card hole2 = new Card((Card.Rank) card2Rank.getSelectedItem(), 
                                (Card.Suit) card2Suit.getSelectedItem());
            
            List<Card> community = getCommunityCards();
            double equity = HandEvaluator.calculateHandEquity(hole1, hole2, community);
            
            equityDisplay.setText(String.format("Hand Equity: %.1f%%", equity * 100));
            
        } catch (Exception e) {
            equityDisplay.setText("Hand Equity: --");
        }
    }
    
    private void updateCommunityCardsAvailability() {
        int enabledCards = 0;
        if (flopBtn.isSelected()) enabledCards = 3;
        else if (turnBtn.isSelected()) enabledCards = 4;
        else if (riverBtn.isSelected()) enabledCards = 5;
        
        for (int i = 0; i < 5; i++) {
            boolean enabled = i < enabledCards;
            communityRanks[i].setEnabled(enabled);
            communityCards[i].setEnabled(enabled);
            
            Color bgColor = enabled ? Color.WHITE : new Color(245, 245, 245);
            communityRanks[i].setBackground(bgColor);
            communityCards[i].setBackground(bgColor);
            
            if (!enabled) {
                communityRanks[i].setSelectedIndex(-1);
                communityCards[i].setSelectedIndex(-1);
            }
        }
    }
    
    private void advanceToNextRound() {
        if (preflopBtn.isSelected()) {
            flopBtn.setSelected(true);
            showRoundTransitionMessage("FLOP", "Enter the 3 flop cards and update betting information.");
        } else if (flopBtn.isSelected()) {
            turnBtn.setSelected(true);
            showRoundTransitionMessage("TURN", "Enter the turn card and update betting information.");
        } else if (turnBtn.isSelected()) {
            riverBtn.setSelected(true);
            showRoundTransitionMessage("RIVER", "Enter the river card and update betting information.");
        } else {
            JOptionPane.showMessageDialog(this, 
                "River is the final betting round.\n" +
                "Click 'NEW HAND' to start a fresh hand.", 
                "Final Round", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        updateCommunityCardsAvailability();
        updateDisplays();
        
        // Clear advice and prompt for new analysis
        adviceArea.setText("🔄 ROUND ADVANCED!\n\n" +
                          "📝 TO DO:\n" +
                          "1. Enter the new community cards above\n" +
                          "2. Update pot size and current bet amounts\n" +
                          "3. Update number of remaining players\n" +
                          "4. Click 'GET BETTING ADVICE' for updated strategy\n\n" +
                          "💡 TIP: Betting strategy changes significantly with each new card!");
    }
    
    private void showRoundTransitionMessage(String roundName, String instructions) {
        JOptionPane.showMessageDialog(this, 
            "🎯 Advancing to " + roundName + "!\n\n" + instructions, 
            roundName + " Round", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void startNewHand() {
        // Reset all cards
        card1Rank.setSelectedIndex(0);
        card1Suit.setSelectedIndex(0);
        card2Rank.setSelectedIndex(0);
        card2Suit.setSelectedIndex(0);
        
        for (int i = 0; i < 5; i++) {
            communityRanks[i].setSelectedIndex(-1);
            communityCards[i].setSelectedIndex(-1);
        }
        
        // Reset betting information
        potSizeField.setText("100");
        currentBetField.setText("0");
        playersLeftField.setText("6");
        stackSizeField.setText("1000");
        
        // Reset to pre-flop
        preflopBtn.setSelected(true);
        updateCommunityCardsAvailability();
        updateDisplays();
        
        // Show welcome message
        adviceArea.setText("🎉 NEW HAND STARTED!\n\n" +
                          "🚀 QUICK START GUIDE:\n" +
                          "1. 🂠 Select your two hole cards above\n" +
                          "2. 💰 Update pot size and betting amounts if needed\n" +
                          "3. 👥 Set number of players still in the hand\n" +
                          "4. 🎯 Click 'GET BETTING ADVICE' for pre-flop strategy\n" +
                          "5. ➡️ Use 'NEXT ROUND' to advance through flop/turn/river\n\n" +
                          "💡 PRO TIP: The advisor analyzes pot odds, hand strength,\n" +
                          "    and position to give you optimal betting decisions!\n\n" +
                          "🃏 Ready to dominate the table? Let's analyze your hand!");
    }
    
    private List<Card> getCommunityCards() {
        List<Card> community = new ArrayList<>();
        
        int numCards = 0;
        if (flopBtn.isSelected()) numCards = 3;
        else if (turnBtn.isSelected()) numCards = 4;
        else if (riverBtn.isSelected()) numCards = 5;
        
        for (int i = 0; i < numCards; i++) {
            if (communityRanks[i].getSelectedIndex() >= 0 && 
                communityCards[i].getSelectedIndex() >= 0) {
                community.add(new Card(
                    (Card.Rank) communityRanks[i].getSelectedItem(),
                    (Card.Suit) communityCards[i].getSelectedItem()
                ));
            }
        }
        
        return community;
    }
    
    private boolean isValidInput() {
        try {
            int pot = Integer.parseInt(potSizeField.getText());
            int bet = Integer.parseInt(currentBetField.getText());
            int players = Integer.parseInt(playersLeftField.getText());
            int stack = Integer.parseInt(stackSizeField.getText());
            
            return pot > 0 && bet >= 0 && players > 0 && stack > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    private void analyzeCurrentSituation() {
        if (!isValidInput()) {
            adviceArea.setText("❌ INPUT ERROR\n\n" +
                             "Please ensure all fields contain valid numbers:\n" +
                             "• Pot size must be greater than 0\n" +
                             "• Current bet must be 0 or greater\n" +
                             "• Players must be greater than 0\n" +
                             "• Stack size must be greater than 0");
            return;
        }
        
        try {
            // Get cards and betting info
            Card hole1 = new Card((Card.Rank) card1Rank.getSelectedItem(), 
                                (Card.Suit) card1Suit.getSelectedItem());
            Card hole2 = new Card((Card.Rank) card2Rank.getSelectedItem(), 
                                (Card.Suit) card2Suit.getSelectedItem());
            
            List<Card> community = getCommunityCards();
            
            int pot = Integer.parseInt(potSizeField.getText());
            int currentBet = Integer.parseInt(currentBetField.getText());
            int playersLeft = Integer.parseInt(playersLeftField.getText());
            int stack = Integer.parseInt(stackSizeField.getText());
            
            // Generate comprehensive advice
            String advice = generateComprehensiveAdvice(hole1, hole2, community, 
                                                      pot, currentBet, playersLeft, stack);
            adviceArea.setText(advice);
            
        } catch (Exception e) {
            adviceArea.setText("❌ ANALYSIS ERROR\n\n" +
                             "Please check that all inputs are filled correctly.\n" +
                             "Make sure you've selected valid cards and entered numeric values.");
        }
    }
    
    private String generateComprehensiveAdvice(Card hole1, Card hole2, List<Card> community, 
                                             int pot, int currentBet, int playersLeft, int stack) {
        StringBuilder advice = new StringBuilder();
        
        // Header with current situation
        advice.append("╔═══════════════════════════════════════════════════════════╗\n");
        advice.append("║              🎯 POKER BETTING ADVISOR 🎯                  ║\n");
        advice.append("╚═══════════════════════════════════════════════════════════╝\n\n");
        
        // Current hand display
        advice.append("🂠 YOUR CARDS: ").append(hole1).append(" ").append(hole2);
        
        if (hole1.getRank() == hole2.getRank()) {
            advice.append(" (POCKET PAIR!)");
        } else if (hole1.getSuit() == hole2.getSuit()) {
            advice.append(" (SUITED)");
        } else if (Math.abs(hole1.getRank().getValue() - hole2.getRank().getValue()) <= 1) {
            advice.append(" (CONNECTED)");
        }
        advice.append("\n");
        
        // Community cards if available
        if (!community.isEmpty()) {
            advice.append("🃏 BOARD: ");
            for (int i = 0; i < community.size(); i++) {
                advice.append(community.get(i));
                if (i < community.size() - 1) advice.append(" ");
            }
            advice.append("\n");
        }
        
        // Round and betting info
        String currentRound = getCurrentRound();
        advice.append("🎲 ROUND: ").append(currentRound).append("\n");
        advice.append("💰 POT: $").append(pot).append(" | TO CALL: $").append(currentBet);
        advice.append(" | PLAYERS: ").append(playersLeft).append(" | STACK: $").append(stack).append("\n");
        
        // Pot odds calculation
        if (currentBet > 0) {
            double potOdds = (double) pot / currentBet;
            advice.append("📊 POT ODDS: ").append(String.format("%.1f:1", potOdds))
                   .append(" (Getting $").append(String.format("%.1f", potOdds))
                   .append(" for every $1 you call)\n");
        }
        
        // Hand evaluation for post-flop
        if (!community.isEmpty()) {
            List<Card> allCards = new ArrayList<>();
            allCards.add(hole1);
            allCards.add(hole2);
            allCards.addAll(community);
            
            HandType handType = HandEvaluator.evaluateHand(allCards);
            double equity = HandEvaluator.calculateHandEquity(hole1, hole2, community);
            
            advice.append("🏆 CURRENT HAND: ").append(handType).append("\n");
            advice.append("📈 HAND EQUITY: ").append(String.format("%.1f%%", equity * 100)).append("\n");
        }
        
        advice.append("\n══════════════════ 🎯 RECOMMENDATION 🎯 ═══════════════════\n");
        
        // Generate specific advice based on round
        if (preflopBtn.isSelected()) {
            advice.append(generatePreflopAdvice(hole1, hole2, currentBet, pot, playersLeft, stack));
        } else {
            advice.append(generatePostflopAdvice(hole1, hole2, community, currentBet, pot, playersLeft, stack));
        }
        
        // Additional strategic notes
        advice.append("\n═══════════════════ 📚 STRATEGIC NOTES 📚 ═══════════════════\n");
        advice.append(generateStrategicNotes(hole1, hole2, community, currentBet, pot, playersLeft, stack));
        
        advice.append("\n════════════════════════════════════════════════════════════");
        
        return advice.toString();
    }
    
    private String getCurrentRound() {
        if (preflopBtn.isSelected()) return "PRE-FLOP";
        else if (flopBtn.isSelected()) return "FLOP";
        else if (turnBtn.isSelected()) return "TURN";
        else if (riverBtn.isSelected()) return "RIVER";
        return "UNKNOWN";
    }
    
    private String generatePreflopAdvice(Card hole1, Card hole2, int currentBet, int pot, int playersLeft, int stack) {
        StringBuilder advice = new StringBuilder();
        
        // Evaluate hand strength
        PokerStrategy.HandStrength strength = PokerStrategy.evaluatePreflopHand(hole1, hole2, playersLeft);
        
        // Get strategic advice
        String strategicAdvice = PokerStrategy.generateBettingAdvice(
            strength, currentBet, pot, stack, playersLeft, "PREFLOP"
        );
        
        advice.append(strategicAdvice);
        
        // Add position-specific advice
        advice.append("\n💡 POSITION CONSIDERATIONS:\n");
        if (playersLeft >= 7) {
            advice.append("   🔴 Early Position - Play tight, only strong hands\n");
        } else if (playersLeft >= 4) {
            advice.append("   🟡 Middle Position - Standard ranges apply\n");
        } else {
            advice.append("   🟢 Late Position - Can play wider range of hands\n");
        }
        
        return advice.toString();
    }
    
    private String generatePostflopAdvice(Card hole1, Card hole2, List<Card> community, 
                                        int currentBet, int pot, int playersLeft, int stack) {
        StringBuilder advice = new StringBuilder();
        
        List<Card> allCards = new ArrayList<>();
        allCards.add(hole1);
        allCards.add(hole2);
        allCards.addAll(community);
        
        HandType handType = HandEvaluator.evaluateHand(allCards);
        double equity = HandEvaluator.calculateHandEquity(hole1, hole2, community);
        
        // Determine hand strength category
        String handStrengthCategory;
        if (handType.getStrength() >= 7) {
            handStrengthCategory = "VERY STRONG";
        } else if (handType.getStrength() >= 5) {
            handStrengthCategory = "STRONG";
        } else if (handType.getStrength() >= 3) {
            handStrengthCategory = "DECENT";
        } else {
            handStrengthCategory = "WEAK";
        }
        
        advice.append("🎯 HAND CATEGORY: ").append(handStrengthCategory).append("\n");
        advice.append("🏆 MADE HAND: ").append(handType).append("\n");
        advice.append("📊 WIN PROBABILITY: ~").append(String.format("%.0f%%", equity * 100)).append("\n\n");
        
        // Betting advice based on hand strength
        advice.append("💡 RECOMMENDED ACTION:\n");
        
        if (currentBet == 0) {
            // No bet to us
            if (handType.getStrength() >= 6) {
                int betSize = Math.max(pot * 3 / 4, pot / 2);
                advice.append("✅ BET $").append(betSize).append(" (Value bet with strong hand)\n");
            } else if (handType.getStrength() >= 3) {
                int betSize = pot / 2;
                advice.append("✅ BET $").append(betSize).append(" or CHECK (Medium strength)\n");
            } else {
                advice.append("🟡 CHECK (Control pot size with weak hand)\n");
            }
        } else {
            // Facing a bet
            double potOdds = (double) pot / currentBet;
            double impliedOdds = potOdds + ((double) (stack - currentBet) / currentBet);
            
            if (handType.getStrength() >= 6) {
                advice.append("✅ CALL or RAISE to $").append(currentBet * 2).append(" (Strong hand)\n");
            } else if (handType.getStrength() >= 3) {
                if (potOdds >= 2.5) {
                    advice.append("✅ CALL (Good pot odds for decent hand)\n");
                } else {
                    advice.append("🤔 CALL/FOLD (Marginal decision)\n");
                }
            } else {
                if (potOdds >= 4.0 && equity >= 0.25) {
                    advice.append("🟡 CALL (Drawing hand with good odds)\n");
                } else {
                    advice.append("❌ FOLD (Insufficient odds for weak hand)\n");
                }
            }
            
            advice.append("📊 Current pot odds: ").append(String.format("%.1f:1", potOdds)).append("\n");
            advice.append("📈 Implied odds: ").append(String.format("%.1f:1", impliedOdds)).append("\n");
        }
        
        return advice.toString();
    }
    
    private String generateStrategicNotes(Card hole1, Card hole2, List<Card> community, 
                                        int currentBet, int pot, int playersLeft, int stack) {
        StringBuilder notes = new StringBuilder();
        
        // Stack-to-pot ratio advice
        double stackToPotRatio = (double) stack / pot;
        
        if (stackToPotRatio < 2) {
            notes.append("⚠️  SHALLOW STACK: Consider all-in with decent hands\n");
        } else if (stackToPotRatio > 20) {
            notes.append("💰 DEEP STACK: Play for implied odds, avoid marginal spots\n");
        }
        
        // Player count considerations
        if (playersLeft <= 3) {
            notes.append("👥 FEW PLAYERS: Can play more aggressively, wider ranges\n");
        } else if (playersLeft >= 6) {
            notes.append("👥 MANY PLAYERS: Tighten up, someone likely has a strong hand\n");
        }
        
        // Betting pattern analysis
        double betToPotRatio = currentBet > 0 ? (double) currentBet / pot : 0;
        if (betToPotRatio > 1.0) {
            notes.append("🔥 OVERBET: Opponent likely polarized (very strong or bluff)\n");
        } else if (betToPotRatio < 0.3 && currentBet > 0) {
            notes.append("🎣 SMALL BET: Could be value bet or inducing action\n");
        }
        
        // Draw potential (post-flop only)
        if (!community.isEmpty() && community.size() < 5) {
            notes.append("🎲 DRAWS: Consider flush/straight possibilities on future cards\n");
        }
        
        return notes.toString();
    }
    
    // Main method to run the application
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getLookAndFeel());
            } catch (Exception e) {
                // Use default look and feel
            }
            
            new PokerAssistant().setVisible(true);
        });
    }
}
   // end class PokerAssistant