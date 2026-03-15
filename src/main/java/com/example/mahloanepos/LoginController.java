package com.example.mahloanepos;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;

public class LoginController {

    @FXML private ImageView     logoImage;
    @FXML private TextField     usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button        enterBtn;

    @FXML
    public void initialize() {
        ScaleTransition scale = new ScaleTransition(Duration.millis(800), logoImage);
        scale.setFromX(0.3);
        scale.setFromY(0.3);
        scale.setToX(1.0);
        scale.setToY(1.0);
        scale.play();

        FadeTransition fade = new FadeTransition(Duration.millis(1200), enterBtn);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);
        fade.setDelay(Duration.millis(500));
        fade.play();
    }

    @FXML
    private void enterRestaurant() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    HelloApplication.class.getResource("hello-view.fxml")
            );
            Stage stage = (Stage) enterBtn.getScene().getWindow();
            Scene scene = new Scene(loader.load(), stage.getWidth(), stage.getHeight());
            scene.getStylesheets().add(
                    HelloApplication.class.getResource("style.css").toExternalForm()
            );
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
