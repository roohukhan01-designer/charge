package com.roohu.charge;
import android.content.*;
import android.os.Build;
public class Boot extends BroadcastReceiver {
  public void onReceive(Context c, Intent i) {
    if (Intent.ACTION_BOOT_COMPLETED.equals(i.getAction())) {
      Intent service = new Intent(c, Watch.class);
      if (Build.VERSION.SDK_INT >= 26) c.startForegroundService(service); else c.startService(service);
    }
  }
}
