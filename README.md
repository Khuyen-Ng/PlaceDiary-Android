# PlaceDiary

Đồ án nhóm môn SE114: ứng dụng Android ghi nhật ký những địa điểm đã ghé.

## Chức năng

- Đăng nhập bằng Google.
- Check-in địa điểm trên bản đồ, kèm ảnh.
- Xem, sửa, xóa nhật ký.
- Tạo nhóm, mời bạn bằng mã hoặc QR.
- Thông báo, hồ sơ cá nhân.

## Công nghệ

Kotlin, Jetpack Compose, Room, Supabase, OpenStreetMap.

## Cách chạy

1. Mở thư mục dự án bằng Android Studio, chờ Gradle Sync xong.
2. Sao chép `local.properties.example` thành `local.properties` (nếu đã có thì thêm vào) và điền:

   ```properties
   SUPABASE_URL=
   SUPABASE_ANON_KEY=
   GOOGLE_WEB_CLIENT_ID=
   ```

3. Bấm **Run** trên máy thật hoặc máy ảo Android 9 trở lên.

Nếu dùng máy chủ Supabase mới: chạy file `supabase/schema.sql` trong SQL Editor, rồi bật đăng nhập Google trong phần Authentication.
