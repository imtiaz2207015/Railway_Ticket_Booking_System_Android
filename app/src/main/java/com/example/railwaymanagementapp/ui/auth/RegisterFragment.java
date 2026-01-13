package com.example.railwaymanagementapp.ui.auth;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.example.railwaymanagementapp.R;
import com.example.railwaymanagementapp.databinding.FragmentRegisterBinding;
import com.google.android.material.snackbar.Snackbar;

public class RegisterFragment extends Fragment {
    private FragmentRegisterBinding binding;
    private RegisterViewModel viewModel;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentRegisterBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        viewModel = new ViewModelProvider(this).get(RegisterViewModel.class);

        setupClickListeners();
        observeViewModel();
    }

    private void setupClickListeners() {
        binding.registerButton.setOnClickListener(v -> {
            String name = binding.nameInput.getText().toString();
            String email = binding.emailInput.getText().toString();
            String password = binding.passwordInput.getText().toString();
            String mobile = binding.mobileInput.getText().toString();
            String nid = binding.nidInput.getText().toString();
            
            viewModel.register(name, email, password, mobile, nid);
        });

        binding.loginLink.setOnClickListener(v -> 
            Navigation.findNavController(v).navigate(R.id.action_register_to_login));
    }

    private void observeViewModel() {
        viewModel.getRegisterResult().observe(getViewLifecycleOwner(), result -> {
            if (result.isLoading()) {
                binding.progressBar.setVisibility(View.VISIBLE);
                binding.registerButton.setEnabled(false);
            } else {
                binding.progressBar.setVisibility(View.GONE);
                binding.registerButton.setEnabled(true);

                if (result.isSuccess()) {
                    Snackbar.make(binding.getRoot(), result.getData(), Snackbar.LENGTH_SHORT).show();
                    
                    // Navigate to login after delay
                    new Handler(Looper.getMainLooper()).postDelayed(() -> {
                        if (getView() != null) {
                            Navigation.findNavController(requireView())
                                    .navigate(R.id.action_register_to_login);
                        }
                    }, 1500);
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
