package com.example.phonepet;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button startPet = findViewById(R.id.start_pet);
        Button stopPet = findViewById(R.id.stop_pet);
        TextView status = findViewById(R.id.permission_status);

        startPet.setOnClickListener(v -> {
            if (Settings.canDrawOverlays(this)) {
                startForegroundService(new Intent(this, PetOverlayService.class));
                status.setText("桌宠已启动：回到桌面查看悬浮角色。");
            } else {
                Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName()));
                startActivity(intent);
                status.setText("请先授权悬浮窗权限，再回到这里启动。");
            }
        });

        stopPet.setOnClickListener(v -> {
            stopService(new Intent(this, PetOverlayService.class));
            status.setText("桌宠已隐藏。");
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        TextView status = findViewById(R.id.permission_status);
        if (status == null) return;
        if (Settings.canDrawOverlays(this)) {
            status.setText("悬浮窗权限已授权，可以启动桌宠。");
        } else {
            status.setText("尚未授权悬浮窗权限。");
        }
    }
}
