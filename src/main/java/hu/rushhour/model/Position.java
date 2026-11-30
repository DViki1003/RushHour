package hu.rushhour.model;

import java.util.Objects;

public final class Position {
    private final int row;
    private final int col;

    public Position(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public Position translate(int dRow, int dCol) {
        return new Position(this.row + dRow, this.col + dCol);
    }

    public static Position fromNotation(String notation) {
        String clean = notation.trim().toLowerCase();
        if (clean.length() < 2) {
            throw new IllegalArgumentException("Érvénytelen koordináta: " + notation);
        }
        int col = clean.charAt(0) - 'a';
        int row = Integer.parseInt(clean.substring(1)) - 1;
        return new Position(row, col);
    }

    public String toNotation() {
        char colChar = (char) ('a' + col);
        return "" + colChar + (row + 1);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Position position)) {
            return false;
        }
        return row == position.row && col == position.col;
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, col);
    }

    @Override
    public String toString() {
        return toNotation();
    }
}