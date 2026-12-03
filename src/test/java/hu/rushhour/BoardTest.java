package hu.rushhour;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.PrintStream;
import java.io.PrintWriter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardTest {
    @TempDir
    File folder;

    private Board makeBoard() {
        return new Board(new String[] {
            ".AA..",
            "...C.",
            "BB.C.",
        });
    }

    @Test
    void moves() {
        Board board = makeBoard();
        assertTrue(board.move('A', 2));
        assertEquals('.', board.get(0, 1));
        assertEquals('A', board.get(0, 4));
        assertTrue(board.move('A', -3));
        assertEquals('A', board.get(0, 0));
        assertTrue(board.move('C', -1));
        assertEquals('C', board.get(0, 3));
        assertEquals('.', board.get(2, 3));
        assertTrue(board.move('C', 1));
        assertEquals('C', board.get(2, 3));
    }

    @Test
    void badMoves() {
        Board board = makeBoard();
        assertFalse(board.move('A', 3));
        assertFalse(board.move('B', -1));
        assertFalse(board.move('B', 2));
        assertFalse(board.move('C', 1));
        assertFalse(board.move('C', -2));
        assertFalse(board.move('X', 1));
        assertFalse(board.move('A', 0));
        assertFalse(board.move('.', 1));
        assertFalse(board.move('A', Integer.MIN_VALUE));
        assertFalse(board.move('A', Integer.MAX_VALUE));
        assertEquals('A', board.get(0, 1));
        assertEquals('A', board.get(0, 2));
    }

    @Test
    void possibleMoves() {
        Board board = makeBoard();
        assertTrue(board.canMove('A', 2));
        assertEquals('A', board.get(0, 1));

        assertEquals(3, board.possibleMoves('A').size());
        assertTrue(board.possibleMoves('A').contains(new Move('A', -1)));
        assertTrue(board.possibleMoves('A').contains(new Move('A', 2)));
        assertEquals(1, board.possibleMoves('B').size());
        assertEquals(3, board.vehicles().size());
    }

    @Test
    void exits() {
        Board board = makeBoard();
        assertFalse(board.canExit('A'));
        assertTrue(board.canExit('B'));
        board.move('A', 2);
        assertTrue(board.canExit('A'));
        board.move('B', 1);
        assertFalse(board.canExit('B'));
    }

    @Test
    void printsCoordinatesAndExits() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        makeBoard().print(new PrintStream(output));
        String text = output.toString();
        assertTrue(text.contains("a b c d e"));
        assertTrue(text.contains(" 1  . A A . . >"));
        assertTrue(text.contains(" 3< B B . C ."));
    }

    @Test
    void checksVehicles() {
        assertThrows(IllegalArgumentException.class, () -> new Board(new String[] {"AA.", "..."}));
        assertThrows(IllegalArgumentException.class, () -> new Board(new String[] {"AA.", "BB?"}));
        assertThrows(IllegalArgumentException.class, () -> new Board(new String[] {"AA.C", "BB.C", "...C",
            "...C"}));
        assertThrows(IllegalArgumentException.class, () -> new Board(new String[] {"AA.C", "BB..", "...C"}));
        assertThrows(IllegalArgumentException.class, () -> new Board(new String[] {"AA.C.", "BB..C"}));
        assertThrows(IllegalArgumentException.class, () -> new Board(new String[] {"AA.", "BBC", "..."}));
        assertThrows(IllegalArgumentException.class, () -> new Board(new String[] {"A.", "A.", "BB"}));
        Board.defaultBoard();
    }

    @Test
    void saveAndLoad() throws Exception {
        String fileName = folder + "/palya.txt";
        makeBoard().save(fileName);
        Board loaded = Board.load(fileName);
        assertEquals('A', loaded.get(0, 1));
        assertEquals('C', loaded.get(2, 3));
        assertFalse(loaded.isComputerNext());

        Board board = makeBoard();
        board.setComputerNext(true);
        board.save(fileName);
        assertTrue(Board.load(fileName).isComputerNext());
    }

    @Test
    void badFiles() throws Exception {
        String fileName = folder + "/rossz.txt";
        PrintWriter file = new PrintWriter(fileName);
        file.println("AA.");
        file.println("BB");
        file.close();
        assertThrows(IllegalArgumentException.class, () -> Board.load(fileName));

        String emptyName = folder + "/ures.txt";
        new PrintWriter(emptyName).close();
        assertThrows(IllegalArgumentException.class, () -> Board.load(emptyName));

        String badNext = folder + "/next.txt";
        PrintWriter next = new PrintWriter(badNext);
        next.println("NEXT NOBODY");
        next.println("AA.");
        next.println("BB.");
        next.close();
        assertThrows(IllegalArgumentException.class, () -> Board.load(badNext));

        String onlyNext = folder + "/csaknext.txt";
        PrintWriter only = new PrintWriter(onlyNext);
        only.println("NEXT HUMAN");
        only.close();
        assertThrows(IllegalArgumentException.class, () -> Board.load(onlyNext));
    }
}
