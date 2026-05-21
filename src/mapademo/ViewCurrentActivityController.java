package mapademo;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;

public class ViewCurrentActivityController {

    @FXML
    private void goToActivityHistory(ActionEvent event) {
        MainContainerController.getInstance().setView("ActivityHistory.fxml");
    }
}
