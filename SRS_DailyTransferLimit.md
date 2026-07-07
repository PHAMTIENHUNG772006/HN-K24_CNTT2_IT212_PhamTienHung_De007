# TÀI LIỆU ĐẶC TẢ YÊU CẦU PHẦN MỀM (SRS)
## Hệ thống Kiểm soát Hạn mức và Cảnh báo Luồng Chuyển tiền (Daily Transfer Limit Control System)

**Mã phân hệ:** Core-TRF-Limit  
**Phiên bản:** 2.5 (Enterprise Specification)  
**Tác giả:** Nhà phân tích giải pháp & Kiến trúc sư dữ liệu 10 năm kinh nghiệm

---

### PHẦN I: TỔNG QUAN HỆ THỐNG & BỐI CẢNH (CONTEXT)
Hệ thống Core Banking hiện tại đang vận hành luồng chuyển khoản cơ bản trực tuyến. Tuy nhiên, trước tình trạng lừa đảo công nghệ cao và chiếm đoạt tài khoản trực tuyến ngày càng tinh vi, Giám đốc Quản trị Rủi ro đã yêu cầu bổ sung khẩn cấp tính năng "Kiểm soát hạn mức và Cảnh báo".

Hệ thống mới đóng vai trò như một bộ lọc chặn thời gian thực (Real-time Filter Layer) đứng trước bước trừ tiền và lưu log giao dịch, đảm bảo tổng số tiền giao dịch trong ngày của khách hàng không vượt quá ngưỡng an toàn được quy định.

---

### PHẦN II: YÊU CẦU NGHIỆP VỤ TỪ KHÁCH HÀNG (BUSINESS REQUIREMENTS)

#### 1. Quy tắc Nghiệp vụ Cốt lõi (Core Business Rules)
*   **BR-01 (Cấu hình Hạn mức Ngày):** Mỗi tài khoản thanh toán tại ngân hàng sẽ được gán một thuộc tính "Hạn mức chuyển tiền trong ngày" (DailyLimit). Giá trị mặc định khi mở tài khoản là 50.000.000 VNĐ.
*   **BR-02 (Cơ chế Cộng dồn Chặn):** Mỗi khi khách hàng gọi API thực hiện lệnh chuyển khoản, hệ thống bắt buộc phải tính tổng số tiền họ đã chuyển thành công/đang xử lý trong ngày hôm nay. Nếu giao dịch mới khiến tổng số tiền vượt quá hạn mức ngày, hệ thống phải chặn đứng giao dịch ngay lập tức.
*   **BR-03 (Quản lý Hạn mức Chủ động):** Cung cấp tính năng (API) cho phép khách hàng tự cập nhật tăng hoặc giảm hạn mức ngày của mình để phù hợp với nhu cầu chi tiêu cá nhân.
*   **BR-04 (Yêu cầu Tối ưu Hiệu năng):** Cơ chế kiểm tra, tính tổng và cộng dồn tiền theo ngày phải được thiết kế tối ưu tuyệt đối, không gây ảnh hưởng đến trải nghiệm người dùng (Latency thấp, tránh hiện tượng nghẽn luồng xử lý hoặc khóa bảng).

#### 2. Định nghĩa "Trong ngày" (Time Boundary Definition)
*   "Trong ngày" được định nghĩa cứng theo ngày Dương lịch từ 00:00:00 đến 23:59:59 thuộc múi giờ mặc định của ngân hàng sở tại (Ví dụ: Việt Nam - GMT+7).
*   Hệ thống không sử dụng cơ chế tịnh tiến rolling 24 giờ (Now - 24h) để tránh gây nhầm lẫn cho khách hàng khi quản lý hạn mức ngày.

---

### PHẦN III: NHIỆM VỤ CHI TIẾT VÀ GIẢI PHÁP PHÂN TÍCH THIẾT KẾ

#### NHIỆM VỤ 1: PHÂN TÍCH & ĐẶC TẢ YÊU CẦU (SRS DESIGN)

**1. Mô hình và Cấu trúc Dữ liệu (Data Model Design)**
Giải pháp tối ưu là sử dụng Mô hình Trạng thái Tích lũy (Stateful Tracking) bằng cách tạo riêng một bảng cache trạng thái hạn mức ngày (`account_limit_state`).

```text
 +--------------------+            1 : 1            +---------------------+
 |    BankAccount     |-----------------------------|  AccountLimitState  |
 +--------------------+                             +---------------------+
 | id (BIGINT, PK)    |                             | account_id (BIGINT) |
 | acct_number (VC20) |                             | current_date (DATE) |
 | balance (DECIMAL)  |                             | accum_amount (DEC)  |
 | daily_limit (DEC)  |                             | version (INT)       |
 +--------------------+                             +---------------------+
           1
           |
           | 1 : N
           v
 +--------------------+
 | TransactionHistory |
 +--------------------+
 | id (VARCHAR36, PK) |
 | sender_id (BIGINT) |
 | receiver (VARCHAR) |
 | amount (DECIMAL)   |
 | status (VARCHAR)   |
 | created_at (TS)    |
 +--------------------+
```

*   **1.1. Thực thể BankAccount:** Quản lý thông tin tài khoản, số dư và hạn mức ngày.
*   **1.2. Thực thể AccountLimitState:** Lưu tổng số tiền đã giao dịch tích lũy theo ngày (`accumulated_amount`) và sử dụng `version` cho Optimistic Locking.
*   **1.3. Thực thể TransactionHistory:** Lưu lịch sử giao dịch bất biến.

**2. Phân tích Thuật toán Cộng dồn và Kiểm soát Đồng thời (Concurrency & Algorithm)**
Sử dụng **Pessimistic Locking (SELECT FOR UPDATE)** để tránh Race Condition khi có nhiều giao dịch đồng thời.

---

#### NHIỆM VỤ 2: LẬP TRÌNH TÍNH NĂNG BỔ SUNG (API CONTRACT)

**API 1: Thực hiện giao dịch chuyển khoản**
*   **Endpoint:** `POST /api/v1/transfers`
*   **Request Body:**
```json
{
  "senderAccountNumber": "1903456789012",
  "receiverAccountNumber": "1903112233445",
  "amount": 15000000.00
}
```

**API 2: Cập nhật hạn mức ngày**
*   **Endpoint:** `PUT /api/v1/accounts/daily-limit`
*   **Request Body:**
```json
{
  "accountNumber": "1903456789012",
  "newDailyLimit": 100000000.00
}
```

---

#### NHIỆM VỤ 3: TỐI ƯU VÀ XỬ LÝ NGOẠI LỆ (GLOBAL EXCEPTION HANDLER)

Khi vượt hạn mức (`DailyLimitExceededException`):
1.  **HTTP Status Code:** `429 Too Many Requests`.
2.  **Cấu trúc JSON phản hồi:**
```json
{
  "timestamp": "2026-07-07T05:58:06Z",
  "status": 429,
  "error": "Too Many Requests",
  "errorCode": "CORE-BANK-LIMIT-001",
  "message": "Quý khách đã vượt hạn mức giao dịch trong ngày.",
  "metaData": {
    "currentDate": "2026-07-07",
    "configuredDailyLimit": 50000000.00,
    "totalSpentToday": 45000000.00,
    "attemptedAmount": 10000000.00
  }
}
```

---

### PHẦN IV: CÁC TRƯỜNG HỢP BIÊN (EDGE CASES) & PHƯƠNG ÁN ĐỐI SOÁT

1.  **Kịch bản hoàn tiền (Transaction Reversal):** Nếu giao dịch thất bại sau khi đã trừ hạn mức, hệ thống phải thực hiện bù trừ (Compensation) giảm `accumulated_amount`.
2.  **Thời điểm chuyển giao ngày (23:59:59):** Sử dụng thời điểm tiếp nhận API làm mốc xác định ngày giao dịch.
3.  **Cơ chế dọn dẹp (Housekeeping):** Cronjob chạy lúc 02:00 sáng hàng ngày để dọn dẹp các bản ghi cache cũ hơn 30 ngày.
