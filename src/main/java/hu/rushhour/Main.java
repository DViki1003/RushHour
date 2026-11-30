package hu.rushhour;

import hu.rushhour.board.Board;
import hu.rushhour.board.BoardFileManager;
import hu.rushhour.game.Game;
import hu.rushhour.game.RandomAiPlayer;
import hu.rushhour.persistence.HighScoreRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

public class Main {
    private static final Logger LOGGER = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        BoardFileManager fileManager = new BoardFileManager();
        Path inputPath = Path.of(args.length > 0 ? args[0] : "board.txt");
        Board initialBoard;

        if (Files.exists(inputPath)) {
            try {
                initialBoard = fileManager.loadFromTxt(inputPath);
                LOGGER.info("Kezdőpálya sikeresen betöltve: {}", inputPath);
            } catch (Exception e) {
                LOGGER.warn("Hibás bemeneti fájl ({}), alapértelmezett pálya indul.", e.getMessage());
                initialBoard = Board.createDefault();
            }
        } else {
            LOGGER.info("Nem található bemeneti fájl ({}), alapértelmezett pálya indul.", inputPath);
            initialBoard = Board.createDefault();
        }

        HighScoreRepository repository = new HighScoreRepository("jdbc:h2:./rushhour_db");
        RandomAiPlayer aiPlayer = new RandomAiPlayer(new Random());
        Game game = new Game(initialBoard, fileManager, aiPlayer, repository, System.in, System.out);
        game.start();
    }
}