package com.visionboard.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.visionboard.app.R;
import com.visionboard.app.databinding.FragmentBibleVerseBinding;
import com.visionboard.app.viewmodels.BibleVerseViewModel;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class BibleVerseFragment extends Fragment {
    
    private FragmentBibleVerseBinding binding;
    private BibleVerseViewModel viewModel;
    
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentBibleVerseBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        viewModel = new ViewModelProvider(this).get(BibleVerseViewModel.class);
        
        viewModel.getRandomVerse().observe(getViewLifecycleOwner(), verse -> {
            if (verse != null) {
                binding.bibleVerseReferenceTextView.setText(verse.reference);
                binding.bibleVerseTextTextView.setText(verse.text);
            }
        });
    }
}
