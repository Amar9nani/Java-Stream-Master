import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * ConcurrencyRiskDetector identifies signs of thread contention and
 * resource exhaustion that are typical in enterprise Java API environments.
 *
 * Engineering context:
 * In Spring Boot / Jakarta EE style applications, thread pools (e.g., Tomcat's
 * executor) have a fixed capacity. When many concurrent requests hit slow
 * downstream services (database, external APIs), threads pile up waiting,
 * causing cascading slowdowns or full thread pool exhaustion.
 *
 * This detector uses response time clustering to infer likely thread contention
 * without requiring direct JVM thread dump access.
 */
public class ConcurrencyRiskDetector {

    // If more than 40% of calls to an endpoint are slow, it suggests thread queuing
    private static final double CONTENTION_RATIO_THRESHOLD = 0.40;

    // Slowness proxy threshold for contention detection
    private static final long CONTENTION_RESPONSE_THRESHOLD_MS = 800;

    // If any endpoint has more than 20 calls clustered as slow, flag it
    private static final long CONTENTION_VOLUME_THRESHOLD = 20;

    private final List<ApiLog> logs;

    public ConcurrencyRiskDetector(List<ApiLog> logs) {
        this.logs = logs;
    }

    /**
     * Detects thread contention risk by analyzing slow call ratios per endpoint.
     *
     * High slow-call ratios combined with high volume suggest that threads are
     * queuing behind blocked I/O or holding synchronized locks too long.
     *
     * Detection logic:
     * 1. Group logs by API endpoint
     * 2. For each endpoint, compute the ratio of slow calls
     * 3. Flag endpoints where both the ratio and volume exceed thresholds
     */
    public void detectThreadContention() {
        System.out.println("\n--- Concurrency Risk Detection ---");

        Map<String, List<ApiLog>> byApi = logs.stream()
                .collect(Collectors.groupingBy(ApiLog::getApiName));

        long risksFound = byApi.entrySet().stream()
                .filter(entry -> {
                    List<ApiLog> apiLogs = entry.getValue();
                    long slowCalls = apiLogs.stream()
                            .filter(l -> l.getResponseTime() > CONTENTION_RESPONSE_THRESHOLD_MS)
                            .count();
                    long total = apiLogs.size();
                    double ratio = (double) slowCalls / total;
                    return ratio > CONTENTION_RATIO_THRESHOLD && slowCalls > CONTENTION_VOLUME_THRESHOLD;
                })
                .peek(entry -> {
                    List<ApiLog> apiLogs = entry.getValue();
                    long slowCalls = apiLogs.stream()
                            .filter(l -> l.getResponseTime() > CONTENTION_RESPONSE_THRESHOLD_MS)
                            .count();
                    long total = apiLogs.size();
                    double ratio = (double) slowCalls / total;

                    System.out.printf(
                            "  [RISK]  %-30s slow call ratio: %.1f%% (%d/%d) — possible thread contention%n",
                            entry.getKey(), ratio * 100, slowCalls, total);
                })
                .count();

        if (risksFound == 0) {
            System.out.println("  No thread contention patterns detected.");
        }

        // Additional context: max response time seen across all APIs
        long maxResponseTime = logs.stream()
                .mapToLong(ApiLog::getResponseTime)
                .max()
                .orElse(0);
        System.out.printf("  Peak response time in window: %d ms%n", maxResponseTime);

        // Estimate concurrency pressure: calls with response > 1500ms
        long heavyCalls = logs.stream()
                .filter(l -> l.getResponseTime() > 1500)
                .count();
        System.out.printf("  Heavy calls (>1500ms): %d of %d total%n",
                heavyCalls, logs.size());
    }
}
