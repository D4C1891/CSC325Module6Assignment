package com.example.csc325_firebase_webview_auth.view;

import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.UserRecord;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import java.net.URL;
import java.util.ResourceBundle;

public class LoginController implements Initializable {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    @Override
    public void initialize(URL url, ResourceBundle rb) {}

    @FXML
    private void handleLogin() {
        String email = emailField.getText().trim();
        String password = passwordField.getText().trim();

        if (email.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please fill in all fields.");
            return;
        }

        try {
            // Firebase Admin SDK verifies user exists by email
            UserRecord userRecord = App.fauth.getUserByEmail(email);
            System.out.println("Login successful: " + userRecord.getDisplayName());
            // Go to main app
            App.setRoot("/files/AccessFBView.fxml");
        } catch (FirebaseAuthException e) {
            errorLabel.setText("Invalid email or user not found.");
            e.printStackTrace();
        } catch (Exception e) {
            errorLabel.setText("Login failed. Try again.");
            e.printStackTrace();
        }
    }

    @FXML
    private void goToRegister() {
        try {
            App.setRoot("/files/register.fxml");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}