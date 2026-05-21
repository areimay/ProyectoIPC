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

public class MainContainerController implements Initializable {

    @FXML
    private StackPane centerPane;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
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

    @FXML
    private void loadViewCurrentActivity(ActionEvent event) {
        loadView("FXMLDocument.fxml");
    }

    @FXML
    private void logout(ActionEvent event) {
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
