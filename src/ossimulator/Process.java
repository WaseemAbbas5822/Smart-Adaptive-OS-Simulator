package ossimulator;

public class Process {
    public String pid;
    public int    arrivalTime;
    public int    burstTime;
    public int    priority;
    public String type; // CPU | IO | Mixed

    // Results (set after scheduling)
    public int completionTime;
    public int turnaroundTime;
    public int waitingTime;
    public int responseTime;
    public int remaining; // used during RR

    public Process(String pid, int at, int bt, int pr, String type) {
        this.pid = pid; this.arrivalTime = at; this.burstTime = bt;
        this.priority = pr; this.type = type;
        this.remaining = bt;
    }

    public Process copy() {
        return new Process(pid, arrivalTime, burstTime, priority, type);
    }
}
