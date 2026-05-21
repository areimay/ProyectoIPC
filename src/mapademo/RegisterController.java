/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mapademo;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;

public class RegisterController implements Initializable {
    @FXML
    private Label labelMessage;
    @FXML
    private Text message_user;
    @FXML
    private TextField text_user;

    private void handleButtonAction(ActionEvent event) {
        labelMessage.setText("Hello, this is your first JavaFX project - IPC");
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
    }

    @FXML
    private void onLoginClicked(ActionEvent event) {
        MainContainerController.getInstance().setView("Login.fxml");
    }

    @FXML
    private void onRegisterClicked(ActionEvent event) {
        MainContainerController.getInstance().setView("Login.fxml");
    }
}
