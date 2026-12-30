package edu.hm.hafner.echarts.line;

import static java.util.Arrays.asList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.google.errorprone.annotations.CanIgnoreReturnValue;
import edu.hm.hafner.echarts.Build;
import edu.hm.hafner.echarts.BuildResult;
import edu.hm.hafner.echarts.ChartModelConfiguration;
import edu.hm.hafner.echarts.ChartModelConfiguration.AxisType;
import edu.hm.hafner.echarts.ResultTime;
import edu.hm.hafner.echarts.TimeFacade;
import edu.hm.hafner.util.VisibleForTesting;
import edu.umd.cs.findbugs.annotations.CheckForNull;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Tests the class {@link SeriesBuilder} using the dumb implementation {@link TestSeriesBuilder} for testing purposes to
 * not depend on any concrete implementations.
 *
 * @author Florian Pirchmoser
 */
class SeriesBuilderTest {
    private static final ChartModelConfiguration CONFIG_BUILD_COUNT_NONE = createWithBuildCount(0);
    private static final ChartModelConfiguration CONFIG_BUILD_COUNT_ONE = createWithBuildCount(1);
    private static final ChartModelConfiguration CONFIG_BUILD_COUNT_TWO = createWithBuildCount(2);
    private static final ChartModelConfiguration CONFIG_BUILD_DATE = createWithBuildDate();

    private static final LocalDateTime DAY = LocalDateTime.of(2000, 1, 1, 0, 0);
    private static final LocalDateTime PREVIOUS_DAY = DAY.minusDays(1);
    private static final LocalDateTime SAME_DAY = DAY.plusHours(4);
    private static final LocalDateTime NEXT_DAY = DAY.plusDays(1);

    private static final BuildResult<?> RUN_PREVIOUS_DAY = createRun(1, PREVIOUS_DAY);
    private static final BuildResult<?> RUN_DAY = createRun(2, DAY);
    private static final BuildResult<?> RUN_SAME_DAY = createRun(3, SAME_DAY);
    private static final BuildResult<?> RUN_NEXT_DAY = createRun(4, NEXT_DAY);

    private static final List<Double> FIRST_SERIES = series(0.0, 1.0, 2.0);
    private static final List<Double> SECOND_SERIES = series(3.0, 4.0, 5.0);
    private static final List<Double> FORTH_SERIES = series(9.0, 10.0, 11.0);
    private static final List<Double> AVERAGE_SECOND_AND_THIRD_SERIES = series(4.5, 5.5, 6.5);
    private static final String FIRST_KEY = "high";
    private static final String SECOND_KEY = "normal";
    private static final String THIRD_KEY = "low";

    private static Stream<Arguments> createDataSetData() {
        return Stream.of(
                new TestArgumentsBuilder()
                        .setTestName("build count 0, 2 runs")
                        .setTime(resultTime(false))
                        .setConfig(CONFIG_BUILD_COUNT_NONE)
                        .setRuns(RUN_SAME_DAY, RUN_DAY)
                        .setExpected(FIRST_SERIES)
                        .build(),
                new TestArgumentsBuilder()
                        .setTestName("build count 1, 2 runs")
                        .setTime(resultTime(false))
                        .setConfig(CONFIG_BUILD_COUNT_ONE)
                        .setRuns(RUN_SAME_DAY, RUN_DAY)
                        .setExpected(FIRST_SERIES)
                        .build(),
                new TestArgumentsBuilder()
                        .setTestName("build count 2, 0 runs")
                        .setTime(resultTime(false))
                        .setConfig(CONFIG_BUILD_COUNT_TWO)
                        .setRuns()
                        .setExpected()
                        .build(),
                new TestArgumentsBuilder()
                        .setTestName("build count 2, 1 run")
                        .setTime(resultTime(false))
                        .setConfig(CONFIG_BUILD_COUNT_TWO)
                        .setRuns(RUN_DAY)
                        .setExpected(FIRST_SERIES)
                        .build(),
                new TestArgumentsBuilder()
                        .setTestName("build count 2, 2 runs")
                        .setTime(resultTime(false))
                        .setConfig(CONFIG_BUILD_COUNT_TWO)
                        .setRuns(RUN_DAY, RUN_NEXT_DAY)
                        .setExpected(FIRST_SERIES, SECOND_SERIES)
                        .build(),
                new TestArgumentsBuilder()
                        .setTestName("build date, never too old, 0 runs")
                        .setTime(resultTime(false))
                        .setConfig(CONFIG_BUILD_DATE)
                        .setRuns()
                        .setExpected()
                        .build(),
                new TestArgumentsBuilder()
                        .setTestName("build date, never too old, 1 runs")
                        .setTime(resultTime(false))
                        .setConfig(CONFIG_BUILD_DATE)
                        .setRuns(RUN_DAY)
                        .setExpected(FIRST_SERIES)
                        .build(),
                new TestArgumentsBuilder()
                        .setTestName("build date, never too old, 2 runs")
                        .setTime(resultTime(false))
                        .setConfig(CONFIG_BUILD_DATE)
                        .setRuns(RUN_PREVIOUS_DAY, RUN_DAY)
                        .setExpected(FIRST_SERIES, SECOND_SERIES)
                        .build(),
                new TestArgumentsBuilder()
                        .setTestName("build date, always true, 2 runs")
                        .setTime(resultTime(true))
                        .setConfig(CONFIG_BUILD_DATE)
                        .setRuns(RUN_PREVIOUS_DAY, RUN_DAY)
                        .setExpected()
                        .build(),
                new TestArgumentsBuilder()
                        .setTestName("build date, first too old, 2 runs")
                        .setTime(resultTime(false, true))
                        .setConfig(CONFIG_BUILD_DATE)
                        .setRuns(RUN_PREVIOUS_DAY, RUN_DAY)
                        .setExpected(FIRST_SERIES)
                        .build(),
                new TestArgumentsBuilder()
                        .setTestName("build date, never too old, average same days")
                        .setTime(resultTime(false))
                        .setConfig(CONFIG_BUILD_DATE)
                        .setRuns(RUN_PREVIOUS_DAY, RUN_DAY, RUN_SAME_DAY, RUN_NEXT_DAY)
                        .setExpected(FIRST_SERIES, AVERAGE_SECOND_AND_THIRD_SERIES, FORTH_SERIES)
                        .build());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("createDataSetData")
    @SuppressWarnings("PMD.ControlFlowInTest")
    void shouldCreateDataSet(
            @SuppressWarnings("unused") final String testName,
            final ResultTime time,
            final ChartModelConfiguration config,
            final Iterable<? extends BuildResult<Object>> runs,
            final List<List<Double>> expected) {
        TimeFacade.reset();
        SeriesBuilder<Object> seriesBuilder = new TestSeriesBuilder(time);

        var result = seriesBuilder.createDataSet(config, runs);

        if (expected.isEmpty()) {
            assertThat(result.getDataSetIds()).isEmpty();
        } else {
            assertThat(result.getSeries(FIRST_KEY)).isEqualTo(expected.get(0));
            assertThat(result.getSeries(SECOND_KEY)).isEqualTo(expected.get(1));
            assertThat(result.getSeries(THIRD_KEY)).isEqualTo(expected.get(2));
        }
    }

    @Test
    void shouldAcceptImmutableSeries() {
        var previous = Map.of(FIRST_KEY, 1.0, SECOND_KEY, 2.0);
        var current = Map.of(FIRST_KEY, 3.0);
        List<BuildResult<Map<String, Double>>> runs =
                List.of(new BuildResult<>(new Build(2), current), new BuildResult<>(new Build(1), previous));
        var seriesBuilder = new SeriesBuilder<Map<String, Double>>() {
            @Override
            protected Map<String, Double> computeSeries(final Map<String, Double> series) {
                return series;
            }
        };

        var result = seriesBuilder.createDataSet(new ChartModelConfiguration(), runs);

        assertThat(result.getDataSetIds()).containsExactlyInAnyOrder(FIRST_KEY, SECOND_KEY);
        assertThat(result.getSeries(FIRST_KEY)).containsExactly(1.0, 3.0);
        assertThat(result.getSeries(SECOND_KEY)).containsExactly(2.0, 0.0);
        assertThat(current).containsOnlyKeys(FIRST_KEY);
    }

    @Test
    void shouldShowMissingValuesAsGap() {
        var result = new MapSeriesBuilder(MissingValues.GAP)
                .createDataSet(
                        new ChartModelConfiguration(),
                        List.of(
                                createResult(3, NEXT_DAY, Map.of(FIRST_KEY, 5.0, SECOND_KEY, 14.0)),
                                createResult(2, DAY, Map.of(FIRST_KEY, 3.0, SECOND_KEY, Double.NaN)),
                                createResult(1, PREVIOUS_DAY, Map.of(FIRST_KEY, 1.0))));

        assertThat(result.getSeries(FIRST_KEY)).containsExactly(1.0, 3.0, 5.0);
        assertThat(result.getSeries(SECOND_KEY)).containsExactly(Double.NaN, Double.NaN, 14.0);
        assertThat(result.getMinimumValue()).isEqualTo(1.0);
        assertThat(result.getMaximumValue()).isEqualTo(14.0);
    }

    @Test
    void shouldIgnoreMissingValuesInAverageOfDay() {
        TimeFacade.reset();
        var runs = List.of(
                createResult(3, SAME_DAY, Map.of(FIRST_KEY, 4.0, SECOND_KEY, 14.0)),
                createResult(2, DAY, Map.of(FIRST_KEY, 2.0)),
                createResult(1, PREVIOUS_DAY, Map.of(FIRST_KEY, 1.0)));

        var gaps = new MapSeriesBuilder(MissingValues.GAP).createDataSet(CONFIG_BUILD_DATE, runs);

        assertThat(gaps.getSeries(FIRST_KEY)).containsExactly(1.0, 3.0);
        assertThat(gaps.getSeries(SECOND_KEY)).containsExactly(Double.NaN, 14.0);

        var zeros = new MapSeriesBuilder(MissingValues.ZERO).createDataSet(CONFIG_BUILD_DATE, runs);

        assertThat(zeros.getSeries(FIRST_KEY)).containsExactly(1.0, 3.0);
        assertThat(zeros.getSeries(SECOND_KEY)).containsExactly(0.0, 7.0);
    }

    private static BuildResult<Map<String, Double>> createResult(
            final int buildNumber, final LocalDateTime buildTime, final Map<String, Double> series) {
        return new BuildResult<>(createRun(buildNumber, buildTime).getBuild(), series);
    }

    private static ChartModelConfiguration createWithBuildCount(final int count) {
        ChartModelConfiguration configuration = createConfiguration();
        when(configuration.isBuildCountDefined()).thenReturn(true);
        when(configuration.getBuildCount()).thenReturn(count);
        return configuration;
    }

    private static ChartModelConfiguration createWithBuildDate() {
        ChartModelConfiguration config = createConfiguration();
        when(config.getAxisType()).thenReturn(AxisType.DATE);
        return config;
    }

    private static ChartModelConfiguration createConfiguration() {
        return mock(ChartModelConfiguration.class);
    }

    private static BuildResult<?> createRun(final int buildNumber, final LocalDateTime buildTime) {
        var build = new Build(buildNumber, "#%s".formatted(buildNumber), (int)
                buildTime.atZone(ZoneId.systemDefault()).toInstant().getEpochSecond());

        return new BuildResult<>(build, DAY);
    }

    private static ResultTime resultTime(final Boolean value, final Boolean... continuations) {
        ResultTime time = mock(ResultTime.class);
        when(time.isResultTooOld(any(ChartModelConfiguration.class), any(BuildResult.class)))
                .thenReturn(value, continuations);
        return time;
    }

    private static List<Double> series(final Double... values) {
        return asList(values);
    }

    /** Uses the results as series. */
    private static class MapSeriesBuilder extends SeriesBuilder<Map<String, Double>> {
        MapSeriesBuilder(final MissingValues missingValues) {
            super(missingValues);
        }

        @Override
        protected Map<String, Double> computeSeries(final Map<String, Double> series) {
            return series;
        }
    }

    /** Dumb test implementation returning integers starting with 1 to n as series, three at a time. */
    @SuppressWarnings("PMD.AssignmentInOperand")
    private static class TestSeriesBuilder extends SeriesBuilder<Object> {
        private int count;

        @VisibleForTesting
        TestSeriesBuilder(final ResultTime resultTime) {
            super(resultTime);
        }

        @Override
        protected Map<String, Double> computeSeries(final Object current) {
            Map<String, Double> values = new HashMap<>();
            values.put(FIRST_KEY, (double) count++);
            values.put(SECOND_KEY, (double) count++);
            values.put(THIRD_KEY, (double) count++);
            return values;
        }
    }

    /** Helps to build arguments to parameterized test. */
    private static class TestArgumentsBuilder {
        @CheckForNull
        private String testName;

        @CheckForNull
        private ChartModelConfiguration config;

        @CheckForNull
        private List<BuildResult<?>> runs;

        @CheckForNull
        private List<List<Double>> series;

        @CheckForNull
        private ResultTime time;

        @CanIgnoreReturnValue
        TestArgumentsBuilder setConfig(final ChartModelConfiguration config) {
            this.config = config;

            return this;
        }

        /**
         * Set the name displayed as test name.
         *
         * @param name of the test
         * @return this
         */
        @CanIgnoreReturnValue
        TestArgumentsBuilder setTestName(final String name) {
            testName = name;

            return this;
        }

        /**
         * Set the result time used in test.
         *
         * @param time used in test.
         * @return this
         */
        @CanIgnoreReturnValue
        TestArgumentsBuilder setTime(final ResultTime time) {
            this.time = time;

            return this;
        }

        /**
         * Set the analysis runs used in test.
         *
         * @param runs used in test, defaults to empty list
         * @return this
         */
        @CanIgnoreReturnValue
        TestArgumentsBuilder setRuns(final BuildResult<?>... runs) {
            this.runs = asList(runs);

            return this;
        }

        /**
         * Set the tests expectations.
         *
         * @param expectedSeries to use in test, defaults to empty list
         * @return this
         */
        @SafeVarargs
        @CanIgnoreReturnValue
        final TestArgumentsBuilder setExpected(final List<Double>... expectedSeries) {
            series = new ArrayList<>();

            if (expectedSeries.length == 0) {
                return this;
            }

            int dataSetSize = expectedSeries[0].size();

            for (int i = 0; i < dataSetSize; i++) {
                List<Double> dataSetValues = new ArrayList<>();
                series.add(dataSetValues);
                dataSetValues.add(expectedSeries[0].get(i));
            }

            for (int s = 1; s < expectedSeries.length; s++) {
                for (int i = 0; i < dataSetSize; i++) {
                    List<Double> dataSetValues = series.get(i);
                    dataSetValues.add(expectedSeries[s].get(i));
                }
            }

            return this;
        }

        /**
         * Builds the test case arguments.
         *
         * @return test arg
         */
        Arguments build() {
            return Arguments.of(testName, time, config, runs, series);
        }
    }
}
