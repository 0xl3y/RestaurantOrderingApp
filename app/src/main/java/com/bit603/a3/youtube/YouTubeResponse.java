package com.bit603.a3.youtube;

import java.util.List;

/**
 * BIT603 Assessment 3
 * Name: Matthew Oxley
 * ID: 4334720
 * Created: 31st October 2025
 *
 * Data model representing a YouTube API JSON response.
 * Contains nested classes to map channel, playlist, and video fields.
 *
 * This structure matches the YouTube Data API v3 response format.
 *
 * @author Matthew Oxley
 * @version 1.0
 */
public class YouTubeResponse {
    public List<Item> items; // List of response items (channels or videos)

    /** Represents either a channel or playlist item returned from the API */
    public static class Item {
        public Snippet snippet;
        public ContentDetails contentDetails;
        public Statistics statistics;
    }

    /** Metadata for title, thumbnail, and video ID */
    public static class Snippet {
        public String title;
        public Thumbnails thumbnails;
        public ResourceId resourceId;
    }

    /** Thumbnail URLs for various resolutions */
    public static class Thumbnails {
        public DefaultThumb medium;

        public static class DefaultThumb {
            public String url;
        }
    }

    /** Channel-related details such as upload playlist references */
    public static class ContentDetails {
        public RelatedPlaylists relatedPlaylists;

        public static class RelatedPlaylists {
            public String uploads;
        }
    }

    /** Channel statistics (e.g., subscriber count) */
    public static class Statistics {
        public String subscriberCount;
    }

    /** Video resource identifier (used for playback URLs) */
    public static class ResourceId {
        public String videoId;
    }
}