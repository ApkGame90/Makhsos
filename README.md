# آخرین شاهد — THE LAST WITNESS (فصل اول: پرونده خاموش)

بازی جنایی/معمایی داستان‌محور، Kotlin بومی (بدون Unity/Godot/Flutter/WebView/HTML).
ساختار: یک هستهٔ مشترک Kotlin (`core`) + نمایش اندروید (`app`) + نمایش ویندوز (`desktop`).

## نصب APK روی اندروید
1. فایل `TheLastWitness-release.apk` را روی گوشی (اندروید ۷٫۰ / API 24 به بالا) کپی کنید.
2. در تنظیمات گوشی، «نصب از منابع ناشناس» را برای برنامهٔ فایل‌منیجر روشن کنید.
3. APK را باز و نصب کنید و «آخرین شاهد» را اجرا کنید. بازی آفلاین است و مجوز خاصی نمی‌خواهد.
   (با adb: `adb install TheLastWitness-release.apk`)

## اجرای نسخهٔ ویندوز
1. `TheLastWitness-Windows.zip` را استخراج کنید.
2. `TheLastWitness.bat` را اجرا کنید (JRE ۱۷ همراه بسته است؛ Java جدا لازم نیست).
3. کنترل‌ها: `A/D` یا `←/→` حرکت، `Shift` دویدن، `E/Space/Enter` تعامل، `N` دفترچه، `I` مدارک، `Esc` توقف، `F11` تمام‌صفحه. ماوس هم مثل لمس کار می‌کند.

## اجرا و ساخت در Android Studio
1. Android Studio (Koala یا جدیدتر) → Open → پوشهٔ `game` (همین پوشه).
2. JDK 17 (Embedded JDK) و SDK 34 را نصب کنید. فایل `local.properties` را با `sdk.dir=...` مسیر SDK خودتان بسازید.
3. ماژول `app` را روی دستگاه یا شبیه‌ساز اجرا کنید.
4. خط فرمان: `./gradlew :app:assembleDebug` یا `:app:assembleRelease` (خروجی: `app/build/outputs/apk`).
   - کلید امضای نسخهٔ release: `keystore/lastwitness.jks` (رمز: `lastwitness`) — فقط برای آزمایش؛ برای انتشار عمومی کلید خودتان را بسازید.
5. ویندوز: `./gradlew :desktop:fatJar` → `desktop/build/libs/TheLastWitness.jar` سپس `java -jar ...`.
6. آزمون‌ها: `./gradlew :core:test`.
7. ابزار عکس‌برداری QA بدون صفحه‌نمایش: `java -Djava.awt.headless=true -cp TheLastWitness.jar com.lastwitness.desktop.Snapshot <پوشه> all`

## ساختار پروژه (`core/src/main/kotlin/com/lastwitness/`)
| پوشه | مسئولیت |
|---|---|
| core | رابط‌های پلتفرم (Gfx, Audio, Storage)، ابزارهای رنگ/تصادفی/متن |
| engine | Engine: پشتهٔ صفحه‌ها، انتقال سینمایی، Toast، پیشرفت، ذخیره |
| renderer | PixelCanvas (رندر نرم‌افزاری)، Props، SceneArt (لایه‌های Parallax)، Lighting، باران/مه/غبار |
| characters / animation | ظاهر شخصیت‌ها، رندر پیکسلی، پورتره، ۹ انیمیشن آرش (Idle, Walk, Run, Turn, Examine, Interact, Talk, Take Notes, Open Door) |
| scenes | LevelScene (شبیه‌سازی/دوربین/نور) و PlayScreen (HUD و منطق تعامل) |
| levels | تعریف داده‌محور ۱۵ مرحله |
| dialogue | دیالوگ چندشاخه + DSL |
| investigation / evidence / inventory | بازجویی، معما، مدارک، ارتباط مدارک، نظریه‌ها، افراد |
| ui | منوها، دفترچه، مدارک، معما، بازجویی، کنترل لمسی |
| audio | تولید موسیقی و افکت‌ها با کد + AudioDirector |
| save / game | ذخیره خودکار/دستی، تنظیمات، GameState |
| tests (`core/src/test`) | آزمون‌های خودکار شامل شبیه‌سازی کامل ۱۵ مرحله |

## توضیح دربارهٔ داستان
فقط از یک رویداد واقعی به‌عنوان الهام اولیه استفاده شده است. همهٔ شخصیت‌ها، وقایع، دیالوگ‌ها، سرنخ‌ها و روابط تخیلی‌اند.
