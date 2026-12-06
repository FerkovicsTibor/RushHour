package hu.rushhour.model;

import java.util.List;

public final class DefaultExits {

    private DefaultExits() {
    }

    public static List<Exit> create() {
        return List.of(
                new Exit('A', Edge.RIGHT),
                new Exit('B', Edge.LEFT)
        );
    }
}