package io.jenkins.plugins.echarts;

import static org.assertj.core.api.Assertions.*;

import hudson.model.InvisibleAction;
import hudson.model.RootAction;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.htmlunit.html.DomElement;
import org.htmlunit.html.HtmlPage;
import org.junit.jupiter.api.Test;
import org.jvnet.hudson.test.JenkinsRule;
import org.jvnet.hudson.test.TestExtension;
import org.jvnet.hudson.test.junit.jupiter.WithJenkins;
import org.xml.sax.SAXException;

/**
 * Tests the tag {@code treemap-details-link} and the associated function {@code showTreeMapDetailsLink} of the script
 * {@code echarts-api.js}. ECharts itself is replaced by a stub that records the click listeners.
 *
 * @author Ullrich Hafner
 */
@WithJenkins
class TreeMapDetailsLinkITest {
    private static final String CHART_STUB = """
            var listeners = [];
            var chart = {
                on: function (type, listener) { listeners.push(listener); },
                off: function (type, listener) { listeners = listeners.filter(l => l !== listener); }
            };
            function click(params) { listeners.forEach(l => l(params)); }
            function show() {
                echartsJenkinsApi.showTreeMapDetailsLink(chart, 'default', function (node) {
                    return node.id ? {name: node.name, url: 'file/' + node.id, tooltip: node.path} : undefined;
                });
            }
            show();
            """;
    private static final String CLICK_FILE =
            "click({dataIndex: 5, data: {id: 'a', name: '<b>A.java</b>', path: 'src/A.java'}})";

    @Test
    void shouldShowHint(final JenkinsRule jenkins) throws IOException, SAXException {
        var page = getPage(jenkins);

        assertThatHintIsShown(page, "default", "Click a file to enlarge it and to get the link to its details");
        assertThatHintIsShown(page, "custom", "Select a <b>package</b>");
        assertThat(getLink(page).getTextContent()).startsWith("Details of ");
    }

    @Test
    void shouldShowLinkOfSelectedNode(final JenkinsRule jenkins) throws IOException, SAXException {
        var page = getPage(jenkins);
        page.executeJavaScript(CHART_STUB);

        page.executeJavaScript(CLICK_FILE);
        assertThatLinkIsShown(page);

        page.executeJavaScript("click({nodeData: {dataIndex: 5}})"); // the selected node in the breadcrumb
        assertThatLinkIsShown(page);

        page.executeJavaScript("click({nodeData: {dataIndex: 2}})"); // a parent in the breadcrumb
        assertThatLinkIsHidden(page);

        page.executeJavaScript(CLICK_FILE);
        page.executeJavaScript("click({dataIndex: 2, data: {name: 'folder'}})");
        assertThatLinkIsHidden(page);
    }

    @Test
    void shouldHideLinkIfChartIsRenderedAgain(final JenkinsRule jenkins) throws IOException, SAXException {
        var page = getPage(jenkins);
        page.executeJavaScript(CHART_STUB);
        page.executeJavaScript(CLICK_FILE);
        assertThatLinkIsShown(page);

        page.executeJavaScript("show()");

        assertThatLinkIsHidden(page);
        assertThat(page.executeJavaScript("listeners.length === 1").getJavaScriptResult())
                .as("the listener of the previous call is replaced")
                .isEqualTo(true);
        page.executeJavaScript(CLICK_FILE);
        assertThatLinkIsShown(page);
    }

    private void assertThatLinkIsShown(final HtmlPage page) {
        var link = getLink(page);
        assertThat(link.hasAttribute("hidden")).isFalse();
        assertThat(link.getTextContent()).isEqualTo("Details of <b>A.java</b>");
        assertThat(link.getAttribute("href")).isEqualTo("file/a");
        assertThat(link.getAttribute("title")).isEqualTo("src/A.java");
        assertThat(getHint(page, "default").hasAttribute("hidden")).isTrue();
    }

    private void assertThatLinkIsHidden(final HtmlPage page) {
        assertThat(getLink(page).hasAttribute("hidden")).isTrue();
        assertThat(getLink(page).hasAttribute("href")).isFalse();
        assertThat(getHint(page, "default").hasAttribute("hidden")).isFalse();
    }

    private void assertThatHintIsShown(final HtmlPage page, final String id, final String text) {
        assertThat(getHint(page, id).getTextContent()).isEqualTo(text);
        assertThat(getHint(page, id).hasAttribute("hidden")).isFalse();
        assertThat(getLink(page).hasAttribute("hidden")).isTrue();
    }

    private DomElement getHint(final HtmlPage page, final String id) {
        return page.querySelector("#" + id + " .echarts-treemap-details-hint");
    }

    private DomElement getLink(final HtmlPage page) {
        return page.querySelector("#default .echarts-treemap-details-link");
    }

    @SuppressWarnings("PMD.CloseResource") // the client is closed by the JenkinsRule
    private HtmlPage getPage(final JenkinsRule jenkins) throws IOException, SAXException {
        var client = jenkins.createWebClient();
        // the scripts of ECharts are added when the plugin is packaged, so they are not available in the tests
        client.getOptions().setThrowExceptionOnFailingStatusCode(false);
        var page = client.goTo("tree-map");
        assertThat(page.getWebResponse().getStatusCode()).isEqualTo(HttpServletResponse.SC_OK);
        return page;
    }

    /**
     * Provides a page that uses the tag.
     */
    @TestExtension
    @SuppressWarnings("PMD.PublicMemberInNonPublicType") // Jenkins requires public extensions
    public static class TreeMapAction extends InvisibleAction implements RootAction {
        @Override
        public String getUrlName() {
            return "tree-map";
        }
    }
}
