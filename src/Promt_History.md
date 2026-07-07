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
Bạn là một Senior Java Developer kiêm Tech Lead có 10 năm kinh nghiệm phát triển hệ thống Core Banking bằng Java Spring Boot ecosystem. Hãy dựa trên các yêu cầu nghiệp vụ và cấu trúc dữ liệu từ tài liệu SRS "Hệ thống Kiểm soát Hạn mức Giao dịch Ngày" để triển khai toàn bộ mã nguồn vào dự án "CoreBanking-main".

Hãy viết mã nguồn hoàn chỉnh, không viết tắt, tuân thủ Clean Code và kiến trúc Layered Architecture (Entity -> Repository -> Service -> Controller -> Exception Handler).

YÊU CẦU CHI TIẾT CHO TỪNG THÀNH PHẦN:

1. THÀNH PHẦN 1: ENTITIES (Định nghĩa thực thể JPA)
- Tạo Entity `BankAccount` ánh xạ với bảng `bank_account`. Gồm các trường: id (BIGINT, PK), accountNumber (VARCHAR), balance (BigDecimal), dailyLimit (BigDecimal).
- Tạo Entity `AccountLimitState` ánh xạ với bảng `account_limit_state`. Sử dụng Composite Primary Key gồm (accountId, current_date_key) hoặc dùng Id tự tăng và thêm Unique Constraint cho cặp này. Thêm trường `version` (INT) gắn annotation @Version để kích hoạt Optimistic Locking (phòng hờ luồng phụ) và đảm bảo cấu trúc dữ liệu đồng bộ.
- Tạo Entity `TransactionHistory` ánh xạ với bảng `transaction_history`. Gồm các trường: id (UUID/String), senderAccountId (BIGINT), receiverAccount (VARCHAR), amount (BigDecimal), status (String/Enum: SUCCESS, PROCESSING, FAILED), createdAt (LocalDateTime).

2. THÀNH PHẦN 2: REPOSITORIES (Spring Data JPA)
- Viết `BankAccountRepository`: Thêm một hàm truy vấn sử dụng Pessimistic Lock (Khóa bi quan) để khóa dòng tài khoản khi giao dịch:
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  Optional<BankAccount> findByAccountNumberForUpdate(String accountNumber);
- Viết `AccountLimitStateRepository`: Thêm một hàm truy vấn lấy trạng thái hạn mức ngày cũng sử dụng Pessimistic Lock để triệt tiêu hoàn toàn Race Condition:
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  Optional<AccountLimitState> findByAccountIdAndCurrentDateKey(Long accountId, LocalDate currentDateKey);

3. THÀNH PHẦN 3: CUSTOM EXCEPTION
- Tạo class `DailyLimitExceededException` kế thừa `RuntimeException`. Khởi tạo message mặc định: "Quý khách đã vượt hạn mức giao dịch trong ngày."

4. THÀNH PHẦN 4: SERVICE LAYER (Luồng nghiệp vụ cốt lõi)
   Viết `TransferService` với hàm `@Transactional` xử lý luồng `executeTransfer(TransferRequest request)` tuân thủ chính xác Pseudo-code nghiệp vụ:
- Bước 1: Gọi `findByAccountNumberForUpdate` để khóa và kiểm tra tài khoản gửi (Sender).
- Bước 2: Kiểm tra số dư (`balance.compareTo(amount) < 0`), nếu thiếu ném `InsufficientBalanceException`.
- Bước 3: Lấy ngày hiện tại theo múi giờ `ZoneId.of("Asia/Ho_Chi_Minh")`.
- Bước 4: Gọi `findByAccountIdAndCurrentDateKey` kèm `LockModeType.PESSIMISTIC_WRITE` trên bảng cache hạn mức. Nếu chưa có (giao dịch đầu tiên trong ngày), khởi tạo bản ghi mới với số tiền tích lũy = 0.
- Bước 5: Logic bắt buộc: Nếu `accumulatedAmount + transferAmount > dailyLimit`, ném `DailyLimitExceededException` để Rollback toàn bộ Transaction.
- Bước 6: Trừ tiền tài khoản gửi, cộng tiền tài khoản nhận (cần khóa cả tài khoản nhận bằng Pessimistic Lock để tránh deadlock hoặc sai lệch số dư).
- Bước 7: Cập nhật `accumulatedAmount = accumulatedAmount + transferAmount` và lưu lại bảng cache hạn mức.
- Bước 8: Ghi nhận log lịch sử giao dịch vào `TransactionHistory` với trạng thái `SUCCESS`.

Viết thêm hàm `updateDailyLimit(UpdateLimitRequest request)` trong Service: Kiểm tra nếu hạn mức mới nhỏ hơn số tiền đã tích lũy tiêu trong ngày (`accumulatedAmount`), ném ra `IllegalArgumentException`.

5. THÀNH PHẦN 5: CONTROLLER LAYER & DTOs
- Tạo các DTO cần thiết: `TransferRequest`, `TransferResponse`, `UpdateLimitRequest`.
- Tạo `TransferController`:
  + API 1: `POST /api/v1/transfers` xử lý chuyển khoản.
  + API 2: `PUT /api/v1/accounts/daily-limit` xử lý cập nhật hạn mức.

6. THÀNH PHẦN 6: GLOBAL EXCEPTION HANDLER
- Tạo class `@RestControllerAdvice` cấu hình `GlobalExceptionHandler`.
- Viết hàm `@ExceptionHandler(DailyLimitExceededException.class)` bắt ngoại lệ vượt hạn mức.
- Trả về HTTP Status Code: `429 Too Many Requests` (hoặc 403 Forbidden theo cấu hình).
- Định dạng dữ liệu JSON trả về đầy đủ gồm: timestamp, status, error, errorCode, message.

YÊU CẦU VỀ CODE STYLE:
- Sử dụng Java 17+, Spring Boot 3.x/4.x.
- Dùng `BigDecimal` cho tất cả các trường liên quan đến tiền tệ, không dùng double/float.
- Sử dụng Spring `@Transactional(rollbackFor = Exception.class)` cho tầng Service để đảm bảo tính toàn vẹn dữ liệu (ACID).
- Viết code sạch, có comment giải thích tại các bước Locking quan trọng để phục vụ audit.

Promt kiểm thử

Bạn là một Tester với 15 năm kinh nghiệm và là một Java Senior hãy Những phần CÒN THIẾU hoặc CẦN BỔ SUNG:
Để đạt chuẩn "Enterprise Specification" như tài liệu mô tả, bạn cần lưu ý các điểm sau:
•
Thiếu Logic Hoàn tiền (Transaction Reversal): Trong phần IV của SRS có nhắc đến kịch bản giao dịch thất bại sau khi đã cộng dồn hạn mức. Hiện tại processTransfer đang chạy trong một @Transactional, nếu có RuntimeException thì DB sẽ rollback. Tuy nhiên, nếu hệ thống có các bước gọi sang Third-party (như Napas/Bank khác) mà thất bại sau đó, bạn cần một hàm bù trừ (Compensation) để giảm accumulated_amount.
•
Thiếu Cơ chế Dọn dẹp (Housekeeping): SRS yêu cầu một Cronjob chạy lúc 02:00 sáng để dọn dẹp các bản ghi cache cũ hơn 30 ngày trong bảng account_limit_state. Hiện tại trong code chưa thấy class nào đảm nhận việc này (ví dụ: dùng @Scheduled).
•
Validation dữ liệu đầu vào: Trong TransferController, các Request Body chưa thấy sử dụng @Valid. Bạn nên thêm các annotation như @Min(1) cho amount hoặc @NotBlank cho số tài khoản trong DTO để tránh dữ liệu rác. phân tích và viết các phần còn thiếu phải Validate dữ liệu thông in thông báo ra ngoài