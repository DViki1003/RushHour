package hu.rushhour.game;

import hu.rushhour.board.Board;
import hu.rushhour.model.Direction;
import hu.rushhour.model.Move;
import hu.rushhour.model.Orientation;
import hu.rushhour.model.Position;
import hu.rushhour.model.Vehicle;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RandomAiPlayerTest {

    @Mock
    private Random mockRandom;

    @Test
    void chooseMoveShouldSkipBlockedAndSelectValidMove() {
        Vehicle blocked = new Vehicle("C", new Position(0, 0), 2, Orientation.HORIZONTAL);
        Vehicle blocker = new Vehicle("D", new Position(0, 2), 2, Orientation.VERTICAL);
        Board board = new Board(6, 12, List.of(blocked, blocker),
                new Position(2, 11), new Position(3, 0));

        when(mockRandom.nextInt(anyInt())).thenReturn(0, 0, 0);

        RandomAiPlayer ai = new RandomAiPlayer(mockRandom);
        Move move = ai.chooseMove(board);

        assertEquals("D", move.getVehicleId());
        assertEquals(Direction.DOWN, move.getDirection());
    }

    @Test
    void chooseMoveThrowsWhenNoMovesAvailable() {
        Vehicle fullRow = new Vehicle("C", new Position(0, 0), 2, Orientation.HORIZONTAL);
        Board board = new Board(1, 2, List.of(fullRow), new Position(0, 1), new Position(0, 0));

        when(mockRandom.nextInt(anyInt())).thenReturn(0);

        RandomAiPlayer ai = new RandomAiPlayer(mockRandom);
        assertThrows(IllegalStateException.class, () -> ai.chooseMove(board));
    }
}