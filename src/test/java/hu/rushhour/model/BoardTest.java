package hu.rushhour.model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BoardTest {

    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board(6, 12);
        board.addVehicle(new Vehicle('A', 2, 1, 2, true));
        board.addVehicle(new Vehicle('B', 3, 9, 2, true));
    }

    @Test
    void checksBoardDimensions() {
        assertEquals(6, board.getRows());
        assertEquals(12, board.getColumns());
    }

    @Test
    void rejectsInvalidDimensions() {
        assertThrows(IllegalArgumentException.class,
                () -> new Board(0, 12));

        assertThrows(IllegalArgumentException.class,
                () -> new Board(6, 0));
    }

    @Test
    void findsExistingVehicle() {
        assertNotNull(board.getVehicle('A'));
        assertNull(board.getVehicle('Z'));
    }

    @Test
    void checksBoardBoundaries() {
        assertTrue(board.isInside(0, 0));
        assertTrue(board.isInside(5, 11));
        assertFalse(board.isInside(-1, 0));
        assertFalse(board.isInside(0, -1));
        assertFalse(board.isInside(6, 0));
        assertFalse(board.isInside(0, 12));
    }

    @Test
    void checksEmptyCells() {
        assertTrue(board.isEmpty(0, 0));
        assertFalse(board.isEmpty(2, 1));
        assertFalse(board.isEmpty(2, 2));
    }

    @Test
    void movesVehicle() {
        assertTrue(board.applyMove(new Move('A', 2)));
        assertEquals(3, board.getVehicle('A').column());
    }

    @Test
    void rejectsUnknownVehicle() {
        assertFalse(board.canMove(new Move('Z', 1)));
        assertFalse(board.applyMove(new Move('Z', 1)));
    }

    @Test
    void rejectsBlockedMove() {
        board.addVehicle(new Vehicle('C', 0, 4, 3, false));

        assertFalse(board.canMove(new Move('A', 3)));
        assertFalse(board.applyMove(new Move('A', 3)));
    }

    @Test
    void rejectsMoveOutsideBoard() {
        assertFalse(board.canMove(new Move('A', -2)));
        assertFalse(board.canMove(new Move('B', 3)));
    }

    @Test
    void movesVerticalVehicle() {
        board.addVehicle(new Vehicle('C', 0, 4, 3, false));

        assertTrue(board.applyMove(new Move('C', 3)));
        assertEquals(3, board.getVehicle('C').row());
    }

    @Test
    void findsPossibleMoves() {
        assertFalse(board.getPossibleMoves('A').isEmpty());
        assertTrue(board.getPossibleMoves('Z').isEmpty());
    }

    @Test
    void playerWinsByExiting() {
        assertTrue(board.applyMove(new Move('A', 11)));
        assertTrue(board.isGameOver());
        assertEquals('A', board.getWinner());
    }

    @Test
    void computerWinsByExiting() {
        assertTrue(board.applyMove(new Move('B', -11)));
        assertTrue(board.isGameOver());
        assertEquals('B', board.getWinner());
    }

    @Test
    void rejectsMovesAfterGameOver() {
        board.applyMove(new Move('A', 11));

        assertFalse(board.canMove(new Move('B', -1)));
    }

    @Test
    void rejectsBlockedExit() {
        board.addVehicle(new Vehicle('C', 0, 4, 3, false));

        assertFalse(board.canMove(new Move('A', 11)));
        assertFalse(board.isGameOver());
    }

    @Test
    void returnsImmutableVehicleList() {
        assertThrows(UnsupportedOperationException.class,
                () -> board.getVehicles().clear());
    }

    @Test
    void rejectsDuplicateVehicle() {
        assertThrows(IllegalArgumentException.class,
                () -> board.addVehicle(
                        new Vehicle('A', 0, 0, 2, true)));
    }

    @Test
    void rejectsOverlappingVehicle() {
        assertThrows(IllegalArgumentException.class,
                () -> board.addVehicle(
                        new Vehicle('C', 2, 1, 2, true)));
    }

    @Test
    void rejectsVehicleOutsideBoard() {
        assertThrows(IllegalArgumentException.class,
                () -> board.addVehicle(
                        new Vehicle('C', 0, 11, 2, true)));
    }

    @Test
    void rejectsVerticalVehicleOutsideBoard() {
        assertThrows(IllegalArgumentException.class,
                () -> board.addVehicle(
                        new Vehicle('C', 5, 0, 2, false)));
    }

    @Test
    void movesVehicleLeft() {
        assertTrue(board.applyMove(new Move('A', -1)));
        assertEquals(0, board.getVehicle('A').column());
    }

    @Test
    void movesVerticalVehicleUp() {
        board.addVehicle(new Vehicle('C', 3, 4, 2, false));

        assertTrue(board.applyMove(new Move('C', -2)));
        assertEquals(1, board.getVehicle('C').row());
    }

    @Test
    void rejectsBlockedComputerExit() {
        board.addVehicle(new Vehicle('C', 2, 5, 3, false));

        assertFalse(board.canMove(new Move('B', -11)));
    }

    @Test
    void includesPlayerExitInPossibleMoves() {
        assertTrue(board.getPossibleMoves('A')
                .contains(new Move('A', 11)));
    }

    @Test
    void includesComputerExitInPossibleMoves() {
        assertTrue(board.getPossibleMoves('B')
                .contains(new Move('B', -11)));
    }

    @Test
    void printsBoard() {
        assertDoesNotThrow(() -> board.printBoard());
    }

    @Test
    void gameIsNotOverInitially() {
        assertFalse(board.isGameOver());
        assertEquals('\0', board.getWinner());
    }

    @Test
    void removesWinningVehicle() {
        board.applyMove(new Move('A', 11));

        assertNull(board.getVehicle('A'));
    }

    @Test
    void usesDefaultExits() {
        assertEquals(DefaultExits.create(), board.getExits());
    }

    @Test
    void supportsCustomRightExit() {
        Board customBoard = new Board(6, 12,
                List.of(new Exit('X', Edge.RIGHT)));

        customBoard.addVehicle(
                new Vehicle('X', 2, 1, 2, true));

        assertTrue(customBoard.canExit(new Move('X', 11)));
        assertTrue(customBoard.applyMove(new Move('X', 11)));
        assertTrue(customBoard.isGameOver());
        assertEquals('X', customBoard.getWinner());
        assertNull(customBoard.getVehicle('X'));
    }

    @Test
    void supportsCustomLeftExit() {
        Board customBoard = new Board(6, 12,
                List.of(new Exit('Y', Edge.LEFT)));

        customBoard.addVehicle(
                new Vehicle('Y', 3, 9, 2, true));

        assertTrue(customBoard.canExit(new Move('Y', -11)));
        assertTrue(customBoard.applyMove(new Move('Y', -11)));
        assertEquals('Y', customBoard.getWinner());
    }

    @Test
    void includesCustomExitInPossibleMoves() {
        Board customBoard = new Board(6, 12,
                List.of(new Exit('X', Edge.RIGHT)));

        customBoard.addVehicle(
                new Vehicle('X', 2, 1, 2, true));

        assertTrue(customBoard.getPossibleMoves('X')
                .contains(new Move('X', 11)));
    }

    @Test
    void rejectsExitInWrongDirection() {
        Board customBoard = new Board(6, 12,
                List.of(new Exit('X', Edge.LEFT)));

        customBoard.addVehicle(
                new Vehicle('X', 2, 1, 2, true));

        assertFalse(customBoard.canExit(new Move('X', 11)));
        assertFalse(customBoard.canMove(new Move('X', 11)));
        assertTrue(customBoard.canExit(new Move('X', -3)));
    }

    @Test
    void rejectsBlockedCustomExit() {
        Board customBoard = new Board(6, 12,
                List.of(new Exit('X', Edge.RIGHT)));

        customBoard.addVehicle(
                new Vehicle('X', 2, 1, 2, true));
        customBoard.addVehicle(
                new Vehicle('C', 0, 4, 3, false));

        assertFalse(customBoard.canExit(new Move('X', 11)));
        assertFalse(customBoard.applyMove(new Move('X', 11)));
        assertFalse(customBoard.isGameOver());
    }

    @Test
    void rejectsExitForVehicleWithoutAssignedExit() {
        Board customBoard = new Board(6, 12,
                List.of(new Exit('X', Edge.RIGHT)));

        customBoard.addVehicle(
                new Vehicle('A', 2, 1, 2, true));

        assertFalse(customBoard.canExit(new Move('A', 11)));
        assertFalse(customBoard.canMove(new Move('A', 11)));
        assertFalse(customBoard.getPossibleMoves('A')
                .contains(new Move('A', 11)));
    }

    @Test
    void rejectsExitForVerticalVehicle() {
        Board customBoard = new Board(6, 12,
                List.of(new Exit('X', Edge.RIGHT)));

        customBoard.addVehicle(
                new Vehicle('X', 2, 1, 2, false));

        assertFalse(customBoard.canExit(new Move('X', 11)));
        assertFalse(customBoard.canMove(new Move('X', 11)));
    }

    @Test
    void returnsImmutableExitList() {
        assertThrows(UnsupportedOperationException.class,
                () -> board.getExits().clear());
    }

    @Test
    void copiesOriginalExitList() {
        List<Exit> exits = new ArrayList<>();
        exits.add(new Exit('X', Edge.RIGHT));

        Board customBoard = new Board(6, 12, exits);

        exits.clear();

        assertEquals(
                List.of(new Exit('X', Edge.RIGHT)),
                customBoard.getExits());
    }

    @Test
    void printsLowercaseColumnLabelsAndNumberedRows() {
        String output = captureBoardOutput(board);
        String[] lines = output.split("\\R");

        assertEquals(
                "a b c d e f g h i j k l",
                lines[0].trim().replaceAll("\\s+", " "));

        assertEquals(7, lines.length);

        for (int row = 1; row <= 6; row++) {
            assertEquals(
                    String.valueOf(row),
                    lines[row].trim().split("\\s+")[0]);
        }
    }

    @Test
    void printsColumnLabelsBeyondZ() {
        Board wideBoard = new Board(2, 28);

        String output = captureBoardOutput(wideBoard);
        String[] labels = output.split("\\R")[0]
                .trim().split("\\s+");

        assertEquals(28, labels.length);
        assertEquals("a", labels[0]);
        assertEquals("z", labels[25]);
        assertEquals("aa", labels[26]);
        assertEquals("ab", labels[27]);
    }

    private String captureBoardOutput(Board targetBoard) {
        ByteArrayOutputStream output =
                new ByteArrayOutputStream();

        PrintStream originalOut = System.out;

        try (PrintStream printStream =
                     new PrintStream(output, true,
                             StandardCharsets.UTF_8)) {

            System.setOut(printStream);
            targetBoard.printBoard();

        } finally {
            System.setOut(originalOut);
        }

        return output.toString(StandardCharsets.UTF_8);
    }
}