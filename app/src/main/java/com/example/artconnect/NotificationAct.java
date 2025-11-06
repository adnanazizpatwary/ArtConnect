package com.example.artconnect;

import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.artconnect.databinding.ActivityNotificationBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class NotificationAct extends AppCompatActivity {

    private ActivityNotificationBinding binding;
    private NotificationAdapter adapter;
    private List<NotificationModel>notificationList;
    private FirebaseFirestore db;
    private ListenerRegistration notifListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding= DataBindingUtil.setContentView(this,R.layout.activity_notification);
        setSupportActionBar(binding.toolbar);
        getSupportActionBar().setTitle("Notifications");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        db=FirebaseFirestore.getInstance();
        notificationList=new ArrayList<>();
        adapter=new NotificationAdapter(this,notificationList);
        binding.recyclerNotifications.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerNotifications.setAdapter(adapter);

        loadNotificationsRealtime();
    }
    private void loadNotificationsRealtime(){
        binding.swipeRefresh.setRefreshing(true);
        String currentUserId= FirebaseAuth.getInstance().getCurrentUser().getUid();
        if(notifListener !=null){
            notifListener.remove();
        }
        notifListener= db.collection("notifications").document(currentUserId).collection("userNotifications").orderBy("timestamp", Query.Direction.DESCENDING).addSnapshotListener(new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                binding.swipeRefresh.setRefreshing(false);
                if(error !=null){
                    Toast.makeText(NotificationAct.this, "Failed to load notifications", Toast.LENGTH_SHORT).show();
                    return;
                }
                notificationList.clear();
                if(value !=null && !value.isEmpty()){
                    for(DocumentSnapshot doc: value.getDocuments()){
                        NotificationModel notif= doc.toObject(NotificationModel.class);
                        if(notif!=null){
                            notif.setNotificationId(doc.getId());
                            notificationList.add(notif);
                        }
                    }
                    adapter.notifyDataSetChanged();
                }
            }
        });

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if(notifListener!=null){
            notifListener.remove();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}