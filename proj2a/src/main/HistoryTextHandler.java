package main;

import browser.NgordnetQuery;
import browser.NgordnetQueryHandler;
import ngrams.NGramMap;
import ngrams.TimeSeries;
import spark.Request;
import spark.Response;

import java.sql.Time;
import java.util.HashMap;
import java.util.List;

public class HistoryTextHandler extends NgordnetQueryHandler {
    private NGramMap map;

    public HistoryTextHandler(NGramMap map) {
        this.map = map;
    }

    @Override
    public String handle(NgordnetQuery q) {
        String response = "";

        HashMap<String, TimeSeries> wordCounts = map.getWordCounts();
        int startYear = q.startYear();
        int endYear = q.endYear();

        for (String word : wordCounts.keySet()) {
            TimeSeries ts = map.weightHistory(word, startYear, endYear);

            response += word;
            response += ": ";
            response += ts.toString();
            response += "\n";
        }

        return response;
    }

}
