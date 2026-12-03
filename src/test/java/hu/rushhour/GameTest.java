package hu.rushhour;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GameTest {
    @TempDir
    File folder;

    private Computer computer = mock(Computer.class);
    private Scores scores = mock(Scores.class);
    private ByteArrayOutputStream output = new ByteArrayOutputStream();

    private String play(Board board, String input) {
        Game game = new Game(board, new Scanner(input), new PrintStream(output), computer, scores);
        game.start();
        return output.toString();
    }

    @Test
    void humanWins() throws Exception {
        Board board = new Board(new String[] {".AA.", "..BB"});
        when(computer.chooseMove(any(Board.class))).thenReturn(new Move('B', -1));
        String text = play(board, "Ada\nexit\nmove A 1\nexit\n");
        assertTrue(text.contains("még nem ért ki"));
        assertTrue(text.contains("A gép lépése: B -1"));
        assertTrue(text.contains("Ada nyert!"));
        verify(scores).addWin("Ada");
    }

    @Test
    void wrongCommands() {
        Board board = new Board(new String[] {".AA.", "..BB"});
        String text = play(board, "Ada\nmove A\nmove A x\nmove A 5\nmove A -2147483648\nvalami\nquit\n");
        assertTrue(text.contains("Így kell lépni"));
        assertTrue(text.contains("egész szám"));
        assertTrue(text.contains("nem lehet megtenni"));
        assertTrue(text.contains("Ismeretlen parancs"));
    }

    @Test
    void computerWins() throws Exception {
        Board board = new Board(new String[] {".AA.", "BB.."});
        doThrow(new SQLException()).when(scores).addWin("Gép");
        String text = play(board, "Ada\nmove A 1\n");
        assertTrue(text.contains("A gép nyert!"));
        assertTrue(text.contains("Nem sikerült elmenteni"));
    }

    @Test
    void computerCannotMove() {
        Board board = new Board(new String[] {".AA.", "..BB"});
        when(computer.chooseMove(any(Board.class))).thenReturn(null);
        String text = play(board, "Ada\nmove A -1\nquit\n");
        assertTrue(text.contains("A gép nem tud lépni."));
    }

    @Test
    void saveAndLoad() throws Exception {
        Board board = new Board(new String[] {".AA.", "..BB"});
        String saved = folder + "/mentes.txt";
        String empty = folder + "/ures.txt";
        new PrintWriter(empty).close();
        String text = play(board, "Ada\nsave\nsave " + saved + "\nsave " + folder + "/nincs/x.txt\nload\nload "
                + saved + "\nload " + folder + "/nincs.txt\nload " + empty + "\nquit\n");
        assertTrue(text.contains("Add meg a fájl nevét!"));
        assertTrue(text.contains("Mentve."));
        assertTrue(text.contains("Nem sikerült a mentés."));
        assertTrue(text.contains("Nincs ilyen fájl."));
        assertTrue(text.contains("Üres a pályafájl."));
        assertTrue(Board.load(saved).get(0, 1) == 'A');
    }

    @Test
    void computerContinuesAfterLoading() throws Exception {
        Board saved = new Board(new String[] {".AA.", "..BB"});
        saved.setComputerNext(true);
        String fileName = folder + "/gep.txt";
        saved.save(fileName);
        when(computer.chooseMove(any(Board.class))).thenReturn(new Move('B', -1));
        String text = play(new Board(new String[] {"AA.", "BB."}), "Ada\nload " + fileName + "\nquit\n");
        assertTrue(text.contains("A gép lépése: B -1"));
    }

    @Test
    void computerWinsRightAfterLoading() throws Exception {
        Board saved = new Board(new String[] {".AA.", "BB.."});
        saved.setComputerNext(true);
        String fileName = folder + "/gep.txt";
        saved.save(fileName);
        String text = play(new Board(new String[] {"AA.", ".BB"}), "Ada\nload " + fileName + "\nmove A 1\n");
        assertTrue(text.contains("A gép nyert!"));
        assertFalse(text.contains("nem lehet megtenni"));
    }

    @Test
    void computerStartsIfStartBoardSaysSo() throws Exception {
        Board board = new Board(new String[] {".AA.", "BB.."});
        board.setComputerNext(true);
        String text = play(board, "Ada\nquit\n");
        assertTrue(text.contains("A gép nyert!"));
        verify(scores).addWin("Gép");
    }

    @Test
    void showScores() throws Exception {
        ArrayList<String> list = new ArrayList<>();
        list.add("Ada: 2");
        when(scores.list()).thenReturn(list);
        String text = play(new Board(new String[] {"AA.", "BB."}), "Ada\nscores\n");
        assertTrue(text.contains("Ada: 2"));
    }

    @Test
    void scoresDatabaseError() throws Exception {
        when(scores.list()).thenThrow(new SQLException());
        String text = play(new Board(new String[] {"AA.", "BB."}), "Ada\nscores\n");
        assertTrue(text.contains("Adatbázis hiba."));
    }
}
