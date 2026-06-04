package com.visionboard.app.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.visionboard.app.databinding.ItemStickyNoteBinding;
import com.visionboard.app.models.StickyNote;

import java.util.ArrayList;
import java.util.List;

public class StickyNoteAdapter extends RecyclerView.Adapter<StickyNoteAdapter.ViewHolder> {
    
    private List<StickyNote> stickyNotes = new ArrayList<>();
    private OnNoteDeleteListener listener;
    
    public interface OnNoteDeleteListener {
        void onDelete(StickyNote note);
    }
    
    public StickyNoteAdapter(OnNoteDeleteListener listener) {
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemStickyNoteBinding binding = ItemStickyNoteBinding.inflate(
            LayoutInflater.from(parent.getContext()), parent, false
        );
        return new ViewHolder(binding);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        StickyNote note = stickyNotes.get(position);
        holder.bind(note);
    }
    
    @Override
    public int getItemCount() {
        return stickyNotes.size();
    }
    
    public void setStickyNotes(List<StickyNote> notes) {
        this.stickyNotes = notes;
        notifyDataSetChanged();
    }
    
    public class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemStickyNoteBinding binding;
        
        public ViewHolder(ItemStickyNoteBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
        
        public void bind(StickyNote note) {
            binding.noteContentTextView.setText(note.content);
            binding.getRoot().setBackgroundColor(android.graphics.Color.parseColor(note.color));
            
            binding.deleteNoteButton.setOnClickListener(v -> {
                if (listener != null) listener.onDelete(note);
            });
        }
    }
}
