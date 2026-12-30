package edu.hm.hafner.echarts.line;

import static edu.hm.hafner.echarts.assertions.Assertions.assertThat;
import static net.javacrumbs.jsonunit.assertj.JsonAssertions.assertThatJson;

import edu.hm.hafner.echarts.line.LineSeries.FilledMode;
import edu.hm.hafner.echarts.line.LineSeries.StackedMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Tests the class {@link LinesChartModel}.
 *
 * @author Ullrich Hafner
 */
class LinesChartModelTest {
    private static final String COLOR = "#fff";
    private static final List<String> BUILDS = Arrays.asList("#1", "#2", "#3");

    @Test
    void shouldBeEmptyWhenCreated() {
        var model = new LinesChartModel();

        assertThat(model).hasNoSeries();
        assertThat(model).hasNoDomainAxisLabels();
        assertThat(model).hasNoBuildNumbers();

        model.computeVisibleRange();
        assertThat(model.getRangeMax()).isZero();
        assertThat(model.getRangeMin()).isZero();

        assertThat(model.isZeroBasedYAxis()).isFalse();
        assertThat(model.isIntegerRangeAxis()).isTrue();
    }

    @Test
    void shouldAddLabels() {
        var model = new LinesChartModel();

        model.setDomainAxisLabels(BUILDS);

        assertThat(model.size()).isEqualTo(3);
        assertThat(model).hasDomainAxisLabels("#1", "#2", "#3");

        model.setRangeMax(100);
        model.setRangeMin(1000);
        model.useContinuousRangeAxis();
        model.setZeroBasedYAxis(true);

        assertThat(model.getRangeMax()).isEqualTo(100);
        assertThat(model.getRangeMin()).isEqualTo(1000);
        assertThat(model.isIntegerRangeAxis()).isFalse();
        assertThat(model.isZeroBasedYAxis()).isTrue();
    }

    @Test
    void testGetSeries() {
        var model = new LinesChartModel();
        var series = new LineSeries("TestName", "TestColor", StackedMode.STACKED, FilledMode.FILLED);

        model.addSeries(series);

        assertThat(model).hasSeries(series);
    }

    @Test
    void testGetDomainAxisLabels() {
        var singleLabelModel = new LinesChartModel();
        singleLabelModel.setDomainAxisLabels(Collections.singletonList("a"));
        assertThat(singleLabelModel).hasDomainAxisLabels("a");

        var multipleLabelModel = new LinesChartModel();
        multipleLabelModel.setDomainAxisLabels(Arrays.asList("a", "b", "c"));

        assertThat(multipleLabelModel).hasDomainAxisLabels("a", "b", "c");

        multipleLabelModel.setDomainAxisLabels(Arrays.asList("d", "e", "f"));

        assertThat(multipleLabelModel).hasDomainAxisLabels("a", "b", "c", "d", "e", "f");
    }

    @Test
    void shouldCreateLineModel() {
        var model = new LinesChartModel();
        List<String> builds = new ArrayList<>();
        List<LineSeries> series = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            builds.add("#" + (i + 1));
        }
        series.add(new LineSeries("High", COLOR, StackedMode.STACKED, FilledMode.FILLED));
        series.add(new LineSeries("Normal", COLOR, StackedMode.STACKED, FilledMode.FILLED));
        series.add(new LineSeries("Low", COLOR, StackedMode.STACKED, FilledMode.FILLED));

        for (LineSeries severity : series) {
            for (int i = 0; i < 5; i++) {
                severity.add(i * 10 + 5);
            }
        }

        model.setDomainAxisLabels(builds);
        model.addSeries(series);

        assertThatJson(model)
                .node("domainAxisLabels")
                .isArray()
                .hasSize(5)
                .contains("#1")
                .contains("#2")
                .contains("#3")
                .contains("#4")
                .contains("#5");

        assertThatJson(model).node("series").isArray().hasSize(3);

        model.computeVisibleRange();
        assertThat(model.getRangeMax()).isEqualTo(45);
        assertThat(model.getRangeMin()).isEqualTo(5);
    }

    @Test
    void shouldIgnoreMissingValuesInVisibleRange() {
        var model = new LinesChartModel();
        model.addSeries(new LineSeries(
                "CRAP", COLOR, StackedMode.SEPARATE_LINES, FilledMode.LINES, List.of(Double.NaN, 14.0, 5.0)));

        model.computeVisibleRange();

        assertThat(model.getRangeMax()).isEqualTo(14);
        assertThat(model.getRangeMin()).isEqualTo(5);
    }
}
