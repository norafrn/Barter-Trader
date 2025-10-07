package com.example.group7_bartertrade.ui;



import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.group7_bartertrade.R;
import com.example.group7_bartertrade.util.Validator;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;

public class NewPasswordActivity extends AppCompatActivity implements View.OnClickListener {

    private FirebaseAuth mAuth;
    private EditText password;
    private EditText confirmPassword;
    private Validator validator;
    private String email;

    @Override
    public void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.new_password);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.newPassword), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        mAuth = FirebaseAuth.getInstance();
        validator = new Validator();
        email = getIntent().getStringExtra("email");

        Button backButton = findViewById(R.id.backButtonNew);
        backButton.setOnClickListener(view -> finish());

        Button submitBtn = (Button) findViewById(R.id.submitBtn);
        password = findViewById(R.id.newPasswordText);
        confirmPassword = findViewById(R.id.comforationText);

        submitBtn.setOnClickListener(this);
    }


    public void setStatusMessage(String message){
        Snackbar snackbar = Snackbar.make(findViewById(R.id.newPassword), message, Snackbar.LENGTH_LONG);
        snackbar.show();
    }

    @Override
    public void onClick(View view) {

        String newPassword = password.getText().toString().trim();
        String confirmPassword = this.confirmPassword.getText().toString().trim();

        if (TextUtils.isEmpty(newPassword) || TextUtils.isEmpty(confirmPassword)) {
            String message = getResources().getString(R.string.INVALID_LENGTH_PASSWORD);
            setStatusMessage(message);
        }else if(!newPassword.equals(confirmPassword)){
            String message = getResources().getString(R.string.PASSWORD_MISMATCH);
            setStatusMessage(message);
        }
        else if(!validator.validatePassword(newPassword)){
            String message = getResources().getString(R.string.INVALID_PASSWORD);
            setStatusMessage(message);
        }
        else {
            updateDatabase(newPassword, email);
        }
    }

    private void updateDatabase(String password, String email){
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        DatabaseReference dbRef = database.getReference("BarterTrader/users");

        Query query = dbRef.orderByChild("email").equalTo(email);
        query.get().addOnCompleteListener(task -> {
           if(task.isSuccessful() && task.getResult().hasChildren()){
               for (DataSnapshot snapshot: task.getResult().getChildren()){
                   snapshot.getRef().child("password").setValue(password).addOnCompleteListener(updateTask -> {
                       if(updateTask.isSuccessful()){
                           String message = getResources().getString(R.string.PASSWORD_RESET_SUCCESS);
                           setStatusMessage(message);
                           updatePassword(password, email);
                       }
                       else{
                           String message = getResources().getString(R.string.PASSWORD_RESET_FAILURE);
                           setStatusMessage(message);
                       }
                   });
               }

           }
        });
    }



    public void updatePassword(String newpassword, String email){
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if(currentUser != null){
            currentUser.updatePassword(newpassword).addOnCompleteListener(authTask -> {
                if(authTask.isSuccessful()){
                    updateDatabase(newpassword, email);
                    String message = getResources().getString(R.string.PASSWORD_RESET_SUCCESS);
                    setStatusMessage(message);
                    mAuth.signOut();
                    toHomePage();
                    }
                else{
                    String message = getResources().getString(R.string.PASSWORD_RESET_FAILURE);
                    setStatusMessage(message);
                }

            });
        }
    }

    public void toHomePage(){
        Intent intent = new Intent(NewPasswordActivity.this, HomeActivity.class);
        startActivity(intent);
    }



}






