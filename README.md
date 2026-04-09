# NEXT-GEN NETWORK TELEMETRY (NG-NT) LAB 2026

## 1. Giới thiệu dự án (Project Description)
Dự án **NG-NT Lab 2026** là một hệ thống giả lập môi trường thu thập và xử lý dữ liệu Telemetry của mạng lưới (Network Telemetry Pipeline). Hệ thống minh hoạ quá trình dịch chuyển từ giao thức giám sát truyền thống (SNMP) sang **Streaming Telemetry** sử dụng gNMI và Native UDP.

### Mục tiêu chính
- Xây dựng một đường ống dữ liệu (data pipeline) hoàn chỉnh từ thiết bị mạng đến Database.
- Cung cấp mô hình Mock (giả lập Router) phục vụ cho developer phát triển ứng dụng giám sát mà không cần cấu hình thiết bị thật.
- Các module Backend thực hiện nhiệm vụ đọc dữ liệu từ Kafka, chuẩn hoá (Normalize) và lưu vào Time-Series Database (InfluxDB).

## 2. Kiến trúc hệ thống (System Architecture)

Hệ thống được thiết kế theo luồng xử lý luân chuyển qua **Kafka Message Bus**, bao gồm các thành phần chính nằm gọn trong kiến trúc Docker Compose:

1. **Luồng 1 (UDP Push Model):**
   `Mock Router (UDP)` ──(JSON)──> `Telegraf` ──> `Kafka`
2. **Luồng 2 (gNMI Pull Model):**
   `Mock Router (gNMI Server)` <──(Subscribe)── `gNMIc` ──> `Kafka`
3. **Luồng Xử lý trung tâm (Data Processor & Storage):**
   `Kafka` ──> `App Backend (Spring Boot)` ──> `InfluxDB v2`

### Danh sách các Services:
- **kafka**: Trạm trung chuyển dữ liệu (Message Broker).
- **influxdb**: Cơ sở dữ liệu Time-Series, lưu trữ số liệu cuối cùng. Cổng: `8086`.
- **mock-router-udp**: Script Python giả lập Router đẩy dữ liệu UDP sang cổng `57500`.
- **telegraf**: Agent lắng nghe cổng `57500` và đẩy dữ liệu vào Kafka.
- **mock-gnmi-server**: Máy chủ gNMI giả lập bằng ngôn ngữ Go.
- **gnmic**: Agent gNMI client của OpenConfig, subcribe vào máy chủ giả lập để lấy telemetry data liên tục và đẩy vào Kafka.
- **app-backend**: Ứng dụng Java (Spring Boot) làm nhiệm vụ xử lý lõi.

## 3. Yêu cầu hệ thống (Prerequisites)
- [Docker](https://www.docker.com/) & [Docker Compose](https://docs.docker.com/compose/)
- Môi trường phát triển Java 17+ & Maven (nằm trong thư mục `backend`) để dev Backend nếu cần.
- Go, Python (nếu muốn chỉnh sửa các phần Mock).

## 4. Hướng dẫn cài đặt và khởi chạy (How to run)

### Bước 1: Khởi động toàn bộ cơ sở hạ tầng (Infra Setup)
Mở terminal tại thư mục gốc của project (nơi chứa file `docker-compose.yml`) và chạy lệnh sau:
```bash
docker-compose up -d --build
```
*Lệnh này sẽ tự động build image cho mock-gnmi-server, app-backend và khởi chạy tất cả các containers ở chế độ chạy ngầm.*

### Bước 2: Kiểm tra trạng thái hoạt động (Verify Status)
Đảm bảo tất cả các container đều đang chạy (Up):
```bash
docker-compose ps
```

Xem log của Backend (hoặc bất kỳ service nào) để kiểm tra luồng dữ liệu:
```bash
docker-compose logs -f app-backend
```

### Bước 3: Truy cập vào InfluxDB
- Địa chỉ: [http://localhost:8086](http://localhost:8086)
- **Username**: `admin`
- **Password**: `admin12345`
- Dashboard InfluxDb sẽ hiển thị tổ chức `lab` và bucket `telemetry` đã được khởi tạo sẵn với token là `my-super-secret-auth-token`. Dữ liệu sẽ liên tục được hiển thị nếu cấu hình Pipeline thông suốt.

## 5. Mạch hoạt động cho Developer
- Nhóm DevOps / Dev có thể chỉnh sửa mô hình Pipeline trong `docker-compose.yml` (như cấu hình telegraf ở `telegraf.conf` và gNMIc ở `gnmic-config.yaml`).
- Viết Logic xử lý dữ liệu Telemetry ở thư mục `backend/`. Mỗi khi có code mới ở backend, chạy lại lệnh `docker-compose up -d --build app-backend`.
