package com.example.group7_bartertrade.ui;

import android.content.Intent;
import android.location.Location;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.group7_bartertrade.R;
import com.example.group7_bartertrade.core.User;
import com.example.group7_bartertrade.maps.Locator;
import com.example.group7_bartertrade.util.Validator;
import com.example.group7_bartertrade.firebase.FirebaseCRUD;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseUser;

public class RegistrationActivity extends AppCompatActivity implements View.OnClickListener {

  private Spinner spinner;
  private FirebaseCRUD firebaseCRUD;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    EdgeToEdge.enable(this);
    setContentView(R.layout.registration);

    ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
      Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
      v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
      return insets;
    });

    firebaseCRUD = new FirebaseCRUD();

    Button backButton = findViewById(R.id.backButtonReg);
    backButton.setOnClickListener(view -> finish());

    Button submit_btn = findViewById(R.id.submitBtn);
    submit_btn.setOnClickListener(this);

    // Initialize the spinner
    loadSpinner();
  }

  @Override
  public void onClick(View view) {
    if (view.getId() == R.id.submitBtn) {
      EditText nameBox = findViewById(R.id.nameField);
      EditText emailBox = findViewById(R.id.emailField);
      EditText passwordBox = findViewById(R.id.passwordField);

      String name = nameBox.getText().toString();
      String email = emailBox.getText().toString();
      String password = passwordBox.getText().toString();

      // Add null check for spinner
      String selectedRole = "";
      if (spinner != null && spinner.getSelectedItem() != null) {
        selectedRole = spinner.getSelectedItem().toString();
      }

      validateRegistration(name, email, password, selectedRole);
    }
  }

  protected void loadSpinner() {
    ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
            R.array.user_roles, android.R.layout.simple_spinner_item);

    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

    spinner = findViewById(R.id.userRole);
    if (spinner != null) {
      spinner.setAdapter(adapter);
    }
  }

  protected void validateRegistration(String name, String email, String password, String role) {
    Validator validator = new Validator();
    String errorMsg = "";

    if (!validator.validateName(name)) {
      errorMsg = getResources().getString(R.string.INVALID_NAME).trim();
    }
    else if (!validator.validateEmail(email)) {
      errorMsg = getResources().getString(R.string.INVALID_EMAIL).trim();
    }
    else if (!validator.validatePassword(password)) {
      if ((password.length() < 8 || password.length() > 12)) {
        errorMsg = getResources().getString(R.string.INVALID_LENGTH_PASSWORD).trim();
      }
      else {
        errorMsg = getResources().getString(R.string.INVALID_PASSWORD).trim();
      }
    }
    else if (!validator.validateRole(role)) {
      errorMsg = getResources().getString(R.string.INVALID_ROLE).trim();
    }

    if (!validator.userIsValid(name, email, password, role)) {
      displayMsg(errorMsg);
    } else {
      registerUserWithFirebaseAuth(name, email, password, role);
    }
  }

  /**
   * Method uses Firebase Authentication feature to add the user's email and password for later
   * validation, and then generates a random ID to store a single user into the Realtime Database.
   * Since method is only called when the valid user credentials are entered, an error message is
   * only printed if a Firebase system error occurs.
   * @param name The user's name
   * @param email The user's email
   * @param password The user's password
   * @param role The user's role
   */
  protected void registerUserWithFirebaseAuth(String name, String email, String password, String role) {
    firebaseCRUD.getmAuth().createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this, task -> {
              if (task.isSuccessful()) {
                FirebaseUser firebaseUser = firebaseCRUD.getmAuth().getCurrentUser();
                if (firebaseUser != null) {
                  // Create user without requiring location first

                  Location location = Locator.getLocation(this);

                  User user = new User(name, email, password, role,location);

                  // Write to database with completion listener
                  firebaseCRUD.writeToUserDatabase(firebaseUser.getUid(), user)
                          .addOnSuccessListener(aVoid -> {
                            displayMsg(getString(R.string.VALID_USER));
                            directToLogin();
                          })
                          .addOnFailureListener(e -> {
                            displayMsg("Failed to save user data: " + e.getMessage());
                            // Optionally delete the authentication user since database write failed
                            firebaseUser.delete();
                          });
                }
              } else {
                displayMsg("Registration failed: " +
                        (task.getException() != null ? task.getException().getMessage() : "Unknown error"));
              }
            });
  }

  /**
   * Method displays a snackbar message showing the registration status.
   * Displays messages to show if credentials are of invalid format, or if
   * registration is a success.
   */
  protected void displayMsg(String msg) {
    Snackbar snackbar = Snackbar.make(findViewById(R.id.textField), msg, Snackbar.LENGTH_LONG);
    snackbar.show();
  }

  /**
   * Method navigates to the login page once registration information is validated and sent to
   * Firebase.
   */
  public void directToLogin() {
    Intent intent = new Intent(RegistrationActivity.this, LoginActivity.class);
    startActivity(intent);
  }
}
