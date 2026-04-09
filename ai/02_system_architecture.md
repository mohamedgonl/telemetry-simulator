# SYSTEM ARCHITECTURE & DATA FLOW
## 1. Pipeline Flow
[Router] --(gNMI/UDP)--> [gNMIc Cluster] --(JSON)--> [Kafka: Topic Raw] --> [Processor Worker] --(Clean Data)--> [Kafka: Topic Processed] --> [InfluxDB]

## 2. Component Roles
- **gNMIc:** Hứng dữ liệu, giải mã Protobuf, đẩy vào Kafka.
- **Kafka:** Vùng đệm chống nghẽn (Backpressure).
- **Worker (Phần Long Code):** Thực hiện "Metric Aliasing" (đổi tên) và "Filtering" (loại bỏ metric rác).
- **Backend API:** Quản lý Inventory router và generate cấu hình cho gNMIc.

## 3. Automation Logic
- Khi thêm Router vào DB -> Backend tự tạo config gNMIc -> Call API `gnmic reload` -> Hệ thống tự bắt đầu thu thập mà không cần restart service.