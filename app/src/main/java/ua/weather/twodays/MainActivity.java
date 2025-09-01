package ua.weather.twodays;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class MainActivity extends AppCompatActivity {

    AutoCompleteTextView citiesSpinner;
    Button btnFetch, btnAbout;
    TextView tvResult;

    String[] cities = {
            "Kyiv", "Lviv", "Odesa", "Kharkiv", "Dnipro", "Zaporizhzhia",
            "Chernihiv", "Cherkasy", "Ivano-Frankivsk", "Lutsk",
            "Rivne", "Ternopil", "Zhytomyr", "Vinnytsia", "Sumy",
            "Poltava", "Khmelnytskyi", "Kropyvnytskyi", "Mykolaiv", "Kherson"
    };

    private final String apiKey = "c86f8114559664b01ab098d89e5188d6";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        citiesSpinner = findViewById(R.id.citiesSpinner);
        btnFetch = findViewById(R.id.btnFetch);
        btnAbout = findViewById(R.id.btnAbout);
        tvResult = findViewById(R.id.tvResult);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                cities
        );
        citiesSpinner.setAdapter(adapter);
        citiesSpinner.setOnClickListener(v -> citiesSpinner.showDropDown());

        btnFetch.setOnClickListener(v -> {
            String city = citiesSpinner.getText().toString();
            if (!city.isEmpty()) {
                fetchWeather(city);
            } else {
                tvResult.setText("Please select a city");
            }
        });

        btnAbout.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, AboutActivity.class));
        });
    }

    private void fetchWeather(String city) {
        String url = "https://api.openweathermap.org/data/2.5/weather?q="
                + city + "&units=metric&lang=uk&appid=" + apiKey;

        new Thread(() -> {
            try {
                OkHttpClient client = new OkHttpClient();
                Request request = new Request.Builder().url(url).build();
                Response response = client.newCall(request).execute();

                if (response.isSuccessful()) {
                    String jsonData = response.body().string();
                    JSONObject jsonObject = new JSONObject(jsonData);

                    JSONObject main = jsonObject.getJSONObject("main");
                    double temp = main.getDouble("temp");
                    JSONArray weatherArr = jsonObject.getJSONArray("weather");
                    String desc = weatherArr.getJSONObject(0).getString("description");

                    String result = city + ": " + temp + "°C, " + desc;

                    runOnUiThread(() -> tvResult.setText(result));
                } else {
                    runOnUiThread(() -> tvResult.setText("Error: " + response.code() + " " + response.message()));
                }
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> tvResult.setText("Exception: " + e.getMessage()));
            }
        }).start();
    }
}
