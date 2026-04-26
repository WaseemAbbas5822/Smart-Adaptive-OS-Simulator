package ossimulator;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;

public class UI {

    public static JPanel card(String title, String tag) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Theme.SURFACE);
        p.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(Theme.BORDER, 1, true),
            new EmptyBorder(18, 20, 18, 20)
        ));
        if (title != null) {
            JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
            header.setOpaque(false);
            JLabel lbl = new JLabel(title);
            lbl.setFont(Theme.TITLE); lbl.setForeground(Theme.TEXT);
            header.add(lbl);
            if (tag != null) {
                JLabel tl = new JLabel(tag);
                tl.setFont(Theme.SMALL); tl.setForeground(Theme.ACCENT);
                tl.setBorder(new EmptyBorder(1,6,1,6));
                tl.setOpaque(true); tl.setBackground(new Color(0x4ade80,true));
                header.add(tl);
            }
            header.setAlignmentX(0);
            p.add(header);
            p.add(Box.createVerticalStrut(14));
        }
        return p;
    }

    public static JButton primaryBtn(String text) {
        JButton b = new JButton(text);
        b.setBackground(Theme.ACCENT); b.setForeground(new Color(0x0a1a0f));
        b.setFont(Theme.BODY_B); b.setFocusPainted(false); b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(8, 16, 8, 16));
        return b;
    }

    public static JButton secondaryBtn(String text) {
        JButton b = new JButton(text);
        b.setBackground(Theme.SURFACE2); b.setForeground(Theme.MUTED2);
        b.setFont(Theme.BODY); b.setFocusPainted(false);
        b.setBorder(new LineBorder(Theme.BORDER, 1, true));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createCompoundBorder(new LineBorder(Theme.BORDER,1,true), new EmptyBorder(7,14,7,14)));
        return b;
    }

    public static JButton dangerBtn(String text) {
        JButton b = new JButton(text);
        b.setBackground(new Color(0x1a0a0a)); b.setForeground(Theme.DANGER);
        b.setFont(Theme.BODY); b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(0xf87171,true),1,true), new EmptyBorder(7,14,7,14)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton purpleBtn(String text) {
        JButton b = new JButton(text);
        b.setBackground(new Color(0x120a1a)); b.setForeground(Theme.PURPLE);
        b.setFont(Theme.BODY); b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(0xa78bfa,true),1,true), new EmptyBorder(7,14,7,14)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton warningBtn(String text) {
        JButton b = new JButton(text);
        b.setBackground(new Color(0x1a140a)); b.setForeground(Theme.WARNING);
        b.setFont(Theme.BODY); b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(0xfbbf24,true),1,true), new EmptyBorder(7,14,7,14)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JTextField field(String val, int cols) {
        JTextField f = new JTextField(val, cols);
        f.setBackground(Theme.SURFACE2); f.setForeground(Theme.TEXT);
        f.setCaretColor(Theme.TEXT); f.setFont(Theme.MONO);
        f.setBorder(BorderFactory.createCompoundBorder(new LineBorder(Theme.BORDER,1,true), new EmptyBorder(6,10,6,10)));
        return f;
    }

    public static JComboBox<String> combo(String[] items) {
        JComboBox<String> c = new JComboBox<>(items);
        c.setBackground(Theme.SURFACE2); c.setForeground(Theme.TEXT);
        c.setFont(Theme.MONO);
        c.setBorder(new LineBorder(Theme.BORDER, 1, true));
        ((JLabel)c.getRenderer()).setBackground(Theme.SURFACE2);
        return c;
    }

    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text); l.setFont(font); l.setForeground(color); return l;
    }

    public static JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text.toUpperCase());
        l.setFont(new Font("Segoe UI", Font.BOLD, 9));
        l.setForeground(Theme.MUTED);
        l.setBorder(new EmptyBorder(10,20,4,20));
        return l;
    }

    public static JTable styledTable(String[] cols) {
        DefaultTableModel m = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c){ return false; }
        };
        JTable t = new JTable(m);
        t.setBackground(Theme.SURFACE); t.setForeground(Theme.TEXT);
        t.setFont(Theme.MONO_SM); t.setGridColor(Theme.BORDER);
        t.setRowHeight(28); t.setShowGrid(true);
        t.getTableHeader().setBackground(Theme.SURFACE2);
        t.getTableHeader().setForeground(Theme.MUTED);
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 10));
        t.setSelectionBackground(Theme.SURFACE3);
        t.setSelectionForeground(Theme.TEXT);
        return t;
    }

    public static JScrollPane scroll(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBackground(Theme.SURFACE); sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Theme.SURFACE);
        sp.getVerticalScrollBar().setBackground(Theme.SURFACE2);
        sp.getHorizontalScrollBar().setBackground(Theme.SURFACE2);
        return sp;
    }

    public static JPanel metric(String label, String value, Color valueColor) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Theme.SURFACE2);
        p.setBorder(BorderFactory.createCompoundBorder(new LineBorder(Theme.BORDER,1,true), new EmptyBorder(14,16,14,16)));
        JLabel lbl = new JLabel(label.toUpperCase());
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 9));
        lbl.setForeground(Theme.MUTED);
        JLabel val = new JLabel(value);
        val.setFont(new Font("JetBrains Mono", Font.BOLD, 22));
        val.setForeground(valueColor);
        p.add(lbl); p.add(Box.createVerticalStrut(4)); p.add(val);
        return p;
    }

    public static JTextArea logArea() {
        JTextArea a = new JTextArea(6, 40);
        a.setBackground(Theme.SURFACE2); a.setForeground(Theme.MUTED2);
        a.setFont(Theme.MONO_SM); a.setEditable(false);
        a.setBorder(new EmptyBorder(10,12,10,12));
        a.setLineWrap(true); a.setWrapStyleWord(true);
        return a;
    }

    public static void appendLog(JTextArea area, String msg) {
        area.append(msg + "\n");
        area.setCaretPosition(area.getDocument().getLength());
    }
}
