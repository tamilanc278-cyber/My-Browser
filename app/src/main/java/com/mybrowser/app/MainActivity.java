package com.mybrowser.app;

import android.app.Activity;
import android.view.Gravity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.View;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.widget.*;
import android.webkit.*;
import android.content.SharedPreferences;
import android.graphics.Typeface;

public class MainActivity extends Activity {

    WebView webView;
    EditText addressBar;
    SharedPreferences prefs;

    int blue = Color.rgb(66, 133, 244);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences("browser", MODE_PRIVATE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);

        LinearLayout top = new LinearLayout(this);
        top.setPadding(10, 12, 10, 8);
        top.setGravity(Gravity.CENTER_VERTICAL);

        TextView logo = new TextView(this);
        logo.setText("🌐");
        logo.setTextSize(25);
        top.addView(logo);

        addressBar = new EditText(this);
        addressBar.setSingleLine(true);
        addressBar.setTextSize(14);
        addressBar.setHint("Search Google or enter URL");
        addressBar.setPadding(15, 5, 15, 5);
        addressBar.setBackgroundColor(Color.rgb(240, 243, 248));

        top.addView(addressBar,
            new LinearLayout.LayoutParams(0, 48, 1));

        Button go = new Button(this);
        go.setText("GO");
        top.addView(go);

        Button more = new Button(this);
        more.setText("\u22EE");
        top.addView(more);
        root.addView(top);

        LinearLayout controls = new LinearLayout(this);
        controls.setGravity(Gravity.CENTER);
        controls.setBackgroundColor(Color.rgb(245, 247, 250));

        Button back = new Button(this);
        back.setText("‹");
        controls.addView(back);

        Button forward = new Button(this);
        forward.setText("›");
        controls.addView(forward);

        Button refresh = new Button(this);
        refresh.setText("↻");
        controls.addView(refresh);

        Button bookmark = new Button(this);
        bookmark.setText("★");
        controls.addView(bookmark);


        webView = new WebView(this);

        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                addressBar.setText(url);
            }
        });

        root.addView(webView,
            new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

        setContentView(root);

        more.setOnClickListener(v -> {
            PopupMenu pm = new PopupMenu(this, more);
            pm.getMenu().add(0, 1, 0, "Back");
            pm.getMenu().add(0, 2, 1, "Forward");
            pm.getMenu().add(0, 3, 2, "Refresh");
            pm.getMenu().add(0, 4, 3, "Bookmark");
            pm.setOnMenuItemClickListener(item -> {
                int id = item.getItemId();
                if (id == 1) back.performClick();
                else if (id == 2) forward.performClick();
                else if (id == 3) refresh.performClick();
                else if (id == 4) bookmark.performClick();
                return true;
            });
            pm.show();
        });

        go.setOnClickListener(v -> search());

        addressBar.setOnEditorActionListener((v, action, event) -> {
            if (action == EditorInfo.IME_ACTION_GO ||
                action == EditorInfo.IME_ACTION_DONE ||
                (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                search();
                return true;
            }
            return false;
        });

        back.setOnClickListener(v -> {
            if (webView.canGoBack()) webView.goBack();
        });

        forward.setOnClickListener(v -> {
            if (webView.canGoForward()) webView.goForward();
        });

        refresh.setOnClickListener(v -> webView.reload());

        bookmark.setOnClickListener(v -> {
            String saved = prefs.getString("bookmark", "");
            String current = webView.getUrl();

            if (current != null) {
                prefs.edit().putString("bookmark", current).apply();
                Toast.makeText(this, "Bookmark Saved!", Toast.LENGTH_SHORT).show();
            } else if (!saved.isEmpty()) {
                webView.loadUrl(saved);
            }
        });

        webView.loadDataWithBaseURL(null, "<html><body style='background:#121212;color:#fff;display:flex;align-items:center;justify-content:center;height:100vh;margin:0;font-size:64px;font-family:sans-serif'>DHAYA</body></html>", "text/html", "UTF-8", null);
    }

    private void search() {
        String input = addressBar.getText().toString().trim();

        if (input.isEmpty()) return;

        if (input.contains(" ") ||
            (!input.contains(".") && !input.startsWith("http"))) {
            webView.loadUrl("https://www.google.com/search?q=" +
                android.net.Uri.encode(input));
        } else {
            if (!input.startsWith("http://") &&
                !input.startsWith("https://")) {
                input = "https://" + input;
            }
            webView.loadUrl(input);
        }
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
