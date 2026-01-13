package com.example.railwaymanagementapp.ui.user;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.railwaymanagementapp.data.model.Train;
import com.example.railwaymanagementapp.data.model.User;
import com.example.railwaymanagementapp.data.repository.AuthRepository;
import com.example.railwaymanagementapp.data.repository.TrainRepository;

import java.util.ArrayList;
import java.util.List;

public class UserDashboardViewModel extends ViewModel {
    private final AuthRepository authRepository;
    private final TrainRepository trainRepository;
    
    private final MutableLiveData<User> currentUser = new MutableLiveData<>();
    private final MutableLiveData<List<Train>> searchResults = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    private String selectedFrom;
    private String selectedTo;
    private String selectedDate;

    public UserDashboardViewModel() {
        authRepository = new AuthRepository();
        trainRepository = new TrainRepository();
        loadCurrentUser();
    }

    private void loadCurrentUser() {
        String userId = authRepository.getCurrentUserId();
        if (userId != null) {
            authRepository.getUserData(userId)
                    .addOnSuccessListener(currentUser::setValue)
                    .addOnFailureListener(e -> errorMessage.setValue("Failed to load user data"));
        }
    }

    public void searchTrains(String from, String to, String date) {
        if (from == null || from.isEmpty()) {
            errorMessage.setValue("Please select departure station");
            return;
        }
        if (to == null || to.isEmpty()) {
            errorMessage.setValue("Please select destination station");
            return;
        }
        if (from.equals(to)) {
            errorMessage.setValue("Departure and destination cannot be the same!");
            return;
        }
        if (date == null || date.isEmpty()) {
            errorMessage.setValue("Please select travel date");
            return;
        }

        this.selectedFrom = from;
        this.selectedTo = to;
        this.selectedDate = date;

        isLoading.setValue(true);

        trainRepository.getAllTrains()
                .addOnSuccessListener(snapshot -> {
                    List<Train> filteredTrains = new ArrayList<>();
                    snapshot.getDocuments().forEach(doc -> {
                        Train train = doc.toObject(Train.class);
                        if (train != null) {
                            train.setTrainId(doc.getId());
                            if (from.equals(train.getFrom()) && to.equals(train.getTo())) {
                                filteredTrains.add(train);
                            }
                        }
                    });
                    searchResults.setValue(filteredTrains);
                    isLoading.setValue(false);
                    
                    if (filteredTrains.isEmpty()) {
                        errorMessage.setValue("No trains available for this route.");
                    }
                })
                .addOnFailureListener(e -> {
                    isLoading.setValue(false);
                    errorMessage.setValue("Failed to load trains: " + e.getMessage());
                });
    }

    public void logout() {
        authRepository.logout();
    }

    public LiveData<User> getCurrentUser() {
        return currentUser;
    }

    public LiveData<List<Train>> getSearchResults() {
        return searchResults;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public String getSelectedDate() {
        return selectedDate;
    }

    public void clearError() {
        errorMessage.setValue(null);
    }
}
