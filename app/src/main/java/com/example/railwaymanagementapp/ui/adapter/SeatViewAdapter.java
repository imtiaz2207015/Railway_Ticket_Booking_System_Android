package com.example.railwaymanagementapp.ui.adapter;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.railwaymanagementapp.databinding.ItemSeatBinding;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Adapter for viewing seats in admin mode (read-only)
 */
public class SeatViewAdapter extends RecyclerView.Adapter<SeatViewAdapter.SeatViewHolder> {
    private List<String> seats = new ArrayList<>();
    private Set<String> bookedSeats = new HashSet<>();

    private static final int COLOR_AVAILABLE = Color.parseColor("#4CAF50");  // Green
    private static final int COLOR_BOOKED = Color.parseColor("#F44336");      // Red

    @NonNull
    @Override
    public SeatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemSeatBinding binding = ItemSeatBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new SeatViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull SeatViewHolder holder, int position) {
        String seatNumber = seats.get(position);
        holder.bind(seatNumber);
    }

    @Override
    public int getItemCount() {
        return seats.size();
    }

    public void setSeats(List<String> seats) {
        this.seats = seats != null ? seats : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void setBookedSeats(Set<String> bookedSeats) {
        this.bookedSeats = bookedSeats != null ? bookedSeats : new HashSet<>();
        notifyDataSetChanged();
    }

    class SeatViewHolder extends RecyclerView.ViewHolder {
        private final ItemSeatBinding binding;

        SeatViewHolder(ItemSeatBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(String seatNumber) {
            binding.seatButton.setText(seatNumber);
            
            // Add aisle spacing
            int position = getAdapterPosition();
            if (position != RecyclerView.NO_POSITION) {
                ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) binding.getRoot().getLayoutParams();
                
                // Get seats per row from position calculation
                int seatsPerRow = 0;
                if (seats.size() > 0) {
                    String firstSeat = seats.get(0);
                    for (String seat : seats) {
                        if (seat.charAt(0) == firstSeat.charAt(0)) {
                            seatsPerRow++;
                        } else {
                            break;
                        }
                    }
                }
                
                if (seatsPerRow > 0) {
                    int column = position % seatsPerRow;
                    int aislePosition = seatsPerRow / 2;
                    
                    // Add extra margin on right side before aisle
                    if (column == aislePosition - 1) {
                        params.rightMargin = 32; // Extra space for aisle
                    } else {
                        params.rightMargin = 4;
                    }
                    binding.getRoot().setLayoutParams(params);
                }
            }
            
            boolean isBooked = bookedSeats.contains(seatNumber);
            
            if (isBooked) {
                binding.seatButton.setBackgroundTintList(ColorStateList.valueOf(COLOR_BOOKED));
            } else {
                binding.seatButton.setBackgroundTintList(ColorStateList.valueOf(COLOR_AVAILABLE));
            }
            
            // Disable clicks (view only mode)
            binding.seatButton.setEnabled(false);
            binding.seatButton.setAlpha(1.0f); // Keep full opacity
        }
    }
}
