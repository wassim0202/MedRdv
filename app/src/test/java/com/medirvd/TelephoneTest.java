package com.medirvd;

import org.junit.Test;
import static org.junit.Assert.*;

public class TelephoneTest {
    @Test public void formatsMarocains() {
        for (String value : new String[]{"0612345678","07 12 34 56 78","05-22-11-22-33","+212612345678"})
            assertTrue(value, Telephone.valid(value));
        assertEquals("+212612345678", Telephone.normalize("+212 6 12 34 56 78"));
    }
    @Test public void rejetteLesNumerosInvalides() {
        for (String value : new String[]{null,"","123","06123456789","061234567a","+2120612345678","0412345678"})
            assertFalse(value, Telephone.valid(value));
    }
}
