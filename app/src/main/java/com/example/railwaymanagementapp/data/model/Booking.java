package com.example.railwaymanagementapp.data.model;

import com.google.firebase.firestore.PropertyName;
import java.io.Serializable;
import java.util.List;

public class Booking implements Serializable {
    private String bookingId;
    private String userId;
    private String userName;
    private String trainId;
    private String trainName;
    private String from;
    private String to;
    private List<String> seats;
    private String seatClass;
    private double totalPrice;
    private String date;
    private String departureTime;

    // Required empty constructor for Firestore
    public Booking() {}

    @PropertyName("bookingId")
    public String getBookingId() { return bookingId; }
    @PropertyName("bookingId")
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }

    @PropertyName("userId")
    public String getUserId() { return userId; }
    @PropertyName("userId")
    public void setUserId(String userId) { this.userId = userId; }

    @PropertyName("userName")
    public String getUserName() { return userName; }
    @PropertyName("userName")
    public void setUserName(String userName) { this.userName = userName; }

    @PropertyName("trainId")
    public String getTrainId() { return trainId; }
    @PropertyName("trainId")
    public void setTrainId(String trainId) { this.trainId = trainId; }

    @PropertyName("trainName")
    public String getTrainName() { return trainName; }
    @PropertyName("trainName")
    public void setTrainName(String trainName) { this.trainName = trainName; }

    @PropertyName("from")
    public String getFrom() { return from; }
    @PropertyName("from")
    public void setFrom(String from) { this.from = from; }

    @PropertyName("to")
    public String getTo() { return to; }
    @PropertyName("to")
    public void setTo(String to) { this.to = to; }

    @PropertyName("seats")
    public List<String> getSeats() { return seats; }
    @PropertyName("seats")
    public void setSeats(List<String> seats) { this.seats = seats; }

    @PropertyName("seatClass")
    public String getSeatClass() { return seatClass; }
    @PropertyName("seatClass")
    public void setSeatClass(String seatClass) { this.seatClass = seatClass; }

    @PropertyName("totalPrice")
    public double getTotalPrice() { return totalPrice; }
    @PropertyName("totalPrice")
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }

    @PropertyName("date")
    public String getDate() { return date; }
    @PropertyName("date")
    public void setDate(String date) { this.date = date; }

    @PropertyName("departureTime")
    public String getDepartureTime() { return departureTime; }
    @PropertyName("departureTime")
    public void setDepartureTime(String departureTime) { this.departureTime = departureTime; }
}
