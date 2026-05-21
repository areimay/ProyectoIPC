/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package mapademo;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.Initializable;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;

public class InitialPageController implements Initializable {

    @Override
    public void initialize(URL url, ResourceBundle rb) {
    }

    @FXML
    private void onLoginClicked(ActionEvent event) {
        MainContainerController.getInstance().setView("Login.fxml");
    }

    @FXML
    private void onRegisterClicked(ActionEvent event) {
        MainContainerController.getInstance().setView("Register.fxml");
    }
}
