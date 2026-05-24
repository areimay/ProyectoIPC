package mapademo;

import java.io.File;
import java.net.URL;
import java.time.LocalDate;
import java.util.ResourceBundle;
import javafx.beans.binding.Bindings;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;
import upv.ipc.sportlib.SportActivityApp;
import upv.ipc.sportlib.User;

public class ProfileController implements Initializable {

    @FXML
    private TextField text_nickname;
    @FXML
    private TextField text_email;
    @FXML
    private PasswordField text_password;
    @FXML
    private PasswordField text_confirm_password;
    @FXML
    private DatePicker birthdate_picker;
    @FXML
    private ImageView avatar_image;
    @FXML
    private Button saveButton;
    @FXML
    private Text error_email;
    @FXML
    private Text error_password;
    @FXML
    private Text error_confirm;
    @FXML
    private Text error_birthdate;

    private String avatarPath = null;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        SportActivityApp app = SportActivityApp.getInstance();
        User currentUser = app.getCurrentUser();

        if (currentUser != null) {
            text_nickname.setText(currentUser.getNickName());
            text_email.setText(currentUser.getEmail());
            birthdate_picker.setValue(currentUser.getBirthDate());
            
            avatarPath = currentUser.getAvatarPath();
            Image avatar = currentUser.getAvatar();
            if (avatar != null) {
                avatar_image.setImage(avatar);
            } else {
                avatar_image.setImage(new Image(getClass().getResource("/resources/default_avatar.png").toExternalForm()));
            }
        }

        // Error visibility bindings
        error_email.visibleProperty().bind(
            Bindings.createBooleanBinding(() -> {
                String email = text_email.getText();
                return email != null && !email.isEmpty() && !User.checkEmail(email);
            }, text_email.textProperty())
        );

        error_password.visibleProperty().bind(
            Bindings.createBooleanBinding(() -> {
                String pass = text_password.getText();
                // Password can be empty (meaning no change)
                if (pass == null || pass.isEmpty()) {
                    return false;
                }
                return !User.checkPassword(pass);
            }, text_password.textProperty())
        );

        error_confirm.visibleProperty().bind(
            Bindings.createBooleanBinding(() -> {
                String pass = text_password.getText();
                String confirm = text_confirm_password.getText();
                if (pass == null) pass = "";
                if (confirm == null) confirm = "";
                // If password is not empty, confirm must match
                if (!pass.isEmpty() && !pass.equals(confirm)) {
                    return true;
                }
                return false;
            }, text_password.textProperty(), text_confirm_password.textProperty())
        );

        error_birthdate.visibleProperty().bind(
            Bindings.createBooleanBinding(() -> {
                LocalDate birth = birthdate_picker.getValue();
                return birth != null && !User.isOlderThan(birth, 12);
            }, birthdate_picker.valueProperty())
        );

        // Save button disable binding
        saveButton.disableProperty().bind(
            Bindings.createBooleanBinding(() -> {
                String email = text_email.getText();
                String pass = text_password.getText();
                String confirm = text_confirm_password.getText();
                LocalDate birth = birthdate_picker.getValue();
                
                if (email == null || email.isEmpty() || birth == null) {
                    return true;
                }
                
                boolean emailValid = User.checkEmail(email);
                boolean ageValid = User.isOlderThan(birth, 12);
                
                boolean passValid = true;
                boolean confirmValid = true;
                if (pass != null && !pass.isEmpty()) {
                    passValid = User.checkPassword(pass);
                    confirmValid = pass.equals(confirm);
                }
                
                return !(emailValid && ageValid && passValid && confirmValid);
            }, 
            text_email.textProperty(), 
            text_password.textProperty(), 
            text_confirm_password.textProperty(),
            birthdate_picker.valueProperty())
        );
    }

    @FXML
    private void onSelectAvatarClicked() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Avatar Image");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );
        File selectedFile = fileChooser.showOpenDialog(text_nickname.getScene().getWindow());
        if (selectedFile != null) {
            avatarPath = selectedFile.getAbsolutePath();
            avatar_image.setImage(new Image(selectedFile.toURI().toString()));
        }
    }

    @FXML
    private void onSaveClicked(ActionEvent event) {
        try {
            String email = text_email.getText();
            String pass = text_password.getText();
            LocalDate birth = birthdate_picker.getValue();
            
            SportActivityApp app = SportActivityApp.getInstance();
            
            if (pass == null || pass.isEmpty()) {
                pass = app.getCurrentUser().getPassword();
            }

            app.updateCurrentUser(email, pass, birth, avatarPath);
            
            MainContainerController.getInstance().updateAvatar();
            
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Profile Update");
            alert.setHeaderText(null);
            alert.setContentText("Profile updated successfully!");
            alert.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onCancelClicked(ActionEvent event) {
        // Just reload the profile page to discard changes
        MainContainerController.getInstance().setView("Profile.fxml");
    }
}
