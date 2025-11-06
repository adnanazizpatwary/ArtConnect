package com.example.artconnect;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.databinding.DataBindingUtil;

import com.example.artconnect.databinding.ActivityRegistrationBinding;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class RegistrationActivity extends AppCompatActivity {
    private ActivityRegistrationBinding binding;
    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firebaseFirestoreDb;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding= DataBindingUtil.setContentView(this,R.layout.activity_registration);
        firebaseAuth=FirebaseAuth.getInstance();
        firebaseFirestoreDb=FirebaseFirestore.getInstance();
        binding.registerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name=binding.nameEditText.getText().toString().trim();
                String email=binding.emailEditText.getText().toString().trim();
                String pass=binding.passwordEditText.getText().toString().trim();
                if(name.isEmpty()){
                    binding.nameEditText.setError("This Field Must Not be Empty");
                } else if (email.isEmpty()) {
                    binding.emailEditText.setError("This field Must Not be Empty");

                } else if (pass.isEmpty()) {
                    binding.passwordEditText.setError("This Field Must Not be Empty");

                }
                else{
                    firebaseAuth.createUserWithEmailAndPassword(email,pass).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                        @Override
                        public void onComplete(@NonNull Task<AuthResult> task) {
                            if(task.isSuccessful()){
                                String uid=firebaseAuth.getCurrentUser().getUid();
                                Map<String,Object> userProfile=new HashMap<>();
                                userProfile.put("name",name);
                                userProfile.put("bio","");
                                userProfile.put("ProfileImage","");
                                firebaseFirestoreDb.collection("users").document(uid).set(userProfile).addOnSuccessListener(new OnSuccessListener<Void>() {
                                    @Override
                                    public void onSuccess(Void unused) {
                                        Toast.makeText(RegistrationActivity.this, "Successful", Toast.LENGTH_SHORT).show();
                                        startActivity(new Intent(RegistrationActivity.this, MainActivity.class));
                                        finish();

                                    }
                                });
                            }else{
                                Toast.makeText(RegistrationActivity.this, "Failed Registration", Toast.LENGTH_SHORT).show();
                            }

                        }
                    });

                }
            }
        });
        binding.goToLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(RegistrationActivity.this, LoginActivity.class));
            }
        });



    }
}