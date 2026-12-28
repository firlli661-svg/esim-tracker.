package com.example.esimtracker;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.widget.*;
import android.graphics.Color;
import android.view.Gravity;
import android.view.ViewGroup;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int LOCATION_PERMISSION = 41;
    private EditText phone;
    private TextView result;
    private LocationManager locationManager;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(5,14,35));
        getWindow().setNavigationBarColor(Color.rgb(5,14,35));
        locationManager = (LocationManager)getSystemService(LOCATION_SERVICE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28,42,28,24);
        root.setBackgroundColor(Color.rgb(5,14,35));

        TextView logo = new TextView(this);
        logo.setText("⌖");
        logo.setTextSize(54);
        logo.setTextColor(Color.rgb(48,137,255));
        logo.setGravity(Gravity.CENTER);
        root.addView(logo, new LinearLayout.LayoutParams(-1,90));

        TextView title = new TextView(this);
        title.setText("eSIM Tracker");
        title.setTextColor(Color.WHITE);
        title.setTextSize(30);
        title.setGravity(Gravity.CENTER);
        title.setTypeface(null, 1);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Berbagi lokasi dengan aman dan atas izin pemilik perangkat");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setTextSize(15);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0,8,0,28);
        root.addView(subtitle);

        TextView label = new TextView(this);
        label.setText("Nomor eSIM / HP (identitas saja)");
        label.setTextColor(Color.WHITE);
        label.setTextSize(14);
        root.addView(label);

        phone = new EditText(this);
        phone.setSingleLine(true);
        phone.setHint("+62xxxxxxxxxx");
        phone.setHintTextColor(Color.GRAY);
        phone.setTextColor(Color.WHITE);
        phone.setPadding(16,12,16,12);
        phone.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(48,137,255)));
        root.addView(phone, new LinearLayout.LayoutParams(-1,58));

        Button locate = new Button(this);
        locate.setText("BAGIKAN LOKASI SAYA");
        locate.setAllCaps(false);
        root.addView(locate, new LinearLayout.LayoutParams(-1,58));
        locate.setOnClickListener(v -> requestMyLocation());

        result = new TextView(this);
        result.setText("Lokasi belum dibagikan. Tekan tombol di atas dan izinkan akses lokasi.");
        result.setTextColor(Color.WHITE);
        result.setTextSize(16);
        result.setPadding(18,24,18,24);
        result.setBackgroundColor(Color.rgb(17,31,60));
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1,-2);
        rp.topMargin = 24;
        root.addView(result,rp);

        TextView note = new TextView(this);
        note.setText("Penting: nomor eSIM tidak dapat digunakan untuk mengambil alamat atau lokasi seseorang. Aplikasi ini hanya membaca lokasi perangkat yang memberi izin.");
        note.setTextColor(Color.rgb(180,195,220));
        note.setTextSize(13);
        note.setPadding(4,22,4,0);
        root.addView(note);

        setContentView(root);
    }

    private void requestMyLocation() {
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
            checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, LOCATION_PERMISSION);
            return;
        }
        try {
            Location loc = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            if (loc == null) loc = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
            if (loc != null) showLocation(loc);
            else {
                result.setText("Sedang meminta lokasi GPS… Pastikan layanan lokasi aktif, lalu coba lagi.");
                locationManager.requestSingleUpdate(LocationManager.GPS_PROVIDER, new LocationListener() {
                    @Override public void onLocationChanged(Location l) { showLocation(l); }
                    @Override public void onProviderEnabled(String p) {}
                    @Override public void onProviderDisabled(String p) {}
                    @Override public void onStatusChanged(String p,int s,Bundle b) {}
                }, null);
            }
        } catch (SecurityException e) {
            result.setText("Izin lokasi belum diberikan.");
        } catch (Exception e) {
            result.setText("Lokasi belum tersedia. Aktifkan GPS dan coba lagi.");
        }
    }

    private void showLocation(Location loc) {
        double lat=loc.getLatitude(), lon=loc.getLongitude();
        String addressText = String.format(Locale.US,"Koordinat: %.6f, %.6f",lat,lon);
        try {
            Geocoder geocoder = new Geocoder(this, Locale.getDefault());
            List<Address> list = geocoder.getFromLocation(lat,lon,1);
            if (list != null && !list.isEmpty()) {
                String line = list.get(0).getAddressLine(0);
                if (line != null) addressText = line + "\n" + addressText;
            }
        } catch (Exception ignored) {}
        final String shareText = "Lokasi yang saya bagikan:\n" + addressText +
                "\nBuka peta: https://maps.google.com/?q=" + lat + "," + lon;
        result.setText(addressText);
        Button share = new Button(this);
        share.setText("BAGIKAN HASIL LOKASI");
        share.setAllCaps(false);
        ((ViewGroup)result.getParent()).addView(share);
        share.setOnClickListener(v -> {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_TEXT, shareText);
            startActivity(Intent.createChooser(send,"Bagikan lokasi"));
        });
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode,permissions,grantResults);
        if (requestCode == LOCATION_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) requestMyLocation();
            else result.setText("Izin lokasi ditolak. Lokasi tidak dapat dibagikan.");
        }
    }
}
