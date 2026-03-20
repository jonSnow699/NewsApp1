package com.example.newsapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.newsapp.model.Article;
import com.example.newsapp.model.NewsResponse;
import com.example.newsapp.network.NewsApiService;
import com.example.newsapp.network.RetrofitClient;
import com.example.newsapp.utils.Constants;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    RecyclerView recyclerView;

    Button btnGeneral, btnSports, btnTech, btnBusiness;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        btnGeneral = findViewById(R.id.btnGeneral);
        btnSports = findViewById(R.id.btnSports);
        btnTech = findViewById(R.id.btnTech);
        btnBusiness = findViewById(R.id.btnBusiness);

        // Default
        fetchNews("india");

        btnGeneral.setOnClickListener(v -> fetchNews("india"));
        btnSports.setOnClickListener(v -> fetchNews("sports"));
        btnTech.setOnClickListener(v -> fetchNews("technology"));
        btnBusiness.setOnClickListener(v -> fetchNews("business"));
    }

    private void fetchNews(String query) {

        NewsApiService api = RetrofitClient.getInstance().create(NewsApiService.class);

        Call<NewsResponse> call = api.getNews(
                query,
                Constants.API_KEY
        );

        call.enqueue(new Callback<NewsResponse>() {

            @Override
            public void onResponse(Call<NewsResponse> call, Response<NewsResponse> response) {

                if (response.isSuccessful() && response.body() != null) {

                    List<Article> list = response.body().getArticles();

                    if (list == null || list.isEmpty()) {
                        Toast.makeText(MainActivity.this, "No Data", Toast.LENGTH_LONG).show();
                        return;
                    }

                    recyclerView.setAdapter(new NewsAdapter(MainActivity.this, list));

                } else {
                    Toast.makeText(MainActivity.this, "Error: " + response.code(), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<NewsResponse> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Fail: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}