package com.visionboard.app.adapters;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.visionboard.app.fragments.VisionItemDetailFragment;
import com.visionboard.app.models.VisionItem;

import java.util.ArrayList;
import java.util.List;

public class VisionItemPagerAdapter extends FragmentStateAdapter {
    
    private List<VisionItem> visionItems = new ArrayList<>();
    
    public VisionItemPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }
    
    @NonNull
    @Override
    public Fragment createFragment(int position) {
        if (position >= 0 && position < visionItems.size()) {
            return VisionItemDetailFragment.newInstance(visionItems.get(position));
        }
        return new Fragment(); // Fallback
    }
    
    @Override
    public int getItemCount() {
        return visionItems.size();
    }
    
    public void setVisionItems(List<VisionItem> items) {
        this.visionItems = items;
        notifyDataSetChanged();
    }
}
