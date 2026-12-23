package dev.visualclient;

import org.lwjgl.glfw.GLFW;

/** Одна функция клиента. x/y нужны только элементам HUD. */
public enum Module {
    WATERMARK("Watermark", "Название клиента на экране", Category.HUD, true, 170, 4),
    FPS("FPS", "Счётчик кадров", Category.HUD, false, 4, 18),
    PING("Ping", "Задержка до сервера", Category.HUD, false, 4, 32),
    COORDS("Coords", "Ваши координаты", Category.HUD, true, 20, 320),
    DIRECTION("Direction", "Куда вы смотрите", Category.HUD, false, 4, 60),
    CLOCK("Clock", "Реальное время", Category.HUD, false, 4, 74),
    CPS("CPS", "Клики в секунду (ЛКМ | ПКМ)", Category.HUD, false, 4, 88),
    KEYSTROKES("Keystrokes", "Нажатые клавиши движения", Category.HUD, true, 4, 106),
    GPS("GPS", "Стрелка над прицелом и метры до метки (.gps x z)", Category.HUD, true, 4, 200),
    ARMOR("Armor", "Броня и предмет в руке", Category.HUD, true, 4, 180),
    TARGET_HUD("TargetHUD", "Карточка цели под прицелом, 3 стиля. ПКМ: сменить стиль", Category.HUD, true, 240, 120),
    POTIONS("Potions", "Активные эффекты", Category.HUD, true, 500, 40),
    STAFF_LIST("StaffList", "Админы и модеры в сети: по рангу в табе и по .staff add", Category.HUD, true, 500, 220),
    KEY_BINDS("KeyBinds", "Окно со всеми биндами и их состоянием (ON/OFF)", Category.HUD, true, 90, 120),
    SERVER_IP("ServerIP", "IP адрес сервера отдельным окном", Category.HUD, false, 4, 146),

    SUBSCRIPTION("Subscription", "Сколько дней и часов подписки осталось. Срок: .sub <дней> или .sub ГГГГ-ММ-ДД", Category.HUD, true, 500, 150),
    COOLDOWNS("Cooldowns", "Кулдаун жемчуга и боевой таймер", Category.HUD, true, 100, 40),
    NOTIFICATIONS("Notifications", "Уведомления: функции, эффекты, стафф", Category.HUD, true, 225, 220),

    FESTIVE("NewYear", "Новогоднее оформление меню и HUD: снег, гирлянды, колпак", Category.VISUAL, true),
    ESP("ESP", "Ник, донат (префикс) и броня над игроками. Размер: ПКМ +, СКМ -, колесо над карточкой", Category.VISUAL, false),
    ACCESSORIES("Accessories", "Крылья, меч, тотем и броня. ПКМ: выбор с картинками", Category.VISUAL, false),
    HELIX("Helix", "Двойная переливающаяся спираль вокруг вас (видно в F5)", Category.VISUAL, false),
    GALAXY("Galaxy", "Вращающаяся галактика под ногами (видно в F5)", Category.VISUAL, false),
    ORBIT("Orbit", "Три светящиеся сферы на орбите (видно в F5)", Category.VISUAL, false),
    TARGET_RING("TargetRing", "Кольцо со следом ходит по цели под прицелом", Category.VISUAL, false),
    HIT_WAVE("HitWave", "Расходящаяся волна при ударе", Category.VISUAL, false),
    TARGET_DIAMOND("TargetDiamond", "После удара на цели крутится ромбик", Category.VISUAL, false),
    TARGET_WIND("TargetWind", "После удара вокруг цели вращается ветер", Category.VISUAL, false),
    ZOOM("Zoom", "Плавное приближение. Бинд: держать", Category.VISUAL, true),
    FULLBRIGHT("Fullbright", "Максимальная яркость", Category.VISUAL, false),
    CROSSHAIR("Crosshair", "Свой цветной прицел", Category.VISUAL, false),
    TRAJECTORY("Trajectory", "Траектория стрел, жемчуга, зелий и др. ПКМ: режим", Category.VISUAL, true),
    SWING_ANIM("SwingAnim", "Рука меньше, 3D-вращение при ударе. ПКМ: режим, СКМ: размер", Category.VISUAL, false),
    WINTER("Winter", "Снегопад и холодный оттенок", Category.VISUAL, false),
    NO_HURT_CAM("NoShake", "Нет тряски камеры при уроне", Category.VISUAL, false),
    NO_FIRE("NoFire", "Убирает огонь с экрана", Category.VISUAL, false),
    NO_WATER("NoWater", "Убирает синюю пелену под водой", Category.VISUAL, false),
    FRIEND_GLOW("FriendGlow", "Зелёная подсветка друзей (вкладка Друзья, .wl): контур игрока с бронёй и зелёные ячейки брони в ESP", Category.VISUAL, true),
    VIEW_MODEL("ViewModel", "Положение, размер, наклон рук и готовые PvP-ракурсы", Category.VISUAL, false),
    HIT_FX("HitParticles", "Партиклы при ударе", Category.VISUAL, false),
    JUMP_CIRCLE("JumpCircle", "Круг из партиклов при прыжке", Category.VISUAL, false),
    TRAIL("Trail", "Шлейф за игроком (видно в F5)", Category.VISUAL, false),
    HALO("Halo", "Нимб над головой (видно в F5)", Category.VISUAL, false),
    AURA("Aura", "Партиклы кружат вокруг игрока (видно в F5)", Category.VISUAL, false),
    KILL_FX("KillEffect", "Фейерверк партиклов, когда цель погибает", Category.VISUAL, false),
    FIREFLIES("Fireflies", "Светлячки вокруг вас", Category.VISUAL, false),
    FLAME("FlameTrail", "Огненный шлейф", Category.VISUAL, false),
    SOUL("SoulSteps", "Синее пламя под ногами", Category.VISUAL, false),
    SNOWTRAIL("SnowTrail", "Снежный след", Category.VISUAL, false),
    HEARTS("Hearts", "Сердечки вокруг", Category.VISUAL, false),
    NOTES("Notes", "Ноты кружат у головы", Category.VISUAL, false),
    CHERRY("Sakura", "Лепестки сакуры", Category.VISUAL, false),
    PORTAL_FX("Portal", "Частицы портала", Category.VISUAL, false),
    ENCHANT_FX("Runes", "Руны зачарования", Category.VISUAL, false),
    SPARKS("Sparks", "Электрические искры по кругу", Category.VISUAL, false),
    GLOW_FX("GlowDust", "Светящаяся пыль", Category.VISUAL, false),
    TOTEM_FX("TotemAura", "Аура тотема", Category.VISUAL, false),
    CRIT_FX("CritTrail", "Шлейф из звёздочек", Category.VISUAL, false),
    CLOUDS("Clouds", "Облачка под ногами", Category.VISUAL, false),
    SMOKE_FX("Smoke", "Дымный шлейф", Category.VISUAL, false),
    EMERALD("Emerald", "Зелёные искры за вами", Category.VISUAL, false),
    LAVA_FX("LavaPops", "Брызги лавы вокруг", Category.VISUAL, false),
    ASH_FX("Ash", "Падающий пепел", Category.VISUAL, false),
    SCULK("SculkSouls", "Души скалка", Category.VISUAL, false),
    NAUTILUS_FX("Nautilus", "Морская магия вокруг", Category.VISUAL, false),
    SPORES("Spores", "Споры цветка", Category.VISUAL, false),
    CANDLE("Candles", "Огоньки по кругу", Category.VISUAL, false),
    COPPER("CopperRing", "Белые искры по кругу", Category.VISUAL, false),
    CHINA_HAT("ChinaHat", "Шляпа-конус из частиц (видно в F5)", Category.VISUAL, false),
    AMBIENCE("Ambience", "Своё время суток: ночь", Category.VISUAL, false),
    SNOWFALL("Blizzard", "Густой снегопад вокруг", Category.VISUAL, false),
    NY_FIREWORKS("Salute", "Новогодний салют в небе", Category.VISUAL, false),
    GARLAND("Garland", "Гирлянда вверху экрана", Category.VISUAL, false),
    NY_TIMER("NewYearTimer", "Сколько дней до Нового года", Category.VISUAL, false),
    FROST("Frost", "Иней по краям экрана", Category.VISUAL, false),
    BREATH("Breath", "Пар изо рта, как на морозе", Category.VISUAL, false),
    LAND_DUST("LandDust", "Пыль при приземлении", Category.VISUAL, false),
    SPLASH_FX("Splash", "Брызги из-под ног в воде", Category.VISUAL, false),
    VIGNETTE("Cinema", "Кинополосы сверху и снизу", Category.VISUAL, false),
    AURORA("Aurora", "Северное сияние в небе", Category.VISUAL, false),
    SPACE("Space", "Ночь, звёзды и туманность", Category.VISUAL, false),
    COMETS("Comets", "Падающие звёзды", Category.VISUAL, false),
    BLOCK_OVERLAY("BlockOverlay", "Обводка блока под прицелом", Category.VISUAL, false),
    MIST("Mist", "Туман у земли", Category.VISUAL, false),
    ASPECT("AspectRatio", "Растянутый экран", Category.VISUAL, false),
    SHADER_HANDS("ShaderHands", "Мягкое переливающееся свечение у рук", Category.VISUAL, false),
    HUD_SCALE("HUDSize", "Размер HUD: кнопки - и + на карточке или колесо мыши", Category.VISUAL, true),

    KILLER("Killer", "Наводит на других игроков, кроме белого списка (.wl)", Category.COMBAT, false),
    ZEROOX("Zeroox", "Игроки рядом (кроме .wl): прыжок + крит-удар, даже если стоите", Category.COMBAT, false),
    NO_FRIEND_DAMAGE("NoFriendDmg", "Нельзя бить игроков из белого списка (.wl)", Category.COMBAT, true),
    STEEL("Steel", "Выстрел из лука и бросок трезубца сами наводятся на игрока у прицела (кроме .wl)", Category.COMBAT, false),
    GG("Gg", "Сама наводится и бьёт игрока в зоне удара, камера не поворачивается (кроме .wl)", Category.COMBAT, false),
    AUTO_DUEL("AutoDuel", "Шлёт /duel случайному игроку из онлайна. ПКМ: интервал. Команда: .autoduel", Category.COMBAT, false),
    CRITI("Criti", "Игроки и враждебные мобы рядом: прыжок + крит-удар", Category.COMBAT, false),
    ELYTRA_CHASE("ElytraChase", "На элитрах: летит к игроку, кружит рядом и бьёт", Category.COMBAT, false),
    AUTO_WEAPON("AutoWeapon", "При ударе по существу берёт меч или топор из хотбара", Category.COMBAT, false),
    AUTO_GAPPLE("AutoGapple", "Ест золотое яблоко из хотбара при низком здоровье", Category.COMBAT, false),
    GAPPLE_HAND("GappleHand", "По бинду (J) берёт золотое яблоко во вторую руку", Category.COMBAT, true),
    SHIELD_HAND("ShieldHand", "По бинду (K) берёт щит во вторую руку", Category.COMBAT, true),
    HIT_SOUND("HitSound", "Звук при попадании по цели", Category.COMBAT, false),
    LOW_HP("LowHpAlert", "Сигнал при низком здоровье", Category.COMBAT, false),
    ARMOR_ALERT("ArmorAlert", "Сигнал, когда броня почти сломана", Category.COMBAT, false),
    PEARL_HAND("PearlHand", "По бинду (N) берёт эндер-жемчуг во вторую руку", Category.COMBAT, true),
    TOTEM_HAND("TotemHand", "По бинду (B) берёт тотем во вторую руку", Category.COMBAT, true),
    TOTEM_ALERT("TotemAlert", "Сигнал, когда остался последний тотем", Category.COMBAT, false),
    TARGET_INFO("TargetInfo", "Здоровье и расстояние до цели над хотбаром", Category.COMBAT, false),
    CLICK_PEARL("ClickPearl", "Бинд: бросок жемчуга и возврат слота", Category.COMBAT, true),
    TARGET_PEARL("TargetPearl", "Враг бросил жемчуг: кидает ваш жемчуг в точку его падения", Category.COMBAT, false),
    TALLIK("Tallik", "Тотем в левую руку. ПКМ: порог HP, СКМ: режим (HP/Always/Smart)", Category.COMBAT, false),
    JUDELOW("Judelow", "Копает блок под врагом и ставит кристалл на обсидиан/бедрок, когда враг прыгает", Category.COMBAT, false),
    NO_SLOW("Noslow", "Еда, щит и лук не замедляют ходьбу (щит и еда работают как обычно)", Category.COMBAT, false),
    NO_WEB("Noweb", "Паутина не замедляет", Category.COMBAT, false),
    NO_DELAY("Nodelay", "Убирает задержки: прыжок, установка блоков, использование предмета, ломание блоков", Category.COMBAT, false),

    AUTO_TOOL("AutoTool", "Берёт лучший инструмент, пока вы ломаете блок", Category.MISC, false),
    ELYTRA_SWAP("ElytraHelp", "По бинду (H) надевает элитру или возвращает нагрудник", Category.MISC, true),
    AUTO_ARMOR("AutoArmor", "Надевает броню в пустые слоты", Category.MISC, false),
    AUTO_EAT("AutoEat", "Сам ест, когда проголодались", Category.MISC, false),
    AUTO_RESPAWN("AutoRespawn", "Сразу возрождает после смерти", Category.MISC, false),
    AUTO_FISH("AutoFish", "Сам подсекает и забрасывает удочку", Category.MISC, false),
    REFILL("HotbarRefill", "Пополняет закончившийся стак из инвентаря", Category.MISC, false),
    FIREWORK_BOOST("FireworkBoost", "По бинду (V) фейерверк во время полёта", Category.MISC, true),
    DEATH_COORDS("DeathCoords", "Пишет вам координаты смерти", Category.MISC, false),
    TOOL_ALERT("ToolAlert", "Сигнал, когда предмет в руке почти сломан", Category.MISC, false),
    ANTI_AFK("AntiAFK", "Изредка прыгает, пока вы стоите", Category.MISC, false),
    ULTRA_BOOST("UltraBoost", "Максимум FPS: самые лёгкие настройки графики, потом возвращает ваши", Category.MISC, false),
    AUTO_WALK("AutoWalk", "Сам идёт вперёд", Category.MISC, false),
    AUTO_SWIM("AutoSwim", "Держит вас на плаву в воде", Category.MISC, false),
    NAME_PROTECT("NameProtect", "Свой ник: .np nick, донат: .np donate", Category.MISC, false),
    SHULKER("ShulkerPreview", "Содержимое шалкера при наведении", Category.MISC, true),
    GM1("gm1", "Настоящий креатив: одиночка сразу, на сервере через /gamemode (нужны права). ПКМ: скорость полёта", Category.MISC, false),
    OPTIMIZER("Optimizer", "Сам держит нужный FPS и возвращает графику. ПКМ: цель FPS", Category.MISC, false),
    FAST_MODE("FastMode", "Больше FPS: без облаков и теней, меньше частиц, дальность до 8 чанков", Category.MISC, false),
    TOGGLE_SPRINT("ToggleSprint", "Постоянный спринт", Category.MISC, false),
    DISCORD("Discord", "Показывает активность клиента в Discord (RPC). ID приложения: .discord <id>", Category.MISC, true),
    DROP_ALL("DropAll", "Кнопка в инвентаре: выкинуть все предметы", Category.MISC, true),
    ITEM_SCROLLER("ItemScroller", "Shift + зажатая ЛКМ или колёсико: быстро перекладывать. В сундуке кнопки всё/всё", Category.MISC, true),
    WELCOME("Welcome", "Анимация приветствия при запуске игры", Category.MISC, true),
    STREAMER("Streamer", "Прячет IP: скорборд, надпись справа сверху и статус Discord", Category.MISC, false),
    SOUNDPAD("SoundPad", "Панель звуков: свои .wav и звуки игры. Бинд или .soundpad открывает панель", Category.MISC, true),
    AUTO_FRIEND("AutoFriend", "Принимает заявки в друзья из чата (/friend accept ник). .tpyes: вкл/выкл", Category.MISC, false),
    GUI_MOVE("GUIMove", "Ходьба с открытым инвентарём, сундуком и меню. Только в одиночной игре", Category.MISC, false),
    COMBO("ComboCounter", "Серия ваших ударов без ответного урона", Category.COMBAT, false),
    HIT_MARKER("HitMarker", "Крестик у прицела, когда удар прошёл", Category.COMBAT, false),
    COOLDOWN_BAR("CooldownBar", "Полоска перезарядки удара под прицелом", Category.COMBAT, false),
    REACH_INFO("ReachInfo", "Дистанция вашего последнего удара", Category.COMBAT, false),
    DAMAGE_NUM("DamageNumbers", "Сколько HP сняли с цели (если сервер передаёт здоровье)", Category.COMBAT, false),
    ENEMY_ALERT("EnemyAlert", "Сигнал, когда игрок не из .wl подошёл близко", Category.COMBAT, false),
    PVP_COUNT("PvPCounter", "Сколько тотемов, гэпплов, жемчуга и стрел", Category.COMBAT, false),
    TARGET_ARMOR("TargetArmor", "Броня и оружие игрока под прицелом", Category.COMBAT, false),
    KILL_COUNT("KillCounter", "Счётчик убийств за сессию", Category.COMBAT, false),
    SHIELD_ALERT("ShieldAlert", "Сообщение, когда ваш щит выбили", Category.COMBAT, false),
    SPEEDOMETER("Speedometer", "Скорость в блоках в секунду", Category.MISC, false),
    SESSION("SessionTime", "Сколько вы играете в этот запуск", Category.MISC, false),
    MEMORY("Memory", "Занятая память игры", Category.MISC, false),
    BIOME("Biome", "Биом, где вы стоите", Category.MISC, false),
    LIGHT("LightLevel", "Уровень света от блоков под ногами", Category.MISC, false),
    GAME_DAY("GameDay", "Игровой день и время", Category.MISC, false),
    NETHER_POS("NetherCoords", "Ваши координаты в другом измерении (Ад / обычный мир)", Category.MISC, false),
    FREE_SLOTS("FreeSlots", "Свободные ячейки инвентаря", Category.MISC, false),
    BLOCK_INFO("BlockInfo", "Название блока под прицелом", Category.MISC, false),
    TOGGLE_SNEAK("ToggleSneak", "Постоянно присесть без удержания клавиши", Category.MISC, false),
    ARMOR_DUR("ArmorDurability", "Прочность каждой части брони в процентах (в InfoPanel)", Category.COMBAT, false),
    EFFECT_ALERT("EffectAlert", "Предупреждает за 10 секунд до конца эффекта", Category.COMBAT, false),
    ARROW_ALERT("LowArrows", "Предупреждает, когда стрел 8 или меньше, а в руке лук или арбалет", Category.COMBAT, false),
    LOW_SHIELD("LowShield", "Опускает щит в руке, чтобы он меньше закрывал обзор", Category.COMBAT, false),
    AUTO_GG("AutoGG", "Пишет gg в чат, когда игрок погиб после вашего удара", Category.COMBAT, false),
    INV_FULL("InventoryAlert", "Сообщает, когда инвентарь заполнился", Category.MISC, false),
    BREAK_REMIND("BreakReminder", "Раз в час напоминает сделать перерыв", Category.MISC, false),
    ELYTRA_ALERT("ElytraAlert", "Предупреждает в полёте, что элитра почти сломана", Category.MISC, false),
    DEATH_GPS("DeathGPS", "После возрождения ставит GPS-метку на место смерти", Category.MISC, false),
    ONLINE("ServerOnline", "Сколько игроков в списке сервера (в InfoPanel)", Category.MISC, false),
    AUTO_CLICKER("AutoClicker", "Кликает за вас, пока зажата атака. Только в одиночной игре (фермы мобов)", Category.COMBAT, false),
    CRIT_HINT("CritHint", "Пишет КРИТ, когда сейчас выйдет критический удар", Category.COMBAT, false),
    SHIELD_HINT("ShieldHint", "Пишет ЩИТ, когда цель блокирует", Category.COMBAT, false),
    TARGET_BAR("TargetBar", "Полоска здоровья цели под прицелом", Category.COMBAT, false),
    HURT_FLASH("HurtFlash", "Красная рамка по краям при уроне", Category.COMBAT, false),
    TOTEM_USED("TotemUsed", "Сигнал, когда ваш тотем сработал", Category.COMBAT, false),
    TOTEM_REMIND("TotemReminder", "Напоминает взять тотем при низком здоровье", Category.COMBAT, false),
    PICKUP("PickupNotice", "Показывает, что вы подобрали", Category.MISC, false),
    AUTO_MINE("AutoMine", "Сам копает блок под прицелом. Только в одиночной игре", Category.MISC, false),
    CHUNK("ChunkInfo", "Номер чанка и позиция внутри него", Category.MISC, false),
    DARK_WARN("DarkWarning", "Предупреждает, что вокруг нет света от блоков", Category.MISC, false),
    TOOL_DUR("ToolDurability", "Оставшаяся прочность предмета в руке", Category.MISC, false),
    ITEM_TOTAL("ItemTotal", "Сколько всего таких предметов, как в руке", Category.MISC, false),
    DATE("Date", "Сегодняшняя дата", Category.MISC, false),
    SUNSET_ALERT("SunsetAlert", "Сигнал на закате", Category.MISC, false),
    BUILD("Build", "Схемы построек: показывает, куда какой блок ставить. .build", Category.MISC, false),
    ARROW_WARN("ArrowWarning", "Предупреждает о стреле, летящей в вас", Category.COMBAT, false),
    PEARL_WARN("PearlWarning", "Предупреждает о жемчуге поблизости", Category.COMBAT, false),
    CREEPER_WARN("CreeperWarning", "Предупреждает о крипере рядом", Category.COMBAT, false),
    TNT_WARN("TNTWarning", "Динамит рядом и время до взрыва", Category.COMBAT, false),
    FALL_WARN("FallWarning", "Сигнал при опасном падении", Category.COMBAT, false),
    FIRE_WARN("FireWarning", "Сигнал, когда вы горите", Category.COMBAT, false),
    AIR_WARN("AirWarning", "Сигнал, когда заканчивается воздух", Category.COMBAT, false),
    HUNGER_WARN("HungerWarning", "Напоминает поесть", Category.COMBAT, false),
    LAST_DAMAGE("LastDamage", "Сколько HP вы потеряли в последний раз", Category.COMBAT, false),
    MOB_COUNT("MobCounter", "Враждебные мобы в радиусе 32 блоков", Category.COMBAT, false),
    ENTITY_COUNT("EntityCount", "Все мобы в радиусе 32 блоков", Category.MISC, false),
    DROP_COUNT("DropCounter", "Сколько предметов лежит на земле рядом", Category.MISC, false),
    XP_INFO("XPInfo", "Уровень и процент до следующего", Category.MISC, false),
    WEATHER("Weather", "Погода в мире", Category.MISC, false),
    DAY_TIMER("DayTimer", "Сколько осталось до ночи или утра", Category.MISC, false),
    SLEEP_INFO("SleepInfo", "Можно ли сейчас спать", Category.MISC, false),
    STOPWATCH("Stopwatch", "Секундомер, пока функция включена", Category.MISC, false),
    TRAVELLED("Travelled", "Сколько метров вы прошли", Category.MISC, false),
    BASE_DIST("BaseDistance", "Расстояние до точки, где вы включили функцию", Category.MISC, false),
    ORES("ResourceCounter", "Алмазы, изумруды, железо и золото в инвентаре", Category.MISC, false),
    INFO_PANEL("InfoPanel", "Панель для строк новых функций. Двигается в редакторе HUD", Category.HUD, true, 4, 224),
    FREECAM("Freecam", "Камера летает отдельно от игрока, как в ГМ3. Только в одиночной игре", Category.MISC, false, 4, 220);

    public enum Category {
        HUD("HUD"), VISUAL("Visual"), COMBAT("Combat"), MISC("Misc");
        public final String label;
        Category(String label) { this.label = label; }
    }

    /** TOGGLE: бинд переключает. HOLD: действует, пока держат. ACTION: одно действие по нажатию. */
    public enum Mode { TOGGLE, HOLD, ACTION }

    public final String title;
    public final String description;
    public final Category category;
    public boolean enabled;
    public int x, y;
    public int key = -1;
    public Mode mode = Mode.TOGGLE;
    public boolean wasDown;
    /** Размер элемента с последней отрисовки (для редактора HUD). */
    public int width = 40, height = 12;

    static {
        SOUNDPAD.mode = Mode.ACTION;
        ZOOM.mode = Mode.HOLD;
        ZOOM.key = GLFW.GLFW_KEY_C;
        CLICK_PEARL.mode = Mode.ACTION;
        CLICK_PEARL.key = GLFW.GLFW_KEY_G;
        ITEM_SCROLLER.mode = Mode.ACTION;
        ELYTRA_SWAP.mode = Mode.ACTION;
        ELYTRA_SWAP.key = GLFW.GLFW_KEY_H;
        PEARL_HAND.mode = Mode.ACTION;
        PEARL_HAND.key = GLFW.GLFW_KEY_N;
        TOTEM_HAND.mode = Mode.ACTION;
        TOTEM_HAND.key = GLFW.GLFW_KEY_B;
        GAPPLE_HAND.mode = Mode.ACTION;
        GAPPLE_HAND.key = GLFW.GLFW_KEY_J;
        SHIELD_HAND.mode = Mode.ACTION;
        SHIELD_HAND.key = GLFW.GLFW_KEY_K;
        FIREWORK_BOOST.mode = Mode.ACTION;
        FIREWORK_BOOST.key = GLFW.GLFW_KEY_V;
        FREECAM.mode = Mode.TOGGLE;
    }

    Module(String title, String description, Category category, boolean enabled) {
        this(title, description, category, enabled, 0, 0);
    }

    Module(String title, String description, Category category, boolean enabled, int x, int y) {
        this.title = title;
        this.description = description;
        this.category = category;
        this.enabled = enabled;
        this.x = x;
        this.y = y;
    }

    public boolean movable() {
        return category == Category.HUD && this != GPS;
    }

    /** Общий список всех функций: не менять. */
    public static final Module[] ALL = values();

    public static Module byName(String name) {
        for (Module m : values()) {
            if (m.title.equalsIgnoreCase(name) || m.name().equalsIgnoreCase(name)) return m;
        }
        return null;
    }
}
