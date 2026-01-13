package com.example.railwaymanagementapp.ui.admin;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.railwaymanagementapp.data.model.Train;
import com.example.railwaymanagementapp.data.repository.TrainRepository;
import com.example.railwaymanagementapp.util.Result;

import java.util.List;

public class AdminDashboardViewModel extends ViewModel {
    private final TrainRepository trainRepository;
    
    private final LiveData<List<Train>> trains;
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<Result<String>> operationResult = new MutableLiveData<>();

    public AdminDashboardViewModel() {
        trainRepository = new TrainRepository();
        trains = trainRepository.getTrainsLiveData();
    }

    public void addTrain(String name, String from, String to, String departureTime) {
        // Validation
        if (name == null || name.trim().isEmpty()) {
            operationResult.setValue(Result.error("Train name is required"));
            return;
        }
        if (from == null || from.isEmpty()) {
            operationResult.setValue(Result.error("Departure station is required"));
            return;
        }
        if (to == null || to.isEmpty()) {
            operationResult.setValue(Result.error("Destination station is required"));
            return;
        }
        if (from.equals(to)) {
            operationResult.setValue(Result.error("Departure and destination cannot be the same!"));
            return;
        }
        if (departureTime == null || departureTime.trim().isEmpty()) {
            operationResult.setValue(Result.error("Departure time is required"));
            return;
        }

        isLoading.setValue(true);

        Train train = new Train();
        train.setTrainId("TR" + System.currentTimeMillis());
        train.setName(name.trim());
        train.setFrom(from);
        train.setTo(to);
        train.setDepartureTime(departureTime.trim());

        trainRepository.saveTrain(train)
                .addOnSuccessListener(aVoid -> {
                    isLoading.setValue(false);
                    operationResult.setValue(Result.success("Train added successfully!"));
                })
                .addOnFailureListener(e -> {
                    isLoading.setValue(false);
                    operationResult.setValue(Result.error("Failed to add train: " + e.getMessage()));
                });
    }

    public void deleteTrain(Train train) {
        isLoading.setValue(true);

        trainRepository.deleteTrain(train.getTrainId())
                .addOnSuccessListener(aVoid -> {
                    isLoading.setValue(false);
                    operationResult.setValue(Result.success("Train deleted successfully!"));
                })
                .addOnFailureListener(e -> {
                    isLoading.setValue(false);
                    operationResult.setValue(Result.error("Failed to delete train: " + e.getMessage()));
                });
    }

    public LiveData<List<Train>> getTrains() {
        return trains;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<Result<String>> getOperationResult() {
        return operationResult;
    }

    public void clearOperationResult() {
        operationResult.setValue(null);
    }
}
