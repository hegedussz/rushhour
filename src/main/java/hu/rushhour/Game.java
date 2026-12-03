package hu.rushhour;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileNotFoundException;
import java.io.PrintStream;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Scanner;

public class Game {
    private static final Logger log = LoggerFactory.getLogger(Game.class);

    private Board board;
    private Scanner in;
    private PrintStream out;
    private Computer computer;
    private Scores scores;
    private String name;

    public Game(Board board, Scanner in, PrintStream out, Computer computer, Scores scores) {
        this.board = board;
        this.in = in;
        this.out = out;
        this.computer = computer;
        this.scores = scores;
    }

    public void start() {
        out.print("Add meg a neved: ");
        name = in.nextLine();
        log.info("Új játék, játékos: " + name);
        out.println("Parancsok: move A 2 | exit | save fájl | load fájl | scores | quit");
        board.print(out);

        boolean running = true;
        if (board.isComputerNext()) {
            board.setComputerNext(false);
            if (computerMove()) {
                running = false;
            }
        }
        while (running && in.hasNextLine()) {
            String[] words = in.nextLine().trim().split(" ");
            switch (words[0]) {
                case "move":
                    boolean gameOver = humanMove(words);
                    if (gameOver) {
                        running = false;
                    }
                    break;
                case "exit":
                    if (board.canExit('A')) {
                        out.println(name + " nyert!");
                        log.info(name + " nyert.");
                        saveWin(name);
                        running = false;
                    } else {
                        out.println("Az A autó még nem ért ki a jobb szélre.");
                    }
                    break;
                case "save":
                    save(words);
                    break;
                case "load":
                    if (load(words)) {
                        running = false;
                    }
                    break;
                case "scores":
                    showScores();
                    break;
                case "quit":
                    running = false;
                    break;
                default:
                    out.println("Ismeretlen parancs.");
            }
        }
        log.info("Vége a játéknak.");
    }

    private boolean humanMove(String[] words) {
        if (words.length != 3) {
            out.println("Így kell lépni: move A 2");
            return false;
        }
        char car = words[1].toUpperCase().charAt(0);
        int steps;
        try {
            steps = Integer.parseInt(words[2]);
        } catch (NumberFormatException e) {
            out.println("A lépésszám egész szám legyen.");
            return false;
        }
        if (!board.move(car, steps)) {
            out.println("Ezt a lépést nem lehet megtenni.");
            return false;
        }
        log.info(name + " lépett: " + car + " " + steps);
        board.print(out);
        return computerMove();
    }

    private boolean computerMove() {
        if (board.canExit('B')) {
            out.println("A gép kivezette a B autót. A gép nyert!");
            log.info("A gép nyert.");
            saveWin("Gép");
            return true;
        }
        Move move = computer.chooseMove(board);
        if (move == null) {
            out.println("A gép nem tud lépni.");
            return false;
        }
        board.move(move.getCar(), move.getSteps());
        out.println("A gép lépése: " + move);
        log.info("A gép lépett: " + move);
        board.print(out);
        return false;
    }

    private void save(String[] words) {
        if (words.length != 2) {
            out.println("Add meg a fájl nevét!");
            return;
        }
        try {
            board.save(words[1]);
            out.println("Mentve.");
            log.info("Mentés: " + words[1]);
        } catch (FileNotFoundException e) {
            out.println("Nem sikerült a mentés.");
        }
    }

    private boolean load(String[] words) {
        if (words.length != 2) {
            out.println("Add meg a fájl nevét!");
            return false;
        }
        try {
            board = Board.load(words[1]);
        } catch (FileNotFoundException e) {
            out.println("Nincs ilyen fájl.");
            return false;
        } catch (IllegalArgumentException e) {
            out.println(e.getMessage());
            return false;
        }
        log.info("Betöltés: " + words[1]);
        board.print(out);
        if (board.isComputerNext()) {
            board.setComputerNext(false);
            return computerMove();
        }
        return false;
    }

    private void showScores() {
        try {
            ArrayList<String> list = scores.list();
            out.println("Eredmények:");
            for (String line : list) {
                out.println(line);
            }
        } catch (SQLException e) {
            out.println("Adatbázis hiba.");
        }
    }

    private void saveWin(String winner) {
        try {
            scores.addWin(winner);
        } catch (SQLException e) {
            out.println("Nem sikerült elmenteni az eredményt.");
        }
    }
}
