package com.sawadeazam.app;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;
import android.widget.TextView;

/* Opens an admin-added web game or page inside the app: own title bar, no address bar, no access to app functions. */
public class WebActivity extends Activity {
  private WebView web;

  @Override
  public void onCreate(Bundle state) {
    super.onCreate(state);
    String url = getIntent().getStringExtra("url");
    if (url == null || !url.startsWith("https://")) { finish(); return; }
    float d = getResources().getDisplayMetrics().density;

    LinearLayout root = new LinearLayout(this);
    root.setOrientation(LinearLayout.VERTICAL);
    root.setFitsSystemWindows(true);
    root.setBackgroundColor(Color.parseColor("#0B231D"));

    LinearLayout bar = new LinearLayout(this);
    bar.setGravity(Gravity.CENTER_VERTICAL);
    TextView back = new TextView(this);
    back.setText("\u2190");
    back.setTextSize(24);
    back.setTextColor(Color.parseColor("#F3DFAA"));
    back.setPadding((int) (16 * d), (int) (8 * d), (int) (16 * d), (int) (8 * d));
    back.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { finish(); } });
    TextView title = new TextView(this);
    title.setText(getIntent().getStringExtra("title"));
    title.setTextSize(18);
    title.setTextColor(Color.parseColor("#F3DFAA"));
    title.setSingleLine(true);
    bar.addView(back);
    bar.addView(title);
    root.addView(bar);

    web = new WebView(this);
    web.getSettings().setJavaScriptEnabled(true);
    web.getSettings().setDomStorageEnabled(true);
    web.getSettings().setMediaPlaybackRequiresUserGesture(false);
    web.getSettings().setAllowFileAccess(false);
    web.setWebChromeClient(new WebChromeClient());
    web.setWebViewClient(new WebViewClient() {
      @Override
      public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
        return !"https".equals(r.getUrl().getScheme());
      }
    });
    root.addView(web, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
    setContentView(root);
    web.loadUrl(url);
  }

  @Override
  public void onBackPressed() {
    if (web != null && web.canGoBack()) web.goBack(); else super.onBackPressed();
  }

  @Override
  protected void onPause() { super.onPause(); if (web != null) web.onPause(); }

  @Override
  protected void onResume() { super.onResume(); if (web != null) web.onResume(); }

  @Override
  protected void onDestroy() { if (web != null) web.destroy(); super.onDestroy(); }
}
