package com.example.csc325_firebase_webview_auth.view;

import javafx.fxml.Initializable;
import javafx.fxml.FXML;
import javafx.application.Platform;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.util.ResourceBundle;
import java.util.Timer;
import java.util.TimerTask;

public class SplashScreenController implements Initializable {

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        Timer timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                Platform.runLater(() -> {
                    try {
                        App.setRoot("/files/login.fxml");
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
                timer.cancel();
            }
        }, 3000); // 3 seconds
    }
}