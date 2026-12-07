package main;

import browser.NgordnetQuery;
import browser.NgordnetQueryHandler;
import ngrams.NGramMap;
import ngrams.TimeSeries;
import org.knowm.xchart.XYChart;
import plotting.Plotter;

import java.util.ArrayList;
import java.util.List;

import static ngrams.TimeSeries.MAX_YEAR;
import static ngrams.TimeSeries.MIN_YEAR;

public class HistoryHandler extends NgordnetQueryHandler {
    private NGramMap map;

    public HistoryHandler(NGramMap map) {
        this.map = map;
    }

    @Override
    public String handle(NgordnetQuery q) {
        String encodedImage;

        List<String> words = q.words();
        int startYear = q.startYear();
        int endYear = q.endYear();

        List<TimeSeries> lts = new ArrayList<>();

        for (String word : words) {
            TimeSeries timeSeries = map.weightHistory(word, startYear, endYear);
            if (timeSeries.isEmpty()) {
                continue;
            }
            lts.add(timeSeries);
        }

        XYChart chart = Plotter.generateTimeSeriesChart(words, lts);
        encodedImage = Plotter.encodeChartAsString(chart);

        return encodedImage;
    }
}
