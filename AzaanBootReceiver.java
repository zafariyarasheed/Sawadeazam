package com.sawadeazam.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Phone restarted or app updated: put the azaan alarms back. */
public class AzaanBootReceiver extends BroadcastReceiver {
  @Override
  public void onReceive(Context ctx, Intent intent) {
    AzaanScheduler.restore(ctx);
  }
}
