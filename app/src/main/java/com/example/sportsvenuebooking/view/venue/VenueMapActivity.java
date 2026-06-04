package com.example.sportsvenuebooking.view.venue;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.TextView;
import android.view.View;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.sportsvenuebooking.AppApplication;
import com.example.sportsvenuebooking.R;
import com.example.sportsvenuebooking.model.Venue;
import com.example.sportsvenuebooking.view.BaseActivity;

import java.util.List;
import java.util.Locale;

public class VenueMapActivity extends BaseActivity<Object> {

    public static final String EXTRA_VENUE_ID = "venueId";

    private static final int REQ_LOCATION = 1001;
    private static final String MAP_URL = "file:///android_asset/map/venue_map.html";

    private WebView webView;
    private TextView tvStatus;
    private TextView tvSelectedName;
    private TextView tvSelectedAddress;
    private TextView tvVenueCount;
    private Button btnOpenDetail;
    private Button btnRecenter;
    private Button btnReload;
    private View cvBottomInfo;

    private LocationManager locationManager;
    private LocationListener locationListener;
    private Location lastLocation;
    private String selectedVenueId;
    private Venue selectedVenue;
    private int venueCount;
    private boolean pageLoaded = false;

    @Override
    protected Object createPresenter() {
        return new Object();
    }

    @Override
    protected int getLayoutResId() {
        return R.layout.activity_venue_map;
    }

    @Override
    protected void initViews() {
        webView = findViewById(R.id.wv_map);
        tvStatus = findViewById(R.id.tv_map_status);
        tvSelectedName = findViewById(R.id.tv_map_selected_name);
        tvSelectedAddress = findViewById(R.id.tv_map_selected_address);
        tvVenueCount = findViewById(R.id.tv_map_venue_count);
        btnOpenDetail = findViewById(R.id.btn_map_open_detail);
        btnRecenter = findViewById(R.id.btn_map_recenter);
        btnReload = findViewById(R.id.btn_map_reload);
        cvBottomInfo = findViewById(R.id.cv_bottom_info);

        btnOpenDetail.setEnabled(false);
        btnOpenDetail.setAlpha(0.45f);

        btnOpenDetail.setOnClickListener(v -> openSelectedVenueDetail());
        btnRecenter.setOnClickListener(v -> recenterToCurrentLocation());
        if (btnReload != null) btnReload.setOnClickListener(v -> reloadMap());

        setupMap();
    }

    @Override
    protected void initData() {
        selectedVenueId = getIntent().getStringExtra(EXTRA_VENUE_ID);
        loadVenues();
        updateVenueCount();
        if (selectedVenueId != null) {
            updateSelectedVenue(findVenue(selectedVenueId));
        } else {
            tvSelectedName.setText(getString(R.string.map_selected_none));
            tvSelectedAddress.setText("");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (webView != null) webView.onResume();
        startLocationUpdates();
    }

    @Override
    protected void onPause() {
        stopLocationUpdates();
        if (webView != null) webView.onPause();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        stopLocationUpdates();
        if (webView != null) {
            webView.loadUrl("about:blank");
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_LOCATION) {
            if (hasLocationPermission()) {
                tvStatus.setText(R.string.map_status_ready);
                startLocationUpdates();
            } else {
                tvStatus.setText(R.string.map_status_no_permission);
            }
        }
    }

    private void setupMap() {
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setSupportZoom(false);
        settings.setBuiltInZoomControls(false);
        settings.setDisplayZoomControls(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        settings.setUserAgentString("Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36");

        webView.setBackgroundColor(0xFF0d131f);
        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {
                pageLoaded = false;
                tvStatus.setText(R.string.map_status_loading);
                if (btnReload != null) btnReload.setVisibility(Button.GONE);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                pageLoaded = true;
                tvStatus.setText(R.string.map_status_ready);
                injectVenues();
                if (selectedVenueId != null) focusSelectedVenue();
                if (lastLocation != null) pushLocationToMap(lastLocation);
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame()) {
                    pageLoaded = false;
                    tvStatus.setText(R.string.map_status_load_failed);
                    if (btnReload != null) btnReload.setVisibility(Button.VISIBLE);
                }
            }
        });
        webView.addJavascriptInterface(new MapBridge(), "MapBridge");
        webView.loadUrl(MAP_URL);
    }

    private void reloadMap() {
        pageLoaded = false;
        if (btnReload != null) btnReload.setVisibility(Button.GONE);
        tvStatus.setText(R.string.map_status_loading);
        if (webView != null) webView.reload();
    }

    private void loadVenues() {
        List<Venue> venues = AppApplication.getInstance().getDataSource().getVenues();
        venueCount = venues == null ? 0 : venues.size();
    }

    private void updateVenueCount() {
        tvVenueCount.setText(String.format(Locale.getDefault(), "%s %d",
                getString(R.string.map_venues_count), venueCount));
    }

    private void injectVenues() {
        if (webView == null) return;
        List<Venue> venues = AppApplication.getInstance().getDataSource().getVenues();
        StringBuilder json = new StringBuilder("[");
        if (venues != null) {
            boolean first = true;
            for (Venue venue : venues) {
                if (venue == null) continue;
                if (!first) json.append(",");
                first = false;
                json.append("{")
                    .append("\"id\":\"").append(escJson(venue.getId())).append("\",")
                    .append("\"name\":\"").append(escJson(venue.getName())).append("\",")
                    .append("\"type\":\"").append(escJson(venue.getType() != null ? venue.getType().name() : "")).append("\",")
                    .append("\"typeLabel\":\"").append(escJson(venue.getType() != null ? venue.getType().getDisplayName() : "")).append("\",")
                    .append("\"address\":\"").append(escJson(venue.getAddress())).append("\",")
                    .append("\"latitude\":").append(venue.getLatitude()).append(",")
                    .append("\"longitude\":").append(venue.getLongitude())
                    .append("}");
            }
        }
        json.append("]");
        webView.evaluateJavascript("window.setVenues(" + json + ");", null);
    }

    private void focusSelectedVenue() {
        if (selectedVenueId == null || webView == null) return;
        webView.evaluateJavascript("window.setSelectedVenue('" + escJs(selectedVenueId) + "');", null);
    }

    private void pushLocationToMap(Location location) {
        if (webView == null || location == null) return;
        String script = String.format(Locale.US,
                "window.updateUserLocation(%f,%f,%f,%s);",
                location.getLongitude(), location.getLatitude(),
                location.hasAccuracy() ? (double) location.getAccuracy() : 50d, "true");
        webView.evaluateJavascript(script, null);
    }

    private void recenterToCurrentLocation() {
        if (webView == null) return;
        webView.evaluateJavascript("window.recenterToVenueOrDefault();", null);
        if (lastLocation == null) showToast(getString(R.string.map_status_no_fix));
    }

    private void openSelectedVenueDetail() {
        if (selectedVenue == null) { showToast(getString(R.string.map_selected_none)); return; }
        Intent intent = new Intent(this, VenueDetailActivity.class);
        intent.putExtra("venueId", selectedVenue.getId());
        startActivity(intent);
    }

    private void updateSelectedVenue(Venue venue) {
        selectedVenue = venue;
        if (venue == null) {
            tvSelectedName.setText(R.string.map_selected_none);
            tvSelectedAddress.setText("");
            btnOpenDetail.setEnabled(false);
            btnOpenDetail.setAlpha(0.45f);
            selectedVenueId = null;
            cvBottomInfo.setVisibility(View.GONE);
            return;
        }
        selectedVenueId = venue.getId();
        tvSelectedName.setText(venue.getName());
        tvSelectedAddress.setText(venue.getAddress());
        btnOpenDetail.setEnabled(true);
        btnOpenDetail.setAlpha(1f);
        cvBottomInfo.setVisibility(View.VISIBLE);
    }

    private Venue findVenue(String venueId) {
        if (venueId == null) return null;
        List<Venue> venues = AppApplication.getInstance().getDataSource().getVenues();
        if (venues == null) return null;
        for (Venue venue : venues) {
            if (venue != null && venueId.equals(venue.getId())) return venue;
        }
        return null;
    }

    private void startLocationUpdates() {
        if (!hasLocationPermission()) { requestLocationPermission(); return; }
        if (locationManager == null) locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        if (locationManager == null) { tvStatus.setText(R.string.map_status_no_fix); return; }
        ensureLocationListener();
        try {
            if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER))
                locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 3000L, 5f, locationListener);
        } catch (SecurityException ignored) {}
        try {
            if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER))
                locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 3000L, 5f, locationListener);
        } catch (SecurityException ignored) {}
        Location initial = getBestLastKnownLocation();
        if (initial != null) deliverLocation(initial);
        else tvStatus.setText(R.string.map_status_no_fix);
    }

    private void stopLocationUpdates() {
        if (locationManager != null && locationListener != null) {
            try { locationManager.removeUpdates(locationListener); } catch (SecurityException ignored) {}
        }
    }

    private void ensureLocationListener() {
        if (locationListener != null) return;
        locationListener = new LocationListener() {
            @Override public void onLocationChanged(Location loc) { deliverLocation(loc); }
            @Override public void onProviderEnabled(String p) {}
            @Override public void onProviderDisabled(String p) {}
            @Override public void onStatusChanged(String p, int s, Bundle e) {}
        };
    }

    private void deliverLocation(Location location) {
        if (location == null) return;
        lastLocation = location;
        tvStatus.setText(R.string.map_status_ready);
        if (webView != null) pushLocationToMap(location);
    }

    private Location getBestLastKnownLocation() {
        if (locationManager == null || !hasLocationPermission()) return null;
        Location best = null;
        for (String p : new String[]{LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER}) {
            try {
                Location loc = locationManager.getLastKnownLocation(p);
                if (loc != null && (best == null || loc.getTime() > best.getTime())) best = loc;
            } catch (SecurityException ignored) {}
        }
        return best;
    }

    private boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestLocationPermission() {
        ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, REQ_LOCATION);
    }

    private void updateSelectedVenueFromBridge(String venueId, String name, String typeLabel, String address) {
        Venue venue = findVenue(venueId);
        if (venue == null) {
            selectedVenue = null;
            tvSelectedName.setText(name != null && !name.isEmpty() ? name : getString(R.string.map_selected_none));
            tvSelectedAddress.setText(address != null ? address : "");
            btnOpenDetail.setEnabled(false);
            btnOpenDetail.setAlpha(0.45f);
            selectedVenueId = venueId;
            cvBottomInfo.setVisibility(View.GONE);
            return;
        }
        updateSelectedVenue(venue);
    }

    private String escJs(String v) { return v == null ? "" : v.replace("\\", "\\\\").replace("'", "\\'"); }

    private String escJson(String v) {
        if (v == null) return "";
        return v.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ").replace("\r", " ");
    }

    private final class MapBridge {
        @JavascriptInterface
        public void onVenueSelected(String venueId, String name, String typeLabel, String address) {
            runOnUiThread(() -> updateSelectedVenueFromBridge(venueId, name, typeLabel, address));
        }
    }
}
