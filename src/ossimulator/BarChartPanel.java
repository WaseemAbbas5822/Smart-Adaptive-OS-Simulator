package ossimulator;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

public class BarChartPanel extends JPanel {

    private String[] categories;
    private double[][] data;     // [series][category]
    private String[] seriesNames;
    private Color[]  seriesColors;
    private String   yLabel;

    public BarChartPanel() {
        setBackground(Theme.SURFACE);
    }

    public void setData(String[] categories, double[][] data, String[] seriesNames, Color[] colors, String yLabel) {
        this.categories  = categories;
        this.data        = data;
        this.seriesNames = seriesNames;
        this.seriesColors= colors;
        this.yLabel      = yLabel;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (data == null || categories == null || categories.length == 0) {
            g.setColor(Theme.MUTED);
            g.drawString("Run analysis to see chart", 20, getHeight()/2);
            return;
        }
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int PAD_L = 55, PAD_R = 20, PAD_T = 20, PAD_B = 50;
        int w = getWidth() - PAD_L - PAD_R;
        int h = getHeight() - PAD_T - PAD_B;

        // max value
        double maxVal = 0;
        for (double[] series : data) for (double v : series) maxVal = Math.max(maxVal, v);
        if (maxVal == 0) maxVal = 1;

        int nCat = categories.length;
        int nSer = seriesNames.length;
        int groupW = w / nCat;
        int barW   = Math.max(4, (groupW - 10) / nSer);

        // grid lines
        int nLines = 5;
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 9));
        for (int i = 0; i <= nLines; i++) {
            int y = PAD_T + h - (int)(h * i / nLines);
            g2.setColor(new Color(0x2a2f40));
            g2.drawLine(PAD_L, y, PAD_L + w, y);
            double val = maxVal * i / nLines;
            g2.setColor(Theme.MUTED);
            String lbl = String.format("%.0f", val);
            g2.drawString(lbl, PAD_L - 5 - g2.getFontMetrics().stringWidth(lbl), y + 4);
        }

        // axes
        g2.setColor(Theme.BORDER);
        g2.drawLine(PAD_L, PAD_T, PAD_L, PAD_T + h);
        g2.drawLine(PAD_L, PAD_T + h, PAD_L + w, PAD_T + h);

        // bars
        for (int ci = 0; ci < nCat; ci++) {
            int groupX = PAD_L + ci * groupW + 5;
            for (int si = 0; si < nSer; si++) {
                double val = (si < data.length && ci < data[si].length) ? data[si][ci] : 0;
                int barH = (int)(h * val / maxVal);
                int bx   = groupX + si * barW;
                int by   = PAD_T + h - barH;
                Color c  = seriesColors[si % seriesColors.length];
                g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 80));
                g2.fillRoundRect(bx, by, barW - 2, barH, 3, 3);
                g2.setColor(c);
                g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(bx, by, barW - 2, barH, 3, 3);
            }
            // category label
            g2.setColor(Theme.MUTED2);
            g2.setFont(new Font("JetBrains Mono", Font.PLAIN, 9));
            FontMetrics fm = g2.getFontMetrics();
            String cat = categories[ci];
            g2.drawString(cat, groupX + (groupW - fm.stringWidth(cat))/2 - 5, PAD_T + h + 14);
        }

        // legend
        int lx = PAD_L + 10;
        int ly  = PAD_T + h + 30;
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 9));
        for (int si = 0; si < nSer; si++) {
            Color c = seriesColors[si % seriesColors.length];
            g2.setColor(new Color(c.getRed(),c.getGreen(),c.getBlue(),120));
            g2.fillRect(lx, ly - 8, 10, 10);
            g2.setColor(Theme.MUTED2);
            g2.drawString(seriesNames[si], lx + 13, ly);
            lx += g2.getFontMetrics().stringWidth(seriesNames[si]) + 28;
        }
    }
}
