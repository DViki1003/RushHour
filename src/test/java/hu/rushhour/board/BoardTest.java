package hu.rushhour.board;

import hu.rushhour.model.Direction;
import hu.rushhour.model.Move;
import hu.rushhour.model.Orientation;
import hu.rushhour.model.Position;
import hu.rushhour.model.Vehicle;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardTest {

    @Test
    void testDefaultBoardAndBlockedMoves() {
        Board board = Board.createDefault();
        assertEquals(6, board.getRows());
        assertEquals(12, board.getCols());
        assertEquals(new Position(2, 11), board.getExitA());
        assertEquals(new Position(3, 0), board.getExitB());

        // A (2,1)-(2,2) -> 1 lépés balra szabad (2,0)-ra
        Move valid = new Move("A", Direction.LEFT, 1);
        assertTrue(board.isValidMove(valid, "A"));
        board.applyMove(valid, "A");

        // Tovább balra már kimenne a pályáról (nem a kijáratánál)
        assertFalse(board.isValidMove(new Move("A", Direction.LEFT, 1), "A"));

        // C (1,3)-(3,3) blokkolja A útját jobbra (2 lépésnél ütközne)
        Move blocked = new Move("A", Direction.RIGHT, 2);
        assertFalse(board.isValidMove(blocked, "A"));
        assertThrows(IllegalArgumentException.class, () -> board.applyMove(blocked, "A"));

        // Hibás irány és nem létező jármű ellenőrzése
        assertFalse(board.isValidMove(new Move("A", Direction.UP, 1), "A"));
        assertFalse(board.isValidMove(new Move("Z", Direction.RIGHT, 1), "A"));
        assertTrue(board.getAllValidMovesForVehicle("Z", "A").isEmpty());

        String rendered = board.render();
        assertTrue(rendered.contains("EXIT A"));
        assertTrue(rendered.contains("EXIT B"));
    }

    @Test
    void testHeroAWinRightAndPostWinLock() {
        Vehicle heroA = new Vehicle("A", new Position(2, 9), 2, Orientation.HORIZONTAL);
        Board board = new Board(6, 12, List.of(heroA), new Position(2, 11), new Position(3, 0));

        Move winningMove = new Move("A", Direction.RIGHT, 2);
        assertTrue(board.isValidMove(winningMove, "A"));
        board.applyMove(winningMove, "A");

        assertEquals("A", board.getWinnerHeroId().orElseThrow());
        // Győzelem után már nem lehet lépni
        assertFalse(board.isValidMove(new Move("A", Direction.LEFT, 1), "A"));
    }

    @Test
    void testHeroBWinLeft() {
        Vehicle heroB = new Vehicle("B", new Position(3, 1), 2, Orientation.HORIZONTAL);
        Board board = new Board(6, 12, List.of(heroB), new Position(2, 11), new Position(3, 0));

        Move winningMove = new Move("B", Direction.LEFT, 2);
        assertTrue(board.isValidMove(winningMove, "B"));
        board.applyMove(winningMove, "B");

        assertEquals("B", board.getWinnerHeroId().orElseThrow());
    }

    @Test
    void testVerticalExitsUpAndDown() {
        Vehicle heroA = new Vehicle("A", new Position(1, 2), 2, Orientation.VERTICAL);
        Vehicle heroB = new Vehicle("B", new Position(3, 4), 2, Orientation.VERTICAL);
        Board board = new Board(6, 6, List.of(heroA, heroB), new Position(0, 2), new Position(5, 4));

        assertTrue(board.isValidMove(new Move("A", Direction.UP, 2), "A"));
        assertTrue(board.isValidMove(new Move("B", Direction.DOWN, 2), "B"));
        assertFalse(board.isValidMove(new Move("A", Direction.UP, 5), "A"));
    }
}