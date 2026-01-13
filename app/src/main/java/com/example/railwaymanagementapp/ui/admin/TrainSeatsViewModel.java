package com.example.railwaymanagementapp.ui.admin;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.railwaymanagementapp.data.model.Booking;
import com.example.railwaymanagementapp.data.model.Train;
import com.example.railwaymanagementapp.data.repository.BookingRepository;
import com.example.railwaymanagementapp.util.Constants;
import com.google.firebase.firestore.FirebaseFirestore;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TrainSeatsViewModel extends ViewModel {
    private static final String TAG = "TrainSeatsViewModel";
    private final BookingRepository bookingRepository;
    private final FirebaseFirestore db;
    
    private Train selectedTrain;
    private String currentClass = Constants.CLASS_C;
    private String currentDate;
    
    private final MutableLiveData<List<String>> bookedSeats = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    public TrainSeatsViewModel() {
        bookingRepository = new BookingRepository();
        db = FirebaseFirestore.getInstance();
        currentDate = LocalDate.now().toString();
    }

    public void setSelectedTrain(Train train) {
        this.selectedTrain = train;
        Log.d(TAG, "Selected train: " + (train != null ? train.getTrainId() : "null"));
        loadBookedSeats();
    }

    public void setCurrentClass(String seatClass) {
        this.currentClass = seatClass;
        Log.d(TAG, "Selected class: " + seatClass);
        loadBookedSeats();
    }

    public void setSelectedDate(String date) {
        this.currentDate = date;
        Log.d(TAG, "Selected date: " + date);
        loadBookedSeats();
    }

    private void loadBookedSeats() {
        if (selectedTrain == null || currentDate == null) {
            Log.d(TAG, "Cannot load: train or date is null");
            return;
        }
        
        isLoading.setValue(true);
        Log.d(TAG, "Loading booked seats for train=" + selectedTrain.getTrainId() + ", date=" + currentDate + ", class=" + currentClass);
        
        // Use real-time listener for immediate updates
        db.collection("bookings")
                .whereEqualTo("trainId", selectedTrain.getTrainId())
                .whereEqualTo("date", currentDate)
                .whereEqualTo("seatClass", currentClass)
                .addSnapshotListener((snapshot, error) -> {
                    isLoading.setValue(false);
                    
                    if (error != null) {
                        Log.e(TAG, "Error loading seats: " + error.getMessage());
                        bookedSeats.setValue(new ArrayList<>());
                        return;
                    }
                    
                    List<String> seats = new ArrayList<>();
                    if (snapshot != null) {
                        Log.d(TAG, "Found " + snapshot.size() + " bookings");
                        for (var doc : snapshot.getDocuments()) {
                            Booking booking = doc.toObject(Booking.class);
                            if (booking != null && booking.getSeats() != null) {
                                Log.d(TAG, "Booking " + booking.getBookingId() + " has seats: " + booking.getSeats());
                                seats.addAll(booking.getSeats());
                            }
                        }
                    }
                    Log.d(TAG, "Total booked seats: " + seats.size());
                    bookedSeats.setValue(seats);
                });
    }

    public void refresh() {
        loadBookedSeats();
    }

    public int getTotalSeats() {
        int seatsPerRow = getSeatsPerRow();
        return Constants.SEAT_ROWS.length * seatsPerRow;
    }

    public int getBookedSeatsCount() {
        List<String> booked = bookedSeats.getValue();
        return booked != null ? booked.size() : 0;
    }

    public int getAvailableSeats() {
        return getTotalSeats() - getBookedSeatsCount();
    }

    public double getOccupancyRate() {
        int total = getTotalSeats();
        if (total == 0) return 0;
        return (getBookedSeatsCount() * 100.0) / total;
    }

    public int getSeatsPerRow() {
        if (currentClass.equals(Constants.CLASS_B) || currentClass.equals(Constants.CLASS_C)) {
            return Constants.SEATS_PER_ROW_CLASS_B_C;
        }
        return Constants.SEATS_PER_ROW_CLASS_A;
    }

    public List<String> generateSeatNumbers() {
        List<String> seats = new ArrayList<>();
        int seatsPerRow = getSeatsPerRow();
        for (String row : Constants.SEAT_ROWS) {
            for (int col = 1; col <= seatsPerRow; col++) {
                seats.add(row + col);
            }
        }
        return seats;
    }

    // Getters
    public Train getSelectedTrain() { return selectedTrain; }
    public String getCurrentClass() { return currentClass; }
    public String getCurrentDate() { return currentDate; }
    public LiveData<List<String>> getBookedSeats() { return bookedSeats; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
}
