package com.visionboard.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.visionboard.app.R;
import com.visionboard.app.utils.PreferenceManager;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class ProfileFragment extends Fragment {
    
    private PreferenceManager preferenceManager;
    
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        preferenceManager = new PreferenceManager(requireContext());
        
        // TODO: Implement profile UI with dark mode toggle
        // Example:
        // switchDarkMode.setChecked(preferenceManager.isDarkMode());
        // switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
        //     preferenceManager.setDarkMode(isChecked);
        //     AppCompatDelegate.setDefaultNightMode(
        //         isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        //     );
        // });
    }
}
