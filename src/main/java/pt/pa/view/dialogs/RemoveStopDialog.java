package pt.pa.view.dialogs;

import com.brunomnsilva.smartgraph.graph.Vertex;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import pt.pa.model.Stop;
import pt.pa.model.TransportMap;

import java.util.Collection;
import java.util.List;

/**
 * This class generates and shows the dialog that allows removing a stop.
 */
public class RemoveStopDialog {
    /**
     * @param stops [Collection]
     * @return the add stop dialog
     */
    public static String showAddStopDialog(Collection<Vertex<Stop>> stops) {
        Stage popup = new Stage();
        final String[] stopCode = {null};
        popup.setWidth(550);
        popup.setHeight(150);
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setResizable(false);
        popup.setTitle("Remove a Stop");

        Label infoLabel = new Label("Remove a Stop:");
        Button removeButton = new Button("Remove");

        HBox stopCodeBox = new HBox();
        stopCodeBox.setAlignment(Pos.CENTER);
        stopCodeBox.setSpacing(10);
        ComboBox<Stop> stopCodeField = new ComboBox<>();
        stopCodeField.setPromptText("Stop Code");
        for (Vertex<Stop> stop : stops) {
            stopCodeField.getItems().add(stop.element());
        }
        stopCodeBox.getChildren().addAll(infoLabel, stopCodeField, removeButton);
        stopCodeField.getStyleClass().add("combo-box");
        removeButton.getStyleClass().add("button");

        removeButton.setOnAction(event -> {
            if (stopCodeField.getValue() == null) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error");
                alert.setHeaderText("Invalid Stop Code");
                alert.setContentText("Please select a valid stop code.");
                alert.showAndWait();
                return;
            }
            stopCode[0] = stopCodeField.getValue().getStopCode();
            popup.close();
        });

        VBox layout = new VBox();
        layout.setAlignment(Pos.CENTER);
        layout.getChildren().addAll(stopCodeBox);

        Scene scene = new Scene(layout);
        scene.getStylesheets().add("styles/interface.css");
        popup.setScene(scene);
        popup.showAndWait();

        return stopCode[0];
    }
}
