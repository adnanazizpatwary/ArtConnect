package com.example.artconnect;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.artconnect.databinding.ItemFriendBinding;

import java.util.List;

public class FriendListAdapter extends RecyclerView.Adapter<FriendListAdapter.ViewHolder> {
    private List<UserModel>friendList;
    private Context context;

    public FriendListAdapter(List<UserModel> friendList, Context context) {
        this.friendList = friendList;
        this.context = context;
    }

    @NonNull
    @Override
    public FriendListAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemFriendBinding binding= DataBindingUtil.inflate(LayoutInflater.from(context),R.layout.item_friend,parent,false);

        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull FriendListAdapter.ViewHolder holder, int position) {
        UserModel user= friendList.get(position);
        if(!user.getUsername().isEmpty()){
            holder.binding.textUsername.setText(user.getUsername());
        }

        if (user.getProfileImage() != null && !user.getProfileImage().isEmpty()){
            Glide.with(context).load(user.getProfileImage()).placeholder(R.drawable.ic_person).into(holder.binding.imageProfile);
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent =new Intent(context, UserProfile.class);
                intent.putExtra("userId",user.getUserId());
                context.startActivity(intent);
            }
        });

    }

    @Override
    public int getItemCount() {
        return friendList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder{
        ItemFriendBinding binding;
        public ViewHolder(ItemFriendBinding binding) {
            super(binding.getRoot());
            this.binding=binding;
        }
    }
}
