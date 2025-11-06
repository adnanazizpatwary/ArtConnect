package com.example.artconnect;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class NotificationUtils {
    public static void addNotification(String receiverId,String postId,String type){
        FirebaseFirestore db= FirebaseFirestore.getInstance();
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) return;
        String notifId = db.collection("notifications").document(receiverId).collection("userNotifications")
                .document().getId();


        db.collection("users").document(currentUser.getUid())
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) {
                        String username = snapshot.getString("username");
                        String profileUrl = snapshot.getString("profileImage");

                        Map<String, Object> notifData = new HashMap<>();
                        notifData.put("notificationId", notifId);
                        notifData.put("userId", currentUser.getUid());
                        notifData.put("userProfileUrl", profileUrl);
                        notifData.put("username", username);
                        notifData.put("type", type);
                        notifData.put("postId", postId);
                        notifData.put("timestamp", System.currentTimeMillis());

                        db.collection("notifications")
                                .document(receiverId)
                                .collection("userNotifications")
                                .document(notifId)
                                .set(notifData);
                    }
                });

    }
}
