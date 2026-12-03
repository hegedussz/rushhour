package hu.rushhour;

import java.util.Objects;

public class Move {
    private final char car;
    private final int steps;

    public Move(char car, int steps) {
        this.car = car;
        this.steps = steps;
    }

    public char getCar() {
        return car;
    }

    public int getSteps() {
        return steps;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Move other = (Move) o;
        return car == other.car && steps == other.steps;
    }

    @Override
    public int hashCode() {
        return Objects.hash(car, steps);
    }

    @Override
    public String toString() {
        return car + " " + steps;
    }
}
