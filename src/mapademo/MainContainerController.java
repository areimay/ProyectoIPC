package mapademo;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.image.Image;
import upv.ipc.sportlib.Activity;
import upv.ipc.sportlib.SportActivityApp;
import upv.ipc.sportlib.User;

public class MainContainerController implements Initializable {

    private static MainContainerController instance;

    @FXML
    private StackPane centerPane;
    @FXML
    private Button btnProfile;
    @FXML
    private ImageView imgProfile;
    @FXML
    private Button btnSession;
    @FXML
    private Button btnActivity;
    @FXML
    private Button btnMap;
    @FXML
    private Button btnImport;
    @FXML
    private Button btnCurrent;
    @FXML
    private Button btnLogout;
    private static User lastUser;
    
    public static MainContainerController getInstance() {
        return instance;
    }

    public void updateAvatar() {
        upv.ipc.sportlib.User user = SportActivityApp.getInstance().getCurrentUser();
        if (user != null && user.getAvatar() != null) {
            imgProfile.setImage(user.getAvatar());
        } else {
            imgProfile.setImage(new Image(getClass().getResource("/resources/default_avatar.png").toExternalForm()));
        }
    }

    public void setView(String fxml) {
        loadView(fxml);
    }

    public void setButtonsDisabled(boolean disabled) {
        btnProfile.setDisable(disabled);
        btnSession.setDisable(disabled);
        btnActivity.setDisable(disabled);
        btnMap.setDisable(disabled);
        btnImport.setDisable(disabled);
        btnCurrent.setDisable(disabled);
        btnLogout.setDisable(disabled);
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        instance = this;
        setButtonsDisabled(true);
        loadView("InitialPage.fxml");
    }

    @FXML
    private void loadProfile(ActionEvent event) {
        loadView("Profile.fxml");
        selectButton(btnProfile);
    }

    @FXML
    private void loadSessionHistory(ActionEvent event) {
        loadView("SessionHistory.fxml");
        selectButton(btnSession);
    }

    @FXML
    private void loadActivityHistory(ActionEvent event) {
        loadView("ActivityHistory.fxml");
        selectButton(btnActivity);
    }

    @FXML
    private void loadMapManagement(ActionEvent event) {
        loadView("MapManagement.fxml");
        selectButton(btnMap);
    }

    @FXML
    private void loadImportGPX(ActionEvent event) {
        loadView("ImportGPXActivity.fxml");
        selectButton(btnImport);
    }

    private upv.ipc.sportlib.Activity currentActivity = null;

    public void setCurrentActivity(upv.ipc.sportlib.Activity currentActivity) {
        this.currentActivity = currentActivity;
    }

    public upv.ipc.sportlib.Activity getCurrentActivity() {
        return this.currentActivity;
    }

    public void loadViewCurrentActivity() {
        if (currentActivity != null) {
            loadView("FXMLDocument.fxml");
        } else {
            loadView("ViewCurrentActivity.fxml");
        }
        selectButton(btnCurrent);
    }

    @FXML
    private void loadViewCurrentActivity(ActionEvent event) {
        loadViewCurrentActivity();
    }
    public static User getLastUser() {
        return lastUser;
    }
    @FXML
    private void logout(ActionEvent event) {

        try {

            lastUser =
                SportActivityApp.getInstance()
                        .getCurrentUser();

            SportActivityApp.getInstance().logout();

        } catch (Exception e) {

             e.printStackTrace();
        }

        setButtonsDisabled(true);

        selectButton(null);

        loadView("Login.fxml");
    }

    private void selectButton(Button selectedButton) {
        btnProfile.getStyleClass().remove("selected");
        btnSession.getStyleClass().remove("selected");
        btnActivity.getStyleClass().remove("selected");
        btnMap.getStyleClass().remove("selected");
        btnImport.getStyleClass().remove("selected");
        btnCurrent.getStyleClass().remove("selected");

        if (selectedButton != null) {
            selectedButton.getStyleClass().add("selected");
        }
    }

    private void loadView(String fxml) {
        try {
            Parent view = FXMLLoader.load(getClass().getResource(fxml));
            centerPane.getChildren().clear();
            centerPane.getChildren().add(view);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
