package hu.rushhour;

import java.util.Random;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Board board;
        try {
            board = Board.load("palyak/alap.txt");
        } catch (Exception e) {
            System.out.println("Nem sikerült betölteni a pályát, az alap pálya indul. (" + e.getMessage() + ")");
            board = Board.defaultBoard();
        }

        Scanner in = new Scanner(System.in);
        Computer computer = new Computer(new Random());
        Scores scores = new Scores("jdbc:sqlite:scores.db");
        Game game = new Game(board, in, System.out, computer, scores);
        game.start();
    }
}
