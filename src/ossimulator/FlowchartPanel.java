package ossimulator;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class FlowchartPanel extends JPanel {

    public FlowchartPanel() {
        setBackground(Theme.BG);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(20,20,20,20));

        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBackground(Theme.BG);

        JPanel card = UI.card("Adaptive Scheduler Decision Flowchart", "OS Design Artifact");
        card.setAlignmentX(0);
        JLabel desc = UI.label("Shows how the Smart Adaptive OS selects the appropriate scheduling algorithm based on workload analysis.", Theme.BODY, Theme.MUTED2);
        desc.setBorder(new EmptyBorder(0,0,12,0));
        card.add(desc);

        FlowchartDrawPanel draw = new FlowchartDrawPanel();
        draw.setAlignmentX(0);
        JScrollPane sp = UI.scroll(draw);
        sp.setPreferredSize(new Dimension(700, 500));
        sp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 500));
        sp.setAlignmentX(0);
        card.add(sp);
        inner.add(card);
        inner.add(Box.createVerticalStrut(14));

        // Algorithm selection rules table
        JPanel ruleCard = UI.card("Algorithm Selection Rules", "Decision Logic");
        ruleCard.setAlignmentX(0);
        String[] cols = {"Condition (Auto)", "Workload", "Selected Algorithm", "Reason"};
        String[][] rows = {
            {"Avg BT < 5",    "Short / Light",    "FCFS",        "Minimal overhead, no preemption needed"},
            {"5 ≤ Avg BT < 15","Medium / Mixed",  "Round Robin", "Fairness with moderate quantum (Q=Avg/2)"},
            {"Avg BT ≥ 15",   "Heavy / CPU-Bound","Round Robin", "Prevents starvation, large quantum"},
            {"Manual: SJF",   "Any",              "SJF",         "Shortest burst first — minimizes average WT"},
            {"Manual: Priority","Any",            "Priority",    "Lower number = higher priority, non-preemptive"},
        };
        javax.swing.table.DefaultTableModel m = new javax.swing.table.DefaultTableModel(cols,0){
            public boolean isCellEditable(int r,int c){return false;}
        };
        for (String[] row : rows) m.addRow(row);
        JTable t = UI.styledTable(cols); t.setModel(m);
        JScrollPane sp2 = UI.scroll(t); sp2.setPreferredSize(new Dimension(700,140));
        sp2.setMaximumSize(new Dimension(Integer.MAX_VALUE,140)); sp2.setAlignmentX(0);
        ruleCard.add(sp2);
        inner.add(ruleCard);

        add(UI.scroll(inner), BorderLayout.CENTER);
    }

    // Inner panel that draws the flowchart using Graphics2D
    static class FlowchartDrawPanel extends JPanel {
        FlowchartDrawPanel() {
            setBackground(Theme.SURFACE);
            setPreferredSize(new Dimension(680, 560));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(Theme.SURFACE);
            g2.fillRect(0,0,getWidth(),getHeight());

            int cx = getWidth()/2;

            // START
            drawRoundedBox(g2, cx-50, 20, 100, 34, Theme.ACCENT, "START", true);
            drawArrow(g2, cx, 54, cx, 80, Theme.MUTED2);

            // Receive Process List
            drawRect(g2, cx-130, 80, 260, 40, Theme.ACCENT2, "Receive Process List [PID, BT, AT, Priority]");
            drawArrow(g2, cx, 120, cx, 150, Theme.MUTED2);

            // Calculate Avg BT
            drawRect(g2, cx-130, 150, 260, 40, Theme.ACCENT2, "Calculate Avg BT = Σ(BT) / N, Detect Workload");
            drawArrow(g2, cx, 190, cx, 220, Theme.MUTED2);

            // Diamond: Manual Override?
            drawDiamond(g2, cx, 250, 140, 50, Theme.WARNING, "Manual Override?");
            // YES branch left
            drawArrow(g2, cx-70, 250, cx-200, 250, Theme.ACCENT);
            drawLabel(g2, cx-160, 244, "YES", Theme.ACCENT);
            // NO branch down
            drawArrow(g2, cx, 275, cx, 310, Theme.DANGER);
            drawLabel(g2, cx+6, 295, "NO", Theme.DANGER);

            // YES: Which Algorithm?
            drawDiamond(g2, cx-200, 330, 120, 46, Theme.WARNING, "Which\nAlgorithm?");
            // 4 algo boxes under YES branch
            int[] xOff = {-310,-230,-150,-70};
            String[] aLabels = {"FCFS","RR","SJF","PRI"};
            Color[] aColors = {Theme.ACCENT2, Theme.ACCENT3, Theme.ACCENT, Theme.PURPLE};
            for (int i=0;i<4;i++) {
                drawArrow(g2, cx-200, 353, cx+xOff[i]+30, 390, aColors[i]);
                drawSmallBox(g2, cx+xOff[i], 390, 60, 30, aColors[i], aLabels[i]);
            }

            // NO branch: Avg BT < 5?
            drawDiamond(g2, cx+80, 330, 130, 46, Theme.WARNING, "Avg BT < 5?");
            drawArrow(g2, cx+80, 353, cx+80, 390, Theme.MUTED2);
            // YES → FCFS
            drawArrow(g2, cx+14, 330, cx-14, 330, Theme.MUTED);
            // two sub-outcomes
            drawLabel(g2, cx+46, 388, "YES", Theme.ACCENT);
            drawSmallBox(g2, cx+50, 390, 80, 30, Theme.ACCENT2, "Select FCFS");
            drawArrow(g2, cx+80+65, 330, cx+80+80, 330, Theme.MUTED2);
            drawLabel(g2, cx+145, 324, "NO", Theme.DANGER);
            drawSmallBox(g2, cx+170, 316, 100, 30, Theme.ACCENT3, "Select Round Robin");

            // bottom: Execute Scheduler
            drawArrow(g2, cx, 430, cx, 460, Theme.MUTED2);
            drawRect(g2, cx-140, 460, 280, 38, Theme.ACCENT2, "Execute Scheduler → Calculate WT, TAT, RT, Util");
            drawArrow(g2, cx, 498, cx, 526, Theme.MUTED2);

            // Display Results
            drawRect(g2, cx-140, 526, 280, 36, Theme.ACCENT, "Display Gantt Chart, Results & Analysis");
        }

        private void drawRoundedBox(Graphics2D g2, int x, int y, int w, int h, Color c, String text, boolean fill) {
            if (fill) {
                g2.setColor(new Color(c.getRed(),c.getGreen(),c.getBlue(),60));
                g2.fillRoundRect(x,y,w,h,20,20);
            }
            g2.setColor(c); g2.setStroke(new BasicStroke(2));
            g2.drawRoundRect(x,y,w,h,20,20);
            g2.setFont(new Font("Segoe UI",Font.BOLD,11)); g2.setColor(c);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(text, x+(w-fm.stringWidth(text))/2, y+h/2+4);
        }

        private void drawRect(Graphics2D g2, int x, int y, int w, int h, Color c, String text) {
            g2.setColor(new Color(c.getRed(),c.getGreen(),c.getBlue(),30));
            g2.fillRoundRect(x,y,w,h,8,8);
            g2.setColor(c); g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(x,y,w,h,8,8);
            g2.setFont(new Font("Segoe UI",Font.PLAIN,10)); g2.setColor(c);
            FontMetrics fm = g2.getFontMetrics();
            // center text, support \n
            String[] parts = text.split("\n");
            for (int i=0;i<parts.length;i++)
                g2.drawString(parts[i], x+(w-fm.stringWidth(parts[i]))/2, y+h/2-(parts.length-1)*7+i*14);
        }

        private void drawDiamond(Graphics2D g2, int cx, int cy, int hw, int hh, Color c, String text) {
            int[] xs = {cx, cx+hw, cx, cx-hw};
            int[] ys = {cy-hh, cy, cy+hh, cy};
            g2.setColor(new Color(c.getRed(),c.getGreen(),c.getBlue(),30));
            g2.fillPolygon(xs,ys,4);
            g2.setColor(c); g2.setStroke(new BasicStroke(2));
            g2.drawPolygon(xs,ys,4);
            g2.setFont(new Font("Segoe UI",Font.BOLD,10));
            String[] parts = text.split("\n");
            FontMetrics fm = g2.getFontMetrics();
            for (int i=0;i<parts.length;i++)
                g2.drawString(parts[i], cx-fm.stringWidth(parts[i])/2, cy-(parts.length-1)*6+i*12);
        }

        private void drawSmallBox(Graphics2D g2, int x, int y, int w, int h, Color c, String text) {
            g2.setColor(new Color(c.getRed(),c.getGreen(),c.getBlue(),40));
            g2.fillRoundRect(x,y,w,h,6,6);
            g2.setColor(c); g2.setStroke(new BasicStroke(1));
            g2.drawRoundRect(x,y,w,h,6,6);
            g2.setFont(new Font("JetBrains Mono",Font.BOLD,10));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(text, x+(w-fm.stringWidth(text))/2, y+h/2+4);
        }

        private void drawArrow(Graphics2D g2, int x1, int y1, int x2, int y2, Color c) {
            g2.setColor(c); g2.setStroke(new BasicStroke(1.5f));
            g2.drawLine(x1,y1,x2,y2);
            double angle = Math.atan2(y2-y1,x2-x1);
            int aw=7;
            g2.drawLine(x2,y2,(int)(x2-aw*Math.cos(angle-0.4)),(int)(y2-aw*Math.sin(angle-0.4)));
            g2.drawLine(x2,y2,(int)(x2-aw*Math.cos(angle+0.4)),(int)(y2-aw*Math.sin(angle+0.4)));
        }

        private void drawLabel(Graphics2D g2, int x, int y, String text, Color c) {
            g2.setFont(new Font("Segoe UI",Font.BOLD,10)); g2.setColor(c);
            g2.drawString(text, x, y);
        }
    }
}
