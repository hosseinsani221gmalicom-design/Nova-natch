package com.nova.notch;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Color;
import android.provider.Settings;
import android.view.*;
import android.widget.*;

public class MainActivity extends Activity {
    LinearLayout page;
    TextView status;
    int dp(float v){ return (int)(v*getResources().getDisplayMetrics().density); }
    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        getWindow().setStatusBarColor(Color.rgb(10,12,20));
        getWindow().setNavigationBarColor(Color.rgb(10,12,20));
        page=new LinearLayout(this); page.setOrientation(1); page.setPadding(dp(20),dp(24),dp(20),dp(24));
        page.setBackgroundColor(Color.rgb(10,12,20));
        ScrollView scroll=new ScrollView(this); scroll.addView(page); setContentView(scroll);
        addText("NOVA NOTCH",28,true);
        addText("جزیره شناور شخصی برای اندروید",14,false);
        status=addText("وضعیت: آماده بررسی",14,false);
        addButton("۱. اجازه نمایش روی برنامه‌ها",()->startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION)));
        addButton("۲. دسترسی اعلان‌ها (اختیاری)",()->startActivity(new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS")));
        addButton("شروع ناچ",()->{
            if(!Settings.canDrawOverlays(this)){ status.setText("ابتدا اجازه نمایش روی برنامه‌ها را فعال کن."); return; }
            if(Build.VERSION.SDK_INT>=33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0)
                requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},7);
            Intent i=new Intent(this,NotchOverlayService.class);
            if(Build.VERSION.SDK_INT>=26) startForegroundService(i); else startService(i);
            status.setText("سرویس ناچ شروع شد.");
        });
        addButton("توقف ناچ",()->{ stopService(new Intent(this,NotchOverlayService.class)); status.setText("ناچ متوقف شد."); });
        addText("تنظیمات ظاهری",20,true);
        addSwitch("نمایش ساعت",true);
        addSwitch("نمایش درصد باتری",true);
        addSwitch("خط نئونی متحرک",true);
        addSwitch("نمایش اعلان آخر (با اجازه جداگانه)",false);
        addText("حریم خصوصی",18,true);
        addText("دسترسی اعلان‌ها اختیاری است. محتوای اعلان‌ها ممکن است خصوصی باشد. این برنامه به مکان، مخاطبین، دوربین یا میکروفون نیاز ندارد.",13,false);
        addText("توجه: کنترل موسیقی و اطلاعات آهنگ هنوز در این نسخه پیاده‌سازی نشده‌اند.",13,false);
    }
    TextView addText(String s,int size,boolean bold){
        TextView t=new TextView(this); t.setText(s); t.setTextColor(Color.WHITE); t.setTextSize(size);
        if(bold)t.setTypeface(null,1); t.setPadding(0,dp(9),0,dp(9)); page.addView(t); return t;
    }
    void addButton(String s,Runnable r){
        Button b=new Button(this); b.setText(s); b.setAllCaps(false); b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(35,42,62)));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.setMargins(0,dp(7),0,dp(7)); page.addView(b,lp);
        b.setOnClickListener(v->r.run());
    }
    void addSwitch(String s,boolean on){
        Switch sw=new Switch(this); sw.setText(s); sw.setTextColor(Color.WHITE); sw.setChecked(on); page.addView(sw);
    }
}
