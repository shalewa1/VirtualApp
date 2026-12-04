package com.virtualapppubg.client.stub;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

public class ShortcutHandleActivity extends Activity {
    private Intent getTargetIntent() {
        Intent intent = getIntent();
        if (intent == null) {
            return null;
        }
        try {
            Intent intent2 = (Intent) intent.getParcelableExtra("V.Extra.TargetIntent");
            String stringExtra = intent.getStringExtra("V.Extra.TargetUri");
            if (stringExtra != null) {
                return Intent.parseUri(stringExtra, 0);
            }
            if (intent2 != null) {
                return intent2;
            }
            return null;
        } catch (Exception unused) {
            return null;
        }
    }

    @Override // android.app.Activity
    public void onCreate(Bundle bundle) {
        Intent targetIntent;
        super.onCreate(bundle);
        Intent intent = getIntent();
        if (intent == null || (targetIntent = getTargetIntent()) == null) {
            return;
        }
        targetIntent.putExtras(intent);
        targetIntent.setSelector(null);
        try {
            startActivity(targetIntent);
        } catch (Throwable unused) {
        }
        finish();
    }
}
