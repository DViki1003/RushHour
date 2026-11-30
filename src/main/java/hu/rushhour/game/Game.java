package hu.rushhour.game;

import hu.rushhour.board.Board;
import hu.rushhour.board.BoardFileManager;
import hu.rushhour.model.Direction;
import hu.rushhour.model.Move;
import hu.rushhour.persistence.HighScoreRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.Map;
import java.util.Scanner;

public class Game {
    private static final Logger LOGGER = LoggerFactory.getLogger(Game.class);

    private Board board;
    private final BoardFileManager fileManager;
    private final RandomAiPlayer aiPlayer;
    private final HighScoreRepository highScoreRepository;
    private final Scanner scanner;
    private final PrintStream out;

    public Game(Board board,
                BoardFileManager fileManager,
                RandomAiPlayer aiPlayer,
                HighScoreRepository highScoreRepository,
                InputStream in,
                PrintStream out) {
        this.board = board;
        this.fileManager = fileManager;
        this.aiPlayer = aiPlayer;
        this.highScoreRepository = highScoreRepository;
        this.scanner = new Scanner(in);
        this.out = out;
    }

    public void start() {
        out.println("=== RUSH HOUR NxM ===");
        out.print("Add meg a neved: ");
        String playerName = scanner.hasNextLine() ? scanner.nextLine().trim() : "Jatekos";
        if (playerName.isEmpty()) {
            playerName = "Jatekos";
        }
        LOGGER.info("Játék elindult. Játékos: {}", playerName);

        printHighScores();
        printHelp();

        while (board.getWinnerHeroId().isEmpty()) {
            out.println("\n" + board.render());
            out.print(playerName + " (A) következik > ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                continue;
            }

            if (input.equalsIgnoreCase("quit")) {
                out.println("Kilépés a játékból.");
                return;
            } else if (input.equalsIgnoreCase("help")) {
                printHelp();
                continue;
            } else if (input.equalsIgnoreCase("scores")) {
                printHighScores();
                continue;
            } else if (input.toLowerCase().startsWith("save ")) {
                handleSaveTxt(input.substring(5).trim());
                continue;
            } else if (input.toLowerCase().startsWith("load ")) {
                handleLoadTxt(input.substring(5).trim());
                continue;
            } else if (input.toLowerCase().startsWith("savexml ")) {
                handleSaveXml(input.substring(8).trim(), playerName);
                continue;
            } else if (input.toLowerCase().startsWith("loadxml ")) {
                String loadedName = handleLoadXml(input.substring(8).trim());
                if (loadedName != null && !loadedName.isBlank()) {
                    playerName = loadedName;
                }
                continue;
            }

            if (!processHumanMove(input)) {
                continue;
            }

            if (board.getWinnerHeroId().isPresent()) {
                handleVictory(playerName, board.getWinnerHeroId().get());
                break;
            }

            Move aiMove = aiPlayer.chooseMove(board);
            board.applyMove(aiMove, "B");
            out.println("Gép (B) lépett: " + aiMove);
            LOGGER.info("AI lépett: {}", aiMove);

            if (board.getWinnerHeroId().isPresent()) {
                handleVictory(playerName, board.getWinnerHeroId().get());
                break;
            }
        }
    }

    private boolean processHumanMove(String input) {
        String[] parts = input.split("\\s+");
        if (parts.length != 3) {
            out.println("Hibás formátum! Példa: A RIGHT 2");
            return false;
        }
        try {
            String vehicleId = parts[0].toUpperCase();
            Direction dir = Direction.valueOf(parts[1].toUpperCase());
            int steps = Integer.parseInt(parts[2]);
            Move move = new Move(vehicleId, dir, steps);

            if (!board.isValidMove(move, "A")) {
                out.println("Érvénytelen lépés! Próbáld újra.");
                return false;
            }
            board.applyMove(move, "A");
            LOGGER.info("Humán játékos lépett: {}", move);
            return true;
        } catch (IllegalArgumentException e) {
            out.println("Érvénytelen parancs vagy irány (UP, DOWN, LEFT, RIGHT): " + e.getMessage());
            return false;
        }
    }

    private void handleVictory(String humanName, String winnerHeroId) {
        out.println("\n" + board.render());
        if ("A".equals(winnerHeroId)) {
            out.println("Gratulálok, " + humanName + "! Kivezetted az 'A' céljárművet, nyertél!");
            highScoreRepository.recordWin(humanName);
        } else {
            out.println("A gépi játékos (B) nyert!");
            highScoreRepository.recordWin("AI");
        }
        printHighScores();
    }

    private void handleSaveTxt(String filePath) {
        try {
            fileManager.saveToTxt(board, Path.of(filePath));
            out.println("Pálya elmentve ide: " + filePath);
        } catch (Exception e) {
            out.println("Mentés sikertelen: " + e.getMessage());
        }
    }

    private void handleLoadTxt(String filePath) {
        try {
            this.board = fileManager.loadFromTxt(Path.of(filePath));
            out.println("Pálya betöltve innen: " + filePath);
        } catch (Exception e) {
            out.println("Betöltés sikertelen: " + e.getMessage());
        }
    }

    private void handleSaveXml(String filePath, String playerName) {
        try {
            fileManager.saveToXml(board, playerName, Path.of(filePath));
            out.println("Játékállás elmentve XML-be: " + filePath);
        } catch (Exception e) {
            out.println("XML mentés sikertelen: " + e.getMessage());
        }
    }

    private String handleLoadXml(String filePath) {
        try {
            BoardFileManager.SavedGameState state = fileManager.loadFromXml(Path.of(filePath));
            this.board = state.board();
            out.println("Játékállás visszatöltve XML-ből: " + filePath);
            return state.playerName();
        } catch (Exception e) {
            out.println("XML betöltés sikertelen: " + e.getMessage());
            return null;
        }
    }

    private void printHighScores() {
        out.println("\n--- HIGH SCORE TÁBLÁZAT ---");
        Map<String, Integer> scores = highScoreRepository.getTopScores();
        if (scores.isEmpty()) {
            out.println("Még nincs rögzített győzelem.");
        } else {
            scores.forEach((name, wins) -> out.printf("%-15s : %d győzelem%n", name, wins));
        }
    }

    private void printHelp() {
        out.println("""
                Parancsok:
                  <JÁRMŰ> <IRÁNY> <LÉPÉSSZÁM>  - pl.: A RIGHT 2 (irányok: UP, DOWN, LEFT, RIGHT)
                  save <fájl.txt>             - pálya mentése szövegfájlba
                  load <fájl.txt>             - pálya betöltése szövegfájlból
                  savexml <fájl.xml>          - játékállás mentése XML-be
                  loadxml <fájl.xml>          - játékállás folytatása XML-ből
                  scores                      - high score táblázat megjelenítése
                  help                        - parancsok listázása
                  quit                        - kilépés
                """);
    }
}