package com.visionboard.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.visionboard.app.adapters.StickyNoteAdapter;
import com.visionboard.app.databinding.FragmentStickyNotesBinding;
import com.visionboard.app.viewmodels.StickyNoteViewModel;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class StickyNotesFragment extends Fragment {
    
    private FragmentStickyNotesBinding binding;
    private StickyNoteViewModel viewModel;
    private StickyNoteAdapter adapter;
    
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentStickyNotesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        viewModel = new ViewModelProvider(this).get(StickyNoteViewModel.class);
        
        adapter = new StickyNoteAdapter(note -> {
            viewModel.delete(note);
        });
        
        binding.stickyNotesRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.stickyNotesRecyclerView.setAdapter(adapter);
        
        viewModel.getAllStickyNotes().observe(getViewLifecycleOwner(), notes -> {
            adapter.setStickyNotes(notes);
        });
        
        binding.addNoteButton.setOnClickListener(v -> {
            AddStickyNoteDialogFragment dialogFragment = new AddStickyNoteDialogFragment();
            dialogFragment.show(getChildFragmentManager(), "AddStickyNoteDialog");
        });
    }
}
