package ossimulator;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class PagingDiagramPanel extends JPanel {

    private JTextField pageNumField, offsetField, pageSizeField;
    private JLabel resultLabel;
    private JLabel lblLogical, lblPhysical, lblPageNum, lblOffset, lblFrameNum, lblOffset2;
    private JPanel[] pteRows = new JPanel[5];
    private final int[] pageTable = {5, 3, 7, 1, -1}; // -1 = not in memory

    public PagingDiagramPanel() {
        setBackground(Theme.BG);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(20,20,20,20));

        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBackground(Theme.BG);

        // Address Translation Card
        JPanel transCard = UI.card("Address Translation Tool", "Interactive");
        transCard.setAlignmentX(0);
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT,10,4)); form.setOpaque(false);
        pageNumField = UI.field("0", 3);
        offsetField  = UI.field("50", 4);
        pageSizeField= UI.field("256", 5);
        form.add(labeledField("Page Number", pageNumField));
        form.add(labeledField("Offset", offsetField));
        form.add(labeledField("Page Size", pageSizeField));
        JButton transBtn = UI.primaryBtn("Translate →");
        form.add(transBtn);
        transCard.add(form);
        transCard.add(Box.createVerticalStrut(10));
        resultLabel = new JLabel("Enter values and click Translate.");
        resultLabel.setFont(Theme.MONO); resultLabel.setForeground(Theme.ACCENT2);
        resultLabel.setBorder(new EmptyBorder(6,0,6,0));
        transCard.add(resultLabel);
        inner.add(transCard);
        inner.add(Box.createVerticalStrut(14));

        // Page Table + Visual
        JPanel diagCard = UI.card("Page Table & Address Translation Diagram", "Memory Management");
        diagCard.setAlignmentX(0);

        JPanel diagRow = new JPanel(new GridLayout(1,3,20,0));
        diagRow.setOpaque(false); diagRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));

        // Page Table
        JPanel ptPanel = new JPanel(); ptPanel.setLayout(new BoxLayout(ptPanel,BoxLayout.Y_AXIS));
        ptPanel.setOpaque(false);
        ptPanel.add(sectionHeader("Page Table"));
        ptPanel.add(Box.createVerticalStrut(6));
        String[] headers = {"Page #","Frame #","Valid"};
        JPanel pthdr = tableRow(headers[0], headers[1], headers[2], Theme.MUTED, true);
        ptPanel.add(pthdr);
        for (int i=0;i<5;i++) {
            String frame = pageTable[i]>=0 ? String.valueOf(pageTable[i]) : "—";
            String valid = pageTable[i]>=0 ? "✓" : "✗ FAULT";
            pteRows[i] = tableRow(String.valueOf(i), frame, valid, pageTable[i]>=0?Theme.ACCENT:Theme.DANGER, false);
            ptPanel.add(pteRows[i]);
        }
        diagRow.add(ptPanel);

        // Logical address breakdown
        JPanel logPanel = new JPanel(); logPanel.setLayout(new BoxLayout(logPanel,BoxLayout.Y_AXIS));
        logPanel.setOpaque(false);
        logPanel.add(sectionHeader("Logical Address"));
        logPanel.add(Box.createVerticalStrut(6));
        logPanel.add(addrBox("Logical Addr", lblLogical=new JLabel("—"), Theme.PURPLE));
        logPanel.add(Box.createVerticalStrut(8));
        logPanel.add(addrBox("Page Number", lblPageNum=new JLabel("—"), Theme.ACCENT2));
        logPanel.add(Box.createVerticalStrut(4));
        logPanel.add(addrBox("Offset", lblOffset=new JLabel("—"), Theme.ACCENT4));
        diagRow.add(logPanel);

        // Physical address
        JPanel physPanel = new JPanel(); physPanel.setLayout(new BoxLayout(physPanel,BoxLayout.Y_AXIS));
        physPanel.setOpaque(false);
        physPanel.add(sectionHeader("Physical Address"));
        physPanel.add(Box.createVerticalStrut(6));
        physPanel.add(addrBox("Physical Addr", lblPhysical=new JLabel("—"), Theme.ACCENT));
        physPanel.add(Box.createVerticalStrut(8));
        physPanel.add(addrBox("Frame Number", lblFrameNum=new JLabel("—"), Theme.ACCENT2));
        physPanel.add(Box.createVerticalStrut(4));
        physPanel.add(addrBox("Offset", lblOffset2=new JLabel("—"), Theme.ACCENT4));
        diagRow.add(physPanel);

        diagCard.add(diagRow);
        diagCard.add(Box.createVerticalStrut(14));

        // Formula box
        JPanel formula = new JPanel(new BorderLayout());
        formula.setBackground(Theme.SURFACE2);
        formula.setBorder(BorderFactory.createCompoundBorder(new LineBorder(Theme.BORDER,1,true), new EmptyBorder(12,14,12,14)));
        JLabel fl = new JLabel("Formula:   Physical Address = Frame × Page Size + Offset");
        fl.setFont(Theme.MONO_B); fl.setForeground(Theme.ACCENT);
        formula.add(fl, BorderLayout.CENTER);
        diagCard.add(formula);
        inner.add(diagCard);
        inner.add(Box.createVerticalStrut(14));

        // Theory card
        JPanel theory = UI.card("Paging Theory", "Memory Management");
        theory.setAlignmentX(0);
        String[] lines = {
            "• Paging divides logical memory into fixed-size pages and physical memory into frames.",
            "• The page table maps page numbers to frame numbers.",
            "• The OS maintains one page table per process (stored in the PCB).",
            "• If a page is not in memory, a PAGE FAULT occurs — the OS loads it from disk.",
            "• Page size is always a power of 2 (e.g., 256 B, 4 KB) to simplify bit splitting."
        };
        for (String line:lines){ JLabel l=UI.label(line,Theme.BODY,Theme.MUTED2); l.setBorder(new EmptyBorder(2,0,2,0)); theory.add(l); }
        inner.add(theory);

        add(UI.scroll(inner), BorderLayout.CENTER);

        transBtn.addActionListener(e -> translate());
    }

    private void translate() {
        int pageNum = parseInt(pageNumField.getText(), 0);
        int offset  = parseInt(offsetField.getText(), 0);
        int pageSize= parseInt(pageSizeField.getText(), 256);

        // highlight PTE
        for (int i=0;i<5;i++) {
            pteRows[i].setBackground(i==pageNum ? new Color(0x38bdf8,true) : new Color(0x1c2030));
        }

        if (pageNum < 0 || pageNum >= pageTable.length || pageTable[pageNum] < 0) {
            resultLabel.setForeground(Theme.DANGER);
            resultLabel.setText("Page "+pageNum+" is NOT in memory → PAGE FAULT! OS must load from disk.");
            lblLogical.setText("?"); lblPhysical.setText("FAULT");
            lblPageNum.setText(String.valueOf(pageNum)); lblOffset.setText(String.valueOf(offset));
            lblFrameNum.setText("—"); lblOffset2.setText("—");
        } else {
            int frame = pageTable[pageNum];
            int phys  = frame * pageSize + offset;
            int logical = pageNum * pageSize + offset;
            resultLabel.setForeground(Theme.ACCENT);
            resultLabel.setText("Physical = Frame("+frame+") × PageSize("+pageSize+") + Offset("+offset+") = "+phys);
            lblLogical.setText(String.valueOf(logical));
            lblPhysical.setText(String.valueOf(phys));
            lblPageNum.setText(String.valueOf(pageNum));
            lblOffset.setText(String.valueOf(offset));
            lblFrameNum.setText(String.valueOf(frame));
            lblOffset2.setText(String.valueOf(offset));
        }
    }

    private JPanel sectionHeader(String text) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT,0,0)); p.setOpaque(false);
        JLabel l = new JLabel(text); l.setFont(new Font("Segoe UI",Font.BOLD,11)); l.setForeground(Theme.MUTED2);
        p.add(l); return p;
    }

    private JPanel tableRow(String c1, String c2, String c3, Color color, boolean header) {
        JPanel p = new JPanel(new GridLayout(1,3,0,0));
        p.setBackground(header ? Theme.SURFACE3 : Theme.SURFACE2);
        p.setBorder(new LineBorder(Theme.BORDER,1));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE,28));
        Font f = header ? new Font("Segoe UI",Font.BOLD,10) : Theme.MONO_SM;
        for (String txt : new String[]{c1,c2,c3}) {
            JLabel l = new JLabel(txt, SwingConstants.CENTER);
            l.setFont(f); l.setForeground(header?Theme.MUTED:color);
            l.setBorder(new EmptyBorder(3,4,3,4));
            p.add(l);
        }
        return p;
    }

    private JPanel addrBox(String label, JLabel val, Color c) {
        JPanel p = new JPanel(); p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));
        p.setBackground(new Color(c.getRed(),c.getGreen(),c.getBlue(),20));
        p.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(c.getRed(),c.getGreen(),c.getBlue(),80),1,true), new EmptyBorder(8,12,8,12)));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE,54));
        JLabel lbl = new JLabel(label.toUpperCase()); lbl.setFont(new Font("Segoe UI",Font.BOLD,8)); lbl.setForeground(Theme.MUTED);
        val.setFont(new Font("JetBrains Mono",Font.BOLD,16)); val.setForeground(c);
        p.add(lbl); p.add(val); return p;
    }

    private JPanel labeledField(String lbl, JComponent field) {
        JPanel p = new JPanel(); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS)); p.setOpaque(false);
        JLabel l = new JLabel(lbl.toUpperCase()); l.setFont(new Font("Segoe UI",Font.BOLD,9)); l.setForeground(Theme.MUTED);
        p.add(l); p.add(Box.createVerticalStrut(3)); p.add(field); return p;
    }

    private int parseInt(String s, int def) { try{return Integer.parseInt(s.trim());}catch(Exception e){return def;} }
}
