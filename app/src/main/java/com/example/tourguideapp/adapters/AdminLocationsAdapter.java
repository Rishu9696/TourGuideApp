package com.example.tourguideapp.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tourguideapp.R;
import com.example.tourguideapp.models.TourLocation;

import java.util.List;

public class AdminLocationsAdapter extends RecyclerView.Adapter<AdminLocationsAdapter.ViewHolder> {

    private Context context;
    private List<TourLocation> locations;
    private OnLocationActionListener listener;

    public interface OnLocationActionListener {
        void onEdit(TourLocation location);
        void onDelete(TourLocation location);
    }

    public AdminLocationsAdapter(Context context, List<TourLocation> locations,
                                 OnLocationActionListener listener) {
        this.context = context;
        this.locations = locations;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_admin_location, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TourLocation location = locations.get(position);
        holder.locationName.setText(location.getName());
        holder.locationCoords.setText(String.format("Lat: %.4f, Lng: %.4f",
                location.getLatitude(), location.getLongitude()));

        holder.editButton.setOnClickListener(v -> listener.onEdit(location));
        holder.deleteButton.setOnClickListener(v -> listener.onDelete(location));
    }

    @Override
    public int getItemCount() {
        return locations.size();
    }

    public void updateLocations(List<TourLocation> newLocations) {
        this.locations = newLocations;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView locationName;
        TextView locationCoords;
        Button editButton;
        Button deleteButton;

        ViewHolder(View itemView) {
            super(itemView);
            locationName = itemView.findViewById(R.id.adminLocationName);
            locationCoords = itemView.findViewById(R.id.adminLocationCoords);
            editButton = itemView.findViewById(R.id.editButton);
            deleteButton = itemView.findViewById(R.id.deleteButton);
        }
    }
}