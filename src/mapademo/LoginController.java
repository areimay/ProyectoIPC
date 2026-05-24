package mapademo;

import java.net.URL;
import java.util.ResourceBundle;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.value.ChangeListener;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;

import javafx.geometry.VPos;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import javafx.scene.text.Text;

import javafx.stage.Stage;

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

    // -----------------------------
    // VALIDACIÓN PASSWORD
    // -----------------------------

    private BooleanProperty validPassword;

    private ChangeListener<String> listenerPassword;

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        // ------------------------------------
        // CONTROL FULLSCREEN / RESIZE
        // ------------------------------------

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

        // ------------------------------------
        // VALIDACIÓN PASSWORD
        // ------------------------------------

        validPassword = new SimpleBooleanProperty(false);

        text_password.focusedProperty().addListener((observable, oldValue, newValue) -> {

            // Cuando el usuario sale del campo
            if (!newValue) {

                checkPassword();

                // Si es incorrecta, validar mientras escribe
                if (!validPassword.get()) {

                    if (listenerPassword == null) {

                        listenerPassword = (a, b, c) -> checkPassword();

                        text_password.textProperty().addListener(listenerPassword);
                    }
                }
            }
        });

        // Ocultar error al iniciar
        errorText.setVisible(false);
    }

    // ------------------------------------
    // VALIDAR PASSWORD
    // ------------------------------------

    private void checkPassword() {

        String password = text_password.getText();

        boolean isValid =
                upv.ipc.sportlib.User.checkPassword(password);

        validPassword.set(isValid);

        showError(
                isValid,
                text_password,
                "8-20 caracteres, mayúscula, minúscula, número y símbolo"
        );
    }

    // ------------------------------------
    // MOSTRAR ERROR VISUAL
    // ------------------------------------

    private void showError(
            boolean isValid,
            TextField field,
            String message
    ) {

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

    // ------------------------------------
    // LAYOUT
    // ------------------------------------

    private void updateLayout(boolean fullscreen) {

        if (fullscreen) {

            loginGrid.setMaxWidth(Double.MAX_VALUE);
            loginGrid.setMaxHeight(Double.MAX_VALUE);
            loginGrid.setVgap(2.0);

            if (loginGrid.getRowConstraints().size() > 5) {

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

            GridPane.setValignment(errorVBox, VPos.TOP);

        } else {

            loginGrid.setMaxWidth(600.0);
            loginGrid.setMaxHeight(400.0);
            loginGrid.setVgap(10.0);

            if (loginGrid.getRowConstraints().size() > 5) {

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

            GridPane.setValignment(errorVBox, VPos.TOP);
        }
    }

    // ------------------------------------
    // REGISTER
    // ------------------------------------

    @FXML
    private void pressedstart(ActionEvent event) {

        MainContainerController
                .getInstance()
                .setView("Register.fxml");
    }

    // ------------------------------------
    // LOGIN
    // ------------------------------------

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

            errorText.setText(
                    "ERROR: Introduce usuario y contraseña"
            );

            return;
        }

        try {

            boolean ok =
                    upv.ipc.sportlib.SportActivityApp
                            .getInstance()
                            .login(user, pass);

            // BACKDOOR TESTING
            if (!ok &&
                    (user.equals("a")
                            || user.equals("juan_23"))) {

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
                    // ignorar si ya existe
                }

                ok =
                        upv.ipc.sportlib.SportActivityApp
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
                        .updateAvatar();

                MainContainerController
                        .getInstance()
                        .loadViewCurrentActivity();

            } else {

                errorText.setVisible(true);

                errorText.setText(
                        "ERROR: Credenciales incorrectas"
                );
            }

        } catch (Exception e) {

            e.printStackTrace();

            errorText.setVisible(true);

            errorText.setText(
                    "ERROR: Fallo al conectar con la base de datos"
            );
        }
    }
}