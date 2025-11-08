package com.example.tourguideapp;


import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.tourguideapp.adapters.ImageGalleryAdapter;
import com.example.tourguideapp.models.TourLocation;
import com.google.firebase.firestore.FirebaseFirestore;

public class LocationDetailsActivity extends AppCompatActivity {

    private TextView nameTextView, addressTextView, historyTextView;
    private TextView timingsTextView, entryFeeTextView, bestTimeTextView;
    private RecyclerView imageGallery;
    private FirebaseFirestore db;
    private String locationId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_location_details);

        db = FirebaseFirestore.getInstance();
        locationId = getIntent().getStringExtra("location_id");

        // Initialize views
        nameTextView = findViewById(R.id.locationName);
        addressTextView = findViewById(R.id.locationAddress);
        historyTextView = findViewById(R.id.locationHistory);
        timingsTextView = findViewById(R.id.locationTimings);
        entryFeeTextView = findViewById(R.id.locationEntryFee);
        bestTimeTextView = findViewById(R.id.locationBestTime);
        imageGallery = findViewById(R.id.imageGallery);

        imageGallery.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));

        loadLocationDetails();
    }

    private void loadLocationDetails() {
        db.collection("locations").document(locationId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    TourLocation location = documentSnapshot.toObject(TourLocation.class);
                    if (location != null) {
                        displayLocationDetails(location);
                    }
                });
    }

    private void displayLocationDetails(TourLocation location) {
        nameTextView.setText(location.getName());
        addressTextView.setText(location.getAddress());
        historyTextView.setText(location.getHistory());
        timingsTextView.setText("Timings: " + (location.getTimings() != null ?
                location.getTimings() : "N/A"));
        entryFeeTextView.setText("Entry Fee: " + (location.getEntryFee() != null ?
                location.getEntryFee() : "N/A"));
        bestTimeTextView.setText("Best Time to Visit: " +
                (location.getBestTimeToVisit() != null ? location.getBestTimeToVisit() : "N/A"));

        if (location.getImageUrls() != null && !location.getImageUrls().isEmpty()) {
            ImageGalleryAdapter adapter = new ImageGalleryAdapter(this, location.getImageUrls());
            imageGallery.setAdapter(adapter);
        }
    }
}