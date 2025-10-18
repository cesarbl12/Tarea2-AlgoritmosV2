package com.example.tareaia;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleLongProperty;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

public class ResultsTable extends TableView<BenchmarkPoint> {

    public ResultsTable() {
        TableColumn<BenchmarkPoint, Number> nCol = new TableColumn<>("n");
        nCol.setCellValueFactory(d -> new SimpleLongProperty(d.getValue().n));

        TableColumn<BenchmarkPoint, Number> iterCol = new TableColumn<>("Iter (ms)");
        iterCol.setCellValueFactory(d -> new SimpleDoubleProperty(d.getValue().msIter()));

        TableColumn<BenchmarkPoint, Number> gaussCol = new TableColumn<>("Gauss (ms)");
        gaussCol.setCellValueFactory(d -> new SimpleDoubleProperty(d.getValue().msGauss()));

        TableColumn<BenchmarkPoint, Number> recCol = new TableColumn<>("Rec (ms)");
        recCol.setCellValueFactory(d -> {
            Double v = d.getValue().msRec();
            return new SimpleDoubleProperty(v == null ? Double.NaN : v);
        });

        getColumns().addAll(nCol, iterCol, gaussCol, recCol);
        setColumnResizePolicy(CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
    }
}
