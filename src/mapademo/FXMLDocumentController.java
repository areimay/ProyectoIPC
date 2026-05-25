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
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.chart.AreaChart;
import javafx.scene.chart.XYChart;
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
    private AnnotationType currentAnnotationType;
    private List<GeoPoint> currentAnnotationPoints = new java.util.ArrayList<>();

    private Circle hoverCircle;
    private Text hoverText;
    private List<Double> activityDistances = new java.util.ArrayList<>();

    // =====================================================
    // FXML
    // =====================================================

    @FXML private ScrollPane map_scrollpane;
    @FXML private Slider zoom_slider;
    @FXML private Label mousePosition;

    @FXML private Label lblTotalDistance;
    @FXML private Label lblDuration;
    @FXML private Label lblAvgSpeed;
    @FXML private Label lblPace;
    @FXML private Label lblElevationGain;
    @FXML private Label lblElevationLoss;
    @FXML private Label lblMaxAltitude;
    @FXML private Label lblMinAltitude;
    @FXML private AreaChart<Number, Number> altitudeChart;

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

        MenuItem miDot = new MenuItem("Dot");
        MenuItem miText = new MenuItem("Text");
        MenuItem miCircle = new MenuItem("Circle");
        MenuItem miLine = new MenuItem("Line");

        miDot.setOnAction(e -> startAnnotation(AnnotationType.POINT));
        miText.setOnAction(e -> startAnnotation(AnnotationType.TEXT));
        miCircle.setOnAction(e -> startAnnotation(AnnotationType.CIRCLE));
        miLine.setOnAction(e -> startAnnotation(AnnotationType.LINE));

        mapContextMenu = new ContextMenu(miDot, miText, miCircle, miLine);
        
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
        updateStatistics(activity);
    }

    private void updateStatistics(Activity activity) {
        lblTotalDistance.setText(String.format("%.2f km", activity.getTotalDistance() / 1000.0));
        
        java.time.Duration dur = activity.getDuration();
        if (dur != null) {
            lblDuration.setText(String.format("%02d:%02d:%02d", dur.toHours(), dur.toMinutesPart(), dur.toSecondsPart()));
        } else {
            lblDuration.setText("00:00:00");
        }
        
        lblAvgSpeed.setText(String.format("%.2f km/h", activity.getAverageSpeed()));
        lblPace.setText(String.format("%.2f min/km", activity.getAveragePace()));
        lblElevationGain.setText(String.format("%.0f m", activity.getElevationGain()));
        lblElevationLoss.setText(String.format("%.0f m", activity.getElevationLoss()));
        lblMaxAltitude.setText(String.format("%.0f m", activity.getMaxElevation()));
        lblMinAltitude.setText(String.format("%.0f m", activity.getMinElevation()));

        // Populating the chart
        XYChart.Series<Number, Number> series = new XYChart.Series<>();
        series.setName("Altitude");
        
        double accumulatedDistance = 0.0;
        List<TrackPoint> points = activity.getTrackPoints();
        activityDistances.clear();
        for (int i = 0; i < points.size(); i++) {
            TrackPoint current = points.get(i);
            if (i > 0) {
                TrackPoint prev = points.get(i - 1);
                // using the static method from GeoUtils for the distance between two points if distanceTo isn't available
                // Wait, it's safer to use the total distance directly if there is a problem, but let's try GeoUtils.distance
                accumulatedDistance += GeoUtils.distance(prev, current) / 1000.0;
            }
            activityDistances.add(accumulatedDistance);
            series.getData().add(new XYChart.Data<>(accumulatedDistance, current.getElevation()));
        }
        altitudeChart.getData().clear();
        altitudeChart.setLegendVisible(false); // Since we just have 1 series
        altitudeChart.setCreateSymbols(false); // Disable circles on every point to make it look like a smooth area
        
        altitudeChart.getData().add(series);
        
        // Hacer transparente la serie para que no bloquee los eventos del ratón del fondo
        Node seriesNode = series.getNode();
        if (seriesNode != null) {
            seriesNode.setMouseTransparent(true);
        }

        // Hover interaction
        Node chartBackground = altitudeChart.lookup(".chart-plot-background");
        if (chartBackground != null) {
            chartBackground.setOnMouseMoved(event -> {
                double mouseX = event.getX();
                Number xValue = altitudeChart.getXAxis().getValueForDisplay(mouseX);
                if (xValue != null) {
                    highlightPointOnMap(xValue.doubleValue());
                }
            });
            chartBackground.setOnMouseExited(event -> {
                if (hoverCircle != null) {
                    mapPane.getChildren().remove(hoverCircle);
                    mapPane.getChildren().remove(hoverText);
                    hoverCircle = null;
                    hoverText = null;
                }
            });
        }
    }

    private void highlightPointOnMap(double distanceKm) {
        if (currentActivity == null || projection == null || activityDistances == null || activityDistances.isEmpty()) return;
        
        int closestIndex = 0;
        double minDiff = Double.MAX_VALUE;
        for (int i = 0; i < activityDistances.size(); i++) {
            double diff = Math.abs(activityDistances.get(i) - distanceKm);
            if (diff < minDiff) {
                minDiff = diff;
                closestIndex = i;
            }
        }
        
        TrackPoint tp = currentActivity.getTrackPoints().get(closestIndex);
        Point2D p = projection.project(tp);
        
        if (hoverCircle == null) {
            hoverCircle = new Circle(p.getX(), p.getY(), 7, Color.DODGERBLUE);
            hoverCircle.setStroke(Color.WHITE);
            hoverCircle.setStrokeWidth(2);
            mapPane.getChildren().add(hoverCircle);
            
            hoverText = new Text(String.format("%.0f m", tp.getElevation()));
            hoverText.setStyle("-fx-font-weight: bold; -fx-font-size: 14; -fx-fill: black; -fx-stroke: white; -fx-stroke-width: 0.5;");
            hoverText.setX(p.getX() + 10);
            hoverText.setY(p.getY() - 10);
            mapPane.getChildren().add(hoverText);
        } else {
            hoverCircle.setCenterX(p.getX());
            hoverCircle.setCenterY(p.getY());
            if (!mapPane.getChildren().contains(hoverCircle)) {
                mapPane.getChildren().add(hoverCircle);
            }
            
            hoverText.setText(String.format("%.0f m", tp.getElevation()));
            hoverText.setX(p.getX() + 10);
            hoverText.setY(p.getY() - 10);
            if (!mapPane.getChildren().contains(hoverText)) {
                mapPane.getChildren().add(hoverText);
            }
        }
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

    drawAnnotations();
}
    
    private void drawAnnotations() {
        if (currentActivity == null || projection == null) return;
        
        // Limpiar anotaciones previas del panel para evitar duplicaciones
        mapPane.getChildren().removeIf(node -> "annotation".equals(node.getUserData()));
        
        List<Annotation> annotations = currentActivity.getAnnotations();
        if (annotations == null) return;

        for (Annotation ann : annotations) {
            List<GeoPoint> pts = ann.getGeoPoints();
            if (pts == null || pts.isEmpty()) continue;
            
            Color color = Color.RED;
            if (ann.getColor() != null && !ann.getColor().isEmpty()) {
                try { color = Color.web(ann.getColor()); } catch (Exception e) {}
            }
            
            Node annotationNode = null;
            if (ann.getType() == AnnotationType.POINT) {
                Point2D p = projection.project(pts.get(0));
                Circle c = new Circle(p.getX(), p.getY(), 5, color);
                annotationNode = c;
            } else if (ann.getType() == AnnotationType.TEXT) {
                Point2D p = projection.project(pts.get(0));
                Text t = new Text(p.getX(), p.getY(), ann.getText());
                t.setFill(color);
                t.setStyle("-fx-font-weight: bold; -fx-font-size: 14;");
                annotationNode = t;
            } else if (ann.getType() == AnnotationType.LINE && pts.size() >= 2) {
                Point2D p1 = projection.project(pts.get(0));
                Point2D p2 = projection.project(pts.get(1));
                Line l = new Line(p1.getX(), p1.getY(), p2.getX(), p2.getY());
                l.setStroke(color);
                l.setStrokeWidth(ann.getStrokeWidth());
                annotationNode = l;
            } else if (ann.getType() == AnnotationType.CIRCLE && pts.size() >= 2) {
                Point2D center = projection.project(pts.get(0));
                Point2D edge = projection.project(pts.get(1));
                double radius = center.distance(edge);
                Circle c = new Circle(center.getX(), center.getY(), radius);
                c.setStroke(color);
                c.setStrokeWidth(ann.getStrokeWidth());
                c.setFill(Color.TRANSPARENT);
                annotationNode = c;
            }
            
            if (annotationNode != null) {
                annotationNode.setUserData("annotation");
                setupAnnotationInteraction(annotationNode, ann);
                mapPane.getChildren().add(annotationNode);
            }
        }
    }

    private void setupAnnotationInteraction(Node node, Annotation ann) {
        node.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.SECONDARY) {
                e.consume(); // Prevent the map's context menu from showing
                
                MenuItem miDelete = new MenuItem("Eliminar");
                miDelete.setOnAction(evt -> {
                    try {
                        upv.ipc.sportlib.SportActivityApp.getInstance().removeAnnotation(ann);
                        // Remover visualmente de forma directa, sin depender de la lista de la actividad
                        mapPane.getChildren().remove(node);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                });
                
                MenuItem miColor = new MenuItem("Cambiar Color");
                miColor.setOnAction(evt -> {
                    ColorPicker cp = new ColorPicker();
                    if (ann.getColor() != null && !ann.getColor().isEmpty()) {
                        try { cp.setValue(Color.web(ann.getColor())); } catch(Exception ex) {}
                    }
                    Alert colorAlert = new Alert(Alert.AlertType.CONFIRMATION);
                    colorAlert.setTitle("Cambiar Color");
                    colorAlert.setHeaderText("Selecciona el nuevo color:");
                    colorAlert.getDialogPane().setContent(cp);
                    colorAlert.showAndWait().ifPresent(res -> {
                        if (res == ButtonType.OK) {
                            String hex = String.format("#%02X%02X%02X",
                                    (int)(cp.getValue().getRed() * 255),
                                    (int)(cp.getValue().getGreen() * 255),
                                    (int)(cp.getValue().getBlue() * 255));
                            ann.setColor(hex);
                            try {
                                upv.ipc.sportlib.SportActivityApp.getInstance().updateAnnotationColor(ann);
                                // Actualizar color visualmente al instante
                                Color newColor = Color.web(hex);
                                if (node instanceof Circle) {
                                    Circle c = (Circle) node;
                                    if (c.getFill() == Color.TRANSPARENT) {
                                        c.setStroke(newColor);
                                    } else {
                                        c.setFill(newColor);
                                    }
                                } else if (node instanceof Text) {
                                    ((Text) node).setFill(newColor);
                                } else if (node instanceof Line) {
                                    ((Line) node).setStroke(newColor);
                                }
                            } catch (Exception ex) {
                                ex.printStackTrace();
                            }
                        }
                    });
                });
                
                ContextMenu ctx = new ContextMenu(miDelete, miColor);
                ctx.show(node, e.getScreenX(), e.getScreenY());
            }
        });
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

        Point2D localCoord = mapPane.sceneToLocal(event.getSceneX(), event.getSceneY());
        GeoPoint geo = projection.unproject(
                localCoord.getX(),
                localCoord.getY()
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
    // CONTEXT MENU & ANNOTATIONS
    // =====================================================

    private void startAnnotation(AnnotationType type) {
        insertionMode = true;
        currentAnnotationType = type;
        currentAnnotationPoints.clear();
        
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Anotación");
        if (type == AnnotationType.POINT || type == AnnotationType.TEXT) {
            alert.setHeaderText("Haz clic en el mapa para situar la anotación.");
        } else {
            alert.setHeaderText("Haz clic en el mapa dos veces para dibujar la figura.");
        }
        alert.showAndWait();
    }

    private static class AnnotationData {
        String text;
        String color;
        boolean cancelled;
    }

    private AnnotationData showAnnotationDialog(boolean needsText) {
        Dialog<AnnotationData> dialog = new Dialog<>();
        dialog.setTitle("Anotación");
        dialog.setHeaderText("Configura tu anotación");
        
        ButtonType okButtonType = new ButtonType("Aceptar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okButtonType, ButtonType.CANCEL);
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20, 150, 10, 10));
        
        TextField textF = new TextField();
        ColorPicker colorP = new ColorPicker(Color.RED);
        
        if (needsText) {
            grid.add(new Label("Texto:"), 0, 0);
            grid.add(textF, 1, 0);
            grid.add(new Label("Color:"), 0, 1);
            grid.add(colorP, 1, 1);
        } else {
            grid.add(new Label("Color:"), 0, 0);
            grid.add(colorP, 1, 0);
        }
        
        dialog.getDialogPane().setContent(grid);
        
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == okButtonType) {
                AnnotationData data = new AnnotationData();
                data.text = needsText ? textF.getText() : "";
                Color c = colorP.getValue();
                data.color = String.format("#%02X%02X%02X",
                    (int)(c.getRed() * 255),
                    (int)(c.getGreen() * 255),
                    (int)(c.getBlue() * 255));
                data.cancelled = false;
                return data;
            }
            AnnotationData data = new AnnotationData();
            data.cancelled = true;
            return data;
        });
        
        return dialog.showAndWait().orElseGet(() -> {
            AnnotationData data = new AnnotationData();
            data.cancelled = true;
            return data;
        });
    }

    @FXML
    private void onMapClicked(MouseEvent event) {
        if (event.getButton() == MouseButton.SECONDARY) {
            mapContextMenu.show(
                    mapPane.getScene().getWindow(),
                    event.getScreenX(),
                    event.getScreenY()
            );
            return;
        }

        if (event.getButton() == MouseButton.PRIMARY && insertionMode && projection != null) {
            Point2D localCoord = mapPane.sceneToLocal(event.getSceneX(), event.getSceneY());
            GeoPoint geo = projection.unproject(localCoord.getX(), localCoord.getY());
            currentAnnotationPoints.add(geo);

            if (currentAnnotationType == AnnotationType.POINT || currentAnnotationType == AnnotationType.TEXT) {
                boolean needsText = (currentAnnotationType == AnnotationType.TEXT);
                AnnotationData data = showAnnotationDialog(needsText);
                if (data.cancelled) {
                    insertionMode = false;
                    return;
                }
                
                Annotation ann = new Annotation(currentAnnotationType, data.text, data.color, 3.0, new java.util.ArrayList<>(currentAnnotationPoints));
                try {
                    upv.ipc.sportlib.SportActivityApp.getInstance().addAnnotation(currentActivity, ann);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                drawAnnotations();
                insertionMode = false;
            } else if (currentAnnotationType == AnnotationType.CIRCLE || currentAnnotationType == AnnotationType.LINE) {
                if (currentAnnotationPoints.size() == 2) {
                    AnnotationData data = showAnnotationDialog(false);
                    if (data.cancelled) {
                        insertionMode = false;
                        return;
                    }
                    
                    Annotation ann = new Annotation(currentAnnotationType, "", data.color, 3.0, new java.util.ArrayList<>(currentAnnotationPoints));
                    try {
                        upv.ipc.sportlib.SportActivityApp.getInstance().addAnnotation(currentActivity, ann);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    drawAnnotations();
                    insertionMode = false;
                }
            }
        }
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