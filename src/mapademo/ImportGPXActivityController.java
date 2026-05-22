package mapademo;

import java.io.File;
import java.net.URL;
import java.util.ResourceBundle;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;

import javafx.scene.control.Button;
import javafx.scene.control.Label;

import javafx.stage.FileChooser;
import javafx.stage.FileChooser.ExtensionFilter;

import upv.ipc.sportlib.Activity;
import upv.ipc.sportlib.SportActivityApp;

public class ImportGPXActivityController implements Initializable {

    @FXML
    private Label selectedFileLabel;

    @FXML
    private Label messageLabel;

    @FXML
    private Button btnSave;

    @FXML
    private Button btnChoose;

    private File selectedFile;

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        messageLabel.setText("");

        selectedFileLabel.setText("No file selected");

        btnSave.setDisable(true);
    }

    // ---------------------------------------------------
    // SELECT GPX FILE
    // ---------------------------------------------------

    @FXML
    private void handleChooseFile(ActionEvent event) {

        FileChooser fileChooser = new FileChooser();

        fileChooser.setTitle("Select GPX File");

        fileChooser.getExtensionFilters().addAll(
                new ExtensionFilter("GPX Files (*.gpx)", "*.gpx")
        );

        File file = fileChooser.showOpenDialog(
                btnChoose.getScene().getWindow()
        );

        // Usuario cancela
        if (file == null) {
            return;
        }

        String name = file.getName().toLowerCase();

        // Validar extensión
        if (!name.endsWith(".gpx")) {

            selectedFile = null;

            selectedFileLabel.setText("No file selected");

            selectedFileLabel.setStyle(
                    "-fx-text-fill: #7f8c8d; -fx-font-style: italic;"
            );

            showMessage(
                    "Error: The selected file is not a GPX file.",
                    true
            );

            btnSave.setDisable(true);

            return;
        }

        // Archivo válido
        selectedFile = file;

        selectedFileLabel.setText(file.getName());

        selectedFileLabel.setStyle(
                "-fx-text-fill: black; -fx-font-style: normal;"
        );

        showMessage(
                "GPX file selected successfully.",
                false
        );

        btnSave.setDisable(false);
    }

    // ---------------------------------------------------
    // IMPORT ACTIVITY
    // ---------------------------------------------------

    @FXML
    private void handleSaveActivity(ActionEvent event) {

        if (selectedFile == null) {

            showMessage(
                    "Please select a GPX file first.",
                    true
            );

            return;
        }

        try {

            // UX
            btnSave.setDisable(true);

            btnSave.setText("IMPORTING...");

            showMessage(
                    "Importing activity...",
                    false
            );

            // Importar actividad
            Activity activity =
                    SportActivityApp
                            .getInstance()
                            .importActivity(selectedFile);

            // Error parsing
            if (activity == null) {

                showMessage(
                        "Error: The GPX file could not be parsed.",
                        true
                );

                return;
            }

            // Correcto
            showMessage(
                    "Activity imported successfully!",
                    false
            );

            // Guardar actividad actual
            MainContainerController
                    .getInstance()
                    .setCurrentActivity(activity);

            // Ir a pantalla actividad
            MainContainerController
                    .getInstance()
                    .loadViewCurrentActivity();

        } catch (Exception e) {

            e.printStackTrace();

            showMessage(
                    "Error importing activity: " + e.getMessage(),
                    true
            );

        } finally {

            btnSave.setDisable(false);

            btnSave.setText("SAVE AND SEE ACTIVITY");
        }
    }

    // ---------------------------------------------------
    // SHOW MESSAGE
    // ---------------------------------------------------

    private void showMessage(String text, boolean error) {

        messageLabel.setText(text);

        if (error) {

            messageLabel.setStyle(
                    "-fx-text-fill: red; -fx-font-weight: bold;"
            );

        } else {

            messageLabel.setStyle(
                    "-fx-text-fill: green; -fx-font-weight: bold;"
            );
        }
    }
}