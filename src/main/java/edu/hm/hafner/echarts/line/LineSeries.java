package edu.hm.hafner.echarts.line;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import edu.hm.hafner.echarts.AreaStyle;
import edu.hm.hafner.echarts.Emphasis;
import edu.hm.hafner.echarts.ItemStyle;
import edu.umd.cs.findbugs.annotations.CheckForNull;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.lang3.StringUtils;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.annotation.JsonSerialize;

/**
 * UI model for an ECharts line chart series property. Simple data bean that will be converted to JSON.
 *
 * <p>This class will be automatically converted to a JSON object.
 *
 * @author Ullrich Hafner
 */
@SuppressWarnings("FieldCanBeLocal")
public class LineSeries {
    private final String name;

    @SuppressFBWarnings("SS_SHOULD_BE_STATIC")
    @SuppressWarnings("FieldCanBeStatic")
    private final String type = "line";

    @SuppressFBWarnings("SS_SHOULD_BE_STATIC")
    @SuppressWarnings("FieldCanBeStatic")
    private final String symbol = "circle";

    private final List<Double> data = new ArrayList<>();
    private final ItemStyle itemStyle;
    private final StackedMode stackedMode;
    private final FilledMode filledMode;
    private boolean zeroValuesHidden = false;

    /**
     * Creates a new instance of {@link LineSeries}.
     *
     * @param name the name of the series
     * @param color the color of the series
     * @param stackedMode determines the {@link StackedMode} to use
     * @param filledMode determines the {@link FilledMode} to use
     */
    public LineSeries(
            final String name, final String color, final StackedMode stackedMode, final FilledMode filledMode) {
        this.name = name;
        itemStyle = new ItemStyle(color);
        this.stackedMode = stackedMode;
        this.filledMode = filledMode;
    }

    /**
     * Creates a new instance of {@link LineSeries}.
     *
     * @param name the name of the series
     * @param color the color of the series
     * @param stackedMode determines the {@link StackedMode} to use
     * @param filledMode determines the {@link FilledMode} to use
     * @param values the values of the series
     */
    public LineSeries(
            final String name,
            final String color,
            final StackedMode stackedMode,
            final FilledMode filledMode,
            final List<Double> values) {
        this(name, color, stackedMode, filledMode);

        addAll(values);
    }

    public String getName() {
        return name;
    }

    public String getSymbol() {
        return symbol;
    }

    public String getStack() {
        return stackedMode == StackedMode.STACKED ? "stacked" : StringUtils.EMPTY;
    }

    public String getType() {
        return type;
    }

    @CheckForNull
    public AreaStyle getAreaStyle() {
        return filledMode == FilledMode.FILLED ? new AreaStyle() : null;
    }

    /**
     * Returns the values of this series.
     *
     * @return the values, {@link Double#NaN} for missing values
     */
    @JsonSerialize(contentUsing = MissingValueSerializer.class)
    public List<Double> getData() {
        return data;
    }

    public ItemStyle getItemStyle() {
        return itemStyle;
    }

    @CheckForNull
    public Emphasis getEmphasis() {
        return filledMode == FilledMode.LINES ? new Emphasis() : null;
    }

    /**
     * Adds a new build result to this series.
     *
     * @param value the new build result
     */
    public void add(final double value) {
        data.add(0, value);
    }

    /**
     * Adds a new build result to this series.
     *
     * @param values the new build result
     */
    public final void addAll(final List<Double> values) {
        data.addAll(values);
    }

    /**
     * Shows the value 0 as a gap. In a stacked chart, a series without values is otherwise drawn as a line on top of
     * the other series: e.g., a red line for the failed tests is visible even if there are no failures at all. A zero
     * next to another value is still part of the line, so the line starts and ends at zero and a single value between
     * two zeros is visible.
     *
     * <p>Call this method after all values have been added. Do not use this method for series with missing values: the
     * tooltip shows the value 0 for all gaps of this series.
     */
    public void hideZeroValues() {
        zeroValuesHidden = true;

        List<Double> original = List.copyOf(data);
        for (int i = 0; i < original.size(); i++) {
            if (isZero(original, i) && isZero(original, i - 1) && isZero(original, i + 1)) {
                data.set(i, Double.NaN);
            }
        }
    }

    private boolean isZero(final List<Double> values, final int index) {
        return index < 0 || index >= values.size() || Double.compare(Math.abs(values.get(index)), 0) == 0;
    }

    /**
     * Returns whether the value 0 is shown as a gap.
     *
     * @return {@code true} if the value 0 is shown as a gap, {@code false} if it is part of the line
     * @see #hideZeroValues()
     */
    @JsonInclude(Include.NON_DEFAULT)
    public boolean isZeroValuesHidden() {
        return zeroValuesHidden;
    }

    @Override
    public String toString() {
        return new ObjectMapper().writeValueAsString(this);
    }

    /** Determines whether multiple lines of a chart will be stacked or shown as separate lines. */
    public enum StackedMode {
        STACKED,
        SEPARATE_LINES
    }

    /** Determines whether the area of the lines should be filled or just the lines should be shown. */
    public enum FilledMode {
        FILLED,
        LINES
    }
}
