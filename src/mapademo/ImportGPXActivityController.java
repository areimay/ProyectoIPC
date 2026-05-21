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

    @FXML
    private void handleChooseFile(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select GPX File");
        
        fileChooser.getExtensionFilters().addAll(
            new ExtensionFilter("GPX Files (*.gpx)", "*.gpx"),
            new ExtensionFilter("All Files", "*.*")
        );
        
        File file = fileChooser.showOpenDialog(btnChoose.getScene().getWindow());
        
        if (file != null) {
            String name = file.getName().toLowerCase();
            if (name.endsWith(".gpx")) {
                selectedFile = file;
                selectedFileLabel.setText(file.getName());
                selectedFileLabel.setStyle("-fx-text-fill: black; -fx-font-style: normal;");
                messageLabel.setText("File loaded successfully! Ready to save.");
                messageLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
                btnSave.setDisable(false);
            } else {
                selectedFile = null;
                selectedFileLabel.setText("No file selected");
                selectedFileLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-style: italic;");
                messageLabel.setText("Error: The selected file is not in GPX format.");
                messageLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                btnSave.setDisable(true);
            }
        }
    }

    @FXML
    private void handleSaveActivity(ActionEvent event) {
        if (selectedFile == null) {
            return;
        }
        
        try {
            Activity activity = SportActivityApp.getInstance().importActivity(selectedFile);
            
            if (activity != null) {
                MainContainerController.getInstance().setCurrentActivity(activity);
                MainContainerController.getInstance().loadViewCurrentActivity();
            } else {
                messageLabel.setText("Error: The library could not parse the GPX file.");
                messageLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
            }
        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Error importing GPX: " + e.getMessage());
            messageLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
        }
    }
}
