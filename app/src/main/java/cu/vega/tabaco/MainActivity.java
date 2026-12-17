package cu.vega.tabaco;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.webkit.GeolocationPermissions;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.PermissionRequest;
import android.content.pm.PackageManager;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

/**
 * VegaTabaco — Registro del cultivo de tabaco (Cuba).
 * Envuelve la app web (assets/index.html) en un WebView nativo:
 * GPS, cámara, descargas y compartir funcionan a través de aquí.
 */
public class MainActivity extends AppCompatActivity {

    private WebView webView;
    private ValueCallback<Uri[]> filePickerCallback;
    private ActivityResultLauncher<String[]> permisoUbicacion;
    private ActivityResultLauncher<String> permisoCamara;
    private ActivityResultLauncher<Intent> resultadoFichero;
    private GeolocationPermissions.Callback geoCallbackPend;
    private String geoOrigenPend;

    private static final int UBICACION = 1;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // --- lanzadores de permisos ---
        permisoUbicacion = registerForActivityResult(
                new ActivityResultContracts.RequestMultiplePermissions(),
                res -> {
                    Boolean ok = res.containsValue(true);
                    if (geoCallbackPend != null) {
                        geoCallbackPend.invoke(geoOrigenPend, ok != null && ok, true);
                        geoCallbackPend = null;
                    }
                });
        permisoCamara = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                ok -> { /* la app web reintenta la captura */ });
        resultadoFichero = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                r -> {
                    if (filePickerCallback == null) return;
                    Uri[] uris = null;
                    if (r.getResultCode() == RESULT_OK && r.getData() != null && r.getData().getData() != null) {
                        uris = new Uri[]{ r.getData().getData() };
                    }
                    filePickerCallback.onReceiveValue(uris);
                    filePickerCallback = null;
                });

        webView = new WebView(this);
        setContentView(webView);

        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);          // localStorage: parcelas, diario, fotos
        s.setDatabaseEnabled(true);
        s.setGeolocationEnabled(true);         // GPS del teléfono
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setAllowFileAccess(true);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+: para <input type=file capture>
        }

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                // enlaces externos (Telegram, INSMET, Open-Meteo) → navegador
                if (url.startsWith("http://www.insmet.cu") || url.startsWith("https://t.me")) {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                    return true;
                }
                return false;
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            // GPS: el permiso Android se pide aquí
            @Override
            public void onGeolocationPermissionsShowPrompt(String origen,
                    GeolocationPermissions.Callback callback) {
                boolean concedido = ContextCompat.checkSelfPermission(MainActivity.this,
                        Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
                if (!concedido) {
                    geoCallbackPend = callback;
                    geoOrigenPend = origen;
                    permisoUbicacion.launch(new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION});
                } else {
                    callback.invoke(origen, true, true);
                }
            }

            // cámara / galería (fotos de las hojas y manchas)
            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback,
                    FileChooserParams params) {
                if (filePickerCallback != null) filePickerCallback.onReceiveValue(null);
                filePickerCallback = callback;
                Intent i = params.createIntent();
                i.addCategory(Intent.CATEGORY_OPENABLE);
                try {
                    resultadoFichero.launch(i);
                } catch (Exception e) {
                    filePickerCallback = null;
                    return false;
                }
                return true;
            }
        });

        // WebView transparente al tema de la app (verde vega)
        webView.setBackgroundColor(0xFF173420);

        if (savedInstanceState == null) {
            webView.loadUrl("file:///android_asset/index.html");
        } else {
            webView.restoreState(savedInstanceState);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        webView.saveState(out);
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }
}
