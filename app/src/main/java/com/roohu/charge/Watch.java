package com.roohu.charge;
import android.app.*;
import android.content.*;
import android.os.IBinder;
public class Watch extends Service {
  final BroadcastReceiver r = new BroadcastReceiver() {
    public void onReceive(Context c, Intent i) {
      startActivity(new Intent(c, Show.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    }
  };
  @Override public void onCreate() {
    super.onCreate();
    NotificationManager n = getSystemService(NotificationManager.class);
    n.createNotificationChannel(new NotificationChannel("c", "Charge watch", NotificationManager.IMPORTANCE_LOW));
    startForeground(1, new Notification.Builder(this, "c").setContentTitle("Roohu Charge is ready")
      .setSmallIcon(android.R.drawable.ic_lock_idle_charging).build());
    registerReceiver(r, new IntentFilter(Intent.ACTION_POWER_CONNECTED));
  }
  @Override public int onStartCommand(Intent i, int f, int id) { return START_STICKY; }
  @Override public void onDestroy() { unregisterReceiver(r); super.onDestroy(); }
  @Override public IBinder onBind(Intent i) { return null; }
}
