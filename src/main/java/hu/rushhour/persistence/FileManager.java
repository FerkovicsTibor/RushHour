package hu.rushhour.persistence;

import hu.rushhour.model.Board;
import hu.rushhour.model.DefaultExits;
import hu.rushhour.model.Edge;
import hu.rushhour.model.Exit;
import hu.rushhour.model.SavedGame;
import hu.rushhour.model.Vehicle;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FileManager {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(FileManager.class);

    public Board loadDefaultBoard() throws IOException {
        InputStream stream = getClass().getResourceAsStream("/board.txt");

        if (stream == null) {
            throw new IOException("Nem található az alapértelmezett pályafájl!");
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8))) {

            return parseBoard(reader.lines().toList());
        }
    }

    public Board loadBoard(String fileName) throws IOException {
        List<String> lines = Files.readAllLines(Path.of(fileName));

        return parseBoard(lines);
    }

    public Board loadDefaultBoardOrFallback() {
        try {
            return loadDefaultBoard();
        } catch (IOException | IllegalArgumentException
                 | UncheckedIOException e) {

            LOGGER.warn(
                    "Az alapértelmezett pálya nem tölthető be. "
                            + "Tartalékpálya használata.", e);

            return createFallbackBoard();
        }
    }

    public Board loadBoardOrFallback(String fileName) {
        try {
            return loadBoard(fileName);
        } catch (IOException | IllegalArgumentException e) {
            LOGGER.warn(
                    "A pályafájl nem tölthető be: {}. "
                            + "Tartalékpálya használata.", fileName, e);

            return createFallbackBoard();
        }
    }

    private Board createFallbackBoard() {
        return parseBoard(List.of(
                "6 12",
                "EXIT A RIGHT",
                "EXIT B LEFT",
                "A 3 2 2 H",
                "B 4 10 2 H",
                "C 1 5 3 V",
                "D 3 8 3 V",
                "E 1 9 2 H",
                "F 4 3 3 V",
                "G 6 6 3 H",
                "H 1 1 2 V"
        ));
    }

    public Board parseBoard(List<String> lines) {
        if (lines.isEmpty()) {
            throw new IllegalArgumentException("A pályafájl üres!");
        }

        String[] dimensions = lines.get(0).trim().split("\\s+");

        if (dimensions.length != 2) {
            throw new IllegalArgumentException("Érvénytelen táblaméret!");
        }

        int rows = Integer.parseInt(dimensions[0]);
        int columns = Integer.parseInt(dimensions[1]);

        List<Exit> exits = new ArrayList<>();
        List<Vehicle> vehicles = new ArrayList<>();

        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();

            if (line.isEmpty()) {
                continue;
            }

            String[] data = line.split("\\s+");

            if (data[0].equals("EXIT")) {
                exits.add(parseExit(data));
            } else {
                vehicles.add(parseVehicle(data));
            }
        }

        if (exits.isEmpty()) {
            exits = DefaultExits.create();
        }

        Board board = new Board(rows, columns, exits);

        for (Vehicle vehicle : vehicles) {
            board.addVehicle(vehicle);
        }

        validateTargetVehicles(board);

        return board;
    }

    private Exit parseExit(String[] data) {
        if (data.length != 3 || data[1].length() != 1) {
            throw new IllegalArgumentException("Érvénytelen kijáratadat!");
        }

        char id = Character.toUpperCase(data[1].charAt(0));
        Edge edge = Edge.valueOf(data[2]);

        return new Exit(id, edge);
    }

    private Vehicle parseVehicle(String[] data) {
        if (data.length != 5 || data[0].length() != 1) {
            throw new IllegalArgumentException("Érvénytelen járműadat!");
        }

        char id = Character.toUpperCase(data[0].charAt(0));
        int row = Integer.parseInt(data[1]) - 1;
        int column = Integer.parseInt(data[2]) - 1;
        int length = Integer.parseInt(data[3]);

        if (!data[4].equalsIgnoreCase("H")
                && !data[4].equalsIgnoreCase("V")) {
            throw new IllegalArgumentException("Érvénytelen irány!");
        }

        boolean horizontal = data[4].equalsIgnoreCase("H");

        return new Vehicle(id, row, column, length, horizontal);
    }

    private void validateTargetVehicles(Board board) {
        Vehicle player = board.getVehicle('A');
        Vehicle computer = board.getVehicle('B');

        if (player == null || computer == null
                || !player.horizontal() || !computer.horizontal()) {
            throw new IllegalArgumentException(
                    "Hiányzó vagy érvénytelen céljárművek!");
        }

        boolean playerExit = false;
        boolean computerExit = false;

        for (Exit exit : board.getExits()) {
            if (exit.vehicleId() == 'A') {
                playerExit = true;
            } else if (exit.vehicleId() == 'B') {
                computerExit = true;
            } else {
                throw new IllegalArgumentException(
                        "Érvénytelen céljármű a kijáratnál!");
            }
        }

        if (!playerExit || !computerExit) {
            throw new IllegalArgumentException("Hiányzó kijáratok!");
        }
    }

    public void saveGame(Board board, String name, char currentPlayer)
            throws IOException {

        validateSaveName(name);

        SavedGame savedGame = new SavedGame(board, currentPlayer);

        Path directory = Path.of("saves");
        Files.createDirectories(directory);

        List<String> lines = new ArrayList<>();

        lines.add("TURN " + savedGame.currentPlayer());
        lines.add(savedGame.rows() + " " + savedGame.columns());

        for (Exit exit : savedGame.exits()) {
            lines.add("EXIT " + exit.vehicleId() + " " + exit.edge());
        }

        for (Vehicle vehicle : savedGame.vehicles()) {
            lines.add(vehicle.id() + " "
                    + (vehicle.row() + 1) + " "
                    + (vehicle.column() + 1) + " "
                    + vehicle.length() + " "
                    + (vehicle.horizontal() ? "H" : "V"));
        }

        Files.write(directory.resolve(name + ".txt"), lines);
    }

    public SavedGame loadGame(String name) throws IOException {
        validateSaveName(name);

        Path path = Path.of("saves", name + ".txt");
        List<String> lines = Files.readAllLines(path);

        if (lines.size() < 2) {
            throw new IllegalArgumentException("Érvénytelen mentési fájl!");
        }

        String[] turn = lines.get(0).trim().split("\\s+");

        if (turn.length != 2 || !turn[0].equals("TURN")
                || (!turn[1].equals("A") && !turn[1].equals("B"))) {
            throw new IllegalArgumentException("Érvénytelen játékossorrend!");
        }

        char currentPlayer = turn[1].charAt(0);
        Board board = parseBoard(lines.subList(1, lines.size()));

        return new SavedGame(board, currentPlayer);
    }

    private void validateSaveName(String name) {
        if (!name.matches("[a-zA-Z0-9_-]+")) {
            throw new IllegalArgumentException("Érvénytelen mentési név!");
        }
    }
}