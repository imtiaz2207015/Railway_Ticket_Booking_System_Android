package com.example.railwaymanagementapp.ui.auth;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.railwaymanagementapp.data.repository.AuthRepository;
import com.example.railwaymanagementapp.util.Result;

public class LoginViewModel extends ViewModel {
    private final AuthRepository authRepository;
    private final MutableLiveData<Result<String>> loginResult = new MutableLiveData<>();

    public LoginViewModel() {
        authRepository = new AuthRepository();
    }

    public void login(String email, String password) {
        if (email == null || email.trim().isEmpty()) {
            loginResult.setValue(Result.error("Email is required"));
            return;
        }
        if (password == null || password.trim().isEmpty()) {
            loginResult.setValue(Result.error("Password is required"));
            return;
        }

        loginResult.setValue(Result.loading());

        authRepository.login(email.trim(), password)
                .addOnSuccessListener(authResult -> {
                    if (authResult.getUser() != null) {
                        loginResult.setValue(Result.success(authResult.getUser().getUid()));
                    } else {
                        loginResult.setValue(Result.error("Login failed"));
                    }
                })
                .addOnFailureListener(e -> 
                    loginResult.setValue(Result.error(e.getMessage())));
    }

    public LiveData<Result<String>> getLoginResult() {
        return loginResult;
    }

    public boolean isUserLoggedIn() {
        return authRepository.isLoggedIn();
    }
}
