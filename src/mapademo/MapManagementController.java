package mapademo;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Separator;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.scene.control.ListView;
import javafx.scene.control.ListCell;
import javafx.scene.layout.HBox;
import javafx.geometry.Pos;
import java.io.File;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.binding.Bindings;
import javafx.event.ActionEvent;
import javafx.stage.FileChooser;
import upv.ipc.sportlib.MapRegion;
import upv.ipc.sportlib.SportActivityApp;

public class MapManagementController implements Initializable {

    @FXML
    private AnchorPane rootPane;
    @FXML
    private VBox mainGrid;
    @FXML
    private GridPane row0Grid;
    @FXML
    private GridPane row1Grid;
    @FXML
    private GridPane row2Grid;
    @FXML
    private GridPane row3Grid;
    @FXML
    private ListView<MapRegion> mapListView;
    @FXML
    private TextField textMapName;
    @FXML
    private TextField textMinLatSouth;
    @FXML
    private TextField textMinLatNorth;
    @FXML
    private TextField textMinLonWest;
    @FXML
    private TextField textMinLonEast;
    @FXML
    private Label labelLoaded;
    @FXML
    private Button buttonSaveMap;
    @FXML
    private Separator dividerLine;
    @FXML
    private Label labelSelectJPG;
    @FXML
    private Button buttonSelectFile;
    @FXML
    private Label labelErrorJPG;
    @FXML
    private Label labelMapName1;
    @FXML
    private Label labelMapName2;
    @FXML
    private Label labelMapName3;
    @FXML
    private Label labelBoundingBoxTitle;
    @FXML
    private Label labelErrorCoords1;
    @FXML
    private Label labelErrorCoords2;
    @FXML
    private Label labelErrorMapName;
    @FXML
    private Label labelMyMaps;
    @FXML
    private Label labelMinLatSouth;
    @FXML
    private Label labelMinLatNorth;
    @FXML
    private Label labelMinLonWest;
    @FXML
    private Label labelMinLonEast;

    private ObjectProperty<File> selectedMapFile = new SimpleObjectProperty<>();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        labelErrorCoords1.managedProperty().bind(labelErrorCoords1.visibleProperty());
        labelErrorCoords2.managedProperty().bind(labelErrorCoords2.visibleProperty());
        labelErrorMapName.managedProperty().bind(labelErrorMapName.visibleProperty());
        labelErrorJPG.managedProperty().bind(labelErrorJPG.visibleProperty());
        labelLoaded.managedProperty().bind(labelLoaded.visibleProperty());
        
        labelErrorCoords1.visibleProperty().bind(Bindings.createBooleanBinding(this::hasInvalidCoordinate, textMinLatSouth.textProperty(), textMinLatNorth.textProperty(), textMinLonWest.textProperty(), textMinLonEast.textProperty()));
        labelErrorCoords2.visibleProperty().bind(labelErrorCoords1.visibleProperty());
        
        labelErrorMapName.visibleProperty().bind(Bindings.createBooleanBinding(() -> {
            return selectedMapFile.get() != null && textMapName.getText().trim().isEmpty();
        }, selectedMapFile, textMapName.textProperty()));
        
        buttonSaveMap.disableProperty().bind(Bindings.createBooleanBinding(() -> {
            return selectedMapFile.get() == null || hasInvalidCoordinate() || hasEmptyCoordinate() || textMapName.getText().trim().isEmpty();
        }, textMinLatSouth.textProperty(), textMinLatNorth.textProperty(), textMinLonWest.textProperty(), textMinLonEast.textProperty(), textMapName.textProperty(), selectedMapFile));

        mapListView.setCellFactory(lv -> new ListCell<MapRegion>() {
            @Override
            protected void updateItem(MapRegion map, boolean empty) {
                super.updateItem(map, empty);
                if (empty || map == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    HBox hbox = new HBox();
                    hbox.setAlignment(Pos.CENTER_RIGHT);
                    hbox.setSpacing(15.0);
                    
                    double sizeMB = 0;
                    if (map.getImagePath() != null) {
                        try {
                            sizeMB = new File(map.getImagePath()).length() / 1048576.0;
                        } catch (Exception e) {
                            // ignore, sizeMB remains 0
                        }
                    }
                    String formattedSize = String.format("%.1f", sizeMB);
                    Label nameLabel = new Label((map.getName() != null ? map.getName() : "Unknown") + " (" + formattedSize + "MB)");
                    nameLabel.setStyle("-fx-font-size: 16.0; -fx-background-color: #e0e0e0; -fx-border-color: black; -fx-padding: 0 5 0 0; -fx-border-radius: 0; -fx-background-radius: 0;");
                    nameLabel.setMaxWidth(Double.MAX_VALUE);
                    nameLabel.setAlignment(Pos.CENTER_RIGHT);
                    HBox.setHgrow(nameLabel, javafx.scene.layout.Priority.ALWAYS);
                    
                    boolean isUnused = SportActivityApp.getInstance().getUnusedMapRegions().stream()
                        .anyMatch(m -> m.getName() != null && m.getName().equals(map.getName()));
                    javafx.scene.control.Button deleteBtn = new javafx.scene.control.Button("Delete");
                    deleteBtn.setStyle("-fx-font-size: 16.0; -fx-text-fill: #fa0606; -fx-background-color: #e0e0e0; -fx-border-color: black; -fx-background-radius: 0; -fx-border-radius: 0;");
                    deleteBtn.setDisable(!isUnused);
                    deleteBtn.setOnAction(e -> {
                        if (isUnused) {
                            SportActivityApp.getInstance().removeMapRegion(map);
                            loadMaps();
                        }
                    });
                    
                    hbox.getChildren().addAll(nameLabel, deleteBtn);
                    setGraphic(hbox);
                }
            }
        });

        loadMaps();
    }

    private boolean isInvalid(String text) {
        if (text == null || text.trim().isEmpty()) return false;
        try {
            Double.parseDouble(text.trim());
            return false;
        } catch (NumberFormatException e) {
            return true;
        }
    }
    
    private boolean hasInvalidCoordinate() {
        return isInvalid(textMinLatSouth.getText()) || 
               isInvalid(textMinLatNorth.getText()) || 
               isInvalid(textMinLonWest.getText()) || 
               isInvalid(textMinLonEast.getText());
    }

    private boolean hasEmptyCoordinate() {
        return isEmpty(textMinLatSouth.getText()) || 
               isEmpty(textMinLatNorth.getText()) || 
               isEmpty(textMinLonWest.getText()) || 
               isEmpty(textMinLonEast.getText());
    }
    
    private boolean isEmpty(String text) {
        return text == null || text.trim().isEmpty();
    }

    private void loadMaps() {
        mapListView.getItems().setAll(SportActivityApp.getInstance().getMapRegions());
    }


    @FXML
    private void handleSelectFile(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        File file = fileChooser.showOpenDialog(rootPane.getScene().getWindow());
        if (file != null) {
            if (file.getName().toLowerCase().endsWith(".jpg") || file.getName().toLowerCase().endsWith(".jpeg")) {
                selectedMapFile.set(file);
                labelSelectJPG.setText(file.getName());
                labelErrorJPG.setVisible(false);
            } else {
                selectedMapFile.set(null);
                labelErrorJPG.setVisible(true);
                labelSelectJPG.setText("Select a JPG file for the map");
            }
        }
    }

    @FXML
    private void handleSaveMap(ActionEvent event) {
        try {
            MapRegion addedMap = SportActivityApp.getInstance().addMapRegion(
                textMapName.getText().trim(),
                selectedMapFile.get(),
                Double.parseDouble(textMinLatSouth.getText().trim()),
                Double.parseDouble(textMinLatNorth.getText().trim()),
                Double.parseDouble(textMinLonWest.getText().trim()),
                Double.parseDouble(textMinLonEast.getText().trim())
            );
            
            if (addedMap != null) {
                labelLoaded.setText("Map successfully loaded");
                labelLoaded.setTextFill(javafx.scene.paint.Color.web("#0aee30"));
                labelLoaded.setVisible(true);
                textMapName.clear();
                textMinLatSouth.clear();
                textMinLatNorth.clear();
                textMinLonWest.clear();
                textMinLonEast.clear();
                selectedMapFile.set(null);
                labelSelectJPG.setText("Select a JPG file for the map");
                loadMaps();
            } else {
                labelLoaded.setText("Error: Invalid bounds or duplicate name");
                labelLoaded.setTextFill(javafx.scene.paint.Color.RED);
                labelLoaded.setVisible(true);
            }
        } catch (Exception e) {
            e.printStackTrace();
            labelLoaded.setText("Error saving map: " + e.getMessage());
            labelLoaded.setTextFill(javafx.scene.paint.Color.RED);
            labelLoaded.setVisible(true);
        }
    }
}
