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

    public static MainContainerController getInstance() {
        return instance;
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
    }

    @FXML
    private void loadSessionHistory(ActionEvent event) {
        loadView("SessionHistory.fxml");
    }

    @FXML
    private void loadActivityHistory(ActionEvent event) {
        loadView("ActivityHistory.fxml");
    }

    @FXML
    private void loadMapManagement(ActionEvent event) {
        loadView("MapManagement.fxml");
    }

    @FXML
    private void loadImportGPX(ActionEvent event) {
        loadView("ImportGPXActivity.fxml");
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
    }

    @FXML
    private void loadViewCurrentActivity(ActionEvent event) {
        loadViewCurrentActivity();
    }

    @FXML
    private void logout(ActionEvent event) {
        setButtonsDisabled(true);
        loadView("Login.fxml");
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
