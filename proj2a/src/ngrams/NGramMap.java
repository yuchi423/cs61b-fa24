package ngrams;

import java.sql.Time;
import java.util.Collection;
import java.util.HashMap;

import edu.princeton.cs.algs4.In;

import static ngrams.TimeSeries.MAX_YEAR;
import static ngrams.TimeSeries.MIN_YEAR;

/**
 * An object that provides utility methods for making queries on the
 * Google NGrams dataset (or a subset thereof).
 * <p>
 * An NGramMap stores pertinent data from a "words file" and a "counts
 * file". It is not a map in the strict sense, but it does provide additional
 * functionality.
 *
 * @author Josh Hug
 */
public class NGramMap {

    private HashMap<String, TimeSeries> wordCounts = new HashMap<>(); // 记录某个word，以及它在各年对应出现的次数
    private TimeSeries ts_counts = new TimeSeries(); //记录每年年所有单词的总次数

    /**
     * Constructs an NGramMap from WORDSFILENAME and COUNTSFILENAME.
     */
    public NGramMap(String wordsFilename, String countsFilename) {
        In in_words = new In(wordsFilename);
        In in_counts = new In(countsFilename);

         /*
        难点：如何保证wordCounts的key为某个单词的情况下，不断往里面加入新的TimeSeries记录？
        wordCounts.put()要制定某个具体的word的key，以及这个word对应的timeSeries
        这个word对应的TimeSeries从哪来？现在的想法是ts_words
        这有什么问题？ts_words不知道谁属于谁。-->ts_words本身也作为一种hashmap记录单词信息？
        -->那直接put进入wordcount不就行了吗？干嘛留着ts_words？
         */
        while (!in_words.isEmpty()) {
            String nextLine = in_words.readLine();
            String[] splitLine = nextLine.split("\t");

            String word = splitLine[0];
            int year = Integer.parseInt(splitLine[1]);
            double counts = Double.parseDouble(splitLine[2]);

            if (wordCounts.containsKey(word)) {
                wordCounts.get(word).put(year, counts);
            } else {
                wordCounts.put(word, new TimeSeries(year, counts));
            }
        }

        while (!in_counts.isEmpty()) {
            String nextLine = in_counts.readLine();
            String[] splitLine = nextLine.split(",");

            int year = Integer.parseInt(splitLine[0]);
            double counts = Double.parseDouble(splitLine[1]);

            ts_counts.put(year, counts);
        }

    }

    /**
     * Provides the history of WORD between STARTYEAR and ENDYEAR, inclusive of both ends. The
     * returned TimeSeries should be a copy, not a link to this NGramMap's TimeSeries. In other
     * words, changes made to the object returned by this function should not also affect the
     * NGramMap. This is also known as a "defensive copy". If the word is not in the data files,
     * returns an empty TimeSeries.
     */
    public TimeSeries countHistory(String word, int startYear, int endYear) {
        if (!wordCounts.containsKey(word)) return new TimeSeries();

        TimeSeries ts = wordCounts.get(word);
        TimeSeries res = new TimeSeries(ts, startYear, endYear);

        return res;
    }

    /**
     * Provides the history of WORD. The returned TimeSeries should be a copy, not a link to this
     * NGramMap's TimeSeries. In other words, changes made to the object returned by this function
     * should not also affect the NGramMap. This is also known as a "defensive copy". If the word
     * is not in the data files, returns an empty TimeSeries.
     */
    public TimeSeries countHistory(String word) {
        if (!wordCounts.containsKey(word)) return new TimeSeries();

        TimeSeries ts = wordCounts.get(word);
        TimeSeries res = new TimeSeries();

        return res.plus(ts);
    }

    /**
     * Returns a defensive copy of the total number of words recorded per year in all volumes.
     */
    public TimeSeries totalCountHistory() {
        TimeSeries ts = new TimeSeries(ts_counts, MIN_YEAR, MAX_YEAR); //选择最大最小年份之外的时间过滤，相当于原样复制无过滤
        return ts;
    }

    /**
     * Provides a TimeSeries containing the relative frequency per year of WORD between STARTYEAR
     * and ENDYEAR, inclusive of both ends. If the word is not in the data files, returns an empty
     * TimeSeries.
     */
    public TimeSeries weightHistory(String word, int startYear, int endYear) {
        if (!wordCounts.containsKey(word)) return new TimeSeries();

        TimeSeries counts = new TimeSeries(ts_counts, startYear, endYear); //denominator
        TimeSeries words = new TimeSeries(wordCounts.get(word), startYear, endYear); //numerator

        return words.dividedBy(counts);
    }

    /**
     * Provides a TimeSeries containing the relative frequency per year of WORD compared to all
     * words recorded in that year. If the word is not in the data files, returns an empty
     * TimeSeries.
     */
    public TimeSeries weightHistory(String word) {
        if (!wordCounts.containsKey(word)) return new TimeSeries();

        TimeSeries counts = new TimeSeries(ts_counts, MIN_YEAR, MAX_YEAR);
        TimeSeries words = new TimeSeries(wordCounts.get(word), MIN_YEAR, MAX_YEAR);

        return words.dividedBy(counts);
    }

    /**
     * Provides the summed relative frequency per year of all words in WORDS between STARTYEAR and
     * ENDYEAR, inclusive of both ends. If a word does not exist in this time frame, ignore it
     * rather than throwing an exception.
     */
    public TimeSeries summedWeightHistory(Collection<String> words, int startYear, int endYear) {
        TimeSeries ts = new TimeSeries();
        for (String word : words) {
            ts = ts.plus(weightHistory(word, startYear, endYear));
        }
        return ts;
    }

    /**
     * Returns the summed relative frequency per year of all words in WORDS. If a word does not
     * exist in this time frame, ignore it rather than throwing an exception.
     */
    public TimeSeries summedWeightHistory(Collection<String> words) {
        TimeSeries ts = new TimeSeries();
        for (String word : words) {
            ts = ts.plus(weightHistory(word));
        }
        return ts;
    }

    public HashMap<String, TimeSeries> getWordCounts() {
        return wordCounts;
    }

    public TimeSeries getTsCounts() {
        return ts_counts;
    }
}
