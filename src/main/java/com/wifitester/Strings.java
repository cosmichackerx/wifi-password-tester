package com.wifitester;

import java.util.*;

/** Internationalisation table and lookup. */
final class Strings {
    private static final Map<Lang, Map<String, String>> I18N = new EnumMap<>(Lang.class);
    static { buildI18n(); }
    private Strings() {}
    static String get(Lang lang, String key) {
        Map<String, String> m = I18N.get(lang);
        if (m != null && m.containsKey(key)) return m.get(key);
        Map<String, String> en = I18N.get(Lang.EN);
        return en != null ? en.getOrDefault(key, key) : key;
    }

    private static void put(Lang lg, String... kv) {
        Map<String, String> m = I18N.computeIfAbsent(lg, k -> new HashMap<>());
        for (int i = 0; i + 1 < kv.length; i += 2) m.put(kv[i], kv[i + 1]);
    }

    private static void buildI18n() {
        put(Lang.EN,
            "subtitle","Ethical dictionary & brute-force testing for authorized networks",
            "tab.tester","Tester","tab.radar","Radar","tab.connection","Connection","tab.profiles","Profiles",
            "menu","Menu","menu.file","File","menu.tools","Tools","menu.view","View","menu.help","Help",
            "banner.bold","Authorized use only.","banner.text","Use this tool only on networks you own or have explicit permission to test.",
            "sec.networks","NETWORKS","sec.attack","ATTACK","sec.progress","PROGRESS","sec.log","ACTIVITY LOG",
            "sec.radar","RADAR","sec.conn","LIVE CONNECTION","sec.signal","SIGNAL HISTORY","sec.ip","IP / ROUTING",
            "sec.saved","SAVED PROFILES","sec.details","PROFILE DETAILS",
            "btn.scan","Scan Networks","btn.start","Start Testing","btn.pause","Pause","btn.resume","Resume","btn.stop","Stop",
            "btn.browse","Browse","btn.edit","Edit","btn.copy","Copy","btn.copied","Copied","btn.clear","Clear",
            "btn.rescan","Rescan","btn.reload","Reload","btn.connect","Connect","btn.forget","Forget","btn.reveal","Reveal","btn.hide","Hide","btn.refresh","Refresh","btn.disconnect","Disconnect",
            "lbl.mode","Attack mode","lbl.wordlist","Wordlist file","lbl.filter","Filter networks…",
            "lbl.notarget","No target selected","lbl.target","Target","lbl.facing","Facing","lbl.password","Saved password",
            "stat.total","TOTAL","stat.tested","TESTED","stat.remaining","REMAINING","stat.elapsed","ELAPSED","stat.eta","ETA","stat.speed","SPEED",
            "st.ready","Ready","st.scanning","Scanning","st.testing","Testing","st.connected","Connected","st.paused","Paused","st.stopped","Stopped","st.notfound","Not found","st.connecting","Connecting",
            "sub.theme","Theme","opt.system","System (auto)","opt.light","Light","opt.dark","Dark","opt.ontop","Always on Top","sub.language","Language",
            "menu.open_wordlist","Open Wordlist…","menu.save_log","Save Log…","menu.save_found","Save Found Password…",
            "menu.open_results","Open Results Spreadsheet","menu.set_results","Set Results File…","menu.exit","Exit",
            "menu.gen_common","Generate Common Wordlist…","menu.gen_numeric","Generate Numeric Wordlist…",
            "menu.rescan","Rescan Networks","menu.disconnect","Disconnect Wi-Fi","menu.ping","Ping Gateway",
            "menu.flushdns","Flush DNS Cache","menu.wifi_settings","Open Wi-Fi Settings","menu.cleanup","Clean Up Leftover Profiles…",
            "menu.copy_log","Copy Log","menu.clear_log","Clear Log","menu.shortcuts","Keyboard Shortcuts","menu.legal","Legal & Ethics","menu.about","About");
        put(Lang.ES,
            "subtitle","Pruebas eticas de diccionario y fuerza bruta en redes autorizadas",
            "tab.tester","Probador","tab.radar","Radar","tab.connection","Conexion","tab.profiles","Perfiles",
            "menu","Menu","menu.file","Archivo","menu.tools","Herramientas","menu.view","Ver","menu.help","Ayuda",
            "banner.bold","Solo uso autorizado.","banner.text","Use esta herramienta solo en redes propias o con permiso explicito.",
            "sec.networks","REDES","sec.attack","ATAQUE","sec.progress","PROGRESO","sec.log","REGISTRO DE ACTIVIDAD",
            "sec.radar","RADAR","sec.conn","CONEXION ACTIVA","sec.signal","HISTORIAL DE SENAL","sec.ip","IP / RUTA",
            "sec.saved","PERFILES GUARDADOS","sec.details","DETALLES DEL PERFIL",
            "btn.scan","Buscar redes","btn.start","Iniciar prueba","btn.pause","Pausar","btn.resume","Reanudar","btn.stop","Detener",
            "btn.browse","Examinar","btn.edit","Editar","btn.copy","Copiar","btn.copied","Copiado","btn.clear","Limpiar",
            "btn.rescan","Reescanear","btn.reload","Recargar","btn.connect","Conectar","btn.forget","Olvidar","btn.reveal","Mostrar","btn.hide","Ocultar","btn.refresh","Actualizar","btn.disconnect","Desconectar",
            "lbl.mode","Modo de ataque","lbl.wordlist","Archivo de palabras","lbl.filter","Filtrar redes…",
            "lbl.notarget","Sin objetivo","lbl.target","Objetivo","lbl.facing","Direccion","lbl.password","Contrasena guardada",
            "stat.total","TOTAL","stat.tested","PROBADAS","stat.remaining","RESTANTES","stat.elapsed","TIEMPO","stat.eta","ETA","stat.speed","VELOCIDAD",
            "st.ready","Listo","st.scanning","Buscando","st.testing","Probando","st.connected","Conectado","st.paused","Pausado","st.stopped","Detenido","st.notfound","No encontrada","st.connecting","Conectando",
            "sub.theme","Tema","opt.system","Sistema (auto)","opt.light","Claro","opt.dark","Oscuro","opt.ontop","Siempre visible","sub.language","Idioma");
        put(Lang.FR,
            "subtitle","Tests ethiques par dictionnaire et force brute sur reseaux autorises",
            "tab.tester","Testeur","tab.radar","Radar","tab.connection","Connexion","tab.profiles","Profils",
            "menu","Menu","menu.file","Fichier","menu.tools","Outils","menu.view","Affichage","menu.help","Aide",
            "banner.bold","Usage autorise uniquement.","banner.text","Utilisez cet outil uniquement sur vos reseaux ou avec permission explicite.",
            "sec.networks","RESEAUX","sec.attack","ATTAQUE","sec.progress","PROGRESSION","sec.log","JOURNAL D'ACTIVITE",
            "sec.radar","RADAR","sec.conn","CONNEXION ACTIVE","sec.signal","HISTORIQUE DU SIGNAL","sec.ip","IP / ROUTAGE",
            "sec.saved","PROFILS ENREGISTRES","sec.details","DETAILS DU PROFIL",
            "btn.scan","Scanner","btn.start","Demarrer","btn.pause","Pause","btn.resume","Reprendre","btn.stop","Arreter",
            "btn.browse","Parcourir","btn.edit","Modifier","btn.copy","Copier","btn.copied","Copie","btn.clear","Effacer",
            "btn.rescan","Rescanner","btn.reload","Recharger","btn.connect","Connecter","btn.forget","Oublier","btn.reveal","Afficher","btn.hide","Masquer","btn.refresh","Actualiser","btn.disconnect","Deconnecter",
            "lbl.mode","Mode d'attaque","lbl.wordlist","Fichier de mots","lbl.filter","Filtrer les reseaux…",
            "lbl.notarget","Aucune cible","lbl.target","Cible","lbl.facing","Orientation","lbl.password","Mot de passe enregistre",
            "stat.total","TOTAL","stat.tested","TESTEES","stat.remaining","RESTANTES","stat.elapsed","ECOULE","stat.eta","ETA","stat.speed","VITESSE",
            "st.ready","Pret","st.scanning","Analyse","st.testing","Test","st.connected","Connecte","st.paused","En pause","st.stopped","Arrete","st.notfound","Introuvable","st.connecting","Connexion",
            "sub.theme","Theme","opt.system","Systeme (auto)","opt.light","Clair","opt.dark","Sombre","opt.ontop","Toujours visible","sub.language","Langue");
        put(Lang.DE,
            "subtitle","Ethische Worterbuch- und Brute-Force-Tests fur autorisierte Netzwerke",
            "tab.tester","Tester","tab.radar","Radar","tab.connection","Verbindung","tab.profiles","Profile",
            "menu","Menu","menu.file","Datei","menu.tools","Werkzeuge","menu.view","Ansicht","menu.help","Hilfe",
            "banner.bold","Nur autorisierte Nutzung.","banner.text","Nutzen Sie dieses Tool nur fur eigene oder ausdrucklich erlaubte Netzwerke.",
            "sec.networks","NETZWERKE","sec.attack","ANGRIFF","sec.progress","FORTSCHRITT","sec.log","AKTIVITATSPROTOKOLL",
            "sec.radar","RADAR","sec.conn","AKTIVE VERBINDUNG","sec.signal","SIGNALVERLAUF","sec.ip","IP / ROUTING",
            "sec.saved","GESPEICHERTE PROFILE","sec.details","PROFILDETAILS",
            "btn.scan","Netzwerke suchen","btn.start","Test starten","btn.pause","Pause","btn.resume","Fortsetzen","btn.stop","Stopp",
            "btn.browse","Durchsuchen","btn.edit","Bearbeiten","btn.copy","Kopieren","btn.copied","Kopiert","btn.clear","Loschen",
            "btn.rescan","Neu scannen","btn.reload","Neu laden","btn.connect","Verbinden","btn.forget","Entfernen","btn.reveal","Anzeigen","btn.hide","Verbergen","btn.refresh","Aktualisieren","btn.disconnect","Trennen",
            "lbl.mode","Angriffsmodus","lbl.wordlist","Wortlistendatei","lbl.filter","Netzwerke filtern…",
            "lbl.notarget","Kein Ziel gewahlt","lbl.target","Ziel","lbl.facing","Richtung","lbl.password","Gespeichertes Passwort",
            "stat.total","GESAMT","stat.tested","GETESTET","stat.remaining","VERBLEIBEND","stat.elapsed","DAUER","stat.eta","ETA","stat.speed","TEMPO",
            "st.ready","Bereit","st.scanning","Suche","st.testing","Test","st.connected","Verbunden","st.paused","Pausiert","st.stopped","Gestoppt","st.notfound","Nicht gefunden","st.connecting","Verbinde",
            "sub.theme","Design","opt.system","System (auto)","opt.light","Hell","opt.dark","Dunkel","opt.ontop","Immer im Vordergrund","sub.language","Sprache");
        put(Lang.UR,
            "subtitle","مجاز نیٹ ورکس کے لیے اخلاقی جانچ",
            "tab.tester","ٹیسٹر","tab.radar","ریڈار","tab.connection","کنیکشن","tab.profiles","پروفائلز",
            "menu","مینو","menu.file","فائل","menu.tools","ٹولز","menu.view","ویو","menu.help","مدد",
            "banner.bold","صرف مجاز استعمال۔","banner.text","یہ ٹول صرف اپنے یا اجازت یافتہ نیٹ ورکس پر استعمال کریں۔",
            "sec.networks","نیٹ ورکس","sec.attack","حملہ","sec.progress","پیشرفت","sec.log","سرگرمی لاگ",
            "sec.radar","ریڈار","sec.conn","لائو کنیکشن","sec.signal","سگنل تاریخ","sec.ip","آئی پی / روٹنگ",
            "sec.saved","محفوظ پروفائلز","sec.details","پروفائل تفصیل",
            "btn.scan","نیٹ ورکس سکین","btn.start","ٹیسٹ شروع","btn.pause","روکیں","btn.resume","جاری","btn.stop","روکیں",
            "btn.browse","براؤز","btn.edit","ترمیم","btn.copy","کاپی","btn.copied","کاپی ہوگیا","btn.clear","صاف",
            "btn.rescan","دوبارہ سکین","btn.reload","ری لوڈ","btn.connect","جوڑیں","btn.forget","بھولیں","btn.reveal","ظاہر","btn.hide","چھپائیں","btn.refresh","تازہ","btn.disconnect","منقطع",
            "lbl.mode","حملے کا طریقہ","lbl.wordlist","ورڈ لسٹ فائل","lbl.filter","نیٹ ورکس فلٹر…",
            "lbl.notarget","کوئی ہدف نہیں","lbl.target","ہدف","lbl.facing","رخ","lbl.password","محفوظ پاس ورڈ",
            "stat.total","کل","stat.tested","آزمائش شدہ","stat.remaining","باقی","stat.elapsed","گزرا وقت","stat.eta","متوقع","stat.speed","رفتار",
            "st.ready","تیار","st.scanning","سکین","st.testing","آزمائش","st.connected","منسلک","st.paused","رکا","st.stopped","رک گیا","st.notfound","نہیں ملا","st.connecting","جوڑ رہا",
            "sub.theme","تھیم","opt.system","سسٹم","opt.light","روشن","opt.dark","گہرا","opt.ontop","ہمیشہ اوپر","sub.language","زبان");
        put(Lang.AR,
            "subtitle","اختبار أخلاقي بالقاموس والقوة الغاشمة للشبكات المصرحة",
            "tab.tester","المختبر","tab.radar","رادار","tab.connection","الاتصال","tab.profiles","الملفات",
            "menu","القائمة","menu.file","ملف","menu.tools","أدوات","menu.view","عرض","menu.help","مساعدة",
            "banner.bold","للاستخدام المصرح فقط.","banner.text","استخدم هذه الأداة فقط على شبكاتك أو بإذن صريح.",
            "sec.networks","الشبكات","sec.attack","الهجوم","sec.progress","التقدم","sec.log","سجل النشاط",
            "sec.radar","رادار","sec.conn","اتصال مباشر","sec.signal","سجل الإشارة","sec.ip","IP / التوجيه",
            "sec.saved","الملفات المحفوظة","sec.details","تفاصيل الملف",
            "btn.scan","فحص الشبكات","btn.start","بدء الاختبار","btn.pause","إيقاف","btn.resume","استئناف","btn.stop","توقف",
            "btn.browse","استعراض","btn.edit","تحرير","btn.copy","نسخ","btn.copied","تم النسخ","btn.clear","مسح",
            "btn.rescan","إعادة الفحص","btn.reload","تحديث","btn.connect","اتصال","btn.forget","نسيان","btn.reveal","إظهار","btn.hide","إخفاء","btn.refresh","تحديث","btn.disconnect","قطع",
            "lbl.mode","وضع الهجوم","lbl.wordlist","ملف الكلمات","lbl.filter","تصفية الشبكات…",
            "lbl.notarget","لا هدف","lbl.target","الهدف","lbl.facing","الاتجاه","lbl.password","كلمة المرور المحفوظة",
            "stat.total","الإجمالي","stat.tested","مختبر","stat.remaining","المتبقي","stat.elapsed","المنقضي","stat.eta","المتوقع","stat.speed","السرعة",
            "st.ready","جاهز","st.scanning","فحص","st.testing","اختبار","st.connected","متصل","st.paused","موقوف","st.stopped","توقف","st.notfound","غير موجود","st.connecting","جارٍ الاتصال",
            "sub.theme","السمة","opt.system","النظام","opt.light","فاتح","opt.dark","داكن","opt.ontop","دائما في الأعلى","sub.language","اللغة");
        put(Lang.HI,
            "subtitle","अधिकृत नेटवर्क के लिए नैतिक परीक्षण",
            "tab.tester","टेस्टर","tab.radar","रडार","tab.connection","कनेक्शन","tab.profiles","प्रोफ़ाइल",
            "menu","मेनू","menu.file","फ़ाइल","menu.tools","टूल्स","menu.view","व्यू","menu.help","सहायता",
            "banner.bold","केवल अधिकृत उपयोग।","banner.text","इस टूल का उपयोग केवल अपने या अनुमत नेटवर्क पर करें।",
            "sec.networks","नेटवर्क","sec.attack","हमला","sec.progress","प्रगति","sec.log","गतिविधि लॉग",
            "sec.radar","रडार","sec.conn","लाइव कनेक्शन","sec.signal","सिग्नल इतिहास","sec.ip","IP / राउटिंग",
            "sec.saved","सहेजे प्रोफ़ाइल","sec.details","प्रोफ़ाइल विवरण",
            "btn.scan","नेटवर्क स्कैन","btn.start","परीक्षण शुरू","btn.pause","रोकें","btn.resume","जारी","btn.stop","रोकें",
            "btn.browse","ब्राउज़","btn.edit","संपादित","btn.copy","कॉपी","btn.copied","कॉपी हुआ","btn.clear","साफ़",
            "btn.rescan","पुनः स्कैन","btn.reload","रीलोड","btn.connect","जोड़ें","btn.forget","भूलें","btn.reveal","दिखाएं","btn.hide","छिपाएं","btn.refresh","ताज़ा","btn.disconnect","डिस्कनेक्ट",
            "lbl.mode","हमला मोड","lbl.wordlist","शब्द सूची फ़ाइल","lbl.filter","नेटवर्क फ़िल्टर…",
            "lbl.notarget","कोई लक्ष्य नहीं","lbl.target","लक्ष्य","lbl.facing","दिशा","lbl.password","सहेजा पासवर्ड",
            "stat.total","कुल","stat.tested","परीक्षित","stat.remaining","शेष","stat.elapsed","बीता","stat.eta","अनुमानित","stat.speed","गति",
            "st.ready","तैयार","st.scanning","स्कैन","st.testing","परीक्षण","st.connected","जुड़ा","st.paused","रुका","st.stopped","रुक गया","st.notfound","नहीं मिला","st.connecting","जुड़ रहा",
            "sub.theme","थीम","opt.system","सिस्टम","opt.light","हल्का","opt.dark","गहरा","opt.ontop","हमेशा ऊपर","sub.language","भाषा");
        put(Lang.ZH,
            "subtitle","针对授权网络的道德字典与暴力测试",
            "tab.tester","测试器","tab.radar","雷达","tab.connection","连接","tab.profiles","配置",
            "menu","菜单","menu.file","文件","menu.tools","工具","menu.view","视图","menu.help","帮助",
            "banner.bold","仅限授权使用。","banner.text","仅在您拥有或获明确许可的网络上使用此工具。",
            "sec.networks","网络","sec.attack","攻击","sec.progress","进度","sec.log","活动日志",
            "sec.radar","雷达","sec.conn","实时连接","sec.signal","信号历史","sec.ip","IP / 路由",
            "sec.saved","已存配置","sec.details","配置详情",
            "btn.scan","扫描网络","btn.start","开始测试","btn.pause","暂停","btn.resume","继续","btn.stop","停止",
            "btn.browse","浏览","btn.edit","编辑","btn.copy","复制","btn.copied","已复制","btn.clear","清除",
            "btn.rescan","重新扫描","btn.reload","重新加载","btn.connect","连接","btn.forget","忘记","btn.reveal","显示","btn.hide","隐藏","btn.refresh","刷新","btn.disconnect","断开",
            "lbl.mode","攻击模式","lbl.wordlist","字典文件","lbl.filter","过滤网络…",
            "lbl.notarget","未选目标","lbl.target","目标","lbl.facing","朝向","lbl.password","已存密码",
            "stat.total","总数","stat.tested","已测","stat.remaining","剩余","stat.elapsed","已用时","stat.eta","预计","stat.speed","速度",
            "st.ready","就绪","st.scanning","扫描中","st.testing","测试中","st.connected","已连接","st.paused","已暂停","st.stopped","已停止","st.notfound","未找到","st.connecting","连接中",
            "sub.theme","主题","opt.system","系统（自动）","opt.light","浅色","opt.dark","深色","opt.ontop","置顶","sub.language","语言");

        // Menu item translations
        put(Lang.ES,
            "menu.open_wordlist","Abrir lista de palabras…","menu.save_log","Guardar registro…","menu.save_found","Guardar contraseña encontrada…",
            "menu.open_results","Abrir hoja de resultados","menu.set_results","Definir archivo de resultados…","menu.exit","Salir",
            "menu.gen_common","Generar lista común…","menu.gen_numeric","Generar lista numérica…","menu.rescan","Reescanear redes","menu.disconnect","Desconectar Wi-Fi",
            "menu.ping","Ping a la puerta de enlace","menu.flushdns","Vaciar caché DNS","menu.wifi_settings","Abrir ajustes de Wi-Fi","menu.cleanup","Limpiar perfiles sobrantes…",
            "menu.copy_log","Copiar registro","menu.clear_log","Borrar registro","menu.shortcuts","Atajos de teclado","menu.legal","Legal y ética","menu.about","Acerca de");
        put(Lang.FR,
            "menu.open_wordlist","Ouvrir la liste de mots…","menu.save_log","Enregistrer le journal…","menu.save_found","Enregistrer le mot de passe trouvé…",
            "menu.open_results","Ouvrir la feuille de résultats","menu.set_results","Définir le fichier de résultats…","menu.exit","Quitter",
            "menu.gen_common","Générer une liste courante…","menu.gen_numeric","Générer une liste numérique…","menu.rescan","Rescanner les réseaux","menu.disconnect","Déconnecter le Wi-Fi",
            "menu.ping","Ping de la passerelle","menu.flushdns","Vider le cache DNS","menu.wifi_settings","Ouvrir les paramètres Wi-Fi","menu.cleanup","Nettoyer les profils restants…",
            "menu.copy_log","Copier le journal","menu.clear_log","Effacer le journal","menu.shortcuts","Raccourcis clavier","menu.legal","Mentions légales","menu.about","À propos");
        put(Lang.DE,
            "menu.open_wordlist","Wortliste öffnen…","menu.save_log","Protokoll speichern…","menu.save_found","Gefundenes Passwort speichern…",
            "menu.open_results","Ergebnistabelle öffnen","menu.set_results","Ergebnisdatei festlegen…","menu.exit","Beenden",
            "menu.gen_common","Standardliste erstellen…","menu.gen_numeric","Numerische Liste erstellen…","menu.rescan","Netzwerke neu scannen","menu.disconnect","WLAN trennen",
            "menu.ping","Gateway anpingen","menu.flushdns","DNS-Cache leeren","menu.wifi_settings","WLAN-Einstellungen öffnen","menu.cleanup","Restprofile bereinigen…",
            "menu.copy_log","Protokoll kopieren","menu.clear_log","Protokoll löschen","menu.shortcuts","Tastenkürzel","menu.legal","Rechtliches & Ethik","menu.about","Über");
        put(Lang.UR,
            "menu.open_wordlist","ورڈ لسٹ کھولیں","menu.save_log","لاگ محفوظ کریں","menu.save_found","ملا پاس ورڈ محفوظ کریں",
            "menu.open_results","نتائج شیٹ کھولیں","menu.set_results","نتائج فائل مقرر کریں","menu.exit","باہر",
            "menu.gen_common","عام لسٹ بنائیں","menu.gen_numeric","نمبر لسٹ بنائیں","menu.rescan","نیٹ ورکس دوبارہ سکین","menu.disconnect","وائی فائی منقطع کریں",
            "menu.ping","گیٹ وے پنگ","menu.flushdns","DNS کیشے صاف کریں","menu.wifi_settings","وائی فائی ترتیبات","menu.cleanup","فالتو پروفائلز صاف کریں",
            "menu.copy_log","لاگ کاپی کریں","menu.clear_log","لاگ صاف کریں","menu.shortcuts","کی بورڈ شارٹ کٹس","menu.legal","قانونی و اخلاقی","menu.about","بارے میں");
        put(Lang.AR,
            "menu.open_wordlist","فتح قائمة الكلمات","menu.save_log","حفظ السجل","menu.save_found","حفظ كلمة المرور الموجودة",
            "menu.open_results","فتح ورقة النتائج","menu.set_results","تعيين ملف النتائج","menu.exit","خروج",
            "menu.gen_common","إنشاء قائمة شائعة","menu.gen_numeric","إنشاء قائمة رقمية","menu.rescan","إعادة فحص الشبكات","menu.disconnect","قطع الاتصال بالواي فاي",
            "menu.ping","اختبار البوابة","menu.flushdns","مسح ذاكرة DNS","menu.wifi_settings","فتح إعدادات الواي فاي","menu.cleanup","تنظيف الملفات المتبقية",
            "menu.copy_log","نسخ السجل","menu.clear_log","مسح السجل","menu.shortcuts","اختصارات لوحة المفاتيح","menu.legal","قانوني وأخلاقي","menu.about","حول");
        put(Lang.HI,
            "menu.open_wordlist","वर्ड सूची खोलें","menu.save_log","लॉग सहेजें","menu.save_found","मिला पासवर्ड सहेजें",
            "menu.open_results","परिणाम शीट खोलें","menu.set_results","परिणाम फ़ाइल सेट करें","menu.exit","बाहर",
            "menu.gen_common","सामान्य सूची बनाएं","menu.gen_numeric","संख्या सूची बनाएं","menu.rescan","नेटवर्क पुनः स्कैन","menu.disconnect","वाई-फाई डिस्कनेक्ट",
            "menu.ping","गेटवे पिंग","menu.flushdns","DNS कैश साफ़","menu.wifi_settings","वाई-फाई सेटिंग्स","menu.cleanup","बची प्रोफ़ाइल साफ़ करें",
            "menu.copy_log","लॉग कॉपी","menu.clear_log","लॉग साफ़","menu.shortcuts","कीबोर्ड शॉर्टकट","menu.legal","कानूनी व नैतिक","menu.about","परिचय");
        put(Lang.ZH,
            "menu.open_wordlist","打开字典","menu.save_log","保存日志","menu.save_found","保存已找到的密码",
            "menu.open_results","打开结果表","menu.set_results","设置结果文件","menu.exit","退出",
            "menu.gen_common","生成常用字典","menu.gen_numeric","生成数字字典","menu.rescan","重新扫描网络","menu.disconnect","断开 Wi-Fi",
            "menu.ping","Ping 网关","menu.flushdns","清除 DNS 缓存","menu.wifi_settings","打开 Wi-Fi 设置","menu.cleanup","清理残留配置",
            "menu.copy_log","复制日志","menu.clear_log","清除日志","menu.shortcuts","键盘快捷键","menu.legal","法律与道德","menu.about","关于");

        // No-Wi-Fi-adapter dialog
        put(Lang.EN, "st.nowifi","No Wi-Fi", "noadapter.title","No Wi-Fi Adapter",
            "noadapter.msg","No Wi-Fi adapter was detected on this system.\n\nA wireless network adapter is required to scan and test networks. Please make sure:\n  • your device has a Wi-Fi card,\n  • Wi-Fi is enabled (Airplane mode off),\n  • the wireless driver is installed, and\n  • the 'WLAN AutoConfig' service is running.");
        put(Lang.ES, "st.nowifi","Sin Wi-Fi", "noadapter.title","Sin adaptador Wi-Fi",
            "noadapter.msg","No se detectó ningún adaptador Wi-Fi en este sistema.\n\nSe necesita un adaptador de red inalámbrica para buscar y probar redes. Asegúrese de que:\n  • su dispositivo tenga tarjeta Wi-Fi,\n  • el Wi-Fi esté activado (modo avión desactivado),\n  • el controlador inalámbrico esté instalado, y\n  • el servicio 'WLAN AutoConfig' esté en ejecución.");
        put(Lang.FR, "st.nowifi","Pas de Wi-Fi", "noadapter.title","Aucun adaptateur Wi-Fi",
            "noadapter.msg","Aucun adaptateur Wi-Fi n'a été détecté sur ce système.\n\nUn adaptateur réseau sans fil est nécessaire pour analyser et tester les réseaux. Veuillez vérifier que :\n  • votre appareil possède une carte Wi-Fi,\n  • le Wi-Fi est activé (mode avion désactivé),\n  • le pilote sans fil est installé, et\n  • le service « Configuration automatique WLAN » est en cours d'exécution.");
        put(Lang.DE, "st.nowifi","Kein WLAN", "noadapter.title","Kein WLAN-Adapter",
            "noadapter.msg","Auf diesem System wurde kein WLAN-Adapter erkannt.\n\nZum Suchen und Testen von Netzwerken wird ein WLAN-Adapter benötigt. Bitte stellen Sie sicher, dass:\n  • Ihr Gerät eine WLAN-Karte hat,\n  • WLAN aktiviert ist (Flugmodus aus),\n  • der WLAN-Treiber installiert ist und\n  • der Dienst 'WLAN AutoConfig' läuft.");
        put(Lang.UR, "st.nowifi","وائی فائی نہیں", "noadapter.title","کوئی وائی فائی اڈاپٹر نہیں",
            "noadapter.msg","اس سسٹم پر کوئی وائی فائی اڈاپٹر نہیں ملا۔\n\nنیٹ ورکس سکین اور ٹیسٹ کرنے کے لیے وائرلیس اڈاپٹر درکار ہے۔ براہ کرم یقینی بنائیں کہ:\n  • آپ کے ڈیوائس میں وائی فائی کارڈ ہے،\n  • وائی فائی آن ہے (ائیرپلین موڈ بند)،\n  • وائرلیس ڈرائیور انسٹال ہے، اور\n  • 'WLAN AutoConfig' سروس چل رہی ہے۔");
        put(Lang.AR, "st.nowifi","لا واي فاي", "noadapter.title","لا يوجد محول واي فاي",
            "noadapter.msg","لم يتم اكتشاف أي محول واي فاي على هذا النظام.\n\nيلزم وجود محول شبكة لاسلكية لفحص الشبكات واختبارها. يرجى التأكد من:\n  • أن جهازك يحتوي على بطاقة واي فاي،\n  • أن الواي فاي مُفعّل (وضع الطيران متوقف)،\n  • أن تعريف اللاسلكي مثبّت، و\n  • أن خدمة 'WLAN AutoConfig' قيد التشغيل.");
        put(Lang.HI, "st.nowifi","वाई-फाई नहीं", "noadapter.title","कोई वाई-फाई अडैप्टर नहीं",
            "noadapter.msg","इस सिस्टम पर कोई वाई-फाई अडैप्टर नहीं मिला।\n\nनेटवर्क स्कैन और परीक्षण के लिए वायरलेस अडैप्टर आवश्यक है। कृपया सुनिश्चित करें कि:\n  • आपके डिवाइस में वाई-फाई कार्ड है,\n  • वाई-फाई चालू है (एयरप्लेन मोड बंद),\n  • वायरलेस ड्राइवर इंस्टॉल है, और\n  • 'WLAN AutoConfig' सेवा चल रही है।");
        put(Lang.ZH, "st.nowifi","无 Wi-Fi", "noadapter.title","未检测到 Wi-Fi 适配器",
            "noadapter.msg","在此系统上未检测到 Wi-Fi 适配器。\n\n扫描和测试网络需要无线网络适配器。请确认：\n  • 您的设备具有 Wi-Fi 网卡，\n  • 已启用 Wi-Fi（关闭飞行模式），\n  • 已安装无线驱动程序，并且\n  • 'WLAN AutoConfig' 服务正在运行。");

        // Algorithm selector
        put(Lang.EN, "lbl.algorithm","Algorithm","alg.sequential","Sequential","alg.smart","Smart (WPA-aware)","alg.common","Common-first",
            "alg.tip","Sequential: try every candidate in order.  Smart: skip WPA-invalid lengths and duplicates.  Common-first: try the most common passwords first.");
        put(Lang.ES, "lbl.algorithm","Algoritmo","alg.sequential","Secuencial","alg.smart","Inteligente (WPA)","alg.common","Comunes primero");
        put(Lang.FR, "lbl.algorithm","Algorithme","alg.sequential","Séquentiel","alg.smart","Intelligent (WPA)","alg.common","Courants d'abord");
        put(Lang.DE, "lbl.algorithm","Algorithmus","alg.sequential","Sequenziell","alg.smart","Smart (WLAN)","alg.common","Häufige zuerst");
        put(Lang.UR, "lbl.algorithm","الگورتھم","alg.sequential","ترتیب وار","alg.smart","سمارٹ (WPA)","alg.common","عام پہلے");
        put(Lang.AR, "lbl.algorithm","الخوارزمية","alg.sequential","تسلسلي","alg.smart","ذكي (WPA)","alg.common","الشائعة أولاً");
        put(Lang.HI, "lbl.algorithm","एल्गोरिद्म","alg.sequential","क्रमिक","alg.smart","स्मार्ट (WPA)","alg.common","सामान्य पहले");
        put(Lang.ZH, "lbl.algorithm","算法","alg.sequential","顺序","alg.smart","智能 (WPA)","alg.common","常见优先");
    }
}
