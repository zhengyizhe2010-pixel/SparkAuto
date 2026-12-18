package com.sparkauto;

import android.app.*;
import android.os.*;
import android.content.*;
import android.provider.Settings;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    private EditText names;
    private boolean waitingForAlarmPermission = false;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setPadding(32,32,32,32);
        TextView title=new TextView(this); title.setText("🔥 Spark Auto"); title.setTextSize(26); root.addView(title);
        TextView info=new TextView(this); info.setText("每天 20:00 提醒（阿根廷当地时间）\n消息内容：.\n此版本需要你手动确认并发送，不会自动读取聊天或发送消息。"); root.addView(info);
        names=new EditText(this); names.setHint("好友昵称备注（每行一个）"); names.setMinLines(3); names.setGravity(Gravity.TOP); root.addView(names);
        Button save=new Button(this); save.setText("保存好友备注"); save.setOnClickListener(v->{getSharedPreferences("spark",0).edit().putString("names",names.getText().toString()).apply(); Toast.makeText(this,"已保存",Toast.LENGTH_SHORT).show();}); root.addView(save);
        Button schedule=new Button(this); schedule.setText("开启每日 20:00 提醒"); schedule.setOnClickListener(v->enableDailyReminder()); root.addView(schedule);
        Button d=new Button(this); d.setText("打开抖音"); d.setOnClickListener(v->open("com.ss.android.ugc.aweme")); root.addView(d);
        Button k=new Button(this); k.setText("打开快手"); k.setOnClickListener(v->open("com.smile.gifmaker")); root.addView(k);
        Button copy=new Button(this); copy.setText("复制消息 ."); copy.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE); cm.setPrimaryClip(ClipData.newPlainText("续火花",".")); Toast.makeText(this,"已复制 .",Toast.LENGTH_SHORT).show();}); root.addView(copy);
        setContentView(root);
        names.setText(getSharedPreferences("spark",0).getString("names",""));
        if(Build.VERSION.SDK_INT>=33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0) requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},41);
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
        Toast.makeText(this,"每日 20:00 提醒已开启",Toast.LENGTH_LONG).show();
    }

    @Override protected void onResume() {
        super.onResume();
        if(waitingForAlarmPermission) {
            waitingForAlarmPermission=false;
            AlarmManager am=(AlarmManager)getSystemService(ALARM_SERVICE);
            if(Build.VERSION.SDK_INT<31 || am.canScheduleExactAlarms()) {
                scheduleDaily(this);
                Toast.makeText(this,"精准闹钟权限已允许，每日 20:00 提醒已设置",Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this,"尚未允许闹钟和提醒权限，请开启后再试",Toast.LENGTH_LONG).show();
            }
        }
    }

    private void open(String p){ Intent i=getPackageManager().getLaunchIntentForPackage(p); if(i==null){Toast.makeText(this,"未安装该应用",Toast.LENGTH_SHORT).show();return;} startActivity(i); }

    public static void scheduleDaily(Context c) {
        AlarmManager am=(AlarmManager)c.getSystemService(ALARM_SERVICE);
        if(Build.VERSION.SDK_INT>=31 && !am.canScheduleExactAlarms()) return;
        Intent i=new Intent(c,ReminderReceiver.class);
        PendingIntent pi=PendingIntent.getBroadcast(c,1,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        Calendar cal=Calendar.getInstance(); cal.set(Calendar.HOUR_OF_DAY,20); cal.set(Calendar.MINUTE,0); cal.set(Calendar.SECOND,0); cal.set(Calendar.MILLISECOND,0);
        if(cal.getTimeInMillis()<=System.currentTimeMillis()) cal.add(Calendar.DAY_OF_YEAR,1);
        am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,cal.getTimeInMillis(),pi);
    }
}
