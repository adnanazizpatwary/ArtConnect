package com.example.artconnect;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.artconnect.databinding.ActivitySettingBinding;

import java.util.ArrayList;
import java.util.List;

public class Setting extends AppCompatActivity {
    private ActivitySettingBinding binding;
    private SettingsAdapter adapter;
    private List<String> settingList;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding= DataBindingUtil.setContentView(this,R.layout.activity_setting);
        binding.recyclerSettings.setLayoutManager(new LinearLayoutManager(this));
        settingList=new ArrayList<>();
        settingList.add("Edit Profile");
        settingList.add("Change Password");
        settingList.add("App Theme");
        settingList.add("Notifications");
        settingList.add("Privacy");


        adapter=new SettingsAdapter(settingList,this);
        binding.recyclerSettings.setAdapter(adapter);
    }
}