package com.example.newsapp;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.newsapp.model.Article;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class NewsAdapter extends RecyclerView.Adapter<NewsAdapter.ViewHolder> {

    List<Article> list;
    Context context;
    SharedPreferences prefs;

    public NewsAdapter(Context context, List<Article> list) {
        this.context = context;
        this.list = list;
        prefs = context.getSharedPreferences("bookmarks", Context.MODE_PRIVATE);
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_news, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {

        Article article = list.get(position);

        holder.title.setText(article.getTitle());
        holder.desc.setText(article.getDescription());

        Glide.with(context)
                .load(article.getUrlToImage())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(holder.image);

        Set<String> saved = prefs.getStringSet("saved_articles", new HashSet<>());

        if (saved.contains(article.getUrl())) {
            holder.bookmark.setImageResource(android.R.drawable.btn_star_big_on);
        } else {
            holder.bookmark.setImageResource(android.R.drawable.btn_star_big_off);
        }

        holder.bookmark.setOnClickListener(v -> {

            Set<String> newSet = new HashSet<>(prefs.getStringSet("saved_articles", new HashSet<>()));

            if (newSet.contains(article.getUrl())) {
                newSet.remove(article.getUrl());
                holder.bookmark.setImageResource(android.R.drawable.btn_star_big_off);
                Toast.makeText(context, "Removed Bookmark", Toast.LENGTH_SHORT).show();
            } else {
                newSet.add(article.getUrl());
                holder.bookmark.setImageResource(android.R.drawable.btn_star_big_on);
                Toast.makeText(context, "Saved Bookmark", Toast.LENGTH_SHORT).show();
            }

            prefs.edit().putStringSet("saved_articles", newSet).apply();
        });

        // 🔥 OPEN ARTICLE ON CLICK
        holder.itemView.setOnClickListener(v -> {
            if (article.getUrl() != null) {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(article.getUrl()));
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView title, desc;
        ImageView image, bookmark;

        public ViewHolder(View itemView) {
            super(itemView);

            image = itemView.findViewById(R.id.imgNews);
            title = itemView.findViewById(R.id.tvNewsTitle);
            desc = itemView.findViewById(R.id.tvDescription);
            bookmark = itemView.findViewById(R.id.btnBookmark);
        }
    }
}