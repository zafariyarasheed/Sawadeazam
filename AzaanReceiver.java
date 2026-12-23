package com.sawadeazam.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.RingtoneManager;
import android.os.Build;
import android.os.PowerManager;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

/** Fires at prayer time and starts the service that plays the azaan. */
public class AzaanReceiver extends BroadcastReceiver {
  @Override
  public void onReceive(Context ctx, Intent intent) {
    String name = intent == null ? null : intent.getStringExtra("name");
    if (name == null || name.length() == 0) name = "Prayer";
    try {
      PowerManager pm = (PowerManager) ctx.getSystemService(Context.POWER_SERVICE);
      if (pm != null) pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "sawad:azaanrx").acquire(10000);
    } catch (Exception e) { }
    try {
      Intent s = new Intent(ctx, AzaanService.class).putExtra("name", name);
      ContextCompat.startForegroundService(ctx, s);
    } catch (Exception e) {
      fallback(ctx, name);   // very rare: the phone refused to start the service -> at least a loud notification
    }
  }

  private void fallback(Context ctx, String name) {
    try {
      NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
      if (nm == null) return;
      if (Build.VERSION.SDK_INT >= 26) {
        nm.createNotificationChannel(new NotificationChannel("azaan_fallback", "Azaan (backup)", NotificationManager.IMPORTANCE_HIGH));
      }
      Notification n = new NotificationCompat.Builder(ctx, "azaan_fallback")
        .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
        .setContentTitle(name + " time")
        .setContentText("It is time for " + name + " prayer.")
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setCategory(NotificationCompat.CATEGORY_ALARM)
        .setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM))
        .setAutoCancel(true).build();
      nm.notify(7001, n);
    } catch (Exception e) { }
  }
}
