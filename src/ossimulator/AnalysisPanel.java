package ossimulator;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;

public class AnalysisPanel extends JPanel {

    private DefaultTableModel resultModel;
    private JLabel lblFcfsWT, lblRrWT, lblSjfWT, lblPriWT;
    private JLabel lblFcfsTAT, lblRrTAT, lblSjfTAT, lblPriTAT;
    private JLabel statusLabel;
    private BarChartPanel wtChart, tatChart, rtChart;

    public AnalysisPanel() {
        setBackground(Theme.BG);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(20,20,20,20));

        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBackground(Theme.BG);

        JPanel header = UI.card("Scheduling Algorithm Comparison", "Analysis");
        header.setAlignmentX(0);
        statusLabel = UI.label("Run the CPU Scheduler first, then visit this tab to see the comparison.", Theme.BODY, Theme.MUTED2);
        statusLabel.setBorder(new EmptyBorder(0,0,10,0));
        header.add(statusLabel);
        inner.add(header);
        inner.add(Box.createVerticalStrut(14));

        // Metric grid
        JPanel metGrid = new JPanel(new GridLayout(2,4,10,10));
        metGrid.setBackground(Theme.BG); metGrid.setAlignmentX(0);
        metGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
        lblFcfsWT = new JLabel("-"); lblRrWT = new JLabel("-");
        lblSjfWT  = new JLabel("-"); lblPriWT = new JLabel("-");
        lblFcfsTAT= new JLabel("-"); lblRrTAT = new JLabel("-");
        lblSjfTAT = new JLabel("-"); lblPriTAT= new JLabel("-");
        metGrid.add(metBox("FCFS Avg WT",     lblFcfsWT,  Theme.ACCENT2));
        metGrid.add(metBox("RR Avg WT",       lblRrWT,    Theme.ACCENT3));
        metGrid.add(metBox("SJF Avg WT",      lblSjfWT,   Theme.ACCENT));
        metGrid.add(metBox("Priority Avg WT", lblPriWT,   Theme.PURPLE));
        metGrid.add(metBox("FCFS Avg TAT",    lblFcfsTAT, Theme.ACCENT2));
        metGrid.add(metBox("RR Avg TAT",      lblRrTAT,   Theme.ACCENT3));
        metGrid.add(metBox("SJF Avg TAT",     lblSjfTAT,  Theme.ACCENT));
        metGrid.add(metBox("Priority Avg TAT",lblPriTAT,  Theme.PURPLE));
        inner.add(metGrid);
        inner.add(Box.createVerticalStrut(14));

        // Results table
        JPanel tblCard = UI.card("Per-Algorithm Results", null); tblCard.setAlignmentX(0);
        String[] cols = {"Algorithm","Avg WT","Avg TAT","Avg RT","CPU Util","Throughput"};
        resultModel = new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        JTable t = UI.styledTable(cols); t.setModel(resultModel);
        JScrollPane sp = UI.scroll(t); sp.setPreferredSize(new Dimension(700,120));
        sp.setMaximumSize(new Dimension(Integer.MAX_VALUE,120)); sp.setAlignmentX(0);
        tblCard.add(sp);
        inner.add(tblCard);
        inner.add(Box.createVerticalStrut(14));

        // Charts
        JPanel wtCard = UI.card("Waiting Time Comparison", "Bar Chart"); wtCard.setAlignmentX(0);
        wtChart = new BarChartPanel(); wtChart.setPreferredSize(new Dimension(700,180)); wtChart.setMaximumSize(new Dimension(Integer.MAX_VALUE,180)); wtChart.setAlignmentX(0);
        wtCard.add(wtChart); inner.add(wtCard); inner.add(Box.createVerticalStrut(14));

        JPanel tatCard = UI.card("Turnaround Time Comparison", "Bar Chart"); tatCard.setAlignmentX(0);
        tatChart = new BarChartPanel(); tatChart.setPreferredSize(new Dimension(700,180)); tatChart.setMaximumSize(new Dimension(Integer.MAX_VALUE,180)); tatChart.setAlignmentX(0);
        tatCard.add(tatChart); inner.add(tatCard); inner.add(Box.createVerticalStrut(14));

        JPanel rtCard = UI.card("Response Time Comparison", "Bar Chart"); rtCard.setAlignmentX(0);
        rtChart = new BarChartPanel(); rtChart.setPreferredSize(new Dimension(700,180)); rtChart.setMaximumSize(new Dimension(Integer.MAX_VALUE,180)); rtChart.setAlignmentX(0);
        rtCard.add(rtChart); inner.add(rtCard);

        add(UI.scroll(inner), BorderLayout.CENTER);
    }

    public void refresh(List<Process> processes) {
        if (processes.isEmpty()) { statusLabel.setText("No processes found. Add processes in the CPU Scheduling tab first."); return; }
        statusLabel.setText("Comparing all 4 algorithms on "+processes.size()+" processes.");

        int quantum = Math.max(2, (int)(processes.stream().mapToInt(p->p.burstTime).average().orElse(4)/2));
        ScheduleResult fcfs = Scheduler.fcfs(processes);
        ScheduleResult rr   = Scheduler.roundRobin(processes, quantum);
        ScheduleResult sjf  = Scheduler.sjf(processes);
        ScheduleResult pri  = Scheduler.priority(processes);

        lblFcfsWT.setText(f2(fcfs.avgWT())); lblRrWT.setText(f2(rr.avgWT()));
        lblSjfWT.setText(f2(sjf.avgWT()));   lblPriWT.setText(f2(pri.avgWT()));
        lblFcfsTAT.setText(f2(fcfs.avgTAT())); lblRrTAT.setText(f2(rr.avgTAT()));
        lblSjfTAT.setText(f2(sjf.avgTAT())); lblPriTAT.setText(f2(pri.avgTAT()));

        ScheduleResult[] all = {fcfs, rr, sjf, pri};
        String[] names = {"FCFS","Round Robin","SJF","Priority"};
        resultModel.setRowCount(0);
        for (int i=0;i<4;i++) {
            ScheduleResult r = all[i];
            int tot = r.gantt.isEmpty()?1:r.gantt.get(r.gantt.size()-1).end;
            int busy= r.gantt.stream().filter(g->!g.pid.equals("IDLE")).mapToInt(g->g.end-g.start).sum();
            resultModel.addRow(new Object[]{names[i], f2(r.avgWT()), f2(r.avgTAT()), f2(r.avgRT()),
                String.format("%.1f%%",(double)busy/tot*100), String.format("%.3f",(double)r.results.size()/tot)});
        }

        // build chart data
        List<String> pids = new ArrayList<>(); for(Process p:fcfs.results) pids.add(p.pid);
        double[][] wtData = new double[4][pids.size()];
        double[][] tatData= new double[4][pids.size()];
        double[][] rtData = new double[4][pids.size()];
        for (int ai=0;ai<4;ai++) {
            for (int pi=0;pi<pids.size();pi++) {
                final String pid = pids.get(pi);
                Process found = all[ai].results.stream().filter(p->p.pid.equals(pid)).findFirst().orElse(null);
                wtData[ai][pi]  = found==null?0:found.waitingTime;
                tatData[ai][pi] = found==null?0:found.turnaroundTime;
                rtData[ai][pi]  = found==null?0:found.responseTime;
            }
        }
        String[] pidsArr = pids.toArray(new String[0]);
        Color[] algoColors = {Theme.ACCENT2, Theme.ACCENT3, Theme.ACCENT, Theme.PURPLE};
        wtChart.setData(pidsArr, wtData, names, algoColors, "Waiting Time (ms)");
        tatChart.setData(pidsArr, tatData, names, algoColors, "Turnaround Time (ms)");
        rtChart.setData(pidsArr, rtData, names, algoColors, "Response Time (ms)");
    }

    private JPanel metBox(String label, JLabel val, Color c) {
        JPanel p = new JPanel(); p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));
        p.setBackground(Theme.SURFACE2);
        p.setBorder(BorderFactory.createCompoundBorder(new LineBorder(Theme.BORDER,1,true),new EmptyBorder(10,12,10,12)));
        JLabel lbl=new JLabel(label.toUpperCase()); lbl.setFont(new Font("Segoe UI",Font.BOLD,8)); lbl.setForeground(Theme.MUTED);
        val.setFont(new Font("JetBrains Mono",Font.BOLD,18)); val.setForeground(c);
        p.add(lbl); p.add(Box.createVerticalStrut(3)); p.add(val); return p;
    }

    private String f2(double v){ return String.format("%.2f",v); }
}
