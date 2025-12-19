package com.example.afinally;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.ImageRequest;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {

    EditText edtCountry;
    Button btnSearch;
    TextView txtResult, txtInternetStatus;
    ImageView imgFlag;

    RequestQueue requestQueue;
    SharedPreferences sharedPreferences;

    String BASE_URL = "https://restcountries.com/v2/name/";

    ConnectivityManager connectivityManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        edtCountry = findViewById(R.id.edtCountry);
        btnSearch = findViewById(R.id.btnSearch);
        txtResult = findViewById(R.id.txtResult);
        txtInternetStatus = findViewById(R.id.txtInternetStatus);
        imgFlag = findViewById(R.id.imgFlag);

        requestQueue = Volley.newRequestQueue(this);


        sharedPreferences = getSharedPreferences("search_data", MODE_PRIVATE);
        String lastCountry = sharedPreferences.getString("last_country", "");
        if (!lastCountry.isEmpty()) {
            edtCountry.setText(lastCountry);
        }

        setupInternetStatus();

        btnSearch.setOnClickListener(v -> {
            String country = edtCountry.getText().toString().trim();
            if (!country.isEmpty()) {
                getCountryInfo(country);
            }
        });
    }


    private void setupInternetStatus() {
        connectivityManager =
                (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);

        NetworkRequest request = new NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build();

        connectivityManager.registerNetworkCallback(
                request,
                new ConnectivityManager.NetworkCallback() {
                    @Override
                    public void onAvailable(Network network) {
                        runOnUiThread(() -> {
                            txtInternetStatus.setText("اینترنت متصل است");
                            txtInternetStatus.setBackgroundColor(0xFF4CAF50);
                        });
                    }

                    @Override
                    public void onLost(Network network) {
                        runOnUiThread(() -> {
                            txtInternetStatus.setText("دسترسی به اینترنت قطع شده");
                            txtInternetStatus.setBackgroundColor(0xFFF44336);
                        });
                    }
                });
    }


    private void getCountryInfo(String countryName) {

        String url = BASE_URL + countryName;

        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    try {
                        JSONObject country = response.getJSONObject(0);

                        String name = country.getString("name");
                        String capital = country.optString("capital", "ندارد");
                        String region = country.optString("region", "-");


                        JSONArray languagesArray = country.getJSONArray("languages");
                        StringBuilder languages = new StringBuilder();
                        for (int i = 0; i < languagesArray.length(); i++) {
                            languages.append(languagesArray.getJSONObject(i)
                                    .getString("name")).append(" ");
                        }


                        JSONArray currenciesArray = country.getJSONArray("currencies");
                        String currency = currenciesArray.getJSONObject(0)
                                .getString("name");

                        // پرچم با alpha2Code
                        String alpha2 = country.getString("alpha2Code").toLowerCase();
                        String flagUrl = "https://flagcdn.com/w320/" + alpha2 + ".png";

                        txtResult.setText(
                                "نام کشور: " + name + "\n\n" +
                                        "پایتخت: " + capital + "\n" +
                                        "منطقه: " + region + "\n\n" +
                                        "زبان‌ها: " + languages + "\n\n" +
                                        "واحد پول: " + currency
                        );


                        sharedPreferences.edit()
                                .putString("last_country", countryName)
                                .apply();

                        loadFlag(flagUrl);

                    } catch (Exception e) {
                        txtResult.setText("خطا در پردازش اطلاعات");
                    }
                },
                error -> txtResult.setText("خطا در ارتباط با سرور")
        );

        requestQueue.add(request);
    }


    private void loadFlag(String imageUrl) {

        ImageRequest imageRequest = new ImageRequest(
                imageUrl,
                bitmap -> imgFlag.setImageBitmap(bitmap),
                0,
                0,
                ImageView.ScaleType.FIT_CENTER,
                null,
                error -> imgFlag.setImageResource(android.R.color.transparent)
        );

        requestQueue.add(imageRequest);
    }
}
