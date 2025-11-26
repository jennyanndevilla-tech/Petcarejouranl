package com.example.petcarejournal;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class AddPetActivity extends AppCompatActivity {

    private EditText editName, editType, editAge;
    private Button btnSavePet;
    private DatabaseReference petDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_pet); // Make sure this matches your XML layout file name

        // Initialize views
        editName = findViewById(R.id.editName);
        editType = findViewById(R.id.editType);
        editAge = findViewById(R.id.editAge);
        btnSavePet = findViewById(R.id.btnSavePet);

        // Initialize Firebase Database reference
        petDatabase = FirebaseDatabase.getInstance().getReference("Pets");

        // Set button click listener
        btnSavePet.setOnClickListener(v -> savePet());
    }

    private void savePet() {
        String name = editName.getText().toString().trim();
        String type = editType.getText().toString().trim();
        String age = editAge.getText().toString().trim();

        if (name.isEmpty() || type.isEmpty() || age.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Generate unique ID for pet
        String petId = petDatabase.push().getKey();
        if (petId == null) {
            Toast.makeText(this, "Error generating ID", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create Pet object
        Pet pet = new Pet(petId, name, type, age);

        // Save to Firebase
        petDatabase.child(petId).setValue(pet).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(this, "Pet Saved!", Toast.LENGTH_SHORT).show();

                // Navigate to PetListActivity
                Intent intent = new Intent(AddPetActivity.this, PetListActivity.class);
                startActivity(intent);
                finish(); // close AddPetActivity
            } else {
                Toast.makeText(this, "Failed to Save", Toast.LENGTH_SHORT).show();
            }
        });
    }
}

