package mapademo;

import java.net.URL;
import java.time.LocalDateTime;
import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import upv.ipc.sportlib.Activity;
import upv.ipc.sportlib.SportActivityApp;

public class ActivityHistoryController implements Initializable {

    @FXML
    private TableView<Activity> activitiesTable;
    @FXML
    private TableColumn<Activity, Activity> colName;
    @FXML
    private TableColumn<Activity, String> colDate;
    @FXML
    private TableColumn<Activity, String> colStartTime;
    @FXML
    private TableColumn<Activity, String> colEndTime;
    @FXML
    private TableColumn<Activity, String> colDuration;
    @FXML
    private TableColumn<Activity, String> colDistance;
    @FXML
    private TableColumn<Activity, Activity> colActions;

    @FXML
    private Label lblMonthTotals;
    @FXML
    private Label lblTotalDistance;
    @FXML
    private Label lblTotalDuration;
    @FXML
    private Label lblTotalAscent;
    @FXML
    private Label lblTotalDescent;

    private ObservableList<Activity> activityList = FXCollections.observableArrayList();
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Set placeholder for empty table
        Label placeholderLabel = new Label("You don't have any recorded activities yet. Please import a GPX file.");
        activitiesTable.setPlaceholder(placeholderLabel);

        // Setup columns
        colName.setCellValueFactory(param -> new SimpleObjectProperty<>(param.getValue()));
        
        colName.setCellFactory(param -> new TableCell<Activity, Activity>() {
            private final Button btnRename = new Button("✎");
            private final Label lblName = new Label();
            private final HBox pane = new HBox(5, btnRename, lblName);

            {
                pane.setAlignment(Pos.CENTER_LEFT);
                btnRename.setStyle("-fx-background-color: transparent; -fx-cursor: hand; -fx-padding: 0;");
                btnRename.setOnAction(event -> {
                    Activity activity = getItem();
                    if (activity != null) {
                        javafx.scene.control.TextInputDialog dialog = new javafx.scene.control.TextInputDialog(activity.getName());
                        dialog.setTitle("Rename Activity");
                        dialog.setHeaderText("Enter a new name for this activity:");
                        dialog.setContentText("Name:");

                        java.util.Optional<String> result = dialog.showAndWait();
                        result.ifPresent(newName -> {
                            if (!newName.trim().isEmpty() && !newName.equals(activity.getName())) {
                                try {
                                    SportActivityApp.getInstance().renameActivity(activity, newName.trim());
                                    lblName.setText(newName.trim());
                                    activitiesTable.refresh();
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                        });
                    }
                });
            }

            @Override
            protected void updateItem(Activity activity, boolean empty) {
                super.updateItem(activity, empty);
                if (empty || activity == null) {
                    setGraphic(null);
                } else {
                    lblName.setText(activity.getName());
                    setGraphic(pane);
                }
            }
        });
        
        colDate.setCellValueFactory(cellData -> {
            LocalDateTime start = cellData.getValue().getStartTime();
            return new SimpleStringProperty(start != null ? start.format(dateFormatter) : "");
        });

        colStartTime.setCellValueFactory(cellData -> {
            LocalDateTime start = cellData.getValue().getStartTime();
            return new SimpleStringProperty(start != null ? start.format(timeFormatter) : "");
        });

        colEndTime.setCellValueFactory(cellData -> {
            LocalDateTime end = cellData.getValue().getEndTime();
            return new SimpleStringProperty(end != null ? end.format(timeFormatter) : "");
        });

        colDuration.setCellValueFactory(cellData -> {
            Duration duration = cellData.getValue().getDuration();
            if (duration == null) return new SimpleStringProperty("");
            long hours = duration.toHours();
            long minutes = duration.toMinutesPart();
            return new SimpleStringProperty(String.format("%dh %02dm", hours, minutes));
        });

        colDistance.setCellValueFactory(cellData -> {
            double distanceMeters = cellData.getValue().getTotalDistance();
            return new SimpleStringProperty(String.format("%.2f km", distanceMeters / 1000.0));
        });

        setupActionsColumn();
        loadActivities();
    }

    private void setupActionsColumn() {
        colActions.setCellValueFactory(param -> new SimpleObjectProperty<>(param.getValue()));
        
        colActions.setCellFactory(param -> new TableCell<Activity, Activity>() {
            private final Button btnView = new Button("View");
            private final Button btnDelete = new Button("Delete");
            private final HBox pane = new HBox(10, btnView, btnDelete);

            {
                pane.setAlignment(Pos.CENTER);
                btnDelete.setStyle("-fx-text-fill: red; -fx-background-color: transparent; -fx-cursor: hand; -fx-underline: true;");
                btnView.setStyle("-fx-text-fill: blue; -fx-background-color: transparent; -fx-cursor: hand; -fx-underline: true;");

                btnView.setOnAction(event -> {
                    Activity activity = getItem();
                    if (activity != null) {
                        MainContainerController.getInstance().setCurrentActivity(activity);
                        MainContainerController.getInstance().loadViewCurrentActivity();
                    }
                });

                btnDelete.setOnAction(event -> {
                    Activity activity = getItem();
                    if (activity != null) {
                        try {
                            SportActivityApp.getInstance().removeActivity(activity);
                            activityList.remove(activity);
                            calculateMonthTotals();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                });
            }

            @Override
            protected void updateItem(Activity activity, boolean empty) {
                super.updateItem(activity, empty);
                if (empty || activity == null) {
                    setGraphic(null);
                } else {
                    setGraphic(pane);
                }
            }
        });
    }

    private void loadActivities() {
        try {
            SportActivityApp app = SportActivityApp.getInstance();
            // This might return null or empty list if no user is authenticated or no activities exist
            List<Activity> userActivities = app.getUserActivities();
            if (userActivities != null) {
                activityList.setAll(userActivities);
                activitiesTable.setItems(activityList);
                calculateMonthTotals();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void calculateMonthTotals() {
        if (activityList.isEmpty()) {
            LocalDateTime now = LocalDateTime.now();
            lblMonthTotals.setText(now.getMonth().name() + " " + now.getYear() + " (0 activities)");
            lblTotalDistance.setText("0.00 km");
            lblTotalDuration.setText("0h 00m");
            if (lblTotalAscent != null) lblTotalAscent.setText("0 m");
            if (lblTotalDescent != null) lblTotalDescent.setText("0 m");
            return;
        }

        Activity latest = activityList.get(0);
        for (Activity a : activityList) {
            if (a.getStartTime() != null) {
                if (latest.getStartTime() == null || a.getStartTime().isAfter(latest.getStartTime())) {
                    latest = a;
                }
            }
        }

        LocalDateTime targetDate = latest.getStartTime() != null ? latest.getStartTime() : LocalDateTime.now();
        int targetMonth = targetDate.getMonthValue();
        int targetYear = targetDate.getYear();

        double totalDistance = 0;
        Duration totalDuration = Duration.ZERO;
        double totalAscent = 0;
        double totalDescent = 0;
        int count = 0;

        for (Activity a : activityList) {
            LocalDateTime start = a.getStartTime();
            if (start != null && start.getMonthValue() == targetMonth && start.getYear() == targetYear) {
                totalDistance += a.getTotalDistance();
                if (a.getDuration() != null) {
                    totalDuration = totalDuration.plus(a.getDuration());
                }
                totalAscent += a.getElevationGain();
                totalDescent += a.getElevationLoss();
                count++;
            }
        }

        lblMonthTotals.setText(targetDate.getMonth().name() + " " + targetYear + " (" + count + " activities)");
        lblTotalDistance.setText(String.format("%.2f km", totalDistance / 1000.0));
        
        long hours = totalDuration.toHours();
        long minutes = totalDuration.toMinutesPart();
        lblTotalDuration.setText(String.format("%dh %02dm", hours, minutes));
        if (lblTotalAscent != null) lblTotalAscent.setText(String.format("%.0f m", totalAscent));
        if (lblTotalDescent != null) lblTotalDescent.setText(String.format("%.0f m", totalDescent));
    }
}
