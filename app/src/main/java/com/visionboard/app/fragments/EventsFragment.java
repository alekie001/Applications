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

import com.visionboard.app.adapters.EventAdapter;
import com.visionboard.app.databinding.FragmentEventsBinding;
import com.visionboard.app.models.Event;
import com.visionboard.app.viewmodels.EventViewModel;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class EventsFragment extends Fragment {
    
    private FragmentEventsBinding binding;
    private EventViewModel viewModel;
    private EventAdapter adapter;
    
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentEventsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        viewModel = new ViewModelProvider(this).get(EventViewModel.class);
        
        adapter = new EventAdapter((event) -> {
            viewModel.delete(event);
        });
        
        binding.eventsRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.eventsRecyclerView.setAdapter(adapter);
        
        viewModel.getAllEvents().observe(getViewLifecycleOwner(), events -> {
            adapter.setEvents(events);
        });
        
        binding.addEventButton.setOnClickListener(v -> {
            AddEventDialogFragment dialogFragment = new AddEventDialogFragment();
            dialogFragment.show(getChildFragmentManager(), "AddEventDialog");
        });
    }
}
