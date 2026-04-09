# LOGIC MAPPING FOR DEVELOPER (LONG)

## 1. Pipeline Integration Logic
- **Telegraf Config Gen (C-4, D-4):** Backend phải có hàm convert từ Database Profile -> File `.conf` hoặc `.toml`.
- **Metric Aliasing (J-4):** Khi dữ liệu đi qua Kafka, Worker phải tra cứu bảng Alias để đổi tên trường trước khi ghi vào InfluxDB.
- **Filtering (K-1, K-2):** Áp dụng `namepass` (allow) và `namedrop` (deny) ngay tại tầng Collector để giảm tải cho Kafka.

## 2. Advanced Stream Processing (Module K-4)
- **Flink Requirement:** Có yêu cầu dùng Flink cho các logic "đa điều kiện phức tạp". 
- **Developer Note:** Cần chuẩn bị môi trường Flink Cluster nếu các kỹ sư IP đẩy các Rule lọc nâng cao.

## 3. Real-time Discovery (Module E, F)
- Đây là tính năng "On-demand". 
- **Logic:** Khi User nhấn "Analyze", Backend phải kích hoạt một phiên gNMI Get/Subscribe tạm thời và trả kết quả ngay về giao diện (Websocket), không lưu vào TSDB.

## 4. Hardware Inventory (Module B)
- Sử dụng **NETCONF (Port 830)** để "Auto-discovery" thông tin thiết bị sau khi User nhập IP.