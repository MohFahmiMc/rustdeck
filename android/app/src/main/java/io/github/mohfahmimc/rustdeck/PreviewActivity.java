package io.github.mohfahmimc.rustdeck;

import android.app.Activity;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.webkit.*;
import android.widget.*;

public class PreviewActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        WebView web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.setWebViewClient(new WebViewClient());
        EditText url = new EditText(this);
        url.setSingleLine(true);
        url.setText("http://localhost:8080");
        url.setImeOptions(EditorInfo.IME_ACTION_GO);
        url.setOnEditorActionListener((v, a, e) -> {
            web.loadUrl(url.getText().toString());
            return true;
        });
        Button reload = new Button(this);
        reload.setText("↻");
        reload.setOnClickListener(v -> web.reload());
        LinearLayout top = new LinearLayout(this);
        top.addView(url, new LinearLayout.LayoutParams(0, -2, 1));
        top.addView(reload);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setFitsSystemWindows(true);
        page.addView(top);
        page.addView(web, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(page);
        web.loadUrl(url.getText().toString());
    }
}
