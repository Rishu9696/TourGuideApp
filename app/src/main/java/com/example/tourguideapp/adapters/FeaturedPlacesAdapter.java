package com.example.tourguideapp.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.tourguideapp.R;
import com.example.tourguideapp.models.TourLocation;

import java.util.List;

public class FeaturedPlacesAdapter extends RecyclerView.Adapter<FeaturedPlacesAdapter.ViewHolder> {

    private Context context;
    private List<TourLocation> locations;
    private OnLocationClickListener listener;

    public interface OnLocationClickListener {
        void onLocationClick(TourLocation location);
    }

    public FeaturedPlacesAdapter(Context context, List<TourLocation> locations,
                                 OnLocationClickListener listener) {
        this.context = context;
        this.locations = locations;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_featured_place, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TourLocation location = locations.get(position);
        holder.placeName.setText(location.getName());

        if (location.getImageUrls() != null && !location.getImageUrls().isEmpty()) {
            Glide.with(context)
                    .load(location.getImageUrls().get(0))
                    .placeholder(R.drawable.cat)
                    .into(holder.placeImage);
        }

        holder.itemView.setOnClickListener(v -> listener.onLocationClick(location));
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
        ImageView placeImage;
        TextView placeName;

        ViewHolder(View itemView) {
            super(itemView);
            placeImage = itemView.findViewById(R.id.placeImage);
            placeName = itemView.findViewById(R.id.placeName);
        }
    }
}
