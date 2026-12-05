package ngrams;

import java.sql.Time;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

/**
 * An object for mapping a year number (e.g. 1996) to numerical data. Provides
 * utility methods useful for data analysis.
 *
 * @author Josh Hug
 */
public class TimeSeries extends TreeMap<Integer, Double> {

    /**
     * If it helps speed up your code, you can assume year arguments to your NGramMap
     * are between 1400 and 2100. We've stored these values as the constants
     * MIN_YEAR and MAX_YEAR here.
     */
    public static final int MIN_YEAR = 1400;
    public static final int MAX_YEAR = 2100;

    /**
     * Constructs a new empty TimeSeries.
     */
    public TimeSeries() {
        super();
    }

    /**
     * Creates a copy of TS, but only between STARTYEAR and ENDYEAR,
     * inclusive of both end points.
     */
    public TimeSeries(TimeSeries ts, int startYear, int endYear) {
        super();
        for (int year : ts.keySet()) {
            if (year >= startYear && year <= endYear) {
                this.put(year, ts.get(year));
            }
        }
    }


    public TimeSeries(int year, double value){
        super();
        this.put(year, value);
    }

    /**
     * Returns all years for this time series in ascending order.
     */
    public List<Integer> years() {
        List<Integer> res = new ArrayList<>();
        if (this.isEmpty()) return res;

        for (int year : this.keySet()) {
            res.add(year);
        }
        return res;
    }

    /**
     * Returns all data for this time series. Must correspond to the
     * order of years().
     */
    public List<Double> data() {
        List<Double> res = new ArrayList<>();
        if (this.isEmpty()) return res;

        for (double val : this.values()) {
            res.add(val);
        }
        return res;
    }

    /**
     * Returns the year-wise sum of this TimeSeries with the given TS. In other words, for
     * each year, sum the data from this TimeSeries with the data from TS. Should return a
     * new TimeSeries (does not modify this TimeSeries).
     * <p>
     * If both TimeSeries don't contain any years, return an empty TimeSeries.
     * If one TimeSeries contains a year that the other one doesn't, the returned TimeSeries
     * should store the value from the TimeSeries that contains that year.
     */
    public TimeSeries plus(TimeSeries ts) {
        TimeSeries res = new TimeSeries(ts, MIN_YEAR, MAX_YEAR);
        if (ts.isEmpty() && this.isEmpty()) return res;

        this.forEach((year, value) -> {
            if (!res.containsKey(year)) {
                res.put(year, value);
            } else {
                res.put(year, value + res.get(year));
            }
        });

        return res;
    }


    /**
     * Returns the quotient of the value for each year this TimeSeries divided by the
     * value for the same year in TS. Should return a new TimeSeries (does not modify this
     * TimeSeries).
     * <p>
     * If TS is missing a year that exists in this TimeSeries, throw an
     * IllegalArgumentException.
     * If TS has a year that is not in this TimeSeries, ignore it.
     */
    public TimeSeries dividedBy(TimeSeries ts) {
        TimeSeries res = new TimeSeries();
        if (this == null) return null;
        if (ts != null && ts.isEmpty() && this.isEmpty()) return res;

        this.forEach((year, value) -> {
            if (!ts.containsKey(year)) {
                throw new IllegalArgumentException("Missing Year: " + year);
            }
            res.put(year, value / ts.get(year));
        });

        return res;
    }

}
