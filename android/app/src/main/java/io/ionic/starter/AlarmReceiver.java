package io.ionic.starter;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.util.Log;

import com.getcapacitor.JSObject;

public class AlarmReceiver extends BroadcastReceiver {

  @Override
  public void onReceive(Context context, Intent intent) {

    String audioPath = intent.getStringExtra("audioPath");
    Log.d("AlarmReceiver", "Alarm received with audio path: " + audioPath);

    Intent serviceIntent = new Intent(context, AlarmService.class);
    serviceIntent.putExtra("audioPath", audioPath);

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      context.startForegroundService(serviceIntent);
    } else {
      context.startService(serviceIntent);
    }

    AlarmPlugin.alarmActive = true;
    AlarmPlugin.alarmIsRinging = true;

    SharedPreferences prefs = context.getSharedPreferences("alarm_prefs", Context.MODE_PRIVATE);
    prefs.edit().putBoolean("alarmActive", true).apply();


    if (AlarmPlugin.instance != null) {
      Log.d("AlarmReceiver", "v.2 Notifying JS listeners (app is open)");
      JSObject payload = new JSObject();
      payload.put("active", true);
      AlarmPlugin.instance.notifyListeners("alarmTriggered", payload, true);

      if (AlarmPlugin.instance.getBridge() != null) {
        Log.d("AlarmReceiver", "instance get bridge != null");
        AlarmPlugin.pendingTriggerDispatch = true;

        String data = "{\"active\": true}";
        AlarmPlugin.instance.getBridge().triggerJSEvent("alarmTriggered", "window", data);
      } else {
        Log.d("AlarmReceiver", "No bridge - caching pending dispatch");
        AlarmPlugin.pendingTriggerDispatch = true;
      }

    } else {
      Log.d("AlarmReceiver", "No plugin instance - caching pending dispatch");
      AlarmPlugin.pendingTriggerDispatch = true;
    }


    Intent alarmIntent = new Intent("io.ionic.starter.ALARM_TRIGGERED");
    context.sendBroadcast(alarmIntent);
  }


}
