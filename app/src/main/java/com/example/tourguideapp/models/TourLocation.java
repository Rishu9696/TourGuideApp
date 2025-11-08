package com.example.tourguideapp.models;

import java.util.List;

public class TourLocation {
    private String id;
    private String name;
    private String address;
    private String history;
    private double latitude;
    private double longitude;
    private List<String> imageUrls;
    private String timings;
    private String entryFee;
    private String bestTimeToVisit;
    private boolean isFeatured;

    public TourLocation() {
        // Required empty constructor for Firebase
    }

    public TourLocation(String name, String address, String history,
                        double latitude, double longitude, List<String> imageUrls) {
        this.name = name;
        this.address = address;
        this.history = history;
        this.latitude = latitude;
        this.longitude = longitude;
        this.imageUrls = imageUrls;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getHistory() { return history; }
    public void setHistory(String history) { this.history = history; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public List<String> getImageUrls() { return imageUrls; }
    public void setImageUrls(List<String> imageUrls) { this.imageUrls = imageUrls; }

    public String getTimings() { return timings; }
    public void setTimings(String timings) { this.timings = timings; }

    public String getEntryFee() { return entryFee; }
    public void setEntryFee(String entryFee) { this.entryFee = entryFee; }

    public String getBestTimeToVisit() { return bestTimeToVisit; }
    public void setBestTimeToVisit(String bestTimeToVisit) { this.bestTimeToVisit = bestTimeToVisit; }

    public boolean isFeatured() { return isFeatured; }
    public void setFeatured(boolean featured) { isFeatured = featured; }
}