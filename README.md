# ProyectoIPC (Sport Stats)

Desktop application in Java and JavaFX for importing GPX tracks, viewing routes over maps, and reviewing activity statistics. Built in a four-person team for the Human-Computer Interaction (IPC) course at Universitat Politècnica de València (UPV) in May 2026.

## Features

- User accounts: registration, login, and profile editing (email, password, birth date, and avatar).
- GPX import: load `.gpx` files and assign custom activity names.
- Route and elevation view: displays the track on a map with zoom controls, activity stats (distance, duration, average speed, pace, elevation gain/loss, min/max altitude), and an altitude profile chart.
- Chart-to-map sync: hovering over the elevation chart marks the matching point and altitude on the map.
- Map annotations: right-click context menu to add dots, text labels, circles, and lines saved with the activity.
- History views: activity history with inline renaming and monthly totals, plus session history with cumulative usage stats.
- Map management: register custom map images by specifying their geographic bounding box (north/south latitude, east/west longitude).

## Scope and Contributions

The course provided the `upv.ipc.sportlib` library (`lib/IPC2026-1.0.0.jar`), which handles SQLite persistence, GPX parsing, and geographic projection, along with sample map images and a starter example for drawing coordinates.

Our team built the JavaFX interface, controllers, navigation, form validation, map/chart interactions, and styling on top of that library. My main work focused on:

- Building the sidebar navigation layout and integrating the activity view.
- Syncing mouse hover on the elevation chart with the live marker on the route map.
- Adding cumulative totals in the session history view and custom naming in the GPX import flow.
- Reworking layouts, styling, and minimum window size constraints across Login, Register, Profile, Activity History, and Map Management so screens stay usable when resized.

## Project Structure

- `src/mapademo/`: JavaFX entry point (`MapaDemoApp.java`), controllers, and FXML views.
- `src/resources/`: stylesheet (`estilos.css`) and UI assets.
- `lib/`: course library (`IPC2026-1.0.0.jar`) and SQLite JDBC driver (`sqlite-jdbc-3.51.3.0.jar`).
- `maps/`: local map images used by the application.
- `generar_mapas_hd.py`: helper script used to generate higher-resolution map images from OpenStreetMap tiles.

## Running the Project

Requires **JDK 11** and a matching **JavaFX SDK**.

The repository uses an Ant project layout (`build.xml`, `nbproject/`):

1. Open the project in an IDE with `src/` as the source root (or import it directly in NetBeans).
2. Add `lib/IPC2026-1.0.0.jar`, `lib/sqlite-jdbc-3.51.3.0.jar`, and the JavaFX SDK libraries to the classpath/module path.
3. Pass the JavaFX VM options:
   ```
   --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls,javafx.fxml
   ```
4. Run `mapademo.MapaDemoApp`.
