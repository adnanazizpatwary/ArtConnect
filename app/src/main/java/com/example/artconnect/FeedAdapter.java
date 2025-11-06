package com.example.artconnect;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.artconnect.databinding.ItemFeedBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class FeedAdapter extends RecyclerView.Adapter<FeedAdapter.ViewHolder> {
    public List<PostModel> postList;
    private final Set<String> postIdsSet = new HashSet<>();
    private String currentUserId;
    private FirebaseFirestore db;


    public FeedAdapter(List<PostModel> postList) {

        this.postList = postList;
        currentUserId = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid()
                : null;
        db=FirebaseFirestore.getInstance();

    }


    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemFeedBinding binding= DataBindingUtil.inflate(
                LayoutInflater.from(parent.getContext()),
                R.layout.item_feed,
                parent,
                false
        );
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull FeedAdapter.ViewHolder holder, @SuppressLint("RecyclerView") int position) {
        PostModel post=postList.get(position);


        holder.binding.setPost(post);

        holder.binding.textUsername.setText(
                post.getUsername() != null ? post.getUsername() : "Unknown User"
        );

        if(post.getImageUrl() != null && !post.getImageUrl().isEmpty()) {
            holder.binding.imagePost.setVisibility(View.VISIBLE);
            Glide.with(holder.itemView.getContext())
                    .load(post.getImageUrl())
                    .placeholder(R.drawable.ic_image_placeholder)
                    .into(holder.binding.imagePost);
        }else{
            holder.binding.imagePost.setVisibility(View.GONE);
        }
        if (post.getUserProfileUrl() != null && !post.getUserProfileUrl().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(post.getUserProfileUrl())
                    .placeholder(R.drawable.ic_person)
                    .error(R.drawable.ic_person)
                    .into(holder.binding.imageUserProfile);
        } else {
            holder.binding.imageUserProfile.setImageResource(R.drawable.ic_person);
        }
        if (post.getTimestamp() > 0) {
            Date date = new Date(post.getTimestamp());
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault());
            holder.binding.textTimestamp.setText(sdf.format(date));
        } else {
            holder.binding.textTimestamp.setText("");
        }
        int likeCount = post.getLikes() !=null ? post.getLikes().size():0;
        holder.binding.textLikeCount.setText(String.valueOf(likeCount));

        holder.binding.btnLike.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
                if(post.getLikes()==null){
                    post.setLikes(new ArrayList<>());


                }
                if(post.getLikes().contains(currentUserId)){
                    post.getLikes().remove(currentUserId);
                }else{
                    post.getLikes().add(currentUserId);
                    if(!post.getUserId().equals(currentUserId)){
                        NotificationUtils.addNotification(post.getUserId(), post.getPostId(), "like");
                    }
                }
                db.collection("posts").document(post.getPostId()).update("Likes",post.getLikes());
                notifyItemChanged(position);
            }
        });
        holder.binding.btnComment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent=new Intent(holder.itemView.getContext(), Comment.class);
                intent.putExtra("postId",post.getPostId());
                holder.itemView.getContext().startActivity(intent);
            }
        });
        holder.itemView.setOnClickListener(v -> {
            Intent intent= new Intent(holder.itemView.getContext(), PostDetails.class);
            intent.putExtra("postId",post.getPostId());
            holder.itemView.getContext().startActivity(intent);
        });
        holder.binding.imageUserProfile.setOnClickListener(v -> {
            Intent intent = new Intent(holder.itemView.getContext(), Profile.class);
            intent.putExtra("userId",post.getUserId());
            holder.itemView.getContext().startActivity(intent);
        });


    }

    @Override
    public int getItemCount() {
        return postList.size();
    }
    public static class ViewHolder extends RecyclerView.ViewHolder{
        ItemFeedBinding binding;



        public ViewHolder(ItemFeedBinding binding) {
            super(binding.getRoot());
            this.binding=binding;

        }
    }
}