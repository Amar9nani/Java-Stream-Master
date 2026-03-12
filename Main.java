import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Main entry point for the Deloitte API Reliability Analyzer.
 *
 * This program simulates an enterprise API observability platform that ingests
 * API log telemetry and produces a structured reliability diagnostic report.
 *
 * In real consulting engagements, such a tool would be integrated with:
 * - AWS CloudWatch, Datadog, or Dynatrace for live log ingestion
 * - Kafka streams for real-time processing at scale
 * - A dashboard layer (Grafana / Kibana) for visualization
 *
 * For this assessment, logs are synthetically generated to reflect realistic
 * enterprise traffic patterns with intentional reliability issues embedded.
 */
public class Main {

    public static void main(String[] args) {
        printHeader();

        // Generate a realistic simulated log dataset
        List<ApiLog> logs = generateSimulatedLogs();

        System.out.printf("%nLog window summary: %d API call records analyzed%n", logs.size());

        // Initialize analysis components with shared log dataset
        ApiAnalyzer analyzer = new ApiAnalyzer(logs);
        ConcurrencyRiskDetector concurrencyDetector = new ConcurrencyRiskDetector(logs);
        MemoryLeakDetector memoryLeakDetector = new MemoryLeakDetector(logs);

        // Run all analysis passes and print results
        analyzer.analyzeSlowApis();
        analyzer.analyzeErrorRates();
        analyzer.detectUserSpikes();
        concurrencyDetector.detectThreadContention();
        memoryLeakDetector.detectMemoryGrowthPatterns();

        printFooter();
    }

    /**
     * Generates a realistic batch of API log entries for analysis.
     *
     * Log data is crafted to simulate:
     * - A mix of healthy and degraded endpoints
     * - One endpoint with a high error rate (/api/payment/process)
     * - One endpoint exhibiting memory growth (/api/report/generate)
     * - One endpoint with high concurrency pressure (/api/inventory/search)
     * - A user (u_009) with an abnormal request spike pattern
     */
    private static List<ApiLog> generateSimulatedLogs() {
        List<ApiLog> logs = new ArrayList<>();
        Random random = new Random(42); // fixed seed for reproducibility

        // Endpoint definitions: [name, baseResponseTime, baseMemoryMB, errorRate]
        String[][] endpoints = {
                {"/api/user/login",           "120",  "45",  "0.03"},
                {"/api/user/profile",         "200",  "50",  "0.02"},
                {"/api/payment/process",      "950",  "80",  "0.25"},
                {"/api/order/create",         "450",  "70",  "0.08"},
                {"/api/order/history",        "380",  "60",  "0.04"},
                {"/api/inventory/search",     "870",  "95",  "0.06"},
                {"/api/notification/send",    "300",  "40",  "0.12"},
                {"/api/report/generate",      "1800", "320", "0.05"},
                {"/api/catalog/list",         "160",  "55",  "0.01"},
                {"/api/analytics/dashboard",  "1100", "180", "0.09"},
        };

        String[] users = {"u_001", "u_002", "u_003", "u_004", "u_005",
                           "u_006", "u_007", "u_008", "u_009", "u_010"};

        for (String[] ep : endpoints) {
            String apiName      = ep[0];
            long baseTime       = Long.parseLong(ep[1]);
            long baseMemMB      = Long.parseLong(ep[2]);
            double errorRate    = Double.parseDouble(ep[3]);

            // Generate 30–60 log entries per endpoint
            int count = 30 + random.nextInt(31);

            for (int i = 0; i < count; i++) {
                // Add variance: ±40% jitter on response time to mimic real traffic
                long responseTime = baseTime + (long)((random.nextDouble() - 0.5) * baseTime * 0.80);
                responseTime = Math.max(10, responseTime);

                // Simulate load spikes on /api/inventory/search (adds contention pressure)
                if (apiName.equals("/api/inventory/search") && i % 4 == 0) {
                    responseTime += 700 + random.nextInt(500);
                }

                // Status code: apply configured error rate
                int statusCode;
                double r = random.nextDouble();
                if (r < errorRate * 0.60) {
                    statusCode = 500;
                } else if (r < errorRate) {
                    statusCode = 400 + (random.nextInt(3) == 0 ? 3 : (random.nextInt(2) == 0 ? 1 : 9));
                } else {
                    statusCode = 200;
                }

                // Memory usage: base + random growth pattern
                long memoryBytes = (baseMemMB * 1024L * 1024L)
                        + (long)(random.nextDouble() * 30 * 1024 * 1024);

                // Simulate memory accumulation on report generation endpoint
                if (apiName.equals("/api/report/generate")) {
                    memoryBytes += (long)(i * 2.5 * 1024 * 1024); // growing allocation
                }

                // Assign users; u_009 gets disproportionately many requests
                String userId;
                if (random.nextDouble() < 0.30) {
                    userId = "u_009"; // spike user
                } else {
                    userId = users[random.nextInt(users.length - 1)]; // normal users
                }

                logs.add(new ApiLog(apiName, responseTime, statusCode, userId, memoryBytes));
            }
        }

        return logs;
    }

    private static void printHeader() {
        System.out.println("=".repeat(65));
        System.out.println("     DELOITTE API RELIABILITY ANALYZER");
        System.out.println("     AI-Inspired Diagnostic Report");
        System.out.println("=".repeat(65));
        System.out.println("  Candidate : Nanduri Venkata Durga Amarnadh");
        System.out.println("  Email     : namarnadh.9@gmail.com");
        System.out.println("  College   : Bharath Institution of Higher Education and Research");
        System.out.println("  Track     : Java & API Development");
        System.out.println("=".repeat(65));
    }

    private static void printFooter() {
        System.out.println("\n" + "=".repeat(65));
        System.out.println("  Reliability analysis complete.");
        System.out.println("  Recommend immediate review of flagged endpoints.");
        System.out.println("  Next steps: heap profiling + thread dump analysis.");
        System.out.println("=".repeat(65));
    }
}
