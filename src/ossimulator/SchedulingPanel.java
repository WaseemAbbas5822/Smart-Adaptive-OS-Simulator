package ossimulator;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class SchedulingPanel extends JPanel {

    private final List<Process> processes = new ArrayList<>();
    private int pidCounter = 1;

    private JTextField pidField, atField, btField, prField;
    private JComboBox<String> typeCombo, algoCombo;
    private JTextField quantumField;
    private DefaultTableModel procModel;
    private JTable procTable;
    private JTextArea logArea;
    private JLabel decisionLabel;
    private GanttPanel ganttPanel;
    private DefaultTableModel resultModel;
    private JLabel lblUtil, lblThrough, lblAvgWT, lblAvgTAT, lblAvgRT;

    public SchedulingPanel() {
        setBackground(Theme.BG);
        setLayout(new BorderLayout(0,16));
        setBorder(new EmptyBorder(20,20,20,20));
        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBackground(Theme.BG);
        inner.add(buildInputCard());
        inner.add(Box.createVerticalStrut(14));
        inner.add(buildMetricRow());
        inner.add(Box.createVerticalStrut(14));
        inner.add(buildGanttCard());
        inner.add(Box.createVerticalStrut(14));
        inner.add(buildResultCard());
        inner.add(Box.createVerticalStrut(14));
        inner.add(buildLogCard());
        add(UI.scroll(inner), BorderLayout.CENTER);
    }

    private JPanel buildInputCard() {
        JPanel card = UI.card("Process Input", "Add Processes");
        card.setAlignmentX(0);

        // form row
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        form.setOpaque(false);
        form.add(labeledField("PID",       pidField   = UI.field("P1", 4)));
        form.add(labeledField("Arrival",   atField    = UI.field("0",  4)));
        form.add(labeledField("Burst",     btField    = UI.field("5",  4)));
        form.add(labeledField("Priority",  prField    = UI.field("1",  4)));
        typeCombo = UI.combo(new String[]{"CPU","IO","Mixed"});
        form.add(labeledField("Type", typeCombo));
        JButton addBtn = UI.primaryBtn("+ Add");
        JButton demoBtn = UI.secondaryBtn("Demo");
        JButton clearBtn = UI.dangerBtn("Clear All");
        form.add(addBtn); form.add(demoBtn); form.add(clearBtn);
        card.add(form);
        card.add(Box.createVerticalStrut(10));

        // process table
        procModel = new DefaultTableModel(new String[]{"PID","Arrival","Burst","Priority","Type","Status",""}, 0){
            public boolean isCellEditable(int r,int c){return false;}
        };
        procTable = UI.styledTable(new String[]{});
        procTable.setModel(procModel);
        JScrollPane sp = UI.scroll(procTable); sp.setPreferredSize(new Dimension(600,120));
        sp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        sp.setAlignmentX(0);
        card.add(sp);
        card.add(Box.createVerticalStrut(10));

        // algo row
        JPanel algoRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        algoRow.setOpaque(false);
        algoCombo = UI.combo(new String[]{"🧠 Auto-Select","FCFS","Round Robin","SJF","Priority"});
        algoRow.add(UI.label("Algorithm:", Theme.SMALL, Theme.MUTED));
        algoRow.add(algoCombo);
        algoRow.add(UI.label("Quantum:", Theme.SMALL, Theme.MUTED));
        quantumField = UI.field("3", 3);
        algoRow.add(quantumField);
        JButton runBtn = UI.primaryBtn("▶ Run Scheduler");
        algoRow.add(runBtn);
        card.add(algoRow);

        // decision box
        decisionLabel = UI.label("", Theme.BODY, Theme.ACCENT2);
        decisionLabel.setBorder(new EmptyBorder(8,0,0,0));
        decisionLabel.setAlignmentX(0);
        card.add(decisionLabel);

        addBtn.addActionListener(e -> addProcess());
        demoBtn.addActionListener(e -> loadDemo());
        clearBtn.addActionListener(e -> clearAll());
        runBtn.addActionListener(e -> runScheduler());
        return card;
    }

    private JPanel buildMetricRow() {
        JPanel row = new JPanel(new GridLayout(1,5,10,0));
        row.setBackground(Theme.BG); row.setAlignmentX(0);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        lblAvgWT   = new JLabel("-"); lblAvgTAT  = new JLabel("-");
        lblAvgRT   = new JLabel("-"); lblUtil    = new JLabel("-"); lblThrough = new JLabel("-");
        row.add(metricBox("Avg Waiting Time", lblAvgWT, Theme.ACCENT));
        row.add(metricBox("Avg Turnaround",   lblAvgTAT, Theme.ACCENT2));
        row.add(metricBox("Avg Response",     lblAvgRT, Theme.ACCENT3));
        row.add(metricBox("CPU Utilization",  lblUtil, Theme.ACCENT4));
        row.add(metricBox("Throughput",       lblThrough, Theme.PURPLE));
        return row;
    }

    private JPanel metricBox(String label, JLabel val, Color c) {
        JPanel p = new JPanel(); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Theme.SURFACE2);
        p.setBorder(BorderFactory.createCompoundBorder(new LineBorder(Theme.BORDER,1,true), new EmptyBorder(12,14,12,14)));
        JLabel lbl = new JLabel(label.toUpperCase()); lbl.setFont(new Font("Segoe UI",Font.BOLD,9)); lbl.setForeground(Theme.MUTED);
        val.setFont(new Font("JetBrains Mono",Font.BOLD,20)); val.setForeground(c);
        p.add(lbl); p.add(Box.createVerticalStrut(4)); p.add(val);
        return p;
    }

    private JPanel buildGanttCard() {
        JPanel card = UI.card("Gantt Chart", null); card.setAlignmentX(0);
        ganttPanel = new GanttPanel();
        JScrollPane sp = UI.scroll(ganttPanel); sp.setPreferredSize(new Dimension(600,80));
        sp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        sp.setAlignmentX(0);
        card.add(sp);
        return card;
    }

    private JPanel buildResultCard() {
        JPanel card = UI.card("Process Results", null); card.setAlignmentX(0);
        resultModel = new DefaultTableModel(new String[]{"PID","AT","BT","Priority","CT","TAT","WT","RT"}, 0){
            public boolean isCellEditable(int r,int c){return false;}
        };
        JTable t = UI.styledTable(new String[]{});
        t.setModel(resultModel);
        // color WT column
        t.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer(){
            public Component getTableCellRendererComponent(JTable tbl,Object v,boolean sel,boolean foc,int r,int c){
                super.getTableCellRendererComponent(tbl,v,sel,foc,r,c);
                setForeground(Theme.ACCENT); setBackground(sel?Theme.SURFACE3:Theme.SURFACE);
                return this;
            }
        });
        JScrollPane sp = UI.scroll(t); sp.setPreferredSize(new Dimension(600,120));
        sp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        sp.setAlignmentX(0);
        card.add(sp);
        return card;
    }

    private JPanel buildLogCard() {
        JPanel card = UI.card("Scheduler Log", null); card.setAlignmentX(0);
        logArea = UI.logArea();
        JScrollPane sp = UI.scroll(logArea); sp.setPreferredSize(new Dimension(600,100));
        sp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        sp.setAlignmentX(0);
        card.add(sp);
        return card;
    }

    private JPanel labeledField(String lbl, JComponent field) {
        JPanel p = new JPanel(); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS)); p.setOpaque(false);
        JLabel l = new JLabel(lbl.toUpperCase()); l.setFont(new Font("Segoe UI",Font.BOLD,9)); l.setForeground(Theme.MUTED);
        p.add(l); p.add(Box.createVerticalStrut(3)); p.add(field);
        return p;
    }

    private void addProcess() {
        String pid = pidField.getText().trim().isEmpty() ? "P"+pidCounter : pidField.getText().trim();
        int at = parseInt(atField.getText(), 0);
        int bt = parseInt(btField.getText(), 1);
        int pr = parseInt(prField.getText(), 1);
        String type = (String) typeCombo.getSelectedItem();
        for (Process p : processes) if (p.pid.equals(pid)){ JOptionPane.showMessageDialog(this,"PID already exists!"); return; }
        processes.add(new Process(pid, at, bt, pr, type));
        pidCounter++;
        pidField.setText("P"+pidCounter);
        renderProcessTable();
        UI.appendLog(logArea, "[OK] Process "+pid+" added (AT="+at+", BT="+bt+", Priority="+pr+", Type="+type+")");
    }

    private void renderProcessTable() {
        procModel.setRowCount(0);
        for (Process p : processes)
            procModel.addRow(new Object[]{p.pid, p.arrivalTime, p.burstTime, p.priority, p.type, "Ready", "✕"});
    }

    private void clearAll() {
        processes.clear(); pidCounter=1; procModel.setRowCount(0);
        ganttPanel.setGantt(Collections.emptyList());
        resultModel.setRowCount(0);
        lblAvgWT.setText("-"); lblAvgTAT.setText("-"); lblAvgRT.setText("-");
        lblUtil.setText("-"); lblThrough.setText("-");
        decisionLabel.setText("");
        UI.appendLog(logArea, "[WARN] All processes cleared.");
    }

    private void loadDemo() {
        processes.clear();
        processes.add(new Process("P1",0,8,2,"CPU"));
        processes.add(new Process("P2",1,4,1,"IO"));
        processes.add(new Process("P3",2,9,3,"CPU"));
        processes.add(new Process("P4",3,5,2,"Mixed"));
        processes.add(new Process("P5",4,2,1,"IO"));
        pidCounter=6; renderProcessTable();
        UI.appendLog(logArea, "[OK] Demo workload loaded (5 processes).");
    }

    private void runScheduler() {
        if (processes.isEmpty()){ JOptionPane.showMessageDialog(this,"Add at least one process!"); return; }
        String sel = (String) algoCombo.getSelectedItem();
        double avgBT = processes.stream().mapToInt(p->p.burstTime).average().orElse(0);
        int quantum = parseInt(quantumField.getText(), 3);
        String algo; String reason;
        if (sel.contains("Auto")) {
            if (avgBT < 5) { algo="FCFS"; reason="Auto: Avg BT="+String.format("%.1f",avgBT)+"ms < 5ms → FCFS (low overhead)."; }
            else { algo="Round Robin"; reason="Auto: Avg BT="+String.format("%.1f",avgBT)+"ms ≥ 5ms → Round Robin (Q="+quantum+"ms) for fairness."; }
        } else {
            algo = sel; reason = "Manual: "+algo+" selected by user.";
        }
        decisionLabel.setText("🧠 "+reason);
        UI.appendLog(logArea, "[OK] "+reason);

        ScheduleResult result;
        if ("FCFS".equals(algo)) result = Scheduler.fcfs(processes);
        else if ("Round Robin".equals(algo)) result = Scheduler.roundRobin(processes, quantum);
        else if ("SJF".equals(algo)) result = Scheduler.sjf(processes);
        else if ("Priority".equals(algo)) result = Scheduler.priority(processes);
        else result = Scheduler.fcfs(processes);

        displayResults(result);
    }

    private void displayResults(ScheduleResult r) {
        ganttPanel.setGantt(r.gantt);
        resultModel.setRowCount(0);
        for (Process p : r.results)
            resultModel.addRow(new Object[]{p.pid,p.arrivalTime,p.burstTime,p.priority,p.completionTime,p.turnaroundTime,p.waitingTime,p.responseTime});

        lblAvgWT.setText(String.format("%.2f",r.avgWT()));
        lblAvgTAT.setText(String.format("%.2f",r.avgTAT()));
        lblAvgRT.setText(String.format("%.2f",r.avgRT()));

        int totalTime = r.gantt.isEmpty() ? 1 : r.gantt.get(r.gantt.size()-1).end;
        int busyTime  = r.gantt.stream().filter(g->!g.pid.equals("IDLE")).mapToInt(g->g.end-g.start).sum();
        double util = (double)busyTime/totalTime*100;
        double tp   = (double)r.results.size()/totalTime;
        lblUtil.setText(String.format("%.1f%%",util));
        lblThrough.setText(String.format("%.2f",tp));

        UI.appendLog(logArea, "[OK] Schedule complete. AvgWT="+String.format("%.2f",r.avgWT())+" AvgTAT="+String.format("%.2f",r.avgTAT()));
    }

    private int parseInt(String s, int def){ try{ return Integer.parseInt(s.trim()); } catch(Exception e){ return def; } }

    public List<Process> getProcesses(){ return processes; }
}
