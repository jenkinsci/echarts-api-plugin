package edu.hm.hafner.echarts.line;

import static net.javacrumbs.jsonunit.assertj.JsonAssertions.assertThatJson;

import edu.hm.hafner.echarts.AreaStyle;
import edu.hm.hafner.echarts.line.LineSeries.FilledMode;
import edu.hm.hafner.echarts.line.LineSeries.StackedMode;
import java.util.List;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;

/**
 * Tests the class {@link LineSeries}.
 *
 * @author Ullrich Hafner
 */
class LineSeriesTest {
    private static final String SEVERITY = "High";
    private static final String STACKED = "stacked";
    private static final String LINE = "line";
    private static final String COLOR = "#fff";

    @Test
    void shouldCreateLineSeriesStackedLines() {
        var lineSeries = createLineSeries(StackedMode.STACKED, FilledMode.LINES);

        assertThatJson(lineSeries).node("areaStyle").isNull();
        assertThatJson(lineSeries).node("stack").isEqualTo(STACKED);
        assertThatOtherPropertiesAreCorrectlySet(lineSeries);
    }

    private void assertThatOtherPropertiesAreCorrectlySet(final String lineSeries) {
        assertThatJson(lineSeries).node("name").isEqualTo(SEVERITY);
        assertThatJson(lineSeries).node("type").isEqualTo(LINE);
        assertThatJson(lineSeries).node("data").isArray().hasSize(0);
    }

    @Test
    void shouldCreateLineSeriesLines() {
        var lineSeries = createLineSeries(StackedMode.SEPARATE_LINES, FilledMode.LINES);

        assertThatJson(lineSeries).node("areaStyle").isNull();
        assertThatJson(lineSeries).node("stack").isEqualTo(StringUtils.EMPTY);
        assertThatOtherPropertiesAreCorrectlySet(lineSeries);
    }

    @Test
    void shouldCreateLineSeriesStackedFilled() {
        var lineSeries = createLineSeries(StackedMode.STACKED, FilledMode.FILLED);

        assertThatJson(lineSeries).node("areaStyle").isEqualTo(new AreaStyle());
        assertThatJson(lineSeries).node("stack").isEqualTo(STACKED);
        assertThatOtherPropertiesAreCorrectlySet(lineSeries);
    }

    @Test
    void shouldCreateLineSeriesLinesFilled() {
        var lineSeries = createLineSeries(StackedMode.SEPARATE_LINES, FilledMode.FILLED);

        assertThatJson(lineSeries).node("areaStyle").isEqualTo(new AreaStyle());
        assertThatJson(lineSeries).node("stack").isEqualTo(StringUtils.EMPTY);
        assertThatOtherPropertiesAreCorrectlySet(lineSeries);
    }

    @Test
    void shouldCreateLineSeriesWithValues() {
        var lineSeries = new LineSeries(SEVERITY, COLOR, StackedMode.STACKED, FilledMode.LINES);
        lineSeries.add(22);

        assertThatJson(lineSeries).node("data").isArray().hasSize(1).contains(22.0);
    }

    @Test
    void shouldWriteMissingValuesAsNull() {
        var lineSeries = new LineSeries(
                SEVERITY, COLOR, StackedMode.SEPARATE_LINES, FilledMode.LINES, List.of(Double.NaN, 0.0, 14.5));

        assertThatJson(lineSeries.toString()).node("data").isEqualTo("[null, 0.0, 14.5]");
    }

    private String createLineSeries(final StackedMode stacked, final FilledMode lines) {
        return new LineSeries(SEVERITY, COLOR, stacked, lines).toString();
    }
}
