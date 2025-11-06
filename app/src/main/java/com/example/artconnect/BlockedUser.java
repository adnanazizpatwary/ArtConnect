package com.example.artconnect;

import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.artconnect.databinding.ActivityBlockedUserBinding;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class BlockedUser extends AppCompatActivity {
    private ActivityBlockedUserBinding binding;
    private FirebaseFirestore db;
    private String currentUserId;
    private BlockedUserAdapter adapter;
    private List<UserModel> blockedList=new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding= DataBindingUtil.setContentView(this,R.layout.activity_blocked_user);
        db= FirebaseFirestore.getInstance();
        currentUserId= FirebaseAuth.getInstance().getCurrentUser().getUid();

        binding.recyclerBlocked.setLayoutManager(new LinearLayoutManager(this));;
        adapter=new BlockedUserAdapter(blockedList,this);
        binding.recyclerBlocked.setAdapter(adapter);
        loadBlockedUser();
    }
    private void loadBlockedUser(){
        db.collection("blocks").document(currentUserId)
                .collection("blockedUsers").get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        blockedList.clear();
                        for(DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()){
                            String blockedId=doc.getId();
                            db.collection("users").document(blockedId).get()
                                    .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                                        @Override
                                        public void onSuccess(DocumentSnapshot documentSnapshot) {
                                            if(documentSnapshot.exists()){
                                                UserModel user=new UserModel(
                                                        documentSnapshot.getString("userId"),
                                                        documentSnapshot.getString("username"),
                                                        documentSnapshot.getString("profileImage")
                                                );
                                                blockedList.add(user);
                                                adapter.notifyDataSetChanged();
                                            }
                                        }
                                    });
                        }
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(BlockedUser.this, "Failed to load Blocked User", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}