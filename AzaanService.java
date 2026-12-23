package com.sawadeazam.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.content.res.AssetFileDescriptor;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.os.Build;
import android.os.IBinder;
import android.os.PowerManager;
import androidx.core.app.NotificationCompat;

/** Foreground service: plays res/raw/azaan.mp3 on the alarm volume, even with the app closed and the phone locked. */
public class AzaanService extends Service {
  static final String STOP = "com.sawadeazam.app.AZAAN_STOP";
  private static final String CH = "azaan_playing";
  private static final int NID = 7002;

  private MediaPlayer mp;
  private PowerManager.WakeLock wl;
  private AudioManager am;
  private AudioFocusRequest afr;

  @Override
  public IBinder onBind(Intent intent) { return null; }

  @Override
  public int onStartCommand(Intent intent, int flags, int startId) {
    if (intent != null && STOP.equals(intent.getAction())) {
      stopAll();
      return START_NOT_STICKY;
    }
    String name = intent == null ? null : intent.getStringExtra("name");
    if (name == null || name.length() == 0) name = "Prayer";
    try {
      goForeground(name);
    } catch (Exception e) {
      stopSelf();
      return START_NOT_STICKY;
    }
    play();
    return START_NOT_STICKY;
  }

  private void goForeground(String name) {
    NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
    if (Build.VERSION.SDK_INT >= 26 && nm != null) {
      NotificationChannel c = new NotificationChannel(CH, "Azaan playing", NotificationManager.IMPORTANCE_LOW);
      c.setSound(null, null);
      nm.createNotificationChannel(c);
    }
    int pf = Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0;
    PendingIntent open = PendingIntent.getActivity(this, 0, new Intent(this, MainActivity.class), pf | PendingIntent.FLAG_UPDATE_CURRENT);
    PendingIntent stop = PendingIntent.getService(this, 1, new Intent(this, AzaanService.class).setAction(STOP), pf | PendingIntent.FLAG_UPDATE_CURRENT);
    Notification n = new NotificationCompat.Builder(this, CH)
      .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
      .setContentTitle(name + " time")
      .setContentText("Azaan is playing")
      .setContentIntent(open)
      .setCategory(NotificationCompat.CATEGORY_ALARM)
      .setOngoing(true)
      .addAction(0, "Stop", stop)
      .build();
    if (Build.VERSION.SDK_INT >= 29) startForeground(NID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
    else startForeground(NID, n);
  }

  private void play() {
    releasePlayer();
    try {
      PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
      if (pm != null) {
        wl = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "sawad:azaan");
        wl.acquire(6 * 60 * 1000L);
      }
    } catch (Exception e) { }
    try {
      AudioAttributes attrs = new AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ALARM)
        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build();
      am = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
      if (am != null) {
        if (Build.VERSION.SDK_INT >= 26) {
          afr = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT).setAudioAttributes(attrs).build();
          am.requestAudioFocus(afr);
        }
      }
      mp = new MediaPlayer();
      mp.setAudioAttributes(attrs);
      int res = getResources().getIdentifier("azaan", "raw", getPackageName());
      if (res != 0) {
        AssetFileDescriptor afd = getResources().openRawResourceFd(res);
        mp.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
        afd.close();
      } else {
        mp.setDataSource(this, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM));
      }
      mp.setWakeMode(this, PowerManager.PARTIAL_WAKE_LOCK);
      mp.setOnCompletionListener(new MediaPlayer.OnCompletionListener() { public void onCompletion(MediaPlayer m) { stopAll(); } });
      mp.setOnErrorListener(new MediaPlayer.OnErrorListener() { public boolean onError(MediaPlayer m, int w, int e) { stopAll(); return true; } });
      mp.setOnPreparedListener(new MediaPlayer.OnPreparedListener() { public void onPrepared(MediaPlayer m) { m.start(); } });
      mp.prepareAsync();
    } catch (Exception e) {
      stopAll();
    }
  }

  private void releasePlayer() {
    try { if (mp != null) { mp.release(); } } catch (Exception e) { }
    mp = null;
    try { if (am != null && afr != null && Build.VERSION.SDK_INT >= 26) am.abandonAudioFocusRequest(afr); } catch (Exception e) { }
    afr = null;
    try { if (wl != null && wl.isHeld()) wl.release(); } catch (Exception e) { }
    wl = null;
  }

  private void stopAll() {
    releasePlayer();
    try { stopForeground(true); } catch (Exception e) { }
    stopSelf();
  }

  @Override
  public void onDestroy() {
    releasePlayer();
    super.onDestroy();
  }
}
