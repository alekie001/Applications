package com.visionboard.app.fragments;

import android.app.AlertDialog;
import android.app.Dialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import com.visionboard.app.R;
import com.visionboard.app.models.StickyNote;
import com.visionboard.app.viewmodels.StickyNoteViewModel;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class AddStickyNoteDialogFragment extends DialogFragment {
    
    private EditText contentEditText;
    private Button colorButton;
    private Button saveButton;
    private Button cancelButton;
    private StickyNoteViewModel viewModel;
    private String selectedColor = "#FFFF00"; // Default yellow
    private static final String[] COLORS = {"#FFFF00", "#FF6B6B", "#4ECDC4", "#95E1D3", "#FFD93D"};
    
    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity());
        
        // Inflate custom layout
        android.view.View view = requireActivity().getLayoutInflater()
            .inflate(R.layout.dialog_add_sticky_note, null);
        
        // Initialize views
        contentEditText = view.findViewById(R.id.noteContentEditText);
        colorButton = view.findViewById(R.id.selectColorButton);
        saveButton = view.findViewById(R.id.saveStickyNoteButton);
        cancelButton = view.findViewById(R.id.cancelStickyNoteButton);
        
        // Get ViewModel
        viewModel = new ViewModelProvider(this).get(StickyNoteViewModel.class);
        
        // Set up listeners
        colorButton.setOnClickListener(v -> showColorPicker());
        
        saveButton.setOnClickListener(v -> saveStickyNote());
        
        cancelButton.setOnClickListener(v -> dismiss());
        
        builder.setView(view);
        return builder.create();
    }
    
    private void showColorPicker() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity());
        builder.setTitle("Select Color");
        
        // Create color options with names
        String[] colorNames = {"Yellow", "Red", "Teal", "Green", "Orange"};
        
        builder.setSingleChoiceItems(colorNames, -1, (dialog, which) -> {
            selectedColor = COLORS[which];
            colorButton.setBackgroundColor(android.graphics.Color.parseColor(selectedColor));
        });
        
        builder.setPositiveButton("OK", (dialog, which) -> dialog.dismiss());
        builder.show();
    }
    
    private void saveStickyNote() {
        String content = contentEditText.getText().toString().trim();
        
        if (content.isEmpty()) {
            Toast.makeText(requireContext(), "Note content cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }
        
        StickyNote stickyNote = new StickyNote(content, selectedColor);
        viewModel.insert(stickyNote);
        
        Toast.makeText(requireContext(), "Sticky note added!", Toast.LENGTH_SHORT).show();
        dismiss();
    }
}
