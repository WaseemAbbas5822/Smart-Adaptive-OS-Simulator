package ossimulator;

import java.util.*;

public class Scheduler {

    public static ScheduleResult fcfs(List<Process> input) {
        List<Process> ps = sorted(input, Comparator.comparingInt(p -> p.arrivalTime));
        ScheduleResult r = new ScheduleResult(); r.algo = "FCFS";
        int time = 0;
        for (Process p : ps) {
            if (time < p.arrivalTime) { r.gantt.add(new ScheduleResult.GanttSeg("IDLE",time,p.arrivalTime)); time=p.arrivalTime; }
            int start = time; time += p.burstTime;
            Process res = p.copy();
            res.responseTime    = start - p.arrivalTime;
            res.completionTime  = time;
            res.turnaroundTime  = time - p.arrivalTime;
            res.waitingTime     = res.turnaroundTime - p.burstTime;
            r.gantt.add(new ScheduleResult.GanttSeg(p.pid, start, time));
            r.results.add(res);
        }
        return r;
    }

    public static ScheduleResult roundRobin(List<Process> input, int quantum) {
        List<Process> ps = sorted(input, Comparator.comparingInt(p -> p.arrivalTime));
        for (Process p : ps) p.remaining = p.burstTime;
        ScheduleResult r = new ScheduleResult(); r.algo = "Round Robin (Q="+quantum+")";
        int time=0, done=0, added=0; int n=ps.size();
        Queue<Process> queue = new LinkedList<>();
        Map<String,Boolean> started = new HashMap<>();
        Map<String,Process> resultMap = new HashMap<>();
        for (Process p : ps) { Process res = p.copy(); res.remaining=p.burstTime; resultMap.put(p.pid,res); }
        while(added<n && ps.get(added).arrivalTime<=time) queue.add(ps.get(added++));
        while(done<n){
            if(queue.isEmpty()){
                if(added<n){ r.gantt.add(new ScheduleResult.GanttSeg("IDLE",time,ps.get(added).arrivalTime)); time=ps.get(added).arrivalTime; queue.add(ps.get(added++)); while(added<n&&ps.get(added).arrivalTime<=time) queue.add(ps.get(added++)); }
                else break;
            }
            Process cur = queue.poll();
            Process res = resultMap.get(cur.pid);
            if(!started.containsKey(cur.pid)){ res.responseTime=time-cur.arrivalTime; started.put(cur.pid,true); }
            int run=Math.min(quantum,res.remaining);
            r.gantt.add(new ScheduleResult.GanttSeg(cur.pid,time,time+run));
            time+=run; res.remaining-=run;
            while(added<n&&ps.get(added).arrivalTime<=time) queue.add(ps.get(added++));
            if(res.remaining==0){ res.completionTime=time; res.turnaroundTime=time-cur.arrivalTime; res.waitingTime=res.turnaroundTime-cur.burstTime; r.results.add(res); done++; }
            else queue.add(cur);
        }
        return r;
    }

    public static ScheduleResult sjf(List<Process> input) {
        List<Process> ps = sorted(input, Comparator.comparingInt(p -> p.arrivalTime));
        List<Process> done = new ArrayList<>();
        List<Process> rem = new ArrayList<>(ps);
        ScheduleResult r = new ScheduleResult(); r.algo = "SJF";
        int time=0;
        while(!rem.isEmpty()){
            List<Process> avail = new ArrayList<>();
            for(Process p: rem) if(p.arrivalTime<=time) avail.add(p);
            if(avail.isEmpty()){ r.gantt.add(new ScheduleResult.GanttSeg("IDLE",time,rem.get(0).arrivalTime)); time=rem.get(0).arrivalTime; continue; }
            avail.sort(Comparator.comparingInt(p->p.burstTime));
            Process p=avail.get(0); rem.remove(p);
            int start=time; time+=p.burstTime;
            Process res=p.copy(); res.responseTime=start-p.arrivalTime; res.completionTime=time; res.turnaroundTime=time-p.arrivalTime; res.waitingTime=res.turnaroundTime-p.burstTime;
            r.gantt.add(new ScheduleResult.GanttSeg(p.pid,start,time)); r.results.add(res);
        }
        return r;
    }

    public static ScheduleResult priority(List<Process> input) {
        List<Process> ps = sorted(input, Comparator.comparingInt(p -> p.arrivalTime));
        List<Process> rem = new ArrayList<>(ps);
        ScheduleResult r = new ScheduleResult(); r.algo = "Priority";
        int time=0;
        while(!rem.isEmpty()){
            List<Process> avail = new ArrayList<>();
            for(Process p: rem) if(p.arrivalTime<=time) avail.add(p);
            if(avail.isEmpty()){ r.gantt.add(new ScheduleResult.GanttSeg("IDLE",time,rem.get(0).arrivalTime)); time=rem.get(0).arrivalTime; continue; }
            avail.sort(Comparator.comparingInt(p->p.priority));
            Process p=avail.get(0); rem.remove(p);
            int start=time; time+=p.burstTime;
            Process res=p.copy(); res.responseTime=start-p.arrivalTime; res.completionTime=time; res.turnaroundTime=time-p.arrivalTime; res.waitingTime=res.turnaroundTime-p.burstTime;
            r.gantt.add(new ScheduleResult.GanttSeg(p.pid,start,time)); r.results.add(res);
        }
        return r;
    }

    private static List<Process> sorted(List<Process> input, Comparator<Process> cmp){
        List<Process> cp = new ArrayList<>();
        for(Process p: input) cp.add(p.copy());
        cp.sort(cmp); return cp;
    }
}
