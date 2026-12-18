package com.sparkauto;

import android.app.*;
import android.os.*;
import android.content.*;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    private EditText names;
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setPadding(32,32,32,32);
        TextView title=new TextView(this); title.setText("🔥 Spark Auto"); title.setTextSize(26); root.addView(title);
        TextView info=new TextView(this); info.setText("每天 20:00 提醒\n消息内容：.\n此版本需要你手动确认并发送，不会自动读取聊天或发送消息。"); root.addView(info);
        names=new EditText(this); names.setHint("好友昵称备注（每行一个）"); names.setMinLines(3); names.setGravity(Gravity.TOP); root.addView(names);
        Button save=new Button(this); save.setText("保存好友备注"); save.setOnClickListener(v->{getSharedPreferences("spark",0).edit().putString("names",names.getText().toString()).apply(); Toast.makeText(this,"已保存",Toast.LENGTH_SHORT).show();}); root.addView(save);
        Button schedule=new Button(this); schedule.setText("开启每日 20:00 提醒"); schedule.setOnClickListener(v->{scheduleDaily(this); Toast.makeText(this,"已设置每日提醒",Toast.LENGTH_SHORT).show();}); root.addView(schedule);
        Button d=new Button(this); d.setText("打开抖音"); d.setOnClickListener(v->open("com.ss.android.ugc.aweme")); root.addView(d);
        Button k=new Button(this); k.setText("打开快手"); k.setOnClickListener(v->open("com.smile.gifmaker")); root.addView(k);
        Button copy=new Button(this); copy.setText("复制消息 ."); copy.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE); cm.setPrimaryClip(ClipData.newPlainText("续火花",".")); Toast.makeText(this,"已复制 .",Toast.LENGTH_SHORT).show();}); root.addView(copy);
        setContentView(root);
        names.setText(getSharedPreferences("spark",0).getString("names",""));
        if(Build.VERSION.SDK_INT>=33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0) requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},41);
    }
    private void open(String p){ Intent i=getPackageManager().getLaunchIntentForPackage(p); if(i==null){Toast.makeText(this,"未安装该应用",Toast.LENGTH_SHORT).show();return;} startActivity(i); }
    public static void scheduleDaily(Context c) {
        AlarmManager am=(AlarmManager)c.getSystemService(ALARM_SERVICE);
        Intent i=new Intent(c,ReminderReceiver.class);
        PendingIntent pi=PendingIntent.getBroadcast(c,1,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        Calendar cal=Calendar.getInstance(); cal.set(Calendar.HOUR_OF_DAY,20); cal.set(Calendar.MINUTE,0); cal.set(Calendar.SECOND,0); cal.set(Calendar.MILLISECOND,0);
        if(cal.getTimeInMillis()<=System.currentTimeMillis()) cal.add(Calendar.DAY_OF_YEAR,1);
        if(Build.VERSION.SDK_INT>=31 && !am.canScheduleExactAlarms()){ Toast.makeText(c,"请在系统设置中允许精确闹钟",Toast.LENGTH_LONG).show(); return; }
        am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,cal.getTimeInMillis(),pi);
    }
}
