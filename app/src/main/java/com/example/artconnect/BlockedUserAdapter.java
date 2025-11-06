package com.example.artconnect;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.artconnect.databinding.ItemBlockedUsersBinding;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class BlockedUserAdapter extends RecyclerView.Adapter<BlockedUserAdapter.ViewHolder> {
    private List<UserModel>userList;
    private Context context;
    private FirebaseFirestore db= FirebaseFirestore.getInstance();
    private String currentUserId= FirebaseAuth.getInstance().getCurrentUser().getUid();

    public BlockedUserAdapter(List<UserModel> userList, Context context) {
        this.userList = userList;
        this.context = context;
    }

    @NonNull
    @Override
    public BlockedUserAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemBlockedUsersBinding binding = DataBindingUtil.inflate(LayoutInflater.from(context),R.layout.item_blocked_users,parent,false);

        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull BlockedUserAdapter.ViewHolder holder, int position) {
        UserModel user= userList.get(position);
        holder.binding.textUsername.setText(user.getUsername());
        Glide.with(context).load(user.getProfileImage()).placeholder(R.drawable.ic_person)
                .into(holder.binding.imageProfile);
        holder.binding.btnUnblock.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                db.collection("blocks").document(currentUserId)
                        .collection("blockedUsers")
                        .document(user.getUserId()).delete()
                        .addOnSuccessListener(new OnSuccessListener<Void>() {
                            @Override
                            public void onSuccess(Void unused) {
                                Toast.makeText(context, "Unblocked", Toast.LENGTH_SHORT).show();
                                userList.remove(position);
                                notifyItemRemoved(position);
                            }
                        }).addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {
                                Toast.makeText(context, "Failed to Unblocked", Toast.LENGTH_SHORT).show();
                            }
                        });
            }
        });

    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ItemBlockedUsersBinding binding;
        public ViewHolder(ItemBlockedUsersBinding binding) {
            super(binding.getRoot());
            this.binding=binding;
        }
    }
}
