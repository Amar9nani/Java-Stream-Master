/**
 * ApiLog represents a single API request/response log entry captured
 * from a production-style monitoring system.
 *
 * In enterprise environments, these logs are ingested from API gateways
 * (e.g., Kong, AWS API Gateway) or application-level instrumentation.
 *
 * Fields reflect the core metrics needed for reliability analysis:
 * - response time to detect latency regressions
 * - status code to identify client/server-side failures
 * - userId to detect abnormal usage patterns or credential misuse
 * - memoryUsage to identify heap growth and potential memory leak trends
 */
public class ApiLog {

    private final String apiName;
    private final long responseTime;   // milliseconds
    private final int statusCode;
    private final String userId;
    private final long memoryUsage;    // bytes (simulated JVM heap snapshot)

    public ApiLog(String apiName, long responseTime, int statusCode,
                  String userId, long memoryUsage) {
        this.apiName = apiName;
        this.responseTime = responseTime;
        this.statusCode = statusCode;
        this.userId = userId;
        this.memoryUsage = memoryUsage;
    }

    public String getApiName() {
        return apiName;
    }

    public long getResponseTime() {
        return responseTime;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getUserId() {
        return userId;
    }

    public long getMemoryUsage() {
        return memoryUsage;
    }

    @Override
    public String toString() {
        return String.format("[%s] rt=%dms status=%d user=%s mem=%dKB",
                apiName, responseTime, statusCode, userId, memoryUsage / 1024);
    }
}
