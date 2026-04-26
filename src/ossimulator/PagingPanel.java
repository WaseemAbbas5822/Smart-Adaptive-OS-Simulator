package ossimulator;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;

public class PagingPanel extends JPanel {

    private JTextField pageStringField;
    private JTextField frameCountField;
    private JTextArea  logArea;
    private JLabel     lblAlgo, lblTotal, lblFaults, lblHits;
    private DefaultTableModel traceModel;
    private JPanel     frameDisplay;

    public PagingPanel() {
        setBackground(Theme.BG);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(20,20,20,20));

        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBackground(Theme.BG);

        // Input card
        JPanel inputCard = UI.card("Page Replacement Simulator", "Memory Management");
        inputCard.setAlignmentX(0);
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT,10,4));
        form.setOpaque(false);
        pageStringField = UI.field("7,0,1,2,0,3,0,4,2,3,0,3,2,1,2", 24);
        frameCountField = UI.field("3", 3);
        form.add(labeledField("Page Reference String", pageStringField));
        form.add(labeledField("Frames", frameCountField));
        JButton fifoBtn = UI.primaryBtn("▶ FIFO");
        JButton lruBtn  = UI.secondaryBtn("LRU");
        JButton optBtn  = UI.purpleBtn("Optimal");
        JButton allBtn  = UI.warningBtn("Compare All");
        form.add(fifoBtn); form.add(lruBtn); form.add(optBtn); form.add(allBtn);
        inputCard.add(form);
        inner.add(inputCard);
        inner.add(Box.createVerticalStrut(14));

        // Metrics
        JPanel metrics = new JPanel(new GridLayout(1,4,10,0));
        metrics.setBackground(Theme.BG); metrics.setAlignmentX(0);
        metrics.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        lblAlgo  = new JLabel("-"); lblTotal = new JLabel("-");
        lblFaults= new JLabel("-"); lblHits  = new JLabel("-");
        metrics.add(metricBox("Algorithm", lblAlgo, Theme.ACCENT));
        metrics.add(metricBox("Total Refs", lblTotal, Theme.ACCENT2));
        metrics.add(metricBox("Page Faults", lblFaults, Theme.ACCENT3));
        metrics.add(metricBox("Hit Rate", lblHits, Theme.ACCENT4));
        inner.add(metrics);
        inner.add(Box.createVerticalStrut(14));

        // Frame display
        JPanel frameCard = UI.card("Current Frame State", null); frameCard.setAlignmentX(0);
        frameDisplay = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        frameDisplay.setOpaque(false);
        frameCard.add(frameDisplay);
        inner.add(frameCard);
        inner.add(Box.createVerticalStrut(14));

        // Trace table
        JPanel traceCard = UI.card("Step-by-Step Trace", "Page Faults = Red, Hits = Green"); traceCard.setAlignmentX(0);
        traceModel = new DefaultTableModel(new String[]{"Step","Page","Status","Replaced"}, 0){
            public boolean isCellEditable(int r,int c){return false;}
        };
        JTable traceTable = UI.styledTable(new String[]{});
        traceTable.setModel(traceModel);
        // color status column
        traceTable.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer(){
            public Component getTableCellRendererComponent(JTable t,Object v,boolean sel,boolean foc,int r,int c){
                super.getTableCellRendererComponent(t,v,sel,foc,r,c);
                String s = v==null?"":v.toString();
                setForeground("FAULT".equals(s)?Theme.DANGER:Theme.ACCENT);
                setBackground(sel?Theme.SURFACE3:Theme.SURFACE);
                return this;
            }
        });
        JScrollPane sp = UI.scroll(traceTable); sp.setPreferredSize(new Dimension(600,200));
        sp.setMaximumSize(new Dimension(Integer.MAX_VALUE,200)); sp.setAlignmentX(0);
        traceCard.add(sp);
        inner.add(traceCard);
        inner.add(Box.createVerticalStrut(14));

        // Log
        JPanel logCard = UI.card("Memory Log", null); logCard.setAlignmentX(0);
        logArea = UI.logArea();
        JScrollPane lsp = UI.scroll(logArea); lsp.setPreferredSize(new Dimension(600,80));
        lsp.setMaximumSize(new Dimension(Integer.MAX_VALUE,80)); lsp.setAlignmentX(0);
        logCard.add(lsp);
        inner.add(logCard);

        add(UI.scroll(inner), BorderLayout.CENTER);

        fifoBtn.addActionListener(e -> run("FIFO"));
        lruBtn.addActionListener(e  -> run("LRU"));
        optBtn.addActionListener(e  -> run("Optimal"));
        allBtn.addActionListener(e  -> runAll());
    }

    private void run(String algo) {
        int[] pages = parsePages();
        int frames  = parseInt(frameCountField.getText(), 3);
        if (pages.length == 0) { JOptionPane.showMessageDialog(this,"Enter a valid page string!"); return; }
        PageReplacement.Result r = PageReplacement.run(pages, frames, algo);
        lblAlgo.setText(algo);
        lblTotal.setText(String.valueOf(pages.length));
        lblFaults.setText(String.valueOf(r.faults));
        lblHits.setText(String.format("%.1f%%", r.hitRate()));

        // frame display
        frameDisplay.removeAll();
        int[] last = r.trace.get(r.trace.size()-1).memory;
        for (int i = 0; i < frames; i++) {
            JPanel fb = frameBox(i, last[i]);
            frameDisplay.add(fb);
        }
        frameDisplay.revalidate(); frameDisplay.repaint();

        // trace - rebuild columns dynamically
        String[] cols = new String[4+frames];
        cols[0]="Step"; cols[1]="Page"; cols[2]="Status"; cols[3]="Replaced";
        for(int i=0;i<frames;i++) cols[4+i]="Frame "+i;
        traceModel.setRowCount(0);
        traceModel.setColumnCount(0);
        for(String c:cols) traceModel.addColumn(c);
        for(int i=0;i<r.trace.size();i++){
            PageReplacement.Step s=r.trace.get(i);
            Object[] row=new Object[4+frames];
            row[0]=i+1;row[1]=s.page;row[2]=s.fault?"FAULT":"HIT";row[3]=s.replaced>=0?s.replaced:"-";
            for(int f=0;f<frames;f++) row[4+f]=s.memory[f]>=0?s.memory[f]:"-";
            traceModel.addRow(row);
        }

        UI.appendLog(logArea, "[OK] "+algo+": "+pages.length+" refs, "+r.faults+" faults, "+String.format("%.1f",r.hitRate())+"% hit rate");
    }

    private void runAll() {
        int[] pages = parsePages();
        int frames = parseInt(frameCountField.getText(), 3);
        if (pages.length==0){ JOptionPane.showMessageDialog(this,"Enter a valid page string!"); return; }
        for (String algo : new String[]{"FIFO","LRU","Optimal"}) {
            PageReplacement.Result r = PageReplacement.run(pages, frames, algo);
            UI.appendLog(logArea, "[INFO] "+algo+": "+r.faults+" faults, "+String.format("%.1f",r.hitRate())+"% hit rate");
        }
        run("FIFO");
    }

    private JPanel frameBox(int idx, int val) {
        JPanel p = new JPanel(); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(val>=0 ? new Color(0x4ade80, true) : Theme.SURFACE2);
        p.setOpaque(true);
        p.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(val>=0 ? Theme.ACCENT : Theme.BORDER, 1, true),
            new EmptyBorder(8,14,8,14)));
        JLabel num = new JLabel(val>=0?String.valueOf(val):"-");
        num.setFont(new Font("JetBrains Mono",Font.BOLD,18));
        num.setForeground(val>=0?Theme.ACCENT:Theme.MUTED);
        num.setAlignmentX(0.5f);
        JLabel fl = new JLabel("Frame "+idx);
        fl.setFont(new Font("Segoe UI",Font.PLAIN,9));
        fl.setForeground(Theme.MUTED);
        fl.setAlignmentX(0.5f);
        p.add(num); p.add(fl);
        return p;
    }

    private JPanel labeledField(String lbl, JComponent field) {
        JPanel p = new JPanel(); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS)); p.setOpaque(false);
        JLabel l = new JLabel(lbl.toUpperCase()); l.setFont(new Font("Segoe UI",Font.BOLD,9)); l.setForeground(Theme.MUTED);
        p.add(l); p.add(Box.createVerticalStrut(3)); p.add(field);
        return p;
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

    private int[] parsePages() {
        String[] parts = pageStringField.getText().split(",");
        java.util.List<Integer> list = new java.util.ArrayList<>();
        for (String s : parts) { try{ list.add(Integer.parseInt(s.trim())); }catch(Exception ignored){} }
        return list.stream().mapToInt(i->i).toArray();
    }
    private int parseInt(String s, int def){ try{ return Integer.parseInt(s.trim()); }catch(Exception e){ return def; } }
}
