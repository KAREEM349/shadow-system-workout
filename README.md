# Shadow System Workout

تطبيق أندرويد (Kotlin + Jetpack Compose) لنظام تدريب يومي: مهام تمرين متجددة كل يوم، سكور ونقاط خبرة، رتب، ومنطقة عقاب تحظر تطبيقات معينة عند التقصير.

## البناء

```bash
gradle assembleDebug
```

الـAPK بيطلع في `app/build/outputs/apk/debug/app-debug.apk`.

أو من GitHub: كل push على `main` بيشغّل `.github/workflows/build-apk.yml`، وبيطلع APK في صفحة Releases (tag `v1.0`).

## الصلاحيات المطلوبة على الجهاز

- خدمة إمكانية الوصول (Accessibility) — لمراقبة فتح التطبيقات المحظورة.
- الظهور فوق التطبيقات الأخرى (Overlay) — لإظهار شاشة منطقة العقاب.
- إشعارات، ومنبه دقيق (للتحديث عند منتصف الليل).

## بنية المشروع

- `app/src/main/java/com/shadowsystem/workout/domain/engine/` — محرك توليد المهام اليومية والرتب.
- `app/src/main/java/com/shadowsystem/workout/data/local/` — التخزين المحلي (SharedPreferences).
- `app/src/main/java/com/shadowsystem/workout/ui/` — واجهات Compose (الحالة، العقاب، الإعدادات).
- `app/src/main/java/com/shadowsystem/workout/service/` — خدمات الحظر والتنبيهات والمنبه.
