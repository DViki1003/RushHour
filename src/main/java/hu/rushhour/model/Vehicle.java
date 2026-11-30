package hu.rushhour.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class Vehicle {
    private final String id;
    private final Position topLeft;
    private final int length;
    private final Orientation orientation;

    public Vehicle(String id, Position topLeft, int length, Orientation orientation) {
        if (length < 1) {
            throw new IllegalArgumentException("A jármű hossza legalább 1 kell legyen.");
        }
        this.id = Objects.requireNonNull(id);
        this.topLeft = Objects.requireNonNull(topLeft);
        this.length = length;
        this.orientation = Objects.requireNonNull(orientation);
    }

    public String getId() {
        return id;
    }

    public Position getTopLeft() {
        return topLeft;
    }

    public int getLength() {
        return length;
    }

    public Orientation getOrientation() {
        return orientation;
    }

    public List<Position> getOccupiedPositions() {
        List<Position> cells = new ArrayList<>(length);
        for (int i = 0; i < length; i++) {
            int r = topLeft.getRow() + (orientation == Orientation.VERTICAL ? i : 0);
            int c = topLeft.getCol() + (orientation == Orientation.HORIZONTAL ? i : 0);
            cells.add(new Position(r, c));
        }
        return List.copyOf(cells);
    }

    public Vehicle move(Direction direction, int steps) {
        if (direction.getAllowedOrientation() != this.orientation) {
            throw new IllegalArgumentException("A jármű csak a saját tengelye mentén mozoghat!");
        }
        Position newPos = topLeft.translate(
                direction.getDRow() * steps,
                direction.getDCol() * steps
        );
        return new Vehicle(id, newPos, length, orientation);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Vehicle vehicle)) {
            return false;
        }
        return length == vehicle.length
                && Objects.equals(id, vehicle.id)
                && Objects.equals(topLeft, vehicle.topLeft)
                && orientation == vehicle.orientation;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, topLeft, length, orientation);
    }

    @Override
    public String toString() {
        return String.format("Vehicle{id='%s', pos=%s, len=%d, dir=%s}",
                id, topLeft, length, orientation);
    }
}