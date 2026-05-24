package mapademo;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Point2D;
import javafx.scene.Group;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polyline;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.scene.shape.Line;
import javafx.scene.paint.Color;
import upv.ipc.sportlib.*;

public class FXMLDocumentController implements Initializable {

    // =====================================================
    // MAP STRUCTURE
    // =====================================================

    private Group zoomGroup;
    
    @FXML private Pane mapPane;
    private MapProjection projection;

    private Polyline routeLine;
    private Activity currentActivity;
    private MapRegion currentMapRegion;

    private ContextMenu mapContextMenu;
    private boolean insertionMode = false;

    // =====================================================
    // FXML
    // =====================================================

    @FXML private ScrollPane map_scrollpane;
    @FXML private Slider zoom_slider;
    @FXML private Label mousePosition;

    // =====================================================
    // INITIALIZE
    // =====================================================

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        zoom_slider.setMin(0.5);
        zoom_slider.setMax(2.0);
        zoom_slider.setValue(1.0);

        zoom_slider.valueProperty().addListener(
                (obs, oldVal, newVal) -> zoom(newVal.doubleValue())
        );

        MenuItem miText = new MenuItem("Añadir texto");
        MenuItem miCircle = new MenuItem("Añadir círculo");

        mapContextMenu = new ContextMenu(miText, miCircle);
        
        zoomGroup = new Group(mapPane);

        Group content = new Group(zoomGroup);

        map_scrollpane.setContent(content);

        Activity activity = MainContainerController.getInstance()
                .getCurrentActivity();

        loadActivity(activity);
    }

    // =====================================================
    // LOAD ACTIVITY
    // =====================================================

    public void loadActivity(Activity activity) {

        this.currentActivity = activity;

        if (activity == null) return;

        currentMapRegion = activity.getSuggestedMap();

        if (currentMapRegion == null) {
            System.out.println("No map found");
            return;
        }

        File imgFile = new File(currentMapRegion.getImagePath());

        buildMap(imgFile);

        drawActivity(activity);
    }

    // =====================================================
    // BUILD MAP
    // =====================================================

    private void buildMap(File imgFile) {

    if (!imgFile.exists()) {
        map_scrollpane.setContent(new Label("Missing map image"));
        return;
    }

    Image img = new Image(imgFile.toURI().toString());

    mapPane.getChildren().clear();

    mapPane.setPrefSize(img.getWidth(),img.getHeight());
    mapPane.setMinSize(img.getWidth(), img.getHeight());
    mapPane.setMaxSize(img.getWidth(), img.getHeight());
    ImageView iv = new ImageView(img);

    mapPane.getChildren().add(iv);
    
    

    zoom(zoom_slider.getValue());
}

    // =====================================================
    // DRAW ACTIVITY
    // =====================================================

    private void drawActivity(Activity activity) {

    if (activity == null || mapPane == null) return;

    MapRegion region = activity.getSuggestedMap();

    Image img = new Image(
            new File(region.getImagePath()).toURI().toString()
    );

    projection = new MapProjection(
            region,
            img.getWidth(),
            img.getHeight()
    );

    // -------------------------------------------------
    // LIMPIAR RUTA ANTERIOR
    // (dejamos SOLO el mapa)
    // -------------------------------------------------

    mapPane.getChildren().removeIf(node ->
            node instanceof Line ||
            node instanceof Circle ||
            node instanceof Polyline ||
            node instanceof Text
    );

    List<TrackPoint> points = activity.getTrackPoints();

    if (points.size() < 2) return;

    // -------------------------------------------------
    // DIBUJAR SEGMENTOS CON COLOR
    // -------------------------------------------------

    for (int i = 0; i < points.size() - 1; i++) {

        TrackPoint p1 = points.get(i);
        TrackPoint p2 = points.get(i + 1);

        Point2D a = projection.project(p1);
        Point2D b = projection.project(p2);

        double speed = p1.speedTo(p2);

        Line line = new Line(
                a.getX(),
                a.getY(),
                b.getX(),
                b.getY()
        );

        line.setStroke(getSpeedColor(speed));
        line.setStrokeWidth(3);

        mapPane.getChildren().add(line);
    }

    // -------------------------------------------------
    // START POINT
    // -------------------------------------------------

    Point2D start = projection.project(
            activity.getStartPoint()
    );

    Circle startCircle = new Circle(
            start.getX(),
            start.getY(),
            6
    );

    startCircle.setFill(Color.LIMEGREEN);
    startCircle.setStroke(Color.BLACK);

    // -------------------------------------------------
    // END POINT
    // -------------------------------------------------

    Point2D end = projection.project(
            activity.getEndPoint()
    );

    Circle endCircle = new Circle(
            end.getX(),
            end.getY(),
            6
    );

    endCircle.setFill(Color.RED);
    endCircle.setStroke(Color.BLACK);

    mapPane.getChildren().addAll(
            startCircle,
            endCircle
    );
}
    
    private Color getSpeedColor(double speed) {

    if (speed < 6) {
        return Color.BLUE;      // lento
    } else if (speed < 10) {
        return Color.CYAN;
    } else if (speed < 14) {
        return Color.LIMEGREEN;
    } else if (speed < 18) {
        return Color.YELLOW;
    } else if (speed < 22) {
        return Color.ORANGE;
    } else {
        return Color.RED;       // muy rápido
    }
}
    // =====================================================
    // ZOOM
    // =====================================================

    private void zoom(double value) {
        if (zoomGroup == null) return;

        

        zoomGroup.setScaleX(value);
        zoomGroup.setScaleY(value);

        
    }

    @FXML
    void zoomIn(ActionEvent e) {
        zoom_slider.setValue(zoom_slider.getValue() + 0.1);
    }

    @FXML
    void zoomOut(ActionEvent e) {
        zoom_slider.setValue(zoom_slider.getValue() - 0.1);
    }

    // =====================================================
    // MOUSE POSITION (IMPORTANT IPC PART)
    // =====================================================

    @FXML
    private void showPosition(MouseEvent event) {

        if (projection == null) return;

        GeoPoint geo = projection.unproject(
                event.getX(),
                event.getY()
        );

        mousePosition.setText(
                String.format(
                        "Lat: %.5f, Lon: %.5f",
                        geo.getLatitude(),
                        geo.getLongitude()
                )
        );
    }

    // =====================================================
    // CONTEXT MENU
    // =====================================================

    private void onMapRightClick(double x, double y) {

        mapContextMenu.show(
                mapPane.getScene().getWindow(),
                mapPane.localToScreen(x, y).getX(),
                mapPane.localToScreen(x, y).getY()
        );
    }

    // =====================================================
    // CHANGE MAP
    // =====================================================

    @FXML
    private void cambiarMapa(ActionEvent e) {

        FileChooser fc = new FileChooser();
        File file = fc.showOpenDialog(zoom_slider.getScene().getWindow());

        if (file != null) {
            buildMap(file);
        }
    }

    // =====================================================
    // ABOUT
    // =====================================================

    @FXML
    private void about(ActionEvent e) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("IPC");
        alert.setHeaderText("Running la Safor");
        alert.setContentText("IPC 2026 Project");

        alert.showAndWait();
    }
}