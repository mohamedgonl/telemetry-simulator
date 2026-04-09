# 🛠️ DEVOPS & INFRASTRUCTURE LAB SPECIFICATION

## 1. MỤC TIÊU CỦA DEVELOPER (LONG)
- Dựng toàn bộ Pipeline bằng Docker Compose/Kubernetes.
- Code Backend API để quản lý cấu hình.
- Code Worker để xử lý dữ liệu từ Kafka.
- Không can thiệp vào cấu hình Router (Phần này AI giả lập).

## 2. THÀNH PHẦN GIẢ LẬP (MOCK NETWORK VENDOR)
Để Long không phải học lệnh Router, hệ thống sẽ sử dụng:
- **Mock Data Generator:** Một Script (Python/Go) giả lập giao thức gNMI/UDP, liên tục đẩy dữ liệu JSON mẫu vào Collector.
- **Dữ liệu mẫu:** Bao gồm các trường giả lập như `cpu_usage`, `mem_free`, `int_traffic_in`.

## 3. CẤU TRÚC HẠ TẦNG (DOCKER STACK)
Mọi thứ phải nằm trong 1 file `docker-compose.yml`:
- **Service 'mock-router':** Đóng vai trò nguồn phát dữ liệu.
- **Service 'collector' (gNMIc):** Hứng dữ liệu từ mock-router.
- **Service 'message-bus' (Kafka):** Trạm trung chuyển.
- **Service 'storage' (InfluxDB):** Kho lưu trữ.
- **Service 'app-backend':** Phần code Long sẽ viết để điều khiển gNMIc và Kafka.

## 4. LUỒNG CÔNG VIỆC CHO DEVOPS
1. **Infra Setup:** `docker-compose up -d`.
2. **Connectivity Test:** Kiểm tra log để đảm bảo dữ liệu từ 'mock-router' đã chảy vào 'kafka'.
3. **App Development:** Viết API để "nhìn" thấy các Router đang giả lập trong hệ thống.
4. **Data Processing:** Viết Worker đọc từ Kafka, thực hiện Logic Rename/Filter và ghi vào InfluxDB.