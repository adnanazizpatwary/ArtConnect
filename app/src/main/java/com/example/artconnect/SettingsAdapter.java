package com.example.artconnect;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.example.artconnect.databinding.ItemSettingBinding;

import java.util.List;

public class SettingsAdapter extends RecyclerView.Adapter<SettingsAdapter.ViewHolder> {
    private List<String>list;
    private Context context;
    public SettingsAdapter(List<String>list,Context context){
        this.list=list;
        this.context=context;
    }

    @NonNull
    @Override
    public SettingsAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemSettingBinding binding = DataBindingUtil.inflate(LayoutInflater.from(context),R.layout.item_setting,parent,false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull SettingsAdapter.ViewHolder holder, int position) {
        String setting = list.get(position);
        holder.binding.textSetting.setText(setting);
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(setting.equals("Notifications")){
                    Intent intent = new Intent(context, NotificationAct.class);
                    context.startActivity(intent);

                } else if (setting.equals("Edit Profile")) {
                    Intent intent = new Intent(context, EditProfile.class);
                    context.startActivity(intent);

                } else if (setting.equals("Change Password")) {
                    Intent intent= new Intent(context, ChangePassword.class);
                    context.startActivity(intent);

                } else if (setting.equals("App Theme")) {

                } else if (setting.equals("Privacy")) {
                    Intent intent= new Intent(context, AccountPrivacy.class);
                    context.startActivity(intent);

                }
                Toast.makeText(context, "Clicked", Toast.LENGTH_SHORT).show();
            }
        });

    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ItemSettingBinding binding;
        public ViewHolder(ItemSettingBinding binding) {
            super(binding.getRoot());
            this.binding=binding;
        }
    }
}
