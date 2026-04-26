package ossimulator;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class MutexPanel extends JPanel {

    private JTextField threadCountField, csDurField;
    private JLabel mutexStatusLabel, counterLabel, raceLabel;
    private JPanel threadPanel;
    private JTextArea logArea;

    // state
    private List<ThreadEntry> threads = new ArrayList<>();
    private String mutexOwner = null;
    private Deque<ThreadEntry> mutexQueue = new ArrayDeque<>();
    private int sharedCounter = 0;
    private int raceCount = 0;
    private java.util.Timer timer;

    private static class ThreadEntry {
        String id; String state; javax.swing.Timer t;
        ThreadEntry(String id){ this.id=id; this.state="Running"; }
    }

    public MutexPanel() {
        setBackground(Theme.BG);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(20,20,20,20));

        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBackground(Theme.BG);

        // control card
        JPanel ctrl = UI.card("Mutex Synchronization Demo", "Critical Section");
        ctrl.setAlignmentX(0);
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT,10,4));
        form.setOpaque(false);
        threadCountField = UI.field("4",3); csDurField = UI.field("800",4);
        form.add(labeledField("Threads", threadCountField));
        form.add(labeledField("CS Duration (ms)", csDurField));
        JButton startBtn = UI.primaryBtn("▶ Start");
        JButton stopBtn  = UI.dangerBtn("■ Stop");
        form.add(startBtn); form.add(stopBtn);
        ctrl.add(form);
        ctrl.add(Box.createVerticalStrut(10));

        // mutex status
        mutexStatusLabel = UI.label("UNLOCKED", Theme.BODY_B, Theme.ACCENT);
        mutexStatusLabel.setOpaque(true);
        mutexStatusLabel.setBackground(new Color(0x0a1a0f));
        mutexStatusLabel.setBorder(BorderFactory.createCompoundBorder(new LineBorder(Theme.ACCENT,1,true), new EmptyBorder(6,14,6,14)));
        ctrl.add(mutexStatusLabel);
        ctrl.add(Box.createVerticalStrut(10));

        // counters
        JPanel counters = new JPanel(new GridLayout(1,2,10,0));
        counters.setOpaque(false); counters.setMaximumSize(new Dimension(400,60));
        counterLabel = new JLabel("0"); counterLabel.setFont(new Font("JetBrains Mono",Font.BOLD,28)); counterLabel.setForeground(Theme.ACCENT2);
        raceLabel    = new JLabel("0"); raceLabel.setFont(new Font("JetBrains Mono",Font.BOLD,28)); raceLabel.setForeground(Theme.ACCENT3);
        JPanel cb = boxed("Shared Counter", counterLabel);
        JPanel rb = boxed("Critical Section Entries", raceLabel);
        counters.add(cb); counters.add(rb);
        ctrl.add(counters);
        inner.add(ctrl);
        inner.add(Box.createVerticalStrut(14));

        // thread panel
        JPanel tcard = UI.card("Thread States", null); tcard.setAlignmentX(0);
        threadPanel = new JPanel(); threadPanel.setLayout(new BoxLayout(threadPanel, BoxLayout.Y_AXIS));
        threadPanel.setOpaque(false);
        tcard.add(threadPanel);
        inner.add(tcard);
        inner.add(Box.createVerticalStrut(14));

        // theory card
        JPanel theory = UI.card("How Mutex Works", "Theory");
        theory.setAlignmentX(0);
        String[] lines = {
            "• Mutex = Mutual Exclusion Lock — only ONE thread can hold it at a time.",
            "• A thread must ACQUIRE the mutex before entering the critical section.",
            "• If the mutex is LOCKED, the requesting thread BLOCKS (waits in queue).",
            "• When the owner RELEASES it, the next blocked thread is granted access.",
            "• Prevents race conditions: guarantees sequential access to shared data."
        };
        for (String line : lines) {
            JLabel l = UI.label(line, Theme.BODY, Theme.MUTED2);
            l.setBorder(new EmptyBorder(2,0,2,0));
            theory.add(l);
        }
        inner.add(theory);
        inner.add(Box.createVerticalStrut(14));

        // log
        JPanel logCard = UI.card("Sync Log", null); logCard.setAlignmentX(0);
        logArea = UI.logArea();
        JScrollPane lsp = UI.scroll(logArea); lsp.setPreferredSize(new Dimension(600,100));
        lsp.setMaximumSize(new Dimension(Integer.MAX_VALUE,100)); lsp.setAlignmentX(0);
        logCard.add(lsp);
        inner.add(logCard);

        add(UI.scroll(inner), BorderLayout.CENTER);

        startBtn.addActionListener(e -> startSync());
        stopBtn.addActionListener(e -> stopSync());
    }

    private void startSync() {
        stopSync();
        int n = parseInt(threadCountField.getText(), 4);
        int csDur = parseInt(csDurField.getText(), 800);
        sharedCounter=0; raceCount=0; mutexOwner=null; mutexQueue.clear();
        threads.clear();
        threadPanel.removeAll();
        for (int i=0;i<n;i++) {
            ThreadEntry te = new ThreadEntry("T"+(i+1));
            threads.add(te);
        }
        renderThreadBars();
        counterLabel.setText("0"); raceLabel.setText("0");
        mutexStatusLabel.setText("UNLOCKED");
        mutexStatusLabel.setForeground(Theme.ACCENT);
        UI.appendLog(logArea,"[OK] Started "+n+" threads (CS="+csDur+"ms each)");
        for (ThreadEntry te : threads) scheduleThread(te, csDur);
    }

    private void scheduleThread(ThreadEntry te, int csDur) {
        int delay = 400 + (int)(Math.random()*1200);
        te.t = new javax.swing.Timer(delay, e -> {
            if (!threads.contains(te)) return;
            te.state="Waiting"; updateBar(te);
            UI.appendLog(logArea,"[INFO] "+te.id+" requesting mutex...");
            acquireMutex(te, csDur);
        });
        te.t.setRepeats(false); te.t.start();
    }

    private void acquireMutex(ThreadEntry te, int csDur) {
        if (mutexOwner==null) {
            mutexOwner = te.id; te.state="Running (CS)"; updateBar(te);
            sharedCounter++; raceCount++;
            counterLabel.setText(String.valueOf(sharedCounter));
            raceLabel.setText(String.valueOf(raceCount));
            mutexStatusLabel.setText("LOCKED by "+te.id);
            mutexStatusLabel.setForeground(Theme.DANGER);
            UI.appendLog(logArea,"[OK] "+te.id+" ACQUIRED mutex → counter="+sharedCounter);
            javax.swing.Timer release = new javax.swing.Timer(csDur, ev -> {
                releaseMutex(te); scheduleThread(te, csDur);
            });
            release.setRepeats(false); release.start();
        } else {
            te.state="Blocked"; updateBar(te);
            mutexQueue.add(te);
            UI.appendLog(logArea,"[WARN] "+te.id+" BLOCKED — mutex held by "+mutexOwner);
        }
    }

    private void releaseMutex(ThreadEntry te) {
        UI.appendLog(logArea,"[OK] "+te.id+" RELEASED mutex");
        mutexOwner=null;
        if (!mutexQueue.isEmpty()) {
            ThreadEntry next = mutexQueue.poll();
            int csDur = parseInt(csDurField.getText(),800);
            acquireMutex(next, csDur);
        } else {
            mutexStatusLabel.setText("UNLOCKED");
            mutexStatusLabel.setForeground(Theme.ACCENT);
        }
        te.state="Running"; updateBar(te);
    }

    private void stopSync() {
        for (ThreadEntry te : threads) if(te.t!=null) te.t.stop();
        threads.clear(); mutexOwner=null; mutexQueue.clear();
        threadPanel.removeAll(); threadPanel.revalidate(); threadPanel.repaint();
        mutexStatusLabel.setText("UNLOCKED"); mutexStatusLabel.setForeground(Theme.ACCENT);
    }

    private void renderThreadBars() {
        threadPanel.removeAll();
        for (ThreadEntry te : threads) {
            JLabel bar = makeBar(te);
            bar.setName(te.id);
            threadPanel.add(bar);
            threadPanel.add(Box.createVerticalStrut(6));
        }
        threadPanel.revalidate(); threadPanel.repaint();
    }

    private JLabel makeBar(ThreadEntry te) {
        Color c = getColor(te.state);
        JLabel l = new JLabel(" "+te.id+" — "+te.state+" ");
        l.setFont(Theme.MONO_B); l.setForeground(c);
        l.setOpaque(true); l.setBackground(new Color(c.getRed(),c.getGreen(),c.getBlue(),40));
        l.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(c.getRed(),c.getGreen(),c.getBlue(),100),1,true), new EmptyBorder(6,12,6,12)));
        l.setMaximumSize(new Dimension(400,36));
        return l;
    }

    private void updateBar(ThreadEntry te) {
        SwingUtilities.invokeLater(() -> {
            for (Component c : threadPanel.getComponents()) {
                if (c instanceof JLabel && te.id.equals(((JLabel)c).getName())) {
                    JLabel l = (JLabel)c;
                    Color col = getColor(te.state);
                    l.setText(" "+te.id+" — "+te.state+" ");
                    l.setForeground(col);
                    l.setBackground(new Color(col.getRed(),col.getGreen(),col.getBlue(),40));
                    l.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(col.getRed(),col.getGreen(),col.getBlue(),100),1,true),new EmptyBorder(6,12,6,12)));
                }
            }
        });
    }

    private Color getColor(String state) {
        if (state.contains("CS")) return Theme.ACCENT;
        if ("Blocked".equals(state)) return Theme.DANGER;
        if ("Waiting".equals(state)) return Theme.ACCENT4;
        return Theme.ACCENT2;
    }

    private JPanel boxed(String label, JLabel val) {
        JPanel p = new JPanel(); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Theme.SURFACE2);
        p.setBorder(BorderFactory.createCompoundBorder(new LineBorder(Theme.BORDER,1,true), new EmptyBorder(10,14,10,14)));
        JLabel l = new JLabel(label.toUpperCase()); l.setFont(new Font("Segoe UI",Font.BOLD,9)); l.setForeground(Theme.MUTED);
        p.add(l); p.add(val); return p;
    }

    private JPanel labeledField(String lbl, JComponent field) {
        JPanel p = new JPanel(); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS)); p.setOpaque(false);
        JLabel l = new JLabel(lbl.toUpperCase()); l.setFont(new Font("Segoe UI",Font.BOLD,9)); l.setForeground(Theme.MUTED);
        p.add(l); p.add(Box.createVerticalStrut(3)); p.add(field); return p;
    }

    private int parseInt(String s,int def){ try{return Integer.parseInt(s.trim());}catch(Exception e){return def;} }
}
