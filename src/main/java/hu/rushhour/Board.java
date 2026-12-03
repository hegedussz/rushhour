package hu.rushhour;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Scanner;

public class Board {
    private char[][] cells;
    private int rows;
    private int columns;
    private boolean computerNext;

    public Board(String[] lines) {
        rows = lines.length;
        columns = lines[0].length();
        cells = new char[rows][columns];
        for (int r = 0; r < rows; r++) {
            if (lines[r].length() != columns) {
                throw new IllegalArgumentException("A pálya sorai nem egyforma hosszúak.");
            }
            for (int c = 0; c < columns; c++) {
                char ch = lines[r].charAt(c);
                if (ch != '.' && (ch < 'A' || ch > 'Z')) {
                    throw new IllegalArgumentException("Hibás karakter a pályán: " + ch);
                }
                cells[r][c] = ch;
            }
        }
        check();
    }

    public static Board defaultBoard() {
        return new Board(new String[] {
            "....C.......",
            "....C.EEE...",
            ".AA.C.......",
            ".....D..BB..",
            ".....D......",
            "............",
        });
    }

    public static Board load(String fileName) throws FileNotFoundException {
        Scanner file = new Scanner(new File(fileName));
        ArrayList<String> lines = new ArrayList<>();
        while (file.hasNextLine()) {
            String line = file.nextLine().trim();
            if (!line.isEmpty()) {
                lines.add(line);
            }
        }
        file.close();

        boolean computerNext = false;
        if (!lines.isEmpty() && lines.get(0).startsWith("NEXT")) {
            if (lines.get(0).equals("NEXT COMPUTER")) {
                computerNext = true;
            } else if (!lines.get(0).equals("NEXT HUMAN")) {
                throw new IllegalArgumentException("Hibás sor: " + lines.get(0));
            }
            lines.remove(0);
        }

        if (lines.isEmpty()) {
            throw new IllegalArgumentException("Üres a pályafájl.");
        }
        String[] array = new String[lines.size()];
        for (int i = 0; i < lines.size(); i++) {
            array[i] = lines.get(i);
        }
        Board board = new Board(array);
        board.setComputerNext(computerNext);
        return board;
    }

    public void save(String fileName) throws FileNotFoundException {
        PrintWriter file = new PrintWriter(fileName);
        if (computerNext) {
            file.println("NEXT COMPUTER");
        } else {
            file.println("NEXT HUMAN");
        }
        for (int r = 0; r < rows; r++) {
            file.println(new String(cells[r]));
        }
        file.close();
    }

    private void check() {
        if (positionsOf('A').isEmpty() || positionsOf('B').isEmpty()) {
            throw new IllegalArgumentException("Nincs A vagy B autó a pályán.");
        }
        for (char car : vehicles()) {
            ArrayList<Position> list = positionsOf(car);
            Position first = list.get(0);
            Position last = list.get(list.size() - 1);
            boolean horizontal = first.getRow() == last.getRow()
                    && last.getColumn() - first.getColumn() + 1 == list.size();
            boolean vertical = first.getColumn() == last.getColumn()
                    && last.getRow() - first.getRow() + 1 == list.size();
            if (!horizontal && !vertical) {
                throw new IllegalArgumentException("Rossz autó: " + car);
            }
            if (list.size() < 2 || list.size() > 3) {
                throw new IllegalArgumentException("Az autó csak 2 vagy 3 hosszú lehet: " + car);
            }
            if ((car == 'A' || car == 'B') && !horizontal) {
                throw new IllegalArgumentException("Az A és B autó csak vízszintes lehet.");
            }
        }
    }

    public boolean isComputerNext() {
        return computerNext;
    }

    public void setComputerNext(boolean computerNext) {
        this.computerNext = computerNext;
    }

    public char get(int row, int column) {
        return cells[row][column];
    }

    public ArrayList<Position> positionsOf(char car) {
        ArrayList<Position> list = new ArrayList<>();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                if (cells[r][c] == car) {
                    list.add(new Position(r, c));
                }
            }
        }
        return list;
    }

    public ArrayList<Character> vehicles() {
        ArrayList<Character> list = new ArrayList<>();
        for (char car = 'A'; car <= 'Z'; car++) {
            if (!positionsOf(car).isEmpty()) {
                list.add(car);
            }
        }
        return list;
    }

    public void print(PrintStream out) {
        out.print("    ");
        for (int c = 0; c < columns; c++) {
            out.print((char) ('a' + c) + " ");
        }
        out.println();

        int rowA = positionsOf('A').get(0).getRow();
        int rowB = positionsOf('B').get(0).getRow();
        for (int r = 0; r < rows; r++) {
            if (r + 1 < 10) {
                out.print(" ");
            }
            out.print(r + 1);
            if (r == rowB) {
                out.print("< ");
            } else {
                out.print("  ");
            }
            for (int c = 0; c < columns; c++) {
                out.print(cells[r][c] + " ");
            }
            if (r == rowA) {
                out.print(">");
            }
            out.println();
        }
    }

    public boolean move(char car, int steps) {
        if (!canMove(car, steps)) {
            return false;
        }
        ArrayList<Position> list = positionsOf(car);
        boolean horizontal = list.get(0).getRow() == list.get(1).getRow();
        for (Position p : list) {
            cells[p.getRow()][p.getColumn()] = '.';
        }
        for (Position p : list) {
            if (horizontal) {
                cells[p.getRow()][p.getColumn() + steps] = car;
            } else {
                cells[p.getRow() + steps][p.getColumn()] = car;
            }
        }
        return true;
    }

    public boolean canMove(char car, int steps) {
        int max = Math.max(rows, columns);
        if (steps == 0 || steps > max || steps < -max || car == '.') {
            return false;
        }
        ArrayList<Position> list = positionsOf(car);
        if (list.isEmpty()) {
            return false;
        }
        Position first = list.get(0);
        Position last = list.get(list.size() - 1);
        boolean horizontal = first.getRow() == last.getRow();

        for (int i = 1; i <= Math.abs(steps); i++) {
            int r;
            int c;
            if (horizontal) {
                r = first.getRow();
                if (steps > 0) {
                    c = last.getColumn() + i;
                } else {
                    c = first.getColumn() - i;
                }
            } else {
                c = first.getColumn();
                if (steps > 0) {
                    r = last.getRow() + i;
                } else {
                    r = first.getRow() - i;
                }
            }
            if (r < 0 || r >= rows || c < 0 || c >= columns) {
                return false;
            }
            if (cells[r][c] != '.') {
                return false;
            }
        }
        return true;
    }

    public ArrayList<Move> possibleMoves(char car) {
        ArrayList<Move> moves = new ArrayList<>();
        int max = Math.max(rows, columns);
        for (int steps = 1; steps <= max; steps++) {
            if (canMove(car, steps)) {
                moves.add(new Move(car, steps));
            }
            if (canMove(car, -steps)) {
                moves.add(new Move(car, -steps));
            }
        }
        return moves;
    }

    public boolean canExit(char car) {
        ArrayList<Position> list = positionsOf(car);
        if (car == 'A') {
            return list.get(list.size() - 1).getColumn() == columns - 1;
        }
        return list.get(0).getColumn() == 0;
    }
}
