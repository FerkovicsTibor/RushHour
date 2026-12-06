package hu.rushhour.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ExitTest {

    @Test
    void createsRightExit() {
        Exit exit = new Exit('A', Edge.RIGHT);

        assertEquals('A', exit.vehicleId());
        assertEquals(Edge.RIGHT, exit.edge());
    }

    @Test
    void createsLeftExit() {
        Exit exit = new Exit('B', Edge.LEFT);

        assertEquals('B', exit.vehicleId());
        assertEquals(Edge.LEFT, exit.edge());
    }

    @Test
    void supportsCustomVehicleId() {
        Exit exit = new Exit('X', Edge.RIGHT);

        assertEquals('X', exit.vehicleId());
    }

    @Test
    void rejectsNullEdge() {
        assertThrows(NullPointerException.class,
                () -> new Exit('A', null));
    }

    @Test
    void equalExitsHaveEqualHashCodes() {
        Exit first = new Exit('A', Edge.RIGHT);
        Exit second = new Exit('A', Edge.RIGHT);

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void differentExitsAreNotEqual() {
        assertNotEquals(
                new Exit('A', Edge.RIGHT),
                new Exit('A', Edge.LEFT));

        assertNotEquals(
                new Exit('A', Edge.RIGHT),
                new Exit('B', Edge.RIGHT));
    }
}