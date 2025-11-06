package com.example.artconnect;

import android.os.Bundle;
import android.widget.CompoundButton;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.databinding.DataBindingUtil;

import com.example.artconnect.databinding.ActivityAccountPrivacyBinding;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class AccountPrivacy extends AppCompatActivity {
    private ActivityAccountPrivacyBinding binding;
    private FirebaseFirestore db;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding= DataBindingUtil.setContentView(this,R.layout.activity_account_privacy);
        db=FirebaseFirestore.getInstance();
        currentUserId= FirebaseAuth.getInstance().getCurrentUser().getUid();
        loadPrivacySetting();
        binding.switchPrivateAccount.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(@NonNull CompoundButton buttonView, boolean isChecked) {
                updatePrivacySetting(isChecked);
            }
        });

    }
    private void loadPrivacySetting(){
        db.collection("users").document(currentUserId).get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
            @Override
            public void onSuccess(DocumentSnapshot documentSnapshot) {
                if(documentSnapshot.exists()){
                    Boolean isprivate = documentSnapshot.getBoolean("isPrivate");
                    binding.switchPrivateAccount.setChecked(isprivate !=null && isprivate);
                }
            }
        });
    }
    private void updatePrivacySetting(boolean isprivate){
        Map<String,Object> data= new HashMap<>();
        data.put("isPrivate",isprivate);
        db.collection("users").document(currentUserId).update(data).addOnSuccessListener(new OnSuccessListener<Void>() {
            @Override
            public void onSuccess(Void unused) {
                Toast.makeText(AccountPrivacy.this, "Privacy Updated", Toast.LENGTH_SHORT).show();
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Toast.makeText(AccountPrivacy.this, "Failed to Update", Toast.LENGTH_SHORT).show();

            }
        });
    }
}