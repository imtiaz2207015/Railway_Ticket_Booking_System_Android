package com.example.railwaymanagementapp.ui.admin;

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
import com.example.railwaymanagementapp.data.model.Train;
import com.example.railwaymanagementapp.databinding.FragmentTrainSeatsBinding;
import com.example.railwaymanagementapp.ui.adapter.SeatViewAdapter;
import com.example.railwaymanagementapp.util.Constants;
import com.google.android.material.datepicker.MaterialDatePicker;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;

public class TrainSeatsFragment extends Fragment {
    private FragmentTrainSeatsBinding binding;
    private TrainSeatsViewModel viewModel;
    private SeatViewAdapter seatAdapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentTrainSeatsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        try {
            viewModel = new ViewModelProvider(this).get(TrainSeatsViewModel.class);

            // Get arguments
            if (getArguments() != null) {
                Train train = (Train) getArguments().getSerializable("train");
                if (train != null) {
                    viewModel.setSelectedTrain(train);
                } else {
                    Navigation.findNavController(view).popBackStack();
                    return;
                }
            } else {
                Navigation.findNavController(view).popBackStack();
                return;
            }

            setupUI();
            setupDatePicker();
            setupRecyclerView();
            setupClassToggle();
            setupClickListeners();
            observeViewModel();
        } catch (Exception e) {
            Navigation.findNavController(view).popBackStack();
        }
    }

    private void setupDatePicker() {
        // Set current date as default
        binding.dateInput.setText(viewModel.getCurrentDate());
        
        binding.dateInput.setOnClickListener(v -> {
            MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker()
                    .setTitleText("Select Date")
                    .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                    .build();

            datePicker.addOnPositiveButtonClickListener(selection -> {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                String selectedDate = sdf.format(new Date(selection));
                binding.dateInput.setText(selectedDate);
                viewModel.setSelectedDate(selectedDate);
            });

            datePicker.show(getParentFragmentManager(), "datePicker");
        });
    }

    private void setupUI() {
        Train train = viewModel.getSelectedTrain();
        if (train != null) {
            binding.trainInfoText.setText(train.getName() + " | " + train.getFrom() + " → " + train.getTo());
        }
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
        seatAdapter = new SeatViewAdapter();
        // Grid will be updated when class is selected
    }

    private void updateSeatGrid() {
        if (viewModel == null || binding == null || seatAdapter == null) return;
        
        int columns = viewModel.getSeatsPerRow();
        binding.seatsRecyclerView.setLayoutManager(new GridLayoutManager(requireContext(), columns));
        binding.seatsRecyclerView.setAdapter(seatAdapter);
        
        List<String> seats = viewModel.generateSeatNumbers();
        seatAdapter.setSeats(seats);
    }

    private void setupClickListeners() {
        binding.refreshButton.setOnClickListener(v -> viewModel.refresh());
        
        binding.backButton.setOnClickListener(v -> 
            Navigation.findNavController(v).navigateUp());
    }

    private void observeViewModel() {
        viewModel.getBookedSeats().observe(getViewLifecycleOwner(), bookedSeats -> {
            seatAdapter.setBookedSeats(new HashSet<>(bookedSeats));
            updateStatistics();
        });

        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> 
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE));
    }

    private void updateStatistics() {
        binding.totalSeatsValue.setText(String.valueOf(viewModel.getTotalSeats()));
        binding.availableSeatsValue.setText(String.valueOf(viewModel.getAvailableSeats()));
        binding.bookedSeatsValue.setText(String.valueOf(viewModel.getBookedSeatsCount()));
        binding.occupancyValue.setText(String.format(Locale.getDefault(), "%.1f%%", viewModel.getOccupancyRate()));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
