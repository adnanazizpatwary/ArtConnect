package com.example.artconnect;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.artconnect.databinding.ActivityMainBinding;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private FeedAdapter adapter;
    private List<PostModel> postList;
    private FirebaseFirestore db;
    private ListenerRegistration allPostsListener;
    private final Map<String, PostModel> mergedMap = new HashMap<>();
    private List<ListenerRegistration>batchListeners= new ArrayList<>();


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        EdgeToEdge.enable(this);
        binding= DataBindingUtil.setContentView(this,R.layout.activity_main);
        setSupportActionBar(binding.toolbar);
        getSupportActionBar().setTitle("ArtConnect");

        db=FirebaseFirestore.getInstance();
        postList = new ArrayList<>();
        adapter=new FeedAdapter(postList);

        binding.recyclerViewPosts.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewPosts.setAdapter(adapter);

        binding.swipeRefresh.setOnRefreshListener(this::loadFollowedUsersPostsRealtime);


        binding.fabAddPost.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivity.this, "Create new Post", Toast.LENGTH_SHORT).show();
                Intent intent=new Intent(MainActivity.this, CreatePost.class);
                startActivity(intent);
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(binding.recyclerViewPosts, new OnApplyWindowInsetsListener() {
            @NonNull
            @Override
            public WindowInsetsCompat onApplyWindowInsets(@NonNull View v, @NonNull WindowInsetsCompat insets) {
                Insets systeminsest=insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(
                        v.getPaddingLeft(),
                        systeminsest.top,
                        v.getPaddingRight(),
                        systeminsest.bottom
                );
                return WindowInsetsCompat.CONSUMED;
            }
        });
        loadFollowedUsersPostsRealtime();

    }
    private void loadAllPostsRealtime() {
        binding.swipeRefresh.setRefreshing(true);
        clearAllListeners();


        for (ListenerRegistration l : batchListeners) l.remove();
        batchListeners.clear();

        if (allPostsListener != null) allPostsListener.remove();

        allPostsListener = db.collection("posts")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                        binding.swipeRefresh.setRefreshing(false);
                        if (error != null) return;

                        postList.clear();
                        if (value != null && !value.isEmpty()) {
                            for (com.google.firebase.firestore.DocumentSnapshot doc : value.getDocuments()) {
                                PostModel post = doc.toObject(PostModel.class);
                                if (post != null) {
                                    post.setPostId(doc.getId());
                                    postList.add(post);
                                }
                            }
                            adapter.notifyDataSetChanged();
                        }
                    }
                });
    }

    private void loadFollowedUsersPostsRealtime() {
        binding.swipeRefresh.setRefreshing(true);
        clearAllListeners();
        mergedMap.clear();

        final String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        final List<String> followingIds = new ArrayList<>();

        // Remove previous batch listeners
        for (ListenerRegistration l : batchListeners) l.remove();
        batchListeners.clear();

        if (allPostsListener != null) {
            allPostsListener.remove();
            allPostsListener = null;
        }

        db.collection("following").document(currentUserId)
                .collection("userFollowing")
                .get()
                .addOnSuccessListener(new com.google.android.gms.tasks.OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        for (com.google.firebase.firestore.DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                            followingIds.add(doc.getId());
                        }
                        followingIds.add(currentUserId);

                        postList.clear();

                        int batchSize = 10;
                        for (int i = 0; i < followingIds.size(); i += batchSize) {
                            int end = Math.min(i + batchSize, followingIds.size());
                            List<String> batch = followingIds.subList(i, end);


                            ListenerRegistration listener = db.collection("posts")
                                    .whereIn("userId", batch)
                                    .orderBy("timestamp", Query.Direction.DESCENDING)
                                    .addSnapshotListener(new EventListener<QuerySnapshot>() {
                                        @Override
                                        public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                                            binding.swipeRefresh.setRefreshing(false);
                                            if (error != null) return;


                                            if (value != null && !value.isEmpty()) {
                                                for (com.google.firebase.firestore.DocumentSnapshot doc : value.getDocuments()) {
                                                    PostModel post = doc.toObject(PostModel.class);
                                                    if (post != null)
                                                    {
                                                        post.setPostId(doc.getId());
                                                        mergedMap.put(doc.getId(), post);
                                                    }

                                                }

                                            }
                                            postList.clear();
                                            postList.addAll(mergedMap.values());
                                            Collections.sort(postList, (a, b) -> Long.compare(b.getTimestamp(), a.getTimestamp()));
                                            adapter.notifyDataSetChanged();
                                        }


                                    });

                            batchListeners.add(listener);
                        }
                    }
                }).addOnFailureListener(new com.google.android.gms.tasks.OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        binding.swipeRefresh.setRefreshing(false);
                        Toast.makeText(MainActivity.this, "Failed to load following list", Toast.LENGTH_SHORT).show();
                    }
                });
    }
    private void clearAllListeners() {
        for (ListenerRegistration l : batchListeners) l.remove();
        batchListeners.clear();

        if (allPostsListener != null) {
            allPostsListener.remove();
            allPostsListener = null;
        }
    }



    @Override
    protected void onDestroy() {
        super.onDestroy();

        clearAllListeners();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.hometoolbar,menu);
        MenuItem friendItem = menu.findItem(R.id.action_friend_requests);
        View actionView = friendItem.getActionView();
        if(actionView==null){
            actionView=getLayoutInflater().inflate(R.layout.menu_badge_layout,null);
            friendItem.setActionView(actionView);
        }
        TextView badgeCount=actionView.findViewById(R.id.badge_count);
        loadPendingFriendCount(badgeCount);
        actionView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onOptionsItemSelected(friendItem);
            }
        });

        MenuItem notifItem = menu.findItem(R.id.action_notifications);
        View notifView = getLayoutInflater().inflate(R.layout.menu_badge_layout, null);
        notifItem.setActionView(notifView);
        TextView notifBadge = notifView.findViewById(R.id.badge_count);
        notifView.findViewById(R.id.icon).setBackgroundResource(R.drawable.ic_notifications);
        loadUnreadNotificationsCount(notifBadge);
        notifView.setOnClickListener(v -> onOptionsItemSelected(notifItem));
        return true;

    }
    @SuppressLint("NonConstantResourceId")
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item){
        int id= item.getItemId();
        if(id==R.id.action_notifications) {
            Intent intent = new Intent(MainActivity.this, NotificationAct.class);
            startActivity(intent);
            return true;
        } else if (id==R.id.action_friend_requests) {
            startActivity(new Intent(MainActivity.this, PedningFriendRequest.class));
            Toast.makeText(this, "Friend Request Clicked", Toast.LENGTH_SHORT).show();
            return true;

        }else if(id==R.id.action_profile){
            Toast.makeText(this, "profile Clicked", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(MainActivity.this, Profile.class);
            startActivity(intent);
            return true;
        } else if (id==R.id.action_search) {
            Intent intent = new Intent(MainActivity.this, SearchActi.class);
            startActivity(intent);

            Toast.makeText(this, "Search Clicked", Toast.LENGTH_SHORT).show();

            return true;
        } else if (id==R.id.action_refresh) {
            loadAllPostsRealtime();
            Toast.makeText(this, "Feed Refresh Clicked", Toast.LENGTH_SHORT).show();
            return true;

        } else if (id==R.id.action_settings) {
            Intent intent = new Intent(this,Setting.class);
            startActivity(intent);
            Toast.makeText(this, "Action Setting Clicked", Toast.LENGTH_SHORT).show();
            return true;

        } else if (id==R.id.action_blocklist) {
            Toast.makeText(this, "Blocked Clicked Clicked", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, BlockedUser.class);
            startActivity(intent);
            return true;

        } else if (id==R.id.action_privacy) {
            Intent intent = new Intent(this, AccountPrivacy.class);
            startActivity(intent);
            Toast.makeText(this, "Account Privacy ClICKED", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id==R.id.logOut) {
            Toast.makeText(this, "Logout clicked", Toast.LENGTH_SHORT).show();
            FirebaseAuth.getInstance().signOut();
            Intent intent=new Intent(this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();

            return true;

        } else{
            return super.onOptionsItemSelected(item);
        }
    }
    private void loadPendingFriendCount(TextView badgeCount){
        String currentUserId= FirebaseAuth.getInstance().getCurrentUser().getUid();
        FirebaseFirestore db= FirebaseFirestore.getInstance();

        db.collection("friendRequests")
                .whereEqualTo("receiverId",currentUserId).whereEqualTo("status","pending")
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                        if(error !=null || value==null)
                            return;
                        int count=value.size();
                        if(count>0)
                        {
                            badgeCount.setVisibility(View.VISIBLE);
                            badgeCount.setText(String.valueOf(count));
                        }else{
                            badgeCount.setVisibility(View.GONE);
                        }
                    }
                });
    }
    private void loadUnreadNotificationsCount(TextView badgeCount) {
        String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        db.collection("notifications")
                .document(currentUserId)
                .collection("userNotifications")
                .whereEqualTo("read", false)
                .addSnapshotListener((value, error) -> {
                    if (error != null || value == null) return;

                    int count = value.size();
                    if (count > 0) {
                        badgeCount.setVisibility(View.VISIBLE);
                        badgeCount.setText(String.valueOf(count));
                    } else {
                        badgeCount.setVisibility(View.GONE);
                    }
                });
    }

}