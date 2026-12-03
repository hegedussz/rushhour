package hu.rushhour;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class ValueObjectTest {

    @Test
    void positionEquality() {
        Position p = new Position(2, 3);
        assertEquals(p, p);
        assertEquals(new Position(2, 3), p);
        assertEquals(new Position(2, 3).hashCode(), p.hashCode());
        assertNotEquals(new Position(3, 3), p);
        assertNotEquals(new Position(2, 4), p);
        assertNotEquals("c3", p);
    }

    @Test
    void moveEquality() {
        Move m = new Move('A', 2);
        assertEquals(m, m);
        assertEquals(new Move('A', 2), m);
        assertEquals(new Move('A', 2).hashCode(), m.hashCode());
        assertNotEquals(new Move('B', 2), m);
        assertNotEquals(new Move('A', -2), m);
        assertNotEquals("A 2", m);
        assertEquals("A 2", m.toString());
    }
}
