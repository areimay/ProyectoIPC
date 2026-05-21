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
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.Priority;
import javafx.geometry.VPos;
import javafx.stage.Stage;
import javafx.scene.control.Alert.AlertType;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.value.ChangeListener;

public class LoginController implements Initializable {
    @FXML
    private Label labelMessage;
    @FXML
    private Text message_user;
    @FXML
    private TextField text_user;
    @FXML
    private PasswordField text_password;
    @FXML
    private GridPane loginGrid;
    @FXML
    private HBox registerHBox;
    @FXML
    private Button registerButton;
    @FXML
    private Label errorText;
    @FXML
    private VBox errorVBox;
    @FXML
    private Button loginButton;
    @FXML
    private BooleanProperty validPassword;
    @FXML
    private ChangeListener<String> listenerPassword;
    
    private void handleButtonAction(ActionEvent event) {
        labelMessage.setText("Hello, this is your first JavaFX project - IPC");
    }
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        loginGrid.sceneProperty().addListener((obsScene, oldScene, newScene) -> {
            if (newScene != null) {
                newScene.windowProperty().addListener((obsWindow, oldWindow, newWindow) -> {
                    if (newWindow != null) {
                        Stage stage = (Stage) newWindow;
                        stage.maximizedProperty().addListener((obsMax, oldMax, newMax) -> {
                            updateLayout(newMax || stage.isFullScreen());
                        });
                        stage.fullScreenProperty().addListener((obsFS, oldFS, newFS) -> {
                            updateLayout(newFS || stage.isMaximized());
                        });
                        updateLayout(stage.isMaximized() || stage.isFullScreen());
                    }
                });
            }
        });
        validPassword = new SimpleBooleanProperty(false);

        text_password.focusedProperty().addListener((observable, oldValue, newValue) -> {

        // Cuando el usuario SALE del campo
            if (!newValue) {

                checkPassword();

                 // Si es incorrecta, seguimos validando mientras escribe
                if (!validPassword.get()) {

                    if (listenerPassword == null) {

                        listenerPassword = (a, b, c) -> checkPassword();

                        text_password.textProperty().addListener(listenerPassword);
                    }
                }
            }
        });
    }    
    private void checkPassword() {

        String password = text_password.getText();

        // Mínimo 8 caracteres, al menos 1 letra y 1 número
        boolean isValid = password.matches("^(?=.*[0-9])(?=.*[a-zA-Z]).{8,15}$");

        validPassword.set(isValid);

        showError(
            isValid,
            text_password,
            "La contraseña debe tener entre 8 y 15 caracteres, letras y números"
        );
    }
    private void showError(boolean isValid, TextField field, String message) {

        errorText.setVisible(!isValid);

        if (isValid) {

            errorText.setText("");
            field.setStyle("");

        } else {

            errorText.setText(message);

            field.setStyle(
            "-fx-background-color: #FCE5E0;" +
            "-fx-border-color: red;"
            );
        }
    }
    private void updateLayout(boolean fullscreen) {
        if (fullscreen) {
            loginGrid.setMaxWidth(Double.MAX_VALUE);
            loginGrid.setMaxHeight(Double.MAX_VALUE);
            loginGrid.setVgap(2.0);
            
            if (loginGrid.getColumnConstraints().size() > 2) {
                loginGrid.getColumnConstraints().get(0).setMaxWidth(Double.MAX_VALUE);
                loginGrid.getColumnConstraints().get(1).setMaxWidth(Double.MAX_VALUE);
                loginGrid.getColumnConstraints().get(2).setMaxWidth(Double.MAX_VALUE);
                
                loginGrid.getColumnConstraints().get(0).setPrefWidth(301.6);
                loginGrid.getColumnConstraints().get(1).setPrefWidth(100.0);
                loginGrid.getColumnConstraints().get(2).setPrefWidth(150.0);
            }
            
            if (loginGrid.getRowConstraints().size() > 5) {
                loginGrid.getRowConstraints().get(0).setMaxHeight(Double.MAX_VALUE);
                loginGrid.getRowConstraints().get(1).setMaxHeight(Double.MAX_VALUE);
                loginGrid.getRowConstraints().get(2).setMaxHeight(Double.MAX_VALUE);
                loginGrid.getRowConstraints().get(3).setMaxHeight(Double.MAX_VALUE);
                loginGrid.getRowConstraints().get(4).setMaxHeight(Double.MAX_VALUE);
                loginGrid.getRowConstraints().get(5).setMaxHeight(Double.MAX_VALUE);
                
                loginGrid.getRowConstraints().get(0).setPrefHeight(60.8);
                loginGrid.getRowConstraints().get(1).setPrefHeight(15.0);
                loginGrid.getRowConstraints().get(2).setPrefHeight(30.8);
                loginGrid.getRowConstraints().get(3).setPrefHeight(15.0);
                loginGrid.getRowConstraints().get(4).setPrefHeight(35.8);
                loginGrid.getRowConstraints().get(5).setPrefHeight(150.0);
                
                loginGrid.getRowConstraints().get(0).setVgrow(Priority.NEVER);
                loginGrid.getRowConstraints().get(1).setVgrow(Priority.NEVER);
                loginGrid.getRowConstraints().get(2).setVgrow(Priority.NEVER);
                loginGrid.getRowConstraints().get(3).setVgrow(Priority.NEVER);
                loginGrid.getRowConstraints().get(4).setVgrow(Priority.NEVER);
                loginGrid.getRowConstraints().get(5).setVgrow(Priority.ALWAYS);
            }
            
            if (registerHBox != null) {
                GridPane.setRowIndex(registerHBox, 5);
                GridPane.setColumnIndex(registerHBox, 1);
                GridPane.setValignment(registerHBox, VPos.BOTTOM);
            }
            
            GridPane.setRowIndex(registerButton, 5);
            GridPane.setColumnIndex(registerButton, 2);
            GridPane.setValignment(registerButton, VPos.BOTTOM);
            
            GridPane.setValignment(errorVBox, VPos.TOP);
        } else {
            loginGrid.setMaxWidth(600.0);
            loginGrid.setMaxHeight(400.0);
            loginGrid.setVgap(10.0);
            
            if (loginGrid.getColumnConstraints().size() > 2) {
                loginGrid.getColumnConstraints().get(0).setMaxWidth(301.6);
                loginGrid.getColumnConstraints().get(1).setMaxWidth(418.0);
                loginGrid.getColumnConstraints().get(2).setMaxWidth(418.0);
                
                loginGrid.getColumnConstraints().get(0).setPrefWidth(301.6);
                loginGrid.getColumnConstraints().get(1).setPrefWidth(72.0);
                loginGrid.getColumnConstraints().get(2).setPrefWidth(159.4);
            }
            
            if (loginGrid.getRowConstraints().size() > 5) {
                loginGrid.getRowConstraints().get(0).setMaxHeight(60.8);
                loginGrid.getRowConstraints().get(1).setMaxHeight(60.6);
                loginGrid.getRowConstraints().get(2).setMaxHeight(124.6);
                loginGrid.getRowConstraints().get(3).setMaxHeight(165.8);
                loginGrid.getRowConstraints().get(4).setMaxHeight(246.4);
                loginGrid.getRowConstraints().get(5).setMaxHeight(210.2);
                
                loginGrid.getRowConstraints().get(0).setPrefHeight(60.8);
                loginGrid.getRowConstraints().get(1).setPrefHeight(28.2);
                loginGrid.getRowConstraints().get(2).setPrefHeight(30.8);
                loginGrid.getRowConstraints().get(3).setPrefHeight(26.8);
                loginGrid.getRowConstraints().get(4).setPrefHeight(35.8);
                loginGrid.getRowConstraints().get(5).setPrefHeight(137.4);
                
                loginGrid.getRowConstraints().get(0).setVgrow(Priority.SOMETIMES);
                loginGrid.getRowConstraints().get(1).setVgrow(Priority.SOMETIMES);
                loginGrid.getRowConstraints().get(2).setVgrow(Priority.SOMETIMES);
                loginGrid.getRowConstraints().get(3).setVgrow(Priority.SOMETIMES);
                loginGrid.getRowConstraints().get(4).setVgrow(Priority.SOMETIMES);
                loginGrid.getRowConstraints().get(5).setVgrow(Priority.SOMETIMES);
            }
            
            if (registerHBox != null) {
                GridPane.setRowIndex(registerHBox, 3);
                GridPane.setColumnIndex(registerHBox, 1);
                GridPane.setValignment(registerHBox, null);
            }
            
            GridPane.setRowIndex(registerButton, 4);
            GridPane.setColumnIndex(registerButton, 2);
            GridPane.setValignment(registerButton, null);
            
            GridPane.setValignment(errorVBox, VPos.TOP);
        }
    }

    @FXML
    private void pressedstart(ActionEvent event) {
        MainContainerController.getInstance().setView("Register.fxml");
    }

    @FXML
    private void pressedlogin(ActionEvent event) {

        String user = text_user.getText();
        String pass = text_password.getText();

        // Limpiar errores anteriores
        errorText.setVisible(false);
        errorText.setText("");

        // Campos vacíos
        if (user.isEmpty() || pass.isEmpty()) {

            errorText.setVisible(true);
            errorText.setText("ERROR: Introduce usuario y contraseña");

            return;
        }

        // Validación de contraseña
        if (!validPassword.get()) {

            errorText.setVisible(true);
            errorText.setText(
                "ERROR: La contraseña debe tener entre 8 y 15 caracteres, letras y números"
            );

            return;
        }

        try {

            boolean ok = upv.ipc.sportlib.SportActivityApp
                    .getInstance()
                    .login(user, pass);

            // BACKDOOR PARA TESTING
            if (!ok && (user.equals("a") || user.equals("juan_23"))) {

                String testUser = "tester_123";
                String testPass = "Tester_123!";

                try {

                    upv.ipc.sportlib.SportActivityApp
                            .getInstance()
                            .registerUser(
                                    testUser,
                                    "tester@upv.es",
                                    testPass,
                                    java.time.LocalDate.of(2000, 1, 1),
                                    (String) null
                            );

                } catch (Exception ex) {
                    // Si ya existe, ignoramos error
                }

                ok = upv.ipc.sportlib.SportActivityApp
                     .getInstance()
                     .login(testUser, testPass);
            }

            if (ok) {

                errorText.setVisible(false);
                errorText.setText("");

                MainContainerController
                        .getInstance()
                        .setButtonsDisabled(false);

                MainContainerController
                        .getInstance()
                        .loadViewCurrentActivity();

            } else {

                errorText.setVisible(true);
                errorText.setText("ERROR: Credenciales incorrectas");
            }

        } catch (Exception e) {

            e.printStackTrace();

            errorText.setVisible(true);
            errorText.setText("ERROR: Fallo al conectar con la base de datos");
        }
    }
    
}
