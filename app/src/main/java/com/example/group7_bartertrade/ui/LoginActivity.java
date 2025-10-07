package com.example.group7_bartertrade.ui;

import static android.content.ContentValues.TAG;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.group7_bartertrade.R;
import com.example.group7_bartertrade.util.Validator;
import com.example.group7_bartertrade.firebase.FirebaseCRUD;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.messaging.FirebaseMessaging;


public class LoginActivity extends AppCompatActivity implements View.OnClickListener{

private FirebaseCRUD firebaseCRUD;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    EdgeToEdge.enable(this);
    setContentView(R.layout.login);
    ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
      Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
      v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
      return insets;
    });


    firebaseCRUD = new FirebaseCRUD();

    Button backButton = findViewById(R.id.backButtonLogin);
    backButton.setOnClickListener(view -> finish());

    Button loginButton = findViewById(R.id.loginBtn);
    loginButton.setOnClickListener(this);
  }

  @Override
  public void onClick(View view){
    int id_btn = view.getId();

    if(id_btn == R.id.loginBtn){
      EditText enteredEmail = findViewById(R.id.emailBox);
      EditText enteredPassword = findViewById(R.id.passwordBox);
      String email = enteredEmail.getText().toString();
      String password = enteredPassword.getText().toString();

      Validator validator = new Validator();
      String message;

      if (!validator.validLoginFormat(email,password)){
        message = getResources().getString(R.string.INVALID_FORMAT);
        setStatusMessage(message);
      } else {
        checkLogin(email, password);
      }
    }

  }

  public void setStatusMessage(String message){
    Snackbar snackbar = Snackbar.make(findViewById(R.id.result), message
            , Snackbar.LENGTH_LONG);
    snackbar.show();
  }


  /**
   *  Method performs the login validation using FirebaseAuth using email and password as sign in provider
   *  https://firebase.google.com/docs/auth/android/password-auth
   * @param email the entered email by user
   * @param password the entered password by user
   */
  public void checkLogin(String email, String password){
   firebaseCRUD.getmAuth().signInWithEmailAndPassword(email,password).addOnCompleteListener(this, task -> {
     if (task.isSuccessful()) {
       Log.d(TAG, "signInWithEmail:success");
       updateToken();
       Toast.makeText(LoginActivity.this,"VALID USER LOGIN",Toast.LENGTH_LONG).show();
       toDashboardPage(email);
     }
     else {
       Log.w(TAG, "signInWithEmail:failure", task.getException());
       String message = getResources().getString(R.string.INCORRECT_CREDENTIALS);
       setStatusMessage(message);
       Toast.makeText(LoginActivity.this, task.getException().toString(),
               Toast.LENGTH_SHORT).show();
     }
   });
  }
/**
  Method takes a user to the dashboard page, and is called only when FirebaseAuth has verified
 the user
 */
  public void toDashboardPage(String email){
    Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
    intent.putExtra("email",email);
    startActivity(intent);
  }

  private void updateToken() {
    FirebaseMessaging.getInstance().getToken()
            .addOnCompleteListener(tokenTask -> {
              if (tokenTask.isSuccessful()) {
                String token = tokenTask.getResult();
                String userId = firebaseCRUD.getmAuth().getCurrentUser().getUid();

                // Update token in database
                FirebaseDatabase.getInstance()
                        .getReference("BarterTrader/users")
                        .child(userId)
                        .child("fcmToken")
                        .setValue(token);
              }
            });
  }
}