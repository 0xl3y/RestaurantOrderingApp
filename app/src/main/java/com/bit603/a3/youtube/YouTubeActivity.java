package com.bit603.a3.youtube;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bit603.a3.MainActivity;
import com.bit603.a3.R;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * BIT603 Assessment 3
 * Name: Matthew Oxley
 * ID: 4334720
 * Created: 31st October 2025
 *
 * YouTubeActivity fetches and displays data from the official YouTube Data API v3.
 * It retrieves the channel name, subscriber count, and latest uploaded videos.
 * A RecyclerView is used to display clickable video thumbnails.
 *
 * @author Matthew Oxley
 * @version 1.0
 */
public class YouTubeActivity extends AppCompatActivity {

    private static final String BASE_URL = "https://www.googleapis.com/youtube/v3/";
    private static final String API_KEY = "AIzaSyDounTIPr_-Uj3JMkqxdogtgxMAby6MMAI";
    private static final String CHANNEL_ID = "UCJFp8uSYCjXOMnkUyb3CQ3Q"; // Example channel (Google Developers)

    private TextView channelName, subscriberCount;
    private RecyclerView recyclerView;
    private VideoAdapter adapter;
    private List<VideoItem> videoList = new ArrayList<>();
    private YouTubeApiService api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_youtube);

        // Bind UI elements
        channelName = findViewById(R.id.channel_name);
        subscriberCount = findViewById(R.id.subscriber_count);
        recyclerView = findViewById(R.id.video_recycler);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Return to main menu
        Button backButton = findViewById(R.id.back_button);
        backButton.setOnClickListener(v -> {
            Intent intent = new Intent(YouTubeActivity.this, MainActivity.class);
            intent.putExtra("isGuest", getIntent().getBooleanExtra("isGuest", false));
            startActivity(intent);
            finish();
        });

        // Set up Retrofit for YouTube API requests
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        api = retrofit.create(YouTubeApiService.class);

        // Start by fetching channel information
        loadChannelData();
    }

    /**
     * Retrieves channel details including name, subscriber count, and uploads playlist ID.
     */
    private void loadChannelData() {
        api.getChannelInfo("snippet,contentDetails,statistics", CHANNEL_ID, API_KEY)
                .enqueue(new Callback<YouTubeResponse>() {
                    @Override
                    public void onResponse(Call<YouTubeResponse> call, Response<YouTubeResponse> response) {
                        if (response.isSuccessful() && response.body() != null && !response.body().items.isEmpty()) {
                            YouTubeResponse.Item channel = response.body().items.get(0);

                            // Display channel name and subscribers
                            channelName.setText(channel.snippet.title);
                            if (channel.statistics != null && channel.statistics.subscriberCount != null) {
                                subscriberCount.setText("Subscribers: " + channel.statistics.subscriberCount);
                            } else {
                                subscriberCount.setText("Subscribers: N/A");
                            }

                            // Extract uploads playlist ID
                            if (channel.contentDetails != null &&
                                    channel.contentDetails.relatedPlaylists != null) {
                                String uploadsPlaylistId = channel.contentDetails.relatedPlaylists.uploads;
                                loadVideos(uploadsPlaylistId);
                            } else {
                                Toast.makeText(YouTubeActivity.this, "No upload playlist found", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(YouTubeActivity.this, "Failed to load channel", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<YouTubeResponse> call, Throwable t) {
                        Toast.makeText(YouTubeActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    /**
     * Retrieves the latest videos from the uploads playlist and displays them in the RecyclerView.
     * @param playlistId YouTube playlist ID representing channel uploads
     */
    private void loadVideos(String playlistId) {
        api.getVideos("snippet", playlistId, 10, API_KEY)
                .enqueue(new Callback<YouTubeResponse>() {
                    @Override
                    public void onResponse(Call<YouTubeResponse> call, Response<YouTubeResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            videoList.clear();
                            for (YouTubeResponse.Item item : response.body().items) {
                                if (item.snippet != null && item.snippet.resourceId != null) {
                                    VideoItem video = new VideoItem();
                                    video.title = item.snippet.title;
                                    video.thumbnailUrl = item.snippet.thumbnails.medium.url;
                                    video.videoId = item.snippet.resourceId.videoId;
                                    videoList.add(video);
                                }
                            }
                            adapter = new VideoAdapter(YouTubeActivity.this, videoList);
                            recyclerView.setAdapter(adapter);
                        } else {
                            Toast.makeText(YouTubeActivity.this, "Failed to load videos", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<YouTubeResponse> call, Throwable t) {
                        Toast.makeText(YouTubeActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}