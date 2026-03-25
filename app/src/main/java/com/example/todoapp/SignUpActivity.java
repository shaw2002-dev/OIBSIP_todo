package com.example.todoapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.todoapp.Utils.DataBaseHelper;

public class SignUpActivity extends AppCompatActivity {

    EditText username, password;
    TextView loginText;
    Button signupButton;
    DataBaseHelper dataBaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sign_up);

        username = findViewById(R.id.userNameText);
        password = findViewById(R.id.passwordText);
        signupButton = findViewById(R.id.signupButton);
        loginText = findViewById(R.id.textLogin);
        dataBaseHelper = new DataBaseHelper(this);

        loginText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(SignUpActivity.this, LoginActivity.class);
                startActivity(intent);
            }
        });

        signupButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String user = username.getText().toString().trim();
                String pass = password.getText().toString().trim();
                if(user.isEmpty() || pass.isEmpty()){
                    Toast.makeText(SignUpActivity.this, "Please enter your username and password",Toast.LENGTH_SHORT).show();
                }
                else{
                    if(dataBaseHelper.registerUser(user,pass)){
                        getSharedPreferences("USER_SESSION", MODE_PRIVATE)
                                .edit()
                                .putBoolean("isLoggedIn", true)
                                .putString("username", user)
                                .apply();

                        Intent intent = new Intent(SignUpActivity.this, MainActivity.class);
                        intent.putExtra("USERNAME", user);
                        startActivity(intent);
                        finish();
                    }
                    else {
                        Toast.makeText(SignUpActivity.this, "Registration failed", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}