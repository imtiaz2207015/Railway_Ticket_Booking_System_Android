package com.example.railwaymanagementapp.ui.admin;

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
import com.example.railwaymanagementapp.databinding.FragmentAdminDashboardBinding;
import com.example.railwaymanagementapp.ui.adapter.AdminTrainAdapter;
import com.example.railwaymanagementapp.util.Constants;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

public class AdminDashboardFragment extends Fragment implements AdminTrainAdapter.OnAdminTrainClickListener {
    private FragmentAdminDashboardBinding binding;
    private AdminDashboardViewModel viewModel;
    private AdminTrainAdapter trainAdapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentAdminDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        viewModel = new ViewModelProvider(this).get(AdminDashboardViewModel.class);

        setupDropdowns();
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

    private void setupRecyclerView() {
        trainAdapter = new AdminTrainAdapter(this);
        binding.trainsRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.trainsRecyclerView.setAdapter(trainAdapter);
    }

    private void setupClickListeners() {
        binding.addTrainButton.setOnClickListener(v -> {
            String name = binding.trainNameInput.getText().toString();
            String from = binding.fromDropdown.getText().toString();
            String to = binding.toDropdown.getText().toString();
            String time = binding.departureTimeInput.getText().toString();
            
            viewModel.addTrain(name, from, to, time);
        });

        binding.logoutButton.setOnClickListener(v -> 
            Navigation.findNavController(v).navigate(R.id.action_adminDashboard_to_adminLogin));
    }

    private void observeViewModel() {
        viewModel.getTrains().observe(getViewLifecycleOwner(), trains -> {
            trainAdapter.setTrains(trains);
            binding.noTrainsText.setVisibility(trains.isEmpty() ? View.VISIBLE : View.GONE);
            binding.trainsRecyclerView.setVisibility(trains.isEmpty() ? View.GONE : View.VISIBLE);
        });

        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.addTrainButton.setEnabled(!isLoading);
        });

        viewModel.getOperationResult().observe(getViewLifecycleOwner(), result -> {
            if (result != null) {
                if (result.isSuccess()) {
                    Snackbar.make(binding.getRoot(), result.getData(), Snackbar.LENGTH_SHORT).show();
                    clearInputFields();
                } else if (result.isError()) {
                    Snackbar.make(binding.getRoot(), result.getError(), Snackbar.LENGTH_LONG).show();
                }
                viewModel.clearOperationResult();
            }
        });
    }

    private void clearInputFields() {
        binding.trainNameInput.setText("");
        binding.departureTimeInput.setText("");
        binding.fromDropdown.setText("", false);
        binding.toDropdown.setText("", false);
    }

    @Override
    public void onViewSeats(Train train) {
        Bundle args = new Bundle();
        args.putSerializable("train", train);
        Navigation.findNavController(requireView())
                .navigate(R.id.action_adminDashboard_to_trainSeats, args);
    }

    @Override
    public void onDeleteTrain(Train train) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Delete Train")
                .setMessage("Are you sure you want to delete " + train.getName() + "?\nThis action cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> viewModel.deleteTrain(train))
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
