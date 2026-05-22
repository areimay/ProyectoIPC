/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package mapademo;

import java.net.URL;
import java.time.Duration;
import java.time.format.DateTimeFormatter;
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
import upv.ipc.sportlib.User;

public class SessionHistoryController implements Initializable {

    // -----------------------------------
    // LABELS TOTALES
    // -----------------------------------

    @FXML
    private Label labelTotalTime;

    @FXML
    private Label labelTotalImportedActivities;

    @FXML
    private Label labelTotalViewedActivities;

    @FXML
    private Label labelTotalAnnotations;

    // -----------------------------------
    // TABLE
    // -----------------------------------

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

    // -----------------------------------
    // PAGINATION
    // -----------------------------------

    @FXML
    private Button btnPrevious;

    @FXML
    private Button btnNext;

    @FXML
    private Label pageLabel;

    // -----------------------------------
    // DATA
    // -----------------------------------

    private List<Session> sessions;

    private final int PAGE_SIZE = 10;

    private int currentPage = 0;

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        configureTable();

        loadSessions();

        loadTotals();

        updateTable();
    }

    // -----------------------------------
    // CONFIG TABLE
    // -----------------------------------

    private void configureTable() {

        DateTimeFormatter dateFormatter =
                DateTimeFormatter.ofPattern("dd/MM/yyyy");

        DateTimeFormatter timeFormatter =
                DateTimeFormatter.ofPattern("HH:mm");

        colDate.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue()
                                .getStartTime()
                                .toLocalDate()
                                .format(dateFormatter)
                )
        );

        colStart.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue()
                                .getStartTime()
                                .toLocalTime()
                                .format(timeFormatter)
                )
        );

        colEnd.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue()
                                .getEndTime()
                                .toLocalTime()
                                .format(timeFormatter)
                )
        );

        colDuration.setCellValueFactory(data ->
                new SimpleStringProperty(
                        formatDuration(data.getValue().getDuration())
                )
        );

        colImported.setCellValueFactory(data ->
                new SimpleStringProperty(
                        String.valueOf(
                                data.getValue()
                                        .getImportedActivities()
                        )
                )
        );

        colViewed.setCellValueFactory(data ->
                new SimpleStringProperty(
                        String.valueOf(
                                data.getValue()
                                        .getViewedActivities()
                        )
                )
        );

        colAnnotations.setCellValueFactory(data ->
                new SimpleStringProperty(
                        String.valueOf(
                                data.getValue()
                                        .getAnnotationsCreated()
                        )
                )
        );
    }

    // -----------------------------------
    // LOAD SESSIONS
    // -----------------------------------

    private void loadSessions() {

        User user =
                SportActivityApp
                        .getInstance()
                        .getCurrentUser();

        sessions =
                SportActivityApp
                        .getInstance()
                        .getSessionsByUser(user);
    }

    // -----------------------------------
    // LOAD TOTALS
    // -----------------------------------

    private void loadTotals() {

        Duration totalDuration = Duration.ZERO;

        int totalImported = 0;

        int totalViewed = 0;

        int totalAnnotations = 0;

        for (Session s : sessions) {

            totalDuration =
                    totalDuration.plus(s.getDuration());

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

    // -----------------------------------
    // UPDATE TABLE
    // -----------------------------------

    private void updateTable() {

        int from =
                currentPage * PAGE_SIZE;

        int to =
                Math.min(from + PAGE_SIZE,
                        sessions.size());

        ObservableList<Session> pageData =
                FXCollections.observableArrayList(
                        sessions.subList(from, to)
                );

        tableSessions.setItems(pageData);

        int totalPages =
                (int) Math.ceil(
                        (double) sessions.size() / PAGE_SIZE
                );

        pageLabel.setText(
                "Page "
                        + (currentPage + 1)
                        + " of "
                        + totalPages
        );

        btnPrevious.setDisable(currentPage == 0);

        btnNext.setDisable(
                currentPage >= totalPages - 1
        );
    }

    // -----------------------------------
    // PREVIOUS PAGE
    // -----------------------------------

    @FXML
    private void handlePrevious(ActionEvent event) {

        if (currentPage > 0) {

            currentPage--;

            updateTable();
        }
    }

    // -----------------------------------
    // NEXT PAGE
    // -----------------------------------

    @FXML
    private void handleNext(ActionEvent event) {

        int totalPages =
                (int) Math.ceil(
                        (double) sessions.size() / PAGE_SIZE
                );

        if (currentPage < totalPages - 1) {

            currentPage++;

            updateTable();
        }
    }

    // -----------------------------------
    // FORMAT DURATION
    // -----------------------------------

    private String formatDuration(Duration d) {

        long hours = d.toHours();

        long minutes =
                d.toMinutesPart();

        return String.format(
                "%02dh %02dm",
                hours,
                minutes
        );
    }
}