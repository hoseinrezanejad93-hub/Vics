package com.example.sitelookup;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.print.PrintAttributes;
import android.print.PrintManager;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import android.os.Handler;
import android.os.Looper;
import java.io.OutputStream;
import android.util.Base64;

public class MainActivity extends Activity {
    private WebView webView;
    private WebView printWebView;
    private ValueCallback<Uri[]> fileCallback;
    private byte[] pendingBytes;
    private String pendingMime = "application/octet-stream";
    private static final int PICK_FILE = 1001, SAVE_FILE = 1002;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        webView = new WebView(this);
        setContentView(webView);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        webView.addJavascriptInterface(new GonsiteBridge(), "GonsiteBridge");
        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (fileCallback != null) fileCallback.onReceiveValue(null);
                fileCallback = callback;
                Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                intent.setType("*/*");
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                startActivityForResult(Intent.createChooser(intent, "انتخاب فایل پشتیبان"), PICK_FILE);
                return true;
            }
        });
        webView.loadUrl("file:///android_asset/index.html");
    }

    private class GonsiteBridge {
        @JavascriptInterface public void saveFile(String name, String mime, String base64) {
            try {
                pendingBytes = Base64.decode(base64, Base64.DEFAULT);
                pendingMime = mime;
                runOnUiThread(() -> {
                    Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                    intent.addCategory(Intent.CATEGORY_OPENABLE);
                    intent.setType(mime);
                    intent.putExtra(Intent.EXTRA_TITLE, name);
                    startActivityForResult(intent, SAVE_FILE);
                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "خطا در آماده‌سازی فایل", Toast.LENGTH_LONG).show());
            }
        }
        @JavascriptInterface public void printHtml(String html) {
            runOnUiThread(() -> {
                try {
                    if (html == null || html.trim().isEmpty()) {
                        Toast.makeText(MainActivity.this, "گزارش برای چاپ خالی است", Toast.LENGTH_LONG).show();
                        return;
                    }
                    if (printWebView != null) {
                        try { printWebView.destroy(); } catch (Exception ignored) {}
                        printWebView = null;
                    }
                    printWebView = new WebView(MainActivity.this);
                    printWebView.setBackgroundColor(android.graphics.Color.WHITE);
                    WebSettings printSettings = printWebView.getSettings();
                    printSettings.setJavaScriptEnabled(false);
                    printSettings.setDomStorageEnabled(false);
                    printWebView.setWebViewClient(new WebViewClient() {
                        private boolean submitted = false;
                        @Override public void onPageFinished(WebView view, String url) {
                            if (submitted) return;
                            submitted = true;
                            view.post(() -> {
                                try {
                                    PrintManager manager = (PrintManager) getSystemService(PRINT_SERVICE);
                                    if (manager == null) throw new IllegalStateException("Print service unavailable");
                                    PrintAttributes attributes = new PrintAttributes.Builder()
                                        .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                                        .setResolution(new PrintAttributes.Resolution("gonasite", "Gonasite", 300, 300))
                                        .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                                        .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
                                        .build();
                                    manager.print("Gonasite-Report", view.createPrintDocumentAdapter("Gonasite Report"), attributes);
                                } catch (Exception e) {
                                    Toast.makeText(MainActivity.this, "خطا در شروع چاپ: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                }
                            });
                        }
                    });
                    printWebView.loadDataWithBaseURL("file:///android_asset/", html, "text/html", "UTF-8", null);
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "خطا در آماده‌سازی PDF/چاپ: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_FILE && fileCallback != null) {
            Uri[] result = resultCode == RESULT_OK && data != null ? new Uri[]{data.getData()} : null;
            fileCallback.onReceiveValue(result);
            fileCallback = null;
        } else if (requestCode == SAVE_FILE && resultCode == RESULT_OK && data != null && pendingBytes != null) {
            try (OutputStream out = getContentResolver().openOutputStream(data.getData())) {
                out.write(pendingBytes);
                Toast.makeText(this, "فایل ذخیره شد", Toast.LENGTH_LONG).show();
            } catch (Exception e) {
                Toast.makeText(this, "ذخیره فایل ناموفق بود", Toast.LENGTH_LONG).show();
            }
            pendingBytes = null;
        }
    }

    @Override public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }
}
