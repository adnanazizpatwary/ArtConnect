package com.example.artconnect;

import android.annotation.SuppressLint;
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
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.bumptech.glide.Glide;
import com.example.artconnect.databinding.ActivityProfileBinding;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class Profile extends AppCompatActivity {
    private FirebaseAuth auth;
    private ActivityProfileBinding binding;
    private FirebaseFirestore db;
    private FirebaseUser currentUser;
    private List<PostModel> postList;
    private FeedAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding= DataBindingUtil.setContentView(this,R.layout.activity_profile);
        auth=FirebaseAuth.getInstance();
        db=FirebaseFirestore.getInstance();
        currentUser=auth.getCurrentUser();

        postList=new ArrayList<>();
        adapter=new FeedAdapter(postList);

        binding.recyclerViewUserPosts.setLayoutManager(new GridLayoutManager(this,3));
        binding.recyclerViewUserPosts.setAdapter(adapter);
        binding.swipeRefresh.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                loadAllData();
            }
        });
        binding.buttonEditProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent= new Intent(Profile.this, EditProfile.class);
                startActivity(intent);
            }
        });
        binding.buttonViewFriends.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent= new Intent(Profile.this, FriendList.class);
                startActivity(intent);
            }
        });
        if(currentUser==null){
            Toast.makeText(this, "Not Logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        loadAllData();



    }
    private void loadAllData(){
        binding.swipeRefresh.setRefreshing(true);
        binding.progressPosts.setVisibility(View.VISIBLE);
        loadUserData();
        loadUserPosts();

    }
    private void loadUserData(){
        String uid=auth.getCurrentUser().getUid();
        db.collection("users").document(uid).get().
                addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                    @Override
                    public void onSuccess(DocumentSnapshot documentSnapshot) {
                        if(documentSnapshot.exists()){
                            String username=documentSnapshot.getString("username");
                            String bio= documentSnapshot.getString("bio");
                            String profileImage= documentSnapshot.getString("profileImage");
                            Long postCount= documentSnapshot.getLong("postCount");
                            Long followers=documentSnapshot.getLong("followers");
                            Long following= documentSnapshot.getLong("following");
                            String coverPhoto= documentSnapshot.getString("coverPhoto");
                            if(username != null){
                                binding.textUsername.setText(username);
                            }
                            if(bio != null){
                                binding.textBio.setText(bio);
                            }
                            if(postCount != null){
                                binding.textPostCount.setText("Posts: "+postList.size());
                            }else{
                                binding.textPostCount.setText("Posts: 0");
                            }
                            if(followers != null){
                                binding.textFollowers.setText("Followers: "+followers);
                            }else{
                                binding.textFollowers.setText("Followers: 0");
                            }
                            if(following != null){
                                binding.textFollowing.setText("Following: "+following);
                            }else{
                                binding.textFollowing.setText("Following: 0");
                            }


                            if(profileImage != null && !profileImage.isEmpty()){
                                Glide.with(Profile.this).load(profileImage).placeholder(R.drawable.ic_person).error(R.drawable.ic_person).into(binding.imageProfile);
                            }else{
                                binding.imageProfile.setImageResource(R.drawable.ic_person);
                            }
                            if(coverPhoto !=null && !coverPhoto.isEmpty()){
                                Glide.with(Profile.this).load(coverPhoto).placeholder(R.drawable.ic_cover_placeholder).error(R.drawable.ic_cover_placeholder).into(binding.imageCoverPhoto);

                            }else{
                                binding.imageCoverPhoto.setImageResource(R.drawable.ic_cover_placeholder);
                            }
                        }else{
                            binding.textUsername.setText("No Name");
                            binding.textBio.setText("");
                            binding.textPostCount.setText("Posts: 0");
                            binding.textFollowers.setText("Followers: 0");
                            binding.textFollowing.setText("Following: 0");
                            binding.imageProfile.setImageResource(R.drawable.ic_person);

                        }
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        binding.swipeRefresh.setRefreshing(false);
                        Toast.makeText(Profile.this, "failed to load profile", Toast.LENGTH_SHORT).show();

                    }
                });

    }
    private void loadUserPosts(){
        db.collection("posts").whereEqualTo("userId",currentUser.getUid()).orderBy("timestamp", Query.Direction.DESCENDING).get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @SuppressLint("NotifyDataSetChanged")
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        binding.progressPosts.setVisibility(View.GONE);
                        postList.clear();
                        for(DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()){
                            PostModel post =doc.toObject(PostModel.class);
                            if(post !=null){
                                postList.add(post);
                            }
                        }
                        adapter.notifyDataSetChanged();
                        if(postList.isEmpty()){
                            binding.textEmptyPosts.setVisibility(View.VISIBLE);
                        }else{
                            binding.textEmptyPosts.setVisibility(View.GONE);
                        }
                        binding.textPostCount.setText("Posts: "+ postList.size());
                        binding.swipeRefresh.setRefreshing(false);
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        binding.progressPosts.setVisibility(View.GONE);
                        binding.swipeRefresh.setRefreshing(false);
                        Toast.makeText(Profile.this, "Failed to load "+e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAllData();
    }
}