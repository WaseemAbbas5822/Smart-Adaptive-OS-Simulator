package ossimulator;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;

public class MemAnalysisPanel extends JPanel {

    private JTextField pageStrField, frameField;
    private JLabel lblFifoFaults, lblFifoHits, lblLruFaults, lblLruHits, lblOptFaults, lblOptHits;
    private DefaultTableModel compareModel;
    private JLabel findingsLabel;
    private BarChartPanel barChart;

    public MemAnalysisPanel() {
        setBackground(Theme.BG);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(20,20,20,20));

        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBackground(Theme.BG);

        JPanel ctrl = UI.card("Page Replacement Algorithm Comparison", "Memory Performance");
        ctrl.setAlignmentX(0);
        JLabel desc = UI.label("Side-by-side comparison of FIFO, LRU, and Optimal on the same reference string and frame count.", Theme.BODY, Theme.MUTED2);
        desc.setBorder(new EmptyBorder(0,0,10,0)); ctrl.add(desc);
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT,10,4)); form.setOpaque(false);
        pageStrField = UI.field("7,0,1,2,0,3,0,4,2,3,0,3,2,1,2",24);
        frameField   = UI.field("3",3);
        form.add(labeledField("Page Reference String", pageStrField));
        form.add(labeledField("Frames", frameField));
        JButton runBtn = UI.primaryBtn("▶ Compare All");
        form.add(runBtn);
        ctrl.add(form);
        inner.add(ctrl);
        inner.add(Box.createVerticalStrut(14));

        // 3 metric cards
        JPanel metRow = new JPanel(new GridLayout(1,3,14,0));
        metRow.setBackground(Theme.BG); metRow.setAlignmentX(0);
        metRow.setMaximumSize(new Dimension(Integer.MAX_VALUE,100));
        lblFifoFaults=new JLabel("-"); lblFifoHits=new JLabel("-");
        lblLruFaults =new JLabel("-"); lblLruHits =new JLabel("-");
        lblOptFaults =new JLabel("-"); lblOptHits =new JLabel("-");
        metRow.add(algoMetric("FIFO", lblFifoFaults, lblFifoHits, Theme.ACCENT2));
        metRow.add(algoMetric("LRU",  lblLruFaults,  lblLruHits,  Theme.PURPLE));
        metRow.add(algoMetric("OPTIMAL", lblOptFaults, lblOptHits, Theme.ACCENT));
        inner.add(metRow);
        inner.add(Box.createVerticalStrut(14));

        // bar chart
        JPanel chartCard = UI.card("Page Faults Comparison Chart", "Visual Analysis"); chartCard.setAlignmentX(0);
        barChart = new BarChartPanel(); barChart.setPreferredSize(new Dimension(700,220)); barChart.setMaximumSize(new Dimension(Integer.MAX_VALUE,220)); barChart.setAlignmentX(0);
        chartCard.add(barChart); inner.add(chartCard); inner.add(Box.createVerticalStrut(14));

        // compare table
        JPanel tblCard = UI.card("Frame-by-Frame Comparison Table", "Step Trace"); tblCard.setAlignmentX(0);
        compareModel = new DefaultTableModel(new String[]{"Step","Page","FIFO Memory","LRU Memory","Opt Memory","FIFO","LRU","Opt"},0){
            public boolean isCellEditable(int r,int c){return false;}
        };
        JTable t = UI.styledTable(new String[]{}); t.setModel(compareModel);
        JScrollPane sp = UI.scroll(t); sp.setPreferredSize(new Dimension(700,200));
        sp.setMaximumSize(new Dimension(Integer.MAX_VALUE,200)); sp.setAlignmentX(0);
        tblCard.add(sp); inner.add(tblCard); inner.add(Box.createVerticalStrut(14));

        // findings
        JPanel findCard = UI.card("Analysis & Findings", "Insights"); findCard.setAlignmentX(0);
        findingsLabel = new JLabel("<html>Run the comparison to see findings.</html>");
        findingsLabel.setFont(Theme.BODY); findingsLabel.setForeground(Theme.MUTED2);
        findCard.add(findingsLabel); inner.add(findCard);

        add(UI.scroll(inner), BorderLayout.CENTER);
        runBtn.addActionListener(e -> runComparison());
        SwingUtilities.invokeLater(this::runComparison);
    }

    private void runComparison() {
        int[] pages = parsePages(pageStrField.getText());
        int frames  = parseInt(frameField.getText(), 3);
        if (pages.length == 0) return;

        PageReplacement.Result fifo = PageReplacement.run(pages, frames, "FIFO");
        PageReplacement.Result lru  = PageReplacement.run(pages, frames, "LRU");
        PageReplacement.Result opt  = PageReplacement.run(pages, frames, "Optimal");

        lblFifoFaults.setText(String.valueOf(fifo.faults));
        lblFifoHits.setText(String.format("%.1f%%", fifo.hitRate()));
        lblLruFaults.setText(String.valueOf(lru.faults));
        lblLruHits.setText(String.format("%.1f%%",  lru.hitRate()));
        lblOptFaults.setText(String.valueOf(opt.faults));
        lblOptHits.setText(String.format("%.1f%%",  opt.hitRate()));

        // bar chart: one group per algo
        barChart.setData(
            new String[]{"FIFO","LRU","Optimal"},
            new double[][]{{fifo.faults},{lru.faults},{opt.faults}},
            new String[]{"Page Faults"},
            new Color[]{Theme.ACCENT3},
            "Page Faults"
        );

        // compare table
        compareModel.setRowCount(0);
        for (int i=0;i<pages.length;i++) {
            String fifoMem = memStr(fifo.trace.get(i).memory, frames);
            String lruMem  = memStr(lru.trace.get(i).memory,  frames);
            String optMem  = memStr(opt.trace.get(i).memory,  frames);
            compareModel.addRow(new Object[]{
                i+1, pages[i], fifoMem, lruMem, optMem,
                fifo.trace.get(i).fault?"FAULT":"HIT",
                lru.trace.get(i).fault?"FAULT":"HIT",
                opt.trace.get(i).fault?"FAULT":"HIT"
            });
        }

        // findings
        String best = opt.faults <= lru.faults ? "Optimal" : "LRU";
        String html = "<html>" +
            "<b style='color:#4ade80'>Optimal</b> has fewest faults ("+opt.faults+") — theoretical lower bound.<br>" +
            "<b style='color:#a78bfa'>LRU</b> has "+lru.faults+" faults — best practical algorithm.<br>" +
            "<b style='color:#38bdf8'>FIFO</b> has "+fifo.faults+" faults — simplest but susceptible to Belady's Anomaly.<br>" +
            "LRU approximates Optimal closely. FIFO overhead: "+(fifo.faults-opt.faults)+" extra faults.</html>";
        findingsLabel.setText(html);
    }

    private String memStr(int[] mem, int frames) {
        StringBuilder sb = new StringBuilder("[");
        for (int i=0;i<frames;i++) { if(i>0) sb.append(","); sb.append(mem[i]>=0?mem[i]:"-"); }
        sb.append("]"); return sb.toString();
    }

    private JPanel algoMetric(String name, JLabel faults, JLabel hits, Color c) {
        JPanel p = new JPanel(); p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));
        p.setBackground(Theme.SURFACE);
        p.setBorder(BorderFactory.createCompoundBorder(new LineBorder(Theme.BORDER,1,true), new EmptyBorder(14,16,14,16)));
        JLabel nl = new JLabel(name); nl.setFont(new Font("JetBrains Mono",Font.BOLD,13)); nl.setForeground(c);
        faults.setFont(new Font("JetBrains Mono",Font.BOLD,30)); faults.setForeground(Theme.DANGER);
        JLabel fl = new JLabel("Page Faults"); fl.setFont(new Font("Segoe UI",Font.PLAIN,10)); fl.setForeground(Theme.MUTED);
        hits.setFont(new Font("JetBrains Mono",Font.BOLD,16)); hits.setForeground(Theme.ACCENT);
        JLabel hl = new JLabel("Hit Rate"); hl.setFont(new Font("Segoe UI",Font.PLAIN,10)); hl.setForeground(Theme.MUTED);
        p.add(nl); p.add(Box.createVerticalStrut(8));
        p.add(faults); p.add(fl); p.add(Box.createVerticalStrut(6));
        p.add(hits); p.add(hl);
        return p;
    }

    private JPanel labeledField(String lbl, JComponent field) {
        JPanel p = new JPanel(); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS)); p.setOpaque(false);
        JLabel l = new JLabel(lbl.toUpperCase()); l.setFont(new Font("Segoe UI",Font.BOLD,9)); l.setForeground(Theme.MUTED);
        p.add(l); p.add(Box.createVerticalStrut(3)); p.add(field); return p;
    }

    private int[] parsePages(String s) {
        java.util.List<Integer> list = new java.util.ArrayList<>();
        for (String p : s.split(",")) { try{list.add(Integer.parseInt(p.trim()));}catch(Exception ignored){} }
        return list.stream().mapToInt(i->i).toArray();
    }
    private int parseInt(String s,int def){ try{return Integer.parseInt(s.trim());}catch(Exception e){return def;} }
}
