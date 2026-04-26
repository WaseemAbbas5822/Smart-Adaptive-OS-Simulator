package ossimulator;

import java.util.*;

public class PageReplacement {

    public static class Step {
        public int page;
        public int[] memory;
        public boolean fault;
        public int replaced = -1;
    }

    public static class Result {
        public int faults, hits;
        public List<Step> trace = new ArrayList<>();
        public double hitRate(){ return trace.isEmpty() ? 0 : (hits*100.0/trace.size()); }
    }

    public static Result run(int[] pages, int frames, String algo) {
        Result r = new Result();
        List<Integer> memory = new ArrayList<>();
        LinkedList<Integer> fifoQueue = new LinkedList<>();

        for (int i = 0; i < pages.length; i++) {
            int page = pages[i];
            Step s = new Step();
            s.page = page;

            if (memory.contains(page)) {
                r.hits++;
                s.fault = false;
                if ("LRU".equals(algo)) { memory.remove((Integer)page); memory.add(page); }
            } else {
                r.faults++;
                s.fault = true;
                if (memory.size() < frames) {
                    memory.add(page);
                    fifoQueue.add(page);
                } else {
                    int victim;
                    if ("Optimal".equals(algo)) {
                        int farthest = -1, replaceIdx = -1;
                        for (int m = 0; m < memory.size(); m++) {
                            int next = -1;
                            for (int j = i+1; j < pages.length; j++) {
                                if (pages[j] == memory.get(m)) { next=j; break; }
                            }
                            if (next == -1) { replaceIdx=m; break; }
                            if (next > farthest) { farthest=next; replaceIdx=m; }
                        }
                        victim = memory.get(replaceIdx);
                        memory.remove(replaceIdx);
                        fifoQueue.remove((Integer)victim);
                    } else { // FIFO / LRU (LRU uses front of list)
                        if ("LRU".equals(algo)) {
                            victim = memory.get(0);
                            memory.remove(0);
                        } else {
                            victim = fifoQueue.poll();
                            memory.remove((Integer)victim);
                        }
                    }
                    memory.add(page);
                    fifoQueue.add(page);
                    s.replaced = victim;
                }
            }
            s.memory = new int[frames];
            Arrays.fill(s.memory, -1);
            for (int k = 0; k < memory.size(); k++) s.memory[k] = memory.get(k);
            r.trace.add(s);
        }
        return r;
    }
}
