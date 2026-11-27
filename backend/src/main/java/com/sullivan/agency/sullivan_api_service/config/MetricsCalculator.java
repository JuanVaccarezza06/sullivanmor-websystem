package com.sullivan.agency.sullivan_api_service.config;

public class MetricsCalculator {

    private MetricsCalculator() {
    } // Evitar instanciación

    // ✅ DTO debe ser público y estático para que quien llame pueda leer el resultado
    public record MetricResult(String percentOutput, String direction) {
    }

    // ✅ Debe ser PUBLIC STATIC para poder llamarlo desde el Service
    public static MetricResult calculateTrend(long current, long previous) {
        if (previous == 0) {
            return current > 0
                    ? new MetricResult("+100%", "up")
                    : new MetricResult("0%", "neutral");
        }

        double diff = (double) (current - previous);
        double percentage = (diff / previous) * 100;

        String sign = percentage > 0 ? "+" : "";
        String formatted = sign + String.format("%.0f", percentage) + "%";

        String direction;
        if (percentage > 0) direction = "up";
        else if (percentage < 0) direction = "down";
        else direction = "neutral";

        return new MetricResult(formatted, direction);
    }
}