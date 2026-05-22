/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package mapademo;

import java.net.URL;
import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.ResourceBundle;

import javafx.beans.property.SimpleStringProperty;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import javafx.event.ActionEvent;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import upv.ipc.sportlib.Session;
import upv.ipc.sportlib.SportActivityApp;

public class SessionHistoryController implements Initializable {

    // =====================================================
    // TOTAL LABELS
    // =====================================================

    @FXML
    private Label labelTotalTime;

    @FXML
    private Label labelTotalImportedActivities;

    @FXML
    private Label labelTotalViewedActivities;

    @FXML
    private Label labelTotalAnnotations;

    // =====================================================
    // TABLE
    // =====================================================

    @FXML
    private TableView<Session> tableSessions;

    @FXML
    private TableColumn<Session, String> colDate;

    @FXML
    private TableColumn<Session, String> colStart;

    @FXML
    private TableColumn<Session, String> colEnd;

    @FXML
    private TableColumn<Session, String> colDuration;

    @FXML
    private TableColumn<Session, String> colImported;

    @FXML
    private TableColumn<Session, String> colViewed;

    @FXML
    private TableColumn<Session, String> colAnnotations;

    // =====================================================
    // PAGINATION
    // =====================================================

    @FXML
    private Button btnPrevious;

    @FXML
    private Button btnNext;

    @FXML
    private Label pageLabel;

    // =====================================================
    // DATA
    // =====================================================

    private List<Session> sessions;

    private static final int PAGE_SIZE = 10;

    private int currentPage = 0;

    private final DateTimeFormatter dateFormatter =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final DateTimeFormatter timeFormatter =
            DateTimeFormatter.ofPattern("HH:mm");

    // =====================================================
    // INITIALIZE
    // =====================================================

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        configureTable();

        loadSessions();

        loadTotals();

        updateTable();
    }

    // =====================================================
    // CONFIGURE TABLE
    // =====================================================

    private void configureTable() {

        colDate.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        cellData.getValue()
                                .getStartTime()
                                .toLocalDate()
                                .format(dateFormatter)
                )
        );

        colStart.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        cellData.getValue()
                                .getStartTime()
                                .toLocalTime()
                                .format(timeFormatter)
                )
        );

        colEnd.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        cellData.getValue()
                                .getEndTime()
                                .toLocalTime()
                                .format(timeFormatter)
                )
        );

        colDuration.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        formatDuration(
                                cellData.getValue()
                                        .getDuration()
                        )
                )
        );

        colImported.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        String.valueOf(
                                cellData.getValue()
                                        .getImportedActivities()
                        )
                )
        );

        colViewed.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        String.valueOf(
                                cellData.getValue()
                                        .getViewedActivities()
                        )
                )
        );

        colAnnotations.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        String.valueOf(
                                cellData.getValue()
                                        .getAnnotationsCreated()
                        )
                )
        );

        // Placeholder
        Label placeholder =
                new Label("No session history available yet.");

        tableSessions.setPlaceholder(placeholder);
    }

    // =====================================================
    // LOAD SESSIONS
    // =====================================================

    private void loadSessions() {

        try {

            SportActivityApp app =
                    SportActivityApp.getInstance();

            sessions =
                    app.getSessionsByUser(
                            app.getCurrentUser()
                    );

            // Orden descendente
            Collections.reverse(sessions);

        } catch (Exception e) {

            e.printStackTrace();

            sessions = FXCollections.observableArrayList();
        }
    }

    // =====================================================
    // LOAD TOTALS
    // =====================================================

    private void loadTotals() {

        Duration totalDuration = Duration.ZERO;

        int totalImported = 0;

        int totalViewed = 0;

        int totalAnnotations = 0;

        for (Session s : sessions) {

            totalDuration =
                    totalDuration.plus(
                            s.getDuration()
                    );

            totalImported +=
                    s.getImportedActivities();

            totalViewed +=
                    s.getViewedActivities();

            totalAnnotations +=
                    s.getAnnotationsCreated();
        }

        labelTotalTime.setText(
                formatDuration(totalDuration)
        );

        labelTotalImportedActivities.setText(
                String.valueOf(totalImported)
        );

        labelTotalViewedActivities.setText(
                String.valueOf(totalViewed)
        );

        labelTotalAnnotations.setText(
                String.valueOf(totalAnnotations)
        );
    }

    // =====================================================
    // UPDATE TABLE
    // =====================================================

    private void updateTable() {

        if (sessions == null || sessions.isEmpty()) {

            tableSessions.setItems(
                    FXCollections.observableArrayList()
            );

            pageLabel.setText("Page 0 of 0");

            btnPrevious.setDisable(true);

            btnNext.setDisable(true);

            return;
        }

        int fromIndex =
                currentPage * PAGE_SIZE;

        int toIndex =
                Math.min(
                        fromIndex + PAGE_SIZE,
                        sessions.size()
                );

        ObservableList<Session> pageData =
                FXCollections.observableArrayList(
                        sessions.subList(
                                fromIndex,
                                toIndex
                        )
                );

        tableSessions.setItems(pageData);

        int totalPages =
                (int) Math.ceil(
                        (double) sessions.size()
                                / PAGE_SIZE
                );

        pageLabel.setText(
                "Page "
                        + (currentPage + 1)
                        + " of "
                        + totalPages
        );

        btnPrevious.setDisable(
                currentPage == 0
        );

        btnNext.setDisable(
                currentPage >= totalPages - 1
        );
    }

    // =====================================================
    // PREVIOUS PAGE
    // =====================================================

    @FXML
    private void handlePrevious(ActionEvent event) {

        if (currentPage > 0) {

            currentPage--;

            updateTable();
        }
    }

    // =====================================================
    // NEXT PAGE
    // =====================================================

    @FXML
    private void handleNext(ActionEvent event) {

        int totalPages =
                (int) Math.ceil(
                        (double) sessions.size()
                                / PAGE_SIZE
                );

        if (currentPage < totalPages - 1) {

            currentPage++;

            updateTable();
        }
    }

    // =====================================================
    // FORMAT DURATION
    // =====================================================

    private String formatDuration(Duration d) {

        if (d == null) {
            return "00h 00m";
        }

        long hours = d.toHours();

        long minutes =
                d.toMinutes() % 60;

        return String.format(
                "%02dh %02dm",
                hours,
                minutes
        );
    }
}