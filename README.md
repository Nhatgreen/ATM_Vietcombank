# Mô phỏng giao diện ATM Vietcombank (Java Swing/AWT + Đa tuyến)

Bài tập giao diện mô phỏng theo màn hình cây ATM thực tế của ngân hàng **Vietcombank**, áp dụng đúng kiến thức trong slide bài giảng Java và phong cách code của thư mục `DUT/2026-2027_Ky1/Java`:
- **Chương 1–3 (OOP):** Lớp `TaiKhoan.java` đóng gói dữ liệu tài khoản và nghiệp vụ cơ bản.
- **Chương 5 (Exception):** Xử lý lỗi nhập số liệu với `try-catch (NumberFormatException)`.
- **Chương 6 (GUI AWT/Swing):** `JFrame`, `JPanel`, `CardLayout`, `BorderLayout`, `GridLayout`, `FlowLayout`, `JLabel`, `JButton`, `JPasswordField`, `JTextField`, `JTextArea`, `JProgressBar`, `JOptionPane`, `ActionListener`.
- **Chương 7 (Lập trình đa tuyến):**
  - `implements Runnable` trên `ATM_Vietcombank`: Luồng đồng hồ thời gian thực trên thanh tiêu đề ATM.
  - `Thread` chờ xử lý giao dịch (`"Đang thực hiện giao dịch..."`, `"Đang xác thực mã PIN..."`) không làm đơ giao diện.
  - `synchronized` trong `TaiKhoan.java`: Bảo vệ thao tác kiểm tra/đổi PIN, rút tiền và chuyển khoản an toàn dữ liệu.

## Cấu trúc thư mục
- `TaiKhoan.java`: Lớp tài khoản ATM có đồng bộ hóa `synchronized` trên các thao tác số dư/PIN/chuyển khoản.
- `ATM_Vietcombank.java`: Giao diện chính mô phỏng màn hình ATM Vietcombank, 8 phím cứng 2 bên, bàn phím số ATM và khe thẻ/tiền.
- `anh_tham_khao_vietcombank/`: Bộ ảnh chụp màn hình ATM Vietcombank thực tế dùng để đối chiếu thiết kế.

## Tài khoản mẫu dùng để chạy thử
1. Thẻ 1: `9704360012345678` — Chủ thẻ: `NGUYEN VAN A` — PIN: `123456` — Số dư: `5,000,000 VND`
2. Thẻ 2: `9704360088889999` — Chủ thẻ: `TRAN THI B` — PIN: `654321` — Số dư: `2,500,000 VND`

## Cách biên dịch và chạy
```bash
cd /home/nhat/.gemini/antigravity/scratch/ATM_Vietcombank
javac -encoding UTF-8 *.java
java ATM_Vietcombank
```
