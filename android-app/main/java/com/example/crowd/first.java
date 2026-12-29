package com.example.crowd;

import static com.example.crowd.R.id.btn_map;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;


import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapsInitializer;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;


import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java. util.List;


public class first extends AppCompatActivity implements OnMapReadyCallback {

        private GoogleMap mMap;
        private ImageButton btn_map, btn_pic, btn_ved, btn_loca;
        private EditText et_loca;
        private List<Marker> markerList = new ArrayList<>();

    private static final long BACK_PRESS_INTERVAL = 2000; // 2초
    private long backPressedTime;



        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_first);

            SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                    .findFragmentById(R.id.map);
            mapFragment.getMapAsync(this);



            btn_map = findViewById(R.id.btn_map);
            btn_map.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(first.this, first.class);
                    startActivity(intent);
                }
            });

           /* btn_pic = findViewById(R.id.btn_pic);
            btn_pic.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(first.this, second.class);
                    startActivity(intent);
                }
            });*/

            btn_ved = findViewById(R.id.btn_ved);
            btn_ved.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                   Intent intent = new Intent(first.this, Third.class);
                   startActivity(intent);
                }
            });

            btn_loca = findViewById(R.id.btn_loca);
            btn_loca.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    for (Marker marker : markerList){
                        marker.remove();
                    }
                    markerList.clear();

                    et_loca = findViewById(R.id.et_loca);
                    String searchQuery = et_loca.getText().toString();

                    Geocoder geocoder = new Geocoder(first.this);
                    try{
                        List<Address> addresses = geocoder.getFromLocationName(searchQuery, 1);
                        if(!addresses.isEmpty()){
                            Address address = addresses.get(0);
                            LatLng latLng = new LatLng(address.getLatitude(), address.getLongitude());


                            MarkerOptions markerOptions = new MarkerOptions()
                                    .position(latLng)
                                    .title(searchQuery);
                            Marker marker = mMap.addMarker(markerOptions);
                            markerList.add(marker);
                            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, 16));
                        }else{
                            Toast.makeText(first.this, "검색 결과가 없습니다.", Toast.LENGTH_SHORT).show();
                        }

                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            });

        }

        @Override
        public void onMapReady(final GoogleMap googleMap) {
            mMap = googleMap;

            LatLng SCHOOL = new LatLng(35.54389,129.25769);

            MarkerOptions markerOptions = new MarkerOptions();
            markerOptions.position(SCHOOL);
            markerOptions.title("울산대학교");
            markerOptions.snippet("학교");
            markerOptions.icon(BitmapDescriptorFactory.fromResource(R.drawable.map_home));
            mMap.addMarker(markerOptions);

            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(SCHOOL, 16));


            try{
                InputStream inputStream = getAssets().open("CCTV.json");
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream));
                StringBuilder stringBuilder = new StringBuilder();
                String line;
                while ( (line = bufferedReader.readLine()) != null){
                    stringBuilder.append(line);
                }
                String jsonString = stringBuilder.toString();

                JSONArray markersArray = new JSONArray(jsonString);
                for(int i = 0; i< markersArray.length(); i++){
                    JSONObject markerObject = markersArray.getJSONObject(i);
                    String address = markerObject.getString("소재지도로명주소");
                    double latitude = markerObject.getDouble("WGS84위도");
                    double longitude = markerObject.getDouble("WGS84경도");

                    LatLng markerPosition = new LatLng(latitude, longitude);


                    MarkerOptions markerOptions1 = new MarkerOptions()
                            .position(markerPosition)
                            .title("주소: " + address)
                            .snippet("cctv")
                            .icon(BitmapDescriptorFactory.fromResource(R.drawable.cctvmarker));

                    mMap.addMarker(markerOptions1);

                }

                bufferedReader.close();
            }catch (IOException | JSONException e){
                e.printStackTrace();
            }

            mMap.setOnMarkerClickListener(new GoogleMap.OnMarkerClickListener() {
                @Override
                public boolean onMarkerClick(@NonNull Marker marker) {
                    if (marker.getTitle().equals("울산대학교")) {
                        Intent intent = new Intent(first.this, second.class);
                        startActivity(intent);
                    }
                    return true;
                }

            });


        }

    @Override
    public void onBackPressed(){
        long currentTime = System.currentTimeMillis();
        long timeDiff = currentTime - backPressedTime;

        // 일정 시간 이내에 뒤로가기 버튼을 두 번 누른 경우
        if (timeDiff < BACK_PRESS_INTERVAL) {
            super.onBackPressed(); // 앱을 종료합니다.
        } else {
            Toast.makeText(this, "뒤로 가기 버튼을 한 번 더 누르면 종료됩니다.", Toast.LENGTH_SHORT).show();
            backPressedTime = currentTime; // 이전 뒤로가기 버튼을 누른 시간을 갱신합니다.
        }
    }


}

