# 相机边框水印（Camera Frame Watermark）

一个离线运行的 Android 照片边框水印工具。选择照片、选择相机品牌字标、编辑机身/镜头/拍摄参数，生成带底部信息栏的相机风格边框，并保存 JPEG 到系统相册。

## 当前版本功能
- 从 Android 系统照片选择器导入单张照片
- Nikon、Canon、Sony、Fujifilm、Leica、Panasonic、OM SYSTEM、Olympus、Hasselblad、Ricoh 等品牌文字字标
- 自定义品牌文字、相机型号、镜头名称、快门/光圈/ISO、小标题
- 白/黑/暖灰/香槟金边框，边框宽度可调
- 本地 Bitmap/Canvas 合成，不上传照片
- JPEG 96% 质量导出到 `Pictures/CameraFrame`
- GitHub Actions 自动构建 APK

> 品牌选项当前以文字字标呈现，不包含厂商官方图形 Logo 文件。商标名称仅用于用户自用识别；如需使用官方图形，请自行提供拥有使用权的透明 PNG 素材。当前版本尚未实现自定义图片 Logo 上传、批量处理和 EXIF 自动读取。

## GitHub 自动构建 APK
1. 在 GitHub 新建一个空仓库，例如 `camera-frame-watermark`。
2. 将本项目全部文件上传到仓库根目录（确保 `.github/workflows/android.yml` 也上传）。
3. 打开仓库的 **Actions** 页面，选择 **Build Android APK**，点击 **Run workflow**；推送到 `main` / `master` 也会自动构建。
4. 构建完成后打开该次 workflow 运行记录，在 **Artifacts** 下载 `camera-frame-watermark-debug`，解压得到 `app-debug.apk`。
5. 将 APK 下载到 Android 手机，允许安装此来源的应用后安装。

## 本地构建
需要 Android Studio / Android SDK、JDK 17、Gradle 8.9：

```bash
gradle assembleDebug
```

APK 输出路径：`app/build/outputs/apk/debug/app-debug.apk`

## 技术栈
Kotlin、Jetpack Compose、Android Photo Picker、Android Bitmap/Canvas、MediaStore、GitHub Actions。

## 开源参考
- Prism: https://github.com/Markus1394/Prism （水印模板、Logo 选择与 EXIF 信息布局思路）
- EasyWatermark: https://github.com/rosuH/EasyWatermark （本地处理、图片/文字水印与隐私思路）

本项目为独立实现，不复制上述项目代码或素材。
