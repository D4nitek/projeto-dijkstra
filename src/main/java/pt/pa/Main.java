package pt.pa;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import pt.pa.controller.TransportMapController;
import pt.pa.model.TransportMap;
import pt.pa.utils.Util;
import pt.pa.view.TransportMapView;

/**
 * Main class
 *
 * @author amfs
 */
public class Main extends Application {

    /**
     * The default entry point of the application
     *
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Starts the application
     *
     * @param primaryStage the primary stage of the application
     */
    @Override
    public void start(Stage primaryStage) {
        LoggerManager.logInfo("Application started");

        TransportMap model = new TransportMap(Util.importStops(), Util.importRoutes());
        TransportMapView view = new TransportMapView(model);
        TransportMapController controller = new TransportMapController(view, model);

        Scene scene = new Scene(view, 1700, 800);
        scene.getStylesheets().add("styles/interface.css");
        Stage stage = new Stage(StageStyle.DECORATED);

        stage.setTitle("Projeto PA 2024/25 - Maps");
        stage.setScene(scene);
        stage.setResizable(false);

        stage.show();

    }
}
