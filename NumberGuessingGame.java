
import java.io.*;
import java.util.*;

public class NumberGuessingGame {

    private static final String LEADERBOARD_FILE = "leaderboard.txt";
    private static final String STATS_FILE = "player_stats.txt";
    private static final int LEADERBOARD_LIMIT = 5;

    private static final int[] MAX_NUMBERS = {50, 100, 200};
    private static final int[] MAX_ATTEMPTS = {10, 7, 5};
    private static final int[] MULTIPLIERS = {10, 15, 20};
    private static final String[] DIFFICULTIES = {"Easy", "Medium", "Hard"};

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("===== NUMBER GUESSING GAME =====");

        String name;
        do {
            System.out.print("Enter player name: ");
            name = sc.nextLine().trim();
        } while (name.isEmpty() || name.contains(","));

        while (true) {
            System.out.println("\n===== MAIN MENU =====");
            System.out.println("1. Play Game");
            System.out.println("2. View Leaderboard");
            System.out.println("3. My Statistics");
            System.out.println("4. Exit");

            int choice = readInt(sc, "Enter choice: ", 1, 4);

            switch (choice) {
                case 1:
                    playGame(sc, name);
                    break;
                case 2:
                    viewLeaderboard(sc);
                    break;
                case 3:
                    viewStatistics(name);
                    break;
                case 4:
                    System.out.println("Thank you for playing!");
                    sc.close();
                    return;
            }
        }
    }

    // Validates integer input
    public static int readInt(Scanner sc, String message, int min, int max) {
        while (true) {
            System.out.print(message);
            try {
                int value = Integer.parseInt(sc.nextLine().trim());

                if (value >= min && value <= max)
                    return value;

                System.out.println("Enter a number between " + min + " and " + max + ".");

            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Enter an integer.");
            }
        }
    }

    // Displays difficulty choices
    public static void displayDifficultyMenu() {
        System.out.println("\n1. Easy");
        System.out.println("2. Medium");
        System.out.println("3. Hard");
    }

    // Main game logic
    public static void playGame(Scanner sc, String playerName) {
        boolean again;

        do {
            System.out.println("\n===== SELECT DIFFICULTY =====");
            displayDifficultyMenu();

            int level = readInt(sc, "Choose difficulty: ", 1, 3) - 1;

            String difficulty = DIFFICULTIES[level];
            int maxNumber = MAX_NUMBERS[level];
            int maxAttempts = MAX_ATTEMPTS[level];
            int multiplier = MULTIPLIERS[level];

            int secretNumber = new Random().nextInt(maxNumber) + 1;
            int attempts = 0;
            boolean won = false;

            System.out.println("Guess a number between 1 and " + maxNumber);

            while (attempts < maxAttempts) {
                int guess = readInt(sc, "Enter your guess: ", 1, maxNumber);
                attempts++;

                if (guess == secretNumber) {
                    System.out.println("Congratulations! You won!");
                    won = true;
                    break;
                } else if (guess < secretNumber) {
                    System.out.println("Too low!");
                } else {
                    System.out.println("Too high!");
                }

                System.out.println("Attempts remaining: " + (maxAttempts - attempts));
            }

            int score = won ? (maxAttempts - attempts + 1) * multiplier : 0;

            if (!won) {
                System.out.println("You lost! Correct number: " + secretNumber);
            }

            System.out.println("Score: " + score);

            saveGameStats(playerName, difficulty, score, won);
            updateLeaderboard(playerName, score, difficulty);

            again = askReplay(sc);

        } while (again);
    }

    // Replay option
    public static boolean askReplay(Scanner sc) {
        while (true) {
            System.out.print("Play again? (Y/N): ");
            String choice = sc.nextLine().trim();

            if (choice.equalsIgnoreCase("Y")) return true;
            if (choice.equalsIgnoreCase("N")) return false;

            System.out.println("Enter Y or N.");
        }
    }

    // Saves every game
    public static void saveGameStats(String name, String difficulty,
                                     int score, boolean won) {
        try (FileWriter fw = new FileWriter(STATS_FILE, true)) {
            fw.write(name + "," + difficulty + "," + score + "," + won
                    + System.lineSeparator());
        } catch (IOException e) {
            System.out.println("Unable to save statistics: " + e.getMessage());
        }
    }

    // Loads records for one difficulty
    public static ArrayList<Player> loadLeaderboard(String difficulty) {
        ArrayList<Player> players = new ArrayList<>();
        File file = new File(LEADERBOARD_FILE);

        if (!file.exists()) return players;

        try (Scanner reader = new Scanner(file)) {
            while (reader.hasNextLine()) {
                String[] data = reader.nextLine().split(",");

                if (data.length != 3) continue;

                try {
                    String name = data[0].trim();
                    int score = Integer.parseInt(data[1].trim());

                    if (name.isEmpty() || score < 0 ||
                            !data[2].trim().equalsIgnoreCase(difficulty))
                        continue;

                    Player existing = findPlayer(players, name);

                    if (existing == null)
                        players.add(new Player(name, score));
                    else if (score > existing.getScore())
                        existing.setScore(score);

                } catch (NumberFormatException e) {
                    System.out.println("Skipping invalid leaderboard record.");
                }
            }
        } catch (IOException e) {
            System.out.println("Unable to read leaderboard: " + e.getMessage());
        }

        sortPlayers(players);
        return players;
    }

    // Finds a player by name
    public static Player findPlayer(ArrayList<Player> players, String name) {
        for (Player player : players) {
            if (player.getName().equalsIgnoreCase(name))
                return player;
        }
        return null;
    }

    // Sorts players by descending score
    public static void sortPlayers(ArrayList<Player> players) {
        players.sort((a, b) -> Integer.compare(b.getScore(), a.getScore()));
    }

    // Updates the player's highest score
    public static void updateLeaderboard(String name, int score,
                                         String difficulty) {
        ArrayList<Player> players = loadLeaderboard(difficulty);
        Player existing = findPlayer(players, name);

        if (existing == null)
            players.add(new Player(name, score));
        else if (score > existing.getScore())
            existing.setScore(score);

        sortPlayers(players);

        ArrayList<String> otherRecords = new ArrayList<>();
        File file = new File(LEADERBOARD_FILE);

        if (file.exists()) {
            try (Scanner reader = new Scanner(file)) {
                while (reader.hasNextLine()) {
                    String line = reader.nextLine();
                    String[] data = line.split(",");

                    if (data.length == 3 &&
                            !data[2].trim().equalsIgnoreCase(difficulty)) {
                        otherRecords.add(line);
                    }
                }
            } catch (IOException e) {
                System.out.println("Unable to read existing leaderboard.");
                return;
            }
        }

        try (FileWriter fw = new FileWriter(LEADERBOARD_FILE, false)) {
            for (String record : otherRecords)
                fw.write(record + System.lineSeparator());

            for (Player player : players)
                fw.write(player.getName() + "," + player.getScore() + ","
                        + difficulty + System.lineSeparator());

        } catch (IOException e) {
            System.out.println("Unable to update leaderboard: " + e.getMessage());
            return;
        }

        displayLeaderboard(players, difficulty);
    }

    // Displays top five players
    public static void displayLeaderboard(ArrayList<Player> players,
                                          String difficulty) {
        System.out.println("\n===== " + difficulty.toUpperCase()
                + " LEADERBOARD =====");

        if (players.isEmpty()) {
            System.out.println("No records available.");
            return;
        }

        for (int i = 0; i < Math.min(LEADERBOARD_LIMIT, players.size()); i++) {
            Player player = players.get(i);
            System.out.println(player.getName() + " - " + player.getScore());
        }
    }

    // Views a selected difficulty leaderboard
    public static void viewLeaderboard(Scanner sc) {
        displayDifficultyMenu();
        int choice = readInt(sc, "Choose difficulty: ", 1, 3) - 1;

        displayLeaderboard(
                loadLeaderboard(DIFFICULTIES[choice]),
                DIFFICULTIES[choice]
        );
    }

    // Displays player statistics
    public static void viewStatistics(String playerName) {
        int totalGames = 0, wins = 0, losses = 0;
        File file = new File(STATS_FILE);

        if (file.exists()) {
            try (Scanner reader = new Scanner(file)) {
                while (reader.hasNextLine()) {
                    String[] data = reader.nextLine().split(",");

                    if (data.length != 4 ||
                            !data[0].trim().equalsIgnoreCase(playerName))
                        continue;

                    totalGames++;

                    if (Boolean.parseBoolean(data[3].trim()))
                        wins++;
                    else
                        losses++;
                }
            } catch (IOException e) {
                System.out.println("Unable to read statistics: " + e.getMessage());
            }
        }

        double percentage = totalGames == 0 ? 0 : wins * 100.0 / totalGames;

        System.out.println("\n===== MY STATISTICS =====");
        System.out.println("Player: " + playerName);
        System.out.println("Total Games: " + totalGames);
        System.out.println("Games Won: " + wins);
        System.out.println("Games Lost: " + losses);
        System.out.printf("Win Percentage: %.2f%%%n", percentage);

        System.out.println("\n===== BEST SCORES =====");

        for (String difficulty : DIFFICULTIES) {
            int bestScore = 0;
            Player player = findPlayer(loadLeaderboard(difficulty), playerName);

            if (player != null)
                bestScore = player.getScore();

            System.out.println(difficulty + " Best Score: " + bestScore);
        }
    }
}



