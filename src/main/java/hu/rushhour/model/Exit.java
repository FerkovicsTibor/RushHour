package hu.rushhour.model;

import java.util.Objects;

public record Exit(char vehicleId, Edge edge) {

    public Exit {
        Objects.requireNonNull(edge, "A kijárat oldala kötelező!");
    }
}