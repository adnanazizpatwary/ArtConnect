package com.example.artconnect;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.artconnect.databinding.ActivitySearchBinding;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class SearchActi extends AppCompatActivity {
    private ActivitySearchBinding binding;
    private FirebaseFirestore db;
    private List<UserModel> userList;
    private UserAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding= DataBindingUtil.setContentView(this,R.layout.activity_search);
        db=FirebaseFirestore.getInstance();
        userList=new ArrayList<>();
        adapter= new UserAdapter(userList,this);
        binding.recyclerSearchResult.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerSearchResult.setAdapter(adapter);
        binding.editsearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {

            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query= s.toString();
                if(!query.isEmpty()){
                    searchUsers(query);
                }else {
                    userList.clear();
                    adapter.notifyDataSetChanged();
                }

            }
        });
    }
    private void searchUsers(String query){
        db.collection("users").orderBy("username")
                .startAt(query).endAt(query+"\uf8ff")
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if(task.isSuccessful()){
                            QuerySnapshot snapshots = task.getResult();
                            userList.clear();
                            if(snapshots !=null){
                                for (DocumentSnapshot doc : snapshots.getDocuments()){
                                    UserModel user = doc.toObject(UserModel.class);
                                    if(user !=null){
                                        user.setUserId(doc.getId());
                                        userList.add(user);
                                    }
                                }
                            }
                            adapter.notifyDataSetChanged();
                        }
                    }
                });
    }
}