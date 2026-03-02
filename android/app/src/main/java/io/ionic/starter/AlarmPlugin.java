// File: AlarmPlugin.java
package io.ionic.starter;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.util.Log;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

@CapacitorPlugin(name = "AlarmPlugin")
public class AlarmPlugin extends Plugin {

  public static AlarmPlugin instance;
  public static boolean alarmActive = false;
  public static boolean alarmIsRinging = false;
  public static boolean pendingTriggerDispatch = false;


  @Override
  public void load() {
    instance = this;

    SharedPreferences prefs = getContext().getSharedPreferences("alarm_prefs", Context.MODE_PRIVATE);
    alarmActive = prefs.getBoolean("alarmActive", false);

    Log.d("AlarmPlugin", "v3=== Plugin loaded, alarmActive: " + alarmActive);

    // Defer event triggering slightly
    if (pendingTriggerDispatch  && getBridge() != null) {
      Log.d("AlarmPlugin", "Dispatching cached trigger event");
      pendingTriggerDispatch = false;

      getBridge().getActivity().runOnUiThread(() -> {
        new android.os.Handler().postDelayed(() -> {
          Log.d("AlarmPlugin", "Deferred alarmTriggered event from load()");
          String data = "{\"active\": true}";
          getBridge().triggerJSEvent("alarmTriggered", "window", data);
        }, 500);
      });
    }
  }

  @PluginMethod
  public void checkDispatchTrigger(PluginCall call) {
    if (pendingTriggerDispatch && getBridge() != null) {
      Log.d("AlarmPlugin", "Dispatching cached alarmTriggered from checkDispatchTrigger()");
      pendingTriggerDispatch = false;

      getBridge().getActivity().runOnUiThread(() -> {
        new android.os.Handler().postDelayed(() -> {
          String data = "{\"active\": true}";
          getBridge().triggerJSEvent("alarmTriggered", "window", data);
        }, 200);
      });
    }

    call.resolve(); // always resolve
  }



  @PluginMethod
  public void checkIfAlarmIsActive(PluginCall call) {
    JSObject ret = new JSObject();
    ret.put("active", alarmIsRinging);
    call.resolve(ret);
  }

  @PluginMethod
  public void stopAlarm(PluginCall call) {
    Context context = getContext();
    Intent intent = new Intent(context, AlarmService.class);
    context.stopService(intent);
    alarmActive = false;
    alarmIsRinging = false;
    SharedPreferences prefs = getContext().getSharedPreferences("alarm_prefs", Context.MODE_PRIVATE);
    prefs.edit().putBoolean("alarmActive", false).apply();
    call.resolve();
  }

  @PluginMethod
  public void setAlarm(PluginCall call) {
    Log.d("AlarmPlugin", "in setAlarm:" );

    long triggerTime = call.getLong("triggerTime");
    String audioPath = call.getString("audioPath");

    if (triggerTime == 0 || audioPath == null) {
      call.reject("Missing parameters");
      return;
    }

    Context context = getContext();
    Intent intent = new Intent(context, AlarmReceiver.class);
    intent.putExtra("audioPath", audioPath);

    PendingIntent pendingIntent = PendingIntent.getBroadcast(
      context,
      0,
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
    );

    AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
      alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
    } else {
      alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
    }

    call.resolve();
  }






}
