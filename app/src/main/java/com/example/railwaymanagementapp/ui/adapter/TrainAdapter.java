package com.example.railwaymanagementapp.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.railwaymanagementapp.data.model.Train;
import com.example.railwaymanagementapp.databinding.ItemTrainBinding;

import java.util.ArrayList;
import java.util.List;

public class TrainAdapter extends RecyclerView.Adapter<TrainAdapter.TrainViewHolder> {
    private List<Train> trains = new ArrayList<>();
    private final OnTrainClickListener listener;

    public interface OnTrainClickListener {
        void onSelectTrain(Train train);
    }

    public TrainAdapter(OnTrainClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public TrainViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTrainBinding binding = ItemTrainBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new TrainViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull TrainViewHolder holder, int position) {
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

    class TrainViewHolder extends RecyclerView.ViewHolder {
        private final ItemTrainBinding binding;

        TrainViewHolder(ItemTrainBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Train train) {
            binding.trainNameText.setText(train.getName());
            binding.routeText.setText(train.getFrom() + " → " + train.getTo());
            binding.departureTimeText.setText("Departure: " + train.getDepartureTime());
            binding.selectButton.setOnClickListener(v -> listener.onSelectTrain(train));
        }
    }
}
