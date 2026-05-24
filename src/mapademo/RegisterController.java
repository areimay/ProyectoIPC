/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mapademo;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.beans.binding.Bindings;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;
import java.time.LocalDate;
import javafx.scene.image.ImageView;
import javafx.scene.image.Image;
import javafx.stage.FileChooser;
import java.io.File;
import javafx.scene.control.Alert;

public class RegisterController implements Initializable {
    @FXML
    private Label labelMessage;
    @FXML
    private Text message_user;
    @FXML
    private TextField text_user;
    @FXML
    private TextField text_user1;
    @FXML
    private PasswordField text_password;
    @FXML
    private DatePicker birthdate_picker;
    @FXML
    private Button registerButton;
    @FXML
    private Text error_nickname;
    @FXML
    private Text error_email;
    @FXML
    private Text error_password;
    @FXML
    private Text error_birthdate;
    @FXML
    private ImageView avatar_preview;

    private String avatarPath = null;

    @FXML
    private void onSelectAvatarClicked() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Avatar Image");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );
        File selectedFile = fileChooser.showOpenDialog(text_user.getScene().getWindow());
        if (selectedFile != null) {
            avatarPath = selectedFile.getAbsolutePath();
            avatar_preview.setImage(new Image(selectedFile.toURI().toString()));
        }
    }

    private void handleButtonAction(ActionEvent event) {
        labelMessage.setText("Hello, this is your first JavaFX project - IPC");
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        registerButton.disableProperty().bind(
            Bindings.createBooleanBinding(() -> {
                String nick = text_user.getText();
                String email = text_user1.getText();
                String pass = text_password.getText();
                LocalDate birth = birthdate_picker.getValue();
                
                if (nick == null || email == null || pass == null || birth == null) {
                    return true;
                }
                
                boolean nickValid = upv.ipc.sportlib.User.checkNickName(nick);
                boolean emailValid = upv.ipc.sportlib.User.checkEmail(email);
                boolean passValid = upv.ipc.sportlib.User.checkPassword(pass);
                boolean ageValid = upv.ipc.sportlib.User.isOlderThan(birth, 12);
                
                return !(nickValid && emailValid && passValid && ageValid);
            }, 
            text_user.textProperty(), 
            text_user1.textProperty(), 
            text_password.textProperty(), 
            birthdate_picker.valueProperty())
        );

        error_nickname.visibleProperty().bind(
            Bindings.createBooleanBinding(() -> {
                String nick = text_user.getText();
                return nick != null && !nick.isEmpty() && !upv.ipc.sportlib.User.checkNickName(nick);
            }, text_user.textProperty())
        );

        error_email.visibleProperty().bind(
            Bindings.createBooleanBinding(() -> {
                String email = text_user1.getText();
                return email != null && !email.isEmpty() && !upv.ipc.sportlib.User.checkEmail(email);
            }, text_user1.textProperty())
        );

        error_password.visibleProperty().bind(
            Bindings.createBooleanBinding(() -> {
                String pass = text_password.getText();
                return pass != null && !pass.isEmpty() && !upv.ipc.sportlib.User.checkPassword(pass);
            }, text_password.textProperty())
        );

        error_birthdate.visibleProperty().bind(
            Bindings.createBooleanBinding(() -> {
                LocalDate birth = birthdate_picker.getValue();
                return birth != null && !upv.ipc.sportlib.User.isOlderThan(birth, 12);
            }, birthdate_picker.valueProperty())
        );
    }

    @FXML
    private void onLoginClicked(ActionEvent event) {
        MainContainerController.getInstance().setView("Login.fxml");
    }

    @FXML
    private void onRegisterClicked(ActionEvent event) {
        try {
            String user = text_user.getText();
            String pass = text_password.getText();
            
            boolean registered = upv.ipc.sportlib.SportActivityApp.getInstance().registerUser(
                user,
                text_user1.getText(),
                pass,
                birthdate_picker.getValue(),
                avatarPath
            );
            
            if (registered) {
                boolean loggedIn = upv.ipc.sportlib.SportActivityApp.getInstance().login(user, pass);
                if (loggedIn) {
                    MainContainerController.getInstance().setButtonsDisabled(false);
                    MainContainerController.getInstance().updateAvatar();
                    MainContainerController.getInstance().loadViewCurrentActivity();
                } else {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Error");
                    alert.setHeaderText("Login Failed");
                    alert.setContentText("Could not log in after registration.");
                    alert.showAndWait();
                }
            } else {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error");
                alert.setHeaderText("Registration Failed");
                alert.setContentText("Username might already be taken or an internal error occurred.");
                alert.showAndWait();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Registration Error");
            alert.setContentText("An unexpected error occurred: " + e.getMessage());
            alert.showAndWait();
        }
    }
}
