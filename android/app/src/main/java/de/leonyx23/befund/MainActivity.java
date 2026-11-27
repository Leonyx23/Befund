package de.leonyx23.befund;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import org.json.JSONArray;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.regex.Pattern;

/**
 * Shows the Befundbögen page from the app's assets and saves blank copies of
 * the Word forms to Downloads/Befundbögen, from where they open in Word or are shared.
 */
public class MainActivity extends Activity {

    private static final String DOCX =
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
    private static final String FOLDER = Environment.DIRECTORY_DOWNLOADS + "/Befundbögen";
    private static final Pattern SLUG = Pattern.compile("^[a-z0-9-]+$");

    private WebView web;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        web = new WebView(this);
        setContentView(web);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);

        web.addJavascriptInterface(new Bridge(), "BefundApp");
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                String scheme = uri.getScheme();
                if ("http".equals(scheme) || "https".equals(scheme)) {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, uri));
                    } catch (ActivityNotFoundException ignored) {
                        // no browser installed
                    }
                    return true;
                }
                return false;
            }
        });

        if (savedInstanceState != null) {
            web.restoreState(savedInstanceState);
        } else {
            web.loadUrl("file:///android_asset/index.html");
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        web.saveState(outState);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        web.evaluateJavascript("window.befundBack ? window.befundBack() : false", value -> {
            if (!"true".equals(value)) {
                MainActivity.super.onBackPressed();
            }
        });
    }

    /** Copies one form from the assets into Downloads/Befundbögen and returns its uri. */
    private Uri saveToDownloads(String slug, String fileName) throws IOException {
        ContentResolver resolver = getContentResolver();
        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
        values.put(MediaStore.MediaColumns.MIME_TYPE, DOCX);
        values.put(MediaStore.MediaColumns.RELATIVE_PATH, FOLDER);
        values.put(MediaStore.MediaColumns.IS_PENDING, 1);
        Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
        if (uri == null) throw new IOException("insert failed");
        try (InputStream in = getAssets().open("files/" + slug + ".docx");
             OutputStream out = resolver.openOutputStream(uri)) {
            if (out == null) throw new IOException("no output stream");
            byte[] buf = new byte[16384];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        } catch (IOException e) {
            resolver.delete(uri, null, null);
            throw e;
        }
        values.clear();
        values.put(MediaStore.MediaColumns.IS_PENDING, 0);
        resolver.update(uri, values, null, null);
        return uri;
    }

    private void openInEditor(Uri uri) {
        Intent view = new Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, DOCX)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        try {
            startActivity(Intent.createChooser(view, "Öffnen mit"));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "Keine App für Word-Dateien gefunden. Installiere z. B. Microsoft Word.", Toast.LENGTH_LONG).show();
        }
    }

    private void share(Uri uri, String fileName) {
        Intent send = new Intent(Intent.ACTION_SEND)
                .setType(DOCX)
                .putExtra(Intent.EXTRA_STREAM, uri)
                .putExtra(Intent.EXTRA_SUBJECT, fileName)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(Intent.createChooser(send, "Formular teilen"));
    }

    private static String cleanName(String name) {
        String n = name == null ? "Formular" : name.replaceAll("[\\\\/:*?\"<>|]", "-").trim();
        if (n.isEmpty()) n = "Formular";
        return n.toLowerCase().endsWith(".docx") ? n : n + ".docx";
    }

    /** Methods the page calls as window.BefundApp.*. They run off the UI thread. */
    private class Bridge {

        @JavascriptInterface
        public void save(String slug, String fileName) {
            if (slug == null || !SLUG.matcher(slug).matches()) return;
            String name = cleanName(fileName);
            try {
                Uri uri = saveToDownloads(slug, name);
                runOnUiThread(() -> new AlertDialog.Builder(MainActivity.this)
                        .setTitle(name)
                        .setMessage("Gespeichert unter Downloads/Befundbögen. Jetzt ausfüllen oder direkt weiterleiten?")
                        .setPositiveButton("Öffnen", (d, w) -> openInEditor(uri))
                        .setNeutralButton("Teilen", (d, w) -> share(uri, name))
                        .setNegativeButton("Schließen", null)
                        .show());
            } catch (IOException e) {
                runOnUiThread(() -> Toast.makeText(MainActivity.this,
                        "Speichern hat nicht geklappt.", Toast.LENGTH_LONG).show());
            }
        }

        @JavascriptInterface
        public void saveAll(String json) {
            int saved = 0;
            int total = 0;
            try {
                JSONArray all = new JSONArray(json);
                total = all.length();
                for (int i = 0; i < all.length(); i++) {
                    JSONArray item = all.getJSONArray(i);
                    String slug = item.getString(0);
                    if (!SLUG.matcher(slug).matches()) continue;
                    try {
                        saveToDownloads(slug, cleanName(item.getString(1)));
                        saved++;
                    } catch (IOException ignored) {
                        // count only what was written
                    }
                }
            } catch (Exception ignored) {
                // malformed list: report what was saved
            }
            final int ok = saved;
            final int of = total;
            runOnUiThread(() -> new AlertDialog.Builder(MainActivity.this)
                    .setTitle(ok == of ? "Alle Formulare gespeichert" : "Teilweise gespeichert")
                    .setMessage(ok + " von " + of + " Formularen liegen jetzt unter Downloads/Befundbögen.")
                    .setPositiveButton("OK", null)
                    .show());
        }
    }
}
