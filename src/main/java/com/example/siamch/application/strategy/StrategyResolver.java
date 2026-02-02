package com.example.siamch.application.strategy;

import com.example.siamch.domain.ports.StrategyConfigPort;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

@Component
public class StrategyResolver {

    private final StrategyConfigPort configPort;
    private final ObjectMapper mapper = new ObjectMapper();

    public StrategyResolver(StrategyConfigPort configPort) {
        this.configPort = configPort;
    }

    public AnomalyDetectionStrategy resolve(String stationId, String parameter) {
        var cfgOpt = configPort.find(stationId, parameter);
        String strategyName = cfgOpt.map(StrategyConfigPort.StrategyConfig::strategy)
                .orElse("THRESHOLD");

        return switch (strategyName.toUpperCase()) {
            case "MOVING_AVERAGE" -> new MovingAverageStrategy();
            default -> new ThresholdStrategy();
        };
    }

    public StationContext contextFor(String stationId, String parameter) {
        var cfgOpt = configPort.find(stationId, parameter);

        // defaults (formal)
        double min = 0.0;
        double max = 100.0;
        int window = 10;

        if (cfgOpt.isPresent() && cfgOpt.get().cfgJson() != null) {
            try {
                JsonNode n = mapper.readTree(cfgOpt.get().cfgJson());
                if (n.has("min")) min = n.get("min").asDouble();
                if (n.has("max")) max = n.get("max").asDouble();
                if (n.has("windowSize")) window = n.get("windowSize").asInt();
            } catch (Exception ignored) {
                // Si el JSON está mal, caemos a defaults
            }
        }

        // ejemplo: para pH, si no configuras nada, defaults recomendados
        if ("pH".equalsIgnoreCase(parameter) && (cfgOpt.isEmpty() || cfgOpt.get().cfgJson() == null)) {
            min = 6.5;
            max = 8.5;
            window = 10;
        }

        return new StationContext(stationId, parameter, min, max, window);
    }
}
