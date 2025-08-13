package pt.pa.view.dialogs;

import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import pt.pa.model.Stop;

/**
 * Represents the dialog with all information of a stop.
 */
public class StopInfoDialog {
    /**
     * Creates a new dialog with all information of a stop.
     * @param stop the stop to show information
     */
    public StopInfoDialog(Stop stop) {
        Stage popup = new Stage();
        popup.setWidth(450);
        popup.setHeight(300);
        popup.setResizable(false);

        popup.setTitle("Stop Information - " + stop.getStopName());

        Label stopCodeLabel;
        Label stopNameLabel;
        Label latitudeLabel;
        Label longitudeLabel;
        Label xPosLabel;
        Label yPosLabel;

        String fontStyle = "-fx-font-size: 16";

        stopCodeLabel = new Label("Stop Code: " + stop.getStopCode());
        stopNameLabel = new Label("Stop Name: " + stop.getStopName());
        latitudeLabel = new Label("Stop latitude: " + stop.getLatitude());
        longitudeLabel = new Label("Stop longitude: " + stop.getLongitude());
        xPosLabel = new Label("Stop x position: " + stop.getPos_x().toString());
        yPosLabel = new Label("Stop y position: " + stop.getPos_y().toString());

        stopCodeLabel.setStyle(fontStyle);
        stopNameLabel.setStyle(fontStyle);
        latitudeLabel.setStyle(fontStyle);
        longitudeLabel.setStyle(fontStyle);
        xPosLabel.setStyle(fontStyle);
        yPosLabel.setStyle(fontStyle);

        VBox mainYAxis;
        mainYAxis = new VBox();
        mainYAxis.setStyle("-fx-padding: 20 0 0 20");
        mainYAxis.setSpacing(10);
        mainYAxis.getChildren().addAll(stopCodeLabel, stopNameLabel, latitudeLabel, longitudeLabel, xPosLabel, yPosLabel);

        Scene scene = new Scene(mainYAxis);
        popup.setScene(scene);
        popup.showAndWait();
    }
}
