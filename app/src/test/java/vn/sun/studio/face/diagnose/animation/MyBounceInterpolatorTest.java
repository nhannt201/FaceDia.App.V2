package vn.sun.studio.face.diagnose.animation;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class MyBounceInterpolatorTest {
    @Test
    public void testGetInterpolation() {
        MyBounceInterpolator interpolator = new MyBounceInterpolator(1, 10);
        float result = interpolator.getInterpolation(0.5f);
        assertEquals(0.8279502, result, 0.001f);
    }
}
