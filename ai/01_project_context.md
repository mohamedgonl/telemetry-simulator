# PROJECT: NEXT-GEN NETWORK TELEMETRY (NG-NT) 2026
## 1. Context
- Mục tiêu: Hệ thống giám sát 300+ Router (Cisco, Juniper, Nokia).
- User: Kỹ sư IP (Vận hành) và Developer (Long - Quản trị hệ thống).
- Danh sách yêu cầu: 66 User Stories (Gồm các Module từ A đến N)
## 2. Core Philosophy
- Chuyển dịch từ SNMP sang Streaming Telemetry (gNMI & Native UDP).
- Dữ liệu phải được chuẩn hóa (Normalize) trước khi lưu trữ.
- Hệ thống phải có khả năng Scale ngang (Clustering) và Automation cao.

## 3. Tech Stack
- Collector: gNMIc (Go), Telegraf.
- Bus: Apache Kafka.
- Processor: Flink hoặc Custom Workers (Go/Python).
- TSDB: InfluxDB v2 / Prometheus.
- Lab: Ubuntu + Containerlab + Docker.