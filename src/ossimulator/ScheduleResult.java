package ossimulator;

import java.util.List;
import java.util.ArrayList;

public class ScheduleResult {
    public static class GanttSeg {
        public String pid; public int start, end;
        public GanttSeg(String pid, int s, int e){ this.pid=pid; start=s; end=e; }
    }

    public List<GanttSeg> gantt    = new ArrayList<>();
    public List<Process>  results  = new ArrayList<>();
    public String         algo;

    public double avgWT()  { return results.stream().mapToInt(p->p.waitingTime).average().orElse(0); }
    public double avgTAT() { return results.stream().mapToInt(p->p.turnaroundTime).average().orElse(0); }
    public double avgRT()  { return results.stream().mapToInt(p->p.responseTime).average().orElse(0); }
}
