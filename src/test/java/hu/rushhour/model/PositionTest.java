package hu.rushhour.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class PositionTest {

    @Test
    void createsValidPosition() {
        Position position = new Position(2, 5);

        assertEquals(2, position.row());
        assertEquals(5, position.column());
    }

    @Test
    void acceptsZeroCoordinates() {
        Position position = new Position(0, 0);

        assertEquals(0, position.row());
        assertEquals(0, position.column());
    }

    @Test
    void rejectsNegativeRow() {
        assertThrows(IllegalArgumentException.class,
                () -> new Position(-1, 0));
    }

    @Test
    void rejectsNegativeColumn() {
        assertThrows(IllegalArgumentException.class,
                () -> new Position(0, -1));
    }

    @Test
    void equalPositionsHaveEqualHashCodes() {
        Position first = new Position(2, 5);
        Position second = new Position(2, 5);

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void differentPositionsAreNotEqual() {
        assertNotEquals(
                new Position(2, 5),
                new Position(3, 5));
    }
}