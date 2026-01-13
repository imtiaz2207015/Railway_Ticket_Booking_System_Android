package com.example.railwaymanagementapp.ui.auth;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.railwaymanagementapp.data.model.User;
import com.example.railwaymanagementapp.data.repository.AuthRepository;
import com.example.railwaymanagementapp.util.Result;

public class RegisterViewModel extends ViewModel {
    private final AuthRepository authRepository;
    private final MutableLiveData<Result<String>> registerResult = new MutableLiveData<>();

    public RegisterViewModel() {
        authRepository = new AuthRepository();
    }

    public void register(String name, String email, String password, String mobile, String nid) {
        // Validation
        if (name == null || name.trim().isEmpty()) {
            registerResult.setValue(Result.error("Name is required"));
            return;
        }
        if (email == null || email.trim().isEmpty()) {
            registerResult.setValue(Result.error("Email is required"));
            return;
        }
        if (password == null || password.trim().isEmpty()) {
            registerResult.setValue(Result.error("Password is required"));
            return;
        }
        if (password.length() < 6) {
            registerResult.setValue(Result.error("Password must be at least 6 characters"));
            return;
        }
        if (mobile == null || mobile.trim().isEmpty()) {
            registerResult.setValue(Result.error("Mobile number is required"));
            return;
        }
        if (nid == null || nid.trim().isEmpty()) {
            registerResult.setValue(Result.error("NID is required"));
            return;
        }

        registerResult.setValue(Result.loading());

        // Register with Firebase Auth
        authRepository.register(email.trim(), password)
                .addOnSuccessListener(authResult -> {
                    if (authResult.getUser() != null) {
                        String userId = authResult.getUser().getUid();
                        
                        // Create user object
                        User user = new User(userId, name.trim(), email.trim(), 
                                mobile.trim(), nid.trim());
                        
                        // Save user data to Firestore
                        authRepository.saveUserData(user)
                                .addOnSuccessListener(aVoid -> 
                                    registerResult.setValue(Result.success("Registration successful!")))
                                .addOnFailureListener(e -> 
                                    registerResult.setValue(Result.error("Failed to save user data: " + e.getMessage())));
                    } else {
                        registerResult.setValue(Result.error("Registration failed"));
                    }
                })
                .addOnFailureListener(e -> 
                    registerResult.setValue(Result.error(e.getMessage())));
    }

    public LiveData<Result<String>> getRegisterResult() {
        return registerResult;
    }
}
