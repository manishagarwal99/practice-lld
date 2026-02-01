package org.example.unix_find;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class UnionFind2 {
    public static void main(String[] args) {
        FileFinder f = new FileFinder();

        f.addFile("/app/logs/a.log", 6);
        f.addFile("/app/logs/b.log", 4);
        f.addFile("/app/logs/c.log", 9);
        f.addFile("/app/logs/archive/old.log.bak", 1);
        f.addFile("/app/logs/archive/rare.bak", 9);
        f.addFile("/app/logs/tmp/t1.log", 50);

        String r1 = "1,/app/logs,5";     // >5 MB
        String r2 = "2,/app/logs,.log";  // .log
        String r3 = "2,/app/logs,.bak";  // .bak
        String r4 = "1,/app/logs/tmp,0"; // >0 MB under tmp

        List<String> result = f.runQuery(
            Arrays.asList(r1, r2, r3, r4),
            Arrays.asList("AND", "OR", "AND NOT")
        );

        System.out.println(result);
// Output:
// ["/app/logs/a.log", "/app/logs/archive/old.log.bak", "/app/logs/archive/rare.bak", "/app/logs/c.log"]
    }
}

// =========================================================
// STRATEGY PATTERN (for search rules)
// =========================================================
interface SearchStrategy2 {
    Set<String> search(Map<String, Integer> files, String dirPath, String arg);
}

class SizeSearchStrategy2 implements SearchStrategy2 {
    @Override
    public Set<String> search(Map<String, Integer> files, String dirPath, String arg) {
        int minSize = Integer.parseInt(arg);
        Set<String> result = new HashSet<>();
        for (Map.Entry<String, Integer> e : files.entrySet()) {
            String path = e.getKey();
            int size = e.getValue();
            if (isUnderDir(path, dirPath) && size > minSize) {
                result.add(path);
            }
        }
        return result;
    }

    private boolean isUnderDir(String path, String dir) {
        return path.equals(dir) || path.startsWith(dir + "/");
    }
}

class ExtensionSearchStrategy2 implements SearchStrategy2 {
    @Override
    public Set<String> search(Map<String, Integer> files, String dirPath, String arg) {
        Set<String> result = new HashSet<>();
        for (String path : files.keySet()) {
            if (isUnderDir(path, dirPath) && path.endsWith(arg)) {
                result.add(path);
            }
        }
        return result;
    }

    private boolean isUnderDir(String path, String dir) {
        return path.equals(dir) || path.startsWith(dir + "/");
    }
}

// =========================================================
// SPECIFICATION PATTERN (for combining sets)
// =========================================================
interface BooleanSpecification {
    Set<String> apply(Set<String> left, Set<String> right);
}

class AndSpec implements BooleanSpecification {
    @Override
    public Set<String> apply(Set<String> left, Set<String> right) {
        Set<String> res = new HashSet<>(left);
        res.retainAll(right);
        return res;
    }
}

class OrSpec implements BooleanSpecification {
    @Override
    public Set<String> apply(Set<String> left, Set<String> right) {
        Set<String> res = new HashSet<>(left);
        res.addAll(right);
        return res;
    }
}

class AndNotSpec implements BooleanSpecification {
    @Override
    public Set<String> apply(Set<String> left, Set<String> right) {
        Set<String> res = new HashSet<>(left);
        res.removeAll(right);
        return res;
    }
}

// =========================================================
// MAIN CLASS
// =========================================================
class FileFinder {
    private final Map<String, Integer> files = new HashMap<>();
    private final Map<Integer, SearchStrategy2> strategies = new HashMap<>();
    private final Map<String, BooleanSpecification> boolOps = new HashMap<>();

    public FileFinder() {
        // Register initial search strategies
        strategies.put(1, new SizeSearchStrategy2());
        strategies.put(2, new ExtensionSearchStrategy2());

        // Register boolean operators
        boolOps.put("AND", new AndSpec());
        boolOps.put("OR", new OrSpec());
        boolOps.put("AND NOT", new AndNotSpec());
    }

    public void addFile(String path, int sizeMb) {
        files.put(path, sizeMb);
    }

    public List<String> runQuery(List<String> rules, List<String> ops) {
        if (rules.isEmpty()) return List.of();

        // Step 1: Evaluate each rule into a set
        List<Set<String>> ruleResults = new ArrayList<>();
        for (String rule : rules) {
            ruleResults.add(evaluateRule(rule));
        }

        // Step 2: Sequentially apply boolean operators (left-to-right)
        Set<String> current = ruleResults.get(0);
        for (int i = 0; i < ops.size(); i++) {
            String op = ops.get(i);
            Set<String> right = ruleResults.get(i + 1);
            BooleanSpecification spec = boolOps.get(op);
            if (spec == null) throw new IllegalArgumentException("Unknown op: " + op);
            current = spec.apply(current, right);
        }

        // Step 3: Sort and return unique results
        List<String> sorted = new ArrayList<>(current);
        Collections.sort(sorted);
        return sorted;
    }

    private Set<String> evaluateRule(String ruleString) {
        String[] parts = ruleString.split(",", 3);
        int ruleId = Integer.parseInt(parts[0]);
        String dir = parts[1];
        String arg = parts[2];

        SearchStrategy2 strategy = strategies.get(ruleId);
        if (strategy == null)
            throw new IllegalArgumentException("Unknown rule id: " + ruleId);
        return strategy.search(files, dir, arg);
    }

    // For extensibility: register new rule or operator
    public void registerRule(int id, SearchStrategy2 strategy) {
        strategies.put(id, strategy);
    }

    public void registerBooleanOp(String name, BooleanSpecification spec) {
        boolOps.put(name, spec);
    }
}
