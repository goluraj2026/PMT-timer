package com.suvidha.sbpdcl;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.Toast;

public class MainActivity extends Activity {

    private static final String SBPDCL_URL = "https://www.sbpdcl.co.in/";
    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // iPhone (iOS) जैसा साफ़ लाइट स्टेटस बार और डार्क आइकन
        Window window = getWindow();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(Color.parseColor("#F2F2F7"));
            window.setNavigationBarColor(Color.parseColor("#F2F2F7"));
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            int flags = window.getDecorView().getSystemUiVisibility();
            flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
            window.getDecorView().setSystemUiVisibility(flags);
        }

        // फुल-स्क्रीन कंटेनर (कोई Chrome बार, टैब, हेडर या लोडिंग लाइन नहीं)
        FrameLayout root = new FrameLayout(this);
        root.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
        ));
        root.setBackgroundColor(Color.parseColor("#F2F2F7"));

        // मुख्य WebView
        webView = new WebView(this);
        webView.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
        ));
        webView.setBackgroundColor(Color.parseColor("#F2F2F7"));
        webView.setVerticalScrollBarEnabled(false);
        webView.setHorizontalScrollBarEnabled(false);

        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setDatabaseEnabled(true);
        webSettings.setLoadWithOverviewMode(true);
        webSettings.setUseWideViewPort(true);
        webSettings.setBuiltInZoomControls(true);
        webSettings.setDisplayZoomControls(false);
        webSettings.setSupportMultipleWindows(false);
        webSettings.setJavaScriptCanOpenWindowsAutomatically(true);
        webSettings.setCacheMode(WebSettings.LOAD_DEFAULT);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    return handleExternalUrl(request.getUrl().toString());
                }
                return false;
            }

            @SuppressWarnings("deprecation")
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return handleExternalUrl(url);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                injectIosStyle(view);
            }
        });

        root.addView(webView);
        setContentView(root);

        webView.loadUrl(SBPDCL_URL);
    }

    // वेबपेज में हल्का iOS (iPhone) जैसा स्मूद और गोल-किनारों वाला स्टाइल
    private void injectIosStyle(WebView view) {
        String css = ""
                + "html, body { -webkit-overflow-scrolling: touch; -webkit-font-smoothing: antialiased; }"
                + "button, input[type=submit], input[type=button], .btn { border-radius: 12px !important; }"
                + "input[type=text], input[type=password], input[type=number], select, textarea { border-radius: 10px !important; }"
                + "* { -webkit-tap-highlight-color: transparent; }";

        String js = "(function(){"
                + "if(document.getElementById('ios-soft-style')) return;"
                + "var style = document.createElement('style');"
                + "style.id = 'ios-soft-style';"
                + "style.innerHTML = \"" + css + "\";"
                + "document.head.appendChild(style);"
                + "})();";

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            view.evaluateJavascript(js, null);
        }
    }

    private boolean handleExternalUrl(String url) {
        if (url == null) return false;

        // सामान्य वेबसाइट पेज ऐप के अंदर ही खुलेंगे
        if (url.startsWith("http://") || url.startsWith("https://")) {
            return false;
        }

        if (url.startsWith("intent://")) {
            try {
                Intent intent = Intent.parseUri(url, Intent.URI_INTENT_SCHEME);
                intent.addCategory(Intent.CATEGORY_BROWSABLE);
                intent.setComponent(null);
                intent.setSelector(null);
                startActivity(intent);
                return true;
            } catch (Exception e) {
                Toast.makeText(this, "संबंधित ऐप उपलब्ध नहीं है", Toast.LENGTH_SHORT).show();
                return true;
            }
        }

        if (url.startsWith("upi://") || url.startsWith("phonepe://") ||
            url.startsWith("tez://") || url.startsWith("paytmmp://") ||
            url.startsWith("gpay://") || url.startsWith("tel:") ||
            url.startsWith("mailto:")) {
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                startActivity(intent);
                return true;
            } catch (Exception e) {
                Toast.makeText(this, "UPI या संबंधित ऐप उपलब्ध नहीं है", Toast.LENGTH_SHORT).show();
                return true;
            }
        }
        return false;
    }

    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
