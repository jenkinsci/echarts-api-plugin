package edu.hm.hafner.echarts.line;

/**
 * Determines how to show a series in builds that do not provide a value for this series, e.g., because the
 * corresponding metric has been introduced in a later build.
 *
 * @author Ullrich Hafner
 */
public enum MissingValues {
    /** Missing values are shown as 0. Use this option for charts with stacked series. */
    ZERO(0.0),
    /**
     * Missing values are not shown, so the line of the series has a gap. In the data set these values are represented
     * by {@link Double#NaN}, in the JSON model by {@code null}.
     */
    GAP(Double.NaN);

    private final Double value;

    MissingValues(final Double value) {
        this.value = value;
    }

    Double getValue() {
        return value;
    }
}
