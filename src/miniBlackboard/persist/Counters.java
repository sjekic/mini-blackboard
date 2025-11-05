package miniBlackboard.persist;

import java.io.*;
import java.util.*;

public final class Counters {
    private final Map<Character, Integer> map = new HashMap<>();
    public static Counters load(File f) throws IOException {
        Counters c = new Counters();
        if (!f.exists()) return c;
        try(BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split(",", 2);
                if (p.length == 2 && p[0].length() == 1) {
                    c.map.put(p[0].charAt(0), Integer.parseInt(p[1].trim()));
                }
            }
        }
        return c;
    }
    public void save(File f) throws IOException{
        try (PrintWriter pw = new PrintWriter(new FileWriter(f))){
            for(var e: map.entrySet()) pw.println(e.getKey() + "," + e.getValue());
        }
    }
    public int next(char prefix){
        int n = map.getOrDefault(prefix, 0) + 1;
        map.put(prefix, n);
        return n;
    }
}
