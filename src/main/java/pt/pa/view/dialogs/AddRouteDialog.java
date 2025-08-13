package pt.pa.view.dialogs;

import com.brunomnsilva.smartgraph.graph.Vertex;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import pt.pa.model.Route;
import pt.pa.model.Stop;
import pt.pa.utils.TransportationType;
import pt.pa.utils.Util;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;


/**
 * This class generates and shows the dialog that allows adding a route.
 */
public class AddRouteDialog {
    /**
     * @param stops [Collection]
     * @return dialog to add a route
     */
    public static Route showAddRouteDialog(Collection<Vertex<Stop>> stops) {
        Stage popup = new Stage();
        final Route[] createdRoute = {null};

        popup.setWidth(700);
        popup.setHeight(500);
        popup.initModality(Modality.APPLICATION_MODAL);

        Label addRouteFromLabel = new Label("Add a Route from:");
        Label addRouteToLabel = new Label("to:");

        ComboBox<Stop> stopCodeFieldFrom = new ComboBox<>();
        ComboBox<Stop> stopCodeFieldTo = new ComboBox<>();

        stopCodeFieldFrom.setPromptText("Stop Code");
        stopCodeFieldTo.setPromptText("Stop Code");

        for (Vertex<Stop> vertex : stops) {
            stopCodeFieldFrom.getItems().add(vertex.element());
            stopCodeFieldTo.getItems().add(vertex.element());
        }

        HBox comboBoxHbox = new HBox();
        comboBoxHbox.setAlignment(Pos.CENTER);
        comboBoxHbox.setSpacing(10);
        comboBoxHbox.getChildren().addAll(addRouteFromLabel, stopCodeFieldFrom, addRouteToLabel, stopCodeFieldTo);

        Map<String, HBox> transportFields = new LinkedHashMap<>();
        String[] transportModes = {"Train", "Bus", "Walk", "Boat", "Bicycle"};

        for (String mode : transportModes) {
            HBox transportBox = new HBox();
            transportBox.setAlignment(Pos.CENTER);
            transportBox.setSpacing(10);

            Label modeLabel = new Label(mode + ":");
            modeLabel.setPrefWidth(100);
            modeLabel.setAlignment(Pos.CENTER_RIGHT);
            TextField distanceField = new TextField();
            distanceField.setPromptText("Distance");
            TextField durationField = new TextField();
            durationField.setPromptText("Duration");
            TextField costField = new TextField();
            costField.setPromptText("Cost");

            transportBox.getChildren().addAll(modeLabel, distanceField, durationField, costField);
            transportFields.put(mode, transportBox);
        }

        VBox layout = new VBox();
        layout.setSpacing(10);
        layout.setAlignment(Pos.CENTER);
        
        layout.getChildren().addAll(comboBoxHbox);

        for (HBox transportBox : transportFields.values()) {
            layout.getChildren().add(transportBox);
        }

        Button addButton = new Button("Add");
        addButton.setOnAction(event -> {

            if (stopCodeFieldFrom.getValue() == null || stopCodeFieldTo.getValue() == null) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error");
                alert.setHeaderText("Invalid input");
                alert.setContentText("Please select a start and end stop.");
                alert.showAndWait();
                return;
            }

            String start = stopCodeFieldFrom.getValue().getStopCode();
            String end = stopCodeFieldTo.getValue().getStopCode();
            if (start != null && end != null) {
                try {
                    String[] route = getRouteInputData(transportFields, stopCodeFieldFrom, stopCodeFieldTo);
                    Map<TransportationType, Route.TransportDetails> transportDetailsMap = Util.createTransportDetailsMap(route);
                    createdRoute[0] = new Route(start, end, transportDetailsMap);
                    popup.close();
                } catch (Exception e) {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Error");
                    alert.setContentText("Invalid input");
                    alert.showAndWait();
                }
            }
        });


        layout.getChildren().add(addButton);

        Scene scene = new Scene(layout);
        scene.getStylesheets().add("styles/interface.css");
        popup.setScene(scene);
        popup.showAndWait();

        return createdRoute[0];
    }

    /**
     * Returns the input data from the dialog.
     *
     * @param transportFields the fields for the transportation types
     * @param stopCodeFieldFrom the start stop
     * @param stopCodeFieldTo the end stop
     * @return the input data
     */
    private static String[] getRouteInputData(Map<String, HBox> transportFields, ComboBox<Stop> stopCodeFieldFrom, ComboBox<Stop> stopCodeFieldTo) {
        String[] routeData = new String[20];

        routeData[0] = stopCodeFieldFrom.getValue().getStopCode();
        routeData[1] = stopCodeFieldTo.getValue().getStopCode();

        routeData[2] = ((TextField) transportFields.get("Train").getChildren().get(1)).getText();
        routeData[3] = ((TextField) transportFields.get("Bus").getChildren().get(1)).getText();
        routeData[4] = ((TextField) transportFields.get("Boat").getChildren().get(1)).getText();
        routeData[5] = ((TextField) transportFields.get("Walk").getChildren().get(1)).getText();
        routeData[6] = ((TextField) transportFields.get("Bicycle").getChildren().get(1)).getText();

        routeData[7] = ((TextField) transportFields.get("Train").getChildren().get(2)).getText();
        routeData[8] = ((TextField) transportFields.get("Bus").getChildren().get(2)).getText();
        routeData[9] = ((TextField) transportFields.get("Boat").getChildren().get(2)).getText();
        routeData[10] = ((TextField) transportFields.get("Walk").getChildren().get(2)).getText();
        routeData[11] = ((TextField) transportFields.get("Bicycle").getChildren().get(2)).getText();

        routeData[12] = ((TextField) transportFields.get("Train").getChildren().get(3)).getText();
        routeData[13] = ((TextField) transportFields.get("Bus").getChildren().get(3)).getText();
        routeData[14] = ((TextField) transportFields.get("Boat").getChildren().get(3)).getText();
        routeData[15] = ((TextField) transportFields.get("Walk").getChildren().get(3)).getText();
        routeData[16] = ((TextField) transportFields.get("Bicycle").getChildren().get(3)).getText();

        return routeData;
    }
}
