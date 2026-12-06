package hu.rushhour.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.spy;

import hu.rushhour.model.Board;
import hu.rushhour.model.DefaultExits;
import hu.rushhour.model.Edge;
import hu.rushhour.model.Exit;
import hu.rushhour.model.SavedGame;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FileManagerTest {

    private final FileManager fileManager = new FileManager();

    @TempDir
    Path tempDirectory;

    @Test
    void loadsDefaultBoard() throws IOException {
        Board board = fileManager.loadDefaultBoard();

        assertEquals(6, board.getRows());
        assertEquals(12, board.getColumns());
        assertNotNull(board.getVehicle('A'));
        assertNotNull(board.getVehicle('B'));
        assertEquals(DefaultExits.create(), board.getExits());
    }

    @Test
    void parsesValidBoard() {
        Board board = fileManager.parseBoard(List.of(
                "6 12",
                "A 3 2 2 H",
                "B 4 10 2 H",
                "C 1 5 3 V"
        ));

        assertEquals(3, board.getVehicles().size());
        assertEquals(2, board.getVehicle('A').row());
        assertFalse(board.getVehicle('C').horizontal());
    }

    @Test
    void rejectsEmptyFile() {
        assertThrows(IllegalArgumentException.class,
                () -> fileManager.parseBoard(List.of()));
    }

    @Test
    void rejectsInvalidDimensions() {
        assertThrows(IllegalArgumentException.class,
                () -> fileManager.parseBoard(List.of("6")));
    }

    @Test
    void rejectsInvalidVehicleData() {
        assertThrows(IllegalArgumentException.class,
                () -> fileManager.parseBoard(List.of(
                        "6 12",
                        "A 3 2"
                )));
    }

    @Test
    void rejectsInvalidDirection() {
        assertThrows(IllegalArgumentException.class,
                () -> fileManager.parseBoard(List.of(
                        "6 12",
                        "A 3 2 2 X"
                )));
    }

    @Test
    void rejectsMissingTargetVehicles() {
        assertThrows(IllegalArgumentException.class,
                () -> fileManager.parseBoard(List.of("6 12")));
    }

    @Test
    void loadsExternalFile() throws IOException {
        Path file = tempDirectory.resolve("board.txt");

        Files.write(file, List.of(
                "6 12",
                "A 3 2 2 H",
                "B 4 10 2 H"
        ));

        Board board = fileManager.loadBoard(file.toString());

        assertEquals(2, board.getVehicles().size());
    }

    @Test
    void rejectsMissingFile() {
        assertThrows(IOException.class,
                () -> fileManager.loadBoard(
                        tempDirectory.resolve("missing.txt").toString()));
    }

    @Test
    void rejectsInvalidSaveName() {
        Board board = new Board(6, 12);

        assertThrows(IllegalArgumentException.class,
                () -> fileManager.saveGame(board, "../test", 'A'));
    }

    @Test
    void rejectsInvalidCurrentPlayer() {
        Board board = new Board(6, 12);

        assertThrows(IllegalArgumentException.class,
                () -> fileManager.saveGame(board, "test", 'X'));
    }

    @Test
    void savesAndLoadsGame() throws IOException {
        Board board = fileManager.loadDefaultBoard();

        String name = "test_" + UUID.randomUUID();
        Path path = Path.of("saves", name + ".txt");

        try {
            fileManager.saveGame(board, name, 'A');

            assertTrue(Files.exists(path));

            SavedGame loaded = fileManager.loadGame(name);

            assertEquals('A', loaded.currentPlayer());
            assertEquals(board.getRows(), loaded.rows());
            assertEquals(board.getColumns(), loaded.columns());
            assertEquals(board.getVehicles(), loaded.vehicles());
            assertEquals(board.getExits(), loaded.exits());

        } finally {
            Files.deleteIfExists(path);
        }
    }

    @Test
    void savesAndLoadsComputerTurn() throws IOException {
        Board board = fileManager.loadDefaultBoard();

        String name = "test_" + UUID.randomUUID();
        Path path = Path.of("saves", name + ".txt");

        try {
            fileManager.saveGame(board, name, 'B');

            SavedGame loaded = fileManager.loadGame(name);
            assertEquals('B', loaded.currentPlayer());

        } finally {
            Files.deleteIfExists(path);
        }
    }

    @Test
    void rejectsInvalidLoadName() {
        assertThrows(IllegalArgumentException.class,
                () -> fileManager.loadGame("../test"));
    }

    @Test
    void rejectsMissingSavedGame() {
        String name = "missing_" + UUID.randomUUID();

        assertThrows(IOException.class,
                () -> fileManager.loadGame(name));
    }

    @Test
    void ignoresEmptyLines() {
        Board board = fileManager.parseBoard(List.of(
                "6 12",
                "",
                "A 3 2 2 H",
                "",
                "B 4 10 2 H"
        ));

        assertEquals(2, board.getVehicles().size());
    }

    @Test
    void rejectsVerticalTargetVehicle() {
        assertThrows(IllegalArgumentException.class,
                () -> fileManager.parseBoard(List.of(
                        "6 12",
                        "A 1 1 2 V",
                        "B 4 10 2 H"
                )));
    }

    @Test
    void rejectsInvalidSavedTurn() throws IOException {
        String name = "test_" + UUID.randomUUID();

        Files.createDirectories(Path.of("saves"));
        Path path = Path.of("saves", name + ".txt");

        try {
            Files.write(path, List.of(
                    "TURN X",
                    "6 12",
                    "A 3 2 2 H",
                    "B 4 10 2 H"
            ));

            assertThrows(IllegalArgumentException.class,
                    () -> fileManager.loadGame(name));

        } finally {
            Files.deleteIfExists(path);
        }
    }

    @Test
    void rejectsIncompleteSavedGame() throws IOException {
        String name = "test_" + UUID.randomUUID();

        Files.createDirectories(Path.of("saves"));
        Path path = Path.of("saves", name + ".txt");

        try {
            Files.write(path, List.of("TURN A"));

            assertThrows(IllegalArgumentException.class,
                    () -> fileManager.loadGame(name));

        } finally {
            Files.deleteIfExists(path);
        }
    }

    @Test
    void parsesExplicitExits() {
        Board board = fileManager.parseBoard(List.of(
                "6 12",
                "EXIT A LEFT",
                "EXIT B RIGHT",
                "A 3 2 2 H",
                "B 4 10 2 H"
        ));

        assertEquals(List.of(
                new Exit('A', Edge.LEFT),
                new Exit('B', Edge.RIGHT)
        ), board.getExits());
    }

    @Test
    void usesDefaultExitsWhenNotSpecified() {
        Board board = fileManager.parseBoard(List.of(
                "6 12",
                "A 3 2 2 H",
                "B 4 10 2 H"
        ));

        assertEquals(DefaultExits.create(), board.getExits());
    }

    @Test
    void rejectsInvalidExitData() {
        assertThrows(IllegalArgumentException.class,
                () -> fileManager.parseBoard(List.of(
                        "6 12",
                        "EXIT A",
                        "A 3 2 2 H",
                        "B 4 10 2 H"
                )));
    }

    @Test
    void rejectsInvalidExitVehicleId() {
        assertThrows(IllegalArgumentException.class,
                () -> fileManager.parseBoard(List.of(
                        "6 12",
                        "EXIT AB RIGHT",
                        "A 3 2 2 H",
                        "B 4 10 2 H"
                )));
    }

    @Test
    void rejectsInvalidExitEdge() {
        assertThrows(IllegalArgumentException.class,
                () -> fileManager.parseBoard(List.of(
                        "6 12",
                        "EXIT A UP",
                        "A 3 2 2 H",
                        "B 4 10 2 H"
                )));
    }

    @Test
    void rejectsMissingExit() {
        assertThrows(IllegalArgumentException.class,
                () -> fileManager.parseBoard(List.of(
                        "6 12",
                        "EXIT A RIGHT",
                        "A 3 2 2 H",
                        "B 4 10 2 H"
                )));
    }

    @Test
    void rejectsUnknownExitVehicle() {
        assertThrows(IllegalArgumentException.class,
                () -> fileManager.parseBoard(List.of(
                        "6 12",
                        "EXIT A RIGHT",
                        "EXIT B LEFT",
                        "EXIT C RIGHT",
                        "A 3 2 2 H",
                        "B 4 10 2 H"
                )));
    }

    @Test
    void savesAndLoadsCustomExits() throws IOException {
        Board board = fileManager.parseBoard(List.of(
                "6 12",
                "EXIT A LEFT",
                "EXIT B RIGHT",
                "A 3 2 2 H",
                "B 4 10 2 H"
        ));

        String name = "test_" + UUID.randomUUID();
        Path path = Path.of("saves", name + ".txt");

        try {
            fileManager.saveGame(board, name, 'A');

            SavedGame loaded = fileManager.loadGame(name);

            assertEquals(board.getExits(), loaded.exits());
            assertEquals(board.getVehicles(), loaded.vehicles());

            List<String> lines = Files.readAllLines(path);

            assertTrue(lines.contains("EXIT A LEFT"));
            assertTrue(lines.contains("EXIT B RIGHT"));

        } finally {
            Files.deleteIfExists(path);
        }
    }

    @Test
    void loadsOldSavedGameFormat() throws IOException {
        String name = "test_" + UUID.randomUUID();

        Files.createDirectories(Path.of("saves"));
        Path path = Path.of("saves", name + ".txt");

        try {
            Files.write(path, List.of(
                    "TURN A",
                    "6 12",
                    "A 3 2 2 H",
                    "B 4 10 2 H"
            ));

            SavedGame loaded = fileManager.loadGame(name);

            assertEquals('A', loaded.currentPlayer());
            assertEquals(6, loaded.rows());
            assertEquals(12, loaded.columns());
            assertEquals(2, loaded.vehicles().size());
            assertEquals(DefaultExits.create(), loaded.exits());

        } finally {
            Files.deleteIfExists(path);
        }
    }

    @Test
    void loadsValidDefaultBoardWithoutFallback() throws IOException {
        Board expected = fileManager.loadDefaultBoard();
        Board actual = fileManager.loadDefaultBoardOrFallback();

        assertEquals(expected.getRows(), actual.getRows());
        assertEquals(expected.getColumns(), actual.getColumns());
        assertEquals(expected.getVehicles(), actual.getVehicles());
        assertEquals(expected.getExits(), actual.getExits());
    }

    @Test
    void loadsValidExternalBoardWithoutFallback() throws IOException {
        Path file = tempDirectory.resolve("valid.txt");

        Files.write(file, List.of(
                "4 6",
                "A 1 1 2 H",
                "B 3 4 2 H"
        ));

        Board board = fileManager.loadBoardOrFallback(file.toString());

        assertEquals(4, board.getRows());
        assertEquals(6, board.getColumns());
        assertEquals(2, board.getVehicles().size());
    }

    @Test
    void returnsFallbackWhenFileIsMissing() {
        Path file = tempDirectory.resolve("missing.txt");

        Board board = fileManager.loadBoardOrFallback(file.toString());

        assertFallbackBoard(board);
    }

    @Test
    void returnsFallbackWhenFileIsInvalid() throws IOException {
        Path file = tempDirectory.resolve("invalid.txt");

        Files.write(file, List.of(
                "6 12",
                "INVALID DATA"
        ));

        Board board = fileManager.loadBoardOrFallback(file.toString());

        assertFallbackBoard(board);
    }

    @Test
    void returnsFallbackWhenDefaultBoardIsMissing() throws IOException {
        FileManager manager = spy(new FileManager());

        doThrow(new IOException("Missing default board"))
                .when(manager).loadDefaultBoard();

        Board board = manager.loadDefaultBoardOrFallback();

        assertFallbackBoard(board);
    }

    @Test
    void returnsFallbackWhenDefaultBoardIsInvalid() throws IOException {
        FileManager manager = spy(new FileManager());

        doThrow(new IllegalArgumentException("Invalid default board"))
                .when(manager).loadDefaultBoard();

        Board board = manager.loadDefaultBoardOrFallback();

        assertFallbackBoard(board);
    }

    @Test
    void createsIndependentFallbackBoards() {
        String fileName = tempDirectory.resolve("missing.txt").toString();

        Board first = fileManager.loadBoardOrFallback(fileName);
        Board second = fileManager.loadBoardOrFallback(fileName);

        assertNotSame(first, second);
        assertEquals(first.getVehicles(), second.getVehicles());
        assertEquals(first.getExits(), second.getExits());
    }

    private void assertFallbackBoard(Board board) {
        assertNotNull(board);
        assertEquals(6, board.getRows());
        assertEquals(12, board.getColumns());
        assertEquals(8, board.getVehicles().size());
        assertNotNull(board.getVehicle('A'));
        assertNotNull(board.getVehicle('B'));
        assertEquals(DefaultExits.create(), board.getExits());
        assertFalse(board.isGameOver());
        assertFalse(board.getPossibleMoves('A').isEmpty());
    }
}