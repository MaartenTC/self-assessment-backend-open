package nl.alliander.assessment.adapterTest.dataTest;

import nl.alliander.assessment.global.Err;
import nl.alliander.assessment.global.Ok;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ResultTest {
    @Test
    void okTest() {
        Ok<Integer, String> ok = new Ok<>("value");
        assertTrue(ok.isOk());
        assertFalse(ok.isErr());
    }

    @Test
    void errorTest() {
        Err<Integer, String> err = new Err<>(1);
        assertTrue(err.isErr());
        assertFalse(err.isOk());
    }

    @Test
    void okMapTest() {
        Ok<Integer, Integer> ok = new Ok<>(200);
        Ok<Integer, String> ok2 = (Ok<Integer, String>) ok.map(Object::toString);
        assertEquals("200", ok2.value());
    }

    @Test
    void errorMapTest() {
        Err<Integer, Integer> err = new Err<>(500);
        Err<String, Integer> err2 = (Err<String, Integer>) err.mapError(Object::toString);
        assertEquals("500", err2.error());
    }
}
