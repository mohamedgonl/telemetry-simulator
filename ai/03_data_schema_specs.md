# DATA SPECS & NORMALIZATION
## 1. Metric Aliasing (Module J)
- Tất cả Metric từ Vendor phải được Map về "Common Name".
- Ví dụ: `.../state/counters/in-octets` -> `interface_traffic_in`.

## 2. Topic Schema (Kafka)
- Key: Router_ID / Hostname.
- Value: JSON object chứa {timestamp, metric_name, value, tags: {vendor, model, interface, ...}}.

## 3. InfluxDB Organization
- Organization: `viettel`.
- Bucket: `telemetry_data`.
- Retention Policy: 30 days (Default).