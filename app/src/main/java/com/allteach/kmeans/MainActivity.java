package com.allteach.kmeans;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private static final int WIDTH = 240;
    private static final int HEIGHT = 160;
    private static final int MAX_ITERATIONS = 20;
    private static final long SEED = 42L;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private int[] original;
    private ImageView resultImage;
    private TextView status;
    private Button runButton;
    private Spinner kSpinner;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        original = makeSample();
        buildScreen();
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(24, 24, 24, 24);
        scroll.addView(layout);
        setContentView(scroll);

        TextView title = new TextView(this);
        title.setText("K-Means: מעבדת צבעים");
        title.setTextSize(24);
        layout.addView(title);

        TextView instructions = new TextView(this);
        instructions.setText("בחרו K והריצו. בשלד המקורי התוצאה זהה למקור: השלימו את ארבע משימות ה-TODO כדי לצמצם צבעים.");
        layout.addView(instructions);

        TextView originalLabel = new TextView(this);
        originalLabel.setText("תמונת מקור");
        layout.addView(originalLabel);
        ImageView originalImage = new ImageView(this);
        originalImage.setImageBitmap(bitmapFrom(original));
        originalImage.setAdjustViewBounds(true);
        layout.addView(originalImage, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 360));

        kSpinner = new Spinner(this);
        String[] choices = {"2", "4", "8", "16"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, choices);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        kSpinner.setAdapter(adapter);
        kSpinner.setSelection(1);
        layout.addView(kSpinner);

        runButton = new Button(this);
        runButton.setText("הרצה");
        runButton.setOnClickListener(view -> runQuantization());
        layout.addView(runButton);

        status = new TextView(this);
        status.setText("ממתין להרצה. התמונה נוצרת במכשיר ואין צורך בהרשאות.");
        layout.addView(status);
        resultImage = new ImageView(this);
        resultImage.setAdjustViewBounds(true);
        layout.addView(resultImage, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 360));
    }

    private void runQuantization() {
        final int k = Integer.parseInt(kSpinner.getSelectedItem().toString());
        runButton.setEnabled(false);
        kSpinner.setEnabled(false);
        status.setText("מחשב ברקע...");
        worker.execute(() -> {
            long start = System.nanoTime();
            try {
                int[] result = KMeansQuantizer.quantize(original, k, MAX_ITERATIONS, SEED);
                long elapsedMs = (System.nanoTime() - start) / 1_000_000;
                int colors = countColors(result);
                double mse = mse(original, result);
                Bitmap bitmap = bitmapFrom(result);
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    resultImage.setImageBitmap(bitmap);
                    status.setText("K=" + k + " | צבעים בפלט: " + colors
                            + " | שגיאה ממוצעת לפיקסל: " + String.format(java.util.Locale.US, "%.2f", mse)
                            + " | זמן חישוב: " + elapsedMs + " ms\n"
                            + "תוצאה תקינה לאחר השלמת המשימות צריכה להכיל לכל היותר K צבעים.");
                    runButton.setEnabled(true);
                    kSpinner.setEnabled(true);
                });
            } catch (RuntimeException error) {
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        status.setText("שגיאה בחישוב: " + error.toString());
                        runButton.setEnabled(true);
                        kSpinner.setEnabled(true);
                    }
                });
            }
        });
    }

    private Bitmap bitmapFrom(int[] pixels) {
        return Bitmap.createBitmap(pixels, WIDTH, HEIGHT, Bitmap.Config.ARGB_8888);
    }

    private int countColors(int[] pixels) {
        Set<Integer> colors = new HashSet<>();
        for (int pixel : pixels) {
            colors.add(pixel & 0x00FFFFFF);
        }
        return colors.size();
    }

    private double mse(int[] first, int[] second) {
        if (first.length != second.length || first.length == 0) {
            throw new IllegalArgumentException("Images must have the same nonzero size");
        }
        double sum = 0;
        for (int i = 0; i < first.length; i++) {
            int dr = Color.red(first[i]) - Color.red(second[i]);
            int dg = Color.green(first[i]) - Color.green(second[i]);
            int db = Color.blue(first[i]) - Color.blue(second[i]);
            sum += dr * dr + dg * dg + db * db;
        }
        return sum / first.length;
    }

    private int[] makeSample() {
        int[] pixels = new int[WIDTH * HEIGHT];
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                int r;
                int g;
                int b;
                if (y < 95) {
                    r = 30 + x / 5;
                    g = 100 + y;
                    b = 190 + x / 5;
                } else {
                    r = 30 + x / 8;
                    g = 110 + (y - 95);
                    b = 35 + x / 8;
                }
                int dx = x - 180;
                int dy = y - 40;
                if (dx * dx + dy * dy < 22 * 22) {
                    r = 255;
                    g = 205;
                    b = 45;
                }
                if (x > 65 && x < 82 && y > 115 && y < 145) {
                    r = 230;
                    g = 35;
                    b = 60;
                }
                pixels[y * WIDTH + x] = Color.rgb(r, g, b);
            }
        }
        return pixels;
    }

    @Override
    protected void onDestroy() {
        worker.shutdownNow();
        super.onDestroy();
    }
}
