package com.example.railwaymanagementapp.ui.user;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.railwaymanagementapp.data.model.Booking;
import com.example.railwaymanagementapp.data.model.Train;
import com.example.railwaymanagementapp.data.model.User;
import com.example.railwaymanagementapp.data.repository.AuthRepository;
import com.example.railwaymanagementapp.data.repository.BookingRepository;
import com.example.railwaymanagementapp.util.Constants;
import com.example.railwaymanagementapp.util.Result;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SeatSelectionViewModel extends ViewModel {
    private static final String TAG = "SeatSelectionViewModel";
    private final AuthRepository authRepository;
    private final BookingRepository bookingRepository;
    private final FirebaseFirestore db;
    
    private Train selectedTrain;
    private String travelDate;
    private String currentClass = Constants.CLASS_C;
    
    private final Set<String> selectedSeats = new HashSet<>();
    private final MutableLiveData<List<String>> bookedSeats = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Set<String>> selectedSeatsLiveData = new MutableLiveData<>(new HashSet<>());
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<Result<Booking>> bookingResult = new MutableLiveData<>();
    private final MutableLiveData<User> currentUser = new MutableLiveData<>();

    public SeatSelectionViewModel() {
        authRepository = new AuthRepository();
        bookingRepository = new BookingRepository();
        db = FirebaseFirestore.getInstance();
        loadCurrentUser();
    }

    private void loadCurrentUser() {
        String userId = authRepository.getCurrentUserId();
        if (userId != null) {
            authRepository.getUserData(userId)
                    .addOnSuccessListener(currentUser::setValue);
        }
    }

    public void setTrainAndDate(Train train, String date) {
        this.selectedTrain = train;
        this.travelDate = date;
        loadBookedSeats();
    }

    public void setCurrentClass(String seatClass) {
        this.currentClass = seatClass;
        selectedSeats.clear();
        selectedSeatsLiveData.setValue(new HashSet<>());
        loadBookedSeats();
    }

    private void loadBookedSeats() {
        if (selectedTrain == null || travelDate == null) return;
        
        isLoading.setValue(true);
        
        // Use real-time listener to get booked seats
        Log.d("SeatSelectionVM", "Loading booked seats for trainId=" + selectedTrain.getTrainId() 
                + ", date=" + travelDate + ", class=" + currentClass);
        
        db.collection("bookings")
                .whereEqualTo("trainId", selectedTrain.getTrainId())
                .whereEqualTo("date", travelDate)
                .whereEqualTo("seatClass", currentClass)
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null) {
                        Log.e("SeatSelectionVM", "Error fetching booked seats", e);
                        isLoading.setValue(false);
                        return;
                    }
                    
                    List<String> seats = new ArrayList<>();
                    if (snapshots != null) {
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            List<String> seatList = (List<String>) doc.get("seats");
                            if (seatList != null) {
                                seats.addAll(seatList);
                            }
                        }
                    }
                    Log.d("SeatSelectionVM", "Found " + seats.size() + " booked seats: " + seats);
                    bookedSeats.setValue(seats);
                    isLoading.setValue(false);
                });
    }

    public void toggleSeat(String seatNumber) {
        if (selectedSeats.contains(seatNumber)) {
            selectedSeats.remove(seatNumber);
        } else {
            selectedSeats.add(seatNumber);
        }
        selectedSeatsLiveData.setValue(new HashSet<>(selectedSeats));
    }

    public void confirmBooking() {
        if (selectedSeats.isEmpty()) {
            bookingResult.setValue(Result.error("Please select at least one seat!"));
            return;
        }

        User user = currentUser.getValue();
        if (user == null) {
            bookingResult.setValue(Result.error("User data not loaded!"));
            return;
        }

        isLoading.setValue(true);

        Booking booking = new Booking();
        booking.setBookingId("BK" + System.currentTimeMillis());
        booking.setUserId(authRepository.getCurrentUserId());
        booking.setUserName(user.getName());
        booking.setTrainId(selectedTrain.getTrainId());
        booking.setTrainName(selectedTrain.getName());
        booking.setFrom(selectedTrain.getFrom());
        booking.setTo(selectedTrain.getTo());
        booking.setSeats(new ArrayList<>(selectedSeats));
        booking.setSeatClass(currentClass);
        booking.setTotalPrice(getPrice() * selectedSeats.size());
        booking.setDate(travelDate);
        booking.setDepartureTime(selectedTrain.getDepartureTime());

        bookingRepository.saveBooking(booking)
                .addOnSuccessListener(aVoid -> {
                    isLoading.setValue(false);
                    bookingResult.setValue(Result.success(booking));
                })
                .addOnFailureListener(e -> {
                    isLoading.setValue(false);
                    bookingResult.setValue(Result.error("Booking failed: " + e.getMessage()));
                });
    }

    public double getPrice() {
        Double price = Constants.CLASS_PRICES.get(currentClass);
        return price != null ? price : 500.0;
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

    public String getSelectedSeatsText() {
        if (selectedSeats.isEmpty()) return "-";
        List<String> sorted = new ArrayList<>(selectedSeats);
        Collections.sort(sorted);
        return String.join(", ", sorted);
    }

    // Getters
    public Train getSelectedTrain() { return selectedTrain; }
    public String getTravelDate() { return travelDate; }
    public String getCurrentClass() { return currentClass; }
    public int getSelectedSeatCount() { return selectedSeats.size(); }
    public double getTotalPrice() { return getPrice() * selectedSeats.size(); }
    
    public LiveData<List<String>> getBookedSeats() { return bookedSeats; }
    public LiveData<Set<String>> getSelectedSeatsLiveData() { return selectedSeatsLiveData; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<Result<Booking>> getBookingResult() { return bookingResult; }
    public LiveData<User> getCurrentUser() { return currentUser; }
}
