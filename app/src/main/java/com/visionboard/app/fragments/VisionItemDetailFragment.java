package com.visionboard.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.visionboard.app.R;
import com.visionboard.app.databinding.FragmentVisionDetailBinding;
import com.visionboard.app.models.VisionItem;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class VisionItemDetailFragment extends Fragment {
    
    private static final String ARG_VISION_ITEM = "vision_item";
    private FragmentVisionDetailBinding binding;
    private VisionItem visionItem;
    
    public static VisionItemDetailFragment newInstance(VisionItem visionItem) {
        VisionItemDetailFragment fragment = new VisionItemDetailFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_VISION_ITEM, visionItem);
        fragment.setArguments(args);
        return fragment;
    }
    
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            visionItem = (VisionItem) getArguments().getSerializable(ARG_VISION_ITEM);
        }
    }
    
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentVisionDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        if (visionItem != null) {
            binding.detailTitleTextView.setText(visionItem.title);
            binding.detailDescriptionTextView.setText(visionItem.description);
            
            if (visionItem.imagePath != null && !visionItem.imagePath.isEmpty()) {
                Glide.with(this)
                    .load(visionItem.imagePath)
                    .into(binding.detailImageView);
            }
        }
    }
}
