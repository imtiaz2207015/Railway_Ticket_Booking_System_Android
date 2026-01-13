package com.example.railwaymanagementapp.data.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.railwaymanagementapp.data.model.Booking;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class BookingRepository {
    private final FirebaseFirestore db;
    private final CollectionReference bookingsRef;

    public BookingRepository() {
        db = FirebaseFirestore.getInstance();
        bookingsRef = db.collection("bookings");
    }

    public Task<Void> saveBooking(Booking booking) {
        return bookingsRef.document(booking.getBookingId()).set(booking);
    }

    public Task<QuerySnapshot> getAllBookings() {
        return bookingsRef.get();
    }

    public LiveData<List<String>> getBookedSeats(String trainId, String date, String seatClass) {
        MutableLiveData<List<String>> bookedSeats = new MutableLiveData<>();
        
        bookingsRef.whereEqualTo("trainId", trainId)
                .whereEqualTo("date", date)
                .whereEqualTo("seatClass", seatClass)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<String> seats = new ArrayList<>();
                    snapshot.getDocuments().forEach(doc -> {
                        Booking booking = doc.toObject(Booking.class);
                        if (booking != null && booking.getSeats() != null) {
                            seats.addAll(booking.getSeats());
                        }
                    });
                    bookedSeats.setValue(seats);
                })
                .addOnFailureListener(e -> bookedSeats.setValue(new ArrayList<>()));
        
        return bookedSeats;
    }

    public LiveData<List<String>> getBookedSeatsRealtime(String trainId, String date, String seatClass) {
        MutableLiveData<List<String>> bookedSeats = new MutableLiveData<>();
        
        bookingsRef.whereEqualTo("trainId", trainId)
                .whereEqualTo("date", date)
                .whereEqualTo("seatClass", seatClass)
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null) {
                        bookedSeats.setValue(new ArrayList<>());
                        return;
                    }
                    
                    List<String> seats = new ArrayList<>();
                    if (snapshot != null) {
                        snapshot.getDocuments().forEach(doc -> {
                            Booking booking = doc.toObject(Booking.class);
                            if (booking != null && booking.getSeats() != null) {
                                seats.addAll(booking.getSeats());
                            }
                        });
                    }
                    bookedSeats.setValue(seats);
                });
        
        return bookedSeats;
    }

    public LiveData<List<Booking>> getUserBookings(String userId) {
        MutableLiveData<List<Booking>> userBookings = new MutableLiveData<>();
        
        bookingsRef.whereEqualTo("userId", userId)
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null) {
                        userBookings.setValue(new ArrayList<>());
                        return;
                    }
                    
                    List<Booking> bookings = new ArrayList<>();
                    if (snapshot != null) {
                        snapshot.getDocuments().forEach(doc -> {
                            Booking booking = doc.toObject(Booking.class);
                            if (booking != null) {
                                bookings.add(booking);
                            }
                        });
                    }
                    userBookings.setValue(bookings);
                });
        
        return userBookings;
    }
}
