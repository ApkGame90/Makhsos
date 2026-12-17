package com.lastwitness.levels

/** Levels 11–15. */
object Levels3 {
    val l11 = LevelDef(
        id = 11, title = "پروندهٔ دوم", place = "انبار قدیمی — بلوار شمال", time = "۲۱ مهر ۱۳۸۷ — ساعت ۱۰:۰۰",
        theme = Theme.WAREHOUSE, weather = Weather.DUST, width = 1120, spawnX = 60, exitX = 1060, exitLabel = "خروج از انبار",
        intro = listOf("همان انبار عکس. همان زمینی که سند ۷۹/۱۲۴ از آن حرف می‌زد.", "اگر پروین به شاهدی نیاز داشت، لابد اسم او در یک پروندهٔ دیگر بود."),
        outro = listOf("اکبر شریفی، نگهبان شب: «خودکشی». بدون سلاح. بدون شاهد.", "پروین‌ همین پرونده را پیدا کرده بود. و بهایش را داد."),
        objectives = listOf(
            Objective("l11_stencil", "شمارهٔ محموله را روی جعبه‌ها پیدا کن"),
            Objective("l11_file", "صندوق فلزی را باز کن"),
            Objective("l11_ledger", "دفتر انبار را بخوان"),
            Objective("l11_link", "پروندهٔ شریفی را با گزارش آتش‌سوزی به هم ربط بده (بخش «مدارک»)")
        ),
        props = listOf(
            PropDef("rack", 220, 0), PropDef("rack", 360, 1), PropDef("rack", 900, 0), PropDef("barrel", 120), PropDef("crate", 600, 2), PropDef("boxes", 740),
            PropDef("ladder", 660), PropDef("ceilamp", 250, 0), PropDef("ceilamp", 620, 0), PropDef("ceilamp", 960, 0), PropDef("window", 480, 1), PropDef("puddle", 800)
        ),
        hotspots = listOf(
            Hotspot("mahdavi11", 130, "stool", "گروهبان مهدوی", npc = "mahdavi", dialogue = "d_l11_mahdavi", facing = 1, anim = "talk"),
            Hotspot("stencil", 520, "crate", "جعبه‌های شماره‌دار", v = 0, anim = "examine",
                text = "روی جعبه‌ها با استنسیل نوشته‌اند: «محموله ۴۱۷۳ — بلوار شمال — آذر ۷۹». همین شمارهٔ آخرین محموله است.", flags = listOf("l11_stencil")),
            Hotspot("safe11", 800, "safe", "صندوق فلزی", puzzle = "pz_crate", requires = "l11_stencil", lockedText = "صندوق قفل رمزی دارد؛ رمزش را نمی‌دانم.", anim = "interact", sfx = "drawer",
                text = "در پوشهٔ کهنه: «اکبر شریفی — نگهبان شب — ۲۵ آذر ۱۳۷۹ — ثبت‌شده: خودکشی». هیچ سلاحی ذکر نشده.",
                evidence = listOf("e_sharifi_file"), flags = listOf("l11_file", "met_akbar")),
            Hotspot("ledger", 980, "desk", "دفتر انبار", v = 3, anim = "examine",
                text = "دفتر ورود و خروج. شب ۲۴ آذر ۱۳۷۹: «نگهبان شب: اکبر شریفی و حمید سبزی». نام سومی با لاک پاک شده است.",
                evidence = listOf("e_ledger"), flags = listOf("l11_ledger"))
        ),
        music = "tense", ambience = "room", tone = 0, dark = 0.9f
    )

    val l12 = LevelDef(
        id = 12, title = "سکوت", place = "اتاق بازجویی — اداره پلیس", time = "۲۲ مهر ۱۳۸۷ — ساعت ۱۴:۰۰",
        theme = Theme.INTERROGATION, weather = Weather.NONE, width = 800, spawnX = 70, exitX = 730, exitLabel = "خروج از اتاق بازجویی",
        intro = listOf("زنی که ۹ سال سکوت کرده، پشت این میز نشسته است.", "اینجا فشار کار نمی‌کند؛ باید یاد بگیری چه موقع حرف بزنی و چه موقع ساکت بمانی."),
        outro = listOf("نیمی از نوار. صدای اکبر شریفی و ... صدای پروین.", "حقیقت بخش‌بخش روی میز جمع می‌شود."),
        objectives = listOf(
            Objective("l12_done", "با پرسش‌های درست، دو تناقض در گفته‌های مهری خانم بیابید"),
            Objective("ev:e_cassette_a", "نیمهٔ اول نوار کاست را بگیر")
        ),
        props = listOf(
            PropDef("mirror", 180), PropDef("ceilamp", 400, 0), PropDef("chair", 360, 0), PropDef("chair", 520, 0), PropDef("locker", 650), PropDef("poster", 90, 0)
        ),
        hotspots = listOf(
            Hotspot("mehri", 470, "table", "مهری شریفی", npc = "mehri", interrogation = "int_mehri", facing = -1, anim = "talk", evidence = listOf("e_cassette_a"), flags = listOf("met_mehri", "met_akbar")),
            Hotspot("mirror12", 190, "mirror", "شیشهٔ یک‌طرفه", anim = "examine", text = "فقط انعکاس خودم را می‌بینم. نفر آن طرف شیشه هم چیزی نمی‌گوید.")
        ),
        music = "tense", ambience = "room", tone = 0, dark = 0.85f
    )

    val l13 = LevelDef(
        id = 13, title = "حقیقت ناقص", place = "اتاق اجاره‌ای حمید — کوی نواب", time = "۲۳ مهر ۱۳۸۷ — ساعت ۱۹:۰۰",
        theme = Theme.HOME, weather = Weather.NONE, width = 960, spawnX = 60, exitX = 900, exitLabel = "بازگشت به اداره",
        intro = listOf("یک اعتراف‌نامه پیدا شده. پرونده قرار است بسته شود.", "اما چیزی در این حقیقتِ مرتب، درست نیست؛ حقیقت معمولاً این‌قدر تمیز نیست."),
        outro = listOf("حمید در آن شب آن‌جا بود؛ این بخشی از حقیقت است.", "اما قاتل نبود. اعتراف‌نامه ساخته شده بود تا همه چیز به او ختم شود."),
        objectives = listOf(
            Objective("l13_fazeli", "با سرهنگ فاضلی صحبت کن"),
            Objective("l13_confession", "اعتراف‌نامه را پیدا کن"),
            Objective("l13_forged_puzzle", "جعل را ثابت کن"),
            Objective("l13_envelope", "چیزی را که نتوانسته‌اند پنهان کنند، پیدا کن")
        ),
        props = listOf(
            PropDef("bed", 140), PropDef("window", 400, 1), PropDef("rug", 620, 2), PropDef("heater", 770), PropDef("ceilamp", 260, 0), PropDef("ceilamp", 640, 0),
            PropDef("frame", 520, 2), PropDef("chair", 500, 0), PropDef("plant", 40, 0, true)
        ),
        hotspots = listOf(
            Hotspot("fazeli13", 290, "stool", "سرهنگ فاضلی", npc = "fazeli", dialogue = "d_l13_fazeli", facing = 1, anim = "talk", flags = listOf("l13_fazeli")),
            Hotspot("conf", 450, "desk", "میز حمید", v = 3, requires = "l13_fazeli", lockedText = "بهتر است اول با سرهنگ صحبت کنم.", anim = "examine",
                text = "روی میز، نامهٔ اعتراف با امضای حمید. خط نامه فوق‌العاده مرتب و یکنواخت است؛ مثل نوشتهٔ کسی که فرصت داشته بنویسد، نه کسی که در وحشت فرار می‌کند.",
                evidence = listOf("e_confession"), flags = listOf("l13_confession")),
            Hotspot("cmp", 620, "poster", "مقایسهٔ دست‌خط", v = 2, requires = "l13_confession", lockedText = "هنوز چیزی ندارم که مقایسه کنم.", puzzle = "pz_forged", anim = "notes",
                text = "با یادداشت‌های واقعی حمید مقایسه کردم: این نامه ساختگی است. کسی می‌خواسته او را قاتل جلوه دهد.", flags = listOf("l13_forged_puzzle", "l13_forged")),
            Hotspot("wardrobe", 790, "dresser", "کمد لباس", requires = "l13_confession", lockedText = "...", anim = "interact", sfx = "drawer",
                text = "زیر لباس‌ها پاکتی پر از پول با یادداشت پروین: «حمید، فقط شاهد باش. پول فرار نیست؛ برای دادگاه است.»",
                evidence = listOf("e_envelope"), flags = listOf("l13_envelope"))
        ),
        music = "calm", ambience = "room", tone = 1, dark = 0.9f
    )

    val l14 = LevelDef(
        id = 14, title = "دخالت", place = "اتاق کارآگاه — اداره پلیس (شب)", time = "۲۴ مهر ۱۳۸۷ — ساعت ۰۲:۱۰",
        theme = Theme.OFFICE, weather = Weather.NONE, width = 960, spawnX = 60, exitX = 900, exitLabel = "ادامه — خانهٔ پروین",
        intro = listOf("اتاقت را زیر و رو کرده‌اند.", "نه پنجره‌ای شکسته، نه قفلی. کسی که آمده بود، پیش از تو همه‌چیز را می‌دانست."),
        outro = listOf("«به همه اعتماد نکن» ... و یک کلید.", "کسی از درون اداره مراقب توست؛ اما شاید همان کس هم می‌خواهد شاهد آخر پیدا شود."),
        objectives = listOf(
            Objective("l14_entry", "شیوهٔ ورود سارق را کشف کن"),
            Objective("l14_message", "پیام روی ضبط صوت را گوش کن"),
            Objective("l14_locker", "کمد شمارهٔ ۹ را باز کن")
        ),
        props = listOf(
            PropDef("window", 230, 3), PropDef("window", 700, 3), PropDef("board", 560, 2), PropDef("chair", 360, 1), PropDef("lamp", 470), PropDef("rug", 420, 2),
            PropDef("cabinet", 650, 1), PropDef("heater", 120), PropDef("papers", 330)
        ),
        hotspots = listOf(
            Hotspot("guard14", 110, "stool", "پاسبان شب", npc = "guard", dialogue = "d_l14_guard", facing = 1, anim = "talk", v = 0),
            Hotspot("window14", 230, "window", "قفل پنجره", v = 3, puzzle = "pz_entry", anim = "examine",
                text = "پنجره سالم است، قفل دست‌نخورده. کسی با کلید وارد شده؛ و هیچ‌کس جز کارکنان اداره کلید این در را ندارد.", flags = listOf("l14_entry")),
            Hotspot("note14", 360, "desk", "یادداشت روی میز", v = 3, anim = "examine", sfx = "paper",
                text = "کاغذی با خط خوش‌خط: «به همه اعتماد نکن. پروین فقط یک شاهد نبود. شاهد آخر هنوز زنده است. زیرزمین.»",
                evidence = listOf("e_unknown_note"), flags = listOf("l14_note", "met_unknown")),
            Hotspot("tape14", 470, "tape", "ضبط صوت", dialogue = "d_l14_tape", anim = "interact", sfx = "click", flags = listOf("l14_message")),
            Hotspot("shadow", 800, "plant", "سایه‌ای در تاریکی", npc = "unknown", showIf = "l14_message", facing = -1, anim = "examine",
                text = "کسی آن‌جا ایستاده بود... تا نزدیک شدم، رفته بود. فقط ردّ گل روی زمین و بوی سیگارِ گران‌قیمت.", flags = listOf("l14_shadow")),
            Hotspot("locker14", 690, "locker", "کمد شمارهٔ ۹", requires = "l14_message", lockedText = "این کمد قفل رمزی دارد... رمزش چیست؟", puzzle = "pz_locker", anim = "interact", sfx = "drawer",
                text = "داخل کمد پاکتی بود: نسخهٔ کامل سند ۷۹/۱۲۴ با سه امضا؛ یکی از آنها «ناصر نادری». امضای پدرم می‌لرزد.",
                evidence = listOf("e_deed_full"), flags = listOf("l14_locker"))
        ),
        music = "tense", ambience = "office", tone = 1, dark = 0.7f
    )

    val l15 = LevelDef(
        id = 15, title = "آخرین شاهد", place = "زیرزمین خانهٔ پروین", time = "۲۴ مهر ۱۳۸۷ — ساعت ۰۴:۴۰",
        theme = Theme.CELLAR, weather = Weather.DUST, width = 1120, spawnX = 60, exitX = 1060, exitLabel = "بالا آمدن از زیرزمین",
        intro = listOf("زیرزمینی که هیچ‌کس سراغش نرفته بود.", "ناشناس نوشت: «قبل از آنها برو.» اگر کسی زنده مانده، همین‌جاست."),
        outro = listOf("نوار کامل شد. صدای پروین. صدای تهدید. صدای مردی آرام و سرد.", "نام او دقیقاً در جایی پاک شده که نوار خراب است.",
            "حقیقت بزرگ آشکار شد: آتش‌سوزی ۱۳۷۹، سند جعلی ۷۹/۱۲۴، مرگ اکبر شریفی و مرگ پروین، همه به یک زنجیره وصل‌اند؛ و پدرم قربانی همان زنجیره بود.",
            "اما کسی که زنجیره را در دست دارد، هنوز نامی ندارد.", "پایان فصل اول: پرونده خاموش."),
        objectives = listOf(
            Objective("l15_hatch", "دریچهٔ زیرزمین را باز کن"),
            Objective("l15_nasrin", "با آخرین شاهد صحبت کن"),
            Objective("l15_join", "دو نیمهٔ نوار را به هم ربط بده (بخش «مدارک»)"),
            Objective("l15_tape", "نوار کامل را بشنو")
        ),
        props = listOf(
            PropDef("jars", 440), PropDef("jars", 560, 1), PropDef("lamp", 300), PropDef("lamp", 760), PropDef("lamp", 1000), PropDef("barrel", 880), PropDef("barrel", 910),
            PropDef("crate", 960, 1), PropDef("stairs", 140), PropDef("boxes", 660), PropDef("pillar", 1090, 0, true)
        ),
        hotspots = listOf(
            Hotspot("photo15", 130, "frame", "قاب عکس کنار دریچه", v = 1, anim = "examine", text = "عکس دختری نوجوان با روسری. پشت عکس نوشته شده: «نسرین — ۱۸/۰۳».", flags = listOf("l15_photo")),
            Hotspot("hatch", 230, "door", "دریچهٔ چوبی", v = 2, puzzle = "pz_hatch", anim = "door", sfx = "door", open = true,
                text = "دریچه باز شد. از شکاف قفسه‌ها صدای نفسی می‌آید.", flags = listOf("l15_hatch")),
            Hotspot("nasrin", 700, "boxes", "نسرین", npc = "nasrin", dialogue = "d_l15_nasrin", requires = "l15_hatch", lockedText = "هنوز نمی‌توانم وارد شوم.", showIf = "l15_hatch", facing = -1, anim = "talk", flags = listOf("l15_nasrin")),
            Hotspot("tape15", 900, "tape", "ضبط صوت پروین", requires = "l15_join", lockedText = "باید اول دو نیمهٔ نوار را کنار هم بگذارم (بخش «مدارک» ← ارتباط).", puzzle = "pz_tape", anim = "interact", sfx = "click",
                text = "نوار را در ضبط می‌گذارم. صدای پروین، تهدید، و صدای مردی که آرام حرف می‌زند... نامش در نوار نیست.",
                evidence = listOf("e_tape_full"), flags = listOf("l15_tape"))
        ),
        music = "menu", ambience = "room", tone = 0, dark = 0.65f
    )
}
