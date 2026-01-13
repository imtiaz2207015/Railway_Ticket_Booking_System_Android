package com.example.railwaymanagementapp.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.railwaymanagementapp.data.model.Train;
import com.example.railwaymanagementapp.databinding.ItemAdminTrainBinding;

import java.util.ArrayList;
import java.util.List;

public class AdminTrainAdapter extends RecyclerView.Adapter<AdminTrainAdapter.AdminTrainViewHolder> {
    private List<Train> trains = new ArrayList<>();
    private final OnAdminTrainClickListener listener;

    public interface OnAdminTrainClickListener {
        void onViewSeats(Train train);
        void onDeleteTrain(Train train);
    }

    public AdminTrainAdapter(OnAdminTrainClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public AdminTrainViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemAdminTrainBinding binding = ItemAdminTrainBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new AdminTrainViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull AdminTrainViewHolder holder, int position) {
        Train train = trains.get(position);
        holder.bind(train);
    }

    @Override
    public int getItemCount() {
        return trains.size();
    }

    public void setTrains(List<Train> trains) {
        this.trains = trains != null ? trains : new ArrayList<>();
        notifyDataSetChanged();
    }

    class AdminTrainViewHolder extends RecyclerView.ViewHolder {
        private final ItemAdminTrainBinding binding;

        AdminTrainViewHolder(ItemAdminTrainBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Train train) {
            binding.trainNameText.setText(train.getName());
            binding.routeText.setText(train.getFrom() + " → " + train.getTo());
            binding.departureTimeText.setText("Departure: " + train.getDepartureTime());
            binding.trainIdText.setText("ID: " + train.getTrainId());
            
            binding.viewSeatsButton.setOnClickListener(v -> listener.onViewSeats(train));
            binding.deleteButton.setOnClickListener(v -> listener.onDeleteTrain(train));
        }
    }
}
