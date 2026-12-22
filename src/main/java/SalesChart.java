import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.data.category.DefaultCategoryDataset;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

public class SalesChart {
    public static void show(Map<String, Double> averages) {
        DefaultCategoryDataset data = new DefaultCategoryDataset();
        for (String platform : averages.keySet()) {
            data.addValue(averages.get(platform), "Продажи", platform);
        }
        JFreeChart chart = ChartFactory.createBarChart(
                "Средние мировые продажи игр по платформам",
                "Платформа", "Млн копий на игру", data,
                PlotOrientation.HORIZONTAL, false, true, false);

        var plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);
        BarRenderer bars = (BarRenderer) plot.getRenderer();
        bars.setBarPainter(new StandardBarPainter());
        bars.setShadowVisible(false);
        bars.setSeriesPaint(0, new Color(24, 117, 153));

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Вариант 8. Продажи видеоигр");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            ChartPanel panel = new ChartPanel(chart);
            panel.setMaximumDrawHeight(1600);
            panel.setMaximumDrawWidth(2600);
            frame.setContentPane(panel);
            frame.setSize(900, 720);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
