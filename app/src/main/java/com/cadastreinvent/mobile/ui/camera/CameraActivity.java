package com.cadastreinvent.mobile.ui.camera;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.location.Location;
import android.os.Bundle;
import android.os.Environment;
import android.widget.ImageButton;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageCapture;
import androidx.camera.core.ImageCaptureException;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.cadastreinvent.mobile.R;
import com.cadastreinvent.mobile.utils.LocationCompassProvider;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.common.util.concurrent.ListenableFuture;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.ByteBuffer;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CameraActivity extends AppCompatActivity {

    private PreviewView viewFinder;
    private ImageCapture imageCapture;
    private ExecutorService cameraExecutor;
    private LocationCompassProvider locationCompassProvider;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_camera);

        viewFinder = findViewById(R.id.viewFinder);
        FloatingActionButton captureButton = findViewById(R.id.captureButton);
        ImageButton closeButton = findViewById(R.id.closeButton);

        cameraExecutor = Executors.newSingleThreadExecutor();
        locationCompassProvider = new LocationCompassProvider(this);
        getLifecycle().addObserver(locationCompassProvider);

        if (allPermissionsGranted()) {
            startCamera();
        } else {
            ActivityCompat.requestPermissions(this, new String[]{
                    Manifest.permission.CAMERA,
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            }, 10);
        }

        captureButton.setOnClickListener(v -> takePhoto());
        closeButton.setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });
    }

    private boolean allPermissionsGranted() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture = ProcessCameraProvider.getInstance(this);
        cameraProviderFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = cameraProviderFuture.get();
                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(viewFinder.getSurfaceProvider());

                imageCapture = new ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .build();

                CameraSelector cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA;
                cameraProvider.unbindAll();
                cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageCapture);
            } catch (ExecutionException | InterruptedException e) {
                throw new RuntimeException(e);
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void takePhoto() {
        if (imageCapture == null) return;

        Location location = locationCompassProvider.getCurrentLocation();
        if (location == null || location.getAccuracy() > 30.0f) {
            Toast.makeText(this, "Синхронизация GPS... Повторите попытку", Toast.LENGTH_SHORT).show();
            return;
        }

        double azimuth = locationCompassProvider.getCurrentAzimuth();

        imageCapture.takePicture(ContextCompat.getMainExecutor(this), new ImageCapture.OnImageCapturedCallback() {
            @Override
            public void onCaptureSuccess(@NonNull ImageProxy image) {
                processImage(image, location, azimuth);
            }

            @Override
            public void onError(@NonNull ImageCaptureException exception) {
                runOnUiThread(() -> Toast.makeText(CameraActivity.this, "Сбой захвата кадра", Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void processImage(ImageProxy image, Location location, double azimuth) {
        ByteBuffer buffer = image.getPlanes()[0].getBuffer();
        byte[] bytes = new byte[buffer.remaining()];
        buffer.get(bytes);

        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = 4;
        Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length, options);

        Matrix matrix = new Matrix();
        matrix.postRotate(image.getImageInfo().getRotationDegrees());

        Bitmap resultBitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
        if (resultBitmap != bitmap) {
            bitmap.recycle();
        }

        Bitmap mutableBitmap = resultBitmap.isMutable() ? resultBitmap : resultBitmap.copy(Bitmap.Config.ARGB_8888, true);
        if (mutableBitmap != resultBitmap) {
            resultBitmap.recycle();
        }

        Canvas canvas = new Canvas(mutableBitmap);
        Paint paint = new Paint();
        paint.setColor(Color.RED);
        paint.setTextSize(mutableBitmap.getWidth() / 32f);
        paint.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        paint.setShadowLayer(3f, 1f, 1f, Color.BLACK);

        String timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z", Locale.getDefault()).format(new Date());
        String gpsData = String.format(Locale.US, "LAT: %.6f LON: %.6f ACC: %.1fm",
                location.getLatitude(),
                location.getLongitude(),
                location.getAccuracy());
        String azData = String.format(Locale.US, "AZIMUTH: %.1f DEG", azimuth);

        float x = 30f;
        float y = mutableBitmap.getHeight() - (paint.getTextSize() * 4.5f);

        canvas.drawText(timeStamp, x, y, paint);
        canvas.drawText(gpsData, x, y + paint.getTextSize() + 15f, paint);
        canvas.drawText(azData, x, y + (paint.getTextSize() * 2) + 30f, paint);

        image.close();
        saveBitmapAndReturn(mutableBitmap, location, azimuth);
    }

    private void saveBitmapAndReturn(Bitmap bitmap, Location location, double azimuth) {
        File photoFile = new File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), "INSP_" + System.currentTimeMillis() + ".jpg");
        try (FileOutputStream out = new FileOutputStream(photoFile)) {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out);
            out.flush();

            Intent resultIntent = new Intent();
            resultIntent.putExtra("photo_path", photoFile.getAbsolutePath());
            resultIntent.putExtra("latitude", location.getLatitude());
            resultIntent.putExtra("longitude", location.getLongitude());
            resultIntent.putExtra("azimuth", azimuth);
            setResult(RESULT_OK, resultIntent);
            finish();
        } catch (Exception e) {
            runOnUiThread(() -> Toast.makeText(this, "Критическая ошибка I/O", Toast.LENGTH_SHORT).show());
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 10) {
            if (allPermissionsGranted()) {
                startCamera();
            } else {
                Toast.makeText(this, "Отказ аппаратного модуля. Работа невозможна.", Toast.LENGTH_LONG).show();
                setResult(RESULT_CANCELED);
                finish();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (cameraExecutor != null && !cameraExecutor.isShutdown()) {
            cameraExecutor.shutdown();
        }
    }
}