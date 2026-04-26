package ossimulator;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class PCBPanel extends JPanel {

    private DefaultTableModel pcbModel;
    private DefaultTableModel tcbModel;

    public PCBPanel() {
        setBackground(Theme.BG);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(20,20,20,20));

        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBackground(Theme.BG);

        // PCB card
        JPanel pcbCard = UI.card("Process Control Block (PCB)", "Data Structure");
        pcbCard.setAlignmentX(0);
        JLabel desc = UI.label("PCB stores all information about a process — state, registers, memory, I/O, and scheduling data.", Theme.BODY, Theme.MUTED2);
        desc.setBorder(new EmptyBorder(0,0,10,0));
        pcbCard.add(desc);
        pcbModel = new DefaultTableModel(new String[]{"PID","State","PC","Priority","Burst","Arrival","CPU Used","Base Addr","Type"},0){
            public boolean isCellEditable(int r,int c){return false;}
        };
        JTable pcbTable = UI.styledTable(new String[]{});
        pcbTable.setModel(pcbModel);
        stylePCBTable(pcbTable);
        JScrollPane sp = UI.scroll(pcbTable); sp.setPreferredSize(new Dimension(700,160));
        sp.setMaximumSize(new Dimension(Integer.MAX_VALUE,160)); sp.setAlignmentX(0);
        pcbCard.add(sp);
        inner.add(pcbCard);
        inner.add(Box.createVerticalStrut(16));

        // TCB card
        JPanel tcbCard = UI.card("Thread Control Block (TCB)", "Thread Management");
        tcbCard.setAlignmentX(0);
        JLabel desc2 = UI.label("TCB stores thread-specific data — thread ID, parent PID, stack pointer, saved registers, sync object.", Theme.BODY, Theme.MUTED2);
        desc2.setBorder(new EmptyBorder(0,0,10,0));
        tcbCard.add(desc2);
        tcbModel = new DefaultTableModel(new String[]{"TID","Parent PID","State","Stack Ptr","Registers","Priority","CPU Time","Sync Object"},0){
            public boolean isCellEditable(int r,int c){return false;}
        };
        JTable tcbTable = UI.styledTable(new String[]{});
        tcbTable.setModel(tcbModel);
        JScrollPane sp2 = UI.scroll(tcbTable); sp2.setPreferredSize(new Dimension(700,160));
        sp2.setMaximumSize(new Dimension(Integer.MAX_VALUE,160)); sp2.setAlignmentX(0);
        tcbCard.add(sp2);
        inner.add(tcbCard);
        inner.add(Box.createVerticalStrut(16));

        // Info card
        JPanel infoCard = UI.card("PCB vs TCB Comparison", "Theory");
        infoCard.setAlignmentX(0);
        String[][] rows = {
            {"PCB (Process)","One per process","PID, state, memory map, file handles, priority","Heavy — full process isolation"},
            {"TCB (Thread)", "One per thread",  "TID, parent PID, stack, registers, sync objects","Light — shared process memory space"}
        };
        DefaultTableModel infoModel = new DefaultTableModel(new String[]{"Structure","Instances","Fields","Overhead"},0){
            public boolean isCellEditable(int r,int c){return false;}
        };
        for(String[] row:rows) infoModel.addRow(row);
        JTable infoTable = UI.styledTable(new String[]{});
        infoTable.setModel(infoModel);
        JScrollPane sp3 = UI.scroll(infoTable); sp3.setPreferredSize(new Dimension(700,80));
        sp3.setMaximumSize(new Dimension(Integer.MAX_VALUE,80)); sp3.setAlignmentX(0);
        infoCard.add(sp3);
        inner.add(infoCard);

        add(UI.scroll(inner), BorderLayout.CENTER);

        // load placeholder data
        loadPlaceholder();
    }

    private void stylePCBTable(JTable t) {
        t.getColumnModel().getColumn(0).setCellRenderer(new DefaultTableCellRenderer(){
            public Component getTableCellRendererComponent(JTable tb,Object v,boolean s,boolean f,int r,int c){
                super.getTableCellRendererComponent(tb,v,s,f,r,c);
                setForeground(Theme.ACCENT); setBackground(s?Theme.SURFACE3:Theme.SURFACE);
                setFont(new Font("JetBrains Mono",Font.BOLD,12));
                return this;
            }
        });
    }

    public void refresh(List<Process> processes, ScheduleResult result) {
        pcbModel.setRowCount(0);
        tcbModel.setRowCount(0);
        int[] bases = {0x1000,0x2000,0x3000,0x4000,0x5000,0x6000};
        String[] syncObjs = {"mutex_0","semaphore_1","mutex_1","none"};
        String[] tStates  = {"Running","Blocked","Waiting","Ready"};
        for (int i=0; i<processes.size(); i++) {
            Process p = processes.get(i);
            Process res = null;
            if (result!=null) for(Process rp:result.results) if(rp.pid.equals(p.pid)){res=rp;break;}
            String state = res!=null?"Terminated":"Ready";
            String pc = res!=null ? String.format("0x%X",(bases[i%bases.length]+res.burstTime*4)) : String.format("0x%X",bases[i%bases.length]);
            String baseAddr = String.format("0x%X", bases[i%bases.length]);
            pcbModel.addRow(new Object[]{p.pid, state, pc, p.priority, p.burstTime+" ms", p.arrivalTime+" ms", (res!=null?p.burstTime:0)+" ms", baseAddr, p.type});

            String tState = tStates[i%tStates.length];
            String sp = String.format("0xF%X",(0xFF00-i*0x100));
            tcbModel.addRow(new Object[]{"T"+(i+1), p.pid, tState, sp, "R0-R7 saved", p.priority, (i*3)+" ms", syncObjs[i%syncObjs.length]});
        }
    }

    private void loadPlaceholder() {
        pcbModel.addRow(new Object[]{"–","–","–","–","–","–","–","–","–"});
        tcbModel.addRow(new Object[]{"–","–","–","–","–","–","–","–"});
    }
}
