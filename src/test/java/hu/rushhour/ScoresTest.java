package hu.rushhour;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ScoresTest {
    @TempDir
    File folder;

    @Test
    void countsWins() throws Exception {
        Scores scores = new Scores("jdbc:sqlite:" + folder + "/test.db");
        assertEquals(0, scores.list().size());

        scores.addWin("Béla");
        scores.addWin("Ada");
        scores.addWin("Ada");

        ArrayList<String> list = scores.list();
        assertEquals(2, list.size());
        assertEquals("Ada: 2", list.get(0));
        assertEquals("Béla: 1", list.get(1));
    }
}
