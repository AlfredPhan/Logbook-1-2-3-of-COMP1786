package com.example.imageviewerapp;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    // UI Components
    private ImageView imageView;
    private Button btnPrevious, btnNext;
    private TextView textViewCounter, textViewImageTitle, textViewImageInfo;

    // Image array - store all image resource IDs
    private int[] images = {
            R.drawable.liver1,
            R.drawable.liver2,
            R.drawable.liver3,
            R.drawable.liver4,
            R.drawable.liver5,
            R.drawable.liver6
    };

    // Image titles array
    private String[] imageTitles = {
            "Premier League Champions 2024",
            "Liverpool Squad",
            "Victory Celebration",
            "Champions League Glory",
            "Liverpool FC Legacy",
            "FA Cup Winners 2023"
    };

    // Current image index
    private int currentIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize views
        initializeViews();

        // Display first image
        displayImage();

        // Set up button listeners
        setupButtonListeners();
    }

    /**
     * Initialize all UI components
     */
    private void initializeViews() {
        imageView = findViewById(R.id.imageView);
        btnPrevious = findViewById(R.id.btnPrevious);
        btnNext = findViewById(R.id.btnNext);
        textViewCounter = findViewById(R.id.textViewCounter);
        textViewImageTitle = findViewById(R.id.textViewImageTitle);
        textViewImageInfo = findViewById(R.id.textViewImageInfo);
    }

    /**
     * Set up click listeners for navigation buttons
     */
    private void setupButtonListeners() {
        // Previous button
        btnPrevious.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showPreviousImage();
            }
        });

        // Next button
        btnNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showNextImage();
            }
        });
    }

    /**
     * Display the current image and update UI
     */
    private void displayImage() {
        // Set image to ImageView
        imageView.setImageResource(images[currentIndex]);

        // Update counter text
        String counterText = getString(R.string.image_counter,
                currentIndex + 1,
                images.length);
        textViewCounter.setText(counterText);

        // Update image title
        textViewImageTitle.setText(imageTitles[currentIndex]);

        // Update info text
        String infoText = "You are viewing image " + (currentIndex + 1) +
                " of " + images.length + " - Liverpool FC Gallery";
        textViewImageInfo.setText(infoText);

        // Update button states
        updateButtonStates();
    }

    /**
     * Show previous image
     */
    private void showPreviousImage() {
        if (currentIndex > 0) {
            currentIndex--;
            displayImage();

            // Add smooth transition effect
            imageView.setAlpha(0f);
            imageView.animate().alpha(1f).setDuration(300);
        } else {
            // Already at first image
            showToast(getString(R.string.toast_first_image));
        }
    }

    /**
     * Show next image
     */
    private void showNextImage() {
        if (currentIndex < images.length - 1) {
            currentIndex++;
            displayImage();

            // Add smooth transition effect
            imageView.setAlpha(0f);
            imageView.animate().alpha(1f).setDuration(300);
        } else {
            // Already at last image
            showToast(getString(R.string.toast_last_image));
        }
    }

    /**
     * Update button enabled/disabled states based on current position
     */
    private void updateButtonStates() {
        // Disable Previous button if at first image
        btnPrevious.setEnabled(currentIndex > 0);
        btnPrevious.setAlpha(currentIndex > 0 ? 1.0f : 0.5f);

        // Disable Next button if at last image
        btnNext.setEnabled(currentIndex < images.length - 1);
        btnNext.setAlpha(currentIndex < images.length - 1 ? 1.0f : 0.5f);
    }

    /**
     * Show toast message
     */
    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    /**
     * Save current index when activity is destroyed (for rotation handling)
     */
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("currentIndex", currentIndex);
    }

    /**
     * Restore current index when activity is recreated
     */
    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        currentIndex = savedInstanceState.getInt("currentIndex", 0);
        displayImage();
    }
}