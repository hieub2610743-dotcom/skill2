# Rift VFX Coin Rain — Fabric 1.20.1 (GitHub Actions Build Ready)

Repo đã cấu hình sẵn để **đẩy thẳng lên GitHub** và tự động build file `.jar` bằng GitHub Actions (không cần `gradlew` hay `gradle-wrapper.jar`).

## Thông số hiệu ứng đã chỉnh sẵn
- **Vết nứt lơ lửng:** cao **`25.0` block** trên vị trí spawn, mặt phẳng **`20.0` block dài × `10.0` block rộng** (độ phủ pixel hiển thị ~`18.1 × 7.1` block theo đúng tỉ lệ texture gốc).
- **Thác xu `coin_01..coin_44`:** xuất phát từ đáy vết nứt ở `y ≈ 24.85`, trải đều dọc theo rãnh, rơi xuống chạm đúng mặt đất thật (tự quét `groundOffsetY` bằng raycast, kể cả khi spawn trên không trung), giữ nguyên khối xu 3D không bị kéo méo.
- **Tia lửa `spark_01..spark_10`:** trải theo chiều dài vết nứt 20 block, giữ nguyên tỉ lệ cube không méo.
- **Tự động đóng:** mở `0.96s` → giữ mở `5.00s` → khép `0.80s` → chờ xu nảy hết `1.30s` rồi tự xóa entity.

## Cách build trên GitHub
1. Giải nén file ZIP này.
2. Tạo một repo mới trên GitHub và upload **toàn bộ nội dung bên trong thư mục vừa giải nén** (đảm bảo `.github/workflows/build.yml`, `build.gradle`, `gradle.properties`, `settings.gradle`, `src/` nằm ngay ở thư mục gốc của repo).
3. Vào tab **Actions** → chọn workflow **Build Fabric Mod** (nếu chưa tự chạy thì bấm **Run workflow**).
4. Build xong, mở lượt chạy xanh → mục **Artifacts** → tải **`riftvfx-fabric-1.20.1`**.
5. Giải nén lấy file **`riftvfx-2.1.0.jar`** (bỏ file `-sources.jar`).

## Cách cài & dùng trong Minecraft
- Cài **Minecraft Java 1.20.1** + **Fabric Loader** + **Fabric API (1.20.1)** + **GeckoLib 4 (1.20.1 Fabric)**.
- Chép `riftvfx-2.1.0.jar` vào thư mục `mods/`.
- Trong game (quyền OP / bật cheat):
  - `/riftvfx spawn` — tạo vết nứt cao 25 block, dài 20 block ngay trên vị trí đứng.
  - `/riftvfx spawn ~ ~ ~4` — tạo ở tọa độ chỉ định.
  - `/riftvfx close` — đóng tất cả vết nứt trong bán kính 128 block.

## Tùy chỉnh nhanh (nếu cần)
- Trong `src/main/java/com/example/riftvfx/client/RiftVfxRenderer.java`:
  - `TARGET_RIFT_Y = 25.0f` — độ cao vết nứt.
  - `TARGET_LENGTH = 20.0f` — chiều dài vết nứt.
  - `SCALE_WIDTH = SCALE_LENGTH` — đổi thành `2.0f..3.0f` nếu muốn khe nứt hẹp hơn.
  - `COIN_SCALE = 1.0f` — tăng lên `2.0f` nếu nhìn từ dưới đất 25 block thấy đồng xu hơi nhỏ.
- Trong `gradle.properties`:
  - Nếu GitHub Actions báo không tìm thấy version GeckoLib/Loom/Fabric nào, cập nhật lại `loom_version`, `loader_version`, `fabric_version`, hoặc `geckolib_version` tương ứng trên Modrinth / Fabric Meta.
