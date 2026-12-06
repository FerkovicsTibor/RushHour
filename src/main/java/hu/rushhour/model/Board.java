package hu.rushhour.model;

import java.util.ArrayList;
import java.util.List;

public class Board {

    private final int rows;
    private final int columns;
    private final List<Vehicle> vehicles;
    private final List<Exit> exits;
    private char winner = '\0';

    public Board(int rows, int columns) {
        this(rows, columns, DefaultExits.create());
    }

    public Board(int rows, int columns, List<Exit> exits) {
        if (rows <= 0 || columns <= 0) {
            throw new IllegalArgumentException("Érvénytelen táblaméret!");
        }

        this.rows = rows;
        this.columns = columns;
        this.vehicles = new ArrayList<>();
        this.exits = List.copyOf(exits);
    }

    public int getRows() {
        return rows;
    }

    public int getColumns() {
        return columns;
    }

    public List<Vehicle> getVehicles() {
        return List.copyOf(vehicles);
    }

    public List<Exit> getExits() {
        return exits;
    }

    public Vehicle getVehicle(char id) {
        for (Vehicle vehicle : vehicles) {
            if (vehicle.id() == id) {
                return vehicle;
            }
        }

        return null;
    }

    public void addVehicle(Vehicle vehicle) {
        if (getVehicle(vehicle.id()) != null) {
            throw new IllegalArgumentException("Már létezik ilyen jármű!");
        }

        for (int i = 0; i < vehicle.length(); i++) {
            int row = vehicle.row() + (vehicle.horizontal() ? 0 : i);
            int column = vehicle.column() + (vehicle.horizontal() ? i : 0);

            if (!isInside(row, column) || !isEmpty(row, column)) {
                throw new IllegalArgumentException("Érvénytelen járműelhelyezés!");
            }
        }

        vehicles.add(vehicle);
    }

    public boolean isInside(int row, int column) {
        return row >= 0 && row < rows
                && column >= 0 && column < columns;
    }

    public boolean isEmpty(int row, int column) {
        for (Vehicle vehicle : vehicles) {
            for (int i = 0; i < vehicle.length(); i++) {
                int r = vehicle.row() + (vehicle.horizontal() ? 0 : i);
                int c = vehicle.column() + (vehicle.horizontal() ? i : 0);

                if (r == row && c == column) {
                    return false;
                }
            }
        }

        return true;
    }

    public boolean canMove(Move move) {
        if (isGameOver()) {
            return false;
        }

        Vehicle vehicle = getVehicle(move.vehicleId());

        if (vehicle == null) {
            return false;
        }

        if (canExit(move)) {
            return true;
        }

        int distance = move.distance();
        int direction = distance > 0 ? 1 : -1;

        int row = vehicle.row();
        int column = vehicle.column();

        if (vehicle.horizontal() && direction > 0) {
            column += vehicle.length() - 1;
        }

        if (!vehicle.horizontal() && direction > 0) {
            row += vehicle.length() - 1;
        }

        while (distance != 0) {
            if (vehicle.horizontal()) {
                column += direction;
            } else {
                row += direction;
            }

            if (!isInside(row, column) || !isEmpty(row, column)) {
                return false;
            }

            distance -= direction;
        }

        return true;
    }

    public boolean applyMove(Move move) {
        if (!canMove(move)) {
            return false;
        }

        Vehicle vehicle = getVehicle(move.vehicleId());

        if (canExit(move)) {
            winner = vehicle.id();
            vehicles.remove(vehicle);
            return true;
        }

        int index = vehicles.indexOf(vehicle);
        vehicles.set(index, vehicle.move(move.distance()));

        return true;
    }

    public List<Move> getPossibleMoves(char vehicleId) {
        List<Move> moves = new ArrayList<>();

        Vehicle vehicle = getVehicle(vehicleId);

        if (vehicle == null || isGameOver()) {
            return moves;
        }

        for (int direction = -1; direction <= 1; direction += 2) {
            int distance = direction;

            while (canMove(new Move(vehicleId, distance))) {
                Move move = new Move(vehicleId, distance);
                moves.add(move);

                if (canExit(move)) {
                    break;
                }

                distance += direction;
            }
        }

        if (vehicle.horizontal()) {
            for (Exit exit : exits) {
                if (exit.vehicleId() == vehicleId) {
                    Move exitMove = new Move(
                            vehicleId, getExitDistance(vehicle, exit));

                    if (canExit(exitMove) && !moves.contains(exitMove)) {
                        moves.add(exitMove);
                    }
                }
            }
        }

        return moves;
    }

    private int getExitDistance(Vehicle vehicle, Exit exit) {
        if (exit.edge() == Edge.RIGHT) {
            return columns - vehicle.column();
        }

        return -vehicle.column() - vehicle.length();
    }

    public boolean canExit(Move move) {
        Vehicle vehicle = getVehicle(move.vehicleId());

        if (vehicle == null || !vehicle.horizontal()) {
            return false;
        }

        for (Exit exit : exits) {
            if (exit.vehicleId() == vehicle.id()
                    && move.distance() == getExitDistance(vehicle, exit)
                    && isExitPathClear(vehicle, exit)) {
                return true;
            }
        }

        return false;
    }

    private boolean isExitPathClear(Vehicle vehicle, Exit exit) {
        if (exit.edge() == Edge.RIGHT) {
            for (int column = vehicle.column() + vehicle.length();
                 column < columns; column++) {

                if (!isEmpty(vehicle.row(), column)) {
                    return false;
                }
            }
        } else {
            for (int column = vehicle.column() - 1;
                 column >= 0; column--) {

                if (!isEmpty(vehicle.row(), column)) {
                    return false;
                }
            }
        }

        return true;
    }

    public boolean isGameOver() {
        return winner != '\0';
    }

    public char getWinner() {
        return winner;
    }

    private String getColumnLabel(int column) {
        StringBuilder label = new StringBuilder();
        int index = column;

        do {
            label.append((char) ('a' + index % 26));
            index = index / 26 - 1;
        } while (index >= 0);

        return label.reverse().toString();
    }

    public void printBoard() {
        char[][] grid = new char[rows][columns];

        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                grid[row][column] = '.';
            }
        }

        for (Vehicle vehicle : vehicles) {
            for (int i = 0; i < vehicle.length(); i++) {
                int row = vehicle.row() + (vehicle.horizontal() ? 0 : i);
                int column = vehicle.column() + (vehicle.horizontal() ? i : 0);

                grid[row][column] = vehicle.id();
            }
        }

        System.out.printf("%4s", "");

        for (int column = 0; column < columns; column++) {
            System.out.printf("%4s", getColumnLabel(column));
        }

        System.out.println();

        for (int row = 0; row < rows; row++) {
            System.out.printf("%4d", row + 1);
            for (int column = 0; column < columns; column++) {
                System.out.printf("%4c", grid[row][column]);
            }

            System.out.println();
        }
    }
}