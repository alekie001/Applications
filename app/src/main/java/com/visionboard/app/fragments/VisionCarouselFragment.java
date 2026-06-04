package com.visionboard.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;

import com.visionboard.app.R;
import com.visionboard.app.adapters.VisionItemPagerAdapter;
import com.visionboard.app.viewmodels.VisionItemViewModel;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class VisionCarouselFragment extends Fragment {
    
    private ViewPager2 viewPager;
    private VisionItemPagerAdapter adapter;
    private VisionItemViewModel viewModel;
    private Runnable autoScrollRunnable;
    private static final long AUTO_SCROLL_DELAY = 5000; // 5 seconds
    
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_vision_carousel, container, false);
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        viewPager = view.findViewById(R.id.visionViewPager);
        viewModel = new ViewModelProvider(this).get(VisionItemViewModel.class);
        
        if (viewPager == null) {
            throw new RuntimeException("ViewPager2 not found. Check fragment_vision_carousel.xml");
        }
        
        adapter = new VisionItemPagerAdapter(requireActivity());
        viewPager.setAdapter(adapter);
        
        viewModel.getAllVisionItems().observe(getViewLifecycleOwner(), items -> {
            adapter.setVisionItems(items);
            startAutoScroll();
        });
    }
    
    private void startAutoScroll() {
        if (autoScrollRunnable == null) {
            autoScrollRunnable = () -> {
                if (viewPager != null && adapter.getItemCount() > 0) {
                    int nextItem = (viewPager.getCurrentItem() + 1) % adapter.getItemCount();
                    viewPager.setCurrentItem(nextItem, true);
                    viewPager.postDelayed(autoScrollRunnable, AUTO_SCROLL_DELAY);
                }
            };
        }
        viewPager.postDelayed(autoScrollRunnable, AUTO_SCROLL_DELAY);
    }
    
    @Override
    public void onPause() {
        super.onPause();
        // Cancel auto-scroll when fragment is paused
        if (autoScrollRunnable != null && viewPager != null) {
            viewPager.removeCallbacks(autoScrollRunnable);
        }
    }
    
    @Override
    public void onResume() {
        super.onResume();
        // Resume auto-scroll when fragment is resumed
        startAutoScroll();
    }
}
