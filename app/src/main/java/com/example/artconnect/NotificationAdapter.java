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
import com.example.artconnect.databinding.ItemNotificationBinding;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.ViewHolder> {

    private List<NotificationModel>notificationList;
    private Context context;


    public NotificationAdapter(Context context,List<NotificationModel> notificationList) {

        this.notificationList = notificationList;
        this.context=context;

    }

    @NonNull
    @Override
    public NotificationAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemNotificationBinding binding = DataBindingUtil.inflate(LayoutInflater.from(parent.getContext()),R.layout.item_notification,parent,false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull NotificationAdapter.ViewHolder holder, int position) {
        NotificationModel notification= notificationList.get(position);
        holder.binding.setNotification(notification);
        if(notification.getTimestamp()>0){
            Date date=new Date(notification.getTimestamp());
            SimpleDateFormat sdf= new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault());
            holder.binding.textTimestamp.setText(sdf.format(date));
        }else{
            holder.binding.textTimestamp.setText("");
        }
        if(notification.getUserProfileUrl() !=null && !notification.getUserProfileUrl().isEmpty()){
            Glide.with(holder.itemView.getContext()).load(notification.getUserProfileUrl())
                    .placeholder(R.drawable.ic_person)
                    .error(R.drawable.ic_person)
                    .into(holder.binding.imageUser);
        }else {
            holder.binding.imageUser.setImageResource(R.drawable.ic_person);
        }
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if("like".equals(notification.getType())||"comment".equals(notification.getType())){
                    if(notification.getPostId() !=null){
                        Intent intent =new Intent(context, PostDetails.class);
                        intent.putExtra("postId",notification.getPostId());
                        context.startActivity(intent);
                    }
                } else if ("friend_request".equals(notification.getType())) {
                    if(notification.getUserId()!=null){
                        Intent intent = new Intent(context, Profile.class);
                        context.startActivity(intent);
                    }
                }

            }
        });

    }

    @Override
    public int getItemCount() {
        return notificationList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ItemNotificationBinding binding;
        public ViewHolder(@NonNull ItemNotificationBinding binding) {
            super(binding.getRoot());
            this.binding=binding;

        }
    }
}
