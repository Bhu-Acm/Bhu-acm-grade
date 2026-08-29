document.addEventListener("DOMContentLoaded", () => {
    const chartDom = document.getElementById("phaseChart");
    if (!chartDom || typeof echarts === "undefined") {
        return;
    }

    const chart = echarts.init(chartDom);
    chart.setOption({
        animationDuration: 700,
        tooltip: {
            trigger: "item"
        },
        series: [
            {
                type: "pie",
                radius: ["48%", "76%"],
                avoidLabelOverlap: true,
                label: {
                    color: "#1f2937",
                    formatter: "{b}\n{c}%"
                },
                itemStyle: {
                    borderRadius: 10,
                    borderColor: "#ffffff",
                    borderWidth: 3
                },
                data: [
                    { value: 25, name: "工程骨架", itemStyle: { color: "#0f766e" } },
                    { value: 75, name: "后续阶段", itemStyle: { color: "#d1d5db" } }
                ]
            }
        ]
    });

    window.addEventListener("resize", () => chart.resize());
});

