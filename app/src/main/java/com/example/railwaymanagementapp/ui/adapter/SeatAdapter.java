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

public class SeatAdapter extends RecyclerView.Adapter<SeatAdapter.SeatViewHolder> {
    private List<String> seats = new ArrayList<>();
    private Set<String> bookedSeats = new HashSet<>();
    private Set<String> selectedSeats = new HashSet<>();
    private final OnSeatClickListener listener;

    private static final int COLOR_AVAILABLE = Color.parseColor("#4CAF50");  // Green
    private static final int COLOR_BOOKED = Color.parseColor("#F44336");      // Red
    private static final int COLOR_SELECTED = Color.parseColor("#2196F3");    // Blue

    public interface OnSeatClickListener {
        void onSeatClick(String seatNumber);
    }

    public SeatAdapter(OnSeatClickListener listener) {
        this.listener = listener;
    }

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

    public void setSelectedSeats(Set<String> selectedSeats) {
        this.selectedSeats = selectedSeats != null ? selectedSeats : new HashSet<>();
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
                    // Calculate from first few seats to determine pattern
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
            boolean isSelected = selectedSeats.contains(seatNumber);
            
            if (isBooked) {
                binding.seatButton.setBackgroundTintList(ColorStateList.valueOf(COLOR_BOOKED));
                binding.seatButton.setEnabled(false);
            } else if (isSelected) {
                binding.seatButton.setBackgroundTintList(ColorStateList.valueOf(COLOR_SELECTED));
                binding.seatButton.setEnabled(true);
            } else {
                binding.seatButton.setBackgroundTintList(ColorStateList.valueOf(COLOR_AVAILABLE));
                binding.seatButton.setEnabled(true);
            }
            
            binding.seatButton.setOnClickListener(v -> {
                if (!isBooked) {
                    listener.onSeatClick(seatNumber);
                }
            });
        }
    }
}
