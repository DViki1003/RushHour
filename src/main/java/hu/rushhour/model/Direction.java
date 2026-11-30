package hu.rushhour.model;

public enum Direction {
    UP(-1, 0, Orientation.VERTICAL),
    DOWN(1, 0, Orientation.VERTICAL),
    LEFT(0, -1, Orientation.HORIZONTAL),
    RIGHT(0, 1, Orientation.HORIZONTAL);

    private final int dRow;
    private final int dCol;
    private final Orientation allowedOrientation;

    Direction(int dRow, int dCol, Orientation allowedOrientation) {
        this.dRow = dRow;
        this.dCol = dCol;
        this.allowedOrientation = allowedOrientation;
    }

    public int getDRow() {
        return dRow;
    }

    public int getDCol() {
        return dCol;
    }

    public Orientation getAllowedOrientation() {
        return allowedOrientation;
    }
}