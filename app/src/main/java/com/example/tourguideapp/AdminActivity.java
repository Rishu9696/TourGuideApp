package com.example.tourguideapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tourguideapp.adapters.AdminLocationsAdapter;
import com.example.tourguideapp.models.TourLocation;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AdminActivity extends AppCompatActivity {

    private RecyclerView locationsRecyclerView;
    private Button addLocationButton;
    private FirebaseFirestore db;
    private FirebaseStorage storage;
    private AdminLocationsAdapter adapter;
    private List<Uri> selectedImages = new ArrayList<>();
    private static final int PICK_IMAGES_REQUEST = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();

        locationsRecyclerView = findViewById(R.id.adminLocationsRecyclerView);
        addLocationButton = findViewById(R.id.addLocationButton);

        setupRecyclerView();
        loadLocations();

        addLocationButton.setOnClickListener(v -> showAddLocationDialog());
    }

    private void setupRecyclerView() {
        locationsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AdminLocationsAdapter(this, new ArrayList<>(),
                new AdminLocationsAdapter.OnLocationActionListener() {
                    @Override
                    public void onEdit(TourLocation location) {
                        showEditLocationDialog(location);
                    }

                    @Override
                    public void onDelete(TourLocation location) {
                        deleteLocation(location);
                    }
                });
        locationsRecyclerView.setAdapter(adapter);
    }

    private void loadLocations() {
        db.collection("locations")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<TourLocation> locations = new ArrayList<>();
                    queryDocumentSnapshots.forEach(doc -> {
                        TourLocation location = doc.toObject(TourLocation.class);
                        location.setId(doc.getId());
                        locations.add(location);
                    });
                    adapter.updateLocations(locations);
                });
    }

    private void showAddLocationDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_location, null);

        EditText nameEdit = dialogView.findViewById(R.id.nameEdit);
        EditText addressEdit = dialogView.findViewById(R.id.addressEdit);
        EditText historyEdit = dialogView.findViewById(R.id.historyEdit);
        EditText latitudeEdit = dialogView.findViewById(R.id.latitudeEdit);
        EditText longitudeEdit = dialogView.findViewById(R.id.longitudeEdit);
        EditText timingsEdit = dialogView.findViewById(R.id.timingsEdit);
        EditText entryFeeEdit = dialogView.findViewById(R.id.entryFeeEdit);
        EditText bestTimeEdit = dialogView.findViewById(R.id.bestTimeEdit);
        CheckBox featuredCheckbox = dialogView.findViewById(R.id.featuredCheckbox);
        Button selectImagesButton = dialogView.findViewById(R.id.selectImagesButton);

        selectImagesButton.setOnClickListener(v -> selectImages());

        new AlertDialog.Builder(this)
                .setTitle("Add New Location")
                .setView(dialogView)
                .setPositiveButton("Add", (dialog, which) -> {
                    String name = nameEdit.getText().toString();
                    String address = addressEdit.getText().toString();
                    String history = historyEdit.getText().toString();
                    double latitude = Double.parseDouble(latitudeEdit.getText().toString());
                    double longitude = Double.parseDouble(longitudeEdit.getText().toString());
                    String timings = timingsEdit.getText().toString();
                    String entryFee = entryFeeEdit.getText().toString();
                    String bestTime = bestTimeEdit.getText().toString();
                    boolean isFeatured = featuredCheckbox.isChecked();

                    uploadImagesAndCreateLocation(name, address, history, latitude, longitude,
                            timings, entryFee, bestTime, isFeatured);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void selectImages() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        startActivityForResult(Intent.createChooser(intent, "Select Images"), PICK_IMAGES_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGES_REQUEST && resultCode == RESULT_OK && data != null) {
            selectedImages.clear();
            if (data.getClipData() != null) {
                int count = data.getClipData().getItemCount();
                for (int i = 0; i < count; i++) {
                    Uri imageUri = data.getClipData().getItemAt(i).getUri();
                    selectedImages.add(imageUri);
                }
            } else if (data.getData() != null) {
                selectedImages.add(data.getData());
            }
            Toast.makeText(this, selectedImages.size() + " images selected", Toast.LENGTH_SHORT).show();
        }
    }

    private void uploadImagesAndCreateLocation(String name, String address, String history,
                                               double latitude, double longitude, String timings,
                                               String entryFee, String bestTime, boolean isFeatured) {
        if (selectedImages.isEmpty()) {
            createLocation(name, address, history, latitude, longitude, timings,
                    entryFee, bestTime, isFeatured, new ArrayList<>());
            return;
        }

        List<String> imageUrls = new ArrayList<>();
        final int[] uploadCount = {0};

        for (Uri imageUri : selectedImages) {
            String fileName = UUID.randomUUID().toString();
            StorageReference imageRef = storage.getReference().child("locations/" + fileName);

            imageRef.putFile(imageUri)
                    .addOnSuccessListener(taskSnapshot ->
                            imageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                                imageUrls.add(uri.toString());
                                uploadCount[0]++;

                                if (uploadCount[0] == selectedImages.size()) {
                                    createLocation(name, address, history, latitude, longitude,
                                            timings, entryFee, bestTime, isFeatured, imageUrls);
                                }
                            })
                    )
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Image upload failed", Toast.LENGTH_SHORT).show()
                    );
        }
    }

    private void createLocation(String name, String address, String history, double latitude,
                                double longitude, String timings, String entryFee,
                                String bestTime, boolean isFeatured, List<String> imageUrls) {
        TourLocation location = new TourLocation(name, address, history, latitude, longitude, imageUrls);
        location.setTimings(timings);
        location.setEntryFee(entryFee);
        location.setBestTimeToVisit(bestTime);
        location.setFeatured(isFeatured);

        db.collection("locations")
                .add(location)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Location added successfully", Toast.LENGTH_SHORT).show();
                    selectedImages.clear();
                    loadLocations();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error adding location", Toast.LENGTH_SHORT).show()
                );
    }

    private void showEditLocationDialog(TourLocation location) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_location, null);

        EditText nameEdit = dialogView.findViewById(R.id.nameEdit);
        EditText addressEdit = dialogView.findViewById(R.id.addressEdit);
        EditText historyEdit = dialogView.findViewById(R.id.historyEdit);
        EditText latitudeEdit = dialogView.findViewById(R.id.latitudeEdit);
        EditText longitudeEdit = dialogView.findViewById(R.id.longitudeEdit);
        EditText timingsEdit = dialogView.findViewById(R.id.timingsEdit);
        EditText entryFeeEdit = dialogView.findViewById(R.id.entryFeeEdit);
        EditText bestTimeEdit = dialogView.findViewById(R.id.bestTimeEdit);
        CheckBox featuredCheckbox = dialogView.findViewById(R.id.featuredCheckbox);

        // Pre-fill existing data
        nameEdit.setText(location.getName());
        addressEdit.setText(location.getAddress());
        historyEdit.setText(location.getHistory());
        latitudeEdit.setText(String.valueOf(location.getLatitude()));
        longitudeEdit.setText(String.valueOf(location.getLongitude()));
        timingsEdit.setText(location.getTimings());
        entryFeeEdit.setText(location.getEntryFee());
        bestTimeEdit.setText(location.getBestTimeToVisit());
        featuredCheckbox.setChecked(location.isFeatured());

        new AlertDialog.Builder(this)
                .setTitle("Edit Location")
                .setView(dialogView)
                .setPositiveButton("Update", (dialog, which) -> {
                    location.setName(nameEdit.getText().toString());
                    location.setAddress(addressEdit.getText().toString());
                    location.setHistory(historyEdit.getText().toString());
                    location.setLatitude(Double.parseDouble(latitudeEdit.getText().toString()));
                    location.setLongitude(Double.parseDouble(longitudeEdit.getText().toString()));
                    location.setTimings(timingsEdit.getText().toString());
                    location.setEntryFee(entryFeeEdit.getText().toString());
                    location.setBestTimeToVisit(bestTimeEdit.getText().toString());
                    location.setFeatured(featuredCheckbox.isChecked());

                    updateLocation(location);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void updateLocation(TourLocation location) {
        db.collection("locations").document(location.getId())
                .set(location)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Location updated", Toast.LENGTH_SHORT).show();
                    loadLocations();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error updating location", Toast.LENGTH_SHORT).show()
                );
    }

    private void deleteLocation(TourLocation location) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Location")
                .setMessage("Are you sure you want to delete " + location.getName() + "?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    db.collection("locations").document(location.getId())
                            .delete()
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(this, "Location deleted", Toast.LENGTH_SHORT).show();
                                loadLocations();
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(this, "Error deleting location", Toast.LENGTH_SHORT).show()
                            );
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}