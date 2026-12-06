package hu.rushhour.model;

import java.util.Objects;

public record Vehicle(char id, Position position, int length, boolean horizontal) {

    public Vehicle {
        Objects.requireNonNull(position, "A pozíció kötelező!");

        if (length < 2) {
            throw new IllegalArgumentException("Érvénytelen járműhossz!");
        }
    }

    public Vehicle(char id, int row, int column, int length, boolean horizontal) {
        this(id, new Position(row, column), length, horizontal);
    }

    public int row() {
        return position.row();
    }

    public int column() {
        return position.column();
    }

    public Vehicle move(int distance) {
        if (horizontal) {
            return new Vehicle(id, row(), column() + distance, length, horizontal);
        }

        return new Vehicle(id, row() + distance, column(), length, horizontal);
    }
}