package com.example.railwaymanagementapp.ui.admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.railwaymanagementapp.R;
import com.example.railwaymanagementapp.databinding.FragmentAdminLoginBinding;
import com.example.railwaymanagementapp.util.Constants;
import com.google.android.material.snackbar.Snackbar;

public class AdminLoginFragment extends Fragment {
    private FragmentAdminLoginBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentAdminLoginBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupClickListeners();
    }

    private void setupClickListeners() {
        binding.adminLoginButton.setOnClickListener(v -> {
            String email = binding.emailInput.getText().toString().trim();
            String password = binding.passwordInput.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Snackbar.make(binding.getRoot(), "Please fill all fields!", Snackbar.LENGTH_SHORT).show();
                return;
            }

            if (email.equals(Constants.ADMIN_EMAIL) && password.equals(Constants.ADMIN_PASSWORD)) {
                Snackbar.make(binding.getRoot(), "Login successful!", Snackbar.LENGTH_SHORT).show();
                Navigation.findNavController(v).navigate(R.id.action_adminLogin_to_adminDashboard);
            } else {
                Snackbar.make(binding.getRoot(), "Invalid admin credentials!", Snackbar.LENGTH_LONG).show();
            }
        });

        binding.userLoginLink.setOnClickListener(v -> 
            Navigation.findNavController(v).navigate(R.id.action_adminLogin_to_login));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
