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

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Ocultar error al iniciar
        errorText.setVisible(false);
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