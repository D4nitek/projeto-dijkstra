package pt.pa.view.dialogs;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import pt.pa.model.Stop;
import pt.pa.model.TransportMap;
import pt.pa.observer.Observer;

import static pt.pa.model.TransportMap.getStop;

/**
 * This class generates and shows a dialog with Metrics Information .
 */
public class MetricsDialog implements Observer {

    private CategoryAxis xAxis;
    private NumberAxis yAxis;
    private BarChart<String, Number> barChart;
    private XYChart.Series<String, Number> series;
    private ObservableList<String> stopList;
    private ListView<String> stopListView;
    private TransportMap model;
    private Stage popup;

    /**
     * @param model [TransportMap]
     */
    public MetricsDialog(TransportMap model) {

        this.model = model;

        String fontStyle = "-fx-font-size: 16";
        popup = new Stage();

        popup.setWidth(800);
        popup.setHeight(600);
        popup.setResizable(false);

        popup.setTitle("Metrics Information");

        xAxis = new CategoryAxis();
        yAxis = new NumberAxis();
        xAxis.setLabel("Stops");
        yAxis.setLabel("Degree");

        barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("Stops by Connectivity");

        series = new XYChart.Series<>();
        series.setName("Stops");

        barChart.getData().add(series);

        stopList = FXCollections.observableArrayList();
        stopListView = new ListView<>(stopList);

        VBox metricsVBox = new VBox();
        metricsVBox.setSpacing(10);
        metricsVBox.setAlignment(Pos.CENTER);
        metricsVBox.getChildren().addAll(stopListView, barChart);

        metricsVBox.getChildren().forEach(item -> {
            if (item instanceof Label) {
                ((Label) item).getStyleClass().add("label");
            }
        });

        updateBarChart();
        updateStopListView();

        popup.setScene(new Scene(metricsVBox));
    }

    /**
     * Show the dialog and wait for user interaction.
     */
    public void showAndWait() {
        popup.showAndWait();
    }

    /**
     * Update the dialog with the new data.
     * @param o the object to be updated
     */
    @Override
    public void update(Object o) {
        if(o instanceof TransportMap) {
            this.model = (TransportMap) o;
        }

        System.out.println("MetricsDialog: update");

        updateStopListView();
        updateBarChart();
    }

    /**
     * Update the stop list view.
     */
    public void updateStopListView() {
        stopList.setAll(model.getStopViewList());
    }

    /**
     * Update the bar chart.
     */
    public void updateBarChart() {
        series.getData().clear();
        for (Stop stop : model.getFiveMostConnectedStops()) {
            int connectionCount = model.getGraph().incidentEdges(getStop(stop.getStopCode(), model.getGraph())).size();
            series.getData().add(new XYChart.Data<>(stop.getStopName(), connectionCount));
        }
    }
}
