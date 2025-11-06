package com.example.artconnect;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.artconnect.databinding.ItemFriendrequestBinding;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class FriendRequestAdapter extends RecyclerView.Adapter<FriendRequestAdapter.ViewHolder> {
    private Context context;
    private List<UserModel> requestList;
    private FirebaseFirestore db;
    private FirebaseAuth auth;

    public FriendRequestAdapter(Context context, List<UserModel> requestList) {
        this.context = context;
        this.requestList = requestList;
        db=FirebaseFirestore.getInstance();
        auth=FirebaseAuth.getInstance();
    }

    @NonNull
    @Override
    public FriendRequestAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemFriendrequestBinding binding = DataBindingUtil.inflate(LayoutInflater.from(context),
                R.layout.item_friendrequest,parent,false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull FriendRequestAdapter.ViewHolder holder, @SuppressLint("RecyclerView") int position) {
        UserModel user = requestList.get(position);
        holder.binding.setUser(user);
        if(user.getProfileImage()!=null && !user.getProfileImage().isEmpty()){
            Glide.with(context).load(user.getProfileImage()).placeholder(R.drawable.ic_person).into(holder.binding.imageProfile);

        }else{
            holder.binding.imageProfile.setImageResource(R.drawable.ic_person);
        }
        holder.binding.btnAccept.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                acceptRequest(user,position);
            }
        });
        holder.binding.btnDecline.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                declineRequest(user,position);
            }
        });

    }

    @Override
    public int getItemCount() {
        return requestList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder{
        ItemFriendrequestBinding binding;
        public ViewHolder(ItemFriendrequestBinding binding) {
            super(binding.getRoot());
            this.binding=binding;
        }
    }
    private void acceptRequest(UserModel user, int position){
        String currentUserId= auth.getCurrentUser().getUid();
        db.collection("friends").document(currentUserId)
                .collection("userFriends").document(user.getUserId())
                .set(user).addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        db.collection("friendRequests").document(currentUserId)
                                .collection("received").document(user.getUserId()).delete();
                        requestList.remove(position);
                        notifyItemRemoved(position);
                        Toast.makeText(context, "Friend request accepted", Toast.LENGTH_SHORT).show();
                    }
                });
    }
    private void declineRequest(UserModel user, int position){
        String currentUserId= auth.getCurrentUser().getUid();
        db.collection("friendRequests").document(currentUserId)
                .collection("received").document(user.getUserId()).delete()
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        requestList.remove(position);
                        notifyItemRemoved(position);
                        Toast.makeText(context, "Request Decline", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
