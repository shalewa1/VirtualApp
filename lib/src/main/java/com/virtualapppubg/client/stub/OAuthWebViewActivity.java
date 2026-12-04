package com.virtualapppubg.client.stub;

import android.R;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.virtualapppubg.client.core.VirtualCore;
import java.util.Locale;
import java.util.Objects;

public class OAuthWebViewActivity extends Activity {
    public static final String EXTRA_CALLER_PKG = "virtualapppubg_caller_pkg";
    public static final String EXTRA_URL = "url";
    private static final String TAG = "VIRTUALAPPPUBG_AUTH";
    private String callerPkg;
    private boolean delivered;
    private TextView hostView;
    private ProgressBar progress;
    private TextView titleView;
    private WebView webView;

    private View buildUi() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setBackgroundColor(-1);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout2.setBackgroundColor(-920588);
        linearLayout2.setPadding(dp(4), 0, dp(12), 0);
        TextView textView = new TextView(this);
        textView.setText("✕");
        textView.setTextSize(2, 18.0f);
        textView.setTextColor(-12828605);
        textView.setGravity(17);
        textView.setOnClickListener(new View.OnClickListener() { // from class: com.virtualapppubg.client.stub.OAuthWebViewActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                OAuthWebViewActivity.this.finish();
            }
        });
        linearLayout2.addView(textView, new LinearLayout.LayoutParams(dp(48), dp(48)));
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        TextView textView2 = new TextView(this);
        this.titleView = textView2;
        textView2.setTextSize(2, 14.0f);
        this.titleView.setTextColor(-14671580);
        this.titleView.setTypeface(Typeface.DEFAULT_BOLD);
        this.titleView.setSingleLine(true);
        TextView textView3 = this.titleView;
        TextUtils.TruncateAt truncateAt = TextUtils.TruncateAt.END;
        textView3.setEllipsize(truncateAt);
        TextView textView4 = new TextView(this);
        this.hostView = textView4;
        textView4.setTextSize(2, 12.0f);
        this.hostView.setTextColor(-10525848);
        this.hostView.setSingleLine(true);
        this.hostView.setEllipsize(truncateAt);
        linearLayout3.addView(this.titleView);
        linearLayout3.addView(this.hostView);
        linearLayout2.addView(linearLayout3, new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, dp(48)));
        FrameLayout frameLayout = new FrameLayout(this);
        WebView webView = new WebView(this);
        this.webView = webView;
        frameLayout.addView(webView, new FrameLayout.LayoutParams(-1, -1));
        ProgressBar progressBar = new ProgressBar(this, null, R.attr.progressBarStyleHorizontal);
        this.progress = progressBar;
        progressBar.setMax(100);
        frameLayout.addView(this.progress, new FrameLayout.LayoutParams(-1, dp(3), 48));
        linearLayout.addView(frameLayout, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        return linearLayout;
    }

    private String chromeLikeUserAgent() {
        String defaultUserAgent;
        try {
            defaultUserAgent = WebSettings.getDefaultUserAgent(this);
        } catch (Throwable unused) {
            defaultUserAgent = null;
        }
        if (defaultUserAgent != null && defaultUserAgent.length() != 0) {
            return defaultUserAgent.replace("; wv)", ")").replace(" wv)", ")").replace(" Version/4.0", "");
        }
        StringBuilder sb = new StringBuilder("Mozilla/5.0 (Linux; Android ");
        sb.append(Build.VERSION.RELEASE);
        sb.append("; ");
        return sb.append(Build.MODEL).append(") AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36").toString();
    }

    private void configureWebView() {
        WebSettings settings = this.webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setBuiltInZoomControls(false);
        settings.setSupportMultipleWindows(false);
        settings.setJavaScriptCanOpenWindowsAutomatically(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setMixedContentMode(1);
        settings.setUserAgentString(chromeLikeUserAgent());
        CookieManager cookieManager = CookieManager.getInstance();
        cookieManager.setAcceptCookie(true);
        try {
            cookieManager.setAcceptThirdPartyCookies(this.webView, true);
        } catch (Throwable unused) {
        }
        this.webView.setWebViewClient(new WebViewClient() { // from class: com.virtualapppubg.client.stub.OAuthWebViewActivity.2
            @Override // android.webkit.WebViewClient
            public void onPageFinished(WebView webView, String str) {
                OAuthWebViewActivity.this.progress.setVisibility(8);
                try {
                    CookieManager.getInstance().flush();
                } catch (Throwable unused2) {
                }
            }

            @Override // android.webkit.WebViewClient
            public void onPageStarted(WebView webView, String str, Bitmap bitmap) {
                OAuthWebViewActivity.this.updateHeader(str);
                OAuthWebViewActivity.this.progress.setVisibility(0);
            }

            @Override // android.webkit.WebViewClient
            public boolean shouldOverrideUrlLoading(WebView webView, String str) {
                return OAuthWebViewActivity.this.handleNavigation(str);
            }
        });
        this.webView.setWebChromeClient(new WebChromeClient() { // from class: com.virtualapppubg.client.stub.OAuthWebViewActivity.3
            @Override // android.webkit.WebChromeClient
            public void onCloseWindow(WebView webView) {
                OAuthWebViewActivity.this.finish();
            }

            @Override // android.webkit.WebChromeClient
            public void onProgressChanged(WebView webView, int i) {
                if (OAuthWebViewActivity.this.progress != null) {
                    OAuthWebViewActivity.this.progress.setProgress(i);
                }
            }

            @Override // android.webkit.WebChromeClient
            public void onReceivedTitle(WebView webView, String str) {
                if (OAuthWebViewActivity.this.titleView != null) {
                    TextView textView = OAuthWebViewActivity.this.titleView;
                    if (str == null) {
                        str = "";
                    }
                    textView.setText(str);
                }
            }
        });
    }

    private boolean deliverToVirtualApp(Intent intent, boolean z) {
        String[] strArr;
        if (this.delivered) {
            return true;
        }
        try {
            Intent intent2 = new Intent(intent);
            intent2.setComponent(null);
            intent2.setSelector(null);
            intent2.setFlags(0);
            if (intent2.getAction() == null) {
                intent2.setAction("android.intent.action.VIEW");
            }
            intent2.addCategory("android.intent.category.BROWSABLE");
            VirtualCore core = VirtualCore.getCore();
            if (z) {
                strArr = new String[]{this.callerPkg};
            } else {
                String[] strArr2 = new String[2];
                strArr2[0] = intent2.getPackage() != null ? intent2.getPackage() : this.callerPkg;
                strArr2[1] = null;
                strArr = strArr2;
            }
            for (String str : strArr) {
                if (z && str == null) {
                    break;
                }
                Intent intent3 = new Intent(intent2);
                intent3.setPackage(str);
                ActivityInfo activityInfoResolveActivityInfo = core.resolveActivityInfo(intent3);
                if (activityInfoResolveActivityInfo != null && core.isAppInstalled(activityInfoResolveActivityInfo.packageName) && !isEngineOrGoogleSystemPkg(activityInfoResolveActivityInfo.packageName) && (!z || activityInfoResolveActivityInfo.packageName.equals(this.callerPkg))) {
                    final Intent intent4 = new Intent(intent2);
                    intent4.setPackage(activityInfoResolveActivityInfo.packageName);
                    intent4.addFlags(805306368);
                    this.delivered = true;
                    Objects.toString(intent4.getData());
                    try {
                        this.webView.stopLoading();
                    } catch (Throwable unused) {
                    }
                    new Handler(Looper.getMainLooper()).post(new Runnable() { // from class: com.virtualapppubg.client.stub.OAuthWebViewActivity.4
                        @Override // java.lang.Runnable
                        public void run() {
                            try {
                                VirtualCore.getCore().getContext().startActivity(intent4);
                            } catch (Throwable th) {
                                Log.e(OAuthWebViewActivity.TAG, "Failed to deliver redirect to virtual app", th);
                            }
                            OAuthWebViewActivity.this.finish();
                        }
                    });
                    return true;
                }
            }
        } catch (Throwable th) {
            Log.e(TAG, "deliverToVirtualApp failed", th);
        }
        return false;
    }

    private int dp(int i) {
        return (int) TypedValue.applyDimension(1, i, getResources().getDisplayMetrics());
    }

    
    public boolean handleNavigation(String str) {
        if (str == null) {
            return true;
        }
        Uri uri = Uri.parse(str);
        String lowerCase = uri.getScheme() != null ? uri.getScheme().toLowerCase(Locale.ROOT) : "";
        if ("about".equals(lowerCase) || "javascript".equals(lowerCase) || "data".equals(lowerCase) || "blob".equals(lowerCase)) {
            return false;
        }
        if ("http".equals(lowerCase) || "https".equals(lowerCase)) {
            return deliverToVirtualApp(new Intent("android.intent.action.VIEW", uri), true);
        }
        if (!"intent".equals(lowerCase)) {
            if (!"file".equals(lowerCase) && !"content".equals(lowerCase) && !deliverToVirtualApp(new Intent("android.intent.action.VIEW", uri), false)) {
                Log.w(TAG, "No virtual app handles redirect scheme: " + lowerCase);
            }
            return true;
        }
        try {
            Intent uri2 = Intent.parseUri(str, 1);
            if (deliverToVirtualApp(uri2, false)) {
                return true;
            }
            String stringExtra = uri2.getStringExtra("browser_fallback_url");
            if (isWebUrl(stringExtra)) {
                this.webView.loadUrl(stringExtra);
            }
        } catch (Throwable th) {
            Log.w(TAG, "bad intent: url", th);
        }
        return true;
    }

    private static boolean isEngineOrGoogleSystemPkg(String str) {
        return "com.google.android.gms".equals(str) || "com.android.vending".equals(str) || "com.google.android.gsf".equals(str) || "com.google.android.gsf.login".equals(str);
    }

    private static boolean isWebUrl(String str) {
        if (str == null) {
            return false;
        }
        String lowerCase = str.toLowerCase(Locale.ROOT);
        return lowerCase.startsWith("http://") || lowerCase.startsWith("https://");
    }

    
    public void updateHeader(String str) {
        try {
            Uri uri = Uri.parse(str);
            String host = uri.getHost() != null ? uri.getHost() : "";
            TextView textView = this.hostView;
            StringBuilder sb = new StringBuilder();
            sb.append("https".equalsIgnoreCase(uri.getScheme()) ? "🔒 " : "");
            sb.append(host);
            textView.setText(sb.toString());
        } catch (Throwable unused) {
        }
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        WebView webView = this.webView;
        if (webView == null || !webView.canGoBack()) {
            super.onBackPressed();
        } else {
            this.webView.goBack();
        }
    }

    @Override // android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        Intent intent = getIntent();
        String stringExtra = intent != null ? intent.getStringExtra(EXTRA_URL) : null;
        if (stringExtra == null && intent != null && intent.getData() != null) {
            stringExtra = intent.getData().toString();
        }
        if (stringExtra == null || stringExtra.trim().isEmpty() || !isWebUrl(stringExtra)) {
            stringExtra = "https://www.google.com";
        }
        this.callerPkg = intent != null ? intent.getStringExtra(EXTRA_CALLER_PKG) : null;
        setContentView(buildUi());
        configureWebView();
        updateHeader(stringExtra);
        if (bundle != null) {
            this.webView.restoreState(bundle);
        } else {
            this.webView.loadUrl(stringExtra);
        }
    }

    @Override // android.app.Activity
    public void onDestroy() {
        final WebView webView = this.webView;
        this.webView = null;
        if (webView != null) {
            try {
                webView.stopLoading();
                webView.setWebViewClient(new WebViewClient());
                webView.setWebChromeClient(null);
                webView.loadUrl("about:blank");
            } catch (Throwable unused) {
            }
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.virtualapppubg.client.stub.OAuthWebViewActivity.5
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        ViewGroup viewGroup = (ViewGroup) webView.getParent();
                        if (viewGroup != null) {
                            viewGroup.removeView(webView);
                        }
                        webView.destroy();
                    } catch (Throwable unused2) {
                    }
                }
            }, 600L);
        }
        super.onDestroy();
    }

    @Override // android.app.Activity
    public void onSaveInstanceState(Bundle bundle) {
        super.onSaveInstanceState(bundle);
        WebView webView = this.webView;
        if (webView != null) {
            webView.saveState(bundle);
        }
    }
}
