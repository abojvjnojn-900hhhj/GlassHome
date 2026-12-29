package com.glasshome.app;

import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;

import java.lang.reflect.Method;

public class EdgeService extends Service {

    private WindowManager wm;
    private View rightStrip;
    private View leftStrip;

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (rightStrip == null) {
            wm = (WindowManager) getSystemService(WINDOW_SERVICE);
            int width = getResources().getDisplayMetrics().widthPixels;
            int stripWidth = (int) (width * 0.42f);
            int stripHeight = (int) (28 * getResources().getDisplayMetrics().density);
            rightStrip = makeStrip(true);
            leftStrip = makeStrip(false);
            wm.addView(rightStrip, params(stripWidth, stripHeight, Gravity.TOP | Gravity.RIGHT));
            wm.addView(leftStrip, params(stripWidth, stripHeight, Gravity.TOP | Gravity.LEFT));
        }
        return START_STICKY;
    }

    private WindowManager.LayoutParams params(int w, int h, int gravity) {
        int type = Build.VERSION.SDK_INT >= 26
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(
                w, h, type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        p.gravity = gravity;
        p.y = 0;
        return p;
    }

    private View makeStrip(final boolean isRight) {
        View v = new View(this);
        v.setBackgroundColor(0x01000000);
        v.setOnTouchListener(new View.OnTouchListener() {
            private float startY;
            private boolean fired;

            @Override
            public boolean onTouch(View view, MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_DOWN) {
                    startY = e.getRawY();
                    fired = false;
                } else if (e.getAction() == MotionEvent.ACTION_MOVE) {
                    if (!fired && e.getRawY() - startY > 60) {
                        fired = true;
                        if (isRight) openControl();
                        else openNotifications();
                    }
                }
                return true;
            }
        });
        return v;
    }

    private void openControl() {
        Intent i = new Intent(this, ControlActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(i);
    }

    private void openNotifications() {
        try {
            Object statusBar = getSystemService("statusbar");
            Class<?> clazz = Class.forName("android.app.StatusBarManager");
            Method expand = clazz.getMethod("expandNotificationsPanel");
            expand.invoke(statusBar);
        } catch (Exception ignored) {
        }
    }

    @Override
    public void onDestroy() {
        try {
            if (rightStrip != null) wm.removeView(rightStrip);
            if (leftStrip != null) wm.removeView(leftStrip);
        } catch (Exception ignored) {
        }
        super.onDestroy();
    }
}
