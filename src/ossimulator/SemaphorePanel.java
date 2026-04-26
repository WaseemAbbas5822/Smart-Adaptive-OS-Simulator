package ossimulator;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.*;

public class SemaphorePanel extends JPanel {

    private JTextField initValField;
    private JLabel semValueLabel;
    private JProgressBar semBar;
    private JTextArea logArea;
    private JPanel procPanel;
    private JLabel waitingCountLabel;

    private int semValue = 3;
    private int semMax   = 3;
    private final Deque<String> waitQueue = new ArrayDeque<>();
    private int procCount = 0;

    public SemaphorePanel() {
        setBackground(Theme.BG);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(20,20,20,20));

        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBackground(Theme.BG);

        // control card
        JPanel ctrl = UI.card("Counting Semaphore (Producer-Consumer)", "Synchronization");
        ctrl.setAlignmentX(0);
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT,10,4));
        form.setOpaque(false);
        initValField = UI.field("3",3);
        form.add(labeledField("Initial Value (S)", initValField));
        JButton initBtn = UI.primaryBtn("Initialize");
        JButton waitBtn = UI.dangerBtn("wait() — P()");
        JButton signalBtn = UI.secondaryBtn("signal() — V()");
        JButton resetBtn  = UI.dangerBtn("Reset");
        form.add(initBtn); form.add(waitBtn); form.add(signalBtn); form.add(resetBtn);
        ctrl.add(form);
        ctrl.add(Box.createVerticalStrut(12));

        // semaphore display
        JPanel semDisplay = new JPanel(new BorderLayout(10,0));
        semDisplay.setBackground(Theme.SURFACE2);
        semDisplay.setBorder(BorderFactory.createCompoundBorder(new LineBorder(Theme.BORDER,1,true), new EmptyBorder(12,16,12,16)));
        semDisplay.setMaximumSize(new Dimension(Integer.MAX_VALUE,70));
        semValueLabel = new JLabel("3");
        semValueLabel.setFont(new Font("JetBrains Mono",Font.BOLD,40));
        semValueLabel.setForeground(Theme.PURPLE);
        semValueLabel.setPreferredSize(new Dimension(60,50));
        semBar = new JProgressBar(0,semMax);
        semBar.setValue(semMax); semBar.setForeground(Theme.PURPLE);
        semBar.setBackground(Theme.SURFACE3); semBar.setBorderPainted(false);
        JPanel semInfo = new JPanel(new BorderLayout());
        semInfo.setOpaque(false);
        semInfo.add(UI.label("Semaphore S", Theme.SMALL, Theme.MUTED), BorderLayout.NORTH);
        semInfo.add(semBar, BorderLayout.CENTER);
        JPanel wq = new JPanel(new FlowLayout(FlowLayout.LEFT,4,0));
        wq.setOpaque(false);
        wq.add(UI.label("Waiting:", Theme.SMALL, Theme.MUTED));
        waitingCountLabel = new JLabel("0"); waitingCountLabel.setFont(Theme.MONO_B); waitingCountLabel.setForeground(Theme.ACCENT4);
        wq.add(waitingCountLabel);
        semInfo.add(wq, BorderLayout.SOUTH);
        semDisplay.add(semValueLabel, BorderLayout.WEST);
        semDisplay.add(semInfo, BorderLayout.CENTER);
        ctrl.add(semDisplay);
        inner.add(ctrl);
        inner.add(Box.createVerticalStrut(14));

        // process list
        JPanel procCard = UI.card("Active Processes", null); procCard.setAlignmentX(0);
        procPanel = new JPanel(); procPanel.setLayout(new BoxLayout(procPanel, BoxLayout.Y_AXIS));
        procPanel.setOpaque(false);
        procCard.add(procPanel);
        inner.add(procCard);
        inner.add(Box.createVerticalStrut(14));

        // theory
        JPanel theory = UI.card("Semaphore Theory", "P() and V()");
        theory.setAlignmentX(0);
        String[] lines = {
            "• wait() / P(): Decrement S. If S < 0, block the calling process.",
            "• signal() / V(): Increment S. If any process is blocked, wake one up.",
            "• Counting Semaphore: S can be any non-negative integer.",
            "• Binary Semaphore: S ∈ {0,1} — equivalent to a mutex.",
            "• Used in Producer-Consumer: producer signals, consumer waits."
        };
        for (String line:lines){ JLabel l=UI.label(line,Theme.BODY,Theme.MUTED2); l.setBorder(new EmptyBorder(2,0,2,0)); theory.add(l); }
        inner.add(theory);
        inner.add(Box.createVerticalStrut(14));

        // log
        JPanel logCard = UI.card("Semaphore Log", null); logCard.setAlignmentX(0);
        logArea = UI.logArea();
        JScrollPane lsp = UI.scroll(logArea); lsp.setPreferredSize(new Dimension(600,80));
        lsp.setMaximumSize(new Dimension(Integer.MAX_VALUE,80)); lsp.setAlignmentX(0);
        logCard.add(lsp);
        inner.add(logCard);

        add(UI.scroll(inner), BorderLayout.CENTER);

        initBtn.addActionListener(e -> initSemaphore());
        waitBtn.addActionListener(e -> doWait());
        signalBtn.addActionListener(e -> doSignal());
        resetBtn.addActionListener(e -> resetSemaphore());
    }

    private void initSemaphore() {
        semMax = parseInt(initValField.getText(), 3);
        semValue = semMax;
        semBar.setMaximum(semMax); semBar.setValue(semValue);
        semValueLabel.setText(String.valueOf(semValue));
        waitQueue.clear(); procCount=0;
        procPanel.removeAll(); procPanel.revalidate(); procPanel.repaint();
        waitingCountLabel.setText("0");
        updateColors();
        UI.appendLog(logArea,"[OK] Semaphore initialized: S="+semValue);
    }

    private void doWait() {
        procCount++;
        String name = "Process "+procCount;
        semValue--;
        semValueLabel.setText(String.valueOf(semValue));
        semBar.setValue(Math.max(0, semValue));
        updateColors();
        if (semValue < 0) {
            waitQueue.add(name);
            addProcEntry(name, "BLOCKED");
            waitingCountLabel.setText(String.valueOf(waitQueue.size()));
            UI.appendLog(logArea,"[WARN] "+name+" called wait() — S="+semValue+" → BLOCKED");
        } else {
            addProcEntry(name, "RUNNING");
            UI.appendLog(logArea,"[OK] "+name+" called wait() — S="+semValue+" → Acquired");
        }
    }

    private void doSignal() {
        if (semValue < semMax) {
            semValue++;
            semValueLabel.setText(String.valueOf(semValue));
            semBar.setValue(Math.min(semMax, semValue));
            updateColors();
            if (!waitQueue.isEmpty()) {
                String woke = waitQueue.poll();
                waitingCountLabel.setText(String.valueOf(waitQueue.size()));
                updateProcState(woke, "RUNNING");
                UI.appendLog(logArea,"[OK] signal() → S="+semValue+", woke up "+woke);
            } else {
                UI.appendLog(logArea,"[OK] signal() → S="+semValue+" (no waiting processes)");
            }
        } else {
            UI.appendLog(logArea,"[INFO] signal(): S already at max ("+semMax+")");
        }
    }

    private void resetSemaphore() {
        initSemaphore();
        UI.appendLog(logArea,"[INFO] Semaphore reset.");
    }

    private void addProcEntry(String name, String state) {
        Color c = "RUNNING".equals(state) ? Theme.ACCENT : Theme.DANGER;
        JLabel l = new JLabel(" "+name+" — "+state+" ");
        l.setName(name);
        l.setFont(Theme.MONO_B); l.setForeground(c);
        l.setOpaque(true); l.setBackground(new Color(c.getRed(),c.getGreen(),c.getBlue(),40));
        l.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(c.getRed(),c.getGreen(),c.getBlue(),100),1,true), new EmptyBorder(5,12,5,12)));
        l.setMaximumSize(new Dimension(400,32));
        procPanel.add(l); procPanel.add(Box.createVerticalStrut(4));
        procPanel.revalidate(); procPanel.repaint();
    }

    private void updateProcState(String name, String state) {
        for (Component c : procPanel.getComponents()) {
            if (c instanceof JLabel && name.equals(((JLabel)c).getName())) {
                JLabel l = (JLabel)c;
                Color col = Theme.ACCENT;
                l.setText(" "+name+" — "+state+" ");
                l.setForeground(col);
                l.setBackground(new Color(col.getRed(),col.getGreen(),col.getBlue(),40));
                l.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(col.getRed(),col.getGreen(),col.getBlue(),100),1,true),new EmptyBorder(5,12,5,12)));
            }
        }
    }

    private void updateColors() {
        if (semValue <= 0) { semValueLabel.setForeground(Theme.DANGER); semBar.setForeground(Theme.DANGER); }
        else if (semValue <= semMax/2) { semValueLabel.setForeground(Theme.WARNING); semBar.setForeground(Theme.WARNING); }
        else { semValueLabel.setForeground(Theme.PURPLE); semBar.setForeground(Theme.PURPLE); }
    }

    private JPanel labeledField(String lbl, JComponent field) {
        JPanel p = new JPanel(); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS)); p.setOpaque(false);
        JLabel l = new JLabel(lbl.toUpperCase()); l.setFont(new Font("Segoe UI",Font.BOLD,9)); l.setForeground(Theme.MUTED);
        p.add(l); p.add(Box.createVerticalStrut(3)); p.add(field); return p;
    }
    private int parseInt(String s,int def){ try{return Integer.parseInt(s.trim());}catch(Exception e){return def;} }
}
