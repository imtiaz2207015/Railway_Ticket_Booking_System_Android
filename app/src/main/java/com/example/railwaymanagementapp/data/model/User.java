package com.example.railwaymanagementapp.data.model;

import com.google.firebase.firestore.PropertyName;

public class User {
    private String userId;
    private String name;
    private String email;
    private String mobile;
    private String nid;

    // Required empty constructor for Firestore
    public User() {}

    public User(String userId, String name, String email, String mobile, String nid) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.mobile = mobile;
        this.nid = nid;
    }

    @PropertyName("userId")
    public String getUserId() { return userId; }
    @PropertyName("userId")
    public void setUserId(String userId) { this.userId = userId; }

    @PropertyName("name")
    public String getName() { return name; }
    @PropertyName("name")
    public void setName(String name) { this.name = name; }

    @PropertyName("email")
    public String getEmail() { return email; }
    @PropertyName("email")
    public void setEmail(String email) { this.email = email; }

    @PropertyName("mobile")
    public String getMobile() { return mobile; }
    @PropertyName("mobile")
    public void setMobile(String mobile) { this.mobile = mobile; }

    @PropertyName("nid")
    public String getNid() { return nid; }
    @PropertyName("nid")
    public void setNid(String nid) { this.nid = nid; }
}
