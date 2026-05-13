package com.cadastreinvent.mobile.ui.tasks;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Location;
import android.os.Bundle;
import android.os.Looper;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.preference.PreferenceManager;

import com.cadastreinvent.mobile.R;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.CustomZoomButtonsController;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polyline;
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;

import java.util.Arrays;
import java.util.Locale;

public class TaskMapActivity extends AppCompatActivity {

    private MapView mapView;
    private TextView distanceTextView;
    private Polyline routeLine;
    private MyLocationNewOverlay myLocationOverlay;
    private FusedLocationProviderClient fusedLocationClient;
    private LocationCallback locationCallback;
    private GeoPoint targetGeoPoint;
    private Location targetLocation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Context ctx = getApplicationContext();
        Configuration.getInstance().load(ctx, PreferenceManager.getDefaultSharedPreferences(ctx));
        Configuration.getInstance().setUserAgentValue(getPackageName());

        setContentView(R.layout.activity_task_map);

        mapView = findViewById(R.id.mapView);
        distanceTextView = findViewById(R.id.distanceTextView);
        TextView targetReferenceTextView = findViewById(R.id.targetReferenceTextView);
        ImageButton backButton = findViewById(R.id.backButton);
        FloatingActionButton recenterButton = findViewById(R.id.recenterButton);

        double targetLat = getIntent().getDoubleExtra("TARGET_LAT", 0.0);
        double targetLon = getIntent().getDoubleExtra("TARGET_LON", 0.0);
        String spatialRef = getIntent().getStringExtra("SPATIAL_REF");

        targetGeoPoint = new GeoPoint(targetLat, targetLon);
        targetLocation = new Location("");
        targetLocation.setLatitude(targetLat);
        targetLocation.setLongitude(targetLon);

        targetReferenceTextView.setText(spatialRef != null ? "Контур: " + spatialRef : "Целевой участок");
        distanceTextView.setText("Вычисление дистанции...");

        setupMap();
        setupTargetMarker();
        setupRouteLine();

        backButton.setOnClickListener(v -> finish());
        recenterButton.setOnClickListener(v -> {
            if (myLocationOverlay != null && myLocationOverlay.getMyLocation() != null) {
                mapView.getController().animateTo(myLocationOverlay.getMyLocation(), 18.0, 1000L);
            }
        });

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        setupLocationTracking();
    }

    private void setupMap() {
        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.getZoomController().setVisibility(CustomZoomButtonsController.Visibility.NEVER);
        mapView.setMultiTouchControls(true);

        IMapController mapController = mapView.getController();
        mapController.setZoom(16.0);
        mapController.setCenter(targetGeoPoint);

        myLocationOverlay = new MyLocationNewOverlay(new GpsMyLocationProvider(this), mapView);
        myLocationOverlay.enableMyLocation();
        myLocationOverlay.enableFollowLocation();
        mapView.getOverlays().add(myLocationOverlay);
    }

    private void setupTargetMarker() {
        Marker targetMarker = new Marker(mapView);
        targetMarker.setPosition(targetGeoPoint);
        targetMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        targetMarker.setIcon(ContextCompat.getDrawable(this, android.R.drawable.ic_menu_myplaces));
        targetMarker.setPanToView(true);
        mapView.getOverlays().add(targetMarker);
    }

    private void setupRouteLine() {
        routeLine = new Polyline();
        routeLine.getOutlinePaint().setColor(Color.parseColor("#3b82f6"));
        routeLine.getOutlinePaint().setStrokeWidth(12.0f);
        routeLine.getOutlinePaint().setStrokeCap(android.graphics.Paint.Cap.ROUND);
        routeLine.getOutlinePaint().setAntiAlias(true);
        mapView.getOverlays().add(routeLine);
    }

    private void setupLocationTracking() {
        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                Location lastLocation = locationResult.getLastLocation();
                if (lastLocation != null) {
                    processNewLocation(lastLocation);
                }
            }
        };

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            LocationRequest locationRequest = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 2000)
                    .setMinUpdateIntervalMillis(1000)
                    .build();
            fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper());
        }
    }

    private void processNewLocation(Location location) {
        GeoPoint currentGeoPoint = new GeoPoint(location.getLatitude(), location.getLongitude());
        routeLine.setPoints(Arrays.asList(currentGeoPoint, targetGeoPoint));
        mapView.invalidate();

        float distanceInMeters = location.distanceTo(targetLocation);
        if (distanceInMeters < 1000) {
            distanceTextView.setText(String.format(Locale.getDefault(), "Вы находитесь в %.0f метрах от кадастрового контура", distanceInMeters));
        } else {
            distanceTextView.setText(String.format(Locale.getDefault(), "Вы находитесь в %.1f км от кадастрового контура", distanceInMeters / 1000.0f));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume();
        if (myLocationOverlay != null) {
            myLocationOverlay.enableMyLocation();
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            LocationRequest locationRequest = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 2000).build();
            fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper());
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        mapView.onPause();
        if (myLocationOverlay != null) {
            myLocationOverlay.disableMyLocation();
        }
        if (fusedLocationClient != null && locationCallback != null) {
            fusedLocationClient.removeLocationUpdates(locationCallback);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mapView.onDetach();
    }
}