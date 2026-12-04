package com.virtualapppubg.client.stub;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import com.virtualapppubg.client.hook.patchs.am.HCallbackHook;
import com.virtualapppubg.internal.o2.c;
import com.virtualapppubg.internal.t2.b;

public abstract class StubActivity extends Activity {
    private static final boolean DEBUG = false;

    public static class C0 extends StubActivity {
    }

    public static class C0_ extends StubActivity {
    }

    public static class C1 extends StubActivity {
    }

    public static class C10 extends StubActivity {
    }

    public static class C10_ extends StubActivity {
    }

    public static class C11 extends StubActivity {
    }

    public static class C11_ extends StubActivity {
    }

    public static class C12 extends StubActivity {
    }

    public static class C12_ extends StubActivity {
    }

    public static class C13 extends StubActivity {
    }

    public static class C13_ extends StubActivity {
    }

    public static class C14 extends StubActivity {
    }

    public static class C14_ extends StubActivity {
    }

    public static class C15 extends StubActivity {
    }

    public static class C15_ extends StubActivity {
    }

    public static class C1_ extends StubActivity {
    }

    public static class C2 extends StubActivity {
    }

    public static class C2_ extends StubActivity {
    }

    public static class C3 extends StubActivity {
    }

    public static class C3_ extends StubActivity {
    }

    public static class C4 extends StubActivity {
    }

    public static class C4_ extends StubActivity {
    }

    public static class C5 extends StubActivity {
    }

    public static class C5_ extends StubActivity {
    }

    public static class C6 extends StubActivity {
    }

    public static class C6_ extends StubActivity {
    }

    public static class C7 extends StubActivity {
    }

    public static class C7_ extends StubActivity {
    }

    public static class C8 extends StubActivity {
    }

    public static class C8_ extends StubActivity {
    }

    public static class C9 extends StubActivity {
    }

    public static class C9_ extends StubActivity {
    }

    @Override // android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        Intent intent = (Intent) getIntent().getParcelableExtra("V.Extra.TargetIntent");
        if (intent != null) {
            intent.addFlags(65536);
            try {
                b bVar = (b) c.a.a.get(HCallbackHook.class);
                if (bVar != null && bVar.isEnvBad()) {
                    bVar.inject();
                }
            } catch (Throwable unused) {
            }
            overridePendingTransition(0, 0);
            startActivity(intent);
        }
        finish();
    }
}
