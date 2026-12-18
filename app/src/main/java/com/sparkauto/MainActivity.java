package com.sparkauto;

import android.app.*;
import android.os.*;
import android.content.*;
import android.provider.Settings;
import android.net.Uri;
import android.view.*;
import android.widget.*;

public class MainActivity extends Activity {
    private EditText douyinNames, kuaishouNames, douyinLink, kuaishouLink;
    private boolean waitingForAlarmPermission = false;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(1);
        root.setPadding(32,24,32,24);

        TextView title=new TextView(this);
        title.setText("🔥 Spark Auto");
        title.setTextSize(26);
        root.addView(title);

        TextView info=new TextView(this);
        info.setText("每天 13:00 提醒（阿根廷当地时间）\n可保存好友昵称和你提供的好友分享链接。\n链接会交给对应 App/浏览器打开；是否进入聊天页由平台决定。发送前请核对好友。");
        root.addView(info);

        TextView dLabel=new TextView(this);
        dLabel.setText("抖音好友昵称（每行一个）");
        root.addView(dLabel);
        douyinNames=new EditText(this);
        douyinNames.setHint("输入抖音好友昵称");
        douyinNames.setMinLines(2);
        douyinNames.setGravity(Gravity.TOP);
        root.addView(douyinNames);

        douyinLink=new EditText(this);
        douyinLink.setHint("可选：粘贴抖音好友分享链接");
        root.addView(douyinLink);

        TextView kLabel=new TextView(this);
        kLabel.setText("快手好友昵称（每行一个）");
        root.addView(kLabel);
        kuaishouNames=new EditText(this);
        kuaishouNames.setHint("输入快手好友昵称");
        kuaishouNames.setMinLines(2);
        kuaishouNames.setGravity(Gravity.TOP);
        root.addView(kuaishouNames);

        kuaishouLink=new EditText(this);
        kuaishouLink.setHint("可选：粘贴快手好友分享链接");
        root.addView(kuaishouLink);

        Button save=new Button(this);
        save.setText("保存好友名单和链接");
        save.setOnClickListener(v->{
            getSharedPreferences("spark",0).edit()
                .putString("douyin_names",douyinNames.getText().toString())
                .putString("kuaishou_names",kuaishouNames.getText().toString())
                .putString("douyin_link",douyinLink.getText().toString().trim())
                .putString("kuaishou_link",kuaishouLink.getText().toString().trim())
                .apply();
            Toast.makeText(this,"好友名单和链接已保存在本机",Toast.LENGTH_SHORT).show();
        });
        root.addView(save);

        Button schedule=new Button(this);
        schedule.setText("开启每日 13:00 提醒");
        schedule.setOnClickListener(v->enableDailyReminder());
        root.addView(schedule);

        Button d=new Button(this);
        d.setText("尝试打开抖音好友链接");
        d.setOnClickListener(v->openFriendLink(douyinLink,"com.ss.android.ugc.aweme","抖音"));
        root.addView(d);

        Button k=new Button(this);
        k.setText("尝试打开快手好友链接");
        k.setOnClickListener(v->openFriendLink(kuaishouLink,"com.smile.gifmaker","快手"));
        root.addView(k);

        Button dHome=new Button(this);
        dHome.setText("打开抖音并复制消息 .");
        dHome.setOnClickListener(v->preparePlatform("com.ss.android.ugc.aweme","抖音"));
        root.addView(dHome);

        Button kHome=new Button(this);
        kHome.setText("打开快手并复制消息 .");
        kHome.setOnClickListener(v->preparePlatform("com.smile.gifmaker","快手"));
        root.addView(kHome);

        setContentView(root);
        android.content.SharedPreferences prefs=getSharedPreferences("spark",0);
        douyinNames.setText(prefs.getString("douyin_names",""));
        kuaishouNames.setText(prefs.getString("kuaishou_names",""));
        douyinLink.setText(prefs.getString("douyin_link",""));
        kuaishouLink.setText(prefs.getString("kuaishou_link",""));

        if(Build.VERSION.SDK_INT>=33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0)
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},41);
    }

    private void openFriendLink(EditText field,String packageName,String label) {
        String raw=field.getText().toString().trim();
        if(raw.isEmpty()) {
            Toast.makeText(this,"请先粘贴"+label+"好友分享链接",Toast.LENGTH_LONG).show();
            return;
        }
        Uri uri=Uri.parse(raw);
        String scheme=uri.getScheme();
        if(!("https".equalsIgnoreCase(scheme) || "http".equalsIgnoreCase(scheme)) || uri.getHost()==null) {
            Toast.makeText(this,"链接格式不正确，请粘贴 http/https 分享链接",Toast.LENGTH_LONG).show();
            return;
        }
        Intent view=new Intent(Intent.ACTION_VIEW,uri);
        view.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            startActivity(view);
        } catch(Exception e) {
            Intent launch=getPackageManager().getLaunchIntentForPackage(packageName);
            if(launch!=null) startActivity(launch);
            else Toast.makeText(this,label+"未安装，无法打开链接",Toast.LENGTH_LONG).show();
        }
    }

    private void preparePlatform(String packageName,String label) {
        android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("续火花","."));
        Intent i=getPackageManager().getLaunchIntentForPackage(packageName);
        if(i==null) {
            Toast.makeText(this,label+"未安装；消息 . 已复制",Toast.LENGTH_LONG).show();
            return;
        }
        startActivity(i);
        Toast.makeText(this,"已打开"+label+"，消息 . 已复制。请核对好友后自行发送。",Toast.LENGTH_LONG).show();
    }

    private void enableDailyReminder() {
        AlarmManager am=(AlarmManager)getSystemService(ALARM_SERVICE);
        if(Build.VERSION.SDK_INT>=31 && !am.canScheduleExactAlarms()) {
            waitingForAlarmPermission=true;
            try {
                Intent intent=new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                intent.setData(Uri.parse("package:"+getPackageName()));
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(this,"请到系统设置 > 应用 > 特殊应用权限 > 闹钟和提醒，允许 Spark Auto。",Toast.LENGTH_LONG).show();
            }
            return;
        }
        scheduleDaily(this);
        Toast.makeText(this,"每日 13:00 提醒已开启",Toast.LENGTH_LONG).show();
    }

    @Override protected void onResume() {
        super.onResume();
        if(waitingForAlarmPermission) {
            waitingForAlarmPermission=false;
            AlarmManager am=(AlarmManager)getSystemService(ALARM_SERVICE);
            if(Build.VERSION.SDK_INT<31 || am.canScheduleExactAlarms()) {
                scheduleDaily(this);
                Toast.makeText(this,"精准闹钟权限已允许，每日 13:00 提醒已设置",Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this,"尚未允许闹钟和提醒权限，请开启后再试",Toast.LENGTH_LONG).show();
            }
        }
    }

    public static void scheduleDaily(Context c) {
        AlarmManager am=(AlarmManager)c.getSystemService(ALARM_SERVICE);
        if(Build.VERSION.SDK_INT>=31 && !am.canScheduleExactAlarms()) return;
        Intent i=new Intent(c,ReminderReceiver.class);
        PendingIntent pi=PendingIntent.getBroadcast(c,1,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        java.util.Calendar cal=java.util.Calendar.getInstance();
        cal.set(java.util.Calendar.HOUR_OF_DAY,13);
        cal.set(java.util.Calendar.MINUTE,0);
        cal.set(java.util.Calendar.SECOND,0);
        cal.set(java.util.Calendar.MILLISECOND,0);
        if(cal.getTimeInMillis()<=System.currentTimeMillis()) cal.add(java.util.Calendar.DAY_OF_YEAR,1);
        am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,cal.getTimeInMillis(),pi);
    }
}
