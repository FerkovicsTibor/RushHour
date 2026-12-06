package hu.rushhour.model;

import java.util.List;
import java.util.Objects;

public record SavedGame(
        int rows,
        int columns,
        List<Vehicle> vehicles,
        List<Exit> exits,
        char currentPlayer) {

    public SavedGame {
        if (rows <= 0 || columns <= 0) {
            throw new IllegalArgumentException("Érvénytelen táblaméret!");
        }

        if (currentPlayer != 'A' && currentPlayer != 'B') {
            throw new IllegalArgumentException("Érvénytelen játékos!");
        }

        vehicles = List.copyOf(vehicles);
        exits = List.copyOf(exits);
    }

    public SavedGame(Board board, char currentPlayer) {
        this(
                Objects.requireNonNull(board).getRows(),
                board.getColumns(),
                board.getVehicles(),
                board.getExits(),
                currentPlayer
        );
    }

    public Board restoreBoard() {
        Board board = new Board(rows, columns, exits);

        for (Vehicle vehicle : vehicles) {
            board.addVehicle(vehicle);
        }

        return board;
    }
}