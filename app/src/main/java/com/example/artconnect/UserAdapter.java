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
import com.example.artconnect.databinding.ItemSearchUserBinding;

import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.ViewHolder> {
    private List<UserModel>list;
    private Context context;
    public UserAdapter(List<UserModel>list,Context context){
        this.list=list;
        this.context=context;
    }
    @NonNull
    @Override
    public UserAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemSearchUserBinding binding= DataBindingUtil.inflate(LayoutInflater.from(context),R.layout.item_search_user,parent,false);

        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull UserAdapter.ViewHolder holder, int position) {
        UserModel user =list.get(position);
        holder.binding.textUsername.setText(user.getUsername());
        if(user.getProfileImage() !=null && !user.getProfileImage().isEmpty())
        {
            Glide.with(context).load(user.getProfileImage()).into(holder.binding.imageProfile);

        }else{
            holder.binding.imageProfile.setImageResource(R.drawable.ic_person);
        }
        holder.binding.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent= new Intent(context, UserProfile.class);
                intent.putExtra("profileUserId",user.getUserId());
                context.startActivity(intent);
            }
        });

    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder{
        ItemSearchUserBinding binding;
        public ViewHolder(ItemSearchUserBinding binding) {
            super(binding.getRoot());
            this.binding=binding;
        }
    }
}
