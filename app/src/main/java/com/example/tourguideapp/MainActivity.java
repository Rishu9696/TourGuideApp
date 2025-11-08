package com.example.tourguideapp;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import android.content.Context;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tourguideapp.adapters.FeaturedPlacesAdapter;
import com.example.tourguideapp.adapters.SearchResultsAdapter;
import com.example.tourguideapp.models.TourLocation;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private FirebaseFirestore db;
    private EditText searchBox;
    private RecyclerView featuredRecyclerView;
    private RecyclerView searchResultsRecyclerView;
    private BottomSheetBehavior bottomSheetBehavior;
    private FeaturedPlacesAdapter featuredAdapter;
    private SearchResultsAdapter searchAdapter;
    private List<TourLocation> allLocations = new ArrayList<>();
    private FusedLocationProviderClient fusedLocationClient;
    private View adminAccessArea;
    private long lastPressTime = 0;
    private int pressCount = 0;

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = FirebaseFirestore.getInstance();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Initialize UI components
        searchBox = findViewById(R.id.searchBox);
        featuredRecyclerView = findViewById(R.id.featuredRecyclerView);
        searchResultsRecyclerView = findViewById(R.id.searchResultsRecyclerView);
        View bottomSheet = findViewById(R.id.bottomSheet);
        adminAccessArea = findViewById(R.id.adminAccessArea);

        // Setup Bottom Sheet
        bottomSheetBehavior = BottomSheetBehavior.from(bottomSheet);
        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_COLLAPSED);

        // Setup RecyclerViews
        setupRecyclerViews();

        // Setup Map
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        // Setup Search
        setupSearch();

        // Setup Admin Access (5 quick taps on hidden area)
        setupAdminAccess();

        // Load locations from Firebase
        loadLocations();
    }

    private void setupRecyclerViews() {
        featuredRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        featuredAdapter = new FeaturedPlacesAdapter(this, new ArrayList<>(), location -> {
            openLocationDetails(location);
        });
        featuredRecyclerView.setAdapter(featuredAdapter);

        searchResultsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        searchAdapter = new SearchResultsAdapter(this, new ArrayList<>(), location -> {
            openLocationDetails(location);
            searchResultsRecyclerView.setVisibility(View.GONE);
            searchBox.setText("");
        });
        searchResultsRecyclerView.setAdapter(searchAdapter);
    }

    private void setupSearch() {
        searchBox.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() > 0) {
                    searchLocations(s.toString());
                    searchResultsRecyclerView.setVisibility(View.VISIBLE);
                } else {
                    searchResultsRecyclerView.setVisibility(View.GONE);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
        searchBox.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH) {
                // Hide keyboard
                android.view.inputmethod.InputMethodManager imm =
                        (android.view.inputmethod.InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                imm.hideSoftInputFromWindow(searchBox.getWindowToken(), 0);
                return true;
            }
            return false;
        });
    }

    private void setupAdminAccess() {
        adminAccessArea.setOnClickListener(v -> {
            long currentTime = System.currentTimeMillis();
            if (currentTime - lastPressTime < 500) {
                pressCount++;
                if (pressCount >= 5) {
                    openAdminPanel();
                    pressCount = 0;
                }
            } else {
                pressCount = 1;
            }
            lastPressTime = currentTime;
        });
    }

    private void loadLocations() {
        db.collection("locations")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        allLocations.clear();
                        List<TourLocation> featuredLocations = new ArrayList<>();

                        for (QueryDocumentSnapshot document : task.getResult()) {
                            TourLocation location = document.toObject(TourLocation.class);
                            location.setId(document.getId());
                            allLocations.add(location);

                            if (location.isFeatured()) {
                                featuredLocations.add(location);
                            }

                            // Add markers to map
                            if (mMap != null) {
                                addMarkerToMap(location);
                            }
                        }

                        featuredAdapter.updateLocations(featuredLocations);
                    } else {
                        Toast.makeText(this, "Error loading locations", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void addMarkerToMap(TourLocation location) {
        LatLng position = new LatLng(location.getLatitude(), location.getLongitude());
        mMap.addMarker(new MarkerOptions()
                        .position(position)
                        .title(location.getName()))
                .setTag(location);
    }

    private void searchLocations(String query) {
        List<TourLocation> results = new ArrayList<>();
        String lowerQuery = query.toLowerCase();

        for (TourLocation location : allLocations) {
            if (location.getName().toLowerCase().contains(lowerQuery) ||
                    location.getAddress().toLowerCase().contains(lowerQuery)) {
                results.add(location);
            }
        }

        searchAdapter.updateLocations(results);
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;

        // Focus on India
        LatLng india = new LatLng(20.5937, 78.9629);
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(india, 5));

        // Enable location if permission granted
        enableMyLocation();

        // Set marker click listener
        mMap.setOnMarkerClickListener(marker -> {
            TourLocation location = (TourLocation) marker.getTag();
            if (location != null) {
                openLocationDetails(location);
            }
            return false;
        });

        // Load existing markers
        for (TourLocation location : allLocations) {
            addMarkerToMap(location);
        }
    }

    private void enableMyLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            mMap.setMyLocationEnabled(true);
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
        }
    }

    private void openLocationDetails(TourLocation location) {
        Intent intent = new Intent(this, LocationDetailsActivity.class);
        intent.putExtra("location_id", location.getId());
        startActivity(intent);
    }

    private void openAdminPanel() {
        Toast.makeText(this, "Admin Access Granted", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, AdminActivity.class);
        startActivity(intent);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                enableMyLocation();
            }
        }
    }
}
