import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.stream.Collectors;

/**
 * MemoryLeakDetector analyzes heap memory usage patterns embedded in API logs
 * to identify potential memory leaks before they cause OutOfMemoryErrors in production.
 *
 * Engineering context:
 * Memory leaks in Java APIs are typically caused by:
 * - Unbounded caches that never evict entries (e.g., HashMap used as session store)
 * - Listeners / callbacks registered but never removed
 * - Connection pool objects not released after use
 * - Large response payloads accumulated in-memory (e.g., streaming results buffered fully)
 *
 * This detector looks for endpoints where memory consumption is consistently
 * high or growing relative to other endpoints, simulating what a heap profiler
 * would surface in a real APM (Application Performance Management) tool.
 */
public class MemoryLeakDetector {

    // Endpoints consuming more than 150MB avg heap are flagged as leak candidates
    private static final long MEMORY_LEAK_THRESHOLD_BYTES = 150L * 1024 * 1024;

    // If an endpoint's memory usage is more than 2x the cluster average, it's suspicious
    private static final double MEMORY_RATIO_ALERT = 2.0;

    private final List<ApiLog> logs;

    public MemoryLeakDetector(List<ApiLog> logs) {
        this.logs = logs;
    }

    /**
     * Detects memory growth patterns by comparing per-endpoint heap usage
     * against overall cluster averages.
     *
     * Strategy:
     * 1. Compute the overall average memory usage as a baseline
     * 2. Group logs by endpoint and compute per-endpoint average memory
     * 3. Flag endpoints that both exceed the absolute threshold AND the
     *    relative ratio threshold against the cluster baseline
     */
    public void detectMemoryGrowthPatterns() {
        System.out.println("\n--- Memory Leak Indicators ---");

        // Baseline: overall average memory across all log entries
        OptionalDouble overallAvgOpt = logs.stream()
                .mapToLong(ApiLog::getMemoryUsage)
                .average();

        double overallAvg = overallAvgOpt.orElse(0);

        System.out.printf("  Cluster baseline avg memory: %.1f MB%n",
                overallAvg / (1024.0 * 1024.0));

        // Per-endpoint memory analysis
        Map<String, Double> avgMemoryPerApi = logs.stream()
                .collect(Collectors.groupingBy(
                        ApiLog::getApiName,
                        Collectors.averagingLong(ApiLog::getMemoryUsage)
                ));

        long leaksFound = avgMemoryPerApi.entrySet().stream()
                .filter(entry -> {
                    double apiMem = entry.getValue();
                    return apiMem > MEMORY_LEAK_THRESHOLD_BYTES
                            && (apiMem / overallAvg) > MEMORY_RATIO_ALERT;
                })
                .peek(entry -> {
                    double apiMem = entry.getValue();
                    double ratio = apiMem / overallAvg;
                    System.out.printf(
                            "  [LEAK?] %-30s avg memory: %.1f MB (%.1fx cluster avg) — investigate heap retention%n",
                            entry.getKey(), apiMem / (1024.0 * 1024.0), ratio);
                })
                .count();

        if (leaksFound == 0) {
            System.out.println("  No significant memory growth patterns detected.");
        }

        // Peak memory across all calls — useful for sizing heap alerts
        long peakMemory = logs.stream()
                .mapToLong(ApiLog::getMemoryUsage)
                .max()
                .orElse(0);
        System.out.printf("  Peak memory snapshot: %.1f MB%n",
                peakMemory / (1024.0 * 1024.0));

        // Count calls with very high memory usage (>200MB) — signs of unbounded accumulation
        long highMemoryCalls = logs.stream()
                .filter(l -> l.getMemoryUsage() > 200L * 1024 * 1024)
                .count();
        System.out.printf("  Calls with memory >200MB: %d%n", highMemoryCalls);
    }
}
