package com.virtualapppubg.client.stub;

import android.R;
import android.app.Notification;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.net.Uri;
import android.os.Build;
import android.util.Log;
import com.virtualapppubg.internal.x2.b;

public class KeepService extends b {
    private static final String CHANNEL_ID = "virtualapppubg_keep_service";
    private static final int NOTIF_ID = 1001;

    private void handlePendingIntent(Intent intent) {
        int intExtra = intent.getIntExtra("V.Extra.Flags", -1);
        Intent intent2 = (Intent) intent.getParcelableExtra("V.Extra.Intent");
        if (intent2 == null) {
            return;
        }
        try {
            if (intExtra == 2) {
                intent2.addFlags(268435456);
                startActivity(intent2);
            } else if (intExtra != 4) {
            } else {
                startService(intent2);
            }
        } catch (Throwable unused) {
        }
    }

    public static void startup(Context context) {
        if (context == null) {
            return;
        }
        try {
            try {
                Intent intent = new Intent(context, (Class<?>) KeepService.class);
                if (Build.VERSION.SDK_INT >= 26) {
                    try {
                        Context.class.getMethod("startForegroundService", Intent.class).invoke(context, intent);
                        return;
                    } catch (Throwable unused) {
                    }
                }
                context.startService(intent);
            } catch (Throwable unused2) {
            }
        } catch (Throwable unused3) {
            context.startService(new Intent(context, (Class<?>) KeepService.class));
        }
    }

    @Override // android.app.Service
    public void onCreate() {
        Notification.Builder builder;
        super.onCreate();
        try {
            if (Build.VERSION.SDK_INT >= 26) {
                try {
                    Object systemService = getSystemService("notification");
                    if (systemService != null) {
                        Class<?> cls = Class.forName("android.app.NotificationChannel");
                        Object objNewInstance = cls.getConstructor(String.class, CharSequence.class, Integer.TYPE).newInstance(CHANNEL_ID, "Virtualapppubg Engine Service", 2);
                        cls.getMethod("setShowBadge", Boolean.TYPE).invoke(objNewInstance, Boolean.FALSE);
                        cls.getMethod("setSound", Uri.class, AudioAttributes.class).invoke(objNewInstance, null, null);
                        systemService.getClass().getMethod("createNotificationChannel", cls).invoke(systemService, objNewInstance);
                    }
                } catch (Throwable unused) {
                }
            }
            int i = (getApplicationInfo() == null || getApplicationInfo().icon == 0) ? R.drawable.stat_notify_sync : getApplicationInfo().icon;
            if (Build.VERSION.SDK_INT >= 26) {
                try {
                    builder = (Notification.Builder) Notification.Builder.class.getConstructor(Context.class, String.class).newInstance(this, CHANNEL_ID);
                } catch (Throwable unused2) {
                    builder = new Notification.Builder(this);
                }
            } else {
                builder = new Notification.Builder(this);
            }
            builder.setContentTitle("Virtualapppubg Engine").setContentText("Running virtual environment").setSmallIcon(i).setOngoing(true);
            try {
                Notification.Builder.class.getMethod("setPriority", Integer.TYPE).invoke(builder, -1);
            } catch (Throwable unused3) {
            }
            startForeground(NOTIF_ID, builder.build());
        } catch (Throwable th) {
            Log.e("KeepService", "startForeground failed: " + th);
        }
    }

    @Override // android.app.Service
    public void onDestroy() {
        super.onDestroy();
        try {
            startup(this);
        } catch (Throwable unused) {
        }
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int i, int i2) {
        if (intent == null || intent.getIntExtra("V.Extra.What", -1) != 5) {
            return 1;
        }
        handlePendingIntent(intent);
        return 1;
    }
}
