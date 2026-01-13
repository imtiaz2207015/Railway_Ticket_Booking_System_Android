package com.example.railwaymanagementapp.ui.user;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.railwaymanagementapp.R;
import com.example.railwaymanagementapp.data.model.Train;
import com.example.railwaymanagementapp.databinding.FragmentUserDashboardBinding;
import com.example.railwaymanagementapp.ui.adapter.TrainAdapter;
import com.example.railwaymanagementapp.util.Constants;
import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.DateValidatorPointForward;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.snackbar.Snackbar;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class UserDashboardFragment extends Fragment implements TrainAdapter.OnTrainClickListener {
    private FragmentUserDashboardBinding binding;
    private UserDashboardViewModel viewModel;
    private TrainAdapter trainAdapter;
    private String selectedDate;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentUserDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        viewModel = new ViewModelProvider(this).get(UserDashboardViewModel.class);

        setupDropdowns();
        setupDatePicker();
        setupRecyclerView();
        setupClickListeners();
        observeViewModel();
    }

    private void setupDropdowns() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                Constants.PLACES
        );
        binding.fromDropdown.setAdapter(adapter);
        binding.toDropdown.setAdapter(adapter);
    }

    private void setupDatePicker() {
        binding.dateInput.setOnClickListener(v -> {
            CalendarConstraints.Builder constraintsBuilder = new CalendarConstraints.Builder()
                    .setValidator(DateValidatorPointForward.now());

            MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker()
                    .setTitleText("Select Travel Date")
                    .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                    .setCalendarConstraints(constraintsBuilder.build())
                    .build();

            datePicker.addOnPositiveButtonClickListener(selection -> {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                selectedDate = sdf.format(new Date(selection));
                binding.dateInput.setText(selectedDate);
            });

            datePicker.show(getParentFragmentManager(), "datePicker");
        });
    }

    private void setupRecyclerView() {
        trainAdapter = new TrainAdapter(this);
        binding.trainsRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.trainsRecyclerView.setAdapter(trainAdapter);
    }

    private void setupClickListeners() {
        binding.searchButton.setOnClickListener(v -> {
            String from = binding.fromDropdown.getText().toString();
            String to = binding.toDropdown.getText().toString();
            viewModel.searchTrains(from, to, selectedDate);
        });

        binding.logoutButton.setOnClickListener(v -> {
            viewModel.logout();
            Navigation.findNavController(v).navigate(R.id.action_dashboard_to_login);
        });
    }

    private void observeViewModel() {
        viewModel.getCurrentUser().observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                binding.welcomeText.setText("Welcome, " + user.getName());
            }
        });

        viewModel.getSearchResults().observe(getViewLifecycleOwner(), trains -> {
            trainAdapter.setTrains(trains);
            binding.noTrainsText.setVisibility(trains.isEmpty() ? View.VISIBLE : View.GONE);
            binding.trainsRecyclerView.setVisibility(trains.isEmpty() ? View.GONE : View.VISIBLE);
        });

        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.searchButton.setEnabled(!isLoading);
        });

        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.isEmpty()) {
                Snackbar.make(binding.getRoot(), error, Snackbar.LENGTH_SHORT).show();
                viewModel.clearError();
            }
        });
    }

    @Override
    public void onSelectTrain(Train train) {
        String travelDate = selectedDate;
        if (travelDate == null || travelDate.isEmpty()) {
            Snackbar.make(binding.getRoot(), "Please select a travel date first", Snackbar.LENGTH_SHORT).show();
            return;
        }
        if (train == null) {
            Snackbar.make(binding.getRoot(), "Invalid train selection", Snackbar.LENGTH_SHORT).show();
            return;
        }
        Bundle args = new Bundle();
        args.putSerializable("train", train);
        args.putString("travelDate", travelDate);
        Navigation.findNavController(requireView())
                .navigate(R.id.action_dashboard_to_seatSelection, args);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
