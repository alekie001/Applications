package com.visionboard.app.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.visionboard.app.databinding.ItemVisionBinding;
import com.visionboard.app.models.VisionItem;

import java.util.ArrayList;
import java.util.List;

public class VisionItemAdapter extends RecyclerView.Adapter<VisionItemAdapter.ViewHolder> {
    
    private List<VisionItem> visionItems = new ArrayList<>();
    private OnItemClickListener listener;
    
    public interface OnItemClickListener {
        void onItemClick(VisionItem visionItem);
        void onDeleteClick(VisionItem visionItem);
    }
    
    public VisionItemAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemVisionBinding binding = ItemVisionBinding.inflate(
            LayoutInflater.from(parent.getContext()), parent, false
        );
        return new ViewHolder(binding);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        VisionItem item = visionItems.get(position);
        holder.bind(item);
    }
    
    @Override
    public int getItemCount() {
        return visionItems.size();
    }
    
    public void setVisionItems(List<VisionItem> items) {
        this.visionItems = items;
        notifyDataSetChanged();
    }
    
    public class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemVisionBinding binding;
        
        public ViewHolder(ItemVisionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
        
        public void bind(VisionItem item) {
            binding.titleTextView.setText(item.title);
            binding.descriptionTextView.setText(item.description);
            
            if (item.imagePath != null && !item.imagePath.isEmpty()) {
                Glide.with(binding.getRoot())
                    .load(item.imagePath)
                    .into(binding.visionImageView);
            }
            
            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) listener.onItemClick(item);
            });
            
            binding.deleteButton.setOnClickListener(v -> {
                if (listener != null) listener.onDeleteClick(item);
            });
        }
    }
}
