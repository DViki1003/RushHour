package hu.rushhour.game;

import hu.rushhour.board.Board;
import hu.rushhour.board.BoardFileManager;
import hu.rushhour.model.Orientation;
import hu.rushhour.model.Position;
import hu.rushhour.model.Vehicle;
import hu.rushhour.persistence.HighScoreRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameTest {

    @TempDir
    Path tempDir;

    @Test
    void testHumanWinAndAllCommands() {
        Vehicle heroA = new Vehicle("A", new Position(2, 9), 2, Orientation.HORIZONTAL);
        Vehicle heroB = new Vehicle("B", new Position(3, 5), 2, Orientation.HORIZONTAL);
        Board board = new Board(6, 12, List.of(heroA, heroB), new Position(2, 11), new Position(3, 0));

        Path txtPath = tempDir.resolve("board.txt");
        Path xmlPath = tempDir.resolve("game.xml");
        String simulatedInput = String.join("\n",
                "Gabor",
                "help",
                "scores",
                "hibas_parancs",
                "A UP 1",
                "save " + txtPath,
                "load " + txtPath,
                "savexml " + xmlPath,
                "loadxml " + xmlPath,
                "A RIGHT 2"
        ) + "\n";

        ByteArrayInputStream in = new ByteArrayInputStream(simulatedInput.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);

        String dbUrl = "jdbc:h2:mem:game_" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1";
        HighScoreRepository repo = new HighScoreRepository(dbUrl);

        Game game = new Game(board, new BoardFileManager(), new RandomAiPlayer(new Random(42)), repo, in, out);
        game.start();

        String consoleOutput = outBytes.toString(StandardCharsets.UTF_8);
        assertTrue(consoleOutput.contains("Gratulálok, Gabor!"));
        assertEquals(1, repo.getTopScores().get("Gabor"));
    }

    @Test
    void testQuitCommand() {
        Board board = Board.createDefault();
        String simulatedInput = "\nquit\n";
        ByteArrayInputStream in = new ByteArrayInputStream(simulatedInput.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);

        String dbUrl = "jdbc:h2:mem:quit_" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1";
        HighScoreRepository repo = new HighScoreRepository(dbUrl);

        Game game = new Game(board, new BoardFileManager(), new RandomAiPlayer(new Random(1)), repo, in, out);
        game.start();

        assertTrue(outBytes.toString(StandardCharsets.UTF_8).contains("Kilépés a játékból."));
    }
}