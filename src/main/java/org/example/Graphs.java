package org.example;

import org.knowm.xchart.XYChart;
import org.knowm.xchart.XYChartBuilder;
import org.knowm.xchart.XYSeries;
import org.knowm.xchart.style.markers.SeriesMarkers;

import java.awt.*;


public class Graphs {

    public static XYChart drawGraphicsWithAnalytical(String name, String xTitle, String yTitle, double yMin, double yMax, double xMin,
                                                     double xMax, double[] xData, double[] yData, double[] yDataW, double[] analyticalData) {

        XYChart chart = new XYChartBuilder().xAxisTitle(xTitle).yAxisTitle(yTitle).width(600).height(400).build();
        chart.getStyler().setMarkerSize(3);
        chart.getStyler().setYAxisMin(yMin);
        chart.getStyler().setYAxisMax(yMax);
        chart.getStyler().setXAxisMin(xMin);
        chart.getStyler().setXAxisMax(xMax);

        chart.addSeries("Analytical", Analytical.x, analyticalData).setXYSeriesRenderStyle(XYSeries.XYSeriesRenderStyle.Line).setLineColor(Color.GREEN);
        chart.addSeries("LW: " + name, xData, yDataW).setXYSeriesRenderStyle(XYSeries.XYSeriesRenderStyle.Scatter).setMarkerColor(Color.BLUE).setMarker(SeriesMarkers.CIRCLE);
        chart.addSeries("LF: " + name, xData, yData).setXYSeriesRenderStyle(XYSeries.XYSeriesRenderStyle.Scatter).setMarkerColor(Color.RED).setMarker(SeriesMarkers.CIRCLE);

        return chart;
    }

    public static XYChart drawGraphics(String name, String xTitle, String yTitle, double yMin, double yMax, double xMin,
                                       double xMax, double[] xData, double[] yData) {

        XYChart chart = new XYChartBuilder().xAxisTitle(xTitle).yAxisTitle(yTitle).width(600).height(400).build();
        chart.getStyler().setMarkerSize(3);
        chart.getStyler().setYAxisMin(yMin);
        chart.getStyler().setYAxisMax(yMax);
        chart.getStyler().setXAxisMin(xMin);
        chart.getStyler().setXAxisMax(xMax);

        XYSeries series = chart.addSeries(name, xData, yData);
        series.setXYSeriesRenderStyle(XYSeries.XYSeriesRenderStyle.Scatter);
        series.setMarker(SeriesMarkers.CIRCLE);

        return chart;
    }


}
