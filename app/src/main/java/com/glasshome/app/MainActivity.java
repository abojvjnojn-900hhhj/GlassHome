package com.glasshome.app;
import android.app.Activity;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.os.*;
import android.provider.*;
import android.view.*;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    static class AppItem { String label, pkg; Drawable icon; }
    List<AppItem> apps = new ArrayList<>();
    TextView clock, date, battery;
    Handler handler = new Handler();
    int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density); }
    GradientDrawable glass(int r, int a) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(Color.argb(a,255,255,255)); g.setCornerRadius(dp(r));
        g.setStroke(dp(1), Color.argb(140,255,255,255)); return g;
    }
    TextView text(String s, int size, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextColor(Color.WHITE);
        t.setTextSize(size); t.setShadowLayer(6,0,2,Color.argb(160,0,0,0));
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t;
    }
    protected void onCreate(Bundle b) {
        super.onCreate(b); loadApps(); buildUi(); startClock();
        if (Settings.canDrawOverlays(this)) startService(new Intent(this, EdgeService.class));
    }
    void loadApps() {
        PackageManager pm = getPackageManager();
        Intent i = new Intent(Intent.ACTION_MAIN); i.addCategory(Intent.CATEGORY_LAUNCHER);
        for (ResolveInfo r : pm.queryIntentActivities(i,0)) {
            String pkg = r.activityInfo.packageName;
            if (pkg.equals(getPackageName())) continue;
            boolean dup = false;
            for (AppItem a : apps) if (a.pkg.equals(pkg)) dup = true;
            if (dup) continue;
            AppItem a = new AppItem(); a.label = r.loadLabel(pm).toString();
            a.pkg = pkg; a.icon = r.loadIcon(pm); apps.add(a);
        }
        String[] first = {"WhatsApp","Facebook","Messenger","GBox","TikTok","Telegram","APKPure","CapCut"};
        List<AppItem> ordered = new ArrayList<>();
        for (String n : first) for (AppItem a : apps)
            if (a.label.equalsIgnoreCase(n) && !ordered.contains(a)) ordered.add(a);
        for (AppItem a : apps) if (!ordered.contains(a)) ordered.add(a);
        apps = ordered;
    }
    View appCell(final AppItem a) {
        LinearLayout cell = new LinearLayout(this);
        cell.setOrientation(LinearLayout.VERTICAL); cell.setGravity(Gravity.CENTER_HORIZONTAL);
        cell.setPadding(dp(4),dp(6),dp(4),dp(6));
        LinearLayout box = new LinearLayout(this); box.setGravity(Gravity.CENTER);
        box.setBackground(glass(18,55));
        ImageView iv = new ImageView(this); iv.setImageDrawable(a.icon);
        box.addView(iv, new LinearLayout.LayoutParams(dp(48),dp(48)));
        cell.addView(box, new LinearLayout.LayoutParams(dp(64),dp(64)));
        TextView label = text(a.label,11,false); label.setGravity(Gravity.CENTER);
        label.setMaxLines(1); cell.addView(label);
        cell.setOnClickListener(v -> {
            Intent i = getPackageManager().getLaunchIntentForPackage(a.pkg);
            if (i != null) startActivity(i);
        });
        cell.setOnLongClickListener(v -> {
            Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            i.setData(Uri.parse("package:"+a.pkg)); startActivity(i); return true;
        });
        return cell;
    }
    View grid(List<AppItem> items) {
        LinearLayout rows = new LinearLayout(this); rows.setOrientation(LinearLayout.VERTICAL);
        for (int i=0;i<items.size();i+=4) {
            LinearLayout row = new LinearLayout(this);
            for (int j=i;j<Math.min(i+4,items.size());j++)
                row.addView(appCell(items.get(j)), new LinearLayout.LayoutParams(0,-2,1));
            for (int j=Math.min(i+4,items.size());j<i+4;j++)
                row.addView(new View(this), new LinearLayout.LayoutParams(0,1,1));
            rows.addView(row);
        }
        return rows;
    }
    List<AppItem> slice(int f,int t){ return apps.subList(Math.min(f,apps.size()),Math.min(t,apps.size())); }
    LinearLayout pageBase() {
        LinearLayout p = new LinearLayout(this); p.setOrientation(LinearLayout.VERTICAL);
        p.setPadding(dp(16),dp(36),dp(16),dp(8));
        p.setLayoutParams(new LinearLayout.LayoutParams(
            getResources().getDisplayMetrics().widthPixels,-1));
        return p;
    }
    LinearLayout widget(String title) {
        LinearLayout w = new LinearLayout(this); w.setOrientation(LinearLayout.VERTICAL);
        w.setBackground(glass(24,70)); w.setPadding(dp(16),dp(14),dp(16),dp(14));
        if (title != null) w.addView(text(title,15,true));
        return w;
    }
    View space(){ View v=new View(this); v.setLayoutParams(new LinearLayout.LayoutParams(1,dp(14))); return v; }
    View page1() {
        LinearLayout p = pageBase(); LinearLayout w = widget(null);
        clock = text("00:00",44,true); date = text("",15,false); battery = text("",14,false);
        w.addView(clock); w.addView(date); w.addView(battery);
        p.addView(w); p.addView(space()); p.addView(grid(slice(0,8))); return p;
    }
    View page2() {
        LinearLayout p = pageBase(); LinearLayout w = widget("الأدوات");
        w.addView(text("دوس مطول على أي برنامج لمعلوماته",14,false));
        p.addView(w); p.addView(space()); p.addView(grid(slice(8,24))); return p;
    }
    View page3() {
        LinearLayout p = pageBase(); LinearLayout w = widget("الترفيه");
        w.addView(text("باقي برامجك هنا",14,false));
        p.addView(w); p.addView(space()); p.addView(grid(slice(24,40))); return p;
    }
    View dockBtn(String label, final Intent intent) {
        TextView t = text(label,13,true); t.setGravity(Gravity.CENTER);
        t.setBackground(glass(18,60)); t.setPadding(dp(6),dp(14),dp(6),dp(14));
        t.setOnClickListener(v -> { try{startActivity(intent);}catch(Exception e){} });
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0,-2,1);
        p.setMargins(dp(4),0,dp(4),0); t.setLayoutParams(p); return t;
    }
    void buildUi() {
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        HorizontalScrollView pager = new HorizontalScrollView(this);
        pager.setHorizontalScrollBarEnabled(false);
        LinearLayout pages = new LinearLayout(this);
        pages.addView(page1()); pages.addView(page2()); pages.addView(page3());
        pager.addView(pages);
        root.addView(pager, new LinearLayout.LayoutParams(-1,0,1));
        TextView dots = text("●  ○  ○",12,false); dots.setGravity(Gravity.CENTER);
        root.addView(dots);
        TextView search = text("كل البرامج",14,false); search.setGravity(Gravity.CENTER);
        search.setBackground(glass(24,70)); search.setPadding(dp(20),dp(10),dp(20),dp(10));
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-2,-2);
        sp.gravity = Gravity.CENTER_HORIZONTAL; sp.setMargins(0,dp(6),0,dp(6));
        search.setLayoutParams(sp); search.setOnClickListener(v -> showAll());
        root.addView(search);
        LinearLayout dock = new LinearLayout(this); dock.setBackground(glass(28,65));
        dock.setPadding(dp(10),dp(10),dp(10),dp(10));
        dock.addView(dockBtn("الهاتف", new Intent(Intent.ACTION_DIAL)));
        dock.addView(dockBtn("الرسائل", new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MESSAGING)));
        dock.addView(dockBtn("المتصفح", new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com"))));
        dock.addView(dockBtn("الكاميرا", new Intent(MediaStore.ACTION_IMAGE_CAPTURE)));
        LinearLayout.LayoutParams dp2 = new LinearLayout.LayoutParams(-1,-2);
        dp2.setMargins(dp(14),0,dp(14),dp(16)); dock.setLayoutParams(dp2);
        root.addView(dock); setContentView(root);
    }
    void showAll() {
        ScrollView s = new ScrollView(this); s.setBackgroundColor(Color.argb(220,20,25,40));
        LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16),dp(36),dp(16),dp(24));
        box.addView(text("كل البرامج",22,true)); box.addView(space()); box.addView(grid(apps));
        s.addView(box); setContentView(s);
    }
    public void onBackPressed(){ buildUi(); startClock(); }
    void startClock() {
        handler.removeCallbacksAndMessages(null);
        handler.post(new Runnable(){ public void run(){
            if (clock != null) {
                clock.setText(new SimpleDateFormat("h:mm",Locale.getDefault()).format(new Date()));
                date.setText(new SimpleDateFormat("EEEE، d MMMM",new Locale("ar")).format(new Date()));
                Intent bat = registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
                if (bat != null) battery.setText("البطارية "+
                    bat.getIntExtra(BatteryManager.EXTRA_LEVEL,0)*100/
                    bat.getIntExtra(BatteryManager.EXTRA_SCALE,100)+"%");
            }
            handler.postDelayed(this,30000);
        }});
    }
}
