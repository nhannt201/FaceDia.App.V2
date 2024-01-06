package vn.sun.studio.face.diagnose.library;


import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class FeatureTest {
    @Test
    public void testIsJSONValid_returnsTrueForValidJSON() {
        String validJSON = "{\"name\":\"John\", \"age\":30, \"city\":\"New York\"}";
        assertTrue(Feature.isJSONValid(validJSON));
    }

    @Test
    public void testIsJSONValid_returnsTrueForValidJSONArray() {
        String validJSONArray = "[\"red\", \"green\", \"blue\"]";
        assertTrue(Feature.isJSONValid(validJSONArray));
    }

}
