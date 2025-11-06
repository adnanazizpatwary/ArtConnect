package com.example.artconnect;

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
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.artconnect.databinding.ActivityFriendListBinding;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class FriendList extends AppCompatActivity {
    private ActivityFriendListBinding binding;
    private List<UserModel> friendList;
    private FriendListAdapter adapter;
    private FirebaseFirestore db;
    private String currentUserId;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding= DataBindingUtil.setContentView(this,R.layout.activity_friend_list);
        currentUserId= FirebaseAuth.getInstance().getCurrentUser().getUid();
        db= FirebaseFirestore.getInstance();
        friendList=new ArrayList<>();
        adapter=new FriendListAdapter(friendList,this);
        binding.recyclerViewFriends.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewFriends.setAdapter(adapter);
        loadFriends();
    }
    private void loadFriends(){
        binding.progressBar.setVisibility(View.VISIBLE);

        db.collection("friends").document(currentUserId)
                .collection("friendList").get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        friendList.clear();
                        if(queryDocumentSnapshots.isEmpty()){
                            binding.progressBar.setVisibility(View.GONE);
                            Toast.makeText(FriendList.this, "No friends yet", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        for(DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()){
                            String friendId= doc.getId();
                            db.collection("blocks").document(currentUserId).collection("blockedUsers")
                                    .document(friendId)
                                    .get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                                        @Override
                                        public void onSuccess(DocumentSnapshot documentSnapshot) {
                                            if(!documentSnapshot.exists()){
                                                db.collection("blocks").document(friendId)
                                                        .collection("blockedUsers").document(currentUserId)
                                                        .get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                                                            @Override
                                                            public void onSuccess(DocumentSnapshot documentSnapshot) {
                                                                if(!documentSnapshot.exists()){
                                                                    db.collection("users").document(friendId).get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                                                                        @Override
                                                                        public void onSuccess(DocumentSnapshot documentSnapshot) {
                                                                            UserModel user= documentSnapshot.toObject(UserModel.class);
                                                                            if(user!=null){
                                                                                friendList.add(user);
                                                                                adapter.notifyDataSetChanged();
                                                                            }
                                                                            binding.progressBar.setVisibility(View.GONE);
                                                                        }
                                                                    });
                                                                }
                                                            }
                                                        });
                                            }
                                        }
                                    });
                        }
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        binding.progressBar.setVisibility(View.GONE);
                        Toast.makeText(FriendList.this, "Failed to friends", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}