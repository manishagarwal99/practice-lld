package org.example.unix_find;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UnionFind1 {
    public static void main(String[] args) {
        FileSearch s = new FileSearch();
        s.registerCriteria(3, new NameContainsSearchStrategy());

        s.putFile("/data/pics/photoA.jpg", 4);
        s.putFile("/data/pics/movie.mp4", 12);
        s.putFile("/work/docs/readme.md", 1);
        s.putFile("/work/docs/report.xml", 7);

// Update (overwrite)
        s.putFile("/data/pics/photoA.jpg", 9);

// Search 1: files > 8MB under /data
        System.out.println(s.search(1, "/data", "8"));
// Output: ["/data/pics/movie.mp4", "/data/pics/photoA.jpg"]

// Search 2: files with ".xml" under /work
        System.out.println(s.search(2, "/work", ".xml"));
// Output: ["/work/docs/report.xml"]
    }
}

interface SearchStrategy {
    List<String> search(Map<String, Integer> files, String dirPath, String args);
}

// -------------------- Strategy 1: Size Filter --------------------
class SizeSearchStrategy implements SearchStrategy {
    @Override
    public List<String> search(Map<String, Integer> files, String dirPath, String args) {
        int minSize = Integer.parseInt(args);
        List<String> result = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : files.entrySet()) {
            String path = entry.getKey();
            int size = entry.getValue();
            if (isUnderDirectory(path, dirPath) && size > minSize) {
                result.add(path);
            }
        }
        Collections.sort(result);
        return result;
    }

    private boolean isUnderDirectory(String path, String dirPath) {
        return path.equals(dirPath) || path.startsWith(dirPath + "/");
    }
}

// -------------------- Strategy 2: Extension Filter --------------------
class ExtensionSearchStrategy implements SearchStrategy {
    @Override
    public List<String> search(Map<String, Integer> files, String dirPath, String args) {
        List<String> result = new ArrayList<>();
        for (String path : files.keySet()) {
            if (isUnderDirectory(path, dirPath) && path.endsWith(args)) {
                result.add(path);
            }
        }
        Collections.sort(result);
        return result;
    }

    private boolean isUnderDirectory(String path, String dirPath) {
        return path.equals(dirPath) || path.startsWith(dirPath + "/");
    }
}

class NameContainsSearchStrategy implements SearchStrategy {
    @Override
    public List<String> search(Map<String, Integer> files, String dirPath, String args) {
        List<String> result = new ArrayList<>();
        for (String path : files.keySet()) {
            if (path.startsWith(dirPath + "/") && path.contains(args)) {
                result.add(path);
            }
        }
        Collections.sort(result);
        return result;
    }
}

// -------------------- Main Class --------------------
class FileSearch {
    private final Map<String, Integer> files = new HashMap<>();
    private final Map<Integer, SearchStrategy> strategies = new HashMap<>();

    public FileSearch() {
        // Register default search criteria
        strategies.put(1, new SizeSearchStrategy());
        strategies.put(2, new ExtensionSearchStrategy());
    }

    public void putFile(String path, int sizeMb) {
        files.put(path, sizeMb);
    }

    public List<String> search(int searchCriteriaId, String dirPath, String args) {
        SearchStrategy strategy = strategies.get(searchCriteriaId);
        if (strategy == null) {
            throw new IllegalArgumentException("Unknown search criteria ID: " + searchCriteriaId);
        }
        return strategy.search(files, dirPath, args);
    }

    // Optional: allow adding new criteria dynamically
    public void registerCriteria(int id, SearchStrategy strategy) {
        strategies.put(id, strategy);
    }
}

