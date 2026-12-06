package hu.rushhour.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class SavedGameTest {

    @Test
    void createsSavedGameWithHumanPlayer() {
        Board board = new Board(6, 12);
        SavedGame savedGame = new SavedGame(board, 'A');

        assertEquals(6, savedGame.rows());
        assertEquals(12, savedGame.columns());
        assertEquals(board.getVehicles(), savedGame.vehicles());
        assertEquals(board.getExits(), savedGame.exits());
        assertEquals('A', savedGame.currentPlayer());
    }

    @Test
    void createsSavedGameWithComputerPlayer() {
        Board board = new Board(6, 12);
        SavedGame savedGame = new SavedGame(board, 'B');

        assertEquals('B', savedGame.currentPlayer());
    }

    @Test
    void rejectsNullBoard() {
        assertThrows(NullPointerException.class,
                () -> new SavedGame(null, 'A'));
    }

    @Test
    void rejectsInvalidPlayer() {
        Board board = new Board(6, 12);

        assertThrows(IllegalArgumentException.class,
                () -> new SavedGame(board, 'X'));
    }

    @Test
    void rejectsInvalidDimensions() {
        assertThrows(IllegalArgumentException.class,
                () -> new SavedGame(
                        0, 12, List.of(), DefaultExits.create(), 'A'));

        assertThrows(IllegalArgumentException.class,
                () -> new SavedGame(
                        6, 0, List.of(), DefaultExits.create(), 'A'));
    }

    @Test
    void savedGameDoesNotChangeWhenBoardChanges() {
        Board board = new Board(6, 12);
        board.addVehicle(new Vehicle('A', 0, 0, 2, true));

        SavedGame savedGame = new SavedGame(board, 'A');

        assertTrue(board.applyMove(new Move('A', 1)));

        assertEquals(0, savedGame.vehicles().get(0).column());
        assertEquals(1, board.getVehicle('A').column());
    }

    @Test
    void vehicleListCannotBeModified() {
        Board board = new Board(6, 12);
        SavedGame savedGame = new SavedGame(board, 'A');

        assertThrows(UnsupportedOperationException.class,
                () -> savedGame.vehicles().add(
                        new Vehicle('A', 0, 0, 2, true)));
    }

    @Test
    void exitListCannotBeModified() {
        Board board = new Board(6, 12);
        SavedGame savedGame = new SavedGame(board, 'A');

        assertThrows(UnsupportedOperationException.class,
                () -> savedGame.exits().clear());
    }

    @Test
    void copiesOriginalLists() {
        List<Vehicle> vehicles = new ArrayList<>();
        vehicles.add(new Vehicle('A', 0, 0, 2, true));

        List<Exit> exits = new ArrayList<>(DefaultExits.create());

        SavedGame savedGame = new SavedGame(
                6, 12, vehicles, exits, 'A');

        vehicles.clear();
        exits.clear();

        assertEquals(1, savedGame.vehicles().size());
        assertEquals(2, savedGame.exits().size());
    }

    @Test
    void restoresBoardFromSavedGame() {
        Board board = new Board(6, 12);
        board.addVehicle(new Vehicle('A', 0, 0, 2, true));

        SavedGame savedGame = new SavedGame(board, 'A');
        Board restoredBoard = savedGame.restoreBoard();

        assertNotSame(board, restoredBoard);
        assertEquals(board.getRows(), restoredBoard.getRows());
        assertEquals(board.getColumns(), restoredBoard.getColumns());
        assertEquals(board.getVehicles(), restoredBoard.getVehicles());
        assertEquals(board.getExits(), restoredBoard.getExits());
    }

    @Test
    void restoredBoardDoesNotChangeSavedGame() {
        Board board = new Board(6, 12);
        board.addVehicle(new Vehicle('A', 0, 0, 2, true));

        SavedGame savedGame = new SavedGame(board, 'A');
        Board restoredBoard = savedGame.restoreBoard();

        assertTrue(restoredBoard.applyMove(new Move('A', 1)));

        assertEquals(0, savedGame.vehicles().get(0).column());
        assertEquals(1, restoredBoard.getVehicle('A').column());
    }

    @Test
    void restoresIndependentBoards() {
        Board board = new Board(6, 12);
        SavedGame savedGame = new SavedGame(board, 'A');

        assertNotSame(
                savedGame.restoreBoard(),
                savedGame.restoreBoard());
    }
}