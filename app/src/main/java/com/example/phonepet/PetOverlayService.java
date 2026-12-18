package com.example.phonepet;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.Nullable;

import com.example.phonepet.intelligence.emotion.EmotionPresentation;
import com.example.phonepet.intelligence.emotion.EmotionState;
import com.example.phonepet.intelligence.personality.PersonalityProfile;

public class PetOverlayService extends Service {
    private static final String CHANNEL_ID = "phone_pet_channel";
    private WindowManager windowManager;
    private View petView;
    private PetState state;

    @Override
    public void onCreate() {
        super.onCreate();
        state = new PetState(this);
        startForegroundNotification();
        attachPet();
    }

    private void startForegroundNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "桌宠运行状态", NotificationManager.IMPORTANCE_LOW);
            getSystemService(NotificationManager.class).createNotificationChannel(channel);
        }
        Notification notification;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            notification = new Notification.Builder(this, CHANNEL_ID)
                    .setContentTitle("手机桌宠正在运行")
                    .setContentText("点击角色可互动")
                    .setSmallIcon(R.drawable.ic_notification).build();
        } else {
            notification = new Notification.Builder(this)
                    .setContentTitle("手机桌宠正在运行")
                    .setContentText("点击角色可互动")
                    .setSmallIcon(R.drawable.ic_notification).build();
        }
        startForeground(1, notification);
    }

    private void attachPet() {
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        petView = LayoutInflater.from(this).inflate(R.layout.overlay_pet, null);
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                        ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                        : WindowManager.LayoutParams.TYPE_PHONE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 48;
        params.y = 240;

        ImageView petImage = petView.findViewById(R.id.pet_image);
        TextView bubble = petView.findViewById(R.id.pet_bubble);
        petImage.setImageResource(R.drawable.pet_idle);
        petImage.setOnTouchListener(new PetDragTouchListener(params, petImage, bubble));
        windowManager.addView(petView, params);
    }

    private class PetDragTouchListener implements View.OnTouchListener {
        private final WindowManager.LayoutParams params;
        private final float touchSlop = 12f;
        private float startX;
        private float startY;
        private float touchX;
        private float touchY;
        private boolean dragging;
        private final ImageView petImage;
        private final TextView bubble;

        private PetDragTouchListener(WindowManager.LayoutParams params,
                                     ImageView petImage, TextView bubble) {
            this.params = params;
            this.petImage = petImage;
            this.bubble = bubble;
        }

        @Override
        public boolean onTouch(View view, MotionEvent event) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    startX = params.x;
                    startY = params.y;
                    touchX = event.getRawX();
                    touchY = event.getRawY();
                    dragging = false;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    float dx = event.getRawX() - touchX;
                    float dy = event.getRawY() - touchY;
                    if (!dragging && Math.abs(dx) + Math.abs(dy) > touchSlop) dragging = true;
                    if (dragging) {
                        params.x = (int) (startX + dx);
                        params.y = (int) (startY + dy);
                        windowManager.updateViewLayout(petView, params);
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                    if (!dragging) {
                        state.addInteraction();
                        EmotionState emotion = state.getEmotionState();
                        PersonalityProfile profile =
                                PersonalityProfile.fromId(state.getPersonality());
                        bubble.setText(EmotionPresentation.chooseLine(emotion, profile));
                        EmotionPresentation.Expression expression =
                                EmotionPresentation.chooseExpression(emotion);
                        petImage.setImageResource(expression == EmotionPresentation.Expression.HAPPY
                                ? R.drawable.pet_happy : R.drawable.pet_idle);
                        petImage.postDelayed(() -> {
                            if (petImage.isAttachedToWindow()) {
                                petImage.setImageResource(R.drawable.pet_idle);
                            }
                            state.decayEmotion();
                        }, 1800);
                    }
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    return true;
                default:
                    return true;
            }
        }
    }

    @Override
    public void onDestroy() {
        if (petView != null && windowManager != null) {
            windowManager.removeView(petView);
            petView = null;
        }
        super.onDestroy();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
