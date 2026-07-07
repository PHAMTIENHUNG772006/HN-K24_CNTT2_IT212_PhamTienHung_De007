Promt sinh SRS Do em trình bài và đã được AI tối ưu lại :
Bạn là một Solution Architect kiêm Data Analyst xuất sắc có 10 năm kinh nghiệm trong thiết kế hệ thống Core Banking và quản trị rủi ro tài chính. Hãy đóng vai trò là một Business Analyst (BA) để viết một tài liệu Đặc tả yêu cầu phần mềm (SRS) hoàn chỉnh, chuyên nghiệp cấp độ Enterprise Production-Ready cho tính năng: "Kiểm soát hạn mức và Cảnh báo luồng chuyển tiền trực tuyến".

Dưới đây là các thông tin đầu vào và yêu cầu bạn phải tích hợp vào tài liệu:

1. BỐI CẢNH VÀ NGHIỆP VỤ (INPUT):
- Bối cảnh: Tình trạng lừa đảo chuyển tiền trực tuyến tăng cao. Giám đốc Quản trị Rủi ro yêu cầu bổ sung gấp tính năng kiểm soát hạn mức ngày để chặn đứng các hành vi gian lận ngay tại luồng chuyển khoản (Core API).
- Quy tắc 1: Mỗi tài khoản ngân hàng có một 'Hạn mức chuyển tiền trong ngày' (Daily Limit), mặc định là 50.000.000 VNĐ. Khách hàng có API tự cập nhật tăng/giảm hạn mức này.
- Quy tắc 2: Mỗi khi gọi API chuyển khoản, hệ thống phải tính tổng số tiền đã chuyển trong ngày hôm nay. Nếu giao dịch mới làm tổng tiền vượt quá Daily Limit, hệ thống phải chặn lại và ném ra Exception.
- Quy tắc 3: Luồng xử lý kiểm check tổng tiền theo ngày phải thật tối ưu về mặt hiệu năng.

2. CẤU TRÚC TÀI LIỆU SRS YÊU CẦU:
   Hãy triển khai tài liệu theo cấu trúc chuẩn IEEE 830 bao gồm các phần sau:

- PHẦN I: MỤC TIÊU HỆ THỐNG & BỐI CẢNH NGHIỆP VỤ
- PHẦN II: QUY TẮC NGHIỆP VỤ CHI TIẾT (BUSINESS RULES)
    + Phải định nghĩa rõ ràng thế nào là "Trong ngày" (Múi giờ GMT+7, từ 00:00:00 đến 23:59:59).
    + Phải xác định rõ trạng thái giao dịch nào được cộng dồn (SUCCESS, PROCESSING) và trạng thái nào bỏ qua (FAILED).
- PHẦN III: THIẾT KẾ DỮ LIỆU TỐI ƯU (DATA ARCHITECTURE)
    + Để đảm bảo hiệu năng tối ưu (không dùng SUM() trực tiếp trên bảng lịch sử giao dịch lớn gây chậm hệ thống OLTP), hãy đề xuất Mô hình Trạng thái Tích lũy (Stateful Tracking) bằng cách tạo riêng một bảng cache trạng thái hạn mức ngày (ví dụ: `account_limit_state`).
    + Mô tả chi tiết cấu trúc (Data Dictionary) cho 3 bảng: `bank_account`, `account_limit_state` (có trường version để chống Race Condition), và `transaction_history`.
- PHẦN IV: THUẬT TOÁN VÀ XỬ LÝ ĐỒNG THỜI (CONCURRENCY CONTROL)
    + Phân tích lỗ hổng Race Condition khi khách hàng bấm chuyển tiền đồng thời trên nhiều thiết bị.
    + Viết thuật toán (Pseudo-code) chi tiết cho hàm `process_bank_transfer()`. Sử dụng cơ chế Khóa bi quan (Pessimistic Locking - SELECT FOR UPDATE) trong phạm vi một Database Transaction để đảm bảo tính tuần tự và an toàn dữ liệu.
- PHẦN V: THIẾT KẾ API CONTRACT (INTERFACE SPECIFICATION)
    + Chi tiết Request/Response JSON cho API chuyển khoản (Core API).
    + Chi tiết Request/Response JSON cho API cập nhật hạn mức ngày (Bổ sung logic chặn nếu người dùng hạ hạn mức thấp hơn số tiền đã tiêu trong ngày).
- PHẦN VI: GLOBAL EXCEPTION HANDLER & API CONTRACT LỖI
    + Khi lỗi vượt hạn mức xảy ra (DailyLimitExceededException), cấu hình trả về HTTP Status Code 429 (Too Many Requests).
    + Định nghĩa cấu trúc JSON phản hồi chi tiết lỗi kèm thông báo: "Quý khách đã vượt hạn mức giao dịch trong ngày." và các thông tin metadata đối soát.
- PHẦN VII: CÁC TRƯỜNG HỢP BIÊN (EDGE CASES) & BẢO TRÌ
    + Xử lý kịch bản giao dịch xuyên ngày (lúc 23:59:59).
    + Xử lý luồng hoàn tiền (Transaction Reversal) nếu giao dịch PROCESSING bị thất bại sau đó.
    + Thiết kế giải pháp dọn dẹp dữ liệu (Housekeeping Job / Cronjob) định kỳ cho bảng cache hạn mức để tối ưu dung lượng DB.

YÊU CẦU TRÌNH BÀY:
- Sử dụng Markdown rõ ràng, có tiêu đề phân cấp, bảng biểu cho cấu trúc dữ liệu, và block code cho thuật toán/JSON.
- Giọng văn chuyên nghiệp, mang tính thực tế cao của một Chuyên gia/Kỹ sư phần mềm lâu năm, không viết lý thuyết suông.




Promt sinh code