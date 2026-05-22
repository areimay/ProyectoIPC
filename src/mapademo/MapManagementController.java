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
    private GridPane mainGrid;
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
        if (mainGrid.getScene() != null) {
            setupWindowListeners(mainGrid.getScene());
        } else {
            mainGrid.sceneProperty().addListener((obsScene, oldScene, newScene) -> {
                if (newScene != null) {
                    setupWindowListeners(newScene);
                }
            });
        }
        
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
                    nameLabel.setStyle("-fx-font-size: 16.0; -fx-background-color: #f2f2f2; -fx-border-color: black; -fx-padding: 0 5 0 0;");
                    nameLabel.setMaxWidth(Double.MAX_VALUE);
                    nameLabel.setAlignment(Pos.CENTER_RIGHT);
                    HBox.setHgrow(nameLabel, javafx.scene.layout.Priority.ALWAYS);
                    
                    javafx.scene.control.Button deleteBtn = new javafx.scene.control.Button("Delete");
                    deleteBtn.setStyle("-fx-font-size: 16.0; -fx-text-fill: #fa0606; -fx-background-color: #f2f2f2; -fx-border-color: black;");
                    deleteBtn.setOnAction(e -> {
                        SportActivityApp.getInstance().removeMapRegion(map);
                        loadMaps();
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

    private void setupWindowListeners(javafx.scene.Scene scene) {
        if (scene.getWindow() != null) {
            registerStageListeners((Stage) scene.getWindow());
        } else {
            scene.windowProperty().addListener((obsWindow, oldWindow, newWindow) -> {
                if (newWindow != null) {
                    registerStageListeners((Stage) newWindow);
                }
            });
        }
    }

    private void registerStageListeners(Stage stage) {
        stage.maximizedProperty().addListener((obsMax, oldMax, newMax) -> {
            updateLayout(newMax || stage.isFullScreen() || stage.getWidth() > 1000.0);
        });
        stage.fullScreenProperty().addListener((obsFS, oldFS, newFS) -> {
            updateLayout(newFS || stage.isMaximized() || stage.getWidth() > 1000.0);
        });
        stage.widthProperty().addListener((obsWidth, oldWidth, newWidth) -> {
            updateLayout(stage.isMaximized() || stage.isFullScreen() || newWidth.doubleValue() > 1000.0);
        });
        updateLayout(stage.isMaximized() || stage.isFullScreen() || stage.getWidth() > 1000.0);
    }

    private void updateLayout(boolean fullscreen) {
        if (fullscreen) {
            rootPane.setMaxWidth(Double.MAX_VALUE);
            rootPane.setMaxHeight(Double.MAX_VALUE);

            ColumnConstraints col0 = new ColumnConstraints();
            col0.setHgrow(Priority.NEVER);
            col0.setPrefWidth(150.0);
            col0.setMaxWidth(150.0);

            ColumnConstraints col1 = new ColumnConstraints();
            col1.setHgrow(Priority.NEVER);
            col1.setPrefWidth(300.0);
            col1.setMaxWidth(300.0);

            ColumnConstraints col2 = new ColumnConstraints();
            col2.setHgrow(Priority.ALWAYS);
            col2.setMaxWidth(Double.MAX_VALUE);

            ColumnConstraints col3 = new ColumnConstraints();
            col3.setHgrow(Priority.NEVER);
            col3.setPrefWidth(280.0);
            col3.setMaxWidth(280.0);

            ColumnConstraints col4 = new ColumnConstraints();
            col4.setHgrow(Priority.NEVER);
            col4.setPrefWidth(200.0);
            col4.setMaxWidth(200.0);

            ColumnConstraints col5 = new ColumnConstraints();
            col5.setHgrow(Priority.NEVER);
            col5.setPrefWidth(250.0);
            col5.setMaxWidth(250.0);

            row0Grid.getColumnConstraints().setAll(col0, col1, col2, col3, col4, col5);
            row1Grid.getColumnConstraints().setAll(col0, col1, col2, col3, col4, col5);
            row2Grid.getColumnConstraints().setAll(col0, col1, col2, col3, col4, col5);
            row3Grid.getColumnConstraints().setAll(col0, col1, col2, col3, col4, col5);

            GridPane.setColumnIndex(labelSelectJPG, 1);
            GridPane.setColumnIndex(buttonSelectFile, 4);
            GridPane.setColumnIndex(labelErrorJPG, 4);
            GridPane.setHalignment(buttonSelectFile, HPos.RIGHT);
            GridPane.setHalignment(labelErrorJPG, HPos.RIGHT);

            GridPane.setColumnIndex(labelMapName1, 1);
            GridPane.setColumnIndex(labelMapName2, 1);
            GridPane.setColumnIndex(labelMapName3, 1);
            GridPane.setColumnIndex(textMapName, 3);
            GridPane.setColumnSpan(textMapName, 2);
            textMapName.setPrefWidth(480.0);

            GridPane.setColumnIndex(labelBoundingBoxTitle, 1);
            GridPane.setColumnIndex(labelErrorCoords1, 1);
            GridPane.setColumnIndex(labelErrorCoords2, 1);

            GridPane.setColumnIndex(labelMinLatSouth, 3);
            GridPane.setColumnIndex(labelMinLatNorth, 3);
            GridPane.setColumnIndex(labelMinLonWest, 3);
            GridPane.setColumnIndex(labelMinLonEast, 3);

            GridPane.setHalignment(labelMinLatSouth, HPos.RIGHT);
            GridPane.setHalignment(labelMinLatNorth, HPos.RIGHT);
            GridPane.setHalignment(labelMinLonWest, HPos.RIGHT);
            GridPane.setHalignment(labelMinLonEast, HPos.RIGHT);

            GridPane.setMargin(labelMinLatSouth, new Insets(0, 10.0, 0, 0));
            GridPane.setMargin(labelMinLatNorth, new Insets(0, 10.0, 0, 0));
            GridPane.setMargin(labelMinLonWest, new Insets(0, 10.0, 0, 0));
            GridPane.setMargin(labelMinLonEast, new Insets(0, 10.0, 0, 0));

            GridPane.setColumnIndex(textMinLatSouth, 4);
            GridPane.setColumnIndex(textMinLatNorth, 4);
            GridPane.setColumnIndex(textMinLonWest, 4);
            GridPane.setColumnIndex(textMinLonEast, 4);

            textMinLatSouth.setPrefWidth(200.0);
            textMinLatNorth.setPrefWidth(200.0);
            textMinLonWest.setPrefWidth(200.0);
            textMinLonEast.setPrefWidth(200.0);

            GridPane.setColumnIndex(labelLoaded, 3);
            GridPane.setColumnIndex(buttonSaveMap, 4);
            GridPane.setHalignment(labelLoaded, HPos.RIGHT);
            GridPane.setHalignment(buttonSaveMap, HPos.RIGHT);
            GridPane.setMargin(labelLoaded, new Insets(0, 10.0, 0, 0));

            GridPane.setMargin(labelMyMaps, new Insets(0, 0, 0, 150.0));

            mapListView.setMaxWidth(730.0);
            GridPane.setHalignment(mapListView, HPos.RIGHT);
            GridPane.setMargin(mapListView, new Insets(0, 250.0, 0, 0));
        } else {
            rootPane.setMaxWidth(600.0);
            rootPane.setMaxHeight(400.0);

            ColumnConstraints col0 = new ColumnConstraints();
            col0.setHgrow(Priority.NEVER);
            col0.setPrefWidth(0.0);
            col0.setMaxWidth(0.0);

            ColumnConstraints col1 = new ColumnConstraints();
            col1.setHgrow(Priority.NEVER);
            col1.setPrefWidth(230.0);
            col1.setMaxWidth(230.0);

            ColumnConstraints col2 = new ColumnConstraints();
            col2.setHgrow(Priority.ALWAYS);
            col2.setMaxWidth(Double.MAX_VALUE);

            ColumnConstraints col3 = new ColumnConstraints();
            col3.setHgrow(Priority.NEVER);
            col3.setPrefWidth(220.0);
            col3.setMaxWidth(220.0);

            ColumnConstraints col4 = new ColumnConstraints();
            col4.setHgrow(Priority.NEVER);
            col4.setPrefWidth(100.0);
            col4.setMaxWidth(100.0);

            ColumnConstraints col5 = new ColumnConstraints();
            col5.setHgrow(Priority.NEVER);
            col5.setPrefWidth(0.0);
            col5.setMaxWidth(0.0);

            row0Grid.getColumnConstraints().setAll(col0, col1, col2, col3, col4, col5);
            row1Grid.getColumnConstraints().setAll(col0, col1, col2, col3, col4, col5);
            row2Grid.getColumnConstraints().setAll(col0, col1, col2, col3, col4, col5);
            row3Grid.getColumnConstraints().setAll(col0, col1, col2, col3, col4, col5);

            GridPane.setColumnIndex(labelSelectJPG, 1);
            GridPane.setColumnIndex(buttonSelectFile, 4);
            GridPane.setColumnIndex(labelErrorJPG, 4);
            GridPane.setHalignment(buttonSelectFile, HPos.RIGHT);
            GridPane.setHalignment(labelErrorJPG, HPos.RIGHT);

            GridPane.setColumnIndex(labelMapName1, 1);
            GridPane.setColumnIndex(labelMapName2, 1);
            GridPane.setColumnIndex(labelMapName3, 1);
            GridPane.setColumnIndex(textMapName, 3);
            GridPane.setColumnSpan(textMapName, 2);
            textMapName.setPrefWidth(320.0);

            GridPane.setColumnIndex(labelBoundingBoxTitle, 1);
            GridPane.setColumnIndex(labelErrorCoords1, 1);
            GridPane.setColumnIndex(labelErrorCoords2, 1);

            GridPane.setColumnIndex(labelMinLatSouth, 3);
            GridPane.setColumnIndex(labelMinLatNorth, 3);
            GridPane.setColumnIndex(labelMinLonWest, 3);
            GridPane.setColumnIndex(labelMinLonEast, 3);

            GridPane.setHalignment(labelMinLatSouth, HPos.RIGHT);
            GridPane.setHalignment(labelMinLatNorth, HPos.RIGHT);
            GridPane.setHalignment(labelMinLonWest, HPos.RIGHT);
            GridPane.setHalignment(labelMinLonEast, HPos.RIGHT);

            GridPane.setMargin(labelMinLatSouth, new Insets(0, 10.0, 0, 0));
            GridPane.setMargin(labelMinLatNorth, new Insets(0, 10.0, 0, 0));
            GridPane.setMargin(labelMinLonWest, new Insets(0, 10.0, 0, 0));
            GridPane.setMargin(labelMinLonEast, new Insets(0, 10.0, 0, 0));

            GridPane.setColumnIndex(textMinLatSouth, 4);
            GridPane.setColumnIndex(textMinLatNorth, 4);
            GridPane.setColumnIndex(textMinLonWest, 4);
            GridPane.setColumnIndex(textMinLonEast, 4);

            textMinLatSouth.setPrefWidth(100.0);
            textMinLatNorth.setPrefWidth(100.0);
            textMinLonWest.setPrefWidth(100.0);
            textMinLonEast.setPrefWidth(100.0);

            GridPane.setColumnIndex(labelLoaded, 3);
            GridPane.setColumnIndex(buttonSaveMap, 4);
            GridPane.setHalignment(labelLoaded, HPos.RIGHT);
            GridPane.setHalignment(buttonSaveMap, HPos.RIGHT);
            GridPane.setMargin(labelLoaded, new Insets(0, 10.0, 0, 0));

            GridPane.setMargin(labelMyMaps, Insets.EMPTY);

            mapListView.setMaxWidth(Double.MAX_VALUE);
            GridPane.setHalignment(mapListView, HPos.RIGHT);
            GridPane.setMargin(mapListView, Insets.EMPTY);
        }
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
                labelLoaded.setText("Map succesfully loaded");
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
        }
    }
}
