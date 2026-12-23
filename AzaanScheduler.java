package com.sawadeazam.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import org.json.JSONArray;
import org.json.JSONObject;

/** Sets / cancels the azaan alarms with the phone's own AlarmManager (works with the app closed). */
final class AzaanScheduler {
  static final String ACTION = "com.sawadeazam.app.AZAAN";
  private static final String PREFS = "sawad_azaan";
  private static final String KEY = "alarms";

  private AzaanScheduler() { }

  private static int flags(boolean noCreate) {
    int f = noCreate ? PendingIntent.FLAG_NO_CREATE : PendingIntent.FLAG_UPDATE_CURRENT;
    if (Build.VERSION.SDK_INT >= 23) f |= PendingIntent.FLAG_IMMUTABLE;
    return f;
  }

  private static PendingIntent receiverPi(Context c, int id, String name, boolean noCreate) {
    Intent i = new Intent(c, AzaanReceiver.class).setAction(ACTION);
    if (name != null) i.putExtra("name", name);
    return PendingIntent.getBroadcast(c, id, i, flags(noCreate));
  }

  /** json = [{"id":101,"name":"Fajr","at":1765000000000}, ...] (at = epoch milliseconds) */
  static synchronized int schedule(Context c, String json) throws Exception {
    cancelAll(c);
    JSONArray in = new JSONArray(json);
    JSONArray keep = new JSONArray();
    long now = System.currentTimeMillis();
    for (int k = 0; k < in.length(); k++) {
      JSONObject o = in.getJSONObject(k);
      long at = o.getLong("at");
      if (at <= now + 2000) continue;
      setOne(c, o.getInt("id"), o.optString("name", "Prayer"), at);
      keep.put(o);
    }
    prefs(c).edit().putString(KEY, keep.toString()).apply();
    return keep.length();
  }

  static void setOne(Context c, int id, String name, long at) {
    AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
    if (am == null) return;
    PendingIntent pi = receiverPi(c, id, name, false);
    try {
      // setAlarmClock = highest priority: not delayed by Doze / battery saver, no extra permission needed
      Intent show = new Intent(c, MainActivity.class);
      PendingIntent sp = PendingIntent.getActivity(c, 0, show, flags(false));
      am.setAlarmClock(new AlarmManager.AlarmClockInfo(at, sp), pi);
    } catch (Exception e) {
      try {
        if (Build.VERSION.SDK_INT >= 23) am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
        else am.set(AlarmManager.RTC_WAKEUP, at, pi);
      } catch (Exception e2) { }
    }
  }

  static synchronized void cancelAll(Context c) {
    try {
      AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
      JSONArray old = new JSONArray(prefs(c).getString(KEY, "[]"));
      for (int k = 0; k < old.length(); k++) {
        PendingIntent pi = receiverPi(c, old.getJSONObject(k).getInt("id"), null, true);
        if (pi != null) { if (am != null) am.cancel(pi); pi.cancel(); }
      }
    } catch (Exception e) { }
    prefs(c).edit().putString(KEY, "[]").apply();
  }

  /** After a reboot / app update all alarms are gone: set the saved future ones again. */
  static synchronized void restore(Context c) {
    try {
      JSONArray a = new JSONArray(prefs(c).getString(KEY, "[]"));
      long now = System.currentTimeMillis();
      for (int k = 0; k < a.length(); k++) {
        JSONObject o = a.getJSONObject(k);
        long at = o.getLong("at");
        if (at > now + 1000) setOne(c, o.getInt("id"), o.optString("name", "Prayer"), at);
      }
    } catch (Exception e) { }
  }

  static int count(Context c) {
    try {
      JSONArray a = new JSONArray(prefs(c).getString(KEY, "[]"));
      long now = System.currentTimeMillis(), n = 0;
      for (int k = 0; k < a.length(); k++) if (a.getJSONObject(k).getLong("at") > now) n++;
      return (int) n;
    } catch (Exception e) { return 0; }
  }

  private static SharedPreferences prefs(Context c) {
    return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
  }
}
