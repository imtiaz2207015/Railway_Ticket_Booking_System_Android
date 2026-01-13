package com.example.railwaymanagementapp.ui.user;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.railwaymanagementapp.R;
import com.example.railwaymanagementapp.data.model.Booking;
import com.example.railwaymanagementapp.data.model.Train;
import com.example.railwaymanagementapp.databinding.FragmentSeatSelectionBinding;
import com.example.railwaymanagementapp.ui.adapter.SeatAdapter;
import com.example.railwaymanagementapp.util.Constants;
import com.example.railwaymanagementapp.util.PdfGenerator;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SeatSelectionFragment extends Fragment implements SeatAdapter.OnSeatClickListener {
    private FragmentSeatSelectionBinding binding;
    private SeatSelectionViewModel viewModel;
    private SeatAdapter seatAdapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentSeatSelectionBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        try {
            viewModel = new ViewModelProvider(this).get(SeatSelectionViewModel.class);

            // Get arguments
            if (getArguments() != null) {
                Train train = (Train) getArguments().getSerializable("train");
                String travelDate = getArguments().getString("travelDate");
                if (train != null && travelDate != null && !travelDate.isEmpty()) {
                    viewModel.setTrainAndDate(train, travelDate);
                } else {
                    // Navigate back if arguments are invalid
                    Snackbar.make(view, "Invalid train data. Please try again.", Snackbar.LENGTH_SHORT).show();
                    Navigation.findNavController(view).popBackStack();
                    return;
                }
            } else {
                // Navigate back if no arguments
                Snackbar.make(view, "No train selected. Please try again.", Snackbar.LENGTH_SHORT).show();
                Navigation.findNavController(view).popBackStack();
                return;
            }

            setupUI();
            setupClassToggle();
            setupRecyclerView();
            setupClickListeners();
            observeViewModel();
        } catch (Exception e) {
            Snackbar.make(view, "Error loading seat selection: " + e.getMessage(), Snackbar.LENGTH_LONG).show();
            Navigation.findNavController(view).popBackStack();
        }
    }

    private void setupUI() {
        Train train = viewModel.getSelectedTrain();
        if (train != null) {
            binding.trainInfoText.setText(train.getName() + " | " + train.getFrom() + " → " + train.getTo());
        } else {
            binding.trainInfoText.setText("Train Information");
        }
        updateSummary();
    }

    private void setupClassToggle() {
        binding.classToggleGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                String selectedClass;
                if (checkedId == R.id.classAACButton) {
                    selectedClass = Constants.CLASS_A_AC;
                } else if (checkedId == R.id.classANonACButton) {
                    selectedClass = Constants.CLASS_A_NON_AC;
                } else if (checkedId == R.id.classBButton) {
                    selectedClass = Constants.CLASS_B;
                } else {
                    selectedClass = Constants.CLASS_C;
                }
                if (viewModel != null) {
                    viewModel.setCurrentClass(selectedClass);
                    updateSeatGrid();
                }
            }
        });
        
        // Set default selection after listener is added
        binding.classCButton.post(() -> binding.classCButton.setChecked(true));
    }

    private void setupRecyclerView() {
        seatAdapter = new SeatAdapter(this);
        // Grid will be updated when class is selected
    }

    private void updateSeatGrid() {
        if (viewModel == null || binding == null) return;
        
        int columns = viewModel.getSeatsPerRow();
        binding.seatsRecyclerView.setLayoutManager(new GridLayoutManager(requireContext(), columns));
        binding.seatsRecyclerView.setAdapter(seatAdapter);
        
        List<String> seats = viewModel.generateSeatNumbers();
        if (seatAdapter != null) {
            seatAdapter.setSeats(seats);
        }
    }

    private void setupClickListeners() {
        binding.confirmButton.setOnClickListener(v -> {
            if (viewModel.getSelectedSeatCount() == 0) {
                Snackbar.make(binding.getRoot(), "Please select at least one seat!", Snackbar.LENGTH_SHORT).show();
                return;
            }
            showConfirmationDialog();
        });

        binding.backButton.setOnClickListener(v -> 
            Navigation.findNavController(v).navigateUp());
    }

    private void showConfirmationDialog() {
        Train train = viewModel.getSelectedTrain();
        if (train == null) return;
        
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Confirm Booking")
                .setMessage("Train: " + train.getName() + "\n" +
                        "Class: " + viewModel.getCurrentClass() + "\n" +
                        "Seats: " + viewModel.getSelectedSeatsText() + "\n" +
                        "Total: " + Constants.CURRENCY + viewModel.getTotalPrice())
                .setPositiveButton("Confirm", (dialog, which) -> viewModel.confirmBooking())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void observeViewModel() {
        viewModel.getBookedSeats().observe(getViewLifecycleOwner(), bookedSeats -> {
            seatAdapter.setBookedSeats(new HashSet<>(bookedSeats));
        });

        viewModel.getSelectedSeatsLiveData().observe(getViewLifecycleOwner(), selectedSeats -> {
            seatAdapter.setSelectedSeats(selectedSeats);
            updateSummary();
        });

        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.confirmButton.setEnabled(!isLoading);
        });

        viewModel.getBookingResult().observe(getViewLifecycleOwner(), result -> {
            if (result.isSuccess()) {
                Booking booking = result.getData();
                showBookingSuccessDialog(booking);
            } else if (result.isError()) {
                Snackbar.make(binding.getRoot(), result.getError(), Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void updateSummary() {
        binding.selectedClassText.setText("Class: " + viewModel.getCurrentClass());
        binding.seatCountText.setText("Seats: " + viewModel.getSelectedSeatCount());
        binding.selectedSeatsText.setText("Seat Numbers: " + viewModel.getSelectedSeatsText());
        binding.pricePerSeatText.setText("Price per Seat: " + Constants.CURRENCY + viewModel.getPrice());
        binding.totalPriceText.setText("Total: " + Constants.CURRENCY + viewModel.getTotalPrice());
        
        binding.confirmButton.setEnabled(viewModel.getSelectedSeatCount() > 0);
    }

    private void showBookingSuccessDialog(Booking booking) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Booking Confirmed!")
                .setMessage("Your booking ID: " + booking.getBookingId() + "\n\nWould you like to download your ticket?")
                .setPositiveButton("Download Ticket", (dialog, which) -> {
                    try {
                        android.net.Uri pdfUri = PdfGenerator.generateTicket(requireContext(), booking);
                        Intent intent = new Intent(Intent.ACTION_VIEW);
                        intent.setDataAndType(pdfUri, "application/pdf");
                        intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        startActivity(Intent.createChooser(intent, "Open Ticket"));
                    } catch (IOException e) {
                        Snackbar.make(binding.getRoot(), "Failed to generate PDF: " + e.getMessage(), 
                                Snackbar.LENGTH_LONG).show();
                    }
                    navigateBack();
                })
                .setNegativeButton("Done", (dialog, which) -> navigateBack())
                .setCancelable(false)
                .show();
    }

    private void navigateBack() {
        Navigation.findNavController(requireView()).navigateUp();
    }

    @Override
    public void onSeatClick(String seatNumber) {
        viewModel.toggleSeat(seatNumber);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
