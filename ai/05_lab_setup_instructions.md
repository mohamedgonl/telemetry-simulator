# LAB ENVIRONMENT (UBUNTU)
## 1. Tools
- Containerlab: Quản lý Router ảo.
- Docker Compose: Quản lý Pipeline (Kafka, Influx, gNMIc).

## 2. Verification Steps
- B1: `sudo containerlab deploy` -> Check router connectivity.
- B2: `docker logs -f gnmic` -> Kiểm tra dữ liệu thô đã về chưa.
- B3: Check Kafka topic `telemetry-raw` xem JSON có đúng format không.