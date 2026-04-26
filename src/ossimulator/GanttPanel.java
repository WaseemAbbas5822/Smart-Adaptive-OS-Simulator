package ossimulator;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class GanttPanel extends JPanel {
    private List<ScheduleResult.GanttSeg> gantt;
    private static final Color[] COLORS = {
        new Color(0x4ade80,true), new Color(0x38bdf8,true),
        new Color(0xf472b6,true), new Color(0xfb923c,true),
        new Color(0xa78bfa,true), new Color(0xfbbf24,true),
        new Color(0x34d399,true), new Color(0x60a5fa,true)
    };
    private static final Color[] BORDER_COLORS = {
        new Color(0x4ade80), new Color(0x38bdf8),
        new Color(0xf472b6), new Color(0xfb923c),
        new Color(0xa78bfa), new Color(0xfbbf24),
        new Color(0x34d399), new Color(0x60a5fa)
    };

    public GanttPanel() {
        setBackground(Theme.SURFACE);
        setPreferredSize(new Dimension(600, 70));
    }

    public void setGantt(List<ScheduleResult.GanttSeg> gantt) {
        this.gantt = gantt;
        int totalTime = gantt.isEmpty() ? 1 : gantt.get(gantt.size()-1).end;
        setPreferredSize(new Dimension(Math.max(600, totalTime * 18), 70));
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (gantt == null || gantt.isEmpty()) return;
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int totalTime = gantt.get(gantt.size()-1).end;
        int w = getWidth() - 4; int h = 40; int y = 10;
        java.util.Map<String,Integer> pidIndex = new java.util.HashMap<>();
        int ci = 0;
        for (ScheduleResult.GanttSeg seg : gantt) {
            if (!seg.pid.equals("IDLE") && !pidIndex.containsKey(seg.pid))
                pidIndex.put(seg.pid, ci++);
        }
        for (ScheduleResult.GanttSeg seg : gantt) {
            int x1 = (int)((double)seg.start / totalTime * w) + 2;
            int x2 = (int)((double)seg.end   / totalTime * w) + 2;
            int bw  = Math.max(1, x2 - x1);
            if (seg.pid.equals("IDLE")) {
                g2.setColor(new Color(0x2a2f40));
                g2.fillRoundRect(x1, y, bw, h, 4, 4);
                g2.setColor(Theme.BORDER);
                g2.drawRoundRect(x1, y, bw, h, 4, 4);
                if (bw > 20) {
                    g2.setColor(Theme.MUTED);
                    g2.setFont(Theme.MONO_SM);
                    g2.drawString("idle", x1 + 4, y + h/2 + 4);
                }
            } else {
                int idx = pidIndex.getOrDefault(seg.pid, 0) % COLORS.length;
                Color base = COLORS[idx];
                Color border = BORDER_COLORS[idx];
                g2.setColor(new Color(base.getRed(), base.getGreen(), base.getBlue(), 60));
                g2.fillRoundRect(x1, y, bw, h, 4, 4);
                g2.setColor(border);
                g2.drawRoundRect(x1, y, bw, h, 4, 4);
                if (bw > 14) {
                    g2.setColor(border);
                    g2.setFont(Theme.MONO_SM);
                    FontMetrics fm = g2.getFontMetrics();
                    String label = seg.pid;
                    int lw = fm.stringWidth(label);
                    if (lw < bw - 4)
                        g2.drawString(label, x1 + (bw - lw)/2, y + h/2 + 4);
                }
            }
            // tick labels
            g2.setColor(Theme.MUTED);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 9));
            g2.drawString(String.valueOf(seg.start), x1, y + h + 13);
        }
        // last tick
        ScheduleResult.GanttSeg last = gantt.get(gantt.size()-1);
        int xEnd = (int)((double)last.end / totalTime * w) + 2;
        g2.setColor(Theme.MUTED);
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 9));
        g2.drawString(String.valueOf(last.end), xEnd, y + h + 13);
    }
}
