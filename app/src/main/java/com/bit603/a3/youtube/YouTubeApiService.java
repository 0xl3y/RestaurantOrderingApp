package com.bit603.a3.youtube;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

/**
 * BIT603 Assessment 3
 * Name: Matthew Oxley
 * ID: 4334720
 * Created: 31st October 2025
 *
 * Retrofit service interface defining HTTP requests to the YouTube Data API v3.
 * Contains endpoints for fetching channel info and playlist videos.
 *
 * @author Matthew Oxley
 * @version 1.0
 */
public interface YouTubeApiService {

    /**
     * Returns basic channel information such as title, statistics, and playlists.
     */
    @GET("channels")
    Call<YouTubeResponse> getChannelInfo(
            @Query("part") String part,
            @Query("id") String channelId,
            @Query("key") String apiKey
    );

    /**
     * Returns videos from a specific playlist (usually the 'uploads' playlist).
     */
    @GET("playlistItems")
    Call<YouTubeResponse> getVideos(
            @Query("part") String part,
            @Query("playlistId") String playlistId,
            @Query("maxResults") int maxResults,
            @Query("key") String apiKey
    );
}