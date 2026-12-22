/* global echartsJenkinsApi */
(function () {
    function renderCardTrendCharts() {
        document.querySelectorAll(".echarts-card-trend:not([data-rendered])").forEach(chartDiv => {
            chartDiv.setAttribute("data-rendered", "true");
            echartsJenkinsApi.renderCardTrendChart(chartDiv, window[chartDiv.getAttribute("data-proxy")]);
        });
    }

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", renderCardTrendCharts);
    }
    else {
        renderCardTrendCharts();
    }
})();
