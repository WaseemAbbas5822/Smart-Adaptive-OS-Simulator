package ossimulator;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class WorkloadPanel extends JPanel {

    private static final List<Process> CPU_WORKLOAD = List.of(
        new Process("C1",0,20,2,"CPU"), new Process("C2",2,18,1,"CPU"),
        new Process("C3",4,22,3,"CPU"), new Process("C4",6,15,2,"CPU"),
        new Process("C5",8,25,1,"CPU")
    );
    private static final List<Process> IO_WORKLOAD = List.of(
        new Process("I1",0,2,2,"IO"), new Process("I2",1,3,1,"IO"),
        new Process("I3",2,1,3,"IO"), new Process("I4",3,4,2,"IO"),
        new Process("I5",4,2,1,"IO")
    );
    private static final List<Process> MIX_WORKLOAD = List.of(
        new Process("M1",0,12,2,"CPU"), new Process("M2",1,3,1,"IO"),
        new Process("M3",2,18,3,"CPU"), new Process("M4",3,4,2,"Mixed"),
        new Process("M5",4,8,1,"Mixed")
    );

    public WorkloadPanel() {
        setBackground(Theme.BG);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(20,20,20,20));

        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBackground(Theme.BG);

        // header card
        JPanel header = UI.card("Workload Analysis — All Algorithms", "Performance Comparison");
        header.setAlignmentX(0);
        JLabel desc = UI.label("Compares FCFS, Round Robin, SJF, and Priority on CPU-bound, I/O-bound, and Mixed workloads.", Theme.BODY, Theme.MUTED2);
        desc.setBorder(new EmptyBorder(0,0,10,0));
        header.add(desc);
        JButton runBtn = UI.primaryBtn("▶ Run Full Workload Analysis");
        header.add(runBtn);
        inner.add(header);
        inner.add(Box.createVerticalStrut(14));

        // Three workload sections
        JPanel cpuSection = buildWorkloadSection("CPU-Bound Workload", CPU_WORKLOAD, Theme.DANGER);
        JPanel ioSection  = buildWorkloadSection("I/O-Bound Workload",  IO_WORKLOAD,  Theme.ACCENT2);
        JPanel mixSection = buildWorkloadSection("Mixed Workload",       MIX_WORKLOAD, Theme.WARNING);
        inner.add(cpuSection); inner.add(Box.createVerticalStrut(14));
        inner.add(ioSection);  inner.add(Box.createVerticalStrut(14));
        inner.add(mixSection); inner.add(Box.createVerticalStrut(14));

        // Summary table
        JPanel summaryCard = UI.card("Summary: Best Algorithm per Workload", "Analysis");
        summaryCard.setAlignmentX(0);
        String[] cols = {"Workload","Best for Min WT","Best for Fairness","Auto Decision","Reason"};
        String[][] rows = {
            {"CPU-Bound",  "SJF",        "Round Robin","Round Robin (Q=large)","Avg BT=20ms ≥ 15 → RR prevents starvation"},
            {"I/O-Bound",  "FCFS",       "FCFS",       "FCFS",                 "Avg BT=2.4ms < 5 → minimal overhead"},
            {"Mixed",      "SJF",        "Round Robin","Round Robin (Q=9)",     "Avg BT=9ms → moderate quantum RR for fairness"},
        };
        DefaultTableModel m = new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        for (String[] r : rows) m.addRow(r);
        JTable t = UI.styledTable(cols); t.setModel(m);
        JScrollPane sp = UI.scroll(t); sp.setPreferredSize(new Dimension(700,100));
        sp.setMaximumSize(new Dimension(Integer.MAX_VALUE,100)); sp.setAlignmentX(0);
        summaryCard.add(sp);
        inner.add(summaryCard);

        add(UI.scroll(inner), BorderLayout.CENTER);

        runBtn.addActionListener(e -> {
            refreshSection(cpuSection, CPU_WORKLOAD);
            refreshSection(ioSection,  IO_WORKLOAD);
            refreshSection(mixSection, MIX_WORKLOAD);
        });

        // auto-run
        SwingUtilities.invokeLater(() -> runBtn.doClick());
    }

    private JPanel buildWorkloadSection(String title, List<Process> procs, Color color) {
        JPanel card = UI.card(title, "Workload");
        card.setAlignmentX(0);
        card.putClientProperty("procs", procs);
        card.putClientProperty("color", color);

        // metrics row
        JPanel metrics = new JPanel(new GridLayout(1,4,10,0));
        metrics.setOpaque(false); metrics.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        JLabel[] metLabels = new JLabel[4];
        String[] metNames  = {"FCFS Avg WT","RR Avg WT","SJF Avg WT","Priority Avg WT"};
        Color[]  metColors = {Theme.ACCENT2, Theme.ACCENT3, Theme.ACCENT, Theme.PURPLE};
        for (int i=0;i<4;i++) {
            metLabels[i] = new JLabel("-");
            metrics.add(metricBox(metNames[i], metLabels[i], metColors[i]));
        }
        card.add(metrics);
        card.putClientProperty("metLabels", metLabels);
        card.add(Box.createVerticalStrut(12));

        // results table
        String[] cols = {"Algorithm","Avg WT","Avg TAT","Avg RT","CPU Util %","Throughput"};
        DefaultTableModel tm = new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        JTable t = UI.styledTable(cols); t.setModel(tm);
        JScrollPane sp = UI.scroll(t); sp.setPreferredSize(new Dimension(700,110));
        sp.setMaximumSize(new Dimension(Integer.MAX_VALUE,110)); sp.setAlignmentX(0);
        card.add(sp);
        card.putClientProperty("tableModel", tm);

        return card;
    }

    @SuppressWarnings("unchecked")
    private void refreshSection(JPanel card, List<Process> procs) {
        JLabel[] metLabels = (JLabel[]) card.getClientProperty("metLabels");
        DefaultTableModel tm = (DefaultTableModel) card.getClientProperty("tableModel");
        tm.setRowCount(0);

        ScheduleResult[] results = {
            Scheduler.fcfs(procs),
            Scheduler.roundRobin(procs, Math.max(2, (int)(procs.stream().mapToInt(p->p.burstTime).average().orElse(4)/2))),
            Scheduler.sjf(procs),
            Scheduler.priority(procs)
        };
        String[] names = {"FCFS","Round Robin","SJF","Priority"};

        for (int i=0;i<4;i++) {
            ScheduleResult r = results[i];
            int totalTime = r.gantt.isEmpty()?1:r.gantt.get(r.gantt.size()-1).end;
            int busy = r.gantt.stream().filter(g->!g.pid.equals("IDLE")).mapToInt(g->g.end-g.start).sum();
            double util = (double)busy/totalTime*100;
            double tp   = (double)r.results.size()/totalTime;
            tm.addRow(new Object[]{
                names[i],
                String.format("%.2f",r.avgWT()),
                String.format("%.2f",r.avgTAT()),
                String.format("%.2f",r.avgRT()),
                String.format("%.1f%%",util),
                String.format("%.3f",tp)
            });
            if (i < metLabels.length) metLabels[i].setText(String.format("%.2f",r.avgWT()));
        }
    }

    private JPanel metricBox(String label, JLabel val, Color c) {
        JPanel p = new JPanel(); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Theme.SURFACE2);
        p.setBorder(BorderFactory.createCompoundBorder(new LineBorder(Theme.BORDER,1,true), new EmptyBorder(10,12,10,12)));
        JLabel lbl = new JLabel(label.toUpperCase()); lbl.setFont(new Font("Segoe UI",Font.BOLD,8)); lbl.setForeground(Theme.MUTED);
        val.setFont(new Font("JetBrains Mono",Font.BOLD,18)); val.setForeground(c);
        p.add(lbl); p.add(Box.createVerticalStrut(3)); p.add(val);
        return p;
    }
}
