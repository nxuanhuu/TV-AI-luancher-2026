# TV-AI-Luancher 1.0.0
Trạng thái: **chưa build, chưa chạy thử**.

## Bạn phải tự làm: Android Studio
1. Giải nén, chọn Open thư mục TV-AI-Luancher.
2. Cài Android SDK 35, chọn Gradle JDK 17, chờ Sync (cần mạng).
3. Bật Developer options và USB/Network debugging trên TV, rồi Run.

## Bạn phải tự làm: GitHub
1. Tạo repository mới (nên để Private).
2. Đẩy toàn bộ nội dung thư mục, gồm cả .github (thư mục ẩn):
       git init && git add . && git commit -m "v1.0.0"
       git branch -M main
       git remote add origin https://github.com/<TÊN_CỦA_BẠN>/<TÊN_REPO>.git
       git push -u origin main
3. Vào tab Actions, mở "Build APK", tải artifact.

## Bạn phải tự làm: trên TV
1. Nhập Gemini API Key (lấy ở Google AI Studio), bấm Lưu API Key.
2. Đặt app làm Home mặc định (tùy hãng TV; một số box nhà mạng khóa).
3. Bật dịch vụ trợ năng cho app (cần cho HOME, BACK, SLEEP).
4. Tùy chọn: cài và khởi động Shizuku, bấm nút Shizuku để cấp quyền.
5. Cần dịch vụ giọng nói và giọng đọc tiếng Việt trên TV.
6. Nếu launcher gốc không phải com.google.android.tvlauncher, sửa trong PrefsManager.kt.

## Chỉ khi phát hành bản release
Tự tạo keystore và cấu hình signing. Không commit file .jks.

## Lưu ý
- API Key được mã hóa AES-GCM bằng Android Keystore.
- Ký release: đặt KEYSTORE_FILE, KEYSTORE_PASSWORD, KEY_ALIAS, KEY_PASSWORD.
- Chưa có gradlew: sau khi Sync, chạy task "wrapper" rồi commit.
- APK debug từ GitHub có chữ ký khác nhau mỗi lần: gỡ bản cũ trước khi cài.

## Lấy log
Trên TV: Thiết lập > Xem log. Từ máy tính:

    adb pull /sdcard/Android/data/com.xuanphong2026.tvailauncher/files/app.log

## Tối ưu từ máy tính (tùy chọn)
Cần adb và bash (Windows: Git Bash). Bật gỡ lỗi mạng trên TV.

    bash tools/tvopt.sh 192.168.1.100:5555 scan
    bash tools/tvopt.sh 192.168.1.100:5555 apply
    bash tools/tvopt.sh 192.168.1.100:5555 restore
