package com.example.railwaymanagementapp;

import android.app.Application;
import android.util.Log;

import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;

public class RailwayApp extends Application {

    private static final String TAG = "RailwayApp";

    // Firebase configuration - same as JavaFX app
    private static final String API_KEY = "AIzaSyCSrQc5YdNyVhDJFqNOkPpXYrguWw06W70";
    private static final String PROJECT_ID = "railway-management-syste-fd472";
    private static final String APPLICATION_ID = "1:000000000000:android:railwaymanagementapp";
    private static final String STORAGE_BUCKET = "railway-management-syste-fd472.appspot.com";

    @Override
    public void onCreate() {
        super.onCreate();
        initializeFirebase();
    }

    private void initializeFirebase() {
        try {
            // Check if Firebase is already initialized
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseOptions options = new FirebaseOptions.Builder()
                        .setApiKey(API_KEY)
                        .setProjectId(PROJECT_ID)
                        .setApplicationId(APPLICATION_ID)
                        .setStorageBucket(STORAGE_BUCKET)
                        .build();

                FirebaseApp.initializeApp(this, options);
                Log.d(TAG, "Firebase initialized successfully");
            } else {
                Log.d(TAG, "Firebase already initialized");
            }
        } catch (Exception e) {
            Log.e(TAG, "Firebase initialization failed: " + e.getMessage());
        }
    }
}
