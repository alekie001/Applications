package com.visionboard.app.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.visionboard.app.databinding.ItemEventBinding;
import com.visionboard.app.models.Event;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.ViewHolder> {
    
    private List<Event> events = new ArrayList<>();
    private OnEventDeleteListener listener;
    
    public interface OnEventDeleteListener {
        void onDelete(Event event);
    }
    
    public EventAdapter(OnEventDeleteListener listener) {
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemEventBinding binding = ItemEventBinding.inflate(
            LayoutInflater.from(parent.getContext()), parent, false
        );
        return new ViewHolder(binding);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Event event = events.get(position);
        holder.bind(event);
    }
    
    @Override
    public int getItemCount() {
        return events.size();
    }
    
    public void setEvents(List<Event> events) {
        this.events = events;
        notifyDataSetChanged();
    }
    
    public class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemEventBinding binding;
        
        public ViewHolder(ItemEventBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
        
        public void bind(Event event) {
            binding.eventTitleTextView.setText(event.title);
            
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
            String dateStr = sdf.format(new Date(event.eventTime));
            binding.eventTimeTextView.setText(dateStr);
            
            binding.deleteEventButton.setOnClickListener(v -> {
                if (listener != null) listener.onDelete(event);
            });
        }
    }
}
