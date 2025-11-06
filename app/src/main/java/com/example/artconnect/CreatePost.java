package com.example.artconnect;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;

import com.bumptech.glide.Glide;
import com.example.artconnect.databinding.ActivityCreatePostBinding;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;


import java.util.UUID;

public class CreatePost extends AppCompatActivity {
    private static final int PICK_IMAGE_REQUEST = 101;
    private ActivityCreatePostBinding binding;
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private Uri imageuri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_create_post);
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        binding.btnPickImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickImage();

            }
        });
        binding.btnUploadPost.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                uploadPost();
            }
        });
    }
    public void pickImage(){
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if(requestCode==PICK_IMAGE_REQUEST && resultCode==RESULT_OK && data != null && data.getData() !=null){
            imageuri=data.getData();
            Glide.with(this).load(imageuri).into(binding.imagePostPreview);
            binding.imagePostPreview.setVisibility(View.VISIBLE);

        }
    }
    private void uploadPost(){
        final  String title=binding.editTitle.getText().toString().trim();
        final String description=binding.editDescription.getText().toString().trim();
        if(TextUtils.isEmpty(title)|| TextUtils.isEmpty(description)){
            Toast.makeText(this, "Title or description cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }
        final String userId= auth.getCurrentUser() !=null ? auth.getUid() : "Anonymous";
        db.collection("users").document(userId).get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
            @Override
            public void onSuccess(DocumentSnapshot documentSnapshot) {
                String username="Anonymous";
                String userProfileUrl=null;
                if(documentSnapshot.exists()){
                    username=documentSnapshot.getString("username")!=null ? documentSnapshot.getString("username") : "Anonymous";
                    userProfileUrl=documentSnapshot.getString("profileImage");

                }
                if(imageuri !=null){
                    uploadImageThenSavePost(title,description,userId,username,userProfileUrl);
                }else {
                    savePostToFirestore(title,description,null,userId,username,userProfileUrl);
                }
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Toast.makeText(CreatePost.this, "Failed fetch UserInfo", Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void uploadImageThenSavePost(final String title,final String description,final String userId,final String username,final String userProfileUrl){
        String fileName= UUID.randomUUID().toString();
        StorageReference storageReference= FirebaseStorage.getInstance().getReference("posts/"+fileName);
        storageReference.putFile(imageuri).addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
            @Override
            public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                storageReference.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                    @Override
                    public void onSuccess(Uri uri) {
                        savePostToFirestore(title,description,uri.toString(),userId,username,userProfileUrl);
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(CreatePost.this, "Failed to get image Url", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Toast.makeText(CreatePost.this, "Image Upload Failed", Toast.LENGTH_SHORT).show();
            }
        });
    }
    public void savePostToFirestore(String title, String description, String imageUrl, String userId,String username,String userProfileUrl){
        long timestamp= System.currentTimeMillis();
        String postId=db.collection("posts").document().getId();
        PostModel post=new PostModel(postId,title, description, imageUrl, userId, username, userProfileUrl, timestamp);
        db.collection("posts").document(postId).set(post).addOnSuccessListener(new OnSuccessListener<Void>() {
            @Override
            public void onSuccess(Void unused) {
                Toast.makeText(CreatePost.this, "Post Uploaded", Toast.LENGTH_SHORT).show();
                finish();
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Toast.makeText(CreatePost.this, "Failed to upload post", Toast.LENGTH_SHORT).show();
            }
        });

    }
}