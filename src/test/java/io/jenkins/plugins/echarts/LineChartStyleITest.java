package io.jenkins.plugins.echarts;

import static org.assertj.core.api.Assertions.*;

import edu.hm.hafner.echarts.line.LineSeries;
import edu.hm.hafner.echarts.line.LineSeries.FilledMode;
import edu.hm.hafner.echarts.line.LineSeries.StackedMode;
import edu.hm.hafner.echarts.line.LinesChartModel;
import hudson.model.InvisibleAction;
import hudson.model.RootAction;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.assertj.core.api.AbstractDoubleAssert;
import org.assertj.core.api.ObjectAssert;
import org.htmlunit.html.HtmlPage;
import org.junit.jupiter.api.Test;
import org.jvnet.hudson.test.JenkinsRule;
import org.jvnet.hudson.test.TestExtension;
import org.jvnet.hudson.test.junit.jupiter.WithJenkins;
import org.xml.sax.SAXException;

/**
 * Tests the functions of the script {@code echarts-api.js} that change the style of a line chart. ECharts itself is
 * replaced by a stub that records the options of the chart.
 *
 * @author Ullrich Hafner
 */
@WithJenkins
class LineChartStyleITest {
    private static final String STUBS = """
            var options;
            var chart = { setOption: o => { options = o; }, resize: () => {}, hideLoading: () => {},
                showLoading: () => {} };
            window.echarts = { init: () => chart };
            window.jQuery3 = () => ({ resize: () => {} });
            """;

    @Test
    void shouldChangeStyleOfSeparateLines(final JenkinsRule jenkins) throws IOException, SAXException {
        var page = getPage(jenkins);
        defineModel(page, createModel(StackedMode.SEPARATE_LINES, FilledMode.LINES, 2));

        assertThatScript(page, "echartsJenkinsApi.isStacked(model)").isEqualTo(false);
        assertThatScript(page, "echartsJenkinsApi.isAreaChart(model)").isEqualTo(false);

        page.executeJavaScript(
                "var styled = echartsJenkinsApi.applyLineChartStyle(model, {areaChart: true, zeroBasedYAxis: true})");
        assertThatScript(page, "echartsJenkinsApi.isAreaChart(styled)").isEqualTo(true);
        assertThatScript(page, "styled.series[1].emphasis.focus").isEqualTo("series");
        assertThatNumber(page, "echartsJenkinsApi.getYAxisMinimum(styled)").isEqualTo(0);

        // the original model is not changed, so the default style can be restored
        assertThatScript(page, "echartsJenkinsApi.isAreaChart(model)").isEqualTo(false);
        assertThatScript(page, "echartsJenkinsApi.getYAxisMinimum(model)").isEqualTo("dataMin");
    }

    @Test
    void shouldReplaceAreasWithLines(final JenkinsRule jenkins) throws IOException, SAXException {
        var page = getPage(jenkins);
        defineModel(page, createModel(StackedMode.SEPARATE_LINES, FilledMode.FILLED, 2));
        page.executeJavaScript("var styled = echartsJenkinsApi.applyLineChartStyle(model, {areaChart: false})");

        assertThatScript(page, "echartsJenkinsApi.isAreaChart(model)").isEqualTo(true);
        assertThatScript(page, "echartsJenkinsApi.isAreaChart(styled)").isEqualTo(false);
        assertThatScript(page, "styled.series[0].emphasis.disabled").isEqualTo(true);
    }

    @Test
    void shouldKeepDefaultsOfModel(final JenkinsRule jenkins) throws IOException, SAXException {
        var page = getPage(jenkins);
        var model = createModel(StackedMode.SEPARATE_LINES, FilledMode.FILLED, 2);
        model.setZeroBasedYAxis(true);
        model.setRangeMin(5);
        defineModel(page, model);
        page.executeJavaScript("var styled = echartsJenkinsApi.applyLineChartStyle(model, {})");

        assertThatScript(page, "echartsJenkinsApi.isAreaChart(styled)").isEqualTo(true);
        assertThatNumber(page, "echartsJenkinsApi.getYAxisMinimum(styled)").isEqualTo(0);

        page.executeJavaScript("styled = echartsJenkinsApi.applyLineChartStyle(model, {zeroBasedYAxis: false})");
        assertThatScript(page, "echartsJenkinsApi.isAreaChart(styled)").isEqualTo(true);
        assertThatNumber(page, "echartsJenkinsApi.getYAxisMinimum(styled)").isEqualTo(5);
    }

    @Test
    void shouldNotChangeStyleOfStackedChart(final JenkinsRule jenkins) throws IOException, SAXException {
        var page = getPage(jenkins);
        var model = createModel(StackedMode.STACKED, FilledMode.FILLED, 2);
        model.setRangeMin(5);
        defineModel(page, model);
        page.executeJavaScript(
                "var styled = echartsJenkinsApi.applyLineChartStyle(model, {areaChart: false, zeroBasedYAxis: false})");

        assertThatScript(page, "echartsJenkinsApi.isStacked(styled)").isEqualTo(true);
        assertThatScript(page, "echartsJenkinsApi.isAreaChart(styled)").isEqualTo(true);
        assertThatNumber(page, "echartsJenkinsApi.getYAxisMinimum(styled)({min: 5, max: 9})")
                .isEqualTo(0);
        assertThatNumber(page, "echartsJenkinsApi.getYAxisMinimum(styled)({min: -5, max: 9})")
                .as("negative values are still visible")
                .isEqualTo(-5);
    }

    @Test
    void shouldHandleSingleStackedSeriesAsSeparateLine(final JenkinsRule jenkins) throws IOException, SAXException {
        var page = getPage(jenkins);
        defineModel(page, createModel(StackedMode.STACKED, FilledMode.FILLED, 1));

        assertThatScript(page, "echartsJenkinsApi.isStacked(model)").isEqualTo(false);
        assertThatScript(page, "echartsJenkinsApi.getYAxisMinimum(model)").isEqualTo("dataMin");
    }

    @Test
    void shouldStartStackedTrendChartsAtZero(final JenkinsRule jenkins) throws IOException, SAXException {
        var page = getPage(jenkins);
        defineModel(page, createModel(StackedMode.STACKED, FilledMode.FILLED, 2));
        page.executeJavaScript(STUBS);

        page.executeJavaScript(
                "echartsJenkinsApi.renderConfigurableZoomableTrendChart('chart', JSON.stringify(model), null, null)");
        assertThatNumber(page, "options.yAxis[0].min({min: 5, max: 9})").isEqualTo(0);

        page.executeJavaScript("options = undefined;"
                + "echartsJenkinsApi.renderTrendChart('chart', 'false',"
                + " {getBuildTrendModel: callback => callback({responseJSON: JSON.stringify(model)})})");
        assertThatNumber(page, "options.yAxis[0].min({min: 5, max: 9})").isEqualTo(0);
    }

    private ObjectAssert<Object> assertThatScript(final HtmlPage page, final String script) {
        return assertThat(page.executeJavaScript(script).getJavaScriptResult()).as(script);
    }

    private AbstractDoubleAssert<?> assertThatNumber(final HtmlPage page, final String script) {
        var result = page.executeJavaScript(script).getJavaScriptResult();
        assertThat(result).as(script).isInstanceOf(Number.class);
        return assertThat(((Number) result).doubleValue()).as(script);
    }

    private void defineModel(final HtmlPage page, final LinesChartModel model) {
        page.executeJavaScript("var model = " + model + ";");
    }

    private LinesChartModel createModel(final StackedMode stacked, final FilledMode filled, final int size) {
        var model = new LinesChartModel();
        model.setDomainAxisLabels(List.of("#1", "#2"));
        for (int i = 0; i < size; i++) {
            model.addSeries(new LineSeries("Series " + i, "#000000", stacked, filled, List.of(5.0, 7.0)));
        }
        return model;
    }

    private HtmlPage getPage(final JenkinsRule jenkins) throws IOException, SAXException {
        var page = jenkins.createWebClient().goTo("line-chart");
        assertThat(page.getWebResponse().getStatusCode()).isEqualTo(HttpServletResponse.SC_OK);
        return page;
    }

    /**
     * Provides a page that includes the script.
     */
    @TestExtension
    @SuppressWarnings("PMD.PublicMemberInNonPublicType") // Jenkins requires public extensions
    public static class LineChartAction extends InvisibleAction implements RootAction {
        @Override
        public String getUrlName() {
            return "line-chart";
        }
    }
}
