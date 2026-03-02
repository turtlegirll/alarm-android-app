package io.ionic.starter;

import static java.security.AccessController.getContext;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.IBinder;
import android.os.Build;
import android.util.Log;

import androidx.core.app.NotificationCompat;


public class AlarmService extends Service {
  private MediaPlayer mediaPlayer;

  @Override
  public int onStartCommand(Intent intent, int flags, int startId) {
    Log.d("AlarmPlugin_V2", "in onStartCommand in Service:" );
    AlarmPlugin.alarmIsRinging = true;

    Intent launchIntent = new Intent(this, MainActivity.class);
    launchIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

    PendingIntent pendingIntent = PendingIntent.getActivity(
      this,
      0,
      launchIntent,
      PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
    );

    //so that everything still runs properly in background
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      NotificationChannel channel = new NotificationChannel(
        "alarm_channel",
        "Alarm Notifications",
        NotificationManager.IMPORTANCE_HIGH
      );
      NotificationManager manager = getSystemService(NotificationManager.class);
      manager.createNotificationChannel(channel);

      Notification notification = new NotificationCompat.Builder(this, "alarm_channel")
        .setContentTitle("Alarm is ringing")
        .setContentText("Tap to stop the alarm")
        .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
        .setOngoing(true)
        .setContentIntent(pendingIntent)
        .build();

      startForeground(1, notification);
    }

    mediaPlayer = MediaPlayer.create(this, R.raw.alarm_d);
    try {
      mediaPlayer.setLooping(true);
      mediaPlayer.start();
    } catch (Exception e) {
      e.printStackTrace();
    }

    return START_STICKY;
  }


  @Override
  public void onDestroy() {
    if (mediaPlayer != null) {
      mediaPlayer.stop();
      mediaPlayer.release();
    }
    super.onDestroy();
  }

  @Override
  public IBinder onBind(Intent intent) {
    return null;
  }
}
