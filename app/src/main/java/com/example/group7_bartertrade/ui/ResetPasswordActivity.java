package com.example.group7_bartertrade.ui;


import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.group7_bartertrade.R;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

public class ResetPasswordActivity extends AppCompatActivity implements View.OnClickListener {

    private FirebaseAuth mAuth;
    private EditText email;
    private Boolean validEmail;
    private Boolean checked = false;


    @Override
    public void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.reset_password);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        mAuth = FirebaseAuth.getInstance();
        email = (EditText) findViewById(R.id.emailBox);
        Button resetButton = (Button) findViewById(R.id.VerifyBtn);
        Button backButton = findViewById(R.id.backButtonReset);

        backButton.setOnClickListener(view -> finish());
        resetButton.setOnClickListener(this);
    }

    public void setStatusMessage(String message){
        Snackbar snackbar = Snackbar.make(findViewById(R.id.main), message, Snackbar.LENGTH_LONG);
        snackbar.show();
    }


    @Override
    public void onClick(View view) {
        String emailString = email.getText().toString().trim();
        int id = view.getId();
        if(id == R.id.VerifyBtn){
            if (TextUtils.isEmpty(emailString)) {
                String message = getResources().getString(R.string.INVALID_EMAIL);
                setStatusMessage(message);}

            else {
                checkEmailExsit(emailString, view);
            }
        }
    }


    public void checkEmailExsit(String emailString, View view){
        FirebaseDatabase firebaseDatabase = FirebaseDatabase.getInstance();
        DatabaseReference myRef = firebaseDatabase.getReference("BarterTrader/users");

        Query query = myRef.orderByChild("email").equalTo(emailString);

        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                checked = true;
                if(snapshot.exists()){
                    String message = getResources().getString(R.string.REGISTERED_EMAIL);
                    setStatusMessage(message);
                    validEmail = true;

                    changePassword(view);
                }
                else {
                    String message = getResources().getString(R.string.UNREGISTERED_EMAIL);
                    setStatusMessage(message);
                    validEmail = false;
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }


    /**
     *
     * @param view
     */
    public void changePassword(View view) {
        if(!checked){
            setStatusMessage(getResources().getString(R.string.VERIFY_FIRST));
            return;
        }

        if(!validEmail) {
            String message = getResources().getString(R.string.UNREGISTERED_EMAIL);
            setStatusMessage(message);
            return;
        }

        Intent changePasswordIntent = new Intent(this, NewPasswordActivity.class);
        changePasswordIntent.putExtra("email", email.getText().toString());
        startActivity(changePasswordIntent);

    }

}
