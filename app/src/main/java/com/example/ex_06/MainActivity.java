package com.example.ex_06;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;

import java.io.IOException;

public class MainActivity extends AppCompatActivity {

    ImageView imageView;
    TextView txtInfo;
    Bitmap originalBitmap, currentBitmap;
    View parentLayout; // For Snackbar

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Bind Views
        imageView = findViewById(R.id.imageView);
        txtInfo = findViewById(R.id.txtInfo);
        parentLayout = findViewById(android.R.id.content);

        MaterialButton btnPick = findViewById(R.id.btnPick);
        MaterialButton btnFilter = findViewById(R.id.btnFilter);
        MaterialButton btnResize = findViewById(R.id.btnResize);
        MaterialButton btnMerge = findViewById(R.id.btnMerge);
        ImageButton btnReset = findViewById(R.id.btnReset);

        // 1. Pick Image
        btnPick.setOnClickListener(v -> openGallery());

        // 2. Filter (Grayscale)
        btnFilter.setOnClickListener(v -> {
            if (checkBitmap()) applyGrayscale();
        });

        // 3. Resize (50%)
        btnResize.setOnClickListener(v -> {
            if (checkBitmap()) applyResize();
        });

        // 4. Merge (Watermark)
        btnMerge.setOnClickListener(v -> {
            if (checkBitmap()) applyMerge();
        });

        // 5. Reset
        btnReset.setOnClickListener(v -> {
            if (originalBitmap != null) {
                Bitmap.Config config = originalBitmap.getConfig();
                if (config == null) config = Bitmap.Config.ARGB_8888;

                currentBitmap = originalBitmap.copy(config, true);
                imageView.setImageBitmap(currentBitmap);
                updateInfo();
                showMsg("Reverted to original");
            }
        });
    }

    private boolean checkBitmap() {
        if (currentBitmap == null) {
            showMsg("Please select an image from the Gallery first.");
            return false;
        }
        return true;
    }

    private void showMsg(String msg) {
        Snackbar.make(parentLayout, msg, Snackbar.LENGTH_SHORT)
                .setBackgroundTint(getColor(R.color.studio_surface))
                .setTextColor(getColor(R.color.white))
                .show();
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryLauncher.launch(intent);
    }

    ActivityResultLauncher<Intent> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri imageUri = result.getData().getData();
                    try {
                        originalBitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), imageUri);
                        currentBitmap = originalBitmap.copy(Bitmap.Config.ARGB_8888, true);
                        imageView.setImageBitmap(currentBitmap);
                        updateInfo();
                        showMsg("Image Loaded Successfully");
                    } catch (IOException e) {
                        e.printStackTrace();
                        showMsg("Failed to load image");
                    }
                }
            });

    private void applyGrayscale() {
        Bitmap grayBitmap = Bitmap.createBitmap(currentBitmap.getWidth(), currentBitmap.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(grayBitmap);
        Paint paint = new Paint();

        ColorMatrix colorMatrix = new ColorMatrix();
        colorMatrix.setSaturation(0);
        ColorMatrixColorFilter filter = new ColorMatrixColorFilter(colorMatrix);
        paint.setColorFilter(filter);

        canvas.drawBitmap(currentBitmap, 0, 0, paint);
        currentBitmap = grayBitmap;
        imageView.setImageBitmap(currentBitmap);
        showMsg("Applied B&W Filter");
    }

    private void applyResize() {
        int newWidth = currentBitmap.getWidth() / 2;
        int newHeight = currentBitmap.getHeight() / 2;

        if (newWidth > 0 && newHeight > 0) {
            currentBitmap = Bitmap.createScaledBitmap(currentBitmap, newWidth, newHeight, false);
            imageView.setImageBitmap(currentBitmap);
            updateInfo();
            showMsg("Image Resized to 50%");
        }
    }

    private void applyMerge() {
        Bitmap.Config config = currentBitmap.getConfig();
        if (config == null) config = Bitmap.Config.ARGB_8888;

        Bitmap mergedBitmap = Bitmap.createBitmap(currentBitmap.getWidth(), currentBitmap.getHeight(), config);
        Canvas canvas = new Canvas(mergedBitmap);

        canvas.drawBitmap(currentBitmap, 0, 0, null);

        // Use standard Android Icon for watermark to avoid crashes
        Bitmap watermark = BitmapFactory.decodeResource(getResources(), R.mipmap.ic_launcher);

        int w = currentBitmap.getWidth() / 6; // Smaller watermark
        int h = w;

        if (w > 0 && h > 0) {
            Bitmap scaledWatermark = Bitmap.createScaledBitmap(watermark, w, h, false);
            float left = currentBitmap.getWidth() - w - 40;
            float top = currentBitmap.getHeight() - h - 40;

            // Add slight transparency to watermark
            Paint paint = new Paint();
            paint.setAlpha(150); // 0-255

            canvas.drawBitmap(scaledWatermark, left, top, paint);

            currentBitmap = mergedBitmap;
            imageView.setImageBitmap(currentBitmap);
            showMsg("Watermark Added");
        }
    }

    private void updateInfo() {
        if (currentBitmap != null) {
            String info = "Resolution: " + currentBitmap.getWidth() + " x " + currentBitmap.getHeight() + " px";
            txtInfo.setText(info);
        }
    }
}