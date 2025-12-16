package com.shankar.goldpricedisplay;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;




public class MainActivity extends AppCompatActivity {

    TextView priceText;
    Button refreshBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        priceText = findViewById(R.id.priceText);
        refreshBtn = findViewById(R.id.refreshBtn);

        refreshBtn.setOnClickListener(v -> fetchGoldPrice());
    }

    private void fetchGoldPrice() {
        new Thread(() -> {
            try {
                URL url = new URL("https://api.gold-api.com/price/XAU");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                BufferedReader reader =
                        new BufferedReader(new InputStreamReader(conn.getInputStream()));

                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                JSONObject obj = new JSONObject(response.toString());
                double usdPerOunce = obj.getDouble("price");

                // USD/ounce → INR/gram
                double inrPerGram = (usdPerOunce * 83) / 31.1035;

                runOnUiThread(() ->
                        priceText.setText(
                                "₹" + String.format("%.2f", inrPerGram) + " / gram"
                        )
                );

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() ->
                        priceText.setText("Failed to fetch price")
                );
            }
        }).start();
    }

}
