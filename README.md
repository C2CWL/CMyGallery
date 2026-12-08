# CMy相册（CMyGallery）

面向 Android 的独立开源相册。可浏览和整理照片、视频，使用本地保险库、照片编辑与智能分类。项目由 [C2CWL](https://github.com/C2CWL) 维护。

- [发行版](https://github.com/C2CWL/CMyGallery/releases) · [问题反馈](https://github.com/C2CWL/CMyGallery/issues)
- Android 应用 ID：`com.c2cwl.cmygallery`；以本仓库发布的 APK 为准。

## 从旧包切换

新应用 ID 会独立安装。先用旧包导出应用备份，再在新包恢复并核对收藏、设置和保险库。仅隐藏相册不等于加密；不要在验证恢复之前卸载旧包或删除原文件。原来保存在系统共享相册的照片不用重传。

## 构建与来源

需要 JDK 21 和项目指定的 Android SDK、NDK、CMake。可用 Gradle Wrapper 构建调试包：

```sh
./gradlew ':app:assembleArm64-v8aNoMLDebug'
```

本项目以 [ReFra 5.2.2](https://github.com/IacobIonut01/ReFra/releases/tag/5.2.2) 为基础独立维护，保留旧照片编辑器。原项目及第三方组件的版权和许可继续有效，详见 [LICENSE](LICENSE) 和 [来源与版权](NOTICE.md)。
