package mapademo;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import upv.ipc.sportlib.SportActivityApp;
import upv.ipc.sportlib.Activity;
import java.util.List;

public class ViewCurrentActivityController implements Initializable {

    @FXML
    private Button btnHistory;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        try {
            List<Activity> activities = SportActivityApp.getInstance().getUserActivities();
            if (activities == null || activities.isEmpty()) {
                btnHistory.setDisable(true);
            } else {
                btnHistory.setDisable(false);
            }
        } catch (Exception e) {
            e.printStackTrace();
            btnHistory.setDisable(true);
        }
    }

    @FXML
    private void goToActivityHistory(ActionEvent event) {
        MainContainerController.getInstance().setView("ActivityHistory.fxml");
    }

    @FXML
    private void goToImport(ActionEvent event) {
        MainContainerController.getInstance().setView("ImportGPXActivity.fxml");
    }
}
