package com.soundtrail;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import javafx.geometry.Pos;

public class App extends Application {

    @Override
    public void start(Stage primaryStage) {
        TextField searchBox = new TextField();
        searchBox.setPromptText("Enter search term...");

        Button searchButton = new Button("Search");
        ListView<String> resultsList = new ListView<>();

        WebView player = new WebView();
        player.setPrefSize(600, 400);

        // Playlist simulation
        resultsList.setOnMouseClicked(e -> {
            String selected = resultsList.getSelectionModel().getSelectedItem();
            if (selected != null && selected.startsWith("https://")) {
                player.getEngine().load(selected); // load YouTube video in WebView
            }
        });

        searchButton.setOnAction(e -> {
            String query = searchBox.getText();
            resultsList.getItems().add("Searching: " + query);
            // 🔹 later: connect to YouTube API here
        });

        VBox layout = new VBox(10, searchBox, searchButton, resultsList, player);
        layout.setAlignment(Pos.CENTER);

        Scene scene = new Scene(layout, 800, 600);
        primaryStage.setTitle("YouTube Radio");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
