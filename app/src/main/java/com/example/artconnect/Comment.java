package com.example.artconnect;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.artconnect.databinding.ActivityCommentBinding;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Comment extends AppCompatActivity {
    ActivityCommentBinding binding;
    private CommentAdapter adapter;
    private List<CommentModel> commentList;
    private String postId;
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private String postOwnerId;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding =ActivityCommentBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db= FirebaseFirestore.getInstance();
        auth=FirebaseAuth.getInstance();
        currentUserId= FirebaseAuth.getInstance().getCurrentUser().getUid();
        postId= getIntent().getStringExtra("postId");
        commentList=new ArrayList<>();
        adapter=new CommentAdapter(commentList);

        binding.recyclerComments.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerComments.setAdapter(adapter);

        if(postId !=null){
            fetchPostOwnerAndLoadComments();
        }
        else{
            Toast.makeText(this, "Invalid Post", Toast.LENGTH_SHORT).show();
            finish();
        }
        binding.btnSendComment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addComment();
            }
        });

    }
    private void fetchPostOwnerAndLoadComments() {
        db.collection("posts").document(postId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        postOwnerId = documentSnapshot.getString("userId");
                        loadComments();
                    } else {
                        Toast.makeText(Comment.this, "Post not found", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                }).addOnFailureListener(e -> {
                    Toast.makeText(Comment.this, "Failed to fetch post info", Toast.LENGTH_SHORT).show();
                    finish();
                });
    }
    private void loadComments(){
        db.collection("posts").document(postId)
                .collection("comments").orderBy("timestamp", Query.Direction.DESCENDING).get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        commentList.clear();
                        for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()){
                            CommentModel comment= doc.toObject(CommentModel.class);
                            if(comment !=null){
                                comment.setCommentId(doc.getId());
                                commentList.add(comment);
                            }
                        }
                        adapter.notifyDataSetChanged();
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(Comment.this, "Failed to load comments", Toast.LENGTH_SHORT).show();
                    }
                });
    }
    private void addComment(){
        String commentText=binding.editComment.getText().toString().trim();
        if(TextUtils.isEmpty(commentText)){
            Toast.makeText(this, "Comment cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }
        String userId= auth.getCurrentUser() !=null? auth.getUid(): "Anonymous";
        db.collection("users").document(userId).get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
            @Override
            public void onSuccess(DocumentSnapshot documentSnapshot) {
                final String username;
                final String userProfileUrl;
                if(documentSnapshot.exists()){
                    username = documentSnapshot.getString("username") != null ? documentSnapshot.getString("username") : "Anonymous";
                    userProfileUrl = documentSnapshot.getString("profileImage");
                }else{
                    username="Anonymous";
                    userProfileUrl=null;
                }
                long timestamp = System.currentTimeMillis();
                String commentId = UUID.randomUUID().toString();
                CommentModel comment = new CommentModel(commentId,postId, userId, username, userProfileUrl,commentText, timestamp);
                db.collection("posts").document(postId)
                        .collection("comments")
                        .document(commentId)
                        .set(comment).addOnSuccessListener(new OnSuccessListener<Void>() {
                            @Override
                            public void onSuccess(Void unused) {
                                binding.editComment.setText("");
                                commentList.add(comment);
                                adapter.notifyItemInserted(commentList.size() - 1);
                                binding.recyclerComments.scrollToPosition(commentList.size() - 1);
                                if (!userId.equals(postOwnerId)) {
                                    NotificationUtils.addNotification(postOwnerId, postId, username + "comment");
                                }
                            }
                        }).addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {
                                Toast.makeText(Comment.this, "Failed to add comment", Toast.LENGTH_SHORT).show();
                            }
                        });
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Toast.makeText(Comment.this, "Failed fetch user Info", Toast.LENGTH_SHORT).show();
            }
        });
    }
}