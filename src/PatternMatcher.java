import java.util.*;

public class PatternMatcher {
    private Map<String, Map<String, String>> geneMarkers; // gene -> marker -> genotype

    public PatternMatcher(Map<String, Map<String, String>> markers) {
        this.geneMarkers = markers;
    }

    public Map<String, String> detectGenotypes(String dnaSeq) {
        Map<String, String> genotypes = new HashMap<>();

        for (String gene : geneMarkers.keySet()) {
            Map<String, String> markers = geneMarkers.get(gene);
            String bestGenotype = null;
            int bestScore = Integer.MAX_VALUE;

            for (String marker : markers.keySet()) {
                String genotype = markers.get(marker);

                // Try all 4 algorithms, take first success
                if (boyerMoore(dnaSeq, marker) != -1 ||
                    kmp(dnaSeq, marker) != -1 ||
                    regexMatch(dnaSeq, marker) ||
                    approximateMatch(dnaSeq, marker, 1)) {
                    bestGenotype = genotype;
                    break;
                }
            }

            genotypes.put(gene, bestGenotype != null ? bestGenotype : getFallback(gene));
        }

        return genotypes;
    }

    private String getFallback(String gene) {
        return gene.equals("CYP2C9") ? "*1/*1" : "G/G";
    }

    // Boyer-Moore
    private int boyerMoore(String text, String pattern) {
        if (pattern.length() == 0) return 0;
        int n = text.length();
        int m = pattern.length();
        int[] badChar = new int[256];
        Arrays.fill(badChar, -1);
        for (int i = 0; i < m; i++) {
            badChar[(int) pattern.charAt(i)] = i;
        }
        int s = 0;
        while (s <= n - m) {
            int j = m - 1;
            while (j >= 0 && pattern.charAt(j) == text.charAt(s + j)) j--;
            if (j < 0) return s;
            s += Math.max(1, j - badChar[(int) text.charAt(s + j)]);
        }
        return -1;
    }

    // KMP
    private int kmp(String text, String pattern) {
        int n = text.length();
        int m = pattern.length();
        if (m == 0) return 0;
        int[] lps = new int[m];
        int len = 0;
        lps[0] = 0;
        int i = 1;
        while (i < m) {
            if (pattern.charAt(i) == pattern.charAt(len)) {
                len++;
                lps[i] = len;
                i++;
            } else {
                if (len != 0) {
                    len = lps[len - 1];
                } else {
                    lps[i] = 0;
                    i++;
                }
            }
        }
        i = 0;
        len = 0;
        while (i < n) {
            if (pattern.charAt(len) == text.charAt(i)) {
                len++;
                i++;
            }
            if (len == m) {
                return i - len;
            } else if (i < n && pattern.charAt(len) != text.charAt(i)) {
                if (len != 0) {
                    len = lps[len - 1];
                } else {
                    i++;
                }
            }
        }
        return -1;
    }

    // Regex (simple contains)
    private boolean regexMatch(String text, String pattern) {
        return text.contains(pattern);
    }

    // Hamming distance <= maxMismatch
    private boolean approximateMatch(String text, String pattern, int maxMismatch) {
        int n = text.length();
        int m = pattern.length();
        for (int i = 0; i <= n - m; i++) {
            int mismatch = 0;
            for (int j = 0; j < m; j++) {
                if (text.charAt(i + j) != pattern.charAt(j)) {
                    mismatch++;
                    if (mismatch > maxMismatch) break;
                }
            }
            if (mismatch <= maxMismatch) return true;
        }
        return false;
    }
}

