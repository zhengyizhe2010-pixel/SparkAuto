package com.sparkauto;
import android.app.*; import android.content.*; import android.os.*;
public class ReminderReceiver extends BroadcastReceiver {
 public void onReceive(Context c,Intent i){
  String channel="spark_reminders";
  NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
  if(Build.VERSION.SDK_INT>=26) nm.createNotificationChannel(new NotificationChannel(channel,"Spark reminders",NotificationManager.IMPORTANCE_HIGH));
  Intent launch=c.getPackageManager().getLaunchIntentForPackage(c.getPackageName());
  PendingIntent pi=PendingIntent.getActivity(c,0,launch,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  Notification n=new Notification.Builder(c,channel).setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("Spark Auto").setContentText("该续火花啦！消息：.").setContentIntent(pi).setAutoCancel(true).build();
  nm.notify(20,n);
  MainActivity.scheduleDaily(c);
 }
}
