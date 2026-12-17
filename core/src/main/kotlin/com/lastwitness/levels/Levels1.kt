package com.lastwitness.levels

/** Levels 1–5. */
object Levels1 {
    val l1 = LevelDef(
        id = 1, title = "شروع پرونده", place = "اداره پلیس قزوین", time = "۱۴ مهر ۱۳۸۷ — ساعت ۰۸:۱۵",
        theme = Theme.POLICE, weather = Weather.DUST, width = 920, spawnX = 60, exitX = 860, exitLabel = "خروج — به‌سوی خانهٔ پروین",
        intro = listOf("قزوین، مهر ۱۳۸۷.", "پاییزی که برگ‌هایش زودتر از همیشه ریخت.", "آرش نادری، کارآگاه ۲۷ ساله، امروز اولین پروندهٔ واقعی‌اش را می‌گیرد."),
        outro = listOf("پروین کیانی. ایست قلبی. بایگانی.", "اما کسی که هیچ‌وقت نپرسیده، هیچ‌وقت چیزی پیدا نمی‌کند.", "آرش کتش را برمی‌دارد و به‌سوی خانهٔ مقتول راه می‌افتد."),
        objectives = listOf(
            Objective("l1_file", "پروندهٔ اولیه را از سرهنگ فاضلی بگیر"),
            Objective("l1_report", "گزارش اولیهٔ محل را از گروهبان مهدوی بگیر"),
            Objective("l1_notebook", "اولین یادداشت را در دفترچه بنویس")
        ),
        props = listOf(
            PropDef("window", 190, 3), PropDef("window", 620, 3), PropDef("ceilamp", 120, 1), PropDef("ceilamp", 420, 1), PropDef("ceilamp", 720, 1),
            PropDef("flag", 30), PropDef("clock", 470), PropDef("poster", 800, 1), PropDef("frame", 360, 1),
            PropDef("bench", 140), PropDef("plant", 890), PropDef("trash", 500), PropDef("chair", 360, 1), PropDef("chair", 640, 0)
        ),
        hotspots = listOf(
            Hotspot("fazeli", 290, "desk", "سرهنگ فاضلی", npc = "fazeli", dialogue = "d_l1_fazeli", facing = 1, flags = listOf("l1_file"), anim = "talk", v = 1),
            Hotspot("mahdavi", 540, "desk", "گروهبان مهدوی", npc = "mahdavi", dialogue = "d_l1_mahdavi", facing = -1, flags = listOf("l1_report"), anim = "talk"),
            Hotspot("arash_desk", 740, "desk", "میز من", v = 3, anim = "notes",
                text = "میز کوچک من، کنار پنجرهٔ خاک‌گرفته. دفترچه را باز می‌کنم و اولین یادداشت را می‌نویسم: «پروین کیانی — ایست قلبی؟ چرا بایگانی؟»",
                flags = listOf("l1_notebook", "met_parvin")),
            Hotspot("l1_cab", 440, "cabinet", "کمد پرونده‌ها", text = "پرونده‌های سال‌های ۷۸ و ۷۹... زیر لایه‌ای از گردوغبار. شاید روزی لازم شوند.", sfx = "drawer"),
            Hotspot("l1_board", 880, "poster", "تابلوی اعلانات", text = "اعلامیهٔ گمشدگی‌ها و بخشنامه‌ها. هیچ‌کدام به پرونده‌ام ربطی ندارد... فعلاً.")
        ),
        music = "menu", ambience = "office", tone = 0
    )

    val l2 = LevelDef(
        id = 2, title = "خانهٔ خاموش", place = "خانهٔ پروین کیانی — کوی بهار", time = "۱۴ مهر ۱۳۸۷ — ساعت ۱۰:۳۰",
        theme = Theme.HOME, weather = Weather.DUST, width = 1040, spawnX = 60, exitX = 980, exitLabel = "خروج از خانه",
        intro = listOf("خانه‌ای قدیمی با سقف بلند و طاقچه‌هایی پر از کتاب.", "هنوز بوی چای و کاغذ کهنه می‌آید؛ کسی که این‌جا زندگی می‌کرد، چیزی را پنهان می‌کرد."),
        outro = listOf("دو فنجان، یک یادداشت پاره‌شده، یک کلید و عکسی که چهره‌اش خراشیده شده.", "پروین تنها نبود. و می‌دانست که مهمانش می‌آید."),
        objectives = listOf(
            Objective("l2_tea", "فنجان‌های چای را بررسی کن"),
            Objective("l2_note", "میز تحریر را بگرد"),
            Objective("l2_receipt", "سطل آشپزخانه را بررسی کن"),
            Objective("l2_drawer", "کشوی قفل‌شده را باز کن")
        ),
        props = listOf(
            PropDef("rug", 250, 0), PropDef("rug", 720, 1), PropDef("bookshelf", 100, 0), PropDef("window", 560, 2), PropDef("window", 330, 2),
            PropDef("ceilamp", 200, 0), PropDef("ceilamp", 620, 0), PropDef("sofa", 450, 0), PropDef("tv", 560), PropDef("heater", 780),
            PropDef("frame", 150, 1), PropDef("frame", 700, 2), PropDef("samovar", 860), PropDef("plant", 30, 0, true), PropDef("lamp", 380)
        ),
        hotspots = listOf(
            Hotspot("tea", 240, "tea", "میز چای", anim = "examine", sfx = "pickup",
                text = "دو فنجان چای. یکی نیمه‌پر و سرد؛ دیگری شسته شده و وارونه گذاشته‌اند. پروین تنها بود. پس چرا دو فنجان؟",
                evidence = listOf("e_teacups"), flags = listOf("l2_tea", "ev:e_teacups")),
            Hotspot("phone", 390, "phone", "تلفن رومیزی", text = "تلفن رومیزی. شمارهٔ آخر پاک شده است؛ شاید مخابرات سوابق تماس را نگه داشته باشد.", flags = listOf("l2_phone"), anim = "interact", sfx = "click"),
            Hotspot("calendar", 480, "calendar", "تقویم قدیمی", text = "تقویم سال ۱۳۷۹ هنوز به دیوار است. روی صفحهٔ آذر، روز ۲۴ را با قرمز دور زده‌اند. چرا کسی تقویم ۹ سال پیش را نگه می‌دارد؟", flags = listOf("l2_calendar")),
            Hotspot("desk", 660, "desk", "میز تحریر", v = 3, anim = "examine",
                text = "زیر شیشهٔ میز، تکه‌کاغذی با خط پروین: «پنج‌شنبه ساعت ۱۰ شب — او می‌آید. سند ۷۹/۱۲۴ را حتماً نشانش بده...» بقیه پاره شده است.",
                evidence = listOf("e_note"), flags = listOf("l2_note"), sfx = "paper"),
            Hotspot("dresser", 820, "dresser", "کمد کشودار", puzzle = "pz_drawer", anim = "interact", sfx = "drawer",
                text = "در کشو یک کلید برنجی با شمارهٔ ۱۷ و عکسی قدیمی بود: سه مرد مقابل یک انبار؛ چهرهٔ نفر وسط را با سوزن خراشیده‌اند.",
                evidence = listOf("e_key", "e_photo"), flags = listOf("l2_drawer")),
            Hotspot("trash", 920, "trash", "سطل آشپزخانه", text = "در سطل، رسیدی مچاله شده: مغازهٔ جعفری، ساعت ۲۲:۴۰ همان شب. چای، قند و دو لیوان یک‌بارمصرف.",
                evidence = listOf("e_receipt"), flags = listOf("l2_receipt"), anim = "examine")
        ),
        music = "calm", ambience = "room", tone = 0
    )

    val l3 = LevelDef(
        id = 3, title = "همسایه", place = "کوچهٔ بهار", time = "۱۴ مهر ۱۳۸۷ — ساعت ۱۸:۴۰",
        theme = Theme.ALLEY, weather = Weather.NONE, width = 1000, spawnX = 60, exitX = 940, exitLabel = "رفتن به دفتر تلفن",
        intro = listOf("غروب در کوچه‌های قدیمی قزوین.", "سه نفر آن شب در کوچه بودند، یا شنیدند، یا دیدند. اما هر کدام فقط بخشی از حقیقت را گفته‌اند."),
        outro = listOf("جعفری دروغ گفت، رقیه خانم چشم‌هایش را بست، و رضا ترسیده بود.", "همه چیزی می‌دانستند؛ هیچ‌کس نمی‌خواست بگوید."),
        objectives = listOf(
            Objective("l3_jafari", "تناقض اظهارات آقای جعفری را ثابت کن"),
            Objective("l3_rogh", "تناقض اظهارات رقیه خانم را کشف کن"),
            Objective("l3_reza", "حقیقت را از رضا بیرون بکش")
        ),
        props = listOf(
            PropDef("door", 150, 2), PropDef("door", 400, 2), PropDef("door", 640, 2), PropDef("door", 880, 2), PropDef("streetlamp", 240), PropDef("streetlamp", 760),
            PropDef("window", 520, 0), PropDef("trash", 330), PropDef("boxes", 580), PropDef("barrel", 700), PropDef("puddle", 430), PropDef("poster", 280, 2)
        ),
        hotspots = listOf(
            Hotspot("jafari", 300, "door", "آقای جعفری", npc = "jafari", interrogation = "int_jafari", facing = 1, anim = "talk", v = 2),
            Hotspot("rogh", 520, "door", "رقیه خانم", npc = "roghayeh", interrogation = "int_rogh", facing = -1, anim = "talk", v = 2, flags = listOf("met_rogh")),
            Hotspot("reza", 780, "door", "رضا", npc = "reza", interrogation = "int_reza", facing = -1, anim = "talk", v = 2, evidence = listOf("e_reza_photo"), flags = listOf("met_reza", "met_jafari"))
        ),
        music = "noir", ambience = "street", tone = 0, dark = 0.9f
    )

    val l4 = LevelDef(
        id = 4, title = "تماس آخر", place = "دفتر خدمات تلفن — خیابان مولوی", time = "۱۵ مهر ۱۳۸۷ — ساعت ۱۱:۰۰",
        theme = Theme.SHOP, weather = Weather.DUST, width = 960, spawnX = 60, exitX = 900, exitLabel = "رفتن به میدان آزادی",
        intro = listOf("آخرین تماس پروین چه بود؟", "در سال ۱۳۸۷ هر تماس رد پایی روی کاغذ دارد؛ اگر کسی بخواهد آن را به تو بدهد."),
        outro = listOf("ساعت ۲۲:۴۷ پروین به یک باجهٔ تلفن عمومی زنگ زد.", "کسی در آن سوی خط بود... یا حداقل باید بوده باشد."),
        objectives = listOf(
            Objective("l4_shirin", "با شیرین توکلی صحبت کن"),
            Objective("l4_log", "سوابق تماس را از کابینت بیرون بیاور"),
            Objective("l4_timeline", "ترتیب تماس‌های شب حادثه را بازسازی کن")
        ),
        props = listOf(
            PropDef("goods", 90, 2), PropDef("goods", 500, 1), PropDef("poster", 380, 0), PropDef("poster", 440, 2), PropDef("sign", 700, 1),
            PropDef("ceilamp", 200, 1), PropDef("ceilamp", 560, 1), PropDef("ceilamp", 800, 1), PropDef("plant", 620), PropDef("rug", 300, 2), PropDef("phone", 160)
        ),
        hotspots = listOf(
            Hotspot("shirin", 280, "counter", "شیرین توکلی", npc = "shirin", dialogue = "d_l4_shirin", facing = 1, anim = "talk", v = 1, flags = listOf("l4_shirin")),
            Hotspot("cab4", 700, "cabinet", "کابینت سوابق", v = 1, puzzle = "pz_cabinet", requires = "l4_shirin", sfx = "drawer", anim = "interact",
                lockedText = "کابینت قفل است. اول باید با فروشنده صحبت کنم.",
                text = "پوشه‌ای با صورت‌حساب‌های ماه‌های اخیر خط پروین: آخرین تماس، ساعت ۲۲:۴۷ به یک باجهٔ عمومی.",
                evidence = listOf("e_phonelog"), flags = listOf("l4_log")),
            Hotspot("comp4", 820, "desk", "سیستم صورت‌حساب", v = 1, puzzle = "pz_calls", requires = "l4_log", anim = "interact", sfx = "type",
                lockedText = "ابتدا باید سوابق را از کابینت بیاورم.",
                text = "شمارهٔ باجه به ۳۱۸۷ ختم می‌شود: میدان آزادی، کنار کارخانهٔ یخ متروکه.",
                evidence = listOf("e_booth"), flags = listOf("l4_timeline"))
        ),
        music = "noir", ambience = "office", tone = 0
    )

    val l5 = LevelDef(
        id = 5, title = "شاهد گمشده", place = "کارخانهٔ یخ متروکه — میدان آزادی", time = "۱۵ مهر ۱۳۸۷ — ساعت ۱۵:۲۰",
        theme = Theme.ABANDONED, weather = Weather.DUST, width = 1080, spawnX = 60, exitX = 1020, exitLabel = "خروج از کارخانه",
        intro = listOf("کارخانه‌ای که از سال ۱۳۷۹ تعطیل است.", "کسی این‌جا زندگی می‌کند؛ کسی که از آن شب فرار کرده."),
        outro = listOf("حمید سبزی. نگهبانی که آن شب انبار را ترک نکرد.", "او ماشینی سفید را دیده بود و چیزی که از جیب یک مرد افتاد."),
        objectives = listOf(
            Objective("l5_gate", "راهی به داخل کارخانه پیدا کن"),
            Objective("l5_scraps", "ردّ پنهان‌گاه را دنبال کن"),
            Objective("l5_hamid", "با حمید سبزی صحبت کن")
        ),
        props = listOf(
            PropDef("pillar", 360, 0), PropDef("pillar", 700, 1), PropDef("rack", 520, 1), PropDef("barrel", 140), PropDef("crate", 260, 1), PropDef("boxes", 870),
            PropDef("puddle", 460), PropDef("window", 420, 1), PropDef("window", 800, 1), PropDef("pillar", 1060, 0, true), PropDef("ladder", 940)
        ),
        hotspots = listOf(
            Hotspot("gate", 200, "door", "درِ آهنی", v = 2, requires = "ev:e_booth", anim = "door", sfx = "door",
                lockedText = "در با زنجیر بسته است؛ نمی‌دانم این‌جا باید چه چیزی را جست‌وجو کنم.",
                text = "با آدرس باجه فهمیدم این همان کارخانه است. زنجیر زنگ‌زده را می‌شکنم و وارد می‌شوم.", flags = listOf("l5_gate"), open = true),
            Hotspot("kettle", 440, "stool", "کتری و اجاق", requires = "l5_gate", lockedText = "ابتدا باید وارد شوم.", anim = "examine",
                text = "کتری هنوز گرم است؛ کسی تا همین چند ساعت پیش این‌جا بوده. ته‌ماندهٔ چای سیاه کهنه در لیوان.", flags = listOf("l5_kettle")),
            Hotspot("cot", 640, "cot", "تخت‌خواب سربازی", requires = "l5_kettle", lockedText = "هنوز چیزی نمی‌دانم.", anim = "examine",
                text = "یک پتوی نظامی و زیر بالش، چند عکس مچاله. کسی مدت‌ها پنهان بوده و از چیزی می‌ترسد.", flags = listOf("l5_cot")),
            Hotspot("scraps", 780, "papers", "کاغذ‌های ریخته", requires = "l5_cot", lockedText = "هنوز چیزی نمی‌دانم.", anim = "examine",
                text = "ورقه‌ای مچاله با خط لرزان: یادداشت‌های شبِ آتش‌سوزی. نام اکبر و پروین در آن آمده. صدایی از پشت جعبه‌ها می‌آید...",
                evidence = listOf("e_hamid_scrap"), flags = listOf("l5_scraps", "met_hamid")),
            Hotspot("hamid", 900, "boxes", "حمید سبزی", npc = "hamid", dialogue = "d_l5_hamid", showIf = "l5_scraps", facing = -1, anim = "talk", flags = listOf("l5_hamid"))
        ),
        music = "tense", ambience = "room", tone = 0, dark = 0.9f
    )
}
