import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * ApiAnalyzer is the core analysis engine for the reliability platform.
 *
 * It uses Java Streams to process large volumes of API logs efficiently,
 * identifying performance bottlenecks, error-prone endpoints, and suspicious
 * usage patterns.
 *
 * Engineering rationale:
 * - Java Streams allow lazy, parallelizable data processing over log collections
 * - Grouping by apiName allows per-endpoint aggregate analysis
 * - Threshold-based flagging mirrors real SLO (Service Level Objective) breach detection
 */
public class ApiAnalyzer {

    // SLO threshold: any API responding above 1000ms is considered degraded
    private static final long SLOW_API_THRESHOLD_MS = 1000;

    // A failure rate above 10% on any endpoint triggers an alert
    private static final double ERROR_RATE_THRESHOLD = 0.10;

    // Any single user making more than 15 calls in a log window is a spike candidate
    private static final long USER_SPIKE_THRESHOLD = 15;

    private final List<ApiLog> logs;

    public ApiAnalyzer(List<ApiLog> logs) {
        this.logs = logs;
    }

    /**
     * Detects APIs with average response time exceeding the SLO threshold.
     *
     * Groups logs by API name, computes per-endpoint average response time,
     * and filters those that breach the latency SLO.
     */
    public void analyzeSlowApis() {
        System.out.println("\n--- API Performance Analysis ---");

        Map<String, Double> avgResponseTimes = logs.stream()
                .collect(Collectors.groupingBy(
                        ApiLog::getApiName,
                        Collectors.averagingLong(ApiLog::getResponseTime)
                ));

        long slowCount = avgResponseTimes.entrySet().stream()
                .filter(entry -> entry.getValue() > SLOW_API_THRESHOLD_MS)
                .peek(entry -> System.out.printf(
                        "  [SLOW] %-30s avg response: %.0f ms (threshold: %d ms)%n",
                        entry.getKey(), entry.getValue(), SLOW_API_THRESHOLD_MS))
                .count();

        if (slowCount == 0) {
            System.out.println("  All APIs are within latency SLO.");
        }

        // Also print overall average for context
        double overallAvg = logs.stream()
                .mapToLong(ApiLog::getResponseTime)
                .average()
                .orElse(0);
        System.out.printf("  Overall average response time: %.0f ms%n", overallAvg);
    }

    /**
     * Computes per-endpoint error rates using HTTP 5xx and 4xx codes.
     *
     * In real systems, 5xx codes typically indicate server-side bugs or
     * infrastructure failures, while 4xx often indicates integration contract
     * mismatches or authentication issues. Both are tracked separately.
     */
    public void analyzeErrorRates() {
        System.out.println("\n--- Failure Rate Analysis ---");

        Map<String, List<ApiLog>> byApi = logs.stream()
                .collect(Collectors.groupingBy(ApiLog::getApiName));

        byApi.entrySet().stream()
                .forEach(entry -> {
                    String api = entry.getKey();
                    List<ApiLog> apiLogs = entry.getValue();
                    long total = apiLogs.size();
                    long errors = apiLogs.stream()
                            .filter(l -> l.getStatusCode() >= 400)
                            .count();
                    long serverErrors = apiLogs.stream()
                            .filter(l -> l.getStatusCode() >= 500)
                            .count();

                    double errorRate = (double) errors / total;

                    if (errorRate > ERROR_RATE_THRESHOLD) {
                        System.out.printf(
                                "  [ALERT] %-30s error rate: %.1f%% (%d/%d calls) | 5xx: %d%n",
                                api, errorRate * 100, errors, total, serverErrors);
                    } else {
                        System.out.printf(
                                "  [OK]    %-30s error rate: %.1f%% (%d/%d calls)%n",
                                api, errorRate * 100, errors, total);
                    }
                });
    }

    /**
     * Detects user-level request spikes that could indicate:
     * - Runaway client-side retry loops
     * - Credential abuse or API scraping
     * - Misconfigured polling intervals in consumer services
     */
    public void detectUserSpikes() {
        System.out.println("\n--- Suspicious User Request Spikes ---");

        Map<String, Long> requestsPerUser = logs.stream()
                .collect(Collectors.groupingBy(ApiLog::getUserId, Collectors.counting()));

        long spikesFound = requestsPerUser.entrySet().stream()
                .filter(entry -> entry.getValue() > USER_SPIKE_THRESHOLD)
                .peek(entry -> System.out.printf(
                        "  [SPIKE] User %-12s made %d requests (threshold: %d)%n",
                        entry.getKey(), entry.getValue(), USER_SPIKE_THRESHOLD))
                .count();

        if (spikesFound == 0) {
            System.out.println("  No abnormal user request spikes detected.");
        }

        System.out.printf("  Total unique users in window: %d%n",
                requestsPerUser.size());
    }
}
