package ossimulator;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainFrame extends JFrame {

    private JPanel contentArea;
    private JLabel topbarTitle;
    private final Map<String, JPanel> panels = new LinkedHashMap<>();
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();

    private SchedulingPanel schedulingPanel;
    private PCBPanel        pcbPanel;
    private AnalysisPanel   analysisPanel;

    public MainFrame() {
        setTitle("Smart Adaptive OS Simulator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 800);
        setMinimumSize(new Dimension(960, 620));
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BG);

        buildPanels();
        buildUI();
        showSection("scheduling");
    }

    private void buildPanels() {
        schedulingPanel = new SchedulingPanel();
        pcbPanel        = new PCBPanel();
        analysisPanel   = new AnalysisPanel();

        panels.put("scheduling",  schedulingPanel);
        panels.put("pcb",         pcbPanel);
        panels.put("lifecycle",   new LifecyclePanel());
        panels.put("flowchart",   new FlowchartPanel());
        panels.put("memory",      new PagingPanel());
        panels.put("pagediagram", new PagingDiagramPanel());
        panels.put("sync",        new MutexPanel());
        panels.put("semaphore",   new SemaphorePanel());
        panels.put("deadlock",    new DeadlockPanel());
        panels.put("workload",    new WorkloadPanel());
        panels.put("analysis",    analysisPanel);
        panels.put("memanalysis", new MemAnalysisPanel());
    }

    private void buildUI() {
        setLayout(new BorderLayout());

        // Sidebar
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Theme.SURFACE);
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBorder(new MatteBorder(0,0,0,1, Theme.BORDER));

        // Logo
        JPanel logo = new JPanel(); logo.setLayout(new BoxLayout(logo,BoxLayout.Y_AXIS));
        logo.setBackground(Theme.SURFACE); logo.setBorder(new EmptyBorder(20,20,16,20));
        JLabel logoTitle = new JLabel("OS Simulator");
        logoTitle.setFont(new Font("Segoe UI",Font.BOLD,17)); logoTitle.setForeground(Theme.ACCENT);
        JLabel logoSub = new JLabel("OSS");
        logoSub.setFont(new Font("Segoe UI",Font.PLAIN,10)); logoSub.setForeground(Theme.MUTED);
        logo.add(logoTitle); logo.add(Box.createVerticalStrut(3)); logo.add(logoSub);
        sidebar.add(logo);
        sidebar.add(separator());

        // Nav sections
        addNavSection(sidebar, "CPU Scheduling",
            new String[][]{
                {"scheduling","CPU Scheduling"}, {"pcb","PCB / TCB Structures"},
                {"lifecycle","Process Lifecycle"}, {"flowchart","Scheduler Flowchart"}
            });
        sidebar.add(separator());
        addNavSection(sidebar, "Memory Management",
            new String[][]{
                {"memory","Paging Simulator"}, {"pagediagram","Paging Diagram"}
            });
        sidebar.add(separator());
        addNavSection(sidebar, "Synchronization",
            new String[][]{
                {"sync","Mutex Sync"}, {"semaphore","Semaphore"},
                {"deadlock","Deadlock Scenario"}
            });
        sidebar.add(separator());
        addNavSection(sidebar, "Analysis",
            new String[][]{
                {"workload","Workload Analysis"}, {"analysis","Scheduling Analysis"},
                {"memanalysis","Memory Algorithm Analysis"}
            });

        sidebar.add(Box.createVerticalGlue());

        // Footer
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT,10,8));
        footer.setBackground(Theme.SURFACE);
        footer.setBorder(new MatteBorder(1,0,0,0,Theme.BORDER));
        JLabel badge = new JLabel("● v3.0 CEP");
        badge.setFont(new Font("Segoe UI",Font.BOLD,10)); badge.setForeground(Theme.ACCENT);
        footer.add(badge);
        sidebar.add(footer);

        // Topbar
        JPanel topbar = new JPanel(new BorderLayout());
        topbar.setBackground(Theme.SURFACE);
        topbar.setBorder(new MatteBorder(0,0,1,0,Theme.BORDER));
        topbar.setPreferredSize(new Dimension(0,54));
        topbarTitle = new JLabel("CPU Scheduling");
        topbarTitle.setFont(new Font("Segoe UI",Font.BOLD,20)); topbarTitle.setForeground(Theme.TEXT);
        topbarTitle.setBorder(new EmptyBorder(0,24,0,0));
        JLabel subLabel = new JLabel("Smart Adaptive OS Simulator");
        subLabel.setFont(new Font("Segoe UI",Font.PLAIN,11)); subLabel.setForeground(Theme.MUTED);
        subLabel.setBorder(new EmptyBorder(0,0,0,20));
        topbar.add(topbarTitle, BorderLayout.WEST);
        topbar.add(subLabel, BorderLayout.EAST);

        // Content area
        contentArea = new JPanel(new CardLayout());
        contentArea.setBackground(Theme.BG);
        for (Map.Entry<String,JPanel> e : panels.entrySet())
            contentArea.add(e.getValue(), e.getKey());

        // Main panel (right side)
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Theme.BG);
        mainPanel.add(topbar, BorderLayout.NORTH);
        mainPanel.add(contentArea, BorderLayout.CENTER);

        add(sidebar, BorderLayout.WEST);
        add(mainPanel, BorderLayout.CENTER);
    }

    private void addNavSection(JPanel sidebar, String title, String[][] items) {
        JLabel sectionLbl = new JLabel(title.toUpperCase());
        sectionLbl.setFont(new Font("Segoe UI",Font.BOLD,9));
        sectionLbl.setForeground(Theme.MUTED);
        sectionLbl.setBorder(new EmptyBorder(10,20,4,20));
        sectionLbl.setAlignmentX(0);
        sidebar.add(sectionLbl);

        for (String[] item : items) {
            String key = item[0], label = item[1];
            JButton btn = new JButton(label);
            btn.setFont(new Font("Segoe UI",Font.PLAIN,12));
            btn.setForeground(Theme.MUTED2);
            btn.setBackground(Theme.SURFACE);
            btn.setBorderPainted(false); btn.setFocusPainted(false);
            btn.setHorizontalAlignment(SwingConstants.LEFT);
            btn.setBorder(new EmptyBorder(8,20,8,20));
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
            btn.addActionListener(e -> showSection(key));
            btn.addMouseListener(new java.awt.event.MouseAdapter(){
                public void mouseEntered(java.awt.event.MouseEvent e){
                    if (!btn.getBackground().equals(new Color(0x0a1a0f)))
                        btn.setBackground(new Color(0x1c2030));
                }
                public void mouseExited(java.awt.event.MouseEvent e){
                    if (!btn.getBackground().equals(new Color(0x0a1a0f)))
                        btn.setBackground(Theme.SURFACE);
                }
            });
            navButtons.put(key, btn);
            sidebar.add(btn);
        }
    }

    private void showSection(String key) {
        // refresh live panels
        if ("pcb".equals(key)) pcbPanel.refresh(schedulingPanel.getProcesses(), null);
        if ("analysis".equals(key)) analysisPanel.refresh(schedulingPanel.getProcesses());

        // switch card
        ((CardLayout)contentArea.getLayout()).show(contentArea, key);

        // update topbar
        Map<String,String> titles = new LinkedHashMap<>();
        titles.put("scheduling","CPU Scheduling"); titles.put("pcb","PCB / TCB Data Structures");
        titles.put("lifecycle","Process Lifecycle"); titles.put("flowchart","Scheduler Flowchart");
        titles.put("memory","Paging Simulator"); titles.put("pagediagram","Paging Diagram");
        titles.put("sync","Mutex Synchronization"); titles.put("semaphore","Semaphore");
        titles.put("deadlock","Deadlock Scenario"); titles.put("workload","Workload Analysis");
        titles.put("analysis","Scheduling Analysis"); titles.put("memanalysis","Memory Algorithm Analysis");
        topbarTitle.setText(titles.getOrDefault(key, key));

        // update nav highlight
        for (Map.Entry<String,JButton> e : navButtons.entrySet()) {
            JButton btn = e.getValue();
            if (e.getKey().equals(key)) {
                btn.setBackground(new Color(0x0a1a0f));
                btn.setForeground(Theme.ACCENT);
                btn.setBorder(BorderFactory.createCompoundBorder(
                    new MatteBorder(0,2,0,0,Theme.ACCENT),
                    new EmptyBorder(8,18,8,20)
                ));
            } else {
                btn.setBackground(Theme.SURFACE);
                btn.setForeground(Theme.MUTED2);
                btn.setBorder(new EmptyBorder(8,20,8,20));
            }
        }
    }

    private JPanel separator() {
        JPanel sep = new JPanel(); sep.setBackground(Theme.BORDER);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE,1));
        sep.setPreferredSize(new Dimension(230,1));
        return sep;
    }
}