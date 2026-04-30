import java.util.*;

public class Highsuit {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Ask for the number of players
        int numPlayers = 0;
        while (numPlayers < 1 || numPlayers > 2) {
            System.out.print("How many players? (1-2, 2 players if playing with Computer): ");
            numPlayers = scanner.nextInt();
        }

        scanner.nextLine(); // Consume newline left-over

        // Get player names
        String[] playerNames = new String[numPlayers];
        for (int i = 0; i < numPlayers; i++) {
            System.out.print("Enter name for Player " + (i + 1) + " (type 'Computer' for an AI player): ");
            playerNames[i] = scanner.nextLine();
        }

        // Choose bonus suit for each player
        String[] bonusSuits = new String[numPlayers];
        for (int i = 0; i < numPlayers; i++) {
            if (playerNames[i].equalsIgnoreCase("Computer")) {
                bonusSuits[i] = "spades";
                System.out.println("Computer's bonus suit is Spades.");
            } else {
                while (true) {
                    System.out.print(playerNames[i]
                            + ", choose your bonus suit (clubs, diamonds, hearts, spades): ");
                    String choice = scanner.nextLine().trim().toLowerCase();
                    if (choice.equals("clubs") || choice.equals("diamonds")
                            || choice.equals("hearts") || choice.equals("spades")) {
                        bonusSuits[i] = choice;
                        break;
                    } else {
                        System.out.println("Invalid suit. Please type clubs, diamonds, hearts, or spades.");
                    }
                }
            }
        }

        // Ask for the number of games
        System.out.print("Enter the number of rounds to be played (1-3): ");
        int numGames = scanner.nextInt();
        scanner.nextLine(); // Consume newline

        // Initialize total scores for each player
        double[] totalScores = new double[numPlayers];       // includes everything
        double[] totalBonusScores = new double[numPlayers];  // ONLY bonus-suit bonus points

        // Play the selected number of games
        for (int game = 1; game <= numGames; game++) {
            System.out.println("\n--- Game " + game + " ---");

            // A replay log to store the details of each round for this game
            List<String> replayLog = new ArrayList<>();

            // Create and shuffle a new deck of cards for each game
            List<Card> deck = createDeck();
            Collections.shuffle(deck);

            // Deal 5 cards to each player
            List<List<Card>> hands = new ArrayList<>();
            for (int i = 0; i < numPlayers; i++) {
                hands.add(new ArrayList<>(deck.subList(i * 5, (i + 1) * 5)));
            }

            // Remove dealt cards from the deck
            List<Card> remainingDeck = new ArrayList<>(deck.subList(numPlayers * 5, deck.size()));

            // Initialize scores for the current game
            double[] gameScores = new double[numPlayers];       // base + bonuses
            double[] bonusGameScores = new double[numPlayers];  // ONLY bonus-suit bonuses

            // Single round per game
            if (remainingDeck.size() >= numPlayers) {
                replayLog.add("\n--- New Round ---");
                System.out.println("\n--- Current Round ---");

                List<Integer> playersWith21 = new ArrayList<>();

                for (int i = 0; i < numPlayers; i++) {
                    // We'll build a small string log for each player's actions this round
                    StringBuilder roundActions = new StringBuilder();

                    List<Card> hand = hands.get(i);

                    // Show player's name and hand
                    roundActions.append(playerNames[i]).append("'s hand:\n");
                    for (Card card : hand) {
                        roundActions.append(card).append("\n");
                    }

                    System.out.println(playerNames[i] + "'s hand:");
                    for (Card card : hand) {
                        System.out.println(card);
                    }

                    // If this is the computer player
                    if (playerNames[i].equalsIgnoreCase("Computer")) {
                        int bestCardToSwap = getBestCardToSwap(hand, remainingDeck);
                        if (bestCardToSwap != -1) {
                            Card newCard = remainingDeck.remove(0);
                            Card swappedCard = hand.set(bestCardToSwap, newCard);
                            String action = "Computer swapped " + swappedCard + " for " + newCard;
                            System.out.println(action);
                            roundActions.append(action).append("\n");
                        } else {
                            String action = "Computer decided not to swap any card.";
                            System.out.println(action);
                            roundActions.append(action).append("\n");
                        }
                    }
                    // If this is a human player
                    else {
                        System.out.print(playerNames[i] + ", do you want to swap a card? (yes/no): ");
                        String response = scanner.nextLine().trim().toLowerCase();

                        if (response.equals("yes")) {
                            String action = playerNames[i] + " chose to swap a card.";
                            roundActions.append(action).append("\n");

                            // Display current hand and let the player choose a card to swap
                            System.out.println("Your hand: ");
                            for (int j = 0; j < hand.size(); j++) {
                                System.out.println((j + 1) + ". " + hand.get(j));
                            }
                            System.out.print("Enter the number of the card to swap (1-5): ");
                            int cardToSwap = scanner.nextInt() - 1;
                            scanner.nextLine(); // Consume newline

                            // Draw a new card from the remaining deck
                            if (!remainingDeck.isEmpty()) {
                                Card newCard = remainingDeck.remove(0);
                                Card swappedCard = hand.set(cardToSwap, newCard);
                                String swapInfo = "You swapped " + swappedCard + " for " + newCard;
                                System.out.println(swapInfo);
                                roundActions.append(swapInfo).append("\n");
                            } else {
                                String swapInfo = "No more cards left in the deck to swap.";
                                System.out.println(swapInfo);
                                roundActions.append(swapInfo).append("\n");
                            }
                        } else {
                            String action = playerNames[i] + " decided not to swap any card.";
                            roundActions.append(action).append("\n");
                        }
                    }

                    // Display updated hand
                    System.out.println("Updated hand:");
                    roundActions.append("Updated hand:\n");
                    for (Card card : hand) {
                        System.out.println(card);
                        roundActions.append(card).append("\n");
                    }
                    System.out.println();

                    // --------- SCORING WITH BONUS SUIT (base + separate bonus) ----------

                    // Base maximum suit score (no bonus suit)
                    int baseMaxSuitScore = calculateMaxSuitScore(hand);

                    // Get base suit scores
                    int[] baseSuitScores = calculateSuitScores(hand);

                    // Find which suit index is this player's bonus suit
                    int bonusIndex = suitStringToIndex(bonusSuits[i]);

                    int bonusThisRound = 0;

                    if (bonusIndex != -1) {
                        // Copy base scores, apply +5 to the bonus suit for comparison
                        int[] tempScores = Arrays.copyOf(baseSuitScores, baseSuitScores.length);
                        tempScores[bonusIndex] += 5;
                        bonusThisRound += 5; // +5 for choosing a bonus suit this round

                        int tempMax = Arrays.stream(tempScores).max().orElse(0);
                        if (tempScores[bonusIndex] == tempMax) {
                            // Bonus suit ends up highest -> extra +5
                            bonusThisRound += 5;
                        }
                    }

                    int roundTotalScore = baseMaxSuitScore + bonusThisRound;

                    System.out.println(playerNames[i] + "'s base maximum suit score: " + baseMaxSuitScore);
                    System.out.println(playerNames[i] + "'s bonus points this round: " + bonusThisRound);
                    System.out.println(playerNames[i] + "'s total score this round: " + roundTotalScore);

                    roundActions.append(playerNames[i])
                            .append("'s base maximum suit score: ")
                            .append(baseMaxSuitScore)
                            .append("\n")
                            .append(playerNames[i])
                            .append("'s bonus points this round: ")
                            .append(bonusThisRound)
                            .append("\n")
                            .append(playerNames[i])
                            .append("'s total score this round: ")
                            .append(roundTotalScore)
                            .append("\n");

                    gameScores[i] += roundTotalScore;
                    bonusGameScores[i] += bonusThisRound;

                    if (baseMaxSuitScore == 21) {
                        playersWith21.add(i);
                    }

                    // Add this player's actions to the replay log
                    replayLog.add(roundActions.toString());
                }

                // Award points if any player scored 21
                if (!playersWith21.isEmpty()) {
                    double pointsPerPlayer = 1.0 / playersWith21.size();
                    for (int playerIndex : playersWith21) {
                        gameScores[playerIndex] += pointsPerPlayer;
                        // note: these 21-points are treated as base score, not "bonus suit" score
                    }
                    System.out.println("\nPoints awarded for this round: "
                            + pointsPerPlayer + " per player with 21.");
                } else {
                    System.out.println("\nNo player scored 21 this round.");
                }

                // **Check for Royal Straight** (10, Jack, Queen, King, Ace)
                for (int i = 0; i < numPlayers; i++) {
                    if (hasRoyalStraight(hands.get(i))) {
                        gameScores[i] += 10; // 10-point bonus (treated as base score)
                        System.out.println(playerNames[i]
                                + " has a Royal Straight (10, Jack, Queen, King, Ace) and receives 10 bonus points!");
                    }
                }
            }

            // Add current game scores to total scores
            for (int i = 0; i < numPlayers; i++) {
                totalScores[i] += gameScores[i];         // full score
                totalBonusScores[i] += bonusGameScores[i]; // only bonus-suit points
            }

            // After this game finishes, offer a replay of the rounds
            System.out.print("Would you like to view a replay of this game? (yes/no): ");
            String replayResponse = scanner.nextLine().trim().toLowerCase();
            if (replayResponse.equals("yes")) {
                System.out.println("\n--- Replay of Game " + game + " ---");
                for (String logEntry : replayLog) {
                    System.out.println(logEntry);
                }
            }
        }

        // Display final results sorted by total score
        System.out.println("\n--- Final Scores After All Games ---");
        List<PlayerScore> playerScores = new ArrayList<>();
        for (int i = 0; i < numPlayers; i++) {
            playerScores.add(new PlayerScore(playerNames[i], totalScores[i], totalBonusScores[i]));
        }
        playerScores.sort((a, b) -> Double.compare(b.totalScore, a.totalScore));

        for (PlayerScore ps : playerScores) {
            double baseScore = ps.totalScore - ps.bonusScore; // everything except bonus-suit points
            System.out.printf("%s - Base: %.2f | Bonus: %.2f | Total: %.2f%n",
                    ps.name, baseScore, ps.bonusScore, ps.totalScore);
        }
    }

    // -------------------------------------------------------------------------
    // Helper Methods / Classes
    // -------------------------------------------------------------------------

    // Helper class for sorting players by score
    private static class PlayerScore {
        String name;
        double totalScore;
        double bonusScore;

        PlayerScore(String name, double totalScore, double bonusScore) {
            this.name = name;
            this.totalScore = totalScore;
            this.bonusScore = bonusScore;
        }
    }

    // Creates a full deck of 52 cards
    private static List<Card> createDeck() {
        List<Card> deck = new ArrayList<>();
        for (int suit = 0; suit < 4; suit++) {
            for (int rank = 0; rank < 13; rank++) {
                deck.add(new Card(rank, suit));
            }
        }
        return deck;
    }

    // Returns suit scores for each suit (0=Clubs,1=Diamonds,2=Hearts,3=Spades)
    private static int[] calculateSuitScores(List<Card> hand) {
        int[] suitScores = new int[4]; // Scores for Clubs, Diamonds, Hearts, Spades

        for (Card card : hand) {
            int rank = card.getRankValue();
            int suit = card.getSuitValue();

            // Calculate card value:
            // Ace (rank==12) can be 1 or 11
            // Face cards (Jack, Queen, King => rank 9..11) are 10
            // Number cards add rank + 2
            if (rank == 12) { // Ace
                suitScores[suit] += 11;
            } else if (rank >= 8 && rank <= 11) { // 8-> '10', 9-> 'Jack', ...
                suitScores[suit] += 10;
            } else {
                suitScores[suit] += rank + 2;
            }
        }

        // Adjust Aces if over 21
        for (int suit = 0; suit < 4; suit++) {
            int score = suitScores[suit];
            if (score > 21) {
                // Try converting Aces from 11 to 1
                for (Card card : hand) {
                    if (card.getRankValue() == 12 && score > 21) {
                        score -= 10;
                    }
                }
                suitScores[suit] = score;
            }
        }

        return suitScores;
    }

    // Calculates the maximum score achievable from a single suit (no bonus suit logic)
    private static int calculateMaxSuitScore(List<Card> hand) {
        int[] suitScores = calculateSuitScores(hand);
        return Arrays.stream(suitScores).max().orElse(0);
    }

    // Map bonus suit string to suit index
    private static int suitStringToIndex(String suit) {
        if (suit == null) return -1;
        suit = suit.toLowerCase();
        switch (suit) {
            case "clubs":
                return 0;
            case "diamonds":
                return 1;
            case "hearts":
                return 2;
            case "spades":
                return 3;
            default:
                return -1;
        }
    }

    // Checks if the player's 5-card hand has 10, J, Q, K, A (one each)
    private static boolean hasRoyalStraight(List<Card> hand) {
        // Ranks for 10, Jack, Queen, King, Ace => 8, 9, 10, 11, 12
        // We'll collect the rank values in a set and compare
        Set<Integer> rankSet = new HashSet<>();
        for (Card c : hand) {
            rankSet.add(c.getRankValue());
        }
        return rankSet.contains(8)
                && rankSet.contains(9)
                && rankSet.contains(10)
                && rankSet.contains(11)
                && rankSet.contains(12);
    }

    // Determines the best card to swap for the computer
    private static int getBestCardToSwap(List<Card> hand, List<Card> remainingDeck) {
        int bestCardToSwap = -1;
        int currentMaxSuitScore = calculateMaxSuitScore(hand);

        for (int i = 0; i < hand.size(); i++) {
            if (!remainingDeck.isEmpty()) {
                List<Card> testHand = new ArrayList<>(hand);
                testHand.set(i, remainingDeck.get(0)); // Temporarily swap
                int newScore = calculateMaxSuitScore(testHand);

                if (newScore > currentMaxSuitScore) {
                    currentMaxSuitScore = newScore;
                    bestCardToSwap = i;
                }
            }
        }
        return bestCardToSwap;
    }
}
