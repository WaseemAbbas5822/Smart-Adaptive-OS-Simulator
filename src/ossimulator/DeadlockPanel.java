package ossimulator;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;

public class DeadlockPanel extends JPanel {

    private JLabel statusLabel;
    private DefaultTableModel tableModel;
    private JPanel graphPanel;
    private JTextArea logArea;
    private String state = "idle";

    public DeadlockPanel() {
        setBackground(Theme.BG);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(20,20,20,20));

        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBackground(Theme.BG);

        // control
        JPanel ctrl = UI.card("Deadlock Detection & Resolution", "Circular Wait");
        ctrl.setAlignmentX(0);
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT,10,4)); btns.setOpaque(false);
        JButton simBtn = UI.dangerBtn("🔴 Simulate Deadlock");
        JButton resBtn = UI.primaryBtn("✓ Resolve (Preemption)");
        JButton rstBtn = UI.secondaryBtn("Reset");
        btns.add(simBtn); btns.add(resBtn); btns.add(rstBtn);
        ctrl.add(btns);
        ctrl.add(Box.createVerticalStrut(10));
        statusLabel = UI.label("Press 'Simulate Deadlock' to watch processes enter circular wait.", Theme.BODY, Theme.MUTED2);
        statusLabel.setBorder(new EmptyBorder(4,0,4,0));
        ctrl.add(statusLabel);
        inner.add(ctrl);
        inner.add(Box.createVerticalStrut(14));

        // graph panel
        graphPanel = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawGraph((Graphics2D)g);
            }
        };
        graphPanel.setBackground(Theme.SURFACE);
        graphPanel.setPreferredSize(new Dimension(600,200));
        graphPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE,200));
        JPanel graphCard = UI.card("Resource Allocation Graph", null); graphCard.setAlignmentX(0);
        graphPanel.setAlignmentX(0);
        graphCard.add(graphPanel);
        inner.add(graphCard);
        inner.add(Box.createVerticalStrut(14));

        // table
        JPanel tableCard = UI.card("Process-Resource State", null); tableCard.setAlignmentX(0);
        tableModel = new DefaultTableModel(new String[]{"Process","Holds","Requests","Status"},0){
            public boolean isCellEditable(int r,int c){return false;}
        };
        tableModel.addRow(new Object[]{"—","—","—","No deadlock simulated yet"});
        JTable t = UI.styledTable(new String[]{});
        t.setModel(tableModel);
        JScrollPane sp = UI.scroll(t); sp.setPreferredSize(new Dimension(600,120));
        sp.setMaximumSize(new Dimension(Integer.MAX_VALUE,120)); sp.setAlignmentX(0);
        tableCard.add(sp);
        inner.add(tableCard);
        inner.add(Box.createVerticalStrut(14));

        // theory
        JPanel theory = UI.card("Coffman Conditions (All 4 must hold for Deadlock)", "Theory");
        theory.setAlignmentX(0);
        String[][] conds = {
            {"1. Mutual Exclusion","Only one process can use a resource at a time."},
            {"2. Hold and Wait",   "A process holds at least one resource and waits for more."},
            {"3. No Preemption",   "Resources cannot be forcibly taken away."},
            {"4. Circular Wait",   "P1→R2→P2→R3→P3→R1→P1 (cycle of dependencies)."}
        };
        for (String[] row : conds) {
            JPanel r = new JPanel(new BorderLayout(10,0)); r.setOpaque(false); r.setAlignmentX(0);
            JLabel k = UI.label(row[0]+":", Theme.BODY_B, Theme.ACCENT2);
            JLabel v = UI.label(row[1], Theme.BODY, Theme.MUTED2);
            r.add(k,BorderLayout.WEST); r.add(v,BorderLayout.CENTER);
            r.setBorder(new EmptyBorder(4,0,4,0));
            theory.add(r);
        }
        inner.add(theory);
        inner.add(Box.createVerticalStrut(14));

        // log
        JPanel logCard = UI.card("Deadlock Log", null); logCard.setAlignmentX(0);
        logArea = UI.logArea();
        JScrollPane lsp = UI.scroll(logArea); lsp.setPreferredSize(new Dimension(600,80));
        lsp.setMaximumSize(new Dimension(Integer.MAX_VALUE,80)); lsp.setAlignmentX(0);
        logCard.add(lsp);
        inner.add(logCard);

        add(UI.scroll(inner), BorderLayout.CENTER);

        simBtn.addActionListener(e -> simulateDeadlock());
        resBtn.addActionListener(e -> resolveDeadlock());
        rstBtn.addActionListener(e -> resetDeadlock());
    }

    private void simulateDeadlock() {
        state = "deadlocked";
        statusLabel.setText("🔴 DEADLOCK DETECTED! Circular wait: P1→R2→P2→R3→P3→R1→P1. All processes blocked.");
        statusLabel.setForeground(Theme.DANGER);
        tableModel.setRowCount(0);
        tableModel.addRow(new Object[]{"P1","R1","R2","DEADLOCKED"});
        tableModel.addRow(new Object[]{"P2","R2","R3","DEADLOCKED"});
        tableModel.addRow(new Object[]{"P3","R3","R1","DEADLOCKED"});
        graphPanel.repaint();
        UI.appendLog(logArea,"[ERR] DEADLOCK DETECTED: P1→R2→P2→R3→P3→R1→P1");
        UI.appendLog(logArea,"[WARN] All 4 Coffman conditions satisfied. System frozen.");
    }

    private void resolveDeadlock() {
        if (!"deadlocked".equals(state)){ UI.appendLog(logArea,"[WARN] No deadlock to resolve. Simulate first."); return; }
        state = "resolved";
        statusLabel.setText("✓ DEADLOCK RESOLVED — OS preempted R3 from P3 (rollback). P1 and P2 can now proceed.");
        statusLabel.setForeground(Theme.ACCENT);
        tableModel.setRowCount(0);
        tableModel.addRow(new Object[]{"P1","R1","R2","Resumed"});
        tableModel.addRow(new Object[]{"P2","R2","R3","Resumed"});
        tableModel.addRow(new Object[]{"P3","—","R1","Rolled Back"});
        graphPanel.repaint();
        UI.appendLog(logArea,"[OK] RESOLUTION: Preempted R3 from P3 (victim = minimum cost)");
        UI.appendLog(logArea,"[OK] P3 rolled back. P1 and P2 resumed execution.");
    }

    private void resetDeadlock() {
        state = "idle";
        statusLabel.setText("Press 'Simulate Deadlock' to watch processes enter circular wait.");
        statusLabel.setForeground(Theme.MUTED2);
        tableModel.setRowCount(0);
        tableModel.addRow(new Object[]{"—","—","—","No deadlock simulated yet"});
        graphPanel.repaint();
        UI.appendLog(logArea,"[INFO] Reset. Ready for new simulation.");
    }

    private void drawGraph(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Theme.SURFACE);
        g2.fillRect(0, 0, graphPanel.getWidth(), graphPanel.getHeight());

        if ("idle".equals(state)) {
            g2.setColor(Theme.MUTED);
            g2.setFont(Theme.BODY);
            g2.drawString("Click 'Simulate Deadlock' to see the graph", 80, 100);
            return;
        }

        // positions
        int[][] pPos = {{80,90},{graphPanel.getWidth()/2,90},{graphPanel.getWidth()-100,90}};
        int[][] rPos = {{80,160},{graphPanel.getWidth()/2,160},{graphPanel.getWidth()-100,160}};
        Color[] pColors = {Theme.DANGER, Theme.DANGER, "resolved".equals(state)?Theme.ACCENT:Theme.DANGER};
        Color rColor = Theme.WARNING;

        // draw arrows
        g2.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        // P1 holds R1 (blue), P1 wants R2 (red)
        drawArrow(g2, pPos[0][0], pPos[0][1]+20, rPos[0][0], rPos[0][1]-20, Theme.ACCENT2);   // holds
        drawArrow(g2, rPos[1][0], rPos[1][1]-20, pPos[0][0]+20, pPos[0][1]+10, Theme.DANGER);  // wants
        // P2 holds R2, wants R3
        drawArrow(g2, pPos[1][0], pPos[1][1]+20, rPos[1][0], rPos[1][1]-20, Theme.ACCENT2);
        drawArrow(g2, rPos[2][0], rPos[2][1]-20, pPos[1][0]+20, pPos[1][1]+10, Theme.DANGER);
        // P3 holds R3 (or released), wants R1
        if (!"resolved".equals(state))
            drawArrow(g2, pPos[2][0], pPos[2][1]+20, rPos[2][0], rPos[2][1]-20, Theme.ACCENT2);
        drawArrow(g2, rPos[0][0], rPos[0][1]-20, pPos[2][0]-20, pPos[2][1]+10, Theme.DANGER);

        // draw processes (circles)
        String[] pLabels = {"P1","P2","P3"};
        for (int i=0;i<3;i++) {
            g2.setColor(new Color(pColors[i].getRed(),pColors[i].getGreen(),pColors[i].getBlue(),40));
            g2.fillOval(pPos[i][0]-28,pPos[i][1]-28,56,56);
            g2.setColor(pColors[i]);
            g2.setStroke(new BasicStroke(2)); g2.drawOval(pPos[i][0]-28,pPos[i][1]-28,56,56);
            g2.setFont(Theme.MONO_B); g2.drawString(pLabels[i],pPos[i][0]-10,pPos[i][1]+5);
        }

        // draw resources (squares)
        String[] rLabels = {"R1","R2","R3"};
        for (int i=0;i<3;i++) {
            g2.setColor(new Color(rColor.getRed(),rColor.getGreen(),rColor.getBlue(),40));
            g2.fillRoundRect(rPos[i][0]-28,rPos[i][1]-22,56,44,8,8);
            g2.setColor(rColor);
            g2.setStroke(new BasicStroke(2)); g2.drawRoundRect(rPos[i][0]-28,rPos[i][1]-22,56,44,8,8);
            g2.setFont(Theme.MONO_B); g2.drawString(rLabels[i],rPos[i][0]-10,rPos[i][1]+5);
        }

        // legend
        g2.setFont(new Font("Segoe UI",Font.PLAIN,10)); g2.setColor(Theme.MUTED);
        g2.drawString("Circles = Processes   |   Squares = Resources   |   → holds   |   → wants", 20, graphPanel.getHeight()-10);
    }

    private void drawArrow(Graphics2D g2, int x1, int y1, int x2, int y2, Color c) {
        g2.setColor(c);
        g2.drawLine(x1,y1,x2,y2);
        double angle = Math.atan2(y2-y1,x2-x1);
        int aw=8;
        int ax1=(int)(x2-aw*Math.cos(angle-0.4)), ay1=(int)(y2-aw*Math.sin(angle-0.4));
        int ax2=(int)(x2-aw*Math.cos(angle+0.4)), ay2=(int)(y2-aw*Math.sin(angle+0.4));
        g2.drawLine(x2,y2,ax1,ay1); g2.drawLine(x2,y2,ax2,ay2);
    }
}
