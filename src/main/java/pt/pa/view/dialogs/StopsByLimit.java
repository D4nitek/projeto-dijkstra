package pt.pa.view.dialogs;

import com.brunomnsilva.smartgraph.graph.Vertex;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import pt.pa.model.Stop;
import pt.pa.model.TransportMap;

import java.util.Set;

import static pt.pa.model.TransportMap.getStop;
import static pt.pa.utils.Util.setConverter;

/**
 * This class generates and shows a dialog to show the stops by limit.
 */
public class StopsByLimit {
    private Stage popup;
    private TransportMap model;
    private ComboBox<Vertex<Stop>> originStopCombobox;
    private ObservableList<String> stopList;
    private ListView<String> stopListView;
    private Button calculateButton;

    /**
     * Creates a new dialog to show the stops by limit.
     *
     * @param model the model to get the stops
     */
    public StopsByLimit(TransportMap model) {
        this.model = model;
        popup = new Stage();
        popup.setWidth(800);
        popup.setHeight(600);
        popup.setResizable(false);
        popup.setTitle("Stops by Limit");
        popup.initModality(Modality.APPLICATION_MODAL);

        Label infoLabel = new Label("Stops by Limit");
        infoLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        HBox limitBox = new HBox();
        limitBox.setAlignment(Pos.CENTER);
        limitBox.setSpacing(10);


        TextField limitField = new TextField();
        originStopCombobox = new ComboBox<>();
        originStopCombobox.setPromptText("Origin Stop");
        originStopCombobox.getStyleClass().add("combo-box");
        for (Vertex<Stop> stop : model.getStops().stream().sorted((s1, s2) -> s1.element().getStopName().compareTo(s2.element().getStopName())).toList()) {
            originStopCombobox.getItems().add(stop);
        }

        limitField.setPromptText("Limit");
        limitField.getStyleClass().add("text-field");
        limitBox.getChildren().addAll(originStopCombobox, limitField);

        stopList = FXCollections.observableArrayList();
        stopListView = new ListView<>(stopList);

        calculateButton = new Button("Calculate");
        calculateButton.getStyleClass().add("button");

        calculateButton.setOnAction(e -> {
            if (originStopCombobox.getSelectionModel().getSelectedItem() == null || limitField.getText().isEmpty()) {
                return;
            }
            updateStopListView(originStopCombobox.getValue().element(), Integer.parseInt(limitField.getText()));
        });

        setConverter(originStopCombobox);

        VBox layout = new VBox();
        layout.getChildren().addAll(infoLabel, limitBox, calculateButton, stopListView);
        layout.setSpacing(10);
        layout.setAlignment(Pos.CENTER);


        popup.setScene(new Scene(layout));
        popup.getScene().getStylesheets().add("styles/interface.css");
    }

    /**
     * Shows the dialog and waits for the user to close it.s
     */
    public void showAndWait() {
        popup.showAndWait();
    }

    /**
     * Updates the stop list view with the stops by limit.
     *
     * @param stop  the stop to calculate the stops by limit
     * @param limit the limit to calculate the stops
     */
    public void updateStopListView(Stop stop, int limit) {
        stopList.clear();
        if (model.getGraph().incidentEdges(getStop(stop.getStopCode(), model.getGraph())).isEmpty()) {
            return;
        }

        Set<Vertex<Stop>> stops = model.getStopsByLimit(stop, limit);

        for (Vertex<Stop> s : stops) {
            stopList.add(s.element().getStopName());
        }
    }
}
