package com.allteach.kmeans;

import org.junit.Test;
import static org.junit.Assert.*;

public class KMeansQuantizerTest {
    @Test
    public void colorPackingRoundTripsOpaquePixel() {
        int pixel = 0xFF12A3F4;
        assertEquals(pixel, KMeansQuantizer.RGBPoint.fromPixel(pixel).toPixel());
    }

    @Test
    public void resultHasSameLengthAndDoesNotMutateInput() {
        int[] pixels = {0xFF010203, 0xFFABCDEF, 0xFF102030};
        int[] original = pixels.clone();
        int[] result = KMeansQuantizer.quantize(pixels, 2, 10, 42);
        assertEquals(pixels.length, result.length);
        assertArrayEquals(original, pixels);
        assertNotSame(pixels, result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsEmptyPixels() {
        KMeansQuantizer.quantize(new int[0], 2, 10, 42);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsInvalidK() {
        KMeansQuantizer.quantize(new int[]{0xFF000000}, 0, 10, 42);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsInvalidIterationLimit() {
        KMeansQuantizer.quantize(new int[]{0xFF000000}, 1, 0, 42);
    }
}
