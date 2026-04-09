package com.lab.telemetry;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.influxdb.client.InfluxDBClient;
import com.influxdb.client.InfluxDBClientFactory;
import com.influxdb.client.WriteApi;
import com.influxdb.client.domain.WritePrecision;
import com.influxdb.client.write.Point;
import java.util.Iterator;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.time.Instant;

@Service
public class TelemetryWorker {

    private static final Logger log = LoggerFactory.getLogger(TelemetryWorker.class);
    private final ObjectMapper mapper = new ObjectMapper();

    @Value("${influxdb.url}")
    private String influxUrl;

    @Value("${influxdb.token}")
    private String token;

    @Value("${influxdb.org}")
    private String org;

    @Value("${influxdb.bucket}")
    private String bucket;

    private InfluxDBClient influxDBClient;

    @PostConstruct
    public void init() {
        influxDBClient = InfluxDBClientFactory.create(influxUrl, token.toCharArray(), org, bucket);
    }

    @PreDestroy
    public void cleanup() {
        if (influxDBClient != null) {
            influxDBClient.close();
        }
    }

    @KafkaListener(topics = {"telemetry-telegraf", "telemetry-gnmic"})
    public void listen(String message) {
        log.info("Received raw data: {}", message);
        try {
            JsonNode payload = mapper.readTree(message);

            String measurementName = "TelemetryData";
            String deviceBrand = "unknown";
            double value = 0.0;
            String source = "kafka";

            // 1. Phân biệt luồng dũ liệu từ Telegraf (Format: {"fields": {"value": 50}, "name": "telemetry_udp", ...})
            if (payload.has("fields")) {
                source = "telegraf";
                measurementName = payload.has("name") ? payload.get("name").asText() : "telemetry_udp";
                value = payload.get("fields").get("value").asDouble();
                
                // Mặc định lấy tag từ payload nếu có, ở đây ta fix tạm cho Lab
                deviceBrand = "cisco_router_udp";
                
            } else if (payload.has("updates") || payload.has("update")) {
                // 2. Dữ liệu từ gNMIc (Format: {"updates": [{"values": {...}}], ...})
                source = "gnmic";
                measurementName = "gNMI_Metrics";
                
                JsonNode updates = payload.has("updates") ? payload.get("updates") : payload.get("update");
                if (updates.isArray() && updates.size() > 0) {
                    // Bóc tách sâu vào cấu trúc gNMIc (lấy đại diện value đầu tiên)
                    JsonNode firstUpdate = updates.get(0);
                    if (firstUpdate.has("values")) {
                        JsonNode values = firstUpdate.get("values");
                        // gNMIc thường lồng value sâu, ta lấy entry đầu tiên có chứa số
                        Iterator<Map.Entry<String, JsonNode>> fields = values.fields();
                        while (fields.hasNext()) {
                            Map.Entry<String, JsonNode> entry = fields.next();
                            if (entry.getValue().isObject() && entry.getValue().has("value")) {
                                value = entry.getValue().get("value").asDouble();
                                deviceBrand = entry.getValue().has("device_brand") ? entry.getValue().get("device_brand").asText() : "gnmi_device";
                                break;
                            }
                        }
                    }
                }
            }

            log.info("Transformed -> Device: {}, Measurement: {}, Value: {}", deviceBrand, measurementName, value);

            // 3. Đẩy vào InfluxDB
            try (WriteApi writeApi = influxDBClient.getWriteApi()) {
                Point point = Point.measurement(measurementName)
                        .addTag("device_brand", deviceBrand)
                        .addTag("source", source)
                        .addField("value", value)
                        .time(Instant.now(), WritePrecision.NS);

                writeApi.writePoint(point);
                log.info("Saved to InfluxDB bucket '{}': {} = {}", bucket, measurementName, value);
            }

        } catch (Exception e) {
            log.error("Failed to process message", e);
        }
    }
}
