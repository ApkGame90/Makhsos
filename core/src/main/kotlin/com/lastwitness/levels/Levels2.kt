package com.lastwitness.levels

/** Levels 6–10. */
object Levels2 {
    val l6 = LevelDef(
        id = 6, title = "خیابان بارانی", place = "خیابان آژانس — قزوین", time = "۱۶ مهر ۱۳۸۷ — ساعت ۲۲:۱۰",
        theme = Theme.STREET, weather = Weather.HEAVY_RAIN, width = 1180, spawnX = 60, exitX = 1120, exitLabel = "ادامه — به‌سوی اداره ثبت",
        intro = listOf("باران از غروب بند نیامده.", "حمید گفت چیزی از جیب مردِ مهمان توی جوی آب افتاد. اگر هنوز آن‌جاست، فقط زیر نور چراغ پیدایش می‌کنی."),
        outro = listOf("فندکی با حروف «ن.ش» و کارتی از آژانس ستاره.", "کسی که پروین را دید، عمداً ردّ نگذاشته بود؛ اما باران همه‌چیز را آشکار می‌کند."),
        objectives = listOf(
            Objective("l6_card", "ماشین آژانس را بررسی کن"),
            Objective("l6_dispatcher", "از مسئول آژانس بازجویی کن"),
            Objective("l6_lighter", "چیزی را که از جیب مرد افتاده پیدا کن")
        ),
        props = listOf(
            PropDef("streetlamp", 200), PropDef("streetlamp", 500), PropDef("streetlamp", 940), PropDef("booth", 330), PropDef("newsstand", 580),
            PropDef("trash", 130), PropDef("tree", 1060, 1), PropDef("bench", 780), PropDef("puddle", 300), PropDef("puddle", 610), PropDef("puddle", 880), PropDef("sign", 1010, 1)
        ),
        hotspots = listOf(
            Hotspot("booth", 330, "booth", "باجهٔ تلفن", text = "همین‌جا پروین آن شب زنگ زد. شیشه‌ها بخار گرفته و ریسهٔ باران روی آن می‌دود.", flags = listOf("l6_booth"), anim = "examine"),
            Hotspot("disp", 540, "stool", "مسئول آژانس", npc = "dispatcher", dialogue = "d_l6_dispatcher", facing = -1, anim = "talk", flags = listOf("l6_dispatcher")),
            Hotspot("taxi", 720, "car", "ماشین آژانس", v = 0, anim = "examine", sfx = "pickup",
                text = "ماشین سفید با چراغ سقفی. زیر برف‌پاک‌کن یک کارت چسبیده: آژانس «ستاره». پشتش با خودکار یادداشتی نوشته‌اند.",
                evidence = listOf("e_agency_card"), flags = listOf("l6_card", "ev:e_agency_card")),
            Hotspot("gutter", 900, "puddle", "جوی آب کنار آژانس", showIf = "l6_hint", anim = "examine", sfx = "pickup", radius = 34,
                text = "زیر برگ‌های خیس، چیزی برق می‌زند: یک فندک نقره‌ای. روی آن «ن.ش» حک شده. هنوز بوی بنزین می‌دهد.",
                evidence = listOf("e_lighter"), flags = listOf("l6_lighter"))
        ),
        music = "noir", ambience = "rain", tone = 0, dark = 0.8f
    )

    val l7 = LevelDef(
        id = 7, title = "اتاق بایگانی", place = "بایگانی اداره ثبت اسناد — قزوین", time = "۱۷ مهر ۱۳۸۷ — ساعت ۰۹:۰۰",
        theme = Theme.ARCHIVE, weather = Weather.DUST, width = 1000, spawnX = 60, exitX = 940, exitLabel = "خروج از بایگانی",
        intro = listOf("ردیف‌هایی از اسناد که هیچ‌کس سال‌هاست سراغشان نرفته.", "پروین ۲۹ سال این‌جا کار کرد. اگر چیزی پنهان کرده، همین‌جا پنهانش کرده."),
        outro = listOf("امضای پای گزارش آتش‌سوزی...", "امضای پدرم. هیچ‌وقت نمی‌دانستم او در آن شب آنجا بوده است."),
        objectives = listOf(
            Objective("l7_karimi", "اجازهٔ ورود به قفسه‌ها را از بایگان بگیر"),
            Objective("l7_index", "فهرست کارتی را جست‌وجو کن"),
            Objective("l7_folder", "پوشهٔ درست را از کابینت ۱۷ پیدا کن")
        ),
        props = listOf(
            PropDef("archive", 140, 0), PropDef("archive", 260, 1), PropDef("archive", 380, 2), PropDef("archive", 640, 3), PropDef("archive", 760, 4), PropDef("archive", 880, 5),
            PropDef("ceilamp", 200, 1), PropDef("ceilamp", 520, 1), PropDef("ceilamp", 820, 1), PropDef("desk", 500, 3), PropDef("chair", 560, 0), PropDef("ladder", 320), PropDef("papers", 700)
        ),
        hotspots = listOf(
            Hotspot("karimi", 450, "desk", "آقای کریمی", npc = "karimi", dialogue = "d_l7_karimi", facing = 1, anim = "talk", flags = listOf("l7_karimi")),
            Hotspot("index", 330, "cabinet", "فهرست کارتی", v = 1, requires = "l7_karimi", lockedText = "بایگان اجازه نداده، باید اول با او صحبت کنم.", sfx = "drawer", anim = "interact",
                text = "کارت: «سند ۷۹/۱۲۴ — کابینت ۱۷ — آخرین امانت: پروین کیانی، شهریور ۱۳۸۷.» همین چند هفتهٔ پیش.", flags = listOf("l7_index")),
            Hotspot("cab17", 700, "cabinet", "کابینت شمارهٔ ۱۷", v = 1, requires = "ev:e_key", lockedText = "این کابینت قفل دارد و کلیدش را ندارم.", puzzle = "pz_folder", sfx = "drawer", anim = "interact",
                text = "در پوشه: کپی کاربن سند ۷۹/۱۲۴ و گزارش آتش‌سوزی ۲۴ آذر ۱۳۷۹. در پایین گزارش امضای «سروان ناصر نادری»... پدر من.",
                evidence = listOf("e_deed", "e_fire_report"), flags = listOf("l7_folder", "l7_father"))
        ),
        music = "tense", ambience = "room", tone = 0
    )

    val l8 = LevelDef(
        id = 8, title = "تناقض", place = "اتاق کارآگاه — اداره پلیس", time = "۱۸ مهر ۱۳۸۷ — ساعت ۲۱:۳۰",
        theme = Theme.OFFICE, weather = Weather.DUST, width = 920, spawnX = 60, exitX = 860, exitLabel = "رفتن به کتاب‌فروشی بهرام",
        intro = listOf("شب. اداره خالی است و فقط چراغ اتاق تو روشن است.", "مدارک را کنار هم بگذار؛ دروغ همیشه یک جا می‌لنگد."),
        outro = listOf("گزارش اولیه دروغ می‌گفت. کسی مرگ پروین را به زمان دیگری منتقل کرده بود.", "و دستور لغو کالبدشکافی مُهر همین اداره را دارد."),
        objectives = listOf(
            Objective("l8_lie", "گزارش اولیه را با صورت‌حساب تلفن مقایسه کن (از بخش «مدارک»، دو مدرک را به هم ربط بده)"),
            Objective("l8_report", "جملهٔ دروغ را در گزارش پیدا کن"),
            Objective("l8_doctor", "با دکتر سلیمی صحبت کن")
        ),
        props = listOf(
            PropDef("window", 120, 3), PropDef("window", 700, 3), PropDef("rug", 480, 2), PropDef("chair", 430, 1), PropDef("lamp", 560), PropDef("clock", 380),
            PropDef("cabinet", 800, 1), PropDef("plant", 30), PropDef("frame", 640, 2), PropDef("heater", 210), PropDef("ceilamp", 300, 0), PropDef("ceilamp", 620, 0)
        ),
        hotspots = listOf(
            Hotspot("board8", 300, "board", "تابلوی مدارک", anim = "notes",
                text = "همهٔ مدارک را روی تابلو چیدم. برای مقایسه، دکمهٔ «مدارک» را بزن، دو مدرک را انتخاب کن و «بررسی ارتباط» را بزن.", flags = listOf("l8_board")),
            Hotspot("desk8", 490, "desk", "نسخهٔ گزارش", v = 0, puzzle = "pz_report", requires = "l8_lie", anim = "examine",
                lockedText = "هنوز دلیلی برای متهم کردن گزارش ندارم. باید مدارک را مقایسه کنم.",
                text = "بله؛ زمان مرگ دروغ بود. گزارش را عمداً به ساعت ۲۱ تا ۲۲ منتقل کرده‌اند تا ربطی به تماس و رسید پیدا نکند.", flags = listOf("l8_report")),
            Hotspot("doctor", 690, "chair", "دکتر سلیمی", npc = "doctor", dialogue = "d_l8_doctor", facing = -1, anim = "talk", flags = listOf("l8_doctor", "met_doctor"), v = 1)
        ),
        music = "noir", ambience = "office", tone = 0, dark = 0.9f
    )

    val l9 = LevelDef(
        id = 9, title = "چهرهٔ آشنا", place = "کتاب‌فروشی کهنه — بازار قزوین", time = "۱۹ مهر ۱۳۸۷ — ساعت ۱۷:۰۰",
        theme = Theme.SHOP, weather = Weather.DUST, width = 960, spawnX = 60, exitX = 900, exitLabel = "ادامه — ردّ شبانه",
        intro = listOf("بوی کاغذ قدیمی و چای دارچینی.", "مردی که سال‌ها همکار پدرت بود، حالا پشت این پیشخوان نشسته است؛ و تو را می‌شناسد."),
        outro = listOf("پدرم مجبور شد، نه انتخاب کرد.", "اگر او نخواسته بود، چه کسی خواست؟"),
        objectives = listOf(
            Objective("l9_talk", "با استاد بهرام حرف بزن"),
            Objective("l9_photo", "عکس روی دیوار را ببین"),
            Objective("l9_letter", "داخل کشوی پیشخوان را بگرد")
        ),
        props = listOf(
            PropDef("bookrack", 110, 0), PropDef("bookrack", 230, 1), PropDef("bookrack", 350, 2), PropDef("bookrack", 740, 3), PropDef("bookrack", 850, 4),
            PropDef("ceilamp", 210, 0), PropDef("ceilamp", 600, 0), PropDef("rug", 440, 0), PropDef("lamp", 660), PropDef("samovar", 540), PropDef("plant", 20)
        ),
        hotspots = listOf(
            Hotspot("bahram", 470, "counter", "استاد بهرام", npc = "bahram", dialogue = "d_l9_bahram", facing = 1, anim = "talk", v = 1, flags = listOf("l9_talk")),
            Hotspot("photo9", 610, "frame", "عکس روی دیوار", v = 0, anim = "examine",
                text = "عکسی از سال ۱۳۷۸: بهرام جوان در کنار مردی با لباس پلیس که لبخند می‌زند... پدر من. زیرش نوشته: «همکاران، ۱۳۷۸».", flags = listOf("l9_photo")),
            Hotspot("drawer9", 560, "dresser", "کشوی پشت پیشخوان", requires = "l9_talk", lockedText = "بدون صحبت با بهرام نباید به وسایلش دست بزنم.", sfx = "drawer", anim = "interact",
                text = "در کشو، نشان فلزی پدرم و پاکتی که حالا نامه‌اش را خوانده‌ام. این مرد سال‌ها آن را نگه داشته بود.",
                evidence = listOf("e_old_badge", "e_father_letter"), flags = listOf("l9_letter"))
        ),
        music = "calm", ambience = "room", tone = 1
    )

    val l10 = LevelDef(
        id = 10, title = "ردپا", place = "پشت خانهٔ پروین — کوچهٔ بهار", time = "۲۰ مهر ۱۳۸۷ — ساعت ۰۱:۳۰",
        theme = Theme.ALLEY, weather = Weather.FOG, width = 1120, spawnX = 60, exitX = 1060, exitLabel = "ادامه — انبار قدیمی",
        intro = listOf("مه در کوچه‌ها پخش شده و صدای قدم‌ها را می‌بلعد.", "اگر شب حادثه کسی از این‌جا رد شده، گل نمناک هنوز یادش هست."),
        outro = listOf("چکمهٔ شمارهٔ ۴۳، ردّ لاستیکی سنگین، و ردّ کفش کوچکی.", "سه نفر آن شب در این کوچه بودند؛ و یکی هنوز زنده است."),
        objectives = listOf(
            Objective("l10_cast", "ردّ چکمه را قالب‌گیری کن"),
            Objective("l10_tire", "ردّ لاستیک را پیدا کن"),
            Objective("l10_order", "رویدادهای آن شب را بازسازی کن"),
            Objective("l10_link", "دو مدرک ردّ پا و لاستیک را به هم ربط بده (از بخش «مدارک»)")
        ),
        props = listOf(
            PropDef("door", 200, 2), PropDef("streetlamp", 340), PropDef("trash", 560), PropDef("puddle", 470), PropDef("puddle", 780), PropDef("barrel", 700),
            PropDef("boxes", 620), PropDef("streetlamp", 900), PropDef("door", 1000, 2), PropDef("pillar", 1100, 0, true)
        ),
        hotspots = listOf(
            Hotspot("print", 260, "prints", "ردّ چکمه", anim = "examine", sfx = "pickup",
                text = "ردّ چکمهٔ شمارهٔ ۴۳ در گل نمناک؛ پاشنهٔ راست عمیق‌تر است. صاحبش کمی لنگ می‌زند. با گچ قالب می‌گیرم.",
                evidence = listOf("e_cast"), flags = listOf("l10_cast")),
            Hotspot("tire", 520, "tracks", "ردّ لاستیک", anim = "examine", sfx = "pickup",
                text = "ردّ پهن لاستیک؛ خیلی پهن‌تر از ماشین‌های آژانس. کسی با خودروی سنگین‌تری آن شب آمده بود.",
                evidence = listOf("e_tire"), flags = listOf("l10_tire")),
            Hotspot("butt", 690, "papers", "ته‌سیگار", anim = "examine", sfx = "pickup",
                text = "ته‌سیگاری با فیلتر طلایی. سیگار ارزانی نیست؛ کسی که این‌جا ایستاده بود، منتظر بود.", evidence = listOf("e_butt"), flags = listOf("l10_butt")),
            Hotspot("small", 880, "prints", "ردّ کوچک", v = 1, requires = "l10_cast", lockedText = "هنوز نمی‌دانم دنبال چه می‌گردم.", anim = "examine",
                text = "ردّ کفش کوچکی. کسی کوچک‌تر از بقیه آن‌جا بوده، دور از خودروها... و فقط تا در پشتی آمده.", flags = listOf("l10_small")),
            Hotspot("sketch", 990, "poster", "دیوار صحنه", v = 1, requires = "l10_small", lockedText = "ردّها را کامل نکرده‌ام.", puzzle = "pz_events", anim = "notes", sfx = "paper",
                text = "با ردّها، صحنهٔ شب حادثه را روی دفترچه رسم می‌کنم. این‌جا بیش از دو نفر بودند.", flags = listOf("l10_order"))
        ),
        music = "tense", ambience = "street", tone = 0, dark = 0.75f
    )
}
