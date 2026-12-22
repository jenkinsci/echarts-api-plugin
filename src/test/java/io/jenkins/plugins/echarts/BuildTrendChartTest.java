package io.jenkins.plugins.echarts;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import edu.hm.hafner.echarts.BuildResult;
import hudson.model.Run;
import io.jenkins.plugins.util.BuildAction;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Tests the class {@link BuildTrendChart}.
 */
class BuildTrendChartTest {
    private static final String CONFIGURATION = "{\"numberOfBuilds\":\"20\"}";

    @Test
    void shouldHideTrendOfFirstResult() {
        var action = createAction(1, null);

        var chart = BuildTrendChart.forAction(TestAction.class, action, (history, configuration) -> Map.of());

        assertThat(chart.isTrendVisible()).isFalse();
    }

    @Test
    void shouldCreateModelFromHistoryThatEndsWithTheBuild() {
        var first = createAction(1, null);
        var second = createAction(2, first);
        createAction(3, second); // a later build is not part of the trend of the second build

        List<Integer> builds = new ArrayList<>();
        List<String> configurations = new ArrayList<>();
        var chart = BuildTrendChart.forAction(TestAction.class, second, (history, configuration) -> {
            for (BuildResult<TestAction> result : history) {
                builds.add(result.getBuild().getNumber());
            }
            configurations.add(configuration);
            return Map.of("builds", builds);
        });

        assertThat(chart.isTrendVisible()).isTrue();
        assertThat(chart.getConfigurableBuildTrendModel(CONFIGURATION)).isEqualTo("{\"builds\":[2,1]}");
        assertThat(configurations).containsExactly(CONFIGURATION);
    }

    @Test
    void shouldUseSpecifiedVisibilityAndModel() {
        var chart = new BuildTrendChart(() -> false, List::of);

        assertThat(chart.isTrendVisible()).isFalse();
        assertThat(chart.getConfigurableBuildTrendModel("{}")).isEqualTo("[\"{}\"]");
    }

    @Test
    void shouldCountResults() {
        assertThat(BuildTrendChart.hasAtLeastTwoResults(List.of())).isFalse();
        assertThat(BuildTrendChart.hasAtLeastTwoResults(List.of(1))).isFalse();
        assertThat(BuildTrendChart.hasAtLeastTwoResults(List.of(1, 2))).isTrue();
    }

    private TestAction createAction(final int number, final TestAction previous) {
        TestAction action = mock(TestAction.class);
        Run<?, ?> run = mock(Run.class);
        when(run.getNumber()).thenReturn(number);
        when(run.getDisplayName()).thenReturn("#" + number);
        when(action.getOwner()).thenAnswer(i -> run);
        if (previous != null) {
            Run<?, ?> previousRun = previous.getOwner();
            when(run.getPreviousBuild()).thenAnswer(i -> previousRun);
            when(previousRun.getActions(TestAction.class)).thenReturn(List.of(previous));
        }
        return action;
    }

    private abstract static class TestAction extends BuildAction<String> {
        private static final long serialVersionUID = 1L;

        TestAction(final Run<?, ?> owner, final String result) {
            super(owner, result);
        }
    }
}
