package com.visionboard.app.fragments;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.visionboard.app.R;
import com.visionboard.app.models.VisionItem;
import com.visionboard.app.utils.ImagePickerUtil;
import com.visionboard.app.viewmodels.VisionItemViewModel;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class AddVisionItemDialogFragment extends DialogFragment {
    
    private static final int PICK_IMAGE_REQUEST = 1;
    private EditText titleEditText;
    private EditText descriptionEditText;
    private ImageView imagePreview;
    private Button selectImageButton;
    private Button saveButton;
    private Button cancelButton;
    private VisionItemViewModel viewModel;
    private Uri selectedImageUri;
    
    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity());
        
        // Inflate custom layout
        android.view.View view = requireActivity().getLayoutInflater()
            .inflate(R.layout.dialog_add_vision_item, null);
        
        // Initialize views
        titleEditText = view.findViewById(R.id.titleEditText);
        descriptionEditText = view.findViewById(R.id.descriptionEditText);
        imagePreview = view.findViewById(R.id.imagePreview);
        selectImageButton = view.findViewById(R.id.selectImageButton);
        saveButton = view.findViewById(R.id.saveButton);
        cancelButton = view.findViewById(R.id.cancelButton);
        
        // Get ViewModel
        viewModel = new ViewModelProvider(this).get(VisionItemViewModel.class);
        
        // Set up listeners
        selectImageButton.setOnClickListener(v -> {
            Intent intent = ImagePickerUtil.getImagePickerIntent();
            startActivityForResult(intent, PICK_IMAGE_REQUEST);
        });
        
        saveButton.setOnClickListener(v -> saveVisionItem());
        
        cancelButton.setOnClickListener(v -> dismiss());
        
        builder.setView(view);
        return builder.create();
    }
    
    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == android.app.Activity.RESULT_OK) {
            if (data != null && data.getData() != null) {
                selectedImageUri = data.getData();
                
                if (selectedImageUri != null) {
                    Glide.with(this)
                        .load(selectedImageUri)
                        .into(imagePreview);
                }
            }
        }
    }
    
    private void saveVisionItem() {
        String title = titleEditText.getText().toString().trim();
        String description = descriptionEditText.getText().toString().trim();
        String imagePath = selectedImageUri != null ? selectedImageUri.toString() : "";
        
        if (title.isEmpty()) {
            Toast.makeText(requireContext(), "Title cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }
        
        VisionItem visionItem = new VisionItem(title, description, imagePath);
        viewModel.insert(visionItem);
        
        Toast.makeText(requireContext(), "Vision item added!", Toast.LENGTH_SHORT).show();
        dismiss();
    }
}
