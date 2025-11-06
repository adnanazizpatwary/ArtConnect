package com.example.artconnect;

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;

import com.bumptech.glide.Glide;
import com.example.artconnect.databinding.ActivityEditProfileBinding;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

public class EditProfile extends AppCompatActivity {
    public static final int PICK_PROFILE_IMAGE =1;
    public static final int PICK_COVER_IMAGE =2;
    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private Uri profileUri,coverUri;
    private String currentProfileUrl,currentCoverUrl;
    private ProgressDialog progressDialog;
    private StorageReference storageReference;
    private ActivityEditProfileBinding binding;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding= DataBindingUtil.setContentView(this,R.layout.activity_edit_profile);
        auth = FirebaseAuth.getInstance();
        db=FirebaseFirestore.getInstance();
        storageReference= FirebaseStorage.getInstance().getReference();
        progressDialog=new ProgressDialog(this);
        progressDialog.setCancelable(false);
        loadUserData();
        binding.editCoverPhoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickImage(PICK_COVER_IMAGE);
            }
        });
        binding.btnchangePhoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickImage(PICK_PROFILE_IMAGE);

            }
        });
        binding.btnSaveProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveProfile();

            }
        });


    }
    private void loadUserData(){
        String uid= auth.getCurrentUser().getUid();



        db.collection("users").document(uid).get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
            @Override
            public void onSuccess(DocumentSnapshot documentSnapshot) {
                if(documentSnapshot !=null){
                    String username= (String)((com.google.firebase.firestore.DocumentSnapshot) documentSnapshot).get("username");
                    String bio= (String)((com.google.firebase.firestore.DocumentSnapshot) documentSnapshot).get("bio");
                    String profileImage= (String)((com.google.firebase.firestore.DocumentSnapshot) documentSnapshot).get("profileImage");
                    String coverPhoto= (String)((com.google.firebase.firestore.DocumentSnapshot) documentSnapshot).get("coverPhoto");
                    if(username !=null){
                        binding.editUserName.setText(username);
                    }
                    if(bio !=null){
                        binding.editbio.setText(bio);
                    }

                    if(profileImage !=null){
                        Glide.with(EditProfile.this).load(profileImage).into(binding.imageProfileEdit);
                        currentProfileUrl = profileImage;
                    }
                    if(coverPhoto !=null){
                        Glide.with(EditProfile.this).load(coverPhoto).into(binding.editCoverPhoto);
                        currentCoverUrl = coverPhoto;
                    }
                }
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Toast.makeText(EditProfile.this, "Failed to Load", Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void pickImage(int code){
        Intent intent= new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent,code);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if(resultCode == RESULT_OK && data !=null && data.getData() !=null){
            Uri selecturi= data.getData();
            if(requestCode==PICK_PROFILE_IMAGE){
                profileUri = selecturi;
                Glide.with(this).load(profileUri).into(binding.imageProfileEdit);
            } else if (requestCode ==PICK_COVER_IMAGE) {
                coverUri=selecturi;
                Glide.with(this).load(coverUri).into(binding.editCoverPhoto);

            }


        }
    }
    private void saveProfile(){
        progressDialog.setMessage("Saving....");
        progressDialog.show();
        String uid= auth.getCurrentUser().getUid();
        final String username=binding.editUserName.getText().toString().trim();
        final String bio= binding.editbio.getText().toString().trim();
        if(profileUri !=null){
            StorageReference profileRef= storageReference.child("profileImages/"+uid+".jpg");
            profileRef.putFile(profileUri).addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
                @Override
                public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                    profileRef.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                        @Override
                        public void onSuccess(Uri uri) {
                            final String profileUrl=uri.toString();
                            if(coverUri !=null){
                                StorageReference coverRef = storageReference.child("coverPhotos/"+uid+".jpg");
                                coverRef.putFile(coverUri).addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
                                    @Override
                                    public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                                        coverRef.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                                            @Override
                                            public void onSuccess(Uri uri) {
                                                String coverUrl= uri.toString();
                                                updateFirestoreProfile(uid,username,bio,profileUrl,coverUrl);
                                            }
                                        }).addOnFailureListener(new OnFailureListener() {
                                            @Override
                                            public void onFailure(@NonNull Exception e) {
                                                updateFirestoreProfile(uid,username,bio,profileUrl,null);
                                            }
                                        });
                                    }
                                }).addOnFailureListener(new OnFailureListener() {
                                    @Override
                                    public void onFailure(@NonNull Exception e) {
                                        updateFirestoreProfile(uid,username,bio,profileUrl,null);
                                    }
                                });
                            }else{
                                updateFirestoreProfile(uid, username, bio, profileUrl,null);
                            }

                        }
                    }).addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            if(coverUri !=null){
                                StorageReference coverRef= storageReference.child("coverPhotos/"+uid+".jpg");
                                coverRef.putFile(coverUri).addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
                                    @Override
                                    public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                                        coverRef.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                                            @Override
                                            public void onSuccess(Uri uri) {
                                                String coverUrl= uri.toString();
                                                updateFirestoreProfile(uid,username,bio,null,coverUrl);
                                            }
                                        }).addOnFailureListener(new OnFailureListener() {
                                            @Override
                                            public void onFailure(@NonNull Exception e) {
                                                updateFirestoreProfile(uid,username,bio,null,null);
                                            }
                                        });
                                    }
                                }).addOnFailureListener(new OnFailureListener() {
                                    @Override
                                    public void onFailure(@NonNull Exception e) {
                                        updateFirestoreProfile(uid,username,bio,null,null);
                                    }
                                });
                            }else {
                                updateFirestoreProfile(uid,username,bio,null,null);
                            }

                        }
                    });
                }
            }).addOnFailureListener(new OnFailureListener() {
                @Override
                public void onFailure(@NonNull Exception e) {
                    Toast.makeText(EditProfile.this, "Profile upload Failed", Toast.LENGTH_SHORT).show();
                }
            });
        }else if(coverUri!=null) {
            StorageReference coverRef=storageReference.child("coverPhotos/"+uid+".jpg");
            coverRef.putFile(coverUri).addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
                @Override
                public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                    coverRef.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                        @Override
                        public void onSuccess(Uri uri) {
                            String coverUrl= uri.toString();
                            updateFirestoreProfile(uid,username,bio,null,coverUrl);
                        }
                    }).addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            updateFirestoreProfile(uid,username,bio,null,null);
                        }
                    });
                }
            }).addOnFailureListener(new OnFailureListener() {
                @Override
                public void onFailure(@NonNull Exception e) {
                    Toast.makeText(EditProfile.this, "Cover Photo Upload Failed", Toast.LENGTH_SHORT).show();
                }
            });
        }else{
            updateFirestoreProfile(uid,username,bio,null,null);
        }

    }
    private void updateFirestoreProfile(String uid,String username,String bio,String profileUrl,String coverUrl){
        if (profileUrl == null) profileUrl = currentProfileUrl;
        if (coverUrl == null) coverUrl = currentCoverUrl;

        UserProfile userProfile = new UserProfile(username,bio,profileUrl,coverUrl);

        db.collection("users").document(uid)
                .set(userProfile, SetOptions.merge())
                .addOnSuccessListener(new OnSuccessListener<Void>() {
            @Override
            public void onSuccess(Void unused) {
                progressDialog.dismiss();
                Toast.makeText(EditProfile.this, "Profile Updated", Toast.LENGTH_SHORT).show();
                finish();
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Toast.makeText(EditProfile.this, "Erroro "+e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

    }
    public static class UserProfile{
        public String username,bio,profileImage,coverPhoto;

        public UserProfile() {
        }

        public UserProfile(String username, String bio, String profileImage,String coverPhoto) {
            this.username = username;
            this.bio = bio;
            this.profileImage = profileImage;
            this.coverPhoto=coverPhoto;
        }
    }
}