package edu.hm.hafner.echarts;

import static net.javacrumbs.jsonunit.assertj.JsonAssertions.assertThatJson;

import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;

/**
 * Tests the class {@link LineSeries}.
 *
 * @author Ullrich Hafner
 */
@SuppressWarnings("deprecation")
class LineSeriesTest {
    private static final String SEVERITY = "High";
    private static final String STACKED = "stacked";
    private static final String LINE = "line";
    private static final String COLOR = "#fff";

    @Test
    void shouldCreateLineSeriesStackedLines() {
        var lineSeries = createLineSeries(LineSeries.StackedMode.STACKED, LineSeries.FilledMode.LINES);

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
        var lineSeries = createLineSeries(LineSeries.StackedMode.SEPARATE_LINES, LineSeries.FilledMode.LINES);

        assertThatJson(lineSeries).node("areaStyle").isNull();
        assertThatJson(lineSeries).node("stack").isEqualTo(StringUtils.EMPTY);
        assertThatOtherPropertiesAreCorrectlySet(lineSeries);
    }

    @Test
    void shouldCreateLineSeriesStackedFilled() {
        var lineSeries = createLineSeries(LineSeries.StackedMode.STACKED, LineSeries.FilledMode.FILLED);

        assertThatJson(lineSeries).node("areaStyle").isEqualTo(new AreaStyle());
        assertThatJson(lineSeries).node("stack").isEqualTo(STACKED);
        assertThatOtherPropertiesAreCorrectlySet(lineSeries);
    }

    @Test
    void shouldCreateLineSeriesLinesFilled() {
        var lineSeries = createLineSeries(LineSeries.StackedMode.SEPARATE_LINES, LineSeries.FilledMode.FILLED);

        assertThatJson(lineSeries).node("areaStyle").isEqualTo(new AreaStyle());
        assertThatJson(lineSeries).node("stack").isEqualTo(StringUtils.EMPTY);
        assertThatOtherPropertiesAreCorrectlySet(lineSeries);
    }

    @Test
    void shouldCreateLineSeriesWithValues() {
        var lineSeries = new LineSeries(SEVERITY, COLOR, LineSeries.StackedMode.STACKED, LineSeries.FilledMode.LINES);
        lineSeries.add(22);

        assertThatJson(lineSeries).node("data").isArray().hasSize(1).contains(22);
    }

    private String createLineSeries(final LineSeries.StackedMode stacked, final LineSeries.FilledMode lines) {
        return new LineSeries(SEVERITY, COLOR, stacked, lines).toString();
    }
}
