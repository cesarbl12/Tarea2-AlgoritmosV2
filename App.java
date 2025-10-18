package com.example.tareaia;

import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        stage.setTitle("Benchmark Sumatoria (Iterativa vs Gauss vs Recursiva)");

        // Controles de configuración
        TextField trialsField = new TextField("3");
        TextField nField = new TextField("100");          // NUEVO: probar un n libre
        Button runSingleBtn = new Button("Probar n");     // NUEVO: botón para un solo n
        Button runBtn = new Button("Ejecutar Benchmark"); // sigue siendo el de la lista por defecto

        HBox controls = new HBox(8,
                new Label("Trials:"), trialsField,
                new Label("n (prueba única):"), nField, runSingleBtn,
                runBtn
        );
        controls.setPadding(new Insets(10));

        // Gráfica
        NumberAxis xAxis = new NumberAxis();
        xAxis.setLabel("n");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Tiempo (ms)");
        LineChart<Number, Number> chart = new LineChart<>(xAxis, yAxis);
        chart.setTitle("Tiempos por método");
        chart.setCreateSymbols(false);

        XYChart.Series<Number, Number> sIter = new XYChart.Series<>();
        sIter.setName("Iterativa");
        XYChart.Series<Number, Number> sGauss = new XYChart.Series<>();
        sGauss.setName("Gauss");
        XYChart.Series<Number, Number> sRec = new XYChart.Series<>();
        sRec.setName("Recursiva (divide)");

        chart.getData().addAll(sIter, sGauss, sRec);

        // Tabla
        ResultsTable table = new ResultsTable();

        VBox root = new VBox(10, controls, chart, new Label("Resultados:"), table);
        root.setPadding(new Insets(10));
        Scene scene = new Scene(root, 980, 720);
        stage.setScene(scene);
        stage.show();

        // Acción: Probar n único
        runSingleBtn.setOnAction(e -> {
            int trials = parseIntOrDefault(trialsField.getText(), 3);
            long n = parseLongOrDefault(nField.getText(), 100L);

            if (n < 100 || n > 100_000_000L) {
                new Alert(Alert.AlertType.WARNING,
                        "Ingresa un n entre 100 y 100,000,000").showAndWait();
                return;
            }

            runSingleBtn.setDisable(true);
            runBtn.setDisable(true);
            sIter.getData().clear();
            sGauss.getData().clear();
            sRec.getData().clear();
            table.getItems().clear();

            Task<List<BenchmarkPoint>> task = new Task<>() {
                @Override
                protected List<BenchmarkPoint> call() {
                    BenchmarkRunner runner = new BenchmarkRunner(trials);
                    return runner.runForNs(List.of(n));
                }
            };

            task.setOnSucceeded(ev -> {
                var points = task.getValue();
                for (BenchmarkPoint p : points) {
                    sIter.getData().add(new XYChart.Data<>(p.n, p.msIter()));
                    sGauss.getData().add(new XYChart.Data<>(p.n, p.msGauss()));
                    if (p.msRec() != null && !p.msRec().isNaN()) {
                        sRec.getData().add(new XYChart.Data<>(p.n, p.msRec()));
                    }
                    table.getItems().add(p);
                }
                runSingleBtn.setDisable(false);
                runBtn.setDisable(false);
            });

            task.setOnFailed(ev -> {
                Throwable ex = task.getException();
                String msg = (ex == null) ? "Error desconocido." :
                        ex.getClass().getSimpleName() +
                                (ex.getMessage() == null ? "" : (": " + ex.getMessage()));
                new Alert(Alert.AlertType.ERROR, "Error en benchmark: " + msg).showAndWait();
                runSingleBtn.setDisable(false);
                runBtn.setDisable(false);
            });

            new Thread(task, "single-n-thread").start();
        });

        // Acción: Benchmark con lista por defecto (100 ... 100,000,000)
        runBtn.setOnAction(e -> {
            int trials = parseIntOrDefault(trialsField.getText(), 3);

            runBtn.setDisable(true);
            runSingleBtn.setDisable(true);
            sIter.getData().clear();
            sGauss.getData().clear();
            sRec.getData().clear();
            table.getItems().clear();

            Task<List<BenchmarkPoint>> task = new Task<>() {
                @Override
                protected List<BenchmarkPoint> call() {
                    BenchmarkRunner runner = new BenchmarkRunner(trials);
                    return runner.runAll();
                }
            };

            task.setOnSucceeded(ev -> {
                List<BenchmarkPoint> points = task.getValue();
                for (BenchmarkPoint p : points) {
                    sIter.getData().add(new XYChart.Data<>(p.n, p.msIter()));
                    sGauss.getData().add(new XYChart.Data<>(p.n, p.msGauss()));
                    if (p.msRec() != null && !p.msRec().isNaN())
                        sRec.getData().add(new XYChart.Data<>(p.n, p.msRec()));
                    table.getItems().add(p);
                }
                runBtn.setDisable(false);
                runSingleBtn.setDisable(false);
            });

            task.setOnFailed(ev -> {
                Throwable ex = task.getException();
                String msg = (ex == null) ? "Error desconocido." :
                        ex.getClass().getSimpleName() +
                                (ex.getMessage() == null ? "" : (": " + ex.getMessage()));
                new Alert(Alert.AlertType.ERROR, "Error en benchmark: " + msg).showAndWait();
                runBtn.setDisable(false);
                runSingleBtn.setDisable(false);
            });

            new Thread(task, "benchmark-thread").start();
        });
    }

    private int parseIntOrDefault(String s, int d) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return d; }
    }
    private long parseLongOrDefault(String s, long d) {
        try { return Long.parseLong(s.trim()); } catch (Exception e) { return d; }
    }

    public static void main(String[] args) { launch(); }
}
