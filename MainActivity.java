package com.sawadeazam.app;

import android.Manifest;
import android.app.AlarmManager;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.webkit.JavascriptInterface;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.getcapacitor.BridgeActivity;
import java.security.MessageDigest;
import java.util.ArrayList;

public class MainActivity extends BridgeActivity {
  private static final int REQ = 4711;

  /* Phone back button: close the open popup or screen; on Home put the app in the background (audio keeps playing). */
  @Override
  public void onBackPressed() {
    getBridge().getWebView().evaluateJavascript("window.swBack ? window.swBack() : false", new android.webkit.ValueCallback<String>() {
      @Override
      public void onReceiveValue(String handled) {
        if (!"true".equals(handled)) moveTaskToBack(true);
      }
    });
  }

  @Override
  public void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    try {
      getBridge().getWebView().addJavascriptInterface(new SawadNative(), "SawadNative");
    } catch (Exception e) {
    }
    try {
      getBridge().getWebView().getSettings().setMediaPlaybackRequiresUserGesture(false);   // welcome sound / azaan can start without a tap
    } catch (Exception e) {
    }
    askRuntimePermissions();
  }

  private void askRuntimePermissions() {
    ArrayList<String> need = new ArrayList<String>();
    String[] base = new String[] { Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION };
    for (String p : base) {
      if (ContextCompat.checkSelfPermission(this, p) != PackageManager.PERMISSION_GRANTED) need.add(p);
    }
    if (Build.VERSION.SDK_INT >= 33
        && ContextCompat.checkSelfPermission(this, "android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED) {
      need.add("android.permission.POST_NOTIFICATIONS");
    }
    if (!need.isEmpty()) {
      ActivityCompat.requestPermissions(this, need.toArray(new String[0]), REQ);
    } else {
      markPermsDone();
    }
  }

  private void markPermsDone() {
    SharedPreferences sp = getSharedPreferences("sawad", Context.MODE_PRIVATE);
    sp.edit().putBoolean("permsDone", true).apply();
  }

  @Override
  public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
    super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    if (requestCode == REQ) markPermsDone();
  }

  @Override
  public void onResume() {
    super.onResume();
    // after the permission boxes: once, ask for exact alarms, then "unrestricted battery" (needed for azaan with the app closed)
    try {
      SharedPreferences sp = getSharedPreferences("sawad", Context.MODE_PRIVATE);
      if (!sp.getBoolean("permsDone", false)) return;
      if (!sp.getBoolean("batAsked", false)) {
        sp.edit().putBoolean("batAsked", true).apply();
        if (!batteryOk()) {
          askWhy("Permission needed for Azaan", "To play the Azaan on time even when the app is closed, it must be allowed to run in the background. This is used only for the Azaan. Tap Allow on the next screen.", new Runnable() { public void run() { openBattery(); } });
        }
      }
    } catch (Exception e) {
    }
  }

  private void askWhy(String t, String m, final Runnable go) {
    try {
      new AlertDialog.Builder(this).setTitle(t).setMessage(m).setCancelable(false)
        .setPositiveButton("OK", new android.content.DialogInterface.OnClickListener() { public void onClick(android.content.DialogInterface d, int w) { go.run(); } })
        .setNegativeButton("Later", null).show();
    } catch (Exception e) { go.run(); }
  }

  private android.hardware.SensorManager cSm;
  private volatile float cHeading = -1f;
  private volatile float cDecl = 0f;
  private boolean cOn = false;
  private final android.hardware.SensorEventListener cL = new android.hardware.SensorEventListener() {
    public void onSensorChanged(android.hardware.SensorEvent ev) {
      try {
        float[] r = new float[9];
        android.hardware.SensorManager.getRotationMatrixFromVector(r, ev.values);
        float e;
        float n;
        if (Math.abs(r[8]) > 0.6f) { e = r[1]; n = r[4]; } else { e = -r[2]; n = -r[5]; }
        double h = Math.toDegrees(Math.atan2(e, n)) + cDecl;
        cHeading = (float) (((h % 360.0) + 360.0) % 360.0);
      } catch (Exception ex) { }
    }
    public void onAccuracyChanged(android.hardware.Sensor sensor, int accuracy) { }
  };

  private boolean cStart() {
    try {
      if (cSm == null) cSm = (android.hardware.SensorManager) getSystemService(Context.SENSOR_SERVICE);
      android.hardware.Sensor s = cSm == null ? null : cSm.getDefaultSensor(android.hardware.Sensor.TYPE_ROTATION_VECTOR);
      if (s == null) return false;
      if (!cOn) {
        cHeading = -1f;
        cSm.registerListener(cL, s, android.hardware.SensorManager.SENSOR_DELAY_GAME);
        cOn = true;
      }
      return true;
    } catch (Exception e) {
      return false;
    }
  }

  private void cStop() {
    try {
      if (cSm != null && cOn) cSm.unregisterListener(cL);
    } catch (Exception e) { }
    cOn = false;
  }

  @Override
  public void onPause() {
    super.onPause();
    cStop();
  }

  private boolean hasLoc() {
    return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        || ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
  }

  private boolean canExact() {
    if (Build.VERSION.SDK_INT < 31) return true;
    AlarmManager am = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
    return am == null || am.canScheduleExactAlarms();
  }

  private boolean batteryOk() {
    PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
    return pm == null || pm.isIgnoringBatteryOptimizations(getPackageName());
  }

  private void openAlarm() {
    try {
      Intent i = new Intent("android.settings.REQUEST_SCHEDULE_EXACT_ALARM", Uri.parse("package:" + getPackageName()));
      startActivity(i);
    } catch (Exception e) {
      openAppSettings();
    }
  }

  private void openBattery() {
    try {
      Intent i = new Intent("android.settings.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS", Uri.parse("package:" + getPackageName()));
      startActivity(i);
    } catch (Exception e) {
      openAppSettings();
    }
  }

  private void openAppSettings() {
    try {
      Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + getPackageName()));
      startActivity(i);
    } catch (Exception e) {
    }
  }

  public class SawadNative {
    @JavascriptInterface
    public boolean nativeAzaan() {
      return true;
    }

    @JavascriptInterface
    public int scheduleAzaan(String json) {
      try { return AzaanScheduler.schedule(MainActivity.this, json); } catch (Exception e) { return -1; }
    }

    @JavascriptInterface
    public void cancelAzaan() {
      try { AzaanScheduler.cancelAll(MainActivity.this); } catch (Exception e) { }
    }

    @JavascriptInterface
    public int azaanCount() {
      return AzaanScheduler.count(MainActivity.this);
    }

    @JavascriptInterface
    public boolean testAzaan(int seconds) {
      try { AzaanScheduler.setOne(MainActivity.this, 99, "Azaan test", System.currentTimeMillis() + seconds * 1000L); return true; } catch (Exception e) { return false; }
    }

    @JavascriptInterface
    public void stopAzaan() {
      try { startService(new Intent(MainActivity.this, AzaanService.class).setAction(AzaanService.STOP)); } catch (Exception e) { }
    }

    @JavascriptInterface
    public void requestPerms() {
      runOnUiThread(new Runnable() {
        public void run() {
          askRuntimePermissions();
        }
      });
    }

    @JavascriptInterface
    public void openSettings() {
      runOnUiThread(new Runnable() {
        public void run() {
          openAppSettings();
        }
      });
    }

    @JavascriptInterface
    public void openAlarmSettings() {
      runOnUiThread(new Runnable() {
        public void run() {
          openAlarm();
        }
      });
    }

    @JavascriptInterface
    public void openBatterySettings() {
      runOnUiThread(new Runnable() {
        public void run() {
          openBattery();
        }
      });
    }

    @JavascriptInterface
    public void openUrl(final String u) {
      runOnUiThread(new Runnable() {
        public void run() {
          try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(u))); } catch (Exception e) { }
        }
      });
    }

    @JavascriptInterface
    public void openWeb(final String url, final String title) {
      if (url == null || !url.startsWith("https://")) return;
      runOnUiThread(new Runnable() {
        public void run() {
          startActivity(new Intent(MainActivity.this, WebActivity.class).putExtra("url", url).putExtra("title", title));
        }
      });
    }

    @JavascriptInterface
    public void shareText(final String text) {
      runOnUiThread(new Runnable() {
        public void run() {
          try {
            Intent i = new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text);
            startActivity(Intent.createChooser(i, "Share"));
          } catch (Exception e) { }
        }
      });
    }

    @JavascriptInterface
    public boolean compassStart() {
      return cStart();
    }

    @JavascriptInterface
    public void compassStop() {
      cStop();
    }

    @JavascriptInterface
    public float compassHeading() {
      return cHeading;
    }

    @JavascriptInterface
    public void compassSetLoc(double lat, double lon) {
      try {
        cDecl = new android.hardware.GeomagneticField((float) lat, (float) lon, 0f, System.currentTimeMillis()).getDeclination();
      } catch (Exception e) { }
    }

    @JavascriptInterface
    public void secure(final boolean on) {
      runOnUiThread(() -> {
        int f = android.view.WindowManager.LayoutParams.FLAG_SECURE;
        if (on) getWindow().addFlags(f); else getWindow().clearFlags(f);
      });
    }

    @JavascriptInterface
    public String deviceKey() {
      try {
        String id = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] h = md.digest((id + "|sawad-admin").getBytes("UTF-8"));
        StringBuilder sb = new StringBuilder();
        for (byte b : h) sb.append(String.format("%02x", b));
        return sb.toString();
      } catch (Exception e) {
        return "";
      }
    }

    @JavascriptInterface
    public boolean hasLocation() {
      return hasLoc();
    }

    @JavascriptInterface
    public boolean canExact() {
      return MainActivity.this.canExact();
    }

    @JavascriptInterface
    public boolean batteryOk() {
      return MainActivity.this.batteryOk();
    }
  }
}
