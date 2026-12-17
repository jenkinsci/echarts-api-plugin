package io.jenkins.plugins.echarts;

import edu.hm.hafner.echarts.BuildResult;
import io.jenkins.plugins.util.BuildAction;
import java.util.Iterator;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import org.kohsuke.stapler.bind.JavaScriptMethod;
import tools.jackson.databind.ObjectMapper;

/**
 * The trend chart of a build: the results of the build and of the builds before it. A plugin shows this chart in the
 * card of its results on the build page with the tag {@code <c:card-trend-chart>}, so the trend of an older build ends
 * with that build. The trend chart of a job (see {@link AsyncTrendJobAction}) starts with the latest build instead.
 *
 * <p>
 * The model of the chart is obtained using an asynchronous Ajax call, as for the trend chart of a job. The
 * configuration of the chart is the JSON object that the configuration dialog of the job's trend chart stores in the
 * browser's local storage, so both charts show the same series.
 * </p>
 *
 * @see #forAction(Class, BuildAction, BiFunction)
 */
public final class BuildTrendChart implements AsyncConfigurableTrendChart {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final BooleanSupplier visible;
    private final Function<String, Object> modelFactory;

    /**
     * Creates the trend chart of a build whose results are stored in a {@link BuildAction}. The history of the chart
     * starts with the specified action and continues with the actions of the same type of the previous builds.
     *
     * @param actionType
     *         the type of the action to find in the previous builds
     * @param action
     *         the action of the build that ends the trend
     * @param chartFactory
     *         creates the model of the chart (e.g., a {@code LinesChartModel}) from the history and the JSON
     *         configuration of the chart
     * @param <T>
     *         the type of the action
     *
     * @return the trend chart, visible if there are at least two results
     */
    public static <T extends BuildAction<?>> BuildTrendChart forAction(
            final Class<T> actionType,
            final T action,
            final BiFunction<Iterable<BuildResult<T>>, String, Object> chartFactory) {
        Iterable<BuildResult<T>> history = () -> new BuildActionIterator<>(actionType, Optional.of(action));
        return new BuildTrendChart(
                () -> hasAtLeastTwoResults(history), configuration -> chartFactory.apply(history, configuration));
    }

    /**
     * Creates the trend chart of a build.
     *
     * @param visible
     *         determines whether the trend should be shown, typically if there are at least two results
     * @param modelFactory
     *         creates the model of the chart (e.g., a {@code LinesChartModel}) from the JSON configuration of the
     *         chart
     */
    public BuildTrendChart(final BooleanSupplier visible, final Function<String, Object> modelFactory) {
        this.visible = visible;
        this.modelFactory = modelFactory;
    }

    /**
     * Returns whether the specified history contains at least two results.
     *
     * @param history
     *         the history of results
     *
     * @return {@code true} if there are at least two results, {@code false} otherwise
     */
    public static boolean hasAtLeastTwoResults(final Iterable<?> history) {
        Iterator<?> iterator = history.iterator();
        if (iterator.hasNext()) {
            iterator.next();
        }
        return iterator.hasNext();
    }

    @JavaScriptMethod
    @Override
    public String getConfigurableBuildTrendModel(final String configuration) {
        return OBJECT_MAPPER.writeValueAsString(modelFactory.apply(configuration));
    }

    @Override
    public boolean isTrendVisible() {
        return visible.getAsBoolean();
    }
}
