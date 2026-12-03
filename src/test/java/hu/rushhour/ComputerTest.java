package hu.rushhour;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ComputerTest {

    @Test
    void choosesOnlyPossibleMoves() {
        Board board = Board.defaultBoard();
        Computer computer = new Computer(new Random(5));
        for (int i = 0; i < 30; i++) {
            Move move = computer.chooseMove(board);
            assertTrue(board.canMove(move.getCar(), move.getSteps()));
        }
    }

    @Test
    void skipsCarsWithoutMoves() {
        Board board = new Board(new String[] {"AA.", "BBC", "..C"});
        Computer computer = new Computer(new Random(3));
        for (int i = 0; i < 10; i++) {
            Move move = computer.chooseMove(board);
            assertTrue(move.equals(new Move('C', -1)) || move.equals(new Move('A', 1)));
        }
    }

    @Test
    void returnsNullWhenNothingCanMove() {
        Board board = new Board(new String[] {"AA", "BB"});
        Computer computer = new Computer(new Random(1));
        assertNull(computer.chooseMove(board));
        assertEquals(0, board.possibleMoves('A').size());
    }
}
