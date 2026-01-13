package com.example.railwaymanagementapp.ui.auth;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.example.railwaymanagementapp.R;
import com.example.railwaymanagementapp.databinding.FragmentLoginBinding;
import com.google.android.material.snackbar.Snackbar;

public class LoginFragment extends Fragment {
    private FragmentLoginBinding binding;
    private LoginViewModel viewModel;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentLoginBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        viewModel = new ViewModelProvider(this).get(LoginViewModel.class);

        // Check if already logged in
        if (viewModel.isUserLoggedIn()) {
            Navigation.findNavController(view).navigate(R.id.action_login_to_dashboard);
            return;
        }

        setupClickListeners();
        observeViewModel();
    }

    private void setupClickListeners() {
        binding.loginButton.setOnClickListener(v -> {
            String email = binding.emailInput.getText().toString();
            String password = binding.passwordInput.getText().toString();
            viewModel.login(email, password);
        });

        binding.registerLink.setOnClickListener(v -> 
            Navigation.findNavController(v).navigate(R.id.action_login_to_register));

        binding.adminLoginLink.setOnClickListener(v -> 
            Navigation.findNavController(v).navigate(R.id.action_login_to_adminLogin));
    }

    private void observeViewModel() {
        viewModel.getLoginResult().observe(getViewLifecycleOwner(), result -> {
            if (result.isLoading()) {
                binding.progressBar.setVisibility(View.VISIBLE);
                binding.loginButton.setEnabled(false);
            } else {
                binding.progressBar.setVisibility(View.GONE);
                binding.loginButton.setEnabled(true);

                if (result.isSuccess()) {
                    Navigation.findNavController(requireView())
                            .navigate(R.id.action_login_to_dashboard);
                } else if (result.isError()) {
                    Snackbar.make(binding.getRoot(), result.getError(), Snackbar.LENGTH_LONG).show();
                }
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
