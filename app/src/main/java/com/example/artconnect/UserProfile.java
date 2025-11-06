package com.example.artconnect;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.bumptech.glide.Glide;
import com.example.artconnect.databinding.ActivityUserProfileBinding;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.Transaction;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UserProfile extends AppCompatActivity {
    private ActivityUserProfileBinding binding;
    private FirebaseFirestore db;
    private String currentUserId;
    private String profileUserId;
    private List<PostModel> userPosts;
    private FeedAdapter feedAdapter;
    private ListenerRegistration postListener;
    private ListenerRegistration followStatusListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        binding= DataBindingUtil.setContentView(this,R.layout.activity_user_profile);
        db=FirebaseFirestore.getInstance();
        profileUserId=getIntent().getStringExtra("userId");
        currentUserId= FirebaseAuth.getInstance().getCurrentUser().getUid();

        userPosts=new ArrayList<>();
        feedAdapter= new FeedAdapter(userPosts);
        binding.recyclerViewUserArtWorks.setLayoutManager(new GridLayoutManager(this,3));
        binding.recyclerViewUserArtWorks.setAdapter(feedAdapter);
        loadUserProfile();
        loadUserPosts();
        listenFollowStatus();
        checkIfYouAreBlocked();


        binding.buttonBlockUser.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                blockUser();
            }
        });



        binding.buttonAddfriend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleFriendButtonClick();
            }
        });
        binding.buttonFollow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleFollowButton();
            }
        });
        binding.swipeRefreshUserProfile.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                loadUserProfile();
                binding.swipeRefreshUserProfile.setRefreshing(false);
            }
        });
    }
    private void checkIfYouAreBlocked() {
        db.collection("blocks").document(profileUserId)
                .collection("blockedUsers")
                .document(currentUserId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        Toast.makeText(this, "You are blocked by this user", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                });
    }

    private void blockUser(){
        String currentUserId= FirebaseAuth.getInstance().getCurrentUser().getUid();
        String viewedUserId=profileUserId;
        Map<String,Object>blockData=new HashMap<>();
        blockData.put("userId",viewedUserId);
        blockData.put("timestamp",FieldValue.serverTimestamp());
        
        db.collection("blocks").document(currentUserId).collection("blockedUsers").document(viewedUserId)
                .set(blockData).addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        binding.buttonBlockUser.setText("Blocked");
                        binding.buttonBlockUser.setEnabled(false);
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(UserProfile.this, "Failed to block", Toast.LENGTH_SHORT).show();
                    }
                });
    }
    private void checkIfBlocked() {
        String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        db.collection("blocks")
                .document(currentUserId)
                .collection("blockedUsers")
                .document(profileUserId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        binding.buttonBlockUser.setText("Blocked");
                        binding.buttonBlockUser.setEnabled(false);
                    }
                });
    }

    private void loadUserProfile(){
        db.collection("users").document(profileUserId).get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
            @Override
            public void onSuccess(DocumentSnapshot documentSnapshot) {
                if(documentSnapshot.exists()){
                    String username=documentSnapshot.getString("username");
                    String bio= documentSnapshot.getString("bio");
                    String profileUrl=documentSnapshot.getString("profileImage");
                    String coverUrl=documentSnapshot.getString("coverPhoto");

                    binding.textUserUsername.setText(username !=null ? username : "User Name");
                    binding.textUserBio.setText(bio !=null ? bio : "");

                    if (profileUrl == null || profileUrl.isEmpty()) {
                        profileUrl = "https://firebasestorage.googleapis.com/v0/b/your-default-profile.png";
                    }
                    if (coverUrl == null || coverUrl.isEmpty()) {
                        coverUrl = "https://firebasestorage.googleapis.com/v0/b/your-default-cover.png";
                    }


                    Glide.with(UserProfile.this).load(profileUrl).placeholder(R.drawable.ic_person).error(R.drawable.ic_person).into(binding.imageUserProfile);
                    Glide.with(UserProfile.this).load(coverUrl).placeholder(R.drawable.ic_cover_placeholder).error(R.drawable.ic_cover_placeholder).into(binding.imageUserCover);


                    checkFriendStatus();
                    loadFollowersCount();
                    loadFollowingCount();
                    checkIfBlocked();
                }

            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Toast.makeText(UserProfile.this, "Failed to Load", Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void loadUserPosts(){
        binding.progressUserPost.setVisibility(View.VISIBLE);
        postListener = db.collection("posts")
                .whereEqualTo("userId", profileUserId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                        binding.progressUserPost.setVisibility(View.GONE);
                        if (error != null) {
                            Toast.makeText(UserProfile.this, "Failed to load posts", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        userPosts.clear();
                        if (value != null && !value.isEmpty()) {
                            for (DocumentSnapshot doc : value.getDocuments()) {
                                PostModel post = doc.toObject(PostModel.class);
                                userPosts.add(post);
                            }
                            feedAdapter.notifyDataSetChanged();
                            binding.textEmptyUserPosts.setVisibility(View.GONE);
                            binding.textUserPostCount.setText("Posts: " + userPosts.size());
                        } else {
                            binding.textEmptyUserPosts.setVisibility(View.VISIBLE);
                            binding.textUserPostCount.setText("Posts: 0");
                        }
                    }
                });
    }
    private void checkFriendStatus(){
        db.collection("friends").document(currentUserId).collection("friendList").document(profileUserId)
                .get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                    @Override
                    public void onSuccess(DocumentSnapshot documentSnapshot) {
                        if(documentSnapshot.exists()){
                            binding.buttonAddfriend.setText("Friend");;
                            binding.buttonAddfriend.setEnabled(false);
                        }else{
                            db.collection("friendRequests").document(currentUserId)
                                    .collection("receivedRequests").document(profileUserId)
                                    .get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                                        @Override
                                        public void onSuccess(DocumentSnapshot documentSnapshot) {
                                            if(documentSnapshot.exists()){
                                                binding.layoutAcceptDecline.setVisibility(View.VISIBLE);
                                                binding.buttonAddfriend.setVisibility(View.GONE);
                                                setupAcceptDeclineButtons();
                                            }else{
                                                db.collection("friendRequests").document(profileUserId).collection("receivedRequests").document(currentUserId).get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                                                    @Override
                                                    public void onSuccess(DocumentSnapshot documentSnapshot) {
                                                        if(documentSnapshot.exists()){
                                                            binding.buttonAddfriend.setText("Pending");
                                                            binding.buttonAddfriend.setEnabled(false);
                                                        }else{
                                                            binding.buttonAddfriend.setText("Add Friend");
                                                            binding.buttonAddfriend.setEnabled(true);
                                                            binding.layoutAcceptDecline.setVisibility(View.GONE);

                                                        }
                                                    }
                                                });

                                            }
                                        }
                                    });
                        }
                    }
                });
    }
    private void setupAcceptDeclineButtons(){
        binding.btnAccept.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                acceptFriendRequest();
            }
        });
        binding.btnDecline.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                declineFriendRequest();
            }
        });
    }
    private void acceptFriendRequest(){
        Map<String,Object> friendData= new HashMap<>();
        friendData.put("timestamp",FieldValue.serverTimestamp());
        db.collection("friends").document(currentUserId).collection("friendList").document(profileUserId).set(friendData);
        db.collection("friends").document(profileUserId).collection("friendList").document(currentUserId).set(friendData);
        db.collection("friendRequests").document(currentUserId).collection("receivedRequests").document(profileUserId).delete();
        Toast.makeText(this, "Friend Request Accepted", Toast.LENGTH_SHORT).show();
        binding.layoutAcceptDecline.setVisibility(View.GONE);
        binding.buttonAddfriend.setText("Friend");
        binding.buttonAddfriend.setEnabled(false);
        NotificationUtils.addNotification(currentUserId,null,"friend_request");

    }
    private void declineFriendRequest(){
        db.collection("friendRequests").document(currentUserId).collection("receivedRequests").document(profileUserId).delete();
        Toast.makeText(this, "Friend Request Declined", Toast.LENGTH_SHORT).show();
        binding.layoutAcceptDecline.setVisibility(View.GONE);
        binding.buttonAddfriend.setText("Add Friend");
        binding.buttonAddfriend.setVisibility(View.VISIBLE);
        binding.buttonAddfriend.setEnabled(true);

    }
    private void handleFriendButtonClick(){
        Map<String,Object> requestData= new HashMap<>();
        requestData.put("fromUserId",currentUserId);
        requestData.put("timestamp", FieldValue.serverTimestamp());
        db.collection("friendRequests").document(profileUserId).collection("receivedRequests")
                .document(currentUserId).set(requestData).addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        Toast.makeText(UserProfile.this, "Friend Request Sent", Toast.LENGTH_SHORT).show();
                        binding.buttonAddfriend.setText("Pending");
                        binding.buttonAddfriend.setEnabled(false);
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(UserProfile.this, "Failed to send request", Toast.LENGTH_SHORT).show();
                    }
                });
    }
    private void listenFollowStatus() {
        followStatusListener = db.collection("followers").document(profileUserId)
                .collection("userFollowers").document(currentUserId)
                .addSnapshotListener((snapshot, error) -> {
                    if (snapshot != null && snapshot.exists()) {
                        binding.buttonFollow.setText("Following");
                    } else {
                        binding.buttonFollow.setText("Follow");
                    }
                });
    }

    private void handleFollowButton(){
        String buttonText =binding.buttonFollow.getText().toString();
        final DocumentReference followerRef= db.collection("followers").document(profileUserId)
                .collection("userFollowers").document(currentUserId);
        final DocumentReference followingRef=db.collection("following").document(currentUserId).collection("userFollowing")
                .document(profileUserId);
        final DocumentReference profileUserRef= db.collection("users").document(profileUserId);
        db.runTransaction(new Transaction.Function<Object>() {
            @Nullable
            @Override
            public Object apply(@NonNull Transaction transaction) throws FirebaseFirestoreException {
                DocumentSnapshot profileSnapshot=transaction.get(profileUserRef);
                long followersCount=profileSnapshot.contains("followers")? profileSnapshot.getLong("followers"):0;
                if(buttonText.equals("Follow")){
                    transaction.set(followerRef, Map.of("timestamp", FieldValue.serverTimestamp()));
                    transaction.set(followingRef, Map.of("timestamp", FieldValue.serverTimestamp()));
                    transaction.update(profileUserRef, "followers", followersCount + 1);
                }else {
                    transaction.delete(followerRef);
                    transaction.delete(followingRef);
                    transaction.update(profileUserRef, "followers", followersCount - 1);
                }
                return null;
            }
        }).addOnSuccessListener(new OnSuccessListener<Object>() {
            @Override
            public void onSuccess(Object o) {
                loadFollowersCount();
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Toast.makeText(UserProfile.this, "Failed", Toast.LENGTH_SHORT).show();
            }
        });

    }
    private void loadFollowersCount(){
        db.collection("users").document(profileUserId).get()
                .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                    @Override
                    public void onSuccess(DocumentSnapshot documentSnapshot) {
                        long followers = documentSnapshot.contains("followers")? documentSnapshot.getLong("followers"):0;
                        binding.textUserFollowers.setText("Followers: "+ followers);
                    }
                });
    }



    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (postListener != null) postListener.remove();
        if (followStatusListener != null) followStatusListener.remove();
    }

    private void loadFollowingCount(){
        db.collection("following").document(profileUserId)
                .collection("userFollowing").get()
                .addOnSuccessListener(querySnapshot ->
                        binding.textUserFollowing.setText("Following: " + querySnapshot.size())
                );
    }

}