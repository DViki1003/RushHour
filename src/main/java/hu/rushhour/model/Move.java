package hu.rushhour.model;

import java.util.Objects;

public final class Move {
    private final String vehicleId;
    private final Direction direction;
    private final int steps;

    public Move(String vehicleId, Direction direction, int steps) {
        if (steps <= 0) {
            throw new IllegalArgumentException("A lépésszámnak pozitívnak kell lennie.");
        }
        this.vehicleId = Objects.requireNonNull(vehicleId);
        this.direction = Objects.requireNonNull(direction);
        this.steps = steps;
    }

    public String getVehicleId() {
        return vehicleId;
    }

    public Direction getDirection() {
        return direction;
    }

    public int getSteps() {
        return steps;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Move move)) {
            return false;
        }
        return steps == move.steps
                && Objects.equals(vehicleId, move.vehicleId)
                && direction == move.direction;
    }

    @Override
    public int hashCode() {
        return Objects.hash(vehicleId, direction, steps);
    }

    @Override
    public String toString() {
        return vehicleId + " " + direction + " " + steps;
    }
}