package com.example.group7_bartertrade.ui;


import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.group7_bartertrade.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;

import android.widget.ArrayAdapter;

import java.util.ArrayList;

public class SettingsActivity extends AppCompatActivity implements View.OnClickListener {

    private FirebaseAuth mAuth;
    private Spinner roleSpinner;
    private Button confirmButton;
    private Button backButton;
    private Button logoutButton;
    private String email;

    TextView preferredView;
    boolean[] selectedCategory;
    ArrayList<Integer> categoryList = new ArrayList<>();
    String[] categoryArray = {"Clothing", "Home Appliances", "Books", "Toys"};
    private EditText preferredRadiusView;




    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.settings);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mAuth = FirebaseAuth.getInstance();
        roleSpinner = findViewById(R.id.settingsRoleSelect);
        confirmButton = findViewById(R.id.settingsConfirmBtn);
        backButton = findViewById(R.id.settingsBackBtn);
        logoutButton = findViewById(R.id.logoutButton);
        preferredRadiusView = findViewById(R.id.preferredRadius);

        email = mAuth.getCurrentUser().getEmail();
        confirmButton.setOnClickListener(this);
        backButton.setOnClickListener(this);

        logoutButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logOut();
            }
        });

        // Setup the spinner for role selection
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.user_roles, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        roleSpinner.setAdapter(adapter);

        // Assign the preferredView TextView
        preferredView = findViewById(R.id.preferredCategories);

        // Initialize the selectedLanguage array for checkbox tracking
        selectedCategory = new boolean[categoryArray.length];

        // Load user preferences from Firebase
        loadUserPreferences();

        // Handle category selection dialog
        preferredView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showCategorySelectionDialog();
            }
        });
    }

    // Fetch the preferred categories from Firebase and update the UI
    private void loadUserPreferences() {
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        DatabaseReference dbRef = database.getReference("BarterTrader/users");

        Query query = dbRef.orderByChild("email").equalTo(email);
        query.get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult().hasChildren()) {
                for (DataSnapshot snapshot : task.getResult().getChildren()) {
                    // Load the preferredRadius value from Firebase
                    Integer preferredRadius = snapshot.child("preferredRadius").getValue(Integer.class);

                    // If a valid radius is found, set it in the EditText
                    if (preferredRadius != null) {
                        preferredRadiusView.setText(String.valueOf(preferredRadius));
                    }
                    // Fetch the preferredCategories ArrayList<String> from the database
                    ArrayList<String> preferredCategories = (ArrayList<String>) snapshot.child("preferredCategories").getValue();

                    if (preferredCategories != null) {
                        // Mark the categories as selected based on the fetched preferences
                        for (String category : preferredCategories) {
                            for (int i = 0; i < categoryArray.length; i++) {
                                if (category.equals(categoryArray[i])) {
                                    selectedCategory[i] = true;
                                    categoryList.add(i);
                                }
                            }
                        }
                        // Update the TextView to display selected categories
                        updatePreferredCategoriesTextView();
                    }
                }
            } else {
                Toast.makeText(SettingsActivity.this, "User not found.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Update the TextView with selected categories
    private void updatePreferredCategoriesTextView() {
        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < categoryList.size(); i++) {
            stringBuilder.append(categoryArray[categoryList.get(i)]);
            if (i != categoryList.size() - 1) {
                stringBuilder.append(", ");
            }
        }
        preferredView.setText(stringBuilder.toString());
    }

    // Display category selection dialog
    private void showCategorySelectionDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(SettingsActivity.this);
        builder.setTitle("Select Preferred Categories for Alerts");
        builder.setCancelable(false);

        builder.setMultiChoiceItems(categoryArray, selectedCategory, new DialogInterface.OnMultiChoiceClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i, boolean b) {
                if (b) {
                    categoryList.add(i);
                } else {
                    categoryList.remove(Integer.valueOf(i));
                }
            }
        });

        builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                updatePreferredCategoriesTextView();
            }
        });

        builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.dismiss();
            }
        });

        builder.setNeutralButton("Clear All", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                for (int j = 0; j < selectedCategory.length; j++) {
                    selectedCategory[j] = false;
                }
                categoryList.clear();
                preferredView.setText("");
            }
        });

        builder.show();
    }


    @Override
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.settingsConfirmBtn) {
            String selectedRole = roleSpinner.getSelectedItem().toString();

            if (TextUtils.isEmpty(selectedRole) || (!selectedRole.equals("Provider") && !selectedRole.equals("Receiver"))) {
                Toast.makeText(this, "Please select a valid role: Provider or Receiver", Toast.LENGTH_SHORT).show();
            }

            // Validate preferred radius
            String preferredRadiusStr = preferredRadiusView.getText().toString().trim();
            if (TextUtils.isEmpty(preferredRadiusStr)) {
                Toast.makeText(this, "Please enter a preferred radius", Toast.LENGTH_SHORT).show();
                return;
            }

            // Convert the preferred radius to an integer
            int preferredRadius = Integer.parseInt(preferredRadiusStr);
            if (preferredRadius <= 0) {
                Toast.makeText(this, "Preferred radius must be a positive number", Toast.LENGTH_SHORT).show();
                return;
            }

            String email = mAuth.getCurrentUser().getEmail();
            updateDatabase(selectedRole, email);
            updatePreferredCategoriesInDatabase(email);
            updatePreferredRadiusInDatabase(email, preferredRadius);

            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            } {
                toDashboardPage(email);
            }
        } else if (id == R.id.settingsBackBtn) {
            toDashboardPage(email);
        }

    }

    private void updateDatabase(String role, String email) {
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        DatabaseReference dbRef = database.getReference("BarterTrader/users");

        Query query = dbRef.orderByChild("email").equalTo(email);
        query.get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult().hasChildren()) {
                for (DataSnapshot snapshot : task.getResult().getChildren()) {
                    snapshot.getRef().child("role").setValue(role).addOnCompleteListener(updateTask -> {
                        if (updateTask.isSuccessful()) {
                            String message = getResources().getString(R.string.ROLE_UPDATE_SUCCESS);
                            setStatusMessage(message);
                        } else {
                            String message = getResources().getString(R.string.ROLE_UPDATE_FAILURE);
                            setStatusMessage(message);
                        }
                    });
                }
            } else {
                Toast.makeText(SettingsActivity.this, "User not found.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updatePreferredCategoriesInDatabase(String email) {
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        DatabaseReference dbRef = database.getReference("BarterTrader/users");

        // Query for the user by email
        Query query = dbRef.orderByChild("email").equalTo(email);
        query.get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult().hasChildren()) {
                for (DataSnapshot snapshot : task.getResult().getChildren()) {
                    // Create an ArrayList of the selected categories
                    ArrayList<String> selectedCategories = new ArrayList<>();
                    for (Integer index : categoryList) {
                        selectedCategories.add(categoryArray[index]);
                    }

                    // Update the 'preferredCategories' field in Firebase
                    snapshot.getRef().child("preferredCategories").setValue(selectedCategories)
                            .addOnCompleteListener(updateTask -> {
                                if (updateTask.isSuccessful()) {
                                    Toast.makeText(SettingsActivity.this, "Preferred Categories Updated Successfully", Toast.LENGTH_SHORT).show();
                                } else {
                                    Toast.makeText(SettingsActivity.this, "Failed to Update Preferred Categories", Toast.LENGTH_SHORT).show();
                                }
                            });
                }
            } else {
                Toast.makeText(SettingsActivity.this, "User not found.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updatePreferredRadiusInDatabase(String email, int preferredRadius) {
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        DatabaseReference dbRef = database.getReference("BarterTrader/users");

        // Query for the user by email
        Query query = dbRef.orderByChild("email").equalTo(email);
        query.get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult().hasChildren()) {
                for (DataSnapshot snapshot : task.getResult().getChildren()) {
                    // Update the 'preferredRadius' field in Firebase
                    snapshot.getRef().child("preferredRadius").setValue(preferredRadius)
                            .addOnCompleteListener(updateTask -> {
                                if (updateTask.isSuccessful()) {
                                    Toast.makeText(SettingsActivity.this, "Preferred Radius Updated Successfully", Toast.LENGTH_SHORT).show();
                                } else {
                                    Toast.makeText(SettingsActivity.this, "Failed to Update Preferred Radius", Toast.LENGTH_SHORT).show();
                                }
                            });
                }
            } else {
                Toast.makeText(SettingsActivity.this, "User not found.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setStatusMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    public void toDashboardPage(String email){
        Intent intent = new Intent(SettingsActivity.this, DashboardActivity.class);
        intent.putExtra("email",email);
        startActivity(intent);
    }

    public void logOut(){
        mAuth.signOut();
        Intent intent = new Intent(SettingsActivity.this, LoginActivity.class);
        startActivity(intent);
    }
}
