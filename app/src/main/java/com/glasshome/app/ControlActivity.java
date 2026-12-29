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
    boolean torchOn = false;
    int dp(int v){ return (int)(v*getResources().getDisplayMetrics().density); }
    GradientDrawable glass(int r,int a){
        GradientDrawable g=new GradientDrawable();
        g.setColor(Color.argb(a,255,255,255)); g.setCornerRadius(dp(r));
        g.setStroke(dp(1),Color.argb(150,255,255,255)); return g;
    }
    TextView text(String s,int size,boolean bold){
        TextView t=new TextView(this); t.setText(s); t.setTextColor(Color.WHITE);
        t.setTextSize(size); if(bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t;
    }
    View tile(String label,View.OnClickListener c){
        TextView t=text(label,14,true); t.setGravity(Gravity.CENTER);
        t.setBackground(glass(22,70)); t.setPadding(dp(6),dp(22),dp(6),dp(22));
        t.setOnClickListener(c);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);
        p.setMargins(dp(5),dp(5),dp(5),dp(5)); t.setLayoutParams(p); return t;
    }
    LinearLayout row(){ return new LinearLayout(this); }
    protected void onCreate(Bundle b){
        super.onCreate(b);
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.argb(120,10,15,30));
        root.setOnClickListener(v->finish());
        LinearLayout panel=new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackground(glass(32,85));
        panel.setPadding(dp(18),dp(20),dp(18),dp(20));
        panel.setOnClickListener(v->{});
        LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(-1,-2);
        pp.setMargins(dp(14),dp(40),dp(14),0); panel.setLayoutParams(pp);
        panel.addView(text("لوحة التحكم",20,true));
        LinearLayout r1=row();
        r1.addView(tile("واي فاي",v->open(Settings.ACTION_WIFI_SETTINGS)));
        r1.addView(tile("بلوتوث",v->open(Settings.ACTION_BLUETOOTH_SETTINGS)));
        r1.addView(tile("بيانات",v->open(Settings.ACTION_DATA_ROAMING_SETTINGS)));
        r1.addView(tile("طيران",v->open(Settings.ACTION_AIRPLANE_MODE_SETTINGS)));
        panel.addView(r1);
        LinearLayout r2=row();
        r2.addView(tile("كشاف",v->torch()));
        r2.addView(tile("تدوير",v->open(Settings.ACTION_DISPLAY_SETTINGS)));
        r2.addView(tile("إعدادات",v->open(Settings.ACTION_SETTINGS)));
        r2.addView(tile("قفل",v->finish()));
        panel.addView(r2);
        panel.addView(text("السطوع",14,true));
        SeekBar bright=new SeekBar(this); bright.setMax(255);
        try{ bright.setProgress(Settings.System.getInt(
            getContentResolver(),Settings.System.SCREEN_BRIGHTNESS)); }catch(Exception e){}
        bright.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar s,int val,boolean user){
                if(!user) return;
                if(Settings.System.canWrite(ControlActivity.this)){
                    Settings.System.putInt(getContentResolver(),
                        Settings.System.SCREEN_BRIGHTNESS_MODE,
                        Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL);
                    Settings.System.putInt(getContentResolver(),
                        Settings.System.SCREEN_BRIGHTNESS,Math.max(10,val));
                } else {
                    Intent i=new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS);
                    i.setData(Uri.parse("package:"+getPackageName()));
                    startActivity(i);
                }
            }
            public void onStartTrackingTouch(SeekBar s){}
            public void onStopTrackingTouch(SeekBar s){}
        });
        panel.addView(bright);
        panel.addView(text("الصوت",14,true));
        final AudioManager audio=(AudioManager)getSystemService(AUDIO_SERVICE);
        SeekBar vol=new SeekBar(this);
        vol.setMax(audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC));
        vol.setProgress(audio.getStreamVolume(AudioManager.STREAM_MUSIC));
        vol.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar s,int val,boolean user){
                if(user) audio.setStreamVolume(AudioManager.STREAM_MUSIC,val,0);
            }
            public void onStartTrackingTouch(SeekBar s){}
            public void onStopTrackingTouch(SeekBar s){}
        });
        panel.addView(vol);
        root.addView(panel); setContentView(root);
    }
    void open(String a){ try{ startActivity(new Intent(a)); }catch(Exception e){} }
    void torch(){
        try{
            CameraManager cm=(CameraManager)getSystemService(CAMERA_SERVICE);
            torchOn=!torchOn; cm.setTorchMode(cm.getCameraIdList()[0],torchOn);
        }catch(Exception e){}
    }
}
