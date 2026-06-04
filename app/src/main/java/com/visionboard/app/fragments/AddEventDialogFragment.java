package com.visionboard.app.fragments;

import android.app.AlertDialog;
import android.app.Dialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.NumberPicker;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import com.visionboard.app.R;
import com.visionboard.app.models.Event;
import com.visionboard.app.viewmodels.EventViewModel;

import dagger.hilt.android.AndroidEntryPoint;

import java.util.Calendar;

@AndroidEntryPoint
public class AddEventDialogFragment extends DialogFragment {
    
    private EditText titleEditText;
    private EditText descriptionEditText;
    private Button selectDateTimeButton;
    private Button saveButton;
    private Button cancelButton;
    private EventViewModel viewModel;
    private long selectedEventTime;
    
    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity());
        
        // Inflate custom layout
        android.view.View view = requireActivity().getLayoutInflater()
            .inflate(R.layout.dialog_add_event, null);
        
        // Initialize views
        titleEditText = view.findViewById(R.id.eventTitleEditText);
        descriptionEditText = view.findViewById(R.id.eventDescriptionEditText);
        selectDateTimeButton = view.findViewById(R.id.selectDateTimeButton);
        saveButton = view.findViewById(R.id.saveEventButton);
        cancelButton = view.findViewById(R.id.cancelEventButton);
        
        // Get ViewModel
        viewModel = new ViewModelProvider(this).get(EventViewModel.class);
        
        // Set default time to current time
        selectedEventTime = System.currentTimeMillis();
        
        // Set up listeners
        selectDateTimeButton.setOnClickListener(v -> showDateTimePicker());
        
        saveButton.setOnClickListener(v -> saveEvent());
        
        cancelButton.setOnClickListener(v -> dismiss());
        
        builder.setView(view);
        return builder.create();
    }
    
    private void showDateTimePicker() {
        // Simple time picker - for production use a proper date/time picker library
        AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity());
        builder.setTitle("Set Event Time");
        
        // For now, just update to current time + 24 hours
        selectedEventTime = System.currentTimeMillis() + (24 * 60 * 60 * 1000);
        selectDateTimeButton.setText("Selected: Tomorrow at current time");
        
        builder.setPositiveButton("OK", (dialog, which) -> dialog.dismiss());
        builder.show();
    }
    
    private void saveEvent() {
        String title = titleEditText.getText().toString().trim();
        String description = descriptionEditText.getText().toString().trim();
        
        if (title.isEmpty()) {
            Toast.makeText(requireContext(), "Event title cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }
        
        Event event = new Event(title, description, selectedEventTime, 15); // 15 min reminder
        viewModel.insert(event);
        
        Toast.makeText(requireContext(), "Event added!", Toast.LENGTH_SHORT).show();
        dismiss();
    }
}
