package hu.rushhour.board;

import hu.rushhour.model.Direction;
import hu.rushhour.model.Move;
import hu.rushhour.model.Orientation;
import hu.rushhour.model.Position;
import hu.rushhour.model.Vehicle;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class Board {
    private final int rows;
    private final int cols;
    private final Map<String, Vehicle> vehicles;
    private final Position exitA;
    private final Position exitB;
    private String winnerHeroId;

    public Board(int rows, int cols, List<Vehicle> initialVehicles,
                 Position exitA, Position exitB) {
        this.rows = rows;
        this.cols = cols;
        this.exitA = exitA;
        this.exitB = exitB;
        this.vehicles = new LinkedHashMap<>();
        for (Vehicle v : initialVehicles) {
            this.vehicles.put(v.getId(), v);
        }
    }

    public static Board createDefault() {
        List<Vehicle> defaults = List.of(
                new Vehicle("A", new Position(2, 1), 2, Orientation.HORIZONTAL),
                new Vehicle("B", new Position(3, 9), 2, Orientation.HORIZONTAL),
                new Vehicle("C", new Position(1, 3), 3, Orientation.VERTICAL),
                new Vehicle("D", new Position(2, 7), 3, Orientation.VERTICAL),
                new Vehicle("E", new Position(0, 5), 2, Orientation.HORIZONTAL),
                new Vehicle("F", new Position(4, 4), 2, Orientation.HORIZONTAL)
        );
        return new Board(6, 12, defaults, new Position(2, 11), new Position(3, 0));
    }

    public boolean isValidMove(Move move, String activePlayerHeroId) {
        if (winnerHeroId != null) {
            return false;
        }
        Vehicle vehicle = vehicles.get(move.getVehicleId());
        if (vehicle == null || move.getDirection().getAllowedOrientation() != vehicle.getOrientation()) {
            return false;
        }

        Map<Position, String> occupied = getOccupiedMap();
        Vehicle current = vehicle;
        Position targetExit = getExitForHero(vehicle.getId());

        for (int step = 1; step <= move.getSteps(); step++) {
            current = current.move(move.getDirection(), 1);
            List<Position> nextCells = current.getOccupiedPositions();

            if (vehicle.getId().equals(activePlayerHeroId)
                    && targetExit != null
                    && isExitingThroughGate(vehicle, current, move.getDirection(), targetExit)) {
                return step == move.getSteps();
            }

            for (Position p : nextCells) {
                if (!isInside(p)) {
                    return false;
                }
                String occupant = occupied.get(p);
                if (occupant != null && !occupant.equals(vehicle.getId())) {
                    return false;
                }
            }
        }
        return true;
    }

    public void applyMove(Move move, String activePlayerHeroId) {
        if (!isValidMove(move, activePlayerHeroId)) {
            throw new IllegalArgumentException("Érvénytelen lépés: " + move);
        }
        Vehicle vehicle = vehicles.get(move.getVehicleId());
        Vehicle moved = vehicle.move(move.getDirection(), move.getSteps());
        Position targetExit = getExitForHero(vehicle.getId());

        if (vehicle.getId().equals(activePlayerHeroId)
                && targetExit != null
                && isExitingThroughGate(vehicle, moved, move.getDirection(), targetExit)) {
            vehicles.remove(vehicle.getId());
            this.winnerHeroId = activePlayerHeroId;
        } else {
            vehicles.put(moved.getId(), moved);
        }
    }

    private boolean isExitingThroughGate(Vehicle before, Vehicle after,
                                         Direction dir, Position exit) {
        return switch (dir) {
            case RIGHT -> before.getTopLeft().getRow() == exit.getRow()
                    && exit.getCol() == cols - 1
                    && after.getTopLeft().getCol() + after.getLength() - 1 >= cols;
            case LEFT -> before.getTopLeft().getRow() == exit.getRow()
                    && exit.getCol() == 0
                    && after.getTopLeft().getCol() < 0;
            case DOWN -> before.getTopLeft().getCol() == exit.getCol()
                    && exit.getRow() == rows - 1
                    && after.getTopLeft().getRow() + after.getLength() - 1 >= rows;
            case UP -> before.getTopLeft().getCol() == exit.getCol()
                    && exit.getRow() == 0
                    && after.getTopLeft().getRow() < 0;
        };
    }

    public List<Move> getAllValidMovesForVehicle(String vehicleId, String activePlayerHeroId) {
        Vehicle v = vehicles.get(vehicleId);
        if (v == null) {
            return List.of();
        }
        List<Move> validMoves = new ArrayList<>();
        int maxSteps = Math.max(rows, cols) + 1;
        for (Direction dir : Direction.values()) {
            if (dir.getAllowedOrientation() != v.getOrientation()) {
                continue;
            }
            for (int steps = 1; steps <= maxSteps; steps++) {
                Move m = new Move(vehicleId, dir, steps);
                if (isValidMove(m, activePlayerHeroId)) {
                    validMoves.add(m);
                } else {
                    break;
                }
            }
        }
        return validMoves;
    }

    private Position getExitForHero(String id) {
        if ("A".equals(id)) {
            return exitA;
        }
        if ("B".equals(id)) {
            return exitB;
        }
        return null;
    }

    public boolean isInside(Position p) {
        return p.getRow() >= 0 && p.getRow() < rows && p.getCol() >= 0 && p.getCol() < cols;
    }

    public Map<Position, String> getOccupiedMap() {
        Map<Position, String> map = new HashMap<>();
        for (Vehicle v : vehicles.values()) {
            for (Position p : v.getOccupiedPositions()) {
                map.put(p, v.getId());
            }
        }
        return map;
    }

    public Collection<Vehicle> getVehicles() {
        return Collections.unmodifiableCollection(vehicles.values());
    }

    public Optional<String> getWinnerHeroId() {
        return Optional.ofNullable(winnerHeroId);
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public Position getExitA() {
        return exitA;
    }

    public Position getExitB() {
        return exitB;
    }

    public String render() {
        Map<Position, String> map = getOccupiedMap();
        StringBuilder sb = new StringBuilder("   ");
        for (int c = 0; c < cols; c++) {
            sb.append((char) ('a' + c)).append(' ');
        }
        sb.append('\n');
        for (int r = 0; r < rows; r++) {
            sb.append(String.format("%2d ", r + 1));
            for (int c = 0; c < cols; c++) {
                Position p = new Position(r, c);
                String cell = map.getOrDefault(p, ".");
                sb.append(cell).append(' ');
            }
            if (exitA.getRow() == r && exitA.getCol() == cols - 1) {
                sb.append("<- EXIT A");
            }
            if (exitB.getRow() == r && exitB.getCol() == 0) {
                sb.append("<- EXIT B (bal szél: ").append(exitB.toNotation()).append(")");
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}