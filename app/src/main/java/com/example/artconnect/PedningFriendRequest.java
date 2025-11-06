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

import com.example.artconnect.databinding.ActivityPedningFriendRequestBinding;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class PedningFriendRequest extends AppCompatActivity {
    private ActivityPedningFriendRequestBinding binding;
    private List<UserModel> pendingList;
    private FirebaseFirestore db;
    private FriendRequestAdapter adapter;
    private FirebaseAuth auth;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this,R.layout.activity_pedning_friend_request);



        db= FirebaseFirestore.getInstance();
        auth=FirebaseAuth.getInstance();
        pendingList= new ArrayList<>();
        binding.recyclerPendingRequests.setLayoutManager(new LinearLayoutManager(this));
        adapter=new FriendRequestAdapter(this, pendingList);
        binding.recyclerPendingRequests.setAdapter(adapter);

        loadPendingRequests();





    }
    private void loadPendingRequests(){
        String currentUserId=auth.getCurrentUser().getUid();
        binding.progressBar.setVisibility(View.VISIBLE);

        db.collection("friendRequests").document(currentUserId)
                .collection("received").get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        binding.progressBar.setVisibility(View.GONE);
                        pendingList.clear();
                        for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()){
                            UserModel user = doc.toObject(UserModel.class);
                            if(user !=null){
                                pendingList.add(user);
                            }

                        }
                        if(pendingList.isEmpty()){
                            binding.textNoRequests.setVisibility(View.VISIBLE);
                        }else{
                            binding.textNoRequests.setVisibility(View.GONE);
                        }
                        adapter.notifyDataSetChanged();
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        binding.progressBar.setVisibility(View.GONE);
                        Toast.makeText(PedningFriendRequest.this, "Failed to load requests", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}