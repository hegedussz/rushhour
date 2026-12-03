package hu.rushhour;

import java.util.ArrayList;
import java.util.Random;

public class Computer {
    private Random random;

    public Computer(Random random) {
        this.random = random;
    }

    public Move chooseMove(Board board) {
        ArrayList<Character> cars = board.vehicles();
        while (!cars.isEmpty()) {
            int index = random.nextInt(cars.size());
            char car = cars.get(index);
            ArrayList<Move> moves = board.possibleMoves(car);
            if (!moves.isEmpty()) {
                return moves.get(random.nextInt(moves.size()));
            }
            cars.remove(index);
        }
        return null;
    }
}
