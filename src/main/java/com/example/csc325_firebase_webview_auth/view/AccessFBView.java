package com.example.csc325_firebase_webview_auth.view;

import com.example.csc325_firebase_webview_auth.model.Person;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import com.google.cloud.firestore.WriteResult;
import com.google.cloud.storage.BlobId;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageOptions;
import com.google.auth.oauth2.GoogleCredentials;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import java.io.File;
import java.nio.file.Files;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.Alert;

public class AccessFBView {

    @FXML private TableView<Person> tableView;
    @FXML private TableColumn<Person, String> colFirstName;
    @FXML private TableColumn<Person, String> colLastName;
    @FXML private TableColumn<Person, String> colDepartment;
    @FXML private TableColumn<Person, String> colMajor;
    @FXML private TableColumn<Person, String> colEmail;

    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField departmentField;
    @FXML private TextField majorField;
    @FXML private TextField emailField;

    private ObservableList<Person> listOfUsers = FXCollections.observableArrayList();

    private boolean isDefaultTheme = true;

    @FXML
    void initialize() {
        // Sync stylesheet state on load so that the switch function works at intended
        javafx.scene.Parent root = App.scene.getRoot();
        root.getStylesheets().clear();
        root.getStylesheets().add(
                getClass().getResource("/files/styles.css").toExternalForm()
        );

        // Set up table columns
        colFirstName.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        colLastName.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        colDepartment.setCellValueFactory(new PropertyValueFactory<>("department"));
        colMajor.setCellValueFactory(new PropertyValueFactory<>("major"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        tableView.setItems(listOfUsers);

    }

    @FXML
    private void addRecord(ActionEvent event) { addData(); }

    @FXML
    private void readRecord(ActionEvent event) { readFirebase(); }

    @FXML
    private void switchToSecondary() throws IOException {
        App.setRoot("/files/WebContainer.fxml");
    }

    @FXML
    private void goToRegister() {
        try { App.setRoot("/files/Register.fxml"); }
        catch (Exception e) { e.printStackTrace(); }
    }

    @FXML
    private void goToLogin() {
        try { App.setRoot("/files/Login.fxml"); }
        catch (Exception e) { e.printStackTrace(); }
    }

    @FXML
    private void closeApp() {
        javafx.application.Platform.exit();
    }

    public void addData() {
        DocumentReference docRef = App.fstore.collection("References")
                .document(UUID.randomUUID().toString());
        Map<String, Object> data = new HashMap<>();
        data.put("FirstName", firstNameField.getText());
        data.put("LastName", lastNameField.getText());
        data.put("Department", departmentField.getText());
        data.put("Major", majorField.getText());
        data.put("Email", emailField.getText());
        data.put("Timestamp", System.currentTimeMillis()); // Ensures records are sorted from first added to last
        ApiFuture<WriteResult> result = docRef.set(data);
    }


    public void readFirebase() {
        listOfUsers.clear();
        ApiFuture<QuerySnapshot> future = App.fstore.collection("References").get();
        try {
            List<QueryDocumentSnapshot> documents = future.get().getDocuments();
            for (QueryDocumentSnapshot document : documents) {
                Person person = new Person(
                        String.valueOf(document.getData().get("FirstName")),
                        String.valueOf(document.getData().get("LastName")),
                        String.valueOf(document.getData().get("Department")),
                        String.valueOf(document.getData().get("Major")),
                        String.valueOf(document.getData().get("Email"))
                );
                listOfUsers.add(person);
            }
        } catch (InterruptedException | ExecutionException ex) {
            ex.printStackTrace();
        }
    }

    @FXML
    private void deleteRecord() {
        Person selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a record to delete.");
            return;
        }

        //Delete from Firebase
        ApiFuture<QuerySnapshot> future = App.fstore.collection("References")
                .whereEqualTo("FirstName", selected.getFirstName())
                .whereEqualTo("LastName", selected.getLastName())
                .get();
        try {
            List<QueryDocumentSnapshot> docs = future.get().getDocuments();
            for (QueryDocumentSnapshot doc : docs) {
                doc.getReference().delete();
            }
            // Remove from TableView
            listOfUsers.remove(selected);
            showAlert("Deleted", "Record deleted successfully.");
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void showAbout() {
        showAlert("About", "This is a Student Manager App\nCSC325 - Firebase Assignment\nBuilt with JavaFX + Firebase\n Use the buttons to write info to firebase, then read to TableView, or switch Styles.");
    }

    private void showAlert(String title, String message) {
        javafx.application.Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    @FXML
    private void setDefaultTheme() {
        try {
            javafx.scene.Parent root = App.scene.getRoot();
            root.getStylesheets().clear();

            if (isDefaultTheme) {
                // Currently styled — switch to plain
                isDefaultTheme = false;
                System.out.println("Switched to JavaFX default");
            } else {
                // Currently plain — switch to styled
                root.getStylesheets().add(
                        getClass().getResource("/files/styles.css").toExternalForm()
                );
                isDefaultTheme = true;
                System.out.println("Switched to theme");
            }
        } catch (Exception e) {
            System.out.println("CSS not found: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML private ImageView profileImageView;

    @FXML
    private void uploadProfilePicture() {
        // Open file chooser
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Profile Picture");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
        );

        File file = fileChooser.showOpenDialog(App.scene.getWindow());
        if (file == null) return;

        // Show the user their image locally immediately
        profileImageView.setImage(new Image(file.toURI().toString()));

        // Upload to Firebase Storage
        new Thread(() -> {
            try {
                GoogleCredentials credentials = GoogleCredentials.fromStream(
                        getClass().getResourceAsStream("/files/key.json")
                );

                Storage storage = StorageOptions.newBuilder()
                        .setCredentials(credentials)
                        .setProjectId("module6assignment-eee67")
                        .build()
                        .getService();

                BlobId blobId = BlobId.of("module6assignment-eee67.firebasestorage.app", "profiles/profile.jpg");
                BlobInfo blobInfo = BlobInfo.newBuilder(blobId)
                        .setContentType("image/jpeg")
                        .build();

                byte[] fileBytes = Files.readAllBytes(file.toPath());
                storage.create(blobInfo, fileBytes);

                javafx.application.Platform.runLater(() ->
                        showAlert("Success", "Profile picture uploaded successfully!")
                );

            } catch (Exception e) {
                e.printStackTrace();
                javafx.application.Platform.runLater(() ->
                        showAlert("Error", "Failed to upload: " + e.getMessage())
                );
            }
        }).start();
    }
}