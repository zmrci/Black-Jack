import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final String POINTS_FILE = "nyeresegek.txt";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int points = readPointsFromFile();

        while (points > 0) {
            System.out.println("You have " + points + " points.");
            System.out.print("Enter your bet: ");
            int bet = scanner.nextInt();
            scanner.nextLine();

            if (bet > points) {
                System.out.println("You cannot bet more points than you have.");
                continue;
            }

            List<String> deck = createDeck();
            Collections.shuffle(deck);

            List<String> playerHand = new ArrayList<>();
            List<String> dealerHand = new ArrayList<>();

            playerHand.add(deck.remove(0));
            playerHand.add(deck.remove(0));
            dealerHand.add(deck.remove(0));
            dealerHand.add(deck.remove(0));

            System.out.println("Your hand: " + playerHand + " (Total: " + calculateHandValue(playerHand) + ")");
            System.out.println("Dealer's hand: [" + dealerHand.get(0) + ", ?]");

            while (true) {
                System.out.print("Do you want to hit or stand? (h/s): ");
                String action = scanner.nextLine();
                if (action.equalsIgnoreCase("h")) {
                    playerHand.add(deck.remove(0));
                    System.out.println("Your hand: " + playerHand + " (Total: " + calculateHandValue(playerHand) + ")");
                    if (calculateHandValue(playerHand) > 21) {
                        System.out.println("You bust! Dealer wins.");
                        points -= bet;
                        break;
                    }
                } else if (action.equalsIgnoreCase("s")) {
                    break;
                } else {
                    System.out.println("Invalid input. Please enter 'h' to hit or 's' to stand.");
                }
            }

            if (calculateHandValue(playerHand) <= 21) {
                System.out.println("Dealer's hand: " + dealerHand + " (Total: " + calculateHandValue(dealerHand) + ")");
                while (calculateHandValue(dealerHand) < 17) {
                    dealerHand.add(deck.remove(0));
                    System.out.println("Dealer's hand: " + dealerHand + " (Total: " + calculateHandValue(dealerHand) + ")");
                }

                int playerTotal = calculateHandValue(playerHand);
                int dealerTotal = calculateHandValue(dealerHand);

                if (dealerTotal > 21 || playerTotal > dealerTotal) {
                    System.out.println("You win!");
                    points += bet;
                } else if (playerTotal < dealerTotal) {
                    System.out.println("Dealer wins!");
                    points -= bet;
                } else {
                    System.out.println("It's a tie!");
                }
            }

            if (points > 0) {
                System.out.print("Do you want to play again? (y/n): ");
                String playAgain = scanner.nextLine();
                if (!playAgain.equalsIgnoreCase("y")) {
                    savePointsToFile(points);
                    break;
                }
            } else {
                System.out.println("You have lost all your points. Game over.");
                savePointsToFile(points);
            }
        }

        savePointsToFile(points);
        scanner.close();
    }

    private static List<String> createDeck() {
        String[] suits = {"Hearts", "Diamonds", "Clubs", "Spades"};
        String[] ranks = {"2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K", "A"};
        List<String> deck = new ArrayList<>();
        for (String suit : suits) {
            for (String rank : ranks) {
                deck.add(rank + " of " + suit);
            }
        }
        return deck;
    }

    private static int calculateHandValue(List<String> hand) {
        int value = 0;
        int aces = 0;
        for (String card : hand) {
            String rank = card.split(" ")[0];
            if (rank.equals("J") || rank.equals("Q") || rank.equals("K")) {
                value += 10;
            } else if (rank.equals("A")) {
                aces++;
                value += 11;
            } else {
                value += Integer.parseInt(rank);
            }
        }
        while (value > 21 && aces > 0) {
            value -= 10;
            aces--;
        }
        return value;
    }

    private static void savePointsToFile(int points) {
        if (points == 0) {
            points = 100;
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(POINTS_FILE))) {
            writer.write(String.valueOf(points));
        } catch (IOException e) {
            System.out.println("Error saving points to file: " + e.getMessage());
        }
    }

    private static int readPointsFromFile() {
        try (BufferedReader reader = new BufferedReader(new FileReader(POINTS_FILE))) {
            String line = reader.readLine();
            return line != null ? Integer.parseInt(line) : 100;
        } catch (IOException e) {
            System.out.println("Error reading points from file: " + e.getMessage());
            return 100;
        }
    }
}