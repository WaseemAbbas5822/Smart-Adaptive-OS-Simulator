package ossimulator;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.*;

public class LifecyclePanel extends JPanel {

    private final String[] STATES = {"new","ready","running","waiting","terminated"};
    private final String[] LABELS = {"NEW","READY","RUNNING","WAITING","DONE"};
    private final Color[]  COLORS = {Theme.PURPLE, Theme.ACCENT2, Theme.ACCENT, Theme.ACCENT4, Theme.MUTED2};
    private final Map<String,String> INFO_DESC = new LinkedHashMap<>();

    private JLabel[] stateBoxes;
    private JLabel statusLabel;
    private JLabel infoTitleLabel, infoDescLabel;
    private javax.swing.Timer lcTimer;
    private int lcIdx = 0;
    private final String[] lcSteps = {"new","ready","running","waiting","running","terminated"};
    private final Map<String,String> lcMessages = new LinkedHashMap<>();

    public LifecyclePanel() {
        setBackground(Theme.BG);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(20,20,20,20));

        INFO_DESC.put("new", "NEW — Process Created\nThe process has just been created by the OS (fork/exec). PCB is initialized. Resources are allocated. It moves to the Ready queue when admitted.");
        INFO_DESC.put("ready", "READY — Waiting for CPU\nThe process is loaded in memory. All resources are available. It waits in the ready queue for the CPU scheduler to dispatch it.");
        INFO_DESC.put("running", "RUNNING — Executing on CPU\nThe process has been dispatched and is currently executing on the CPU. Only ONE process per CPU can be in this state at a time.");
        INFO_DESC.put("waiting", "WAITING — Blocked on I/O\nThe process is waiting for an I/O operation or event. It cannot proceed until I/O completes and it returns to Ready state.");
        INFO_DESC.put("terminated", "TERMINATED — Process Done\nThe process has finished execution. PCB is deallocated, resources are released, and exit status is returned to the parent.");

        lcMessages.put("new","Process CREATED → PCB initialized, memory allocated");
        lcMessages.put("ready","ADMITTED to ready queue → waiting for CPU dispatch");
        lcMessages.put("running","DISPATCHED by scheduler → executing on CPU");
        lcMessages.put("waiting","I/O REQUEST → blocked, waiting for disk read to complete");
        lcMessages.put("terminated","EXECUTION COMPLETE → PCB deallocated, resources freed");

        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBackground(Theme.BG);

        // State diagram card
        JPanel diagCard = UI.card("Process State Transition Diagram", "OS Concept");
        diagCard.setAlignmentX(0);
        JPanel diag = new JPanel(new FlowLayout(FlowLayout.CENTER,10,10));
        diag.setOpaque(false);
        stateBoxes = new JLabel[STATES.length];
        for (int i=0;i<STATES.length;i++) {
            stateBoxes[i] = makeStateBox(i);
            diag.add(stateBoxes[i]);
            if (i < STATES.length-1) {
                JLabel arrow = new JLabel("→");
                arrow.setFont(new Font("Segoe UI",Font.PLAIN,22));
                arrow.setForeground(Theme.MUTED);
                if (i==3) arrow.setText("→");
                diag.add(arrow);
            }
        }
        diagCard.add(diag);
        diagCard.add(Box.createVerticalStrut(10));

        // Info box
        JPanel infoBox = new JPanel();
        infoBox.setLayout(new BoxLayout(infoBox, BoxLayout.Y_AXIS));
        infoBox.setBackground(Theme.SURFACE2);
        infoBox.setBorder(BorderFactory.createCompoundBorder(new LineBorder(Theme.BORDER,1,true), new EmptyBorder(12,14,12,14)));
        infoBox.setAlignmentX(0); infoBox.setMaximumSize(new Dimension(Integer.MAX_VALUE,80));
        infoTitleLabel = UI.label("Click a state box to learn about it", Theme.BODY_B, Theme.ACCENT2);
        infoDescLabel  = UI.label("Each box represents a process state. Arrows show valid transitions.", Theme.BODY, Theme.MUTED2);
        infoBox.add(infoTitleLabel); infoBox.add(Box.createVerticalStrut(4)); infoBox.add(infoDescLabel);
        diagCard.add(infoBox);
        inner.add(diagCard);
        inner.add(Box.createVerticalStrut(14));

        // Live simulation card
        JPanel liveCard = UI.card("Live Process Lifecycle Simulation", "Interactive");
        liveCard.setAlignmentX(0);
        JPanel simBtns = new JPanel(new FlowLayout(FlowLayout.LEFT,10,4)); simBtns.setOpaque(false);
        JButton startBtn = UI.primaryBtn("▶ Simulate Lifecycle");
        JButton resetBtn = UI.dangerBtn("■ Reset");
        simBtns.add(startBtn); simBtns.add(resetBtn);
        liveCard.add(simBtns);
        liveCard.add(Box.createVerticalStrut(8));
        statusLabel = new JLabel("Press Simulate to begin...");
        statusLabel.setFont(Theme.MONO_SM); statusLabel.setForeground(Theme.MUTED2);
        statusLabel.setOpaque(true); statusLabel.setBackground(Theme.SURFACE2);
        statusLabel.setBorder(BorderFactory.createCompoundBorder(new LineBorder(Theme.BORDER,1,true), new EmptyBorder(8,12,8,12)));
        statusLabel.setAlignmentX(0); statusLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE,40));
        liveCard.add(statusLabel);
        inner.add(liveCard);
        inner.add(Box.createVerticalStrut(14));

        // State table
        JPanel tblCard = UI.card("State Descriptions", null); tblCard.setAlignmentX(0);
        String[][] rows = {
            {"NEW","Process just created, PCB allocated","OS admit decision"},
            {"READY","In queue, waiting for CPU","Scheduler dispatch"},
            {"RUNNING","Executing on CPU","Interrupt / I/O / exit"},
            {"WAITING","Blocked on I/O or event","I/O completion"},
            {"TERMINATED","Finished, PCB freed","Parent wait()"}
        };
        String[] cols = {"State","Description","Transition Trigger"};
        javax.swing.table.DefaultTableModel m = new javax.swing.table.DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        for(String[] row:rows) m.addRow(row);
        JTable t = UI.styledTable(cols); t.setModel(m);
        JScrollPane sp=UI.scroll(t); sp.setPreferredSize(new Dimension(600,140)); sp.setMaximumSize(new Dimension(Integer.MAX_VALUE,140)); sp.setAlignmentX(0);
        tblCard.add(sp);
        inner.add(tblCard);

        add(UI.scroll(inner), BorderLayout.CENTER);

        // click listeners on state boxes
        for (int i=0; i<STATES.length; i++) {
            final String s = STATES[i];
            stateBoxes[i].addMouseListener(new java.awt.event.MouseAdapter(){
                public void mouseClicked(java.awt.event.MouseEvent e){ highlightState(s); }
                public void mouseEntered(java.awt.event.MouseEvent e){ setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); }
                public void mouseExited(java.awt.event.MouseEvent e){ setCursor(Cursor.getDefaultCursor()); }
            });
        }
        startBtn.addActionListener(e -> startLifecycle());
        resetBtn.addActionListener(e -> stopLifecycle());
    }

    private JLabel makeStateBox(int idx) {
        Color c = COLORS[idx];
        JLabel l = new JLabel(LABELS[idx], SwingConstants.CENTER);
        l.setFont(Theme.MONO_B); l.setForeground(c);
        l.setOpaque(true); l.setBackground(new Color(c.getRed(),c.getGreen(),c.getBlue(),40));
        l.setBorder(BorderFactory.createCompoundBorder(new LineBorder(c,2,true), new EmptyBorder(10,16,10,16)));
        l.setPreferredSize(new Dimension(90,50));
        return l;
    }

    private void highlightState(String state) {
        String info = INFO_DESC.getOrDefault(state,"");
        String[] parts = info.split("\n",2);
        infoTitleLabel.setText(parts[0]);
        infoDescLabel.setText(parts.length>1?parts[1]:"");
        for (int i=0;i<STATES.length;i++) {
            Color c = COLORS[i];
            if (STATES[i].equals(state)) {
                stateBoxes[i].setBackground(new Color(c.getRed(),c.getGreen(),c.getBlue(),100));
                stateBoxes[i].setBorder(BorderFactory.createCompoundBorder(new LineBorder(c,3,true), new EmptyBorder(10,16,10,16)));
            } else {
                stateBoxes[i].setBackground(new Color(c.getRed(),c.getGreen(),c.getBlue(),40));
                stateBoxes[i].setBorder(BorderFactory.createCompoundBorder(new LineBorder(c,2,true), new EmptyBorder(10,16,10,16)));
            }
        }
    }

    private void startLifecycle() {
        stopLifecycle(); lcIdx=0;
        for (int i=0;i<STATES.length;i++) {
            Color c=COLORS[i];
            stateBoxes[i].setBackground(new Color(c.getRed(),c.getGreen(),c.getBlue(),20));
        }
        runLCStep();
    }

    private void runLCStep() {
        if (lcIdx >= lcSteps.length) { statusLabel.setText("✓ Process lifecycle complete!"); return; }
        String st = lcSteps[lcIdx];
        for (int i=0;i<STATES.length;i++) { Color c=COLORS[i]; stateBoxes[i].setBackground(new Color(c.getRed(),c.getGreen(),c.getBlue(),20)); }
        for (int i=0;i<STATES.length;i++) {
            if (STATES[i].equals(st)) {
                Color c=COLORS[i];
                stateBoxes[i].setBackground(new Color(c.getRed(),c.getGreen(),c.getBlue(),120));
            }
        }
        statusLabel.setText("["+st.toUpperCase()+"] "+lcMessages.getOrDefault(st,""));
        lcIdx++;
        lcTimer = new javax.swing.Timer(1500, e -> { lcTimer.stop(); runLCStep(); });
        lcTimer.setRepeats(false); lcTimer.start();
    }

    private void stopLifecycle() {
        if (lcTimer!=null) lcTimer.stop(); lcIdx=0;
        for (int i=0;i<STATES.length;i++) { Color c=COLORS[i]; stateBoxes[i].setBackground(new Color(c.getRed(),c.getGreen(),c.getBlue(),40)); }
        statusLabel.setText("Press Simulate to begin...");
    }
}
