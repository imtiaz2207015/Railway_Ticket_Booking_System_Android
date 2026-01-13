package com.example.railwaymanagementapp.data.model;

import com.google.firebase.firestore.PropertyName;
import java.io.Serializable;

public class Train implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String trainId;
    private String name;
    private String from;
    private String to;
    private String departureTime;

    // Required empty constructor for Firestore
    public Train() {}

    public Train(String trainId, String name, String from, String to, String departureTime) {
        this.trainId = trainId;
        this.name = name;
        this.from = from;
        this.to = to;
        this.departureTime = departureTime;
    }

    @PropertyName("trainId")
    public String getTrainId() { return trainId; }
    @PropertyName("trainId")
    public void setTrainId(String trainId) { this.trainId = trainId; }

    @PropertyName("name")
    public String getName() { return name; }
    @PropertyName("name")
    public void setName(String name) { this.name = name; }

    @PropertyName("from")
    public String getFrom() { return from; }
    @PropertyName("from")
    public void setFrom(String from) { this.from = from; }

    @PropertyName("to")
    public String getTo() { return to; }
    @PropertyName("to")
    public void setTo(String to) { this.to = to; }

    @PropertyName("departureTime")
    public String getDepartureTime() { return departureTime; }
    @PropertyName("departureTime")
    public void setDepartureTime(String departureTime) { this.departureTime = departureTime; }
}
