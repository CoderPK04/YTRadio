package com.soundtrail;

import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.jackson2.JacksonFactory;
import com.google.api.services.youtube.YouTube;
import com.google.api.services.youtube.model.SearchResult;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.web.WebView;
import javafx.stage.Stage;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Main extends Application {

    private static final String APPLICATION_NAME = "YTRadio";
    private static final JsonFactory JSON_FACTORY = JacksonFactory.getDefaultInstance();

    private final Map<String, String> videoLinks = new HashMap<>();
    private Credential credential; // store OAuth credential once

    @Override
    public void start(Stage stage) {
        TextField searchBox = new TextField();
        searchBox.setPromptText("Search for music...");
        Button searchButton = new Button("Search");
        ListView<String> resultsList = new ListView<>();
        WebView player = new WebView();
        player.setPrefHeight(300);

        // Default playlist
        String[] defaultVideos = {
                "Chill Lofi Beats",
                "Relaxing Jazz Music",
                "Top Hits 2025",
                "Classical Piano",
                "Motivational Music"
        };

        for (String title : defaultVideos) {
            String display = "🎵 " + title;
            resultsList.getItems().add(display);
            videoLinks.put(display, "https://www.youtube.com/embed/dQw4w9WgXcQ?autoplay=0"); // placeholder URL
        }

        // Authorize once at startup
        new Thread(() -> {
            try {
                credential = Auth.authorize();
                Platform.runLater(() -> resultsList.getItems().add("✅ OAuth ready. You can search now."));
            } catch (Exception ex) {
                ex.printStackTrace();
                Platform.runLater(() -> resultsList.getItems().add("❌ OAuth failed: " + ex.getMessage()));
            }
        }).start();

        // Search button action
        searchButton.setOnAction(e -> {
            String query = searchBox.getText().trim();
            if (query.isEmpty()) {
                resultsList.getItems().clear();
                resultsList.getItems().add("❌ Please enter a search term.");
                return;
            }

            if (credential == null) {
                resultsList.getItems().add("❌ OAuth not ready yet. Wait a few seconds.");
                return;
            }

            resultsList.getItems().clear();
            resultsList.getItems().add("🔎 Searching: " + query);
            videoLinks.clear();

            // Background thread for YouTube search
            new Thread(() -> {
                try {
                    YouTube youtubeService = new YouTube.Builder(
                            GoogleNetHttpTransport.newTrustedTransport(),
                            JSON_FACTORY,
                            credential
                    ).setApplicationName(APPLICATION_NAME).build();

                    var request = youtubeService.search()
                            .list("snippet")
                            .setQ(query)
                            .setMaxResults(5L);

                    List<SearchResult> results = request.execute().getItems();

                    Platform.runLater(() -> {
                        resultsList.getItems().clear();
                        if (results.isEmpty()) {
                            resultsList.getItems().add("❌ No results found.");
                        }
                        for (SearchResult result : results) {
                            String title = result.getSnippet().getTitle();
                            String channel = result.getSnippet().getChannelTitle();
                            String display = "🎵 " + title + " | " + channel;
                            resultsList.getItems().add(display);
                            videoLinks.put(display, "https://www.youtube.com/embed/" + result.getId().getVideoId() + "?autoplay=1");
                        }
                    });

                } catch (Exception ex) {
                    ex.printStackTrace();
                    Platform.runLater(() ->
                            resultsList.getItems().add("❌ Error: " + ex.getMessage())
                    );
                }
            }).start();
        });

        // Double-click to play video
        resultsList.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                String selected = resultsList.getSelectionModel().getSelectedItem();
                if (selected != null && videoLinks.containsKey(selected)) {
                    player.getEngine().load(videoLinks.get(selected));
                }
            }
        });

        VBox leftPanel = new VBox(10, searchBox, searchButton, resultsList);
        BorderPane root = new BorderPane();
        root.setLeft(leftPanel);
        root.setCenter(player);

        Scene scene = new Scene(root, 900, 600);
        stage.setTitle("🎧 YTRadio (with player)");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
