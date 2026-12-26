package it.ilmister.carte;

import android.app.Activity;
import android.content.pm.ApplicationInfo;
import android.graphics.Color;
import android.graphics.Rect;
import android.os.Build;
import android.os.Bundle;
import android.view.Display;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.window.OnBackInvokedDispatcher;

import java.util.Collections;

/** Mostra il gioco (assets/www/index.html) a tutto schermo in una WebView. */
public class MainActivity extends Activity {
    private static final int BG = Color.parseColor("#edf1ee");
    private WebView web;
    private FrameLayout root;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Window w = getWindow();
        w.setStatusBarColor(BG);
        w.setNavigationBarColor(BG);

        root = new FrameLayout(this);
        root.setBackgroundColor(BG);

        web = new WebView(this);
        web.setBackgroundColor(BG);
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);   // niente alone quando si arriva in fondo
        web.setVerticalScrollBarEnabled(false);
        web.setHorizontalScrollBarEnabled(false);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);          // salvataggi di Carriera e partita in corso (localStorage)
        s.setAllowFileAccess(true);
        s.setMediaPlaybackRequiresUserGesture(false);  // effetti sonori
        s.setTextZoom(100);                    // ignora lo zoom del testo di sistema, che rompe l'impaginazione
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        s.setDisplayZoomControls(false);
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                return !"file".equals(r.getUrl().getScheme());   // il gioco non esce mai su Internet
            }
        });
        if ((getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0) {
            WebView.setWebContentsDebuggingEnabled(true);   // solo nella build di prova: chrome://inspect
        }
        // Da Android 15 è ogni vista a dire quanto deve correre: senza, a dito alzato si torna a 60 Hz e le animazioni scattano.
        if (Build.VERSION.SDK_INT >= 35) web.setRequestedFrameRate(View.REQUESTED_FRAME_RATE_CATEGORY_HIGH);
        web.addJavascriptInterface(new Telefono(), "Telefono");
        root.addView(web, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        setContentView(root);

        // Da Android 15 l'app disegna anche sotto barra di stato, barra di navigazione e notch:
        // teniamo il gioco nello spazio libero (e sopra la tastiera quando scrivi il nome della squadra).
        if (Build.VERSION.SDK_INT >= 30) {
            w.setDecorFitsSystemWindows(false);
            root.setOnApplyWindowInsetsListener((v, insets) -> {
                android.graphics.Insets i = insets.getInsets(WindowInsets.Type.systemBars()
                        | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
                v.setPadding(i.left, i.top, i.right, i.bottom);
                return WindowInsets.CONSUMED;
            });
        }

        // Tasto/gesto Indietro: lo gestisce il gioco (chiude pannelli, mette in pausa, torna al menu).
        if (Build.VERSION.SDK_INT >= 33) {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    OnBackInvokedDispatcher.PRIORITY_DEFAULT, this::handleBack);
        }

        barre(BG, true);

        if (savedInstanceState != null) web.restoreState(savedInstanceState);
        else web.loadUrl("file:///android_asset/www/index.html");
    }

    /** Il gioco (tema.js) dice di che colore sono le barre di sistema: chiare di giorno, scure di notte. */
    private final class Telefono {
        @JavascriptInterface
        public void barre(String colore, boolean chiaro) {
            final int c;
            try { c = Color.parseColor(colore); } catch (IllegalArgumentException e) { return; }
            runOnUiThread(() -> MainActivity.this.barre(c, chiaro));
        }

        /** Durante lo sbusto si chiede allo schermo la frequenza più alta (120 Hz dove c'è); poi si torna a quella normale. */
        @JavascriptInterface
        public void fluido(boolean si) { runOnUiThread(() -> MainActivity.this.fluido(si)); }

        /** Fascia (alta 180 dp, centrata su y) in cui strisciare dal bordo strappa la bustina invece di tornare indietro; y &lt; 0 la toglie. */
        @JavascriptInterface
        public void bordi(int y) { runOnUiThread(() -> MainActivity.this.bordi(y)); }
    }

    @SuppressWarnings("deprecation")
    private void barre(int colore, boolean chiaro) {
        Window w = getWindow();
        w.setStatusBarColor(colore);
        w.setNavigationBarColor(colore);
        root.setBackgroundColor(colore);
        web.setBackgroundColor(colore);
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController ic = w.getInsetsController();
            int m = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            if (ic != null) ic.setSystemBarsAppearance(chiaro ? m : 0, m);
        } else {
            w.getDecorView().setSystemUiVisibility(chiaro
                    ? View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR : 0);
        }
    }

    @SuppressWarnings("deprecation")
    private void fluido(boolean si) {
        Display d = getWindowManager().getDefaultDisplay();
        Display.Mode ora = d.getMode();
        float hz = 0;   // 0 = decide il telefono
        if (si) for (Display.Mode m : d.getSupportedModes())
            if (m.getPhysicalWidth() == ora.getPhysicalWidth() && m.getPhysicalHeight() == ora.getPhysicalHeight())
                hz = Math.max(hz, m.getRefreshRate());
        WindowManager.LayoutParams p = getWindow().getAttributes();
        if (p.preferredRefreshRate == hz) return;
        p.preferredRefreshRate = hz;
        getWindow().setAttributes(p);
    }

    private void bordi(int y) {
        if (Build.VERSION.SDK_INT < 29) return;
        float k = getResources().getDisplayMetrics().density;
        web.setSystemGestureExclusionRects(y < 0 ? Collections.emptyList()
                : Collections.singletonList(new Rect(0, Math.max(0, (int) ((y - 90) * k)), web.getWidth(), (int) ((y + 90) * k))));
    }

    private void handleBack() {
        web.evaluateJavascript(
            "(function(){try{return window.appBack?appBack():'exit'}catch(e){return 'exit'}})()",
            r -> { if ("\"exit\"".equals(r)) moveTaskToBack(true); });
    }

    @SuppressWarnings("deprecation")
    @Override
    public void onBackPressed() { handleBack(); }   // Android 8–12

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        web.saveState(outState);
    }

    @Override
    protected void onPause() { super.onPause(); web.onPause(); }

    @Override
    protected void onResume() { super.onResume(); web.onResume(); }
}
