package hu.rushhour.game;

import hu.rushhour.board.Board;
import hu.rushhour.model.Move;
import hu.rushhour.model.Vehicle;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class RandomAiPlayer {
    private final Random random;

    public RandomAiPlayer(Random random) {
        this.random = random;
    }

    public Move chooseMove(Board board) {
        List<Vehicle> candidates = new ArrayList<>(board.getVehicles());
        while (!candidates.isEmpty()) {
            int idx = random.nextInt(candidates.size());
            Vehicle chosen = candidates.remove(idx);
            List<Move> moves = board.getAllValidMovesForVehicle(chosen.getId(), "B");
            if (!moves.isEmpty()) {
                return moves.get(random.nextInt(moves.size()));
            }
        }
        throw new IllegalStateException("Nincs egyetlen lehetséges lépés sem a táblán!");
    }
}