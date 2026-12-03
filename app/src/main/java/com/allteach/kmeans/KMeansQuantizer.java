package com.allteach.kmeans;

import java.util.Arrays;
import java.util.Random;

/**
 * שלד התלמיד: עד השלמת המשימות quantize מחזירה עותק של התמונה המקורית.
 * מניחים פיקסלים אטומים בפורמט ARGB.
 */
public class KMeansQuantizer {
    public static class RGBPoint {
        public int r;
        public int g;
        public int b;

        public RGBPoint(int r, int g, int b) {
            this.r = r;
            this.g = g;
            this.b = b;
        }

        public static RGBPoint fromPixel(int pixel) {
            int r = (pixel >> 16) & 0xFF;
            int g = (pixel >> 8) & 0xFF;
            int b = pixel & 0xFF;
            return new RGBPoint(r, g, b);
        }

        public int toPixel() {
            return 0xFF000000 | (r << 16) | (g << 8) | b;
        }

        public double distanceSquared(RGBPoint other) {
            // TODO 1: חשבו את סכום ריבועי ההפרשים של R, G ו-B.
            return 0;
        }
    }

    public static int[] quantize(int[] pixels, int k, int maxIterations, long seed) {
        if (pixels == null || pixels.length == 0) {
            throw new IllegalArgumentException("The pixel array must not be null or empty");
        }
        if (k <= 0 || maxIterations <= 0) {
            throw new IllegalArgumentException("k and maxIterations must be positive");
        }

        RGBPoint[] points = new RGBPoint[pixels.length];
        for (int i = 0; i < pixels.length; i++) {
            points[i] = RGBPoint.fromPixel(pixels[i]);
        }

        Random random = new Random(seed);
        RGBPoint[] centroids = new RGBPoint[k];
        for (int j = 0; j < k; j++) {
            RGBPoint selected = points[random.nextInt(points.length)];
            centroids[j] = new RGBPoint(selected.r, selected.g, selected.b);
        }

        int[] assignments = new int[points.length];
        Arrays.fill(assignments, -1);

        for (int iteration = 0; iteration < maxIterations; iteration++) {
            boolean changed = false;

            // TODO 2: מצאו לכל נקודה את המרכז הקרוב ועדכנו assignments.
            // אם שיוך כלשהו השתנה, עדכנו changed ל-true.

            if (!changed) {
                break;
            }

            // TODO 3: סכמו כל רכיב בצבעי כל קבוצה במערכי long וספרו נקודות.
            // עדכנו כל מרכז לממוצע רכיבי קבוצתו; קבוצה ריקה אינה משנה מרכז.
        }

        // TODO 4: שייכו מחדש כל פיקסל למרכז הסופי הקרוב ובנו מערך תוצאה.
        // בינתיים זו הדגמה בלבד: עותק של המקור, לא צמצום צבעים.
        return Arrays.copyOf(pixels, pixels.length);
    }
}
