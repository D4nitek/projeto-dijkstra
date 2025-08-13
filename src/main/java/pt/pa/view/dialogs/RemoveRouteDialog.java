package pt.pa.view.dialogs;

import com.brunomnsilva.smartgraph.graph.Edge;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import pt.pa.model.Route;
import pt.pa.model.Stop;
import pt.pa.model.TransportMap;

import java.util.Collection;
import java.util.List;

import static pt.pa.model.TransportMap.getStop;

/**
 * This class generates and shows the dialog that allows removing a route.
 */
public class RemoveRouteDialog {
    /**
     * @param routes [Collection]
     * @param model [TransportMap]
     * @return the remove route dialog
     */
    public static String[] showRemoveRouteDialog(Collection<Edge<Route, Stop>> routes, TransportMap model) {
        Stage popup = new Stage();
        String[] routeCodes = new String[2];

        popup.setWidth(450);
        popup.setHeight(300);
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setResizable(false);
        popup.setTitle("Remove a Route");

        Label infoLabel = new Label("Remove a Route");

        ComboBox<Route> routeComboBox = new ComboBox<>();
        routeComboBox.setPromptText("Route to delete...");
        routeComboBox.getStyleClass().add("combo-box");

        for (Edge<Route, Stop> route : routes) {
            routeComboBox.getItems().add(route.element());
        }

        routeComboBox.setConverter(new StringConverter<Route>() {
            @Override
            public String toString(Route route) {
                return getStop(route.getStopCodeStart(), model.getGraph()).element().getStopName() + " -> " + getStop(route.getStopCodeEnd(), model.getGraph()).element().getStopName();
            }

            @Override
            public Route fromString(String string) {
                return null;
            }
        });

        Button removeButton = new Button("Remove");
        removeButton.getStyleClass().add("button");

        removeButton.setOnAction(event -> {
            Route selectedRoute = routeComboBox.getSelectionModel().getSelectedItem();
            if (selectedRoute != null) {
                routeCodes[0] = selectedRoute.getStopCodeStart();
                routeCodes[1] = selectedRoute.getStopCodeEnd();
                popup.close();
            } else {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error");
                alert.setHeaderText("No route selected");
                alert.setContentText("Please select a route to remove.");
                alert.showAndWait();
            }
        });

        VBox layout = new VBox();
        layout.setSpacing(10);
        layout.setAlignment(Pos.CENTER);
        layout.getChildren().addAll(infoLabel, routeComboBox, removeButton);

        Scene scene = new Scene(layout);
        scene.getStylesheets().add("styles/interface.css");
        popup.setScene(scene);
        popup.showAndWait();

        return routeCodes;
    }
}
