package pt.pa.view.dialogs;

import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import pt.pa.model.Stop;
import javafx.scene.Scene;

/**
 * This class generates and shows the dialog that allows adding a stop.
 */
public class AddStopDialog {
    /**
     * @return dialog to add a stop
     */
    public static Stop showAddStopDialog() {
        Stage popup = new Stage();
        final Stop[] createdStop = {null};

        popup.setWidth(450);
        popup.setHeight(300);
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setResizable(false);
        popup.setTitle("Add a Stop");

        Label infoLabel = new Label("Add a Stop");

        HBox stopCodeBox = new HBox();
        TextField stopCodeField = new TextField();
        TextField stopNameField = new TextField();
        stopCodeField.setPromptText("Stop Code");
        stopNameField.setPromptText("Stop Name");
        stopCodeBox.getChildren().addAll(stopCodeField, stopNameField);

        HBox latlongBox = new HBox();
        TextField latitudeField = new TextField();
        TextField longitudeField = new TextField();
        latitudeField.setPromptText("Latitude");
        longitudeField.setPromptText("Longitude");
        latlongBox.getChildren().addAll(latitudeField, longitudeField);

        HBox posBox = new HBox();
        TextField posXField = new TextField();
        TextField posYField = new TextField();
        posXField.setPromptText("Posição X");
        posYField.setPromptText("Posição Y");
        posBox.getChildren().addAll(posXField, posYField);

        Button addButton = new Button("Add");
        addButton.getStyleClass().add("button");

        VBox layout = new VBox();
        layout.setSpacing(10);
        layout.setAlignment(Pos.CENTER);
        layout.getChildren().addAll(infoLabel, stopCodeBox, latlongBox, posBox,  addButton);

        layout.getChildren().forEach(item -> {
            if (item instanceof Label label) {
                label.getStyleClass().add("label");
            }

            if (item instanceof HBox hbox) {

                hbox.getChildren().forEach(hboxItem -> {
                    hboxItem.getStyleClass().add("text-field");
                });

                hbox.setSpacing(10);
                hbox.setAlignment(Pos.CENTER);
            }
        });

        addButton.setOnAction(event -> {
            if (stopCodeField.getText().isEmpty() || stopNameField.getText().isEmpty() || latitudeField.getText().isEmpty() || longitudeField.getText().isEmpty() || posXField.getText().isEmpty() || posYField.getText().isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Please fill in all fields.", ButtonType.OK);
                alert.showAndWait();
                return;
            }

            try {
                String stopCode = stopCodeField.getText();
                String stopName = stopNameField.getText();
                Double latitude = Double.parseDouble(latitudeField.getText());
                Double longitude = Double.parseDouble(longitudeField.getText());
                int posX = Integer.parseInt(posXField.getText());
                int posY = Integer.parseInt(posYField.getText());

                if (posX > 1024 || posY > 720) {
                    Alert alert = new Alert(Alert.AlertType.ERROR,
                            "Please enter valid X and Y positions (X <= 1024, Y <= 720).",
                            ButtonType.OK);
                    alert.showAndWait();
                    return;
                }

                createdStop[0] = new Stop(stopCode, stopName, latitude, longitude, posX, posY);
                popup.close();
            } catch (NumberFormatException ex) {
               Alert alert = new Alert(Alert.AlertType.ERROR,
                        "Please enter valid numeric values for latitude, longitude, X, and Y positions.",
                        ButtonType.OK);
                alert.showAndWait();
            }
        });

        Scene scene = new Scene(layout);
        scene.getStylesheets().add("styles/interface.css");
        popup.setScene(scene);
        popup.showAndWait();

        return createdStop[0];
    }
}