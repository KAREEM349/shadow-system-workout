# Shadow System Workout

تطبيق أندرويد (Kotlin + Jetpack Compose) لنظام تدريب يومي: مهام تمرين متجددة كل يوم مع شرح وصورة لكل تمرين، نظام تغذية موفر بالمكافآت والبدائل، تنبيهات تلقائية طول اليوم وقبل منتصف الليل، وضع مذاكرة يكتم الإشعارات، سكور ونقاط خبرة ورتب، ومنطقة عقاب تحظر تطبيقات معينة عند التقصير.

## البناء

```bash
gradle assembleDebug
```

الـAPK بيطلع في `app/build/outputs/apk/debug/app-debug.apk`.

أو من GitHub: كل push على `main` بيشغّل `.github/workflows/build-apk.yml`، وبيطلع APK في صفحة Releases بالـtag اللي هو نسخة التطبيق.

## التوقيع

الـbuild بيستخدم مفتاح debug ثابت موجود في `keystore/debug.keystore` (كلمة السر `android`، الاسم `androiddebugkey`)، عشان كل نسخة جديدة تتحمّل فوق اللي قبلها من غير ما تحتاج تحذف التطبيق. المفتاح ده للتجربة الشخصية بس — لو هتنشر على Google Play لازم مفتاح release منفصل.

## الصلاحيات المطلوبة على الجهاز

- خدمة إمكانية الوصول (Accessibility) — لمراقبة فتح التطبيقات المحظورة.
- الظهور فوق التطبيقات الأخرى (Overlay) — لإظهار شاشة منطقة العقاب.
- الوصول للإشعارات (Notification access) — لتشغيل وضع المذاكرة (كتم كل الإشعارات ما عدا واتساب).
- إشعارات، ومنبه دقيق (للتنبيهات وتحديث منتصف الليل).

## بنية المشروع

- `app/src/main/java/com/shadowsystem/workout/domain/engine/` — محرك المهام اليومية والرتب (`WorkoutProgressionEngine`) ونظام التغذية (`NutritionEngine`).
- `app/src/main/java/com/shadowsystem/workout/data/local/` — التخزين المحلي (SharedPreferences).
- `app/src/main/java/com/shadowsystem/workout/ui/` — واجهات Compose (الحالة، تفاصيل المهمة، التغذية، العقاب، الإعدادات) ومكوّنات مشتركة.
- `app/src/main/java/com/shadowsystem/workout/service/` — خدمات الحظر والتنبيهات والمنبه ووضع المذاكرة.
