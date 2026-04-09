Mục tiêu: Hệ thống Telemetry quản lý 300+ Router (Cisco, Juniper, Nokia).

Kiến trúc: * Ingestion: gNMIc (cho gNMI) và Telegraf (cho Native UDP).

    Broker: Kafka (Topic: telemetry-raw).

    Storage: InfluxDB v2 (Bucket: telemetry).

Vai trò của Long (User): DevOps & Developer. Tập trung vào:

    Dựng hạ tầng (Docker, Pipeline).

    Viết Worker (Consume từ Kafka -> Rename/Filter -> Ghi vào InfluxDB).

    Viết Backend API để quản lý Inventory và gen cấu hình tự động.

Quy tắc then chốt:

    Metric Aliasing: Đổi tên metric loằng ngoằng của vendor thành tên chuẩn.

    Filtering: Chặn các metric rác ngay từ tầng Collector.

    Automation: Sử dụng NETCONF để auto-discovery thông tin thiết bị.