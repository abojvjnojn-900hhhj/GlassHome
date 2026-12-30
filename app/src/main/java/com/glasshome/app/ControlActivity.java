package com.glasshome.app;
import android.app.Activity;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.hardware.camera2.CameraManager;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.*;
import android.widget.*;

public class ControlActivity extends Activity {
    boolean torchOn=false;
    int dp(int v){return (int)(v*getResources().getDisplayMetrics().density);}
    GradientDrawable glass(int r,int a){
        GradientDrawable g=new GradientDrawable();
        g.setColor(Color.argb(a,255,255,255));g.setCornerRadius(dp(r));
        g.setStroke(dp(1),Color.argb(120,255,255,255));return g;
    }
    TextView text(String s,int size,boolean bold){
        TextView t=new TextView(this);t.setText(s);t.setTextColor(Color.WHITE);
        t.setTextSize(size);t.setGravity(Gravity.CENTER);
        if(bold)t.setTypeface(Typeface.DEFAULT_BOLD);return t;
    }
    View pill(String label,View.OnClickListener c){
        TextView t=text(label,16,true);t.setBackground(glass(40,65));
        t.setOnClickListener(c);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(76),1);
        p.setMargins(dp(6),dp(6),dp(6),dp(6));t.setLayoutParams(p);return t;
    }
    View circle(String icon,String label,View.OnClickListener c){
        LinearLayout box=new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);box.setGravity(Gravity.CENTER_HORIZONTAL);
        TextView t=text(icon,26,false);t.setBackground(glass(40,70));
        t.setOnClickListener(c);
        box.addView(t,new LinearLayout.LayoutParams(dp(74),dp(74)));
        box.addView(text(label,11,false));
        box.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));return box;
    }
    LinearLayout row(){return new LinearLayout(this);}
    void open(String a){try{startActivity(new Intent(a));}catch(Exception e){}}
    void torch(){
        try{CameraManager cm=(CameraManager)getSystemService(CAMERA_SERVICE);
        torchOn=!torchOn;cm.setTorchMode(cm.getCameraIdList()[0],torchOn);}catch(Exception e){}
    }
    void media(int code){
        AudioManager am=(AudioManager)getSystemService(AUDIO_SERVICE);
        am.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN,code));
        am.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_UP,code));
    }
    View capsule(final String icon,final boolean bright){
        final TextView t=text(icon,24,false);
        t.setBackground(glass(40,80));t.setGravity(Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);
        t.setPadding(0,0,0,dp(18));
        final AudioManager am=(AudioManager)getSystemService(AUDIO_SERVICE);
        t.setOnTouchListener((v,e)->{
            float ratio=1f-(e.getY()/v.getHeight());
            ratio=Math.max(0f,Math.min(1f,ratio));
            if(bright){
                if(Settings.System.canWrite(this)){
                    Settings.System.putInt(getContentResolver(),
                    Settings.System.SCREEN_BRIGHTNESS_MODE,
                    Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL);
                    Settings.System.putInt(getContentResolver(),
                    Settings.System.SCREEN_BRIGHTNESS,(int)(10+ratio*245));
                }else{
                    Intent i=new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS);
                    i.setData(Uri.parse("package:"+getPackageName()));startActivity(i);
                }
            }else{
                int max=am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
                am.setStreamVolume(AudioManager.STREAM_MUSIC,(int)(ratio*max),0);
            }
            return true;
        });
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(72),dp(190));
        p.setMargins(dp(6),dp(6),dp(6),dp(6));t.setLayoutParams(p);return t;
    }
    View music(){
        LinearLayout card=new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);card.setGravity(Gravity.CENTER);
        card.setBackground(glass(32,65));card.setPadding(dp(10),dp(10),dp(10),dp(10));
        card.addView(text("♪",34,true));
        card.addView(text("الموسيقى",15,true));
        LinearLayout btns=row();btns.setGravity(Gravity.CENTER);
        TextView prev=text("⏮",26,false);prev.setPadding(dp(14),dp(8),dp(14),dp(8));
        prev.setOnClickListener(v->media(KeyEvent.KEYCODE_MEDIA_PREVIOUS));
        TextView play=text("▶",30,false);play.setPadding(dp(14),dp(8),dp(14),dp(8));
        play.setOnClickListener(v->media(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE));
        TextView next=text("⏭",26,false);next.setPadding(dp(14),dp(8),dp(14),dp(8));
        next.setOnClickListener(v->media(KeyEvent.KEYCODE_MEDIA_NEXT));
        btns.addView(prev);btns.addView(play);btns.addView(next);
        card.addView(btns);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(190),1);
        p.setMargins(dp(6),dp(6),dp(6),dp(6));card.setLayoutParams(p);return card;
    }
    protected void onCreate(Bundle b){
        super.onCreate(b);
        ScrollView scroll=new ScrollView(this);
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.argb(150,15,20,70));
        root.setPadding(dp(14),dp(44),dp(14),dp(30));
        root.setOnClickListener(v->finish());
        LinearLayout top=row();
        top.addView(circle("⚙","",v->open(Settings.ACTION_SETTINGS)));
        top.addView(circle("⏻","",v->finish()));
        top.addView(new View(this),new LinearLayout.LayoutParams(0,1,2));
        top.addView(circle("✎","",v->{}));
        root.addView(top);
        LinearLayout r1=row();
        r1.addView(pill("Wi-Fi  📶",v->open(Settings.ACTION_WIFI_SETTINGS)));
        r1.addView(pill("بيانات  📊",v->open(Settings.ACTION_DATA_ROAMING_SETTINGS)));
        root.addView(r1);
        LinearLayout r2=row();
        r2.addView(pill("بلوتوث  ᛒ",v->open(Settings.ACTION_BLUETOOTH_SETTINGS)));
        r2.addView(pill("المصباح  🔦",v->torch()));
        root.addView(r2);
        LinearLayout mid=row();
        mid.addView(capsule("☀",true));
        mid.addView(music());
        mid.addView(capsule("🔊",false));
        root.addView(mid);
        LinearLayout r3=row();
        r3.addView(circle("🔋","توفير الطاقة",v->open(Settings.ACTION_BATTERY_SAVER_SETTINGS)));
        r3.addView(circle("✈","وضع الطائرة",v->open(Settings.ACTION_AIRPLANE_MODE_SETTINGS)));
        r3.addView(circle("📡","نقطة اتصال",v->open(Settings.ACTION_WIRELESS_SETTINGS)));
        r3.addView(circle("👁","حماية البصر",v->open(Settings.ACTION_DISPLAY_SETTINGS)));
        root.addView(r3);
        LinearLayout r4=row();
        r4.addView(circle("📷","لقطة شاشة",v->finish()));
        r4.addView(circle("🔔","الصوت",v->open(Settings.ACTION_SOUND_SETTINGS)));
        r4.addView(circle("🦻","أدوات السمع",v->open(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        r4.addView(circle("⏺","مسجل الشاشة",v->finish()));
        root.addView(r4);
        root.addView(text("⌄",28,false));
        scroll.addView(root);setContentView(scroll);
    }
}
