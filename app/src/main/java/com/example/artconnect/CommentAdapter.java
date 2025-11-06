package com.example.artconnect;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.artconnect.databinding.ItemCommentBinding;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CommentAdapter extends RecyclerView.Adapter<CommentAdapter.ViewHolder> {
    private List<CommentModel> commentList;
    public CommentAdapter(List<CommentModel>commentList){
        this.commentList=commentList;
    }
    @NonNull
    @Override
    public CommentAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCommentBinding binding = DataBindingUtil.inflate(LayoutInflater.from(parent.getContext()),
                R.layout.item_comment,parent,false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CommentAdapter.ViewHolder holder, int position) {
        CommentModel comment= commentList.get(position);
        holder.binding.setComment(comment);
        holder.binding.textCommentUsername.setText(comment.getUsername() !=null ? comment.getUsername():"Unknown User");
        holder.binding.textCommentContent.setText(comment.getComment());
        if(comment.getUserProfileUrl() !=null && !comment.getUserProfileUrl().isEmpty()){
            Glide.with(holder.itemView.getContext()).load(comment.getUserProfileUrl())
                    .placeholder(R.drawable.ic_person).error(R.drawable.ic_person)
                    .into(holder.binding.commentUserProfile);
        }else{
            holder.binding.commentUserProfile.setImageResource(R.drawable.ic_person);

        }
        if(comment.getTimestamp()>0){
            Date date =new Date(comment.getTimestamp());
            SimpleDateFormat sdf= new SimpleDateFormat("dd MMM yyyy,HH:mm", Locale.getDefault());
            holder.binding.textCommentTimestamp.setText(sdf.format(date));
        }else{
            holder.binding.textCommentTimestamp.setText("");
        }

    }

    @Override
    public int getItemCount() {
        return 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ItemCommentBinding binding;
        public ViewHolder(ItemCommentBinding binding) {
            super(binding.getRoot());
            this.binding=binding;
        }
    }
}
