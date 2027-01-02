package com.mitelove.valefor.butler;

import android.annotation.SuppressLint;
import android.animation.Animator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.InputType;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.RelativeSizeSpan;
import android.text.style.StyleSpan;
import android.util.TypedValue;
import android.util.Base64;
import android.util.Log;
import android.util.LruCache;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.zip.GZIPInputStream;
import java.util.zip.InflaterInputStream;

public class MainActivity extends Activity {

    private static final String START_URL = "https://play.games.dmm.co.jp/game/cravesagax";
    private static final String START_URL_JP_ALL = "https://play.games.dmm.com/game/cravesaga";
    private static final String START_URL_INTL = "https://www.ero-labs.com/cn/game/crave-saga-x";
    private static final String SERVER_JP = "jp";
    private static final String SERVER_JP_ALL = "jp_all";
    private static final String SERVER_INTL = "intl";
    private static final String DESKTOP_UA =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36";

    private static final String[] BOSS_IDS = {
            "3000010", "3000020", "3000030", "3000040", "3000050", "3000060",
            "3000770", "3000220", "3000230", "3000240", "3000250", "3000260"
    };
    private static final String[] BOSS_NAMES = {
            "凯利凯翁（火）", "盖伯尔加（水）", "格拉墨（风）", "妙尔尼尔（土）",
            "王者之剑（光）", "阿达玛斯（暗）", "哈萨纳克（土）", "利维亚（水）",
            "罗威曼德（火）", "亚德米尔（暗）", "迪克昂（风）", "须左之里（光）"
    };
    private static final String[] DIFF_KEYS = {"Normal", "Hard", "Extra", "ExtraPlus", "Hell", "ULTRA"};
    private static final String[] DIFF_NAMES = {"Normal", "Hard", "Extra", "Extra+", "HELL", "ULTRA"};

    private FrameLayout root;
    private WebView web;
    private WebView loginPopup;
    private View popupOverlay;
    private LinearLayout panel;
    private ImageButton btnShowPanel;
    private View outsideCatcher;
    private ScrollView panelScroll;
    private String lastUrl = START_URL;
    private View statusDot;
    private TextView statusStateTv;
    private TextView screenValueTv;
    private TextView roundValueTv;
    private TextView drinkStatTv;
    private LinearLayout cardRound;
    private LinearLayout cardDrink;
    private int drinkEventCount = 0;
    private int drinkNormalCount = 0;
    private LinearLayout cardScreen;
    private LinearLayout mvpCard;
    private TextView mvpTotalTv;
    private TextView mvpCountTv;
    private TextView semiMvpCountTv;
    private ImageView avatarView;
    private TextView logText;
    private ScrollView logScroll;
    private LinearLayout homeBlock;
    private LinearLayout modePage;
    private LinearLayout homeRunningBar;
    private LinearLayout reconnectRow;
    private TextView modePageTitle;
    private int currentModePos = 0;
    private final Map<Integer, LinearLayout> homeTileCards = new HashMap<>();
    private final Map<Integer, ImageView> homeTileIcons = new HashMap<>();
    private final Map<Integer, TextView> homeTileLabels = new HashMap<>();
    private final Map<Integer, TextView> homeTileSubs = new HashMap<>();
    private LinearLayout modeTabsWrap;
    private LinearLayout raidTabsRow;
    private LinearLayout poolTabsRow;
    private Button raidTabSupport;
    private Button raidTabSelfhost;
    private Button poolTabSelfhost;
    private Button poolTabSupport;
    private Button poolTabBox;
    private LinearLayout supportBox;
    private LinearLayout selfhostBox;
    private LinearLayout questBox;
    private LinearLayout rerollBox;
    private LinearLayout poolSelfhostBox;
    private LinearLayout poolSupportBox;
    private LinearLayout poolAutoBoxBox;
    private LinearLayout dailyBox;
    private final Map<String, android.widget.Switch> dailySwitches = new HashMap<>();
    private android.widget.Switch poolSelfFallbackSw;
    private boolean poolSelfFallback = true;
    private android.widget.Switch poolSupDrinkSw;
    private android.widget.Switch poolSupFallbackSw;
    private boolean poolSupDrink = true;
    private String poolSupScope = "event_only";
    private boolean poolSupFallback = true;
    private LinearLayout poolSupDrinkRow;
    private Button btnPoolDrinkEvent;
    private Button btnPoolDrinkAll;
    private EditText etPoolPeople;
    private EditText etPoolLow;
    private EditText etPoolHigh;
    private TextView poolSupNote;
    private Spinner spPeople;
    private EditText etPeople;
    private android.widget.Switch cbNoPeopleLimit;
    private android.widget.Switch supDrinkSw;
    private ToneGenerator switchTone;
    private LinearLayout supDrinkOptionsRow;
    private TextView supDrinkNote;
    private Button btnDrinkEventOnly;
    private Button btnDrinkAll;
    private boolean supDrinkEnabled = false;
    private String supDrinkScope = "event_only";
    private Button btnSupManual;
    private Button btnSupScript;
    private Button[] supBossBtns = new Button[12];
    private LinearLayout[] supBossCards = new LinearLayout[12];
    private TextView[] supBossLabels = new TextView[12];
    private Button[] supDiffBtns = new Button[6];
    private boolean[] supBossOn = new boolean[12];
    private boolean[] supDiffOn = new boolean[6];
    private boolean supportManual = true;
    private LinearLayout supportManualTip;
    private LinearLayout supportScriptBox;
    private LinearLayout[] selfBossCards = new LinearLayout[12];
    private TextView[] selfBossLabels = new TextView[12];
    private Button[] selfDiffBtns = new Button[6];
    private final int[] selfBossSel = new int[]{0};
    private int selfDiffIdx = 4;
    private boolean teamFilterPrefsLoaded = false;
    private String rrLastObjType = null;
    private TextView serverTag;
    private String currentServer = SERVER_JP;
    private boolean nightMode = false;
    private boolean swipeOpenEnabled = false;
    private boolean quickStopEnabled = false;
    private ValueAnimator iconPulseAnim;
    private float swipeDownRawX;
    private float swipeDownRawY;
    private boolean swipeTrackThis = false;
    private boolean swipeSwallow = false;
    private ImageButton nightToggleBtn;
    private ImageButton settingsBtn;
    private final List<Runnable> themeAppliers = new ArrayList<>();
    private final Map<TextView, Integer> themeTextBase = new HashMap<>();
    private final List<Spinner> themeSpinners = new ArrayList<>();

    private JSONObject rrData;
    private boolean rrUpdating = false;
    private Spinner rrTypeSp;
    private Spinner rrModeSp;
    private Spinner rrSubSp;
    private Spinner rrElemSp;
    private Spinner rrWeapSp;
    private Spinner rrSingleSlotSp;
    private LinearLayout rrSubBox;
    private LinearLayout rrElemBox;
    private LinearLayout rrWeapBox;
    private LinearLayout rrSingleSlotBox;
    private LinearLayout rrSlotTabsBox;
    private Button[] rrSlotTabBtns = new Button[3];
    private int rrMultiSlotIdx = 0;
    private EditText rrMaxEt;
    private Spinner[] rrCatSp = new Spinner[3];
    private Spinner[] rrTierSp = new Spinner[3];
    private Spinner[] rrTargetSp = new Spinner[3];
    private CheckBox[] rrEnableCb = new CheckBox[3];
    private LinearLayout[] rrSlotCards = new LinearLayout[3];
    private LinearLayout[] rrSlotBody = new LinearLayout[3];
    private Spinner spBoss;
    private Spinner spDiff;
    private Button btnStart;
    private Button btnStop;
    private LinearLayout cacheCard;
    private ImageView cacheIconView;
    private TextView cacheArrowTv;
    private TextView cacheStatusTv;
    private Button cacheDownloadBtn;
    private Button cacheDialogCancelBtn;
    private ProgressBar cacheDialogProgress;
    private CacheOptionViews cacheRaidV;
    private CacheOptionViews cacheAllV;
    private AlertDialog cacheDialog;
    private String cacheChosenScope = "raid";
    private volatile boolean cacheManifestPending = false;
    private volatile String cacheRunMessage = null;
    private volatile String cacheRunMessageScope = null;
    private volatile boolean cacheRunMessageOk = false;
    private int cacheManifestSeq = 0;
    private volatile boolean cacheDoneRaid = false;
    private volatile boolean cacheDoneAll = false;
    private volatile boolean cacheProbeKnownRaid = false;
    private volatile boolean cacheProbeKnownAll = false;
    private volatile String cacheProbeErrRaid = null;
    private volatile String cacheProbeErrAll = null;
    private volatile boolean cacheProbeTimedOut = false;
    private volatile boolean cacheProbeTimedOutRaid = false;
    private volatile boolean cacheProbeTimedOutAll = false;
    private volatile boolean cacheProbeRaidRunning = false;
    private volatile boolean cacheProbeAllRunning = false;
    private volatile List<String> cacheUrlsRaid = null;
    private volatile List<String> cacheUrlsAll = null;
    private volatile int cacheMissingRaid = -1;
    private volatile int cacheMissingAll = -1;
    private volatile long cacheMissingBytesRaid = -1;
    private volatile long cacheMissingBytesAll = -1;
    private LinearLayout configCard;
    private TextView cacheTitleTv;
    private TextView cacheSubTv;
    private ProgressBar cacheProgress;
    private boolean scriptRunning = false;
    private boolean collapsing = false;
    private boolean reconnectEnabled = true;
    private String lastStartMode = null;
    private String lastStartConfigJson = null;
    private boolean reconnectResumeArmed = false;
    private Runnable reconnectTimeoutRunnable;
    private FrameLayout panelBody;
    private LinearLayout teamInspectPage;
    private ExecutorService avatarExecutor;
    private ExecutorService wikiTransExecutor;
    private String teamInspectScript = "";
    private int teamInspectGen = 0;
    private String teamInspectMode = "final";
    private LinearLayout teamInspectCards;
    private ScrollView teamInspectScroll;
    private LinearLayout teamInspectState;
    private boolean teamInspectLoading = false;
    private TextView teamInspectDeckTv;
    private TextView teamInspectTimeTv;
    private TextView teamInspectSpdTv;
    private TextView teamInspectStateTitle;
    private TextView teamInspectStateDetail;
    private Button teamInspectRefreshBtn;
    private Button teamInspectRetryBtn;
    private Button teamInspectTabFinal;
    private Button teamInspectTabBase;
    private TextView teamInspectRuleTv;
    private final List<TeamInspectUnitView> teamInspectUnitViews = new ArrayList<>();
    private static final long TEAM_INSPECT_AUTO_POLL_MS = 3000L;
    private boolean teamInspectSilent = false;
    private boolean teamInspectHasCards = false;
    private String teamInspectLastSig = "";

    // ---------------- 游戏百科 ----------------
    private LinearLayout wikiPage;
    private ListView wikiListView;
    private TextView wikiStatusTv;
    private TextView wikiEmptyTv;
    private EditText wikiSearchEd;
    private Button[] wikiTabButtons = new Button[4];
    private Button wikiLocateBtn;
    private Button wikiRefreshBtn;
    private AlertDialog wikiDetailDialog;
    private WikiAdapter wikiAdapter;
    private String wikiActiveKind = "character";
    private final Map<String, List<WikiEntry>> wikiCache = new HashMap<>();
    private final List<WikiEntry> wikiFiltered = new ArrayList<>();
    private int wikiReqSeq = 0;
    private int wikiListReqId = 0;
    private int wikiDetailReqId = 0;
    private int wikiLocateReqId = 0;
    private String wikiHighlightKey = "";
    private String wikiPendingLocateKind = "";
    private int wikiPendingLocateId = 0;
    private SharedPreferences wikiMtPrefs;
    private String officialWikiZhScript = "";
    private String wikiZhTextScript = "";
    private static final String WIKI_DICT_REMOTE_API =
            "https://api.github.com/repos/flyk182/valefor-butler/contents/update/official_wiki_zh.js?ref=main";
    private static final String WIKI_DICT_REMOTE_URL =
            "https://raw.githubusercontent.com/flyk182/valefor-butler/main/update/official_wiki_zh.js";
    private static final String WIKI_DICT_CACHE_FILE = "wiki_official_zh.js";
    private static final String WIKI_TEXT_REMOTE_API =
            "https://api.github.com/repos/flyk182/valefor-butler/contents/update/wiki_zh_text.js?ref=main";
    private static final String WIKI_TEXT_REMOTE_URL =
            "https://raw.githubusercontent.com/flyk182/valefor-butler/main/update/wiki_zh_text.js";
    private static final String WIKI_TEXT_CACHE_FILE = "wiki_zh_text_cache.js";
    private static final long WIKI_DICT_CHECK_INTERVAL_MS = 6L * 3600L * 1000L;
    private static final String APP_RELEASE_API =
            "https://api.github.com/repos/flyk182/valefor-butler/releases/latest";
    private static final String APP_RELEASE_API_FALLBACK =
            "https://api.github.com/repos/flyk182/valefor-butler/releases?per_page=1";
    private static final String APP_RELEASE_PAGE =
            "https://github.com/flyk182/valefor-butler/releases";
    private static final String HOT_UPDATE_PUBLIC_KEY_BASE64 =
            "MFkwEwYHKoZIzj0CAQYIKoZIzj0DAQcDQgAEfh/7jBhTyFqy+xGZLEf3hq3/1yhD1VEhoZfiJ/BAk85DyFwbdmrzhYy8eMjGzGPn5jtFEuPu7iYcos4rf6W5wg==";
    private static final String HOT_UPDATE_REGION = "valefor-butler-android";
    private static final String[] HOT_UPDATE_BASES = {
            "https://raw.githubusercontent.com/flyk182/valefor-butler/main/hot_update",
            "https://cdn.jsdelivr.net/gh/flyk182/valefor-butler@main/hot_update",
            "https://fastly.jsdelivr.net/gh/flyk182/valefor-butler@main/hot_update"
    };
    private static final String[] HOT_UPDATE_FILES = {
            "hlf_hook.js", "hlf_helpers.js", "hlf_mobile_ext.js", "team_inspect.js",
            "game_wiki.js", "hlf_daily.js", "hlf_autobox.js", "hlf_orchestrator.js",
            "hlf_relay.js", "canvas_fit.js"
    };
    private volatile boolean hotUpdateBusy = false;
    private volatile boolean usingHotUpdate = false;
    private volatile String hotUpdateActiveVersion = "";
    private volatile File hotUpdateActiveDir = null;
    private volatile boolean appUpdateDownloading = false;
    private volatile boolean appUpdateDownloadCancel = false;
    private volatile HttpURLConnection appUpdateConn = null;
    private String pendingInstallApkPath = "";
    private final LruCache<String, Bitmap> wikiIconMem = new LruCache<String, Bitmap>(8 * 1024 * 1024) {
        @Override protected int sizeOf(String key, Bitmap value) {
            return value == null ? 0 : value.getByteCount();
        }
    };

    // ---------------- 多账号会话管理 ----------------
    private LinearLayout accountPage;
    private LinearLayout accountListBox;
    private ScrollView accountScroll;
    private boolean accountsLoaded = false;
    private JSONArray accounts = new JSONArray();
    private String activeAccountId = "";
    private String pendingLoginAccountId = "";
    private long pendingLoginStartedAt = 0L;
    private String pendingLocalStorageAccountId = "";
    private static final String[] ACCOUNT_COOKIE_URLS = {
            "https://play.games.dmm.co.jp/",
            "https://play.games.dmm.com/",
            "https://www.dmm.co.jp/",
            "https://www.dmm.com/",
            "https://accounts.dmm.co.jp/",
            "https://accounts.dmm.com/",
            "https://osapi.dmm.co.jp/",
            "https://osapi.dmm.com/",
            "https://artemis.games.dmm.co.jp/",
            "https://artemis.games.dmm.com/",
            "https://www.ero-labs.com/",
            "https://www.ero-labs.com/cn/game/crave-saga-x",
            "https://ero-labs.com/",
            "https://api.ero-labs.com/"
    };
    private static final String[] ACCOUNT_SERVER_IDS = {SERVER_JP, SERVER_JP_ALL, SERVER_INTL};
    private static final String[] ACCOUNT_SERVER_NAMES = {"日服 R18", "日服 全年龄", "台服 EROLABS"};
    private final Runnable teamInspectAutoTick = new Runnable() {
        @Override public void run() {
            if (!isTeamInspectPageActive()) return;
            if (!teamInspectLoading) refreshTeamInspectSilently();
            if (isTeamInspectPageActive()) ui.postDelayed(this, TEAM_INSPECT_AUTO_POLL_MS);
        }
    };

    private static final int C_PRIMARY = Color.parseColor("#2563EB");
    private static final int C_PRIMARY_DARK = Color.parseColor("#1D4ED8");
    private static final int C_TEXT = Color.parseColor("#0F172A");
    private static final int C_SUBTEXT = Color.parseColor("#64748B");
    private static final int C_BORDER = Color.parseColor("#E2E8F0");
    private static final int COLOR_START = Color.parseColor("#16A34A");
    private static final int COLOR_STOP = Color.parseColor("#DC2626");
    private static final int COLOR_GREY_ON = Color.parseColor("#CBD5E1");
    private static final int COLOR_GREY_OFF = Color.parseColor("#E2E8F0");
    private static final int COLOR_IDLE = Color.parseColor("#9AA0A6");
    private static final int COLOR_RUNNING = Color.parseColor("#2F9E5B");

    private File assetCacheDir;
    private ExecutorService cacheExecutor;
    private volatile boolean assetPreloadRunning = false;
    private volatile boolean assetPreloadStopRequested = false;
    private static final long MAX_SINGLE_ASSET_BYTES = 128L * 1024L * 1024L;

    private String injectedScripts = "";
    private String relayScript = "";
    private final List<String> scriptBodies = new ArrayList<>();
    private static final String JS_ERROR_HOOK =
            "(function(){if(window.__hlfErrHook)return;window.__hlfErrHook=1;" +
            "window.addEventListener('error',function(e){try{" +
            "if(!e||!e.message)return;" +
            "if(e.message==='Script error.'&&!e.filename)return;" +
            "var m='脚本异常：'+e.message+(e.filename?' @'+e.filename+':'+(e.lineno||0):'');" +
            "if(window.AndroidBridge&&AndroidBridge.log){AndroidBridge.log('ERR',m);}" +
            "else if(window.parent&&window.parent!==window){window.parent.postMessage({__hlfNativeCall:'log',args:['ERR',m]},'*');}" +
            "}catch(x){}},true);})();";
    private String canvasFitScript = "";
    private final Object commandLock = new Object();
    private String pendingCommand = null;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private final SimpleDateFormat timeFmt = new SimpleDateFormat("HH:mm:ss", Locale.CHINA);
    private int logLineCount = 0;
    private static final int MAX_LOG_LINES = 300;
    private boolean debuggable = false;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        debuggable = (getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0;
        if (debuggable) {
            WebView.setWebContentsDebuggingEnabled(true);
        }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        if (Build.VERSION.SDK_INT >= 21) {
            getWindow().setStatusBarColor(Color.parseColor("#0B0E14"));
        }
        refreshHotUpdateState();
        loadScripts();
        loadRerollData();
        assetCacheDir = new File(getFilesDir(), "asset_cache");
        if (!assetCacheDir.exists()) assetCacheDir.mkdirs();
        cacheExecutor = Executors.newSingleThreadExecutor();
        avatarExecutor = Executors.newFixedThreadPool(2);
        wikiTransExecutor = Executors.newFixedThreadPool(3);
        root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);
        setContentView(root);

        web = createGameWebView();
        root.addView(web, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        checkWikiDictUpdateIfNeeded();
        checkWikiTextUpdateIfNeeded();

        // 点面板外的游戏区域只收起面板，不把这次点击传给游戏
        outsideCatcher = new View(this);
        outsideCatcher.setBackgroundColor(Color.TRANSPARENT);
        outsideCatcher.setClickable(true);
        outsideCatcher.setVisibility(View.GONE);
        outsideCatcher.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { collapsePanel(); }
        });
        root.addView(outsideCatcher, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        buildPanel();
        FrameLayout.LayoutParams panelLp = new FrameLayout.LayoutParams(
                dp(348), ViewGroup.LayoutParams.MATCH_PARENT, Gravity.START | Gravity.TOP);
        panelLp.setMargins(0, dp(8), 0, dp(8));
        root.addView(panel, panelLp);

        btnShowPanel = new ImageButton(this);
        btnShowPanel.setImageResource(R.drawable.butler_avatar);
        btnShowPanel.setScaleType(ImageView.ScaleType.CENTER_CROP);
        btnShowPanel.setBackgroundColor(Color.TRANSPARENT);
        btnShowPanel.setPadding(0, 0, 0, 0);
        btnShowPanel.setContentDescription("管家");
        btnShowPanel.setElevation(dp(8));
        btnShowPanel.setClipToOutline(true);
        btnShowPanel.setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dp(10));
            }
        });
        btnShowPanel.setVisibility(View.GONE);
        final int floatSize = dp(38);
        FrameLayout.LayoutParams fb = new FrameLayout.LayoutParams(
                floatSize, floatSize, Gravity.START | Gravity.TOP);
        fb.setMargins(dp(10), dp(48), 0, 0);
        root.addView(btnShowPanel, fb);
        btnShowPanel.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (quickStopEnabled && scriptRunning) {
                    stopFromFloatingIcon();
                } else {
                    expandPanel();
                }
            }
        });
        final int dragSlop = android.view.ViewConfiguration.get(this).getScaledTouchSlop();
        btnShowPanel.setOnTouchListener(new View.OnTouchListener() {
            private float downRawX;
            private float downRawY;
            private int startLeft;
            private int startTop;
            private boolean dragging;

            @Override public boolean onTouch(View v, MotionEvent ev) {
                switch (ev.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        downRawX = ev.getRawX();
                        downRawY = ev.getRawY();
                        FrameLayout.LayoutParams lp0 = (FrameLayout.LayoutParams) v.getLayoutParams();
                        startLeft = lp0.leftMargin;
                        startTop = lp0.topMargin;
                        dragging = false;
                        v.setPressed(true);
                        return true;
                    case MotionEvent.ACTION_MOVE: {
                        float dx = ev.getRawX() - downRawX;
                        float dy = ev.getRawY() - downRawY;
                        if (!dragging && (Math.abs(dx) > dragSlop || Math.abs(dy) > dragSlop)) {
                            dragging = true;
                        }
                        if (dragging) {
                            FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) v.getLayoutParams();
                            int maxLeft = Math.max(0, root.getWidth() - v.getWidth());
                            int maxTop = Math.max(0, root.getHeight() - v.getHeight());
                            int nl = Math.max(0, Math.min(maxLeft, startLeft + (int) dx));
                            int nt = Math.max(0, Math.min(maxTop, startTop + (int) dy));
                            lp.leftMargin = nl;
                            lp.topMargin = nt;
                            v.setLayoutParams(lp);
                        }
                        return true;
                    }
                    case MotionEvent.ACTION_UP:
                        v.setPressed(false);
                        if (!dragging) v.performClick();
                        dragging = false;
                        return true;
                    case MotionEvent.ACTION_CANCEL:
                        v.setPressed(false);
                        dragging = false;
                        return true;
                }
                return false;
            }
        });

        // 启动后默认收起，只留悬浮「管家」按钮，先直接显示游戏界面
        panel.setVisibility(View.GONE);
        if (outsideCatcher != null) outsideCatcher.setVisibility(View.GONE);
        if (btnShowPanel != null) btnShowPanel.setVisibility(View.VISIBLE);

        // 记录日间模式下的文字颜色，之后切换夜间模式只改脚本面板，不动游戏页面
        collectThemeTextBases(panel);
        SharedPreferences prefs = getSharedPreferences("butler_prefs", MODE_PRIVATE);
        nightMode = prefs.getBoolean("night_mode", true);
        swipeOpenEnabled = prefs.getBoolean("swipe_open_enabled", false);
        quickStopEnabled = prefs.getBoolean("quick_stop_enabled", false);
        reconnectEnabled = prefs.getBoolean("reconnect_enabled", true);
        cacheDoneRaid = prefs.getBoolean("cache_done_raid", false);
        cacheDoneAll = prefs.getBoolean("cache_done_all", false);
        loadAccounts();
        activeAccountId = prefs.getString("active_account_id", "");
        applyTheme();

        if (!restoreActiveAccountOnStart()) {
            String savedServer = prefs.getString("last_server", SERVER_JP);
            currentServer = normalizeServer(savedServer);
            updateServerTag();
            if (web != null) web.loadUrl(serverUrl(currentServer));
            appendLog("INFO", "华利弗随身管家已启动，正在加载" + serverShortName(currentServer) + "页面…（点「" + serverShortName(currentServer) + " • 点击更换服务器」可切换服务器）");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (pendingInstallApkPath != null && !pendingInstallApkPath.isEmpty()) {
            File apk = new File(pendingInstallApkPath);
            if (!apk.isFile()) {
                pendingInstallApkPath = "";
                return;
            }
            if (Build.VERSION.SDK_INT < 26 || getPackageManager().canRequestPackageInstalls()) {
                pendingInstallApkPath = "";
                launchApkInstall(apk);
            } else {
                pendingInstallApkPath = "";
                Toast.makeText(this, "尚未允许安装未知应用，请授权后重新点击「立即更新」", Toast.LENGTH_LONG).show();
            }
        }
    }

    private String normalizeServer(String server) {
        if (SERVER_INTL.equals(server)) return SERVER_INTL;
        if (SERVER_JP_ALL.equals(server)) return SERVER_JP_ALL;
        return SERVER_JP;
    }

    private void loadRerollData() {
        try {
            InputStream in = getAssets().open("reroll_data.json");
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) > 0) bos.write(buf, 0, n);
            in.close();
            rrData = new JSONObject(new String(bos.toByteArray(), StandardCharsets.UTF_8));
        } catch (Exception e) {
            rrData = null;
            appendLog("ERR", "读取能力锻造数据失败：" + e.getMessage());
        }
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }

    // ---------------- 脚本面板主题 ----------------
    private int tPanelBg() { return nightMode ? Color.parseColor("#0F172A") : Color.WHITE; }
    private int tPanelStroke() { return nightMode ? Color.parseColor("#1E293B") : Color.parseColor("#DCE5F2"); }
    private int tHeaderLine() { return nightMode ? Color.parseColor("#1E293B") : Color.parseColor("#F1F5F9"); }
    private int tSurface() { return nightMode ? Color.parseColor("#111C33") : Color.parseColor("#F8FAFC"); }
    private int tSurfaceStroke() { return nightMode ? Color.parseColor("#24344D") : Color.parseColor("#E2E8F0"); }
    private int tInputBg() { return nightMode ? Color.parseColor("#1E293B") : Color.WHITE; }
    private int tInputStroke() { return nightMode ? Color.parseColor("#334155") : Color.parseColor("#D7E3F4"); }
    private int tTextPrimary() { return nightMode ? Color.parseColor("#E2E8F0") : Color.parseColor("#0F172A"); }
    private int tTextNormal() { return nightMode ? Color.parseColor("#CBD5E1") : Color.parseColor("#334155"); }
    private int tTextSub() { return nightMode ? Color.parseColor("#94A3B8") : Color.parseColor("#64748B"); }
    private int tTextMuted() { return nightMode ? Color.parseColor("#64748B") : Color.parseColor("#94A3B8"); }
    private int tAccent() { return nightMode ? Color.parseColor("#60A5FA") : C_PRIMARY; }
    private int tAccentText() { return nightMode ? Color.parseColor("#93C5FD") : C_PRIMARY_DARK; }
    private int tLogBg() { return nightMode ? Color.parseColor("#111827") : Color.parseColor("#F8FAFF"); }
    private int tLogStroke() { return nightMode ? Color.parseColor("#24344D") : Color.parseColor("#DCE5F2"); }
    private int tLogText() { return nightMode ? Color.parseColor("#CBD5E1") : Color.parseColor("#334155"); }
    private int tChipOffBg() { return nightMode ? Color.parseColor("#1E293B") : Color.WHITE; }
    private int tChipOffStroke() { return nightMode ? Color.parseColor("#334155") : Color.parseColor("#E2E8F0"); }
    private int tChipOffText() { return nightMode ? Color.parseColor("#CBD5E1") : Color.parseColor("#334155"); }
    private int tGhostText() { return nightMode ? Color.parseColor("#E2E8F0") : Color.parseColor("#334155"); }

    private void addThemeApplier(Runnable r) {
        if (r == null) return;
        themeAppliers.add(r);
        r.run();
    }

    private void collectThemeTextBases(View v) {
        if (v == null) return;
        if (v instanceof TextView) {
            TextView tv = (TextView) v;
            Integer old = themeTextBase.get(tv);
            if (old == null) themeTextBase.put(tv, tv.getCurrentTextColor());
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) collectThemeTextBases(g.getChildAt(i));
        }
    }

    private int themedTextColor(int base) {
        if (!nightMode) return base;
        if (base == C_TEXT) return Color.parseColor("#E2E8F0");
        if (base == Color.parseColor("#334155")) return Color.parseColor("#CBD5E1");
        if (base == C_SUBTEXT) return Color.parseColor("#94A3B8");
        if (base == Color.parseColor("#94A3B8")) return Color.parseColor("#64748B");
        if (base == Color.parseColor("#475569")) return Color.parseColor("#94A3B8");
        if (base == C_PRIMARY_DARK) return Color.parseColor("#93C5FD");
        if (base == C_PRIMARY) return Color.parseColor("#60A5FA");
        if (base == Color.parseColor("#1E40AF")) return Color.parseColor("#93C5FD");
        if (base == Color.parseColor("#047857")) return Color.parseColor("#6EE7B7");
        return base;
    }

    private void applyTextColors() {
        for (Map.Entry<TextView, Integer> e : themeTextBase.entrySet()) {
            TextView tv = e.getKey();
            if (tv != null) tv.setTextColor(themedTextColor(e.getValue()));
        }
    }

    private void updateNightToggleIcon() {
        if (nightToggleBtn == null) return;
        nightToggleBtn.setImageResource(nightMode ? R.drawable.ic_moon : R.drawable.ic_sun);
        nightToggleBtn.setColorFilter(nightMode ? Color.parseColor("#FBBF24") : Color.parseColor("#64748B"));
        nightToggleBtn.setContentDescription(nightMode ? "切换到日间模式" : "切换到夜间模式");
    }

    private void toggleNightMode() {
        nightMode = !nightMode;
        getSharedPreferences("butler_prefs", MODE_PRIVATE).edit().putBoolean("night_mode", nightMode).apply();
        boolean reopenInspect = isTeamInspectPageVisible();
        boolean reopenAccount = isAccountPageVisible();
        boolean reopenWiki = isWikiPageVisible();
        applyTheme();
        if (reopenInspect) {
            closeTeamInspectPage();
            openTeamInspectPage();
        } else if (reopenAccount) {
            closeAccountManagerPage();
            openAccountManagerPage();
        } else if (reopenWiki) {
            String keepKind = wikiActiveKind;
            closeGameWikiPage();
            openGameWikiPage();
            if (keepKind != null && !keepKind.equals(wikiActiveKind)) switchWikiTab(keepKind);
        }
    }

    private void playSwitchSound() {
        try {
            if (switchTone == null) {
                switchTone = new ToneGenerator(AudioManager.STREAM_MUSIC, 18);
            }
            switchTone.startTone(ToneGenerator.TONE_PROP_BEEP, 35);
        } catch (Exception ignored) {}
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        int action = ev.getActionMasked();
        // 一旦识别为右滑展开，本次手势的后续事件全部吞掉，避免游戏收到无头无尾的残余触摸。
        if (swipeSwallow) {
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                swipeSwallow = false;
                swipeTrackThis = false;
            }
            return true;
        }
        if (swipeOpenEnabled && panel != null && panel.getVisibility() != View.VISIBLE) {
            if (action == MotionEvent.ACTION_DOWN) {
                swipeDownRawX = ev.getRawX();
                swipeDownRawY = ev.getRawY();
                swipeTrackThis = true;
                if (btnShowPanel != null && btnShowPanel.isShown()) {
                    int[] loc = new int[2];
                    btnShowPanel.getLocationOnScreen(loc);
                    if (swipeDownRawX >= loc[0] && swipeDownRawX <= loc[0] + btnShowPanel.getWidth()
                            && swipeDownRawY >= loc[1] && swipeDownRawY <= loc[1] + btnShowPanel.getHeight()) {
                        swipeTrackThis = false;
                    }
                }
            } else if (action == MotionEvent.ACTION_MOVE) {
                if (swipeTrackThis) {
                    float dx = ev.getRawX() - swipeDownRawX;
                    float dy = ev.getRawY() - swipeDownRawY;
                    if (dx > dp(44) && dx > Math.abs(dy) * 1.5f) {
                        swipeSwallow = true;
                        swipeTrackThis = false;
                        try {
                            MotionEvent cancel = MotionEvent.obtain(ev);
                            cancel.setAction(MotionEvent.ACTION_CANCEL);
                            super.dispatchTouchEvent(cancel);
                            cancel.recycle();
                        } catch (Exception ignored) {}
                        expandPanel();
                        return true;
                    }
                }
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                swipeTrackThis = false;
            }
        } else {
            swipeTrackThis = false;
        }
        return super.dispatchTouchEvent(ev);
    }

    private void updateEdgeSwipeCatcher() {
        // 右滑展开已改为全屏手势监听，在 dispatchTouchEvent 中处理，无需额外热区视图。
    }

    private void applySwitchTheme(android.widget.Switch sw) {
        if (sw == null) return;
        sw.setTrackTintList(new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{tAccent(), nightMode ? Color.parseColor("#64748B") : Color.parseColor("#94A3B8")}));
        sw.setThumbTintList(new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{Color.WHITE, Color.WHITE}));
    }

    private void applyTheme() {
        for (Runnable r : themeAppliers) {
            try { r.run(); } catch (Exception ignored) {}
        }
        applyTextColors();
        applyCacheTheme();
        updateRunControls(scriptRunning);
        if (supDrinkSw != null) {
            supDrinkSw.setTrackTintList(new ColorStateList(
                    new int[][]{{android.R.attr.state_checked}, {}},
                    new int[]{tAccent(), nightMode ? Color.parseColor("#64748B") : Color.parseColor("#94A3B8")}));
            supDrinkSw.setThumbTintList(new ColorStateList(
                    new int[][]{{android.R.attr.state_checked}, {}},
                    new int[]{Color.WHITE, Color.WHITE}));
        }
        refreshDrinkUi();
        refreshPoolUi();
        applySwitchTheme(supDrinkSw);
        applySwitchTheme(cbNoPeopleLimit);
        applySwitchTheme(poolSelfFallbackSw);
        applySwitchTheme(poolSupDrinkSw);
        applySwitchTheme(poolSupFallbackSw);
        for (android.widget.Switch dsw : dailySwitches.values()) applySwitchTheme(dsw);
        EditText[] poolEds = new EditText[]{etPoolPeople, etPoolLow, etPoolHigh};
        for (int i = 0; i < poolEds.length; i++) {
            if (poolEds[i] != null) {
                poolEds[i].setBackground(roundedBg(tInputBg(), 10, 1, tInputStroke()));
                poolEds[i].setTextColor(tTextPrimary());
            }
        }
        if (etPeople != null) {
            etPeople.setBackground(roundedBg(tInputBg(), 12, 1, tInputStroke()));
            etPeople.setTextColor(tTextPrimary());
        }
        if (cbNoPeopleLimit != null) {
            cbNoPeopleLimit.setTrackTintList(new ColorStateList(
                    new int[][]{{android.R.attr.state_checked}, {}},
                    new int[]{tAccent(), nightMode ? Color.parseColor("#64748B") : Color.parseColor("#94A3B8")}));
            cbNoPeopleLimit.setThumbTintList(new ColorStateList(
                    new int[][]{{android.R.attr.state_checked}, {}},
                    new int[]{Color.WHITE, Color.WHITE}));
        }
        if (btnSupManual != null) styleChip(btnSupManual, supportManual);
        if (btnSupScript != null) styleChip(btnSupScript, !supportManual);
        for (int i = 0; i < supDiffBtns.length; i++) if (supDiffBtns[i] != null) styleChip(supDiffBtns[i], supDiffOn[i]);
        for (int i = 0; i < selfDiffBtns.length; i++) if (selfDiffBtns[i] != null) styleChip(selfDiffBtns[i], i == selfDiffIdx);
        refreshBossCards(true, supBossOn, null, supBossCards, supBossLabels);
        refreshBossCards(false, null, selfBossSel, selfBossCards, selfBossLabels);
        if (supportManualTip != null) supportManualTip.setVisibility(supportManual ? View.VISIBLE : View.GONE);
        if (supportScriptBox != null) supportScriptBox.setVisibility(supportManual ? View.GONE : View.VISIBLE);
        applyRerollSlotVisibility();
        updateServerTag();
        updateNightToggleIcon();
        updateEdgeSwipeCatcher();
        styleModeTabs();
        styleHomeTiles();
        updateHomeRunningBar();
    }

    private void applyCacheTheme() {
        if (cacheCard == null) return;
        cacheCard.setBackground(cacheCardBg());
        if (cacheTitleTv != null) cacheTitleTv.setTextColor(nightMode ? Color.parseColor("#F1F5F9") : C_TEXT);
        if (cacheSubTv != null) cacheSubTv.setTextColor(nightMode ? Color.parseColor("#CBD5E1") : C_SUBTEXT);
        if (cacheArrowTv != null) cacheArrowTv.setTextColor(nightMode ? Color.parseColor("#CBD5E1") : Color.parseColor("#64748B"));
        if (cacheIconView != null) {
            cacheIconView.setColorFilter(nightMode ? Color.parseColor("#93C5FD") : C_PRIMARY);
            cacheIconView.setBackground(roundedBg(
                    nightMode ? Color.parseColor("#172554") : Color.parseColor("#EFF6FF"),
                    12, 0, Color.TRANSPARENT));
        }
        if (cacheProgress != null) {
            cacheProgress.setProgressTintList(ColorStateList.valueOf(nightMode ? Color.parseColor("#60A5FA") : C_PRIMARY));
            cacheProgress.setProgressBackgroundTintList(ColorStateList.valueOf(
                    nightMode ? Color.parseColor("#334155") : Color.parseColor("#DBEAFE")));
        }
    }

    private boolean isValidOfficialWikiJs(String js) {
        if (js == null) return false;
        String s = js.trim();
        if (!s.startsWith("window.__HLF_OFFICIAL_ZH__")) return false;
        int b = s.indexOf('{');
        int e = s.lastIndexOf('}');
        if (b < 0 || e <= b) return false;
        try {
            JSONObject obj = new JSONObject(s.substring(b, e + 1));
            return obj.length() >= 1000;
        } catch (Exception ex) {
            return false;
        }
    }

    private String readCachedWikiDict() {
        try {
            File f = new File(getFilesDir(), WIKI_DICT_CACHE_FILE);
            if (!f.isFile() || f.length() < 1000 || f.length() > 8L * 1024L * 1024L) return null;
            FileInputStream in = new FileInputStream(f);
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            try {
                while ((n = in.read(buf)) > 0) bos.write(buf, 0, n);
            } finally {
                try { in.close(); } catch (Exception ignored) {}
            }
            String js = new String(bos.toByteArray(), StandardCharsets.UTF_8);
            return isValidOfficialWikiJs(js) ? js : null;
        } catch (Exception e) {
            return null;
        }
    }

    private String fetchWikiDictFromGitHubApi() {
        try {
            String body = wikiHttpGet(WIKI_DICT_REMOTE_API);
            if (body == null || body.isEmpty()) return null;
            JSONObject o = new JSONObject(body);
            String enc = o.optString("encoding", "");
            String content = o.optString("content", "");
            if (!content.isEmpty() && "base64".equalsIgnoreCase(enc)) {
                byte[] data = Base64.decode(content, Base64.DEFAULT);
                return new String(data, StandardCharsets.UTF_8);
            }
            if (content.startsWith("window.__HLF_OFFICIAL_ZH__")) return content;
        } catch (Exception e) {
            return null;
        }
        return null;
    }

    private void checkWikiDictUpdateIfNeeded() {
        try {
            final SharedPreferences sp = wikiMtPrefs();
            long last = sp.getLong("dict_last_check", 0L);
            if (last > 0 && System.currentTimeMillis() - last < WIKI_DICT_CHECK_INTERVAL_MS) return;
            if (avatarExecutor == null) return;
            avatarExecutor.execute(new Runnable() {
                @Override public void run() {
                    try {
                        String body = fetchWikiDictFromGitHubApi();
                        if (!isValidOfficialWikiJs(body)) body = wikiHttpGet(WIKI_DICT_REMOTE_URL);
                        if (!isValidOfficialWikiJs(body)) return;
                        String js = body.trim();
                        if (!js.endsWith(";")) js = js + ";";
                        String newHash = sha256Hex(js);
                        if (newHash == null || newHash.isEmpty()) return;
                        sp.edit().putLong("dict_last_check", System.currentTimeMillis()).apply();
                        File dst = new File(getFilesDir(), WIKI_DICT_CACHE_FILE);
                        String prevHash = sp.getString("dict_remote_hash", "");
                        if (newHash.equals(prevHash) && dst.isFile()) return;
                        File tmp = new File(getFilesDir(), WIKI_DICT_CACHE_FILE + ".tmp");
                        byte[] bytes = js.getBytes(StandardCharsets.UTF_8);
                        FileOutputStream fos = new FileOutputStream(tmp);
                        try {
                            fos.write(bytes);
                        } finally {
                            try { fos.close(); } catch (Exception ignored) {}
                        }
                        if (dst.exists()) dst.delete();
                        if (!tmp.renameTo(dst)) {
                            FileOutputStream out2 = new FileOutputStream(dst);
                            try {
                                out2.write(bytes);
                            } finally {
                                try { out2.close(); } catch (Exception ignored) {}
                            }
                            tmp.delete();
                        }
                        sp.edit().putString("dict_remote_hash", newHash).apply();
                        runOnUiThread(new Runnable() {
                            @Override public void run() {
                                loadScripts();
                                if (web != null && officialWikiZhScript != null && !officialWikiZhScript.isEmpty()) {
                                    try { web.evaluateJavascript(officialWikiZhScript, null); } catch (Exception ignored) {}
                                }
                                appendLog("INFO", "游戏百科官译词库已更新");
                                if (isWikiPageVisible()) {
                                    wikiCache.clear();
                                    requestWikiList(wikiActiveKind, true);
                                }
                            }
                        });
                    } catch (Exception ignored) {}
                }
            });
        } catch (Exception ignored) {}
    }

    private boolean isValidWikiTextZhJs(String js) {
        if (js == null) return false;
        String s = js.trim();
        if (!s.startsWith("window.__HLF_WIKI_ZH_TEXT__")) return false;
        int b = s.indexOf('{');
        int e = s.lastIndexOf('}');
        if (b < 0 || e <= b) return false;
        try {
            JSONObject obj = new JSONObject(s.substring(b, e + 1));
            JSONObject c = obj.optJSONObject("c");
            return c != null && c.length() >= 50;
        } catch (Exception ex) {
            return false;
        }
    }

    private String readCachedWikiText() {
        try {
            File f = new File(getFilesDir(), WIKI_TEXT_CACHE_FILE);
            if (!f.isFile() || f.length() < 1000 || f.length() > 8L * 1024L * 1024L) return null;
            FileInputStream in = new FileInputStream(f);
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            try {
                while ((n = in.read(buf)) > 0) bos.write(buf, 0, n);
            } finally {
                try { in.close(); } catch (Exception ignored) {}
            }
            String js = new String(bos.toByteArray(), StandardCharsets.UTF_8);
            return isValidWikiTextZhJs(js) ? js : null;
        } catch (Exception e) {
            return null;
        }
    }

    private String fetchWikiTextFromGitHubApi() {
        try {
            String body = wikiHttpGet(WIKI_TEXT_REMOTE_API);
            if (body == null || body.isEmpty()) return null;
            JSONObject o = new JSONObject(body);
            String enc = o.optString("encoding", "");
            String content = o.optString("content", "");
            if (!content.isEmpty() && "base64".equalsIgnoreCase(enc)) {
                byte[] data = Base64.decode(content, Base64.DEFAULT);
                return new String(data, StandardCharsets.UTF_8);
            }
            if (content.startsWith("window.__HLF_WIKI_ZH_TEXT__")) return content;
        } catch (Exception e) {
            return null;
        }
        return null;
    }

    private void checkWikiTextUpdateIfNeeded() {
        try {
            final SharedPreferences sp = wikiMtPrefs();
            long last = sp.getLong("text_last_check", 0L);
            if (last > 0 && System.currentTimeMillis() - last < WIKI_DICT_CHECK_INTERVAL_MS) return;
            if (wikiTransExecutor == null) return;
            wikiTransExecutor.execute(new Runnable() {
                @Override public void run() {
                    try {
                        String body = fetchWikiTextFromGitHubApi();
                        if (!isValidWikiTextZhJs(body)) body = wikiHttpGet(WIKI_TEXT_REMOTE_URL);
                        if (!isValidWikiTextZhJs(body)) return;
                        String js = body.trim();
                        if (!js.endsWith(";")) js = js + ";";
                        String newHash = sha256Hex(js);
                        if (newHash == null || newHash.isEmpty()) return;
                        sp.edit().putLong("text_last_check", System.currentTimeMillis()).apply();
                        File dst = new File(getFilesDir(), WIKI_TEXT_CACHE_FILE);
                        String prevHash = sp.getString("text_remote_hash", "");
                        if (newHash.equals(prevHash) && dst.isFile()) return;
                        File tmp = new File(getFilesDir(), WIKI_TEXT_CACHE_FILE + ".tmp");
                        byte[] bytes = js.getBytes(StandardCharsets.UTF_8);
                        FileOutputStream fos = new FileOutputStream(tmp);
                        try {
                            fos.write(bytes);
                        } finally {
                            try { fos.close(); } catch (Exception ignored) {}
                        }
                        if (dst.exists()) dst.delete();
                        if (!tmp.renameTo(dst)) {
                            FileOutputStream out2 = new FileOutputStream(dst);
                            try {
                                out2.write(bytes);
                            } finally {
                                try { out2.close(); } catch (Exception ignored) {}
                            }
                            tmp.delete();
                        }
                        sp.edit().putString("text_remote_hash", newHash).apply();
                        runOnUiThread(new Runnable() {
                            @Override public void run() {
                                loadScripts();
                                if (web != null && wikiZhTextScript != null && !wikiZhTextScript.isEmpty()) {
                                    try { web.evaluateJavascript(wikiZhTextScript, null); } catch (Exception ignored) {}
                                }
                                appendLog("INFO", "游戏百科离线中文数据已更新");
                                if (isWikiPageVisible()) {
                                    wikiCache.clear();
                                    requestWikiList(wikiActiveKind, true);
                                }
                            }
                        });
                    } catch (Exception ignored) {}
                }
            });
        } catch (Exception ignored) {}
    }

    private static class HotUpdateManifest {
        JSONObject json;
        byte[] bytes;
        String sigText;
        String base;
    }

    private void refreshHotUpdateState() {
        String bundled = getCurrentAppVersionName();
        File root = new File(getFilesDir(), "hot_update");
        File active = new File(root, "active");
        File previous = new File(root, "previous");
        JSONObject manifest = verifyHotUpdateDir(active);
        if (manifest == null && previous.isDirectory()) {
            JSONObject prev = verifyHotUpdateDir(previous);
            if (prev != null) {
                deleteTreeQuietly(active);
                if (previous.renameTo(active)) manifest = prev;
            }
        }
        if (manifest != null) {
            String v = manifest.optString("version", "").trim();
            if (!v.isEmpty() && compareVersionNames(v, bundled) >= 0) {
                usingHotUpdate = true;
                hotUpdateActiveVersion = v;
                hotUpdateActiveDir = active;
                return;
            }
        }
        usingHotUpdate = false;
        hotUpdateActiveVersion = bundled;
        hotUpdateActiveDir = null;
    }

    private String hotUpdateStatusText() {
        String appV = getCurrentAppVersionName();
        if (usingHotUpdate) {
            return "当前脚本：热更新 v" + hotUpdateActiveVersion + "（App 壳 v" + appV
                    + "）。更新日常、抽 Box 等脚本无需重装 APK。";
        }
        return "当前脚本：内置 v" + appV
                + "。更新日常、抽 Box 等脚本无需重装 APK，只改 Java 功能才需安装新版。";
    }

    private boolean isHotUpdateFile(String name) {
        if (name == null) return false;
        for (String f : HOT_UPDATE_FILES) {
            if (f.equals(name)) return true;
        }
        return false;
    }

    private JSONObject verifyHotUpdateDir(File dir) {
        try {
            if (dir == null || !dir.isDirectory()) return null;
            File manifestFile = new File(dir, "manifest.json");
            File sigFile = new File(dir, "manifest.sig");
            if (!manifestFile.isFile() || !sigFile.isFile()) return null;
            byte[] manifestBytes = hotReadFileLimited(manifestFile, 512 * 1024);
            byte[] sigBytes = hotReadFileLimited(sigFile, 32 * 1024);
            if (manifestBytes == null || sigBytes == null) return null;
            String sigText = new String(sigBytes, StandardCharsets.UTF_8).trim();
            if (!verifyHotUpdateSignature(manifestBytes, sigText)) return null;
            JSONObject manifest = new JSONObject(new String(manifestBytes, StandardCharsets.UTF_8));
            if (!HOT_UPDATE_REGION.equals(manifest.optString("region", ""))) return null;
            String version = manifest.optString("version", "").trim();
            if (version.isEmpty()) return null;
            String minApp = manifest.optString("minAppVersion", "").trim();
            if (!minApp.isEmpty() && compareVersionNames(minApp, getCurrentAppVersionName()) > 0) {
                return null;
            }
            JSONObject files = manifest.optJSONObject("files");
            if (files == null || files.length() != HOT_UPDATE_FILES.length) return null;
            for (String name : HOT_UPDATE_FILES) {
                JSONObject meta = files.optJSONObject(name);
                if (meta == null) return null;
                File f = new File(dir, name);
                if (!f.isFile()) return null;
                long size = meta.optLong("size", -1L);
                if (size < 0 || size != f.length()) return null;
                String expected = meta.optString("sha256", "").trim();
                if (expected.isEmpty() || !expected.equalsIgnoreCase(hotSha256Hex(f))) return null;
            }
            return manifest;
        } catch (Exception e) {
            return null;
        }
    }

    private boolean verifyHotUpdateSignature(byte[] manifestBytes, String sigText) {
        try {
            byte[] pubDer = Base64.decode(HOT_UPDATE_PUBLIC_KEY_BASE64, Base64.DEFAULT);
            PublicKey pub = KeyFactory.getInstance("EC")
                    .generatePublic(new X509EncodedKeySpec(pubDer));
            Signature sig = Signature.getInstance("SHA256withECDSA");
            sig.initVerify(pub);
            sig.update(manifestBytes);
            return sig.verify(Base64.decode(sigText, Base64.DEFAULT));
        } catch (Exception e) {
            return false;
        }
    }

    private byte[] hotReadFileLimited(File f, int maxBytes) {
        FileInputStream in = null;
        try {
            long len = f.length();
            if (len <= 0 || len > maxBytes) return null;
            in = new FileInputStream(f);
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            int total = 0;
            while ((n = in.read(buf)) > 0) {
                total += n;
                if (total > maxBytes) return null;
                bos.write(buf, 0, n);
            }
            return bos.toByteArray();
        } catch (Exception e) {
            return null;
        } finally {
            if (in != null) try { in.close(); } catch (Exception ignored) {}
        }
    }

    private String hotSha256Hex(File f) {
        byte[] data = hotReadFileLimited(f, 16 * 1024 * 1024);
        return data == null ? "" : hotSha256Hex(data);
    }

    private String hotSha256Hex(byte[] data) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] dig = md.digest(data);
            StringBuilder sb = new StringBuilder(dig.length * 2);
            for (byte b : dig) sb.append(String.format(Locale.ROOT, "%02x", b & 0xff));
            return sb.toString();
        } catch (Exception e) {
            return "";
        }
    }

    private void hotDeleteTree(File f) {
        if (f == null || !f.exists()) return;
        if (f.isDirectory()) {
            File[] children = f.listFiles();
            if (children != null) {
                for (File c : children) hotDeleteTree(c);
            }
        }
        try { f.delete(); } catch (Exception ignored) {}
    }

    private void deleteTreeQuietly(File f) {
        hotDeleteTree(f);
    }

    private void hotWriteBytes(File f, byte[] data) throws IOException {
        File parent = f.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();
        FileOutputStream out = new FileOutputStream(f);
        try {
            out.write(data);
        } finally {
            try { out.close(); } catch (Exception ignored) {}
        }
    }

    private byte[] hotUpdateHttpGetBytes(String urlStr, int maxBytes) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(20000);
            conn.setInstanceFollowRedirects(true);
            conn.setRequestMethod("GET");
            conn.setRequestProperty("User-Agent",
                    "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Mobile Safari/537.36");
            conn.setRequestProperty("Accept", "application/json,text/plain,*/*");
            int status = conn.getResponseCode();
            if (status < 200 || status >= 300) return null;
            InputStream in = conn.getInputStream();
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            int total = 0;
            try {
                while ((n = in.read(buf)) > 0) {
                    total += n;
                    if (total > maxBytes) return null;
                    bos.write(buf, 0, n);
                }
            } finally {
                try { in.close(); } catch (Exception ignored) {}
            }
            return bos.toByteArray();
        } catch (Exception e) {
            return null;
        } finally {
            if (conn != null) try { conn.disconnect(); } catch (Exception ignored) {}
        }
    }

    private HotUpdateManifest fetchHotUpdateManifest() {
        for (String base : HOT_UPDATE_BASES) {
            byte[] manifestBytes = hotUpdateHttpGetBytes(base + "/manifest.json", 512 * 1024);
            if (manifestBytes == null) continue;
            byte[] sigBytes = hotUpdateHttpGetBytes(base + "/manifest.sig", 32 * 1024);
            if (sigBytes == null) continue;
            String sigText = new String(sigBytes, StandardCharsets.UTF_8).trim();
            if (!verifyHotUpdateSignature(manifestBytes, sigText)) continue;
            try {
                JSONObject json = new JSONObject(new String(manifestBytes, StandardCharsets.UTF_8));
                if (!HOT_UPDATE_REGION.equals(json.optString("region", ""))) continue;
                String version = json.optString("version", "").trim();
                if (version.isEmpty()) continue;
                HotUpdateManifest hm = new HotUpdateManifest();
                hm.json = json;
                hm.bytes = manifestBytes;
                hm.sigText = sigText;
                hm.base = base;
                return hm;
            } catch (Exception ignored) {}
        }
        return null;
    }

    private String readBundledAssetText(String f) throws IOException {
        InputStream in = getAssets().open(f);
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) bos.write(buf, 0, n);
            return new String(bos.toByteArray(), StandardCharsets.UTF_8);
        } finally {
            try { in.close(); } catch (Exception ignored) {}
        }
    }

    private String readHotUpdateScriptText(String f) {
        if (!usingHotUpdate || hotUpdateActiveDir == null || !isHotUpdateFile(f)) return null;
        try {
            File file = new File(hotUpdateActiveDir, f);
            if (!file.isFile()) return null;
            byte[] bytes = hotReadFileLimited(file, 16 * 1024 * 1024);
            if (bytes == null) return null;
            return new String(bytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            return null;
        }
    }

    private void checkAndRunHotUpdate(final Button btn, final TextView statusTv) {
        if (hotUpdateBusy) {
            Toast.makeText(this, "正在处理脚本热更新，请稍候", Toast.LENGTH_SHORT).show();
            return;
        }
        if (scriptRunning) {
            Toast.makeText(this, "请先停止当前运行中的任务，再执行脚本热更新", Toast.LENGTH_LONG).show();
            return;
        }
        hotUpdateBusy = true;
        if (btn != null) {
            btn.setEnabled(false);
            btn.setText("检查中…");
        }
        if (cacheExecutor == null) {
            hotUpdateBusy = false;
            if (btn != null) { btn.setEnabled(true); btn.setText("检查热更新"); }
            Toast.makeText(this, "当前无法执行脚本热更新，请稍后再试", Toast.LENGTH_SHORT).show();
            return;
        }
        cacheExecutor.execute(new Runnable() {
            @Override public void run() {
                String errMsg = null;
                String okMsg = "";
                boolean updated = false;
                File root = new File(getFilesDir(), "hot_update");
                File stage = null;
                try {
                    HotUpdateManifest hm = fetchHotUpdateManifest();
                    if (hm == null) throw new IOException("热更新源不可用或验签失败");
                    String minApp = hm.json.optString("minAppVersion", "").trim();
                    if (!minApp.isEmpty()
                            && compareVersionNames(minApp, getCurrentAppVersionName()) > 0) {
                        throw new IOException("需要先安装新版 App v" + minApp + " 后再更新脚本");
                    }
                    final String version = hm.json.optString("version", "").trim();
                    if (version.isEmpty()) throw new IOException("清单缺少版本号");
                    if (compareVersionNames(version, hotUpdateActiveVersion) <= 0) {
                        okMsg = "脚本已是最新版本 v" + hotUpdateActiveVersion;
                    } else {
                        if (!root.exists() && !root.mkdirs()) throw new IOException("无法创建热更新目录");
                        stage = new File(root, "stage_" + System.currentTimeMillis());
                        if (!stage.mkdirs()) throw new IOException("无法创建暂存目录");
                        hotWriteBytes(new File(stage, "manifest.json"), hm.bytes);
                        hotWriteBytes(new File(stage, "manifest.sig"),
                                hm.sigText.getBytes(StandardCharsets.UTF_8));
                        JSONObject files = hm.json.optJSONObject("files");
                        if (files == null) throw new IOException("清单缺少 files");
                        for (String name : HOT_UPDATE_FILES) {
                            JSONObject meta = files.optJSONObject(name);
                            if (meta == null) throw new IOException("清单缺少文件 " + name);
                            byte[] data = null;
                            for (String base : new String[]{hm.base, HOT_UPDATE_BASES[0], HOT_UPDATE_BASES[1], HOT_UPDATE_BASES[2]}) {
                                data = hotUpdateHttpGetBytes(base + "/files/" + name, 16 * 1024 * 1024);
                                if (data != null) break;
                            }
                            if (data == null) throw new IOException("下载失败：" + name);
                            if (meta.optLong("size", -1L) != data.length) {
                                throw new IOException("文件大小不匹配：" + name);
                            }
                            String expected = meta.optString("sha256", "").trim();
                            if (expected.isEmpty() || !expected.equalsIgnoreCase(hotSha256Hex(data))) {
                                throw new IOException("文件校验失败：" + name);
                            }
                            hotWriteBytes(new File(stage, name), data);
                        }
                        if (verifyHotUpdateDir(stage) == null) {
                            throw new IOException("热更新包整体校验失败");
                        }
                        File active = new File(root, "active");
                        File previous = new File(root, "previous");
                        deleteTreeQuietly(previous);
                        if (active.exists() && !active.renameTo(previous)) {
                            throw new IOException("无法备份旧脚本目录");
                        }
                        if (!stage.renameTo(active)) {
                            if (previous.exists() && !active.exists()) previous.renameTo(active);
                            throw new IOException("无法切换新脚本目录");
                        }
                        stage = null;
                        updated = true;
                        okMsg = "脚本热更新成功：v" + version + "，正在刷新游戏";
                    }
                } catch (Exception e) {
                    errMsg = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
                } finally {
                    if (stage != null) deleteTreeQuietly(stage);
                }
                final String finalErr = errMsg;
                final String finalOk = okMsg;
                final boolean finalUpdated = updated;
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        hotUpdateBusy = false;
                        if (btn != null) {
                            btn.setEnabled(true);
                            btn.setText("检查热更新");
                        }
                        if (finalErr != null) {
                            appendLog("ERR", "脚本热更新失败：" + finalErr);
                            Toast.makeText(MainActivity.this,
                                    "脚本热更新失败：" + finalErr, Toast.LENGTH_LONG).show();
                            return;
                        }
                        appendLog("OK", finalOk);
                        Toast.makeText(MainActivity.this, finalOk, Toast.LENGTH_LONG).show();
                        if (finalUpdated) {
                            refreshHotUpdateState();
                            loadScripts();
                            if (statusTv != null) statusTv.setText(hotUpdateStatusText());
                            reloadGamePage();
                        }
                    }
                });
            }
        });
    }

    private void rollbackHotUpdate(final TextView statusTv) {
        if (hotUpdateBusy) {
            Toast.makeText(this, "正在处理脚本热更新，请稍候", Toast.LENGTH_SHORT).show();
            return;
        }
        if (scriptRunning) {
            Toast.makeText(this, "请先停止当前运行中的任务，再回滚脚本", Toast.LENGTH_LONG).show();
            return;
        }
        if (!usingHotUpdate) {
            Toast.makeText(this, "当前使用的是内置脚本，没有可回滚的热更新", Toast.LENGTH_SHORT).show();
            return;
        }
        File root = new File(getFilesDir(), "hot_update");
        File active = new File(root, "active");
        File previous = new File(root, "previous");
        if (previous.isDirectory() && verifyHotUpdateDir(previous) != null) {
            File old = new File(root, "rollback_tmp");
            deleteTreeQuietly(old);
            if (active.exists() && !active.renameTo(old)) {
                Toast.makeText(this, "回滚失败：无法移动当前脚本", Toast.LENGTH_LONG).show();
                return;
            }
            if (!previous.renameTo(active)) {
                if (old.exists() && !active.exists()) old.renameTo(active);
                Toast.makeText(this, "回滚失败：无法恢复上一版脚本", Toast.LENGTH_LONG).show();
                return;
            }
            deleteTreeQuietly(old);
        } else {
            deleteTreeQuietly(active);
        }
        refreshHotUpdateState();
        loadScripts();
        if (statusTv != null) statusTv.setText(hotUpdateStatusText());
        appendLog("OK", "已回滚脚本，当前脚本 v" + hotUpdateActiveVersion);
        Toast.makeText(this, "已回滚脚本，当前脚本 v" + hotUpdateActiveVersion,
                Toast.LENGTH_LONG).show();
        reloadGamePage();
    }

    private void loadScripts() {
        String[] files = {"hlf_hook.js", "hlf_helpers.js", "hlf_mobile_ext.js", "team_inspect.js", "official_wiki_zh.js", "wiki_zh_text.js", "game_wiki.js", "hlf_daily.js", "hlf_autobox.js", "hlf_orchestrator.js"};
        scriptBodies.clear();
        officialWikiZhScript = "";
        wikiZhTextScript = "";
        StringBuilder sb = new StringBuilder();
        sb.append("<script>\n").append(JS_ERROR_HOOK).append("\n</script>\n");
        for (String f : files) {
            try {
                String js = null;
                boolean isOfficialDict = "official_wiki_zh.js".equals(f);
                boolean isWikiText = "wiki_zh_text.js".equals(f);
                if (isOfficialDict) js = readCachedWikiDict();
                else if (isWikiText) js = readCachedWikiText();
                if (js == null) js = readHotUpdateScriptText(f);
                if (js == null) js = readBundledAssetText(f);
                js = js.replace("</script", "<\\/script");
                if (isOfficialDict) officialWikiZhScript = js;
                else if (isWikiText) wikiZhTextScript = js;
                scriptBodies.add(js);
                // 每个脚本单独一个 <script> 标签，任何一个文件出错都不会阻断后面的脚本。
                sb.append("<script>\n").append(js).append("\n</script>\n");
            } catch (Exception e) {
                appendLog("ERR", "读取脚本失败 " + f + ": " + e.getMessage());
            }
        }
        injectedScripts = sb.toString();
        try {
            String js = readHotUpdateScriptText("hlf_relay.js");
            if (js == null) js = readBundledAssetText("hlf_relay.js");
            relayScript = js.replace("</script", "<\\/script");
        } catch (Exception e) {
            relayScript = "";
            appendLog("ERR", "读取桥接转发脚本失败：" + e.getMessage());
        }
        try {
            String js = readHotUpdateScriptText("canvas_fit.js");
            if (js == null) js = readBundledAssetText("canvas_fit.js");
            canvasFitScript = js;
        } catch (Exception e) {
            canvasFitScript = "";
            appendLog("ERR", "读取画布适配脚本失败：" + e.getMessage());
        }
        try {
            String js = readHotUpdateScriptText("team_inspect.js");
            if (js == null) js = readBundledAssetText("team_inspect.js");
            teamInspectScript = js;
        } catch (Exception e) {
            teamInspectScript = "";
            appendLog("ERR", "读取队伍检视脚本失败：" + e.getMessage());
        }
    }

    @SuppressLint({"SetJavaScriptEnabled", "AddJavascriptInterface"})
    private WebView createGameWebView() {
        WebView w = new WebView(this);
        WebSettings s = w.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setJavaScriptCanOpenWindowsAutomatically(true);
        s.setSupportMultipleWindows(true);
        s.setUseWideViewPort(true);
        s.setLoadWithOverviewMode(true);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        s.setDisplayZoomControls(false);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        s.setUserAgentString(DESKTOP_UA);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(true);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(w, true);
        w.addJavascriptInterface(new Bridge(), "AndroidBridge");
        w.setWebViewClient(new GameClient());
        w.setWebChromeClient(new GameChrome());
        w.setBackgroundColor(Color.BLACK);
        w.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override public void onLayoutChange(View v, int left, int top, int right, int bottom,
                                                 int oldLeft, int oldTop, int oldRight, int oldBottom) {
                if (right - left != oldRight - oldLeft || bottom - top != oldBottom - oldTop) {
                    injectCanvasFit((WebView) v);
                }
            }
        });
        return w;
    }

    private void injectCanvasFit(WebView w) {
        if (w == null || canvasFitScript == null || canvasFitScript.length() == 0) return;
        try {
            w.evaluateJavascript(canvasFitScript, null);
        } catch (Exception ignored) {}
    }

    private void injectBridgeScripts(WebView w) {
        if (w == null) return;
        try { w.evaluateJavascript(JS_ERROR_HOOK, null); } catch (Exception ignored) {}
        for (int i = 0; i < scriptBodies.size(); i++) {
            try { w.evaluateJavascript(scriptBodies.get(i), null); } catch (Exception ignored) {}
        }
    }

    private void injectRelayScript(WebView w) {
        if (w == null || relayScript == null || relayScript.length() == 0) return;
        try { w.evaluateJavascript(JS_ERROR_HOOK, null); } catch (Exception ignored) {}
        try { w.evaluateJavascript(relayScript, null); } catch (Exception ignored) {}
    }

    private boolean isGameHtml(String url) {
        if (url == null) return false;
        String host = "";
        String path = "";
        try {
            Uri u = Uri.parse(url);
            host = u.getHost() == null ? "" : u.getHost().toLowerCase(Locale.ROOT);
            path = u.getPath() == null ? "" : u.getPath().toLowerCase(Locale.ROOT);
        } catch (Exception ignored) {}
        if (!path.endsWith(".html") && !path.endsWith(".htm")) return false;
        // 只认游戏/DMM/EROLABS 自己域名，绝不能误伤推特分享按钮等外站 iframe
        boolean knownHost = host.contains("dmm.co.jp") || host.contains("dmm.com")
                || host.contains("ero-labs") || host.contains("erolabs")
                || host.contains("cravesaga") || host.contains("crave-saga")
                || host.contains("johren.games")
                || host.endsWith(".cloudfront.net");
        if (!knownHost) return false;
        String base = host + path;
        // 只认真正的游戏入口页，不能再按域名里带 crave-saga 一刀切：
        // index_dmm.html 里还嵌了 /footer/footer.html 等同域 HTML，它们也跑脚本会抢指令，
        // 在没加载 cc 的页面上把界面永远判成 loading。
        if (path.contains("/client/")) return true;
        if (path.contains("index_dmm")) return true;
        if (path.contains("cloud_game")) return true;
        return false;
    }

    // DMM 外层壳页 / osapi 中间页 / artemis 游戏页：提前注入画布适配，避免桌面页面被缩成一条
    private boolean isEroWrapper(String url) {
        try {
            Uri u = Uri.parse(url);
            String host = u.getHost() == null ? "" : u.getHost().toLowerCase(Locale.ROOT);
            return host.contains("ero-labs") || host.contains("erolabs");
        } catch (Exception ignored) {}
        return false;
    }

    private boolean isDmmFrameHtml(String url) {
        try {
            Uri u = Uri.parse(url);
            String host = u.getHost() == null ? "" : u.getHost().toLowerCase(Locale.ROOT);
            String path = u.getPath() == null ? "" : u.getPath().toLowerCase(Locale.ROOT);
            if (host.contains("play.games.dmm.") && path.contains("/game/")) return true;
            if (host.contains("osapi.dmm.") && path.contains("/gadgets/ifr")) return true;
            if (host.contains("artemis.games.dmm.")) {
                if (path.isEmpty() || path.endsWith("/") || path.endsWith(".html") || path.endsWith(".htm")) return true;
            }
        } catch (Exception ignored) {}
        return false;
    }

    private WebResourceResponse interceptGameHtml(WebResourceRequest request, boolean withBridge) {
        String url = request.getUrl().toString();
        HttpURLConnection conn = null;
        try {
            URL u = new URL(url);
            conn = (HttpURLConnection) u.openConnection();
            conn.setConnectTimeout(12000);
            conn.setReadTimeout(15000);
            conn.setInstanceFollowRedirects(true);
            conn.setRequestMethod("GET");
            conn.setRequestProperty("User-Agent", DESKTOP_UA);
            conn.setRequestProperty("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8");
            conn.setRequestProperty("Accept-Language", "ja-JP,ja;q=0.9,zh-CN;q=0.8,en;q=0.6");
            conn.setRequestProperty("Accept-Encoding", "gzip, deflate");
            String cookie = CookieManager.getInstance().getCookie(url);
            if (cookie != null && !cookie.isEmpty()) conn.setRequestProperty("Cookie", cookie);
            try {
                String ref = request.getRequestHeaders() != null ? request.getRequestHeaders().get("Referer") : null;
                if (ref != null && !ref.isEmpty()) conn.setRequestProperty("Referer", ref);
            } catch (Exception ignored) {}
            int status = conn.getResponseCode();
            if (status < 200 || status >= 400) return null;
            try {
                for (Map.Entry<String, java.util.List<String>> en : conn.getHeaderFields().entrySet()) {
                    if (en.getKey() != null && en.getKey().equalsIgnoreCase("Set-Cookie") && en.getValue() != null) {
                        for (String sc : en.getValue()) {
                            if (sc != null && !sc.isEmpty()) CookieManager.getInstance().setCookie(url, sc);
                        }
                    }
                }
            } catch (Exception ignored) {}
            InputStream raw = conn.getInputStream();
            String enc = conn.getContentEncoding();
            InputStream in = raw;
            if (enc != null && enc.toLowerCase(Locale.ROOT).contains("gzip")) {
                in = new GZIPInputStream(raw);
            } else if (enc != null && enc.toLowerCase(Locale.ROOT).contains("deflate")) {
                in = new InflaterInputStream(raw);
            }
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) bos.write(buf, 0, n);
            in.close();
            String html = new String(bos.toByteArray(), StandardCharsets.UTF_8);
            html = html.replaceAll("(?is)<meta[^>]+http-equiv\\s*=\\s*[\"']?content-security-policy[^>]*>", "");
            String injectTag = "<script>\n" + canvasFitScript + "\n</script>";
            if (withBridge) {
                injectTag += "<script>\ntry{performance.setResourceTimingBufferSize(20000);}catch(e){}\n</script>\n"
                        + injectedScripts;
            } else if (relayScript != null && relayScript.length() > 0) {
                // DMM/EROLABS 外层壳页：只注入跨 iframe 的消息转发器，让顶层页面帮忙轮询指令、转发日志
                injectTag += "<script>\n" + JS_ERROR_HOOK + "\n</script>\n"
                        + "<script>\n" + relayScript + "\n</script>";
            }
            int bodyEnd = html.toLowerCase(Locale.ROOT).lastIndexOf("</body>");
            if (bodyEnd >= 0) html = html.substring(0, bodyEnd) + injectTag + html.substring(bodyEnd);
            else html = html + injectTag;
            byte[] out = html.getBytes(StandardCharsets.UTF_8);
            Map<String, String> headers = new HashMap<>();
            headers.put("Content-Type", "text/html; charset=utf-8");
            headers.put("Cache-Control", "no-store");
            headers.put("Content-Length", String.valueOf(out.length));
            return new WebResourceResponse("text/html", "utf-8", 200, "OK", headers,
                    new ByteArrayInputStream(out));
        } catch (Exception e) {
            runOnUiThread(new Runnable() {
                @Override public void run() {
                    appendLog("ERR", "拉取/注入游戏页面失败：" + e.getMessage());
                }
            });
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private class GameClient extends WebViewClient {
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            String url = request.getUrl().toString();
            if (url.startsWith("http://") || url.startsWith("https://")) return false;
            if (url.startsWith("intent:")) {
                try {
                    Intent intent = Intent.parseUri(url, Intent.URI_INTENT_SCHEME);
                    startActivity(intent);
                } catch (Exception ignored) {}
                return true;
            }
            return true;
        }

        @Override
        public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
            try {
                String url = request.getUrl().toString();
                if (isGameHtml(url)) {
                    WebResourceResponse r = interceptGameHtml(request, true);
                    if (r != null) return r;
                } else if (isDmmFrameHtml(url)) {
                    WebResourceResponse r = interceptGameHtml(request, false);
                    if (r != null) return r;
                } else if (request != null && "GET".equalsIgnoreCase(request.getMethod())
                        && !hasRangeHeader(request) && web != null) {
                    WebResourceResponse cached = serveCachedAsset(url);
                    if (cached != null) return cached;
                }
            } catch (Exception ignored) {}
            return super.shouldInterceptRequest(view, request);
        }

        @Override
        public void onPageFinished(final WebView view, String url) {
            if (view == web && url != null) {
                lastUrl = url;
                injectCanvasFit(view);
                if (isGameHtml(url)) injectBridgeScripts(view);
                else if (isDmmFrameHtml(url) || isEroWrapper(url)) injectRelayScript(view);
                maybeCapturePendingLogin(url);
                maybeRestorePendingLocalStorage(url);
                view.postDelayed(new Runnable() {
                    @Override public void run() {
                        if (view == web) injectCanvasFit(view);
                    }
                }, 1200);
            }
        }

        @Override
        public void onReceivedError(WebView view, WebResourceRequest request, android.webkit.WebResourceError error) {
            if (request != null && request.isForMainFrame()) {
                appendLog("ERR", "页面加载错误：" + error.getDescription() + " " + request.getUrl());
            }
        }

        @Override
        public boolean onRenderProcessGone(WebView view, RenderProcessGoneDetail detail) {
            appendLog("ERR", "游戏渲染进程退出，正在重建 WebView 并重新加载…");
            if (scriptRunning && reconnectEnabled && isReconnectMode(lastStartMode) && lastStartConfigJson != null) {
                reconnectResumeArmed = true;
                scheduleReconnectTimeout();
                appendLog("WARN", "掉线重连：WebView 重建后将自动继续当前任务");
            }
            try {
                if (web != null) {
                    root.removeView(web);
                    web.destroy();
                }
            } catch (Exception ignored) {}
            web = createGameWebView();
            root.addView(web, 0, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            web.loadUrl(lastUrl != null && lastUrl.length() > 0 ? lastUrl : START_URL);
            return true;
        }
    }

    private class GameChrome extends WebChromeClient {
        @Override
        public boolean onCreateWindow(WebView view, boolean isDialog, boolean isUserGesture, android.os.Message resultMsg) {
            try {
                final WebView popup = new WebView(MainActivity.this);
                WebSettings ps = popup.getSettings();
                ps.setJavaScriptEnabled(true);
                ps.setDomStorageEnabled(true);
                ps.setJavaScriptCanOpenWindowsAutomatically(true);
                ps.setSupportMultipleWindows(true);
                ps.setUseWideViewPort(true);
                ps.setLoadWithOverviewMode(true);
                ps.setUserAgentString(DESKTOP_UA);
                ps.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
                CookieManager.getInstance().setAcceptThirdPartyCookies(popup, true);
                popup.setBackgroundColor(Color.WHITE);

                final FrameLayout overlay = new FrameLayout(MainActivity.this);
                overlay.setBackgroundColor(Color.WHITE);
                overlay.addView(popup, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                Button close = makeBtn("关闭登录窗", Color.parseColor("#475569"));
                close.setTextSize(12);
                close.setPadding(dp(14), 0, dp(14), 0);
                FrameLayout.LayoutParams clp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                        Gravity.END | Gravity.TOP);
                clp.setMargins(0, dp(36), dp(8), 0);
                overlay.addView(close, clp);
                close.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) { closeLoginPopup(); }
                });
                popup.setWebChromeClient(new WebChromeClient() {
                    @Override public void onCloseWindow(WebView window) { closeLoginPopup(); }
                });
                popup.setWebViewClient(new WebViewClient() {
                    @Override public void onPageFinished(WebView v, String url) {
                        if (url != null && isGameHtml(url)) {
                            MainActivity.this.runOnUiThread(new Runnable() {
                                @Override public void run() {
                                    if (web != null) web.loadUrl(url);
                                    closeLoginPopup();
                                }
                            });
                        }
                    }
                });
                loginPopup = popup;
                popupOverlay = overlay;
                root.addView(overlay, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                WebView.WebViewTransport transport = (WebView.WebViewTransport) resultMsg.obj;
                transport.setWebView(popup);
                resultMsg.sendToTarget();
                return true;
            } catch (Exception e) {
                appendLog("ERR", "创建登录弹窗失败：" + e.getMessage());
                return false;
            }
        }

        @Override
        public boolean onConsoleMessage(android.webkit.ConsoleMessage cm) {
            if (debuggable && cm != null) {
                String src = cm.sourceId() == null ? "" : cm.sourceId();
                Log.i("ValeforButlerJS", cm.message() + (src.isEmpty() ? "" : " @" + src + ":" + cm.lineNumber()));
            }
            // 脚本日志统一走 AndroidBridge.log，这里不再重复追加 [JS] 行
            return true;
        }
    }

    private void closeLoginPopup() {
        runOnUiThread(new Runnable() {
            @Override public void run() {
                try {
                    if (loginPopup != null) { loginPopup.destroy(); loginPopup = null; }
                    if (popupOverlay != null) { root.removeView(popupOverlay); popupOverlay = null; }
                } catch (Exception ignored) {}
            }
        });
    }

    private class Bridge {
        @JavascriptInterface
        public String getViewportMetrics() {
            try {
                float density = getResources().getDisplayMetrics().density;
                if (density <= 0) density = 1f;
                int pw = web != null && web.getWidth() > 0 ? web.getWidth()
                        : getResources().getDisplayMetrics().widthPixels;
                int ph = web != null && web.getHeight() > 0 ? web.getHeight()
                        : getResources().getDisplayMetrics().heightPixels;
                int w = (int) (pw / density);
                int h = (int) (ph / density);
                JSONObject o = new JSONObject();
                o.put("w", w);
                o.put("h", h);
                return o.toString();
            } catch (Exception e) {
                return "{\"w\":0,\"h\":0}";
            }
        }

        @JavascriptInterface
        public void log(String level, String msg) {
            String m = msg == null ? "" : msg;
            if (isNoiseLog(m)) return;
            appendLog(level == null ? "INFO" : level, m);
        }

        @JavascriptInterface
        public void status(String json) {
            runOnUiThread(new Runnable() {
                @Override public void run() {
                    try {
                        JSONObject o = new JSONObject(json);
                        String screen = o.optString("screen", "");
                        boolean running = o.optBoolean("running", false);
                        int rounds = o.optInt("rounds", 0);
                        int statsTotal = o.optInt("statsTotal", 0);
                        int statsMvp = o.optInt("statsMvp", 0);
                        int statsSemi = o.optInt("statsSemi", 0);
                        if (screenValueTv != null) {
                            screenValueTv.setText(screen == null || screen.isEmpty() || "-".equals(screen) ? "-" : screen);
                        }
                        if (roundValueTv != null) roundValueTv.setText(String.valueOf(rounds));
                        if (o.has("drinkEvent")) drinkEventCount = o.optInt("drinkEvent", 0);
                        if (o.has("drinkNormal")) drinkNormalCount = o.optInt("drinkNormal", 0);
                        updateDrinkStatsViews();
                        updateMvpStatsViews(statsTotal, statsMvp, statsSemi);
                        if (!running && reconnectResumeArmed) return;
                        updateRunControls(running);
                    } catch (Exception ignored) {}
                }
            });
        }

        @JavascriptInterface
        public boolean isReconnectEnabled() {
            return reconnectEnabled;
        }

        @JavascriptInterface
        public void onScriptReady() {
            runOnUiThread(new Runnable() {
                @Override public void run() {
                    if (!reconnectResumeArmed || lastStartMode == null || lastStartConfigJson == null) return;
                    reconnectResumeArmed = false;
                    cancelReconnectTimeout();
                    if (!reconnectEnabled || !isReconnectMode(lastStartMode)) {
                        appendLog("WARN", "掉线重连已关闭或当前模式不支持，本次不自动续跑");
                        updateRunControls(false);
                        return;
                    }
                    appendLog("OK", "掉线重连：页面已刷新，自动继续上次任务（"
                            + modeDisplayName(lastStartMode) + "）");
                    String resumeCfg = lastStartConfigJson;
                    try {
                        JSONObject o = new JSONObject(lastStartConfigJson);
                        o.put("_resumeAfterReconnect", true);
                        resumeCfg = o.toString();
                    } catch (Exception ignored) {}
                    sendCommand("start", lastStartMode, resumeCfg);
                    updateRunControls(true);
                }
            });
        }

        @JavascriptInterface
        public void reconnectReload(final String reason) {
            runOnUiThread(new Runnable() {
                @Override public void run() {
                    if (!reconnectEnabled) {
                        appendLog("WARN", "掉线重连已关闭，不执行自动刷新");
                        return;
                    }
                    if (!isReconnectMode(lastStartMode) || lastStartConfigJson == null) {
                        appendLog("WARN", "当前任务不在支持掉线重连的范围内，不执行自动重连");
                        return;
                    }
                    if (reconnectResumeArmed) return;
                    reconnectResumeArmed = true;
                    scheduleReconnectTimeout();
                    String why = reason == null ? "" : reason.trim();
                    appendLog("WARN", "掉线重连：" + (why.isEmpty() ? "检测到重度掉线" : why)
                            + " → 刷新页面，恢复后自动继续当前任务");
                    if (web != null) web.reload();
                    else {
                        reconnectResumeArmed = false;
                        cancelReconnectTimeout();
                        updateRunControls(false);
                    }
                }
            });
        }

        @JavascriptInterface
        public void onPreloadManifest(String infoJson, String scope) {
            cacheManifestPending = false;
            final String safeScope = "all".equals(scope) ? "all" : "raid";
            final String cn = "all".equals(safeScope) ? "全量静态资源" : "战斗/RAID 核心资源";
            try {
                JSONObject info = new JSONObject(infoJson == null ? "{}" : infoJson);
                if (!info.optBoolean("ok", false)) {
                    String err = info.optString("error", "未知错误");
                    appendLog("ERR", "读取资源清单失败：" + err);
                    finishCacheDialogRun(safeScope, false, "读取资源清单失败：" + err);
                    return;
                }
                JSONArray arr = info.optJSONArray("urls");
                List<String> urls = new ArrayList<>();
                HashSet<String> seen = new HashSet<>();
                if (arr != null) {
                    for (int i = 0; i < arr.length(); i++) {
                        String u = arr.optString(i, "");
                        if ((u.startsWith("http://") || u.startsWith("https://")) && seen.add(u)) urls.add(u);
                    }
                }
                if (urls.isEmpty()) {
                    appendLog("WARN", cn + "清单里没有可下载的资源");
                    finishCacheDialogRun(safeScope, false, cn + "清单里没有可下载的资源");
                    return;
                }
                if ("all".equals(safeScope)) cacheUrlsAll = urls;
                else cacheUrlsRaid = urls;
                appendLog("OK", "已读取" + cn + "清单：" + urls.size() + " 项，约 " + formatBytes(info.optLong("totalSizeBytes", 0)));
                int missing = countMissingCache(urls);
                if (missing == 0) {
                    markCacheDone(safeScope, true);
                    appendLog("OK", "当前资源已下载完毕（" + cn + "），无需继续下载");
                    runOnUiThread(new Runnable() {
                        @Override public void run() {
                            Toast.makeText(MainActivity.this, "当前资源已下载完毕", Toast.LENGTH_SHORT).show();
                        }
                    });
                    finishCacheDialogRun(safeScope, true, "当前资源已下载完毕");
                    return;
                }
                MainActivity.this.startAssetPreload(urls, safeScope);
            } catch (Exception e) {
                appendLog("ERR", "解析资源清单失败：" + e.getMessage());
                finishCacheDialogRun(safeScope, false, "解析资源清单失败：" + e.getMessage());
            }
        }

        @JavascriptInterface
        public void onCacheProbe(String infoJson, String scope) {
            try {
                final String safeScope = "all".equals(scope) ? "all" : "raid";
                if ("all".equals(safeScope)) {
                    cacheProbeAllRunning = false;
                    cacheProbeTimedOutAll = false;
                } else {
                    cacheProbeRaidRunning = false;
                    cacheProbeTimedOutRaid = false;
                }
                JSONObject info = new JSONObject(infoJson == null ? "{}" : infoJson);
                if (!info.optBoolean("ok", false)) {
                    String err = info.optString("error", "未知错误");
                    if (err == null || err.length() == 0) err = "未知错误";
                    String msg = "读取资源清单失败：" + err;
                    if ("all".equals(safeScope)) {
                        if (!msg.equals(cacheProbeErrAll)) appendLog("WARN", msg);
                        cacheProbeErrAll = msg;
                        cacheUrlsAll = null;
                    } else {
                        if (!msg.equals(cacheProbeErrRaid)) appendLog("WARN", msg);
                        cacheProbeErrRaid = msg;
                        cacheUrlsRaid = null;
                    }
                    runOnUiThread(new Runnable() {
                        @Override public void run() { updateCacheDialogState(); }
                    });
                    return;
                }
                JSONArray arr = info.optJSONArray("urls");
                JSONArray sizeArr = info.optJSONArray("urlSizes");
                List<String> urls = new ArrayList<>();
                List<Long> sizes = new ArrayList<>();
                HashSet<String> seen = new HashSet<>();
                if (arr != null) {
                    for (int i = 0; i < arr.length(); i++) {
                        String u = arr.optString(i, "");
                        if ((u.startsWith("http://") || u.startsWith("https://")) && seen.add(u)) {
                            urls.add(u);
                            sizes.add(sizeArr != null ? sizeArr.optLong(i, 0L) : 0L);
                        }
                    }
                }
                if (urls.isEmpty()) {
                    String msg = "资源清单里没有可下载的资源";
                    if ("all".equals(safeScope)) { cacheProbeErrAll = msg; cacheUrlsAll = null; }
                    else { cacheProbeErrRaid = msg; cacheUrlsRaid = null; }
                    runOnUiThread(new Runnable() {
                        @Override public void run() { updateCacheDialogState(); }
                    });
                    return;
                }
                if ("all".equals(safeScope)) {
                    cacheProbeErrAll = null;
                    cacheUrlsAll = urls;
                } else {
                    cacheProbeErrRaid = null;
                    cacheUrlsRaid = urls;
                }
                long[] missingStat = inspectMissingCache(urls, sizes);
                final int missing = (int) missingStat[0];
                final long missingBytes = missingStat[1];
                final boolean done = missing == 0;
                if ("all".equals(safeScope)) {
                    cacheMissingAll = missing;
                    cacheMissingBytesAll = missingBytes;
                    cacheProbeKnownAll = true;
                    cacheDoneAll = done;
                } else {
                    cacheMissingRaid = missing;
                    cacheMissingBytesRaid = missingBytes;
                    cacheProbeKnownRaid = true;
                    cacheDoneRaid = done;
                }
                getSharedPreferences("butler_prefs", MODE_PRIVATE).edit()
                        .putBoolean("cache_done_" + safeScope, done).apply();
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        updateCacheDialogState();
                        if (cacheDialog == null || !cacheDialog.isShowing()) updateCacheIdleUi(dirSize(assetCacheDir));
                    }
                });
            } catch (Exception ignored) {}
        }

        @JavascriptInterface
        public void startAssetPreload(String urlsJson, String scope) {
            try {
                JSONArray arr = new JSONArray(urlsJson == null ? "[]" : urlsJson);
                List<String> urls = new ArrayList<>();
                HashSet<String> seen = new HashSet<>();
                for (int i = 0; i < arr.length(); i++) {
                    String u = arr.optString(i, "");
                    if ((u.startsWith("http://") || u.startsWith("https://")) && seen.add(u)) {
                        urls.add(u);
                    }
                }
                if (urls.isEmpty()) {
                    appendLog("WARN", "资源清单为空，未找到可缓存的静态资源");
                    updateCacheIdleUi(dirSize(assetCacheDir));
                    return;
                }
                MainActivity.this.startAssetPreload(urls, scope == null || scope.isEmpty() ? "raid" : scope);
            } catch (Exception e) {
                appendLog("ERR", "解析资源清单失败：" + e.getMessage());
                updateCacheIdleUi(dirSize(assetCacheDir));
            }
        }

        @JavascriptInterface
        public String pollCommand() {
            synchronized (commandLock) {
                String c = pendingCommand;
                pendingCommand = null;
                return c;
            }
        }

        @JavascriptInterface
        public void onTeamInspectResult(final String payload) {
            runOnUiThread(new Runnable() {
                @Override public void run() {
                    if (!isTeamInspectPageVisible()) return;
                    if (!teamInspectLoading) return;
                    onTeamInspectRaw(teamInspectGen, payload);
                }
            });
        }

        @JavascriptInterface
        public void onWikiResult(final String payload) {
            runOnUiThread(new Runnable() {
                @Override public void run() {
                    if (!isWikiPageVisible()) return;
                    onWikiRaw(payload);
                }
            });
        }

        @JavascriptInterface
        public void reloadGame() {
            runOnUiThread(new Runnable() {
                @Override public void run() {
                    clearSavedTaskForReconnect();
                    appendLog("WARN", "桥接脚本请求刷新游戏页面");
                    if (web != null) web.reload();
                    updateRunControls(false);
                }
            });
        }
    }

    private boolean isReconnectMode(String mode) {
        return "support".equals(mode) || "selfhost".equals(mode)
                || "pool_selfhost".equals(mode) || "pool_support".equals(mode);
    }

    private String modeDisplayName(String mode) {
        if ("support".equals(mode)) return "团体战支援";
        if ("selfhost".equals(mode)) return "团体战自发";
        if ("pool_selfhost".equals(mode)) return "无限池自发";
        if ("pool_support".equals(mode)) return "无限池支援";
        if ("quest".equals(mode)) return "关卡连战";
        if ("reroll".equals(mode)) return "能力锻造";
        if ("auto_box".equals(mode)) return "自动抽 Box";
        if ("daily_auto".equals(mode)) return "自动日常";
        return String.valueOf(mode);
    }

    private void clearSavedTaskForReconnect() {
        reconnectResumeArmed = false;
        cancelReconnectTimeout();
        lastStartMode = null;
        lastStartConfigJson = null;
    }

    private void cancelReconnectTimeout() {
        if (reconnectTimeoutRunnable != null) {
            try { ui.removeCallbacks(reconnectTimeoutRunnable); } catch (Exception ignored) {}
            reconnectTimeoutRunnable = null;
        }
    }

    private void scheduleReconnectTimeout() {
        cancelReconnectTimeout();
        reconnectTimeoutRunnable = new Runnable() {
            @Override public void run() {
                reconnectTimeoutRunnable = null;
                if (!reconnectResumeArmed) return;
                reconnectResumeArmed = false;
                appendLog("ERR", "掉线重连超过 10 分钟仍未恢复到游戏页面，已停止自动续跑");
                updateRunControls(false);
            }
        };
        ui.postDelayed(reconnectTimeoutRunnable, 10L * 60L * 1000L);
    }

    private void sendCommand(String type, String mode, String configJson) {
        try {
            JSONObject o = new JSONObject();
            o.put("type", type);
            if (mode != null) o.put("mode", mode);
            if (configJson != null) o.put("config", new JSONObject(configJson));
            synchronized (commandLock) {
                pendingCommand = o.toString();
            }
            final String sent = pendingCommand;
            appendLog("INFO", "已发送指令：" + type + (mode != null ? ("/" + mode) : ""));
            ui.postDelayed(new Runnable() {
                @Override public void run() {
                    synchronized (commandLock) {
                        if (sent != null && sent.equals(pendingCommand)) {
                            appendLog("WARN", "脚本 1.5 秒未响应：当前页面可能尚未加载脚本，请进入游戏主页后点右上角刷新重试");
                        }
                    }
                }
            }, 1500);
        } catch (Exception e) {
            appendLog("ERR", "指令构造失败：" + e.getMessage());
        }
    }

    private GradientDrawable roundedBg(int color, float radiusDp, int strokeDp, int strokeColor) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setColor(color);
        g.setCornerRadius(dp((int) radiusDp));
        if (strokeDp > 0) g.setStroke(dp(strokeDp), strokeColor);
        return g;
    }

    private int scaleColor(int color, float factor) {
        int a = Color.alpha(color);
        int r = Math.min(255, (int) (Color.red(color) * factor));
        int g = Math.min(255, (int) (Color.green(color) * factor));
        int b = Math.min(255, (int) (Color.blue(color) * factor));
        return Color.argb(a, r, g, b);
    }

    private GradientDrawable gradientBg(int topColor, int bottomColor) {
        GradientDrawable g = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM, new int[]{topColor, bottomColor});
        g.setShape(GradientDrawable.RECTANGLE);
        g.setCornerRadius(dp(999));
        return g;
    }

    private GradientDrawable gradientRoundBg(int topColor, int bottomColor, float radiusDp) {
        GradientDrawable g = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM, new int[]{topColor, bottomColor});
        g.setShape(GradientDrawable.RECTANGLE);
        g.setCornerRadius(dp((int) radiusDp));
        return g;
    }

    private StateListDrawable gradientPillBg(int topColor, int bottomColor, int pressedColor) {
        StateListDrawable sd = new StateListDrawable();
        GradientDrawable pressed = gradientRoundBg(scaleColor(topColor, 0.86f), pressedColor, 18);
        GradientDrawable normal = gradientRoundBg(topColor, bottomColor, 18);
        sd.addState(new int[]{android.R.attr.state_pressed}, pressed);
        sd.addState(new int[]{-android.R.attr.state_enabled},
                roundedBg(nightMode ? Color.parseColor("#334155") : COLOR_GREY_ON, 18, 0, Color.TRANSPARENT));
        sd.addState(new int[]{}, normal);
        return sd;
    }

    private StateListDrawable pillBg(int color) {
        StateListDrawable sd = new StateListDrawable();
        sd.addState(new int[]{android.R.attr.state_pressed},
                roundedBg(scaleColor(color, 0.80f), 999, 0, Color.TRANSPARENT));
        sd.addState(new int[]{android.R.attr.state_focused},
                roundedBg(scaleColor(color, 0.92f), 999, 0, Color.TRANSPARENT));
        sd.addState(new int[]{}, roundedBg(color, 999, 0, Color.TRANSPARENT));
        return sd;
    }

    private StateListDrawable cacheCardBg() {
        StateListDrawable sd = new StateListDrawable();
        if (nightMode) {
            sd.addState(new int[]{android.R.attr.state_pressed},
                    roundedBg(Color.parseColor("#1E3A5F"), 16, 1, Color.parseColor("#3B82F6")));
            sd.addState(new int[]{}, roundedBg(Color.parseColor("#172554"), 16, 1, Color.parseColor("#24344D")));
        } else {
            sd.addState(new int[]{android.R.attr.state_pressed},
                    roundedBg(Color.parseColor("#EFF6FF"), 16, 1, Color.parseColor("#93C5FD")));
            sd.addState(new int[]{}, roundedBg(Color.WHITE, 16, 1, Color.parseColor("#DCE5F2")));
        }
        return sd;
    }

    private StateListDrawable ghostPillBg() {
        StateListDrawable sd = new StateListDrawable();
        if (nightMode) {
            sd.addState(new int[]{android.R.attr.state_pressed},
                    roundedBg(Color.parseColor("#334155"), 999, 1, Color.parseColor("#475569")));
            sd.addState(new int[]{-android.R.attr.state_enabled},
                    roundedBg(Color.parseColor("#1E293B"), 999, 1, Color.parseColor("#334155")));
            sd.addState(new int[]{}, roundedBg(Color.parseColor("#1E293B"), 999, 1, Color.parseColor("#334155")));
        } else {
            sd.addState(new int[]{android.R.attr.state_pressed},
                    roundedBg(Color.parseColor("#E2E8F0"), 999, 1, Color.parseColor("#CBD5E1")));
            sd.addState(new int[]{-android.R.attr.state_enabled},
                    roundedBg(Color.parseColor("#F1F5F9"), 999, 1, Color.parseColor("#E2E8F0")));
            sd.addState(new int[]{}, roundedBg(Color.WHITE, 999, 1, Color.parseColor("#CBD5E1")));
        }
        return sd;
    }

    private StateListDrawable cachePillBg() {
        StateListDrawable sd = new StateListDrawable();
        sd.addState(new int[]{android.R.attr.state_pressed},
                roundedBg(Color.parseColor("#EFF6FF"), 999, 1, Color.parseColor("#93C5FD")));
        sd.addState(new int[]{-android.R.attr.state_enabled},
                roundedBg(Color.parseColor("#F8FAFC"), 999, 1, Color.parseColor("#E2E8F0")));
        sd.addState(new int[]{}, roundedBg(Color.WHITE, 999, 1, Color.parseColor("#BFDBFE")));
        return sd;
    }

    private Button makeGhostBtn(String text) {
        Button b = makeBtn(text, Color.WHITE);
        b.setTextColor(Color.parseColor("#334155"));
        b.setBackground(ghostPillBg());
        return b;
    }

    private GradientDrawable ovalBg(int color) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(color);
        return g;
    }

    private int panelWidth() {
        return panel != null && panel.getWidth() > 0 ? panel.getWidth() : dp(348);
    }

    private void expandPanel() {
        if (panel == null || panel.getVisibility() == View.VISIBLE) return;
        if (btnShowPanel != null) btnShowPanel.setVisibility(View.GONE);
        if (outsideCatcher != null) {
            outsideCatcher.setVisibility(View.VISIBLE);
            outsideCatcher.setAlpha(0f);
            outsideCatcher.animate().alpha(1f).setDuration(160).start();
        }
        panel.setVisibility(View.VISIBLE);
        updateEdgeSwipeCatcher();
        scrollLogToBottom();
        panel.animate().cancel();
        panel.setTranslationX(-(panelWidth() + dp(8)));
        panel.animate().translationX(0f).setDuration(200)
                .setInterpolator(new DecelerateInterpolator()).start();
        if (isTeamInspectPageVisible()) {
            startTeamInspectAutoPoll();
            if (!teamInspectLoading) refreshTeamInspectSilently();
        }
    }

    private void stopFromFloatingIcon() {
        if (!scriptRunning) return;
        clearSavedTaskForReconnect();
        sendCommand("stop", null, null);
        appendLog("WARN", "已点击悬浮图标停止脚本");
        updateRunControls(false);
        Toast.makeText(this, "脚本已停止", Toast.LENGTH_SHORT).show();
    }

    private void updateFloatingIconEffect(boolean running) {
        if (btnShowPanel == null) return;
        if (iconPulseAnim != null) {
            try { iconPulseAnim.cancel(); } catch (Exception ignored) {}
            try { iconPulseAnim.removeAllUpdateListeners(); } catch (Exception ignored) {}
            iconPulseAnim = null;
        }
        btnShowPanel.setTranslationX(0f);
        btnShowPanel.setScaleX(1f);
        btnShowPanel.setScaleY(1f);
        btnShowPanel.setAlpha(1f);
        if (!running) {
            try { btnShowPanel.setForeground(null); } catch (Exception ignored) {}
            return;
        }
        final GradientDrawable glow = new GradientDrawable();
        glow.setShape(GradientDrawable.RECTANGLE);
        glow.setCornerRadius(dp(10));
        glow.setColor(Color.argb(34, 34, 197, 94));
        glow.setStroke(dp(1), Color.argb(190, 74, 222, 128));
        try { btnShowPanel.setForeground(glow); } catch (Exception ignored) {}
        final int shake = Math.max(1, dp(1));
        ValueAnimator anim = ValueAnimator.ofFloat(0f, 1f);
        anim.setDuration(760);
        anim.setRepeatCount(ValueAnimator.INFINITE);
        anim.setRepeatMode(ValueAnimator.REVERSE);
        anim.setInterpolator(new AccelerateDecelerateInterpolator());
        anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override public void onAnimationUpdate(ValueAnimator animation) {
                float f = (float) animation.getAnimatedValue();
                glow.setAlpha((int) (115 + 105 * f));
                btnShowPanel.setTranslationX((f - 0.5f) * 2f * shake);
                float sc = 1f + 0.025f * f;
                btnShowPanel.setScaleX(sc);
                btnShowPanel.setScaleY(sc);
            }
        });
        iconPulseAnim = anim;
        anim.start();
    }

    private void setViewTreeEnabled(View v, boolean enabled) {
        if (v == null) return;
        v.setEnabled(enabled);
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                setViewTreeEnabled(g.getChildAt(i), enabled);
            }
        }
    }

    private void updateConfigLocked(boolean locked) {
        if (configCard == null) return;
        setViewTreeEnabled(configCard, !locked);
        configCard.setAlpha(locked ? 0.62f : 1.0f);
        if (modeTabsWrap != null) {
            setViewTreeEnabled(modeTabsWrap, !locked);
            modeTabsWrap.setAlpha(locked ? 0.62f : 1.0f);
        }
        if (!locked) updatePeopleEditEnabled();
    }

    private void updateRunControls(boolean running) {
        scriptRunning = running;
        updateFloatingIconEffect(running);
        updateConfigLocked(running);
        if (btnStart == null || btnStop == null) return;
        btnStart.setEnabled(!running);
        btnStop.setEnabled(running);
        if (running) {
            int disabledTop = nightMode ? Color.parseColor("#334155") : COLOR_GREY_ON;
            int disabledBottom = nightMode ? Color.parseColor("#1E293B") : scaleColor(COLOR_GREY_ON, 0.90f);
            btnStart.setBackground(gradientPillBg(disabledTop, disabledBottom, disabledTop));
            btnStop.setBackground(gradientPillBg(Color.parseColor("#EF4444"), COLOR_STOP, Color.parseColor("#B91C1C")));
        } else {
            btnStart.setBackground(gradientPillBg(Color.parseColor("#22C55E"), COLOR_START, Color.parseColor("#15803D")));
            btnStop.setBackground(roundedBg(nightMode ? Color.parseColor("#1E293B") : COLOR_GREY_OFF,
                    999, 0, Color.TRANSPARENT));
        }
        btnStart.setTextColor(running
                ? (nightMode ? Color.parseColor("#94A3B8") : Color.WHITE)
                : Color.WHITE);
        btnStop.setTextColor(running ? Color.WHITE
                : (nightMode ? Color.parseColor("#94A3B8") : Color.parseColor("#94A3B8")));
        if (statusStateTv != null) {
            statusStateTv.setText(running ? "运行中" : "待机");
            statusStateTv.setTextColor(running
                    ? (nightMode ? Color.parseColor("#86EFAC") : Color.parseColor("#15803D"))
                    : tTextNormal());
        }
        if (statusDot != null) statusDot.setBackground(ovalBg(running ? COLOR_RUNNING : (nightMode ? Color.parseColor("#64748B") : COLOR_IDLE)));
        if (avatarView != null) {
            avatarView.setImageResource(running ? R.drawable.butler_avatar_active : R.drawable.butler_avatar);
        }
        updateHomeRunningBar();
    }

    private void updateHomeRunningBar() {
        if (homeRunningBar == null) return;
        boolean show = scriptRunning && homeBlock != null && modePage != null
                && homeBlock.getVisibility() == View.VISIBLE && modePage.getVisibility() != View.VISIBLE;
        homeRunningBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    private void reloadGamePage() {
        clearSavedTaskForReconnect();
        if (web != null) web.reload();
        appendLog("INFO", "刷新游戏页面");
        updateRunControls(false);
    }

    private void collapsePanel() {
        if (panel == null || panel.getVisibility() != View.VISIBLE || collapsing) return;
        collapsing = true;
        final float start = panel.getTranslationX();
        final float target = -(panelWidth() + dp(8));
        float span = Math.max(1f, Math.abs(target - start));
        long dur = (long) Math.max(130, Math.min(240, 220 * span / Math.max(1, panelWidth())));
        panel.animate().cancel();
        panel.animate().translationX(target).setDuration(dur)
                .setInterpolator(new DecelerateInterpolator())
                .withEndAction(new Runnable() {
                    @Override public void run() {
                        panel.setVisibility(View.GONE);
                        panel.setTranslationX(0f);
                        collapsing = false;
                        stopTeamInspectAutoPoll();
                        updateEdgeSwipeCatcher();
                        if (outsideCatcher != null) outsideCatcher.setVisibility(View.GONE);
                        if (btnShowPanel != null) {
                            btnShowPanel.setVisibility(View.VISIBLE);
                            btnShowPanel.setAlpha(0f);
                            btnShowPanel.animate().alpha(1f).setDuration(140).start();
                        }
                    }
                }).start();
    }

    private void snapBackPanel() {
        if (panel == null) return;
        panel.animate().cancel();
        panel.animate().translationX(0f).setDuration(140)
                .setInterpolator(new DecelerateInterpolator()).start();
    }

    private class SwipePanel extends LinearLayout {
        private float downX;
        private float downY;
        private boolean draggingLeft;

        SwipePanel(Context context) {
            super(context);
            setOrientation(LinearLayout.VERTICAL);
        }

        @Override
        public boolean onInterceptTouchEvent(MotionEvent ev) {
            switch (ev.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downX = ev.getRawX();
                    downY = ev.getRawY();
                    draggingLeft = false;
                    if (panel != null) panel.animate().cancel();
                    break;
                case MotionEvent.ACTION_MOVE:
                    float dx = ev.getRawX() - downX;
                    float dy = ev.getRawY() - downY;
                    if (dx < -dp(24) && Math.abs(dx) > Math.abs(dy) * 1.4f) {
                        draggingLeft = true;
                        return true;
                    }
                    break;
                case MotionEvent.ACTION_CANCEL:
                case MotionEvent.ACTION_UP:
                    draggingLeft = false;
                    break;
            }
            return false;
        }

        @Override
        public boolean onTouchEvent(MotionEvent ev) {
            switch (ev.getActionMasked()) {
                case MotionEvent.ACTION_MOVE:
                    float dx = ev.getRawX() - downX;
                    float dy = ev.getRawY() - downY;
                    if (!draggingLeft && dx < -dp(16) && Math.abs(dx) > Math.abs(dy) * 1.4f) {
                        draggingLeft = true;
                    }
                    if (draggingLeft) {
                        float tx = Math.max(-(panelWidth() + dp(8)), Math.min(0f, dx));
                        panel.setTranslationX(tx);
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (draggingLeft) {
                        float tx = panel.getTranslationX();
                        float upDx = ev.getRawX() - downX;
                        float upDy = ev.getRawY() - downY;
                        boolean fastEnough = Math.abs(upDx) > Math.abs(upDy) * 1.4f;
                        boolean shouldCollapse = fastEnough
                                && (tx < -panelWidth() * 0.22f || upDx < -dp(56));
                        draggingLeft = false;
                        if (shouldCollapse) collapsePanel();
                        else snapBackPanel();
                    }
                    return true;
            }
            return true;
        }
    }

    private Button makeBtn(String text, int bg) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(13);
        b.setTextColor(Color.WHITE);
        b.setAllCaps(false);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setGravity(Gravity.CENTER);
        b.setIncludeFontPadding(false);
        b.setBackgroundTintList(null);
        b.setBackground(pillBg(bg));
        b.setPadding(dp(16), 0, dp(16), 0);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setMinHeight(dp(36));
        b.setMinimumHeight(dp(36));
        b.setStateListAnimator(null);
        b.setElevation(0);
        return b;
    }

    private class SelectAdapter extends ArrayAdapter<String> {
        SelectAdapter(String[] items) {
            super(MainActivity.this, android.R.layout.simple_spinner_item, items);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            TextView tv;
            if (convertView instanceof TextView) {
                tv = (TextView) convertView;
            } else {
                tv = (TextView) LayoutInflater.from(MainActivity.this)
                        .inflate(android.R.layout.simple_spinner_item, parent, false);
            }
            tv.setText(getItem(position));
            tv.setTextColor(tTextPrimary());
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            tv.setTypeface(Typeface.DEFAULT_BOLD);
            tv.setGravity(Gravity.CENTER_VERTICAL);
            tv.setPadding(0, 0, 0, 0);
            tv.setSingleLine(true);
            tv.setEllipsize(android.text.TextUtils.TruncateAt.END);
            return tv;
        }

        @Override
        public View getDropDownView(int position, View convertView, ViewGroup parent) {
            TextView tv;
            if (convertView instanceof TextView) {
                tv = (TextView) convertView;
            } else {
                tv = (TextView) LayoutInflater.from(MainActivity.this)
                        .inflate(android.R.layout.simple_spinner_dropdown_item, parent, false);
            }
            tv.setText(getItem(position));
            tv.setTextColor(tTextPrimary());
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            tv.setBackgroundColor(tInputBg());
            tv.setPadding(dp(14), dp(10), dp(14), dp(10));
            tv.setSingleLine(true);
            tv.setEllipsize(android.text.TextUtils.TruncateAt.END);
            return tv;
        }
    }

    private View makeSelectBox(final Spinner sp, String[] items, int selection) {
        sp.setAdapter(new SelectAdapter(items));
        sp.setSelection(selection);
        sp.setBackgroundColor(Color.TRANSPARENT);
        sp.setPadding(dp(14), 0, dp(32), 0);
        final FrameLayout box = new FrameLayout(this);
        final TextView[] arrowHolder = new TextView[1];
        addThemeApplier(new Runnable() {
            @Override public void run() {
                sp.setPopupBackgroundDrawable(roundedBg(tInputBg(), 14, 1, tSurfaceStroke()));
                box.setBackground(roundedBg(tInputBg(), 14, 1, tInputStroke()));
                if (arrowHolder[0] != null) arrowHolder[0].setTextColor(tTextSub());
                if (sp.getAdapter() instanceof ArrayAdapter) {
                    ((ArrayAdapter) sp.getAdapter()).notifyDataSetChanged();
                }
                for (int i = 0; i < sp.getChildCount(); i++) {
                    View c = sp.getChildAt(i);
                    if (c instanceof TextView) ((TextView) c).setTextColor(tTextPrimary());
                }
                sp.invalidate();
            }
        });
        box.addView(sp, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(44)));
        TextView arrow = makeTv("▾", 14, tTextSub());
        arrowHolder[0] = arrow;
        arrow.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams alp = new FrameLayout.LayoutParams(dp(32),
                ViewGroup.LayoutParams.MATCH_PARENT, Gravity.END);
        box.addView(arrow, alp);
        box.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { sp.performClick(); }
        });
        // 延后到 arrowHolder 赋值后再跑一次，确保首次建好时也是当前主题
        addThemeApplier(new Runnable() {
            @Override public void run() {
                if (arrowHolder[0] != null) arrowHolder[0].setTextColor(tTextSub());
            }
        });
        return box;
    }

    private LinearLayout makeLabeledSelect(String label, Spinner sp, String[] items, int selection) {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        TextView lab = makeTv(label, 9, C_SUBTEXT);
        lab.setPadding(dp(2), 0, 0, dp(3));
        col.addView(lab);
        col.addView(makeSelectBox(sp, items, selection), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(44)));
        return col;
    }

    private StateListDrawable chipBg(boolean on) {
        int bg = on ? tAccent() : tChipOffBg();
        int border = on ? tAccent() : tChipOffStroke();
        int pressed = on ? (nightMode ? Color.parseColor("#2563EB") : C_PRIMARY_DARK)
                : (nightMode ? Color.parseColor("#334155") : Color.parseColor("#EFF6FF"));
        StateListDrawable sd = new StateListDrawable();
        sd.addState(new int[]{android.R.attr.state_pressed}, roundedBg(pressed, 11, 1, pressed));
        sd.addState(new int[]{}, roundedBg(bg, 11, 1, border));
        return sd;
    }

    private Button makeChipBtn(String text, int textSize) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(textSize);
        b.setAllCaps(false);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setGravity(Gravity.CENTER);
        b.setIncludeFontPadding(false);
        b.setPadding(dp(3), 0, dp(3), 0);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setStateListAnimator(null);
        b.setBackgroundTintList(null);
        return b;
    }

    private void styleChip(Button b, boolean on) {
        if (b == null) return;
        b.setBackground(chipBg(on));
        b.setTextColor(on ? Color.WHITE : tChipOffText());
    }

    private static class CacheOptionViews {
        LinearLayout card;
        View dot;
        TextView title;
        TextView desc;
        TextView check;
    }

    private TextView makeTv(String text, int size, int color) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(size);
        tv.setTextColor(color);
        return tv;
    }

    private void updateDrinkStatsViews() {
        if (drinkStatTv != null) {
            drinkStatTv.setText("活动 " + drinkEventCount + " · 普通 " + drinkNormalCount);
        }
    }

    private void resetRoundStats() {
        if (roundValueTv != null) roundValueTv.setText("0");
        updateMvpStatsViews(0, 0, 0);
        sendSilentCommand("resetStats", null);
    }

    private void resetDrinkStats() {
        drinkEventCount = 0;
        drinkNormalCount = 0;
        updateDrinkStatsViews();
        sendSilentCommand("resetDrinkStats", null);
    }

    private LinearLayout makeStatCard(String label, View valueView) {
        return makeStatCard(label, valueView, null, null);
    }

    private LinearLayout makeStatCard(String label, View valueView, String actionText, final Runnable action) {
        final LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        addThemeApplier(new Runnable() {
            @Override public void run() {
                GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                        nightMode
                                ? new int[]{Color.parseColor("#111C33"), Color.parseColor("#16243F")}
                                : new int[]{Color.WHITE, Color.parseColor("#F1F6FF")});
                bg.setShape(GradientDrawable.RECTANGLE);
                bg.setCornerRadius(dp(16));
                bg.setStroke(dp(1), nightMode ? Color.parseColor("#24344D") : Color.parseColor("#DBE6F5"));
                card.setBackground(bg);
            }
        });
        card.setPadding(dp(12), dp(10), dp(12), dp(11));
        card.setMinimumHeight(dp(66));
        card.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        TextView lab = makeTv(label, 10, C_SUBTEXT);
        lab.setSingleLine(true);
        head.addView(lab, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (actionText != null && action != null) {
            final TextView act = makeTv(actionText, 9, tAccent());
            act.setTypeface(Typeface.DEFAULT_BOLD);
            act.setPadding(dp(6), dp(2), dp(1), dp(2));
            act.setClickable(true);
            act.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { action.run(); }
            });
            head.addView(act, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        card.addView(head, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams vp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        vp.setMargins(0, dp(5), 0, 0);
        card.addView(valueView, vp);
        return card;
    }

    private String fmtMvpRate(int count, int total) {
        if (total <= 0) return "0%";
        String s = String.format(Locale.US, "%.1f", 100.0 * count / total);
        if (s.endsWith(".0")) s = s.substring(0, s.length() - 2);
        return s + "%";
    }

    private void updateMvpStatsViews(int total, int mvp, int semi) {
        if (mvpTotalTv != null) mvpTotalTv.setText(String.valueOf(total));
        if (mvpCountTv != null) mvpCountTv.setText(mvp + "（" + fmtMvpRate(mvp, total) + "）");
        if (semiMvpCountTv != null) semiMvpCountTv.setText(semi + "（" + fmtMvpRate(semi, total) + "）");
    }

    private LinearLayout makeMvpStatsCard() {
        final LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        addThemeApplier(new Runnable() {
            @Override public void run() {
                GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                        nightMode
                                ? new int[]{Color.parseColor("#111C33"), Color.parseColor("#16243F")}
                                : new int[]{Color.WHITE, Color.parseColor("#F1F6FF")});
                bg.setShape(GradientDrawable.RECTANGLE);
                bg.setCornerRadius(dp(16));
                bg.setStroke(dp(1), nightMode ? Color.parseColor("#24344D") : Color.parseColor("#DBE6F5"));
                card.setBackground(bg);
            }
        });
        card.setPadding(dp(12), dp(10), dp(12), dp(12));
        card.setMinimumHeight(dp(88));
        card.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout mvpHead = new LinearLayout(this);
        mvpHead.setOrientation(LinearLayout.HORIZONTAL);
        mvpHead.setGravity(Gravity.CENTER_VERTICAL);
        TextView lab = makeTv("本轮统计", 10, C_SUBTEXT);
        lab.setTypeface(Typeface.DEFAULT_BOLD);
        mvpHead.addView(lab, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final TextView mvpReset = makeTv("重置", 9, tAccent());
        mvpReset.setTypeface(Typeface.DEFAULT_BOLD);
        mvpReset.setPadding(dp(6), dp(2), dp(1), dp(2));
        mvpReset.setClickable(true);
        mvpReset.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { resetRoundStats(); }
        });
        mvpHead.addView(mvpReset, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        card.addView(mvpHead, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        mvpTotalTv = makeTv("0", 14, C_TEXT);
        mvpCountTv = makeTv("0（0%）", 14, C_TEXT);
        semiMvpCountTv = makeTv("0（0%）", 14, C_TEXT);
        TextView[] vals = {mvpTotalTv, mvpCountTv, semiMvpCountTv};
        String[] labels = {"总轮次", "MVP", "准 MVP"};
        for (int i = 0; i < 3; i++) {
            LinearLayout col = new LinearLayout(this);
            col.setOrientation(LinearLayout.VERTICAL);
            TextView l = makeTv(labels[i], 9, C_SUBTEXT);
            col.addView(l);
            TextView v = vals[i];
            v.setTypeface(Typeface.DEFAULT_BOLD);
            v.setSingleLine(true);
            LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            vlp.setMargins(0, dp(4), 0, 0);
            col.addView(v, vlp);
            row.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.setMargins(0, dp(8), 0, 0);
        card.addView(row, rlp);
        return card;
    }

    private void refreshModeVisibility() {
        int p = currentModePos;
        boolean teamMode = (p == 0 || p == 1 || p == 4 || p == 5);
        boolean poolMode = (p == 4 || p == 5 || p == 6);
        if (cardScreen != null) cardScreen.setVisibility(View.VISIBLE);
        if (cardRound != null) cardRound.setVisibility((teamMode || p == 6) ? View.VISIBLE : View.GONE);
        if (cardDrink != null) cardDrink.setVisibility(teamMode ? View.VISIBLE : View.GONE);
        if (mvpCard != null) mvpCard.setVisibility(teamMode ? View.VISIBLE : View.GONE);
        if (supportBox != null) supportBox.setVisibility(p == 0 ? View.VISIBLE : View.GONE);
        if (selfhostBox != null) selfhostBox.setVisibility(p == 1 ? View.VISIBLE : View.GONE);
        if (questBox != null) questBox.setVisibility(p == 2 ? View.VISIBLE : View.GONE);
        if (rerollBox != null) rerollBox.setVisibility(p == 3 ? View.VISIBLE : View.GONE);
        if (poolSelfhostBox != null) poolSelfhostBox.setVisibility(p == 4 ? View.VISIBLE : View.GONE);
        if (poolSupportBox != null) poolSupportBox.setVisibility(p == 5 ? View.VISIBLE : View.GONE);
        if (poolAutoBoxBox != null) poolAutoBoxBox.setVisibility(p == 6 ? View.VISIBLE : View.GONE);
        if (dailyBox != null) dailyBox.setVisibility(p == 7 ? View.VISIBLE : View.GONE);
        if (raidTabsRow != null) raidTabsRow.setVisibility((p == 0 || p == 1) ? View.VISIBLE : View.GONE);
        if (poolTabsRow != null) poolTabsRow.setVisibility(poolMode ? View.VISIBLE : View.GONE);
        if (reconnectRow != null) reconnectRow.setVisibility((p == 0 || p == 1) ? View.VISIBLE : View.GONE);
        if (modeTabsWrap != null) modeTabsWrap.setVisibility((p == 0 || p == 1 || poolMode) ? View.VISIBLE : View.GONE);
        styleModeTabs();
    }

    private String modeTitleFor(int pos) {
        if (pos == 0 || pos == 1) return "团体战/共斗";
        if (pos == 4 || pos == 5 || pos == 6) return "无限池/降临战";
        if (pos == 7) return "自动日常";
        if (pos == 2) return "关卡连战";
        if (pos == 3) return "能力锻造";
        return FUNCTION_TILE_LABELS[0];
    }

    private int homeTileIdForMode(int pos) {
        if (pos == 0 || pos == 1) return 0;
        if (pos == 2) return 1;
        if (pos == 3) return 2;
        if (pos == 4 || pos == 5 || pos == 6) return 3;
        if (pos == 7) return 7;
        return -1;
    }

    private void sizeDrawable(android.graphics.drawable.Drawable d, int dpSize) {
        if (d == null) return;
        int px = dp(dpSize);
        d.setBounds(0, 0, px, px);
    }

    private void applyTabIcon(Button b, int nightRes, int dayRes) {
        if (b == null) return;
        android.graphics.drawable.Drawable d = getResources().getDrawable(nightMode ? nightRes : dayRes);
        sizeDrawable(d, 18);
        b.setCompoundDrawables(d, null, null, null);
        b.setCompoundDrawablePadding(dp(6));
    }

    private void styleModeTabs() {
        int p = currentModePos;
        if (raidTabSupport != null) {
            boolean sel = p == 0;
            raidTabSupport.setBackground(roundedBg(
                    nightMode ? Color.parseColor(sel ? "#2A2417" : "#162238") : Color.parseColor(sel ? "#FFF6E5" : "#F8FAFC"),
                    12, sel ? 2 : 1, Color.parseColor(sel ? "#D9AB5C"
                            : (nightMode ? "#33455F" : "#DCE5F2"))));
            raidTabSupport.setTextColor(sel
                    ? (nightMode ? Color.parseColor("#F4D08A") : Color.parseColor("#8A5A12"))
                    : (nightMode ? Color.parseColor("#CBD5E1") : Color.parseColor("#475569")));
            applyTabIcon(raidTabSupport, R.drawable.ic_valefor_support, R.drawable.ic_valefor_support_day);
        }
        if (raidTabSelfhost != null) {
            boolean sel = p == 1;
            raidTabSelfhost.setBackground(roundedBg(
                    nightMode ? Color.parseColor(sel ? "#2A2417" : "#162238") : Color.parseColor(sel ? "#FFF6E5" : "#F8FAFC"),
                    12, sel ? 2 : 1, Color.parseColor(sel ? "#D9AB5C"
                            : (nightMode ? "#33455F" : "#DCE5F2"))));
            raidTabSelfhost.setTextColor(sel
                    ? (nightMode ? Color.parseColor("#F4D08A") : Color.parseColor("#8A5A12"))
                    : (nightMode ? Color.parseColor("#CBD5E1") : Color.parseColor("#475569")));
            applyTabIcon(raidTabSelfhost, R.drawable.ic_valefor_selfhost, R.drawable.ic_valefor_selfhost_day);
        }
        if (poolTabSelfhost != null) {
            boolean sel = p == 4;
            poolTabSelfhost.setBackground(roundedBg(
                    nightMode ? Color.parseColor(sel ? "#2A2417" : "#162238") : Color.parseColor(sel ? "#FFF6E5" : "#F8FAFC"),
                    12, sel ? 2 : 1, Color.parseColor(sel ? "#D9AB5C"
                            : (nightMode ? "#33455F" : "#DCE5F2"))));
            poolTabSelfhost.setTextColor(sel
                    ? (nightMode ? Color.parseColor("#F4D08A") : Color.parseColor("#8A5A12"))
                    : (nightMode ? Color.parseColor("#CBD5E1") : Color.parseColor("#475569")));
            applyTabIcon(poolTabSelfhost, R.drawable.ic_valefor_pool_selfhost, R.drawable.ic_valefor_pool_selfhost_day);
        }
        if (poolTabSupport != null) {
            boolean sel = p == 5;
            poolTabSupport.setBackground(roundedBg(
                    nightMode ? Color.parseColor(sel ? "#2A2417" : "#162238") : Color.parseColor(sel ? "#FFF6E5" : "#F8FAFC"),
                    12, sel ? 2 : 1, Color.parseColor(sel ? "#D9AB5C"
                            : (nightMode ? "#33455F" : "#DCE5F2"))));
            poolTabSupport.setTextColor(sel
                    ? (nightMode ? Color.parseColor("#F4D08A") : Color.parseColor("#8A5A12"))
                    : (nightMode ? Color.parseColor("#CBD5E1") : Color.parseColor("#475569")));
            applyTabIcon(poolTabSupport, R.drawable.ic_valefor_pool_support, R.drawable.ic_valefor_pool_support_day);
        }
        if (poolTabBox != null) {
            boolean sel = p == 6;
            poolTabBox.setBackground(roundedBg(
                    nightMode ? Color.parseColor(sel ? "#2A2417" : "#162238") : Color.parseColor(sel ? "#FFF6E5" : "#F8FAFC"),
                    12, sel ? 2 : 1, Color.parseColor(sel ? "#D9AB5C"
                            : (nightMode ? "#33455F" : "#DCE5F2"))));
            poolTabBox.setTextColor(sel
                    ? (nightMode ? Color.parseColor("#F4D08A") : Color.parseColor("#8A5A12"))
                    : (nightMode ? Color.parseColor("#CBD5E1") : Color.parseColor("#475569")));
            applyTabIcon(poolTabBox, R.drawable.ic_valefor_box, R.drawable.ic_valefor_box_day);
        }
    }

    private String serverDisplayName(String server) {
        if (SERVER_INTL.equals(server)) return "台服（EROLABS）";
        if (SERVER_JP_ALL.equals(server)) return "日服 全年龄（DMM）";
        return "日服 R18（DMM / FANZA）";
    }

    private String serverShortName(String server) {
        if (SERVER_INTL.equals(server)) return "台服";
        if (SERVER_JP_ALL.equals(server)) return "日服全年龄";
        return "日服";
    }

    private String serverUrl(String server) {
        if (SERVER_INTL.equals(server)) return START_URL_INTL;
        if (SERVER_JP_ALL.equals(server)) return START_URL_JP_ALL;
        return START_URL;
    }

    private void updateServerTag() {
        if (serverTag == null) return;
        serverTag.setText(serverShortName(currentServer) + " • 点击更换服务器");
    }

    private void showSettingsDialog() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(roundedBg(tPanelBg(), 22, 0, Color.TRANSPARENT));
        box.setPadding(dp(20), dp(20), dp(20), dp(14));

        TextView title = makeTv("设置", 17, tTextPrimary());
        title.setTypeface(Typeface.DEFAULT_BOLD);
        box.addView(title);

        TextView sec1 = makeTv("操作", 10, tTextSub());
        sec1.setTypeface(Typeface.DEFAULT_BOLD);
        sec1.setPadding(dp(2), dp(14), 0, dp(6));
        box.addView(sec1);

        LinearLayout swipeRow = new LinearLayout(this);
        swipeRow.setOrientation(LinearLayout.HORIZONTAL);
        swipeRow.setGravity(Gravity.CENTER_VERTICAL);
        swipeRow.setBackground(roundedBg(tSurface(), 16, 1, tSurfaceStroke()));
        swipeRow.setPadding(dp(14), dp(12), dp(10), dp(12));

        LinearLayout swipeCol = new LinearLayout(this);
        swipeCol.setOrientation(LinearLayout.VERTICAL);
        TextView swipeTitle = makeTv("游戏界面右滑展开脚本", 12, tTextPrimary());
        swipeTitle.setTypeface(Typeface.DEFAULT_BOLD);
        swipeCol.addView(swipeTitle);
        TextView swipeDesc = makeTv("开启后，在游戏界面任意位置向右滑动即可展开脚本面板。默认关闭。", 10, tTextSub());
        swipeDesc.setLineSpacing(0, 1.22f);
        swipeDesc.setPadding(0, dp(3), 0, 0);
        swipeCol.addView(swipeDesc);
        swipeRow.addView(swipeCol, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        android.widget.Switch sw = new android.widget.Switch(this);
        sw.setChecked(swipeOpenEnabled);
        sw.setBackgroundColor(Color.TRANSPARENT);
        sw.setPadding(0, 0, 0, 0);
        sw.setTrackTintList(new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{tAccent(), nightMode ? Color.parseColor("#64748B") : Color.parseColor("#94A3B8")}));
        sw.setThumbTintList(new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{Color.WHITE, Color.WHITE}));
        sw.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(android.widget.CompoundButton buttonView, boolean isChecked) {
                playSwitchSound();
                swipeOpenEnabled = isChecked;
                getSharedPreferences("butler_prefs", MODE_PRIVATE).edit()
                        .putBoolean("swipe_open_enabled", isChecked).apply();
                updateEdgeSwipeCatcher();
            }
        });
        LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        swLp.setMargins(dp(8), 0, 0, 0);
        swipeRow.addView(sw, swLp);
        LinearLayout.LayoutParams srlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        srlp.setMargins(0, dp(2), 0, 0);
        box.addView(swipeRow, srlp);

        LinearLayout quickRow = new LinearLayout(this);
        quickRow.setOrientation(LinearLayout.HORIZONTAL);
        quickRow.setGravity(Gravity.CENTER_VERTICAL);
        quickRow.setBackground(roundedBg(tSurface(), 16, 1, tSurfaceStroke()));
        quickRow.setPadding(dp(14), dp(12), dp(10), dp(12));

        LinearLayout quickCol = new LinearLayout(this);
        quickCol.setOrientation(LinearLayout.VERTICAL);
        TextView quickTitle = makeTv("脚本启动时点击图标即可停止", 12, tTextPrimary());
        quickTitle.setTypeface(Typeface.DEFAULT_BOLD);
        quickCol.addView(quickTitle);
        TextView quickDesc = makeTv("开启后，脚本运行期间点击左上角悬浮图标会直接停止脚本，不再展开面板。默认关闭。", 10, tTextSub());
        quickDesc.setLineSpacing(0, 1.22f);
        quickDesc.setPadding(0, dp(3), 0, 0);
        quickCol.addView(quickDesc);
        quickRow.addView(quickCol, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        android.widget.Switch quickSw = new android.widget.Switch(this);
        quickSw.setChecked(quickStopEnabled);
        quickSw.setBackgroundColor(Color.TRANSPARENT);
        quickSw.setPadding(0, 0, 0, 0);
        quickSw.setTrackTintList(new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{tAccent(), nightMode ? Color.parseColor("#64748B") : Color.parseColor("#94A3B8")}));
        quickSw.setThumbTintList(new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{Color.WHITE, Color.WHITE}));
        quickSw.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(android.widget.CompoundButton buttonView, boolean isChecked) {
                playSwitchSound();
                quickStopEnabled = isChecked;
                getSharedPreferences("butler_prefs", MODE_PRIVATE).edit()
                        .putBoolean("quick_stop_enabled", isChecked).apply();
            }
        });
        quickRow.addView(quickSw, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams qrlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        qrlp.setMargins(0, dp(9), 0, 0);
        box.addView(quickRow, qrlp);

        TextView sec2 = makeTv("缓存", 10, tTextSub());
        sec2.setTypeface(Typeface.DEFAULT_BOLD);
        sec2.setPadding(dp(2), dp(14), 0, dp(6));
        box.addView(sec2);

        if (cacheCard != null) {
            if (cacheCard.getParent() instanceof ViewGroup) {
                ((ViewGroup) cacheCard.getParent()).removeView(cacheCard);
            }
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            box.addView(cacheCard, clp);
            applyCacheTheme();
            cacheExecutor.execute(new Runnable() {
                @Override public void run() { refreshCacheSizeAsync(); }
            });
        }

        TextView sec3 = makeTv("版本", 10, tTextSub());
        sec3.setTypeface(Typeface.DEFAULT_BOLD);
        sec3.setPadding(dp(2), dp(14), 0, dp(6));
        box.addView(sec3);

        LinearLayout updateRow = new LinearLayout(this);
        updateRow.setOrientation(LinearLayout.HORIZONTAL);
        updateRow.setGravity(Gravity.CENTER_VERTICAL);
        updateRow.setBackground(roundedBg(tSurface(), 16, 1, tSurfaceStroke()));
        updateRow.setPadding(dp(14), dp(12), dp(10), dp(12));

        LinearLayout updateCol = new LinearLayout(this);
        updateCol.setOrientation(LinearLayout.VERTICAL);
        TextView updateTitle = makeTv("检测版本更新", 12, tTextPrimary());
        updateTitle.setTypeface(Typeface.DEFAULT_BOLD);
        updateCol.addView(updateTitle);
        TextView updateDesc = makeTv("当前版本 v" + getCurrentAppVersionName()
                + "。从 GitHub 最新发行版检测并下载新版本。", 10, tTextSub());
        updateDesc.setLineSpacing(0, 1.22f);
        updateDesc.setPadding(0, dp(3), 0, 0);
        updateCol.addView(updateDesc);
        updateRow.addView(updateCol, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final Button checkUpdateBtn = makeSmallInspectBtn("检测更新", true);
        checkUpdateBtn.setTextSize(11);
        checkUpdateBtn.setMinHeight(dp(36));
        checkUpdateBtn.setMinimumHeight(dp(36));
        checkUpdateBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { checkAppUpdate(checkUpdateBtn); }
        });
        LinearLayout.LayoutParams culp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(36));
        culp.setMargins(dp(8), 0, 0, 0);
        updateRow.addView(checkUpdateBtn, culp);
        box.addView(updateRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout hotRow = new LinearLayout(this);
        hotRow.setOrientation(LinearLayout.VERTICAL);
        hotRow.setBackground(roundedBg(tSurface(), 16, 1, tSurfaceStroke()));
        hotRow.setPadding(dp(14), dp(12), dp(14), dp(12));
        TextView hotTitle = makeTv("脚本热更新", 12, tTextPrimary());
        hotTitle.setTypeface(Typeface.DEFAULT_BOLD);
        hotRow.addView(hotTitle);
        final TextView hotDesc = makeTv(hotUpdateStatusText(), 10, tTextSub());
        hotDesc.setLineSpacing(0, 1.22f);
        hotDesc.setPadding(0, dp(3), 0, dp(8));
        hotRow.addView(hotDesc);
        LinearLayout hotBtnRow = new LinearLayout(this);
        hotBtnRow.setOrientation(LinearLayout.HORIZONTAL);
        final Button hotUpdateBtn = makeSmallInspectBtn("检查热更新", true);
        hotUpdateBtn.setTextSize(11);
        hotUpdateBtn.setMinHeight(dp(36));
        hotUpdateBtn.setMinimumHeight(dp(36));
        hotUpdateBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { checkAndRunHotUpdate(hotUpdateBtn, hotDesc); }
        });
        LinearLayout.LayoutParams hublp = new LinearLayout.LayoutParams(0, dp(36), 1f);
        hotBtnRow.addView(hotUpdateBtn, hublp);
        final Button hotRollbackBtn = makeSmallInspectBtn("回滚脚本", false);
        hotRollbackBtn.setTextSize(11);
        hotRollbackBtn.setMinHeight(dp(36));
        hotRollbackBtn.setMinimumHeight(dp(36));
        hotRollbackBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { rollbackHotUpdate(hotDesc); }
        });
        LinearLayout.LayoutParams hrblp = new LinearLayout.LayoutParams(0, dp(36), 1f);
        hrblp.setMargins(dp(8), 0, 0, 0);
        hotBtnRow.addView(hotRollbackBtn, hrblp);
        hotRow.addView(hotBtnRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams hotLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hotLp.setMargins(0, dp(8), 0, 0);
        box.addView(hotRow, hotLp);

        TextView close = makeTv("关闭", 13, tTextSub());
        close.setGravity(Gravity.CENTER);
        close.setTypeface(Typeface.DEFAULT_BOLD);
        close.setPadding(0, dp(13), 0, dp(4));
        box.addView(close, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        ScrollView settingsScroll = new ScrollView(this);
        settingsScroll.setVerticalScrollBarEnabled(true);
        settingsScroll.addView(box, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        final AlertDialog dialog = new AlertDialog.Builder(this).setView(settingsScroll).create();
        close.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dialog.dismiss(); }
        });
        dialog.show();
        Window win = dialog.getWindow();
        if (win != null) {
            int screenH = getResources().getDisplayMetrics().heightPixels;
            win.setBackgroundDrawable(roundedBg(tPanelBg(), 22, 0, Color.TRANSPARENT));
            win.setLayout((int) (getResources().getDisplayMetrics().widthPixels * 0.86f),
                    (int) (screenH * 0.82f));
        }
    }

    private String getCurrentAppVersionName() {
        try {
            String v = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
            return v == null || v.trim().isEmpty() ? "0.0.0" : v.trim();
        } catch (Exception e) {
            return "0.0.0";
        }
    }

    private String normalizeVersionName(String value) {
        if (value == null) return "0";
        String s = value.trim();
        if (s.startsWith("v") || s.startsWith("V")) s = s.substring(1);
        int cut = s.indexOf('-');
        if (cut > 0) s = s.substring(0, cut);
        return s.isEmpty() ? "0" : s;
    }

    private int compareVersionNames(String a, String b) {
        String[] pa = normalizeVersionName(a).split("[^0-9]+");
        String[] pb = normalizeVersionName(b).split("[^0-9]+");
        int len = Math.max(pa.length, pb.length);
        for (int i = 0; i < len; i++) {
            int va = 0;
            int vb = 0;
            if (i < pa.length) {
                try { va = Integer.parseInt(pa[i]); } catch (Exception ignored) {}
            }
            if (i < pb.length) {
                try { vb = Integer.parseInt(pb[i]); } catch (Exception ignored) {}
            }
            if (va != vb) return va > vb ? 1 : -1;
        }
        return 0;
    }

    private JSONObject parseLatestReleaseBody(String body) {
        if (body == null || body.trim().isEmpty()) return null;
        try {
            String s = body.trim();
            if (s.startsWith("[")) {
                JSONArray arr = new JSONArray(s);
                return arr.length() > 0 ? arr.optJSONObject(0) : null;
            }
            return new JSONObject(s);
        } catch (Exception e) {
            return null;
        }
    }

    private void checkAppUpdate(final Button btn) {
        if (btn == null || !btn.isEnabled()) return;
        btn.setEnabled(false);
        btn.setText("检测中…");
        final String currentVersion = getCurrentAppVersionName();
        if (cacheExecutor == null) {
            btn.setEnabled(true);
            btn.setText("检测更新");
            Toast.makeText(this, "当前无法检测更新，请稍后再试", Toast.LENGTH_SHORT).show();
            return;
        }
        cacheExecutor.execute(new Runnable() {
            @Override public void run() {
                JSONObject rel = null;
                try {
                    String body = wikiHttpGet(APP_RELEASE_API);
                    rel = parseLatestReleaseBody(body);
                    if (rel == null) {
                        body = wikiHttpGet(APP_RELEASE_API_FALLBACK);
                        rel = parseLatestReleaseBody(body);
                    }
                } catch (Exception ignored) {}
                final JSONObject found = rel;
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        btn.setEnabled(true);
                        btn.setText("检测更新");
                        if (found == null) {
                            Toast.makeText(MainActivity.this,
                                    "检测更新失败：请检查网络后重试", Toast.LENGTH_LONG).show();
                            return;
                        }
                        String tag = found.optString("tag_name", "").trim();
                        if (tag.isEmpty()) tag = found.optString("name", "").trim();
                        String notes = found.optString("body", "").trim();
                        String apkUrl = "";
                        JSONArray assets = found.optJSONArray("assets");
                        if (assets != null) {
                            for (int i = 0; i < assets.length(); i++) {
                                JSONObject a = assets.optJSONObject(i);
                                if (a == null) continue;
                                String name = a.optString("name", "");
                                if (!name.toLowerCase(Locale.ROOT).endsWith(".apk")) continue;
                                String u = a.optString("browser_download_url", "");
                                if (u == null || u.trim().isEmpty()) {
                                    u = "https://github.com/flyk182/valefor-butler/releases/download/"
                                            + Uri.encode(tag) + "/" + Uri.encode(name);
                                }
                                apkUrl = u.trim();
                                break;
                            }
                        }
                        if (apkUrl.isEmpty()) {
                            Toast.makeText(MainActivity.this,
                                    "最新版本未找到 APK 安装包，请稍后重试", Toast.LENGTH_LONG).show();
                            return;
                        }
                        if (compareVersionNames(tag, currentVersion) <= 0) {
                            Toast.makeText(MainActivity.this,
                                    "已是最新版本 v" + currentVersion, Toast.LENGTH_SHORT).show();
                            return;
                        }
                        showAppUpdateDialog(tag, notes, apkUrl);
                    }
                });
            }
        });
    }

    private HttpURLConnection openAppUpdateConnection(String rawUrl) throws IOException {
        String current = rawUrl == null ? "" : rawUrl.trim();
        if (current.isEmpty()) throw new IOException("下载地址为空");
        for (int redirect = 0; redirect <= 6; redirect++) {
            if (appUpdateDownloadCancel) throw new IOException("已取消");
            HttpURLConnection conn = (HttpURLConnection) new URL(current).openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(20000);
            conn.setReadTimeout(60000);
            conn.setRequestProperty("User-Agent",
                    "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) "
                            + "Chrome/131.0.0.0 Mobile Safari/537.36 ValeforButler/"
                            + getCurrentAppVersionName());
            conn.setRequestProperty("Accept",
                    "application/vnd.android.package-archive,application/octet-stream,*/*");
            conn.setRequestProperty("Accept-Encoding", "identity");
            appUpdateConn = conn;
            int code = conn.getResponseCode();
            if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                String loc = conn.getHeaderField("Location");
                conn.disconnect();
                if (loc == null || loc.trim().isEmpty()) throw new IOException("下载重定向无效");
                current = new URL(new URL(current), loc.trim()).toString();
                continue;
            }
            if (code != 200) {
                conn.disconnect();
                throw new IOException("服务器返回 HTTP " + code);
            }
            return conn;
        }
        throw new IOException("下载重定向次数过多");
    }

    private String formatUpdateSize(long bytes) {
        if (bytes <= 0) return "0 B";
        if (bytes < 1024L) return bytes + " B";
        if (bytes < 1024L * 1024L) return String.format(Locale.US, "%.0f KB", bytes / 1024.0);
        return String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0));
    }

    private void installDownloadedApk(File apk) {
        if (apk == null || !apk.isFile()) {
            Toast.makeText(this, "安装包不存在，请重新检测更新", Toast.LENGTH_LONG).show();
            return;
        }
        if (Build.VERSION.SDK_INT >= 26 && !getPackageManager().canRequestPackageInstalls()) {
            pendingInstallApkPath = apk.getAbsolutePath();
            Toast.makeText(this, "请允许本应用安装未知应用，返回后将自动继续安装",
                    Toast.LENGTH_LONG).show();
            try {
                Intent settings = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:" + getPackageName()));
                startActivity(settings);
            } catch (Exception e) {
                try {
                    startActivity(new Intent(Settings.ACTION_SECURITY_SETTINGS));
                } catch (Exception e2) {
                    pendingInstallApkPath = "";
                    Toast.makeText(this, "无法打开安装权限设置，请在系统设置中允许安装未知应用",
                            Toast.LENGTH_LONG).show();
                }
            }
            return;
        }
        launchApkInstall(apk);
    }

    private void launchApkInstall(File apk) {
        try {
            Uri apkUri = UpdateFileProvider.getUriForFile(this, apk);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(apkUri, UpdateFileProvider.APK_MIME);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
            intent.setClipData(ClipData.newRawUri("apk", apkUri));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "无法启动安装器：" + (e.getMessage() == null ? "请重试" : e.getMessage()),
                    Toast.LENGTH_LONG).show();
        }
    }

    private void startAppUpdateDownload(final String url, final String tag) {
        if (appUpdateDownloading) {
            Toast.makeText(this, "正在下载更新，请稍候", Toast.LENGTH_SHORT).show();
            return;
        }
        final File dir = UpdateFileProvider.getUpdateDir(this);
        if (!dir.exists()) dir.mkdirs();
        File[] oldFiles = dir.listFiles();
        if (oldFiles != null) {
            for (File f : oldFiles) f.delete();
        }
        final File tmpFile = new File(dir, "update.apk.download");
        final File apkFile = new File(dir, "valefor-butler-update.apk");

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(roundedBg(tPanelBg(), 22, 0, Color.TRANSPARENT));
        root.setPadding(dp(20), dp(18), dp(20), dp(16));

        TextView title = makeTv("正在更新 " + tag, 16, tTextPrimary());
        title.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(title);

        final TextView status = makeTv("准备下载…", 11, tTextSub());
        status.setLineSpacing(0, 1.2f);
        status.setPadding(0, dp(8), 0, dp(10));
        root.addView(status);

        final ProgressBar progress = new ProgressBar(
                this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        progress.setProgress(0);
        progress.setIndeterminate(true);
        progress.setProgressTintList(ColorStateList.valueOf(tAccent()));
        progress.setProgressBackgroundTintList(ColorStateList.valueOf(tSurfaceStroke()));
        root.addView(progress, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(10)));

        final AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(root).setCancelable(false).create();
        final Button cancel = makeSmallInspectBtn("取消", false);
        cancel.setTextSize(12);
        cancel.setMinHeight(dp(38));
        cancel.setMinimumHeight(dp(38));
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (appUpdateDownloading) {
                    appUpdateDownloadCancel = true;
                    HttpURLConnection c = appUpdateConn;
                    if (c != null) {
                        try { c.disconnect(); } catch (Exception ignored) {}
                    }
                    if (dialog.isShowing()) dialog.dismiss();
                    Toast.makeText(MainActivity.this, "已取消更新", Toast.LENGTH_SHORT).show();
                } else if (dialog.isShowing()) {
                    dialog.dismiss();
                }
            }
        });
        LinearLayout.LayoutParams cancelLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(38));
        cancelLp.setMargins(0, dp(12), 0, 0);
        root.addView(cancel, cancelLp);

        dialog.show();
        Window win = dialog.getWindow();
        if (win != null) {
            win.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int sw = getResources().getDisplayMetrics().widthPixels;
            win.setLayout((int) (sw * 0.82f), WindowManager.LayoutParams.WRAP_CONTENT);
        }

        appUpdateDownloading = true;
        appUpdateDownloadCancel = false;
        new Thread(new Runnable() {
            @Override public void run() {
                HttpURLConnection conn = null;
                InputStream in = null;
                FileOutputStream out = null;
                try {
                    conn = openAppUpdateConnection(url);
                    final long total = conn.getContentLengthLong();
                    InputStream raw = conn.getInputStream();
                    String enc = conn.getContentEncoding();
                    in = "gzip".equalsIgnoreCase(enc) ? new GZIPInputStream(raw) : raw;
                    out = new FileOutputStream(tmpFile);
                    byte[] buf = new byte[16384];
                    long downloaded = 0;
                    int n;
                    long lastUiAt = 0;
                    while ((n = in.read(buf)) != -1) {
                        if (appUpdateDownloadCancel) throw new IOException("已取消");
                        out.write(buf, 0, n);
                        downloaded += n;
                        long now = System.currentTimeMillis();
                        if (now - lastUiAt >= 180) {
                            lastUiAt = now;
                            final long curDl = downloaded;
                            final long curTotal = total;
                            runOnUiThread(new Runnable() {
                                @Override public void run() {
                                    if (appUpdateDownloadCancel || !dialog.isShowing()) return;
                                    int pct = curTotal > 0
                                            ? (int) Math.max(0, Math.min(100, curDl * 100 / curTotal))
                                            : -1;
                                    String sizeText = curTotal > 0
                                            ? formatUpdateSize(curDl) + " / " + formatUpdateSize(curTotal)
                                            : formatUpdateSize(curDl);
                                    status.setText(pct >= 0
                                            ? "正在下载更新… " + pct + "%（" + sizeText + "）"
                                            : "正在下载更新… " + sizeText);
                                    if (pct >= 0) {
                                        progress.setIndeterminate(false);
                                        progress.setProgress(pct);
                                    }
                                }
                            });
                        }
                    }
                    try { out.flush(); out.close(); } catch (Exception ignored) {}
                    out = null;
                    try { in.close(); } catch (Exception ignored) {}
                    in = null;
                    try { conn.disconnect(); } catch (Exception ignored) {}
                    conn = null;
                    appUpdateConn = null;
                    if (appUpdateDownloadCancel) throw new IOException("已取消");
                    if (downloaded <= 65536L) throw new IOException("安装包大小异常");
                    if (total > 0 && downloaded != total) throw new IOException("下载不完整");
                    FileInputStream fis = new FileInputStream(tmpFile);
                    byte[] head = new byte[4];
                    int hn = fis.read(head);
                    fis.close();
                    if (hn < 4 || head[0] != 'P' || head[1] != 'K'
                            || head[2] != 3 || head[3] != 4) {
                        throw new IOException("下载内容不是 APK 安装包");
                    }
                    if (apkFile.exists()) apkFile.delete();
                    if (!tmpFile.renameTo(apkFile)) throw new IOException("无法保存安装包");
                    appUpdateDownloading = false;
                    final File ready = apkFile;
                    runOnUiThread(new Runnable() {
                        @Override public void run() {
                            if (appUpdateDownloadCancel) return;
                            progress.setIndeterminate(false);
                            progress.setProgress(100);
                            status.setText("下载完成，正在打开安装器…");
                            if (dialog.isShowing()) dialog.dismiss();
                            Toast.makeText(MainActivity.this,
                                    "下载完成，请确认安装", Toast.LENGTH_SHORT).show();
                            installDownloadedApk(ready);
                        }
                    });
                } catch (final Exception e) {
                    try { if (out != null) out.close(); } catch (Exception ignored) {}
                    try { if (in != null) in.close(); } catch (Exception ignored) {}
                    try { if (conn != null) conn.disconnect(); } catch (Exception ignored) {}
                    appUpdateConn = null;
                    final boolean cancelled = appUpdateDownloadCancel;
                    appUpdateDownloading = false;
                    tmpFile.delete();
                    if (cancelled) return;
                    final String msg = e.getMessage() == null ? "请检查网络后重试" : e.getMessage();
                    runOnUiThread(new Runnable() {
                        @Override public void run() {
                            if (dialog.isShowing()) dialog.dismiss();
                            Toast.makeText(MainActivity.this,
                                    "下载更新失败：" + msg, Toast.LENGTH_LONG).show();
                        }
                    });
                }
            }
        }, "app-update-download").start();
    }

    private void showAppUpdateDialog(final String tag, String notes, final String downloadUrl) {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(roundedBg(tPanelBg(), 22, 0, Color.TRANSPARENT));
        root.setPadding(dp(20), dp(18), dp(20), dp(16));

        TextView title = makeTv("发现新版本 " + tag, 17, tTextPrimary());
        title.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(title);

        TextView current = makeTv("当前版本 v" + getCurrentAppVersionName(), 10, tTextSub());
        current.setPadding(0, dp(4), 0, 0);
        root.addView(current);

        TextView body = makeTv(notes.isEmpty()
                        ? "GitHub 上已有新版本，点击「立即更新」将自动下载并打开安装器。"
                        : notes + "\n\n点击「立即更新」将在应用内自动下载 APK 并打开系统安装器。",
                12, tTextPrimary());
        body.setLineSpacing(0, 1.25f);
        body.setPadding(0, dp(12), 0, 0);
        root.addView(body);

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setPadding(0, dp(16), 0, 0);

        final AlertDialog dialog = new AlertDialog.Builder(this).setView(root).create();

        Button later = makeSmallInspectBtn("稍后再说", false);
        later.setTextSize(12);
        later.setMinHeight(dp(40));
        later.setMinimumHeight(dp(40));
        later.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dialog.dismiss(); }
        });
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(0, dp(40), 1f);
        llp.setMargins(0, 0, dp(6), 0);
        btnRow.addView(later, llp);

        Button download = makeSmallInspectBtn("立即更新", true);
        download.setTextSize(12);
        download.setMinHeight(dp(40));
        download.setMinimumHeight(dp(40));
        download.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                dialog.dismiss();
                startAppUpdateDownload(downloadUrl, tag);
            }
        });
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(0, dp(40), 1f);
        dlp.setMargins(dp(6), 0, 0, 0);
        btnRow.addView(download, dlp);
        root.addView(btnRow);

        dialog.show();
        Window win = dialog.getWindow();
        if (win != null) {
            win.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int sw = getResources().getDisplayMetrics().widthPixels;
            win.setLayout((int) (sw * 0.84f), WindowManager.LayoutParams.WRAP_CONTENT);
        }
    }

    private static final String[] DAILY_STEP_IDS = {
            "expedition", "guild", "vip", "quiz", "ortoh", "practice", "shop", "raid", "mission"
    };
    private static final String[] DAILY_STEP_TITLES = {
            "探索收菜 + 再次探索", "公会全部应援", "VIP 每日/每月奖励", "猜谜（每日一次）", "喂养欧特",
            "每日练习室", "商店清理", "团体战支援（每日1只）", "任务领取全部"
    };
    private static final String[] DAILY_STEP_DESCS = {
            "只读预检（常规/活动两类）；有可回收队伍才进探索页",
            "只读预检；未完成才进公会页点「全部应援」",
            "只读预检；每日/每月可领时才进 VIP 页领取",
            "读取题目答案，只答当前一题并领奖",
            "只读预检；未完成才进欧特页喂养/领取/续种",
            "只读预检；未完成才进关卡TOP点每日一键跳过",
            "只读预检；未完成才进商店买金币商品 + 免费原神石",
            "只读预检每日任务；未完成打完 1 只 Boss 即停",
            "反复「领取全部」直到置灰，含 50 原神石"
    };

    private LinearLayout buildPoolAutoBoxBox() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(0, dp(12), 0, 0);
        TextView title = makeTv("自动抽 Box", 12, tTextPrimary());
        title.setTypeface(Typeface.DEFAULT_BOLD);
        box.addView(title);
        TextView tip = makeTv("沿用游戏内当前选定的目标道具与多箱设置，自动循环抽取；抽到多箱按钮不可用或抽签器不足一整箱时自动停止。\n只读取界面并调用按钮自身回调，不修改游戏数据；抽完不会自动转团体战支援。", 10, C_SUBTEXT);
        tip.setLineSpacing(0, 1.25f);
        tip.setPadding(0, dp(5), 0, 0);
        box.addView(tip);
        return box;
    }

    private LinearLayout buildDailyBox() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(0, dp(12), 0, 0);
        SharedPreferences prefs = getSharedPreferences("butler_prefs", MODE_PRIVATE);

        TextView title = makeTv("自动日常（默认全部开启）", 12, tTextPrimary());
        title.setTypeface(Typeface.DEFAULT_BOLD);
        box.addView(title);
        TextView tip = makeTv("关闭某个开关后，本次自动日常会跳过对应环节；开关状态自动保存。每一下点击都会等服务器或界面回应后再继续，不抢点。", 10, C_SUBTEXT);
        tip.setLineSpacing(0, 1.22f);
        tip.setPadding(0, dp(4), 0, dp(9));
        box.addView(tip);

        for (int i = 0; i < DAILY_STEP_IDS.length; i++) {
            final String id = DAILY_STEP_IDS[i];
            final LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(12), dp(10), dp(8), dp(10));
            addThemeApplier(new Runnable() {
                @Override public void run() {
                    row.setBackground(roundedBg(tSurface(), 12, 1, tSurfaceStroke()));
                }
            });

            LinearLayout col = new LinearLayout(this);
            col.setOrientation(LinearLayout.VERTICAL);
            TextView t = makeTv(DAILY_STEP_TITLES[i], 12, tTextPrimary());
            t.setTypeface(Typeface.DEFAULT_BOLD);
            col.addView(t);
            TextView d = makeTv(DAILY_STEP_DESCS[i], 10, tTextSub());
            d.setLineSpacing(0, 1.18f);
            d.setPadding(0, dp(2), 0, 0);
            col.addView(d);
            row.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            final android.widget.Switch sw = new android.widget.Switch(this);
            boolean on = prefs.getBoolean("daily_step_" + id, true);
            sw.setChecked(on);
            sw.setShowText(false);
            sw.setBackgroundColor(Color.TRANSPARENT);
            sw.setPadding(0, 0, 0, 0);
            applySwitchTheme(sw);
            sw.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
                @Override public void onCheckedChanged(android.widget.CompoundButton buttonView, boolean isChecked) {
                    playSwitchSound();
                    getSharedPreferences("butler_prefs", MODE_PRIVATE).edit()
                            .putBoolean("daily_step_" + id, isChecked).apply();
                }
            });
            dailySwitches.put(id, sw);
            LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            swLp.setMargins(dp(8), 0, 0, 0);
            row.addView(sw, swLp);

            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.setMargins(0, 0, 0, dp(7));
            box.addView(row, rlp);
        }
        return box;
    }

    private LinearLayout buildReconnectToggleRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        addThemeApplier(new Runnable() {
            @Override public void run() {
                row.setBackground(roundedBg(tSurface(), 16, 1, tSurfaceStroke()));
            }
        });
        row.setPadding(dp(14), dp(12), dp(10), dp(12));

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        TextView title = makeTv("掉线重连（仅团体战）", 12, tTextPrimary());
        title.setTypeface(Typeface.DEFAULT_BOLD);
        col.addView(title);
        TextView desc = makeTv("仅对团体战支援、团体战自发有效。掉线后自动点「重新开始」；重度掉线自动刷新页面，并继续刷新前的当前任务。默认开启。", 10, tTextSub());
        desc.setLineSpacing(0, 1.22f);
        desc.setPadding(0, dp(3), 0, 0);
        col.addView(desc);
        row.addView(col, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        android.widget.Switch sw = new android.widget.Switch(this);
        sw.setChecked(reconnectEnabled);
        sw.setBackgroundColor(Color.TRANSPARENT);
        sw.setPadding(0, 0, 0, 0);
        sw.setTrackTintList(new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{tAccent(), nightMode ? Color.parseColor("#64748B") : Color.parseColor("#94A3B8")}));
        sw.setThumbTintList(new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{Color.WHITE, Color.WHITE}));
        sw.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(android.widget.CompoundButton buttonView, boolean isChecked) {
                playSwitchSound();
                reconnectEnabled = isChecked;
                getSharedPreferences("butler_prefs", MODE_PRIVATE).edit()
                        .putBoolean("reconnect_enabled", isChecked).apply();
                if (!isChecked) {
                    reconnectResumeArmed = false;
                    cancelReconnectTimeout();
                }
            }
        });
        LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        swLp.setMargins(dp(8), 0, 0, 0);
        row.addView(sw, swLp);
        return row;
    }

    private void showServerSwitchDialog() {
        if (scriptRunning) {
            Toast.makeText(this, "请先停止当前任务再切换服务器", Toast.LENGTH_SHORT).show();
            return;
        }
        final String[] ids = {SERVER_JP, SERVER_JP_ALL, SERVER_INTL};
        final String[] titles = {"日服 R18", "日服 全年龄", "台服 EROLABS"};
        final String[] descs = {
                "DMM / FANZA · 原版日文入口",
                "DMM 全年龄版 · 不需要 R18 登录",
                "EROLABS 简体中文 · 能力锻造用这个入口"
        };
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(roundedBg(tPanelBg(), 22, 0, Color.TRANSPARENT));
        box.setPadding(dp(22), dp(20), dp(22), dp(14));
        TextView title = makeTv("切换服务器", 17, tTextPrimary());
        title.setTypeface(Typeface.DEFAULT_BOLD);
        box.addView(title);
        TextView sub = makeTv("三个入口的登录状态互相独立，切换后可分别登录。", 11, tTextSub());
        sub.setPadding(0, dp(5), 0, dp(14));
        sub.setLineSpacing(0, 1.2f);
        box.addView(sub);

        final AlertDialog[] holder = new AlertDialog[1];
        for (int i = 0; i < ids.length; i++) {
            final String id = ids[i];
            final boolean selected = id.equals(currentServer);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setBackground(roundedBg(selected
                            ? (nightMode ? Color.parseColor("#172554") : Color.parseColor("#EFF6FF")) : tInputBg(),
                    14, selected ? 2 : 1, selected ? tAccent() : tSurfaceStroke()));
            row.setPadding(dp(14), dp(12), dp(14), dp(12));
            TextView mark = makeTv(selected ? "●" : "○", 16, selected ? tAccent() : tTextMuted());
            LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            mlp.setMargins(0, 0, dp(10), 0);
            row.addView(mark, mlp);
            LinearLayout col = new LinearLayout(this);
            col.setOrientation(LinearLayout.VERTICAL);
            TextView name = makeTv(titles[i], 13, selected ? tAccentText() : tTextPrimary());
            name.setTypeface(Typeface.DEFAULT_BOLD);
            col.addView(name);
            TextView desc = makeTv(descs[i], 10, tTextSub());
            desc.setPadding(0, dp(2), 0, 0);
            col.addView(desc);
            row.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            if (selected) {
                TextView cur = makeTv("当前", 9, tAccent());
                cur.setBackground(roundedBg(tInputBg(), 999, 1,
                        nightMode ? Color.parseColor("#1E40AF") : Color.parseColor("#BFDBFE")));
                cur.setPadding(dp(8), dp(3), dp(8), dp(3));
                row.addView(cur);
            }
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.setMargins(0, 0, 0, dp(9));
            box.addView(row, rlp);

            row.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    if (holder[0] != null) holder[0].dismiss();
                    if (!id.equals(currentServer)) switchServerTo(id);
                }
            });
        }

        TextView cancel = makeTv("取消", 13, C_SUBTEXT);
        cancel.setGravity(Gravity.CENTER);
        cancel.setPadding(0, dp(12), 0, dp(6));
        cancel.setTypeface(Typeface.DEFAULT_BOLD);
        box.addView(cancel, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final AlertDialog dialog = new AlertDialog.Builder(this).setView(box).create();
        holder[0] = dialog;
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dialog.dismiss(); }
        });
        dialog.show();
        Window win = dialog.getWindow();
        if (win != null) {
            win.setBackgroundDrawable(roundedBg(tPanelBg(), 22, 0, Color.TRANSPARENT));
            win.setLayout((int) (getResources().getDisplayMetrics().widthPixels * 0.86f),
                    WindowManager.LayoutParams.WRAP_CONTENT);
        }
    }

    private void switchServerTo(String server) {
        String next = normalizeServer(server);
        String url = serverUrl(next);
        currentServer = next;
        getSharedPreferences("butler_prefs", MODE_PRIVATE).edit()
                .putString("last_server", next).apply();
        updateServerTag();
        lastUrl = url;
        appendLog("INFO", "切换服务器：" + serverDisplayName(next) + "，正在加载…");
        if (web != null) web.loadUrl(url);
    }

    private LinearLayout buildBossGrid(final boolean multi, final boolean[] multiStates,
                                       final int[] singleState, final LinearLayout[] cards,
                                       final TextView[] labels) {
        LinearLayout grid = new LinearLayout(this);
        grid.setOrientation(LinearLayout.VERTICAL);
        for (int r = 0; r < 3; r++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < 4; c++) {
                final int idx = r * 4 + c;
                LinearLayout card = new LinearLayout(this);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setGravity(Gravity.CENTER);
                card.setClickable(true);
                card.setPadding(dp(2), dp(7), dp(2), dp(5));

                ImageView icon = new ImageView(this);
                int resId = getResources().getIdentifier("boss_" + BOSS_IDS[idx], "drawable", getPackageName());
                if (resId != 0) icon.setImageResource(resId);
                icon.setScaleType(ImageView.ScaleType.CENTER_CROP);
                icon.setClipToOutline(true);
                icon.setOutlineProvider(new ViewOutlineProvider() {
                    @Override public void getOutline(View view, Outline outline) {
                        outline.setOval(0, 0, view.getWidth(), view.getHeight());
                    }
                });
                LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(dp(32), dp(32));
                ilp.gravity = Gravity.CENTER_HORIZONTAL;
                card.addView(icon, ilp);

                TextView name = makeTv(shortBossName(idx), 9, Color.parseColor("#334155"));
                name.setTypeface(Typeface.DEFAULT_BOLD);
                name.setGravity(Gravity.CENTER);
                name.setSingleLine(true);
                name.setEllipsize(android.text.TextUtils.TruncateAt.END);
                name.setIncludeFontPadding(false);
                LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                nlp.setMargins(0, dp(5), 0, 0);
                card.addView(name, nlp);

                cards[idx] = card;
                labels[idx] = name;
                card.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        if (multi) {
                            multiStates[idx] = !multiStates[idx];
                        } else {
                            singleState[0] = idx;
                        }
                        refreshBossCards(multi, multiStates, singleState, cards, labels);
                        saveTeamFilterPrefs();
                    }
                });

                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(64), 1f);
                lp.setMargins(c == 0 ? 0 : dp(3), dp(3), c == 3 ? 0 : dp(3), dp(3));
                row.addView(card, lp);
            }
            grid.addView(row);
        }
        refreshBossCards(multi, multiStates, singleState, cards, labels);
        return grid;
    }

    private void refreshBossCards(boolean multi, boolean[] multiStates, int[] singleState,
                                  LinearLayout[] cards, TextView[] labels) {
        for (int i = 0; i < 12; i++) {
            boolean on = multi ? multiStates[i] : (singleState[0] == i);
            if (cards[i] != null) {
                if (on) {
                    cards[i].setBackground(gradientRoundBg(
                            nightMode ? Color.parseColor("#3B82F6") : Color.parseColor("#3B82F6"),
                            nightMode ? Color.parseColor("#2563EB") : C_PRIMARY, 14));
                } else {
                    cards[i].setBackground(roundedBg(tInputBg(), 14, 1, nightMode ? tChipOffStroke() : C_BORDER));
                }
                cards[i].setElevation(on ? dp(1) : 0);
            }
            if (labels[i] != null) {
                labels[i].setTextColor(on ? Color.WHITE : tChipOffText());
            }
        }
    }

    private void loadTeamFilterPrefs() {
        SharedPreferences prefs = getSharedPreferences("butler_prefs", MODE_PRIVATE);
        // 恢复团体战支援（含脚本筛选）与团体战自发的上次选择
        supportManual = prefs.getBoolean("support_manual_filter", true);
        String savedSupBossMask = prefs.getString("support_filter_bosses", "");
        for (int i = 0; i < 12; i++) {
            supBossOn[i] = savedSupBossMask.length() == 12 ? savedSupBossMask.charAt(i) == '1' : true;
        }
        String savedSupDiffMask = prefs.getString("support_filter_diffs", "");
        for (int i = 0; i < 6; i++) {
            supDiffOn[i] = savedSupDiffMask.length() == 6 ? savedSupDiffMask.charAt(i) == '1' : (i == 4 || i == 5);
        }
        selfBossSel[0] = Math.max(0, Math.min(11, prefs.getInt("selfhost_boss_idx", 0)));
        selfDiffIdx = Math.max(0, Math.min(5, prefs.getInt("selfhost_diff_idx", 4)));
        teamFilterPrefsLoaded = true;
    }

    private void saveTeamFilterPrefs() {
        if (!teamFilterPrefsLoaded) return;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 12; i++) sb.append(supBossOn[i] ? '1' : '0');
        StringBuilder sd = new StringBuilder();
        for (int i = 0; i < 6; i++) sd.append(supDiffOn[i] ? '1' : '0');
        getSharedPreferences("butler_prefs", MODE_PRIVATE).edit()
                .putBoolean("support_manual_filter", supportManual)
                .putString("support_filter_bosses", sb.toString())
                .putString("support_filter_diffs", sd.toString())
                .putInt("selfhost_boss_idx", selfBossSel[0])
                .putInt("selfhost_diff_idx", selfDiffIdx)
                .apply();
    }

    @Override
    protected void onPause() {
        saveTeamFilterPrefs();
        super.onPause();
    }

    private LinearLayout buildSupportBox() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(0, dp(12), 0, 0);
        final SharedPreferences prefs = getSharedPreferences("butler_prefs", MODE_PRIVATE);
        TextView methodLabel = makeTv("筛选方式", 10, C_SUBTEXT);
        methodLabel.setTypeface(Typeface.DEFAULT_BOLD);
        box.addView(methodLabel);

        LinearLayout modeRow = new LinearLayout(this);
        modeRow.setOrientation(LinearLayout.HORIZONTAL);
        btnSupManual = makeChipBtn("玩家自行筛选", 11);
        btnSupScript = makeChipBtn("脚本筛选", 11);
        btnSupManual.setMinHeight(dp(40));
        btnSupScript.setMinHeight(dp(40));
        LinearLayout.LayoutParams sm = new LinearLayout.LayoutParams(0, dp(40), 1f);
        sm.setMargins(0, dp(6), dp(4), 0);
        modeRow.addView(btnSupManual, sm);
        LinearLayout.LayoutParams ss = new LinearLayout.LayoutParams(0, dp(40), 1f);
        ss.setMargins(dp(4), dp(6), 0, 0);
        modeRow.addView(btnSupScript, ss);
        box.addView(modeRow);

        supportManualTip = new LinearLayout(this);
        supportManualTip.setOrientation(LinearLayout.VERTICAL);
        addThemeApplier(new Runnable() {
            @Override public void run() {
                supportManualTip.setBackground(roundedBg(
                        nightMode ? Color.parseColor("#172554") : Color.parseColor("#EFF6FF"),
                        14, 1, nightMode ? Color.parseColor("#1D4ED8") : Color.parseColor("#BFDBFE")));
            }
        });
        supportManualTip.setPadding(dp(12), dp(10), dp(12), dp(10));
        TextView mt = makeTv("先在游戏里自行筛选好 BOSS / 难度，脚本直接刷新并进房打，不会修改游戏筛选。", 10, Color.parseColor("#1E40AF"));
        mt.setLineSpacing(0, 1.25f);
        supportManualTip.addView(mt);
        LinearLayout.LayoutParams mtlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mtlp.setMargins(0, dp(10), 0, 0);
        box.addView(supportManualTip, mtlp);

        supportScriptBox = new LinearLayout(this);
        supportScriptBox.setOrientation(LinearLayout.VERTICAL);
        supportScriptBox.setVisibility(View.GONE);
        TextView bossLabel = makeTv("目标 BOSS（可多选）", 10, C_SUBTEXT);
        bossLabel.setTypeface(Typeface.DEFAULT_BOLD);
        bossLabel.setPadding(0, dp(12), 0, dp(2));
        supportScriptBox.addView(bossLabel);
        LinearLayout bossGrid = buildBossGrid(true, supBossOn, null, supBossCards, supBossLabels);
        supportScriptBox.addView(bossGrid);

        TextView diffLabel = makeTv("难度（可多选）", 10, C_SUBTEXT);
        diffLabel.setTypeface(Typeface.DEFAULT_BOLD);
        diffLabel.setPadding(0, dp(10), 0, dp(4));
        supportScriptBox.addView(diffLabel);
        LinearLayout diffGrid = new LinearLayout(this);
        diffGrid.setOrientation(LinearLayout.VERTICAL);
        for (int r = 0; r < 2; r++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < 3; c++) {
                final int idx = r * 3 + c;
                Button chip = makeChipBtn(DIFF_NAMES[idx], 10);
                styleChip(chip, supDiffOn[idx]);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(36), 1f);
                lp.setMargins(c == 0 ? 0 : dp(3), dp(3), c == 2 ? 0 : dp(3), dp(3));
                chip.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        supDiffOn[idx] = !supDiffOn[idx];
                        styleChip((Button) v, supDiffOn[idx]);
                        saveTeamFilterPrefs();
                    }
                });
                supDiffBtns[idx] = chip;
                row.addView(chip, lp);
            }
            diffGrid.addView(row);
        }
        supportScriptBox.addView(diffGrid);
        LinearLayout.LayoutParams sblp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sblp.setMargins(0, dp(2), 0, 0);
        box.addView(supportScriptBox, sblp);

        btnSupManual.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                supportManual = true;
                refreshSupportModeUi();
                saveTeamFilterPrefs();
            }
        });
        btnSupScript.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                supportManual = false;
                refreshSupportModeUi();
                saveTeamFilterPrefs();
            }
        });

        int savedPeople = prefs.getInt("max_people", 3);
        if (savedPeople < 1) savedPeople = 1;
        if (savedPeople > 99) savedPeople = 99;
        boolean savedNoLimit = prefs.getBoolean("no_people_limit", false);

        LinearLayout peopleRow = new LinearLayout(this);
        peopleRow.setOrientation(LinearLayout.HORIZONTAL);
        peopleRow.setGravity(Gravity.CENTER_VERTICAL);
        peopleRow.addView(makeTv("进房人数要求 ≤", 11, C_TEXT));
        etPeople = new EditText(this);
        etPeople.setInputType(InputType.TYPE_CLASS_NUMBER);
        etPeople.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(2)});
        etPeople.setText(String.valueOf(savedPeople));
        etPeople.setTextSize(12);
        etPeople.setGravity(Gravity.CENTER);
        etPeople.setSingleLine(true);
        etPeople.setPadding(dp(6), 0, dp(6), 0);
        etPeople.setBackground(roundedBg(tInputBg(), 12, 1, tInputStroke()));
        etPeople.setTextColor(tTextPrimary());
        addThemeApplier(new Runnable() {
            @Override public void run() {
                etPeople.setBackground(roundedBg(tInputBg(), 12, 1, tInputStroke()));
                etPeople.setTextColor(tTextPrimary());
            }
        });
        LinearLayout.LayoutParams etLp = new LinearLayout.LayoutParams(dp(64), dp(42));
        etLp.setMargins(dp(8), 0, dp(6), 0);
        peopleRow.addView(etPeople, etLp);
        peopleRow.addView(makeTv("人", 11, C_TEXT));
        etPeople.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(android.text.Editable s) {
                try {
                    int v = Integer.parseInt(s.toString().trim());
                    if (v >= 1 && v <= 99) {
                        prefs.edit().putInt("max_people", v).apply();
                    }
                } catch (Exception ignored) {}
            }
        });
        LinearLayout.LayoutParams prLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        prLp.setMargins(0, dp(12), 0, 0);
        box.addView(peopleRow, prLp);

        cbNoPeopleLimit = new android.widget.Switch(this);
        cbNoPeopleLimit.setBackgroundColor(Color.TRANSPARENT);
        cbNoPeopleLimit.setPadding(0, 0, 0, 0);
        cbNoPeopleLimit.setTrackTintList(new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{tAccent(), nightMode ? Color.parseColor("#64748B") : Color.parseColor("#94A3B8")}));
        cbNoPeopleLimit.setThumbTintList(new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{Color.WHITE, Color.WHITE}));
        cbNoPeopleLimit.setChecked(savedNoLimit);
        cbNoPeopleLimit.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(android.widget.CompoundButton buttonView, boolean isChecked) {
                playSwitchSound();
                prefs.edit().putBoolean("no_people_limit", isChecked).apply();
                updatePeopleEditEnabled();
            }
        });
        LinearLayout noLimitRow = new LinearLayout(this);
        noLimitRow.setOrientation(LinearLayout.HORIZONTAL);
        noLimitRow.setGravity(Gravity.CENTER_VERTICAL);
        noLimitRow.setPadding(0, dp(8), 0, 0);
        noLimitRow.setClickable(true);
        TextView noLimitLabel = makeTv("不限人数", 11, C_TEXT);
        noLimitLabel.setTypeface(Typeface.DEFAULT_BOLD);
        noLimitRow.addView(noLimitLabel, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        noLimitRow.addView(cbNoPeopleLimit, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        noLimitRow.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (cbNoPeopleLimit != null && cbNoPeopleLimit.isEnabled()) {
                    cbNoPeopleLimit.setChecked(!cbNoPeopleLimit.isChecked());
                }
            }
        });
        box.addView(noLimitRow);
        updatePeopleEditEnabled();

        supDrinkEnabled = prefs.getBoolean("support_auto_drink", false);
        supDrinkScope = prefs.getString("support_drink_scope", "event_only");
        LinearLayout drinkHead = new LinearLayout(this);
        drinkHead.setOrientation(LinearLayout.HORIZONTAL);
        drinkHead.setGravity(Gravity.CENTER_VERTICAL);
        drinkHead.setPadding(0, dp(10), 0, 0);
        drinkHead.setClickable(true);
        TextView drinkLabel = makeTv("自动喝 RP 药", 11, C_TEXT);
        drinkLabel.setTypeface(Typeface.DEFAULT_BOLD);
        drinkHead.addView(drinkLabel, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        supDrinkSw = new android.widget.Switch(this);
        supDrinkSw.setBackgroundColor(Color.TRANSPARENT);
        supDrinkSw.setPadding(0, 0, 0, 0);
        supDrinkSw.setChecked(supDrinkEnabled);
        supDrinkSw.setTrackTintList(new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{tAccent(), nightMode ? Color.parseColor("#64748B") : Color.parseColor("#94A3B8")}));
        supDrinkSw.setThumbTintList(new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{Color.WHITE, Color.WHITE}));
        supDrinkSw.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(android.widget.CompoundButton buttonView, boolean isChecked) {
                playSwitchSound();
                supDrinkEnabled = isChecked;
                prefs.edit().putBoolean("support_auto_drink", isChecked).apply();
                refreshDrinkUi();
            }
        });
        drinkHead.addView(supDrinkSw, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        drinkHead.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (supDrinkSw != null && supDrinkSw.isEnabled()) {
                    supDrinkSw.setChecked(!supDrinkSw.isChecked());
                }
            }
        });
        box.addView(drinkHead);

        supDrinkOptionsRow = new LinearLayout(this);
        supDrinkOptionsRow.setOrientation(LinearLayout.HORIZONTAL);
        btnDrinkEventOnly = makeChipBtn("只喝活动药", 11);
        btnDrinkAll = makeChipBtn("活动药 + 普通药", 11);
        btnDrinkEventOnly.setMinHeight(dp(38));
        btnDrinkEventOnly.setMinimumHeight(dp(38));
        btnDrinkAll.setMinHeight(dp(38));
        btnDrinkAll.setMinimumHeight(dp(38));
        LinearLayout.LayoutParams do0 = new LinearLayout.LayoutParams(0, dp(38), 1f);
        do0.setMargins(0, dp(6), dp(4), 0);
        supDrinkOptionsRow.addView(btnDrinkEventOnly, do0);
        LinearLayout.LayoutParams do1 = new LinearLayout.LayoutParams(0, dp(38), 1f);
        do1.setMargins(dp(4), dp(6), 0, 0);
        supDrinkOptionsRow.addView(btnDrinkAll, do1);
        btnDrinkEventOnly.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                supDrinkScope = "event_only";
                prefs.edit().putString("support_drink_scope", supDrinkScope).apply();
                refreshDrinkUi();
            }
        });
        btnDrinkAll.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                supDrinkScope = "all";
                prefs.edit().putString("support_drink_scope", supDrinkScope).apply();
                refreshDrinkUi();
            }
        });
        box.addView(supDrinkOptionsRow);

        supDrinkNote = makeTv("只使用团体战饮料（活动药优先），绝不使用原神石。", 10, Color.parseColor("#94A3B8"));
        supDrinkNote.setPadding(dp(2), dp(6), 0, 0);
        supDrinkNote.setLineSpacing(0, 1.2f);
        box.addView(supDrinkNote);

        refreshDrinkUi();
        refreshSupportModeUi();
        return box;
    }

    private LinearLayout buildPoolSelfhostBox() {
        SharedPreferences prefs = getSharedPreferences("butler_prefs", MODE_PRIVATE);
        poolSelfFallback = prefs.getBoolean("pool_selfhost_fallback", true);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(0, dp(12), 0, 0);
        TextView tip = makeTv("请先把游戏停在无限池/降临战的编队页（能看到 FULL AUTO 和「出击」），或停在团体战救援列表（能看到「前往团体战召唤」）。\n脚本自动发救援、选 EXTRA 难度并召唤；只走节点/接口，不使用截图检索。", 10, C_SUBTEXT);
        tip.setLineSpacing(0, 1.25f);
        box.addView(tip);

        final LinearLayout fbRow = new LinearLayout(this);
        fbRow.setOrientation(LinearLayout.HORIZONTAL);
        fbRow.setGravity(Gravity.CENTER_VERTICAL);
        fbRow.setPadding(0, dp(12), 0, 0);
        fbRow.setClickable(true);
        TextView fbLabel = makeTv("资源耗尽后改刷 EXTRA 支援（0 消耗）", 11, C_TEXT);
        fbLabel.setTypeface(Typeface.DEFAULT_BOLD);
        fbRow.addView(fbLabel, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        poolSelfFallbackSw = new android.widget.Switch(this);
        poolSelfFallbackSw.setBackgroundColor(Color.TRANSPARENT);
        poolSelfFallbackSw.setPadding(0, 0, 0, 0);
        poolSelfFallbackSw.setChecked(poolSelfFallback);
        poolSelfFallbackSw.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(android.widget.CompoundButton buttonView, boolean isChecked) {
                playSwitchSound();
                poolSelfFallback = isChecked;
                prefs.edit().putBoolean("pool_selfhost_fallback", isChecked).apply();
                refreshPoolUi();
            }
        });
        fbRow.addView(poolSelfFallbackSw, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        fbRow.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (poolSelfFallbackSw != null && poolSelfFallbackSw.isEnabled()) {
                    poolSelfFallbackSw.setChecked(!poolSelfFallbackSw.isChecked());
                }
            }
        });
        box.addView(fbRow);

        TextView note = makeTv("开启后：次数用完、召唤素材或 AP 耗尽时，自动把筛选切到仅 EXTRA 并改刷 0 消耗 EXTRA 支援。\n掉线重连沿用团体战/共斗页面里的开关；不喝药、不花原神石。", 10, C_SUBTEXT);
        note.setPadding(dp(2), dp(8), 0, 0);
        note.setLineSpacing(0, 1.22f);
        box.addView(note);
        return box;
    }

    private LinearLayout buildPoolSupportBox() {
        final SharedPreferences prefs = getSharedPreferences("butler_prefs", MODE_PRIVATE);
        poolSupDrink = prefs.getBoolean("pool_support_auto_drink", true);
        poolSupScope = "all".equals(prefs.getString("pool_support_drink_scope", "event_only")) ? "all" : "event_only";
        poolSupFallback = prefs.getBoolean("pool_support_fallback", true);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(0, dp(12), 0, 0);
        TextView tip = makeTv("请先把游戏停在团体战救援列表（能看到「更新列表」和房间列表）。\n脚本不修改游戏筛选，按当前筛选直接进房；只走节点/接口，不使用图片检索。", 10, C_SUBTEXT);
        tip.setLineSpacing(0, 1.25f);
        box.addView(tip);

        // 人数上限
        int savedPeople = Math.max(1, Math.min(99, prefs.getInt("pool_support_max_people", 2)));
        LinearLayout peopleRow = new LinearLayout(this);
        peopleRow.setOrientation(LinearLayout.HORIZONTAL);
        peopleRow.setGravity(Gravity.CENTER_VERTICAL);
        peopleRow.setPadding(0, dp(12), 0, 0);
        peopleRow.addView(makeTv("只进人数 ≤", 11, C_TEXT));
        etPoolPeople = new EditText(this);
        etPoolPeople.setInputType(InputType.TYPE_CLASS_NUMBER);
        etPoolPeople.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(2)});
        etPoolPeople.setText(String.valueOf(savedPeople));
        etPoolPeople.setTextSize(12);
        etPoolPeople.setGravity(Gravity.CENTER);
        etPoolPeople.setSingleLine(true);
        etPoolPeople.setPadding(dp(6), 0, dp(6), 0);
        etPoolPeople.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(android.text.Editable s) {
                try {
                    int v = Integer.parseInt(s.toString().trim());
                    if (v >= 1 && v <= 99) prefs.edit().putInt("pool_support_max_people", v).apply();
                } catch (Exception ignored) {}
            }
        });
        LinearLayout.LayoutParams etLp = new LinearLayout.LayoutParams(dp(64), dp(42));
        etLp.setMargins(dp(8), 0, dp(6), 0);
        peopleRow.addView(etPoolPeople, etLp);
        peopleRow.addView(makeTv("人的房间", 11, C_TEXT));
        box.addView(peopleRow);

        // RP 阈值
        int savedLow = Math.max(20, Math.min(999, prefs.getInt("pool_support_low", 20)));
        int savedHigh = Math.max(savedLow, Math.min(999, prefs.getInt("pool_support_high", 100)));
        LinearLayout rpRow = new LinearLayout(this);
        rpRow.setOrientation(LinearLayout.HORIZONTAL);
        rpRow.setGravity(Gravity.CENTER_VERTICAL);
        rpRow.setPadding(0, dp(8), 0, 0);
        rpRow.addView(makeTv("RP 低于", 11, C_TEXT));
        etPoolLow = new EditText(this);
        etPoolLow.setInputType(InputType.TYPE_CLASS_NUMBER);
        etPoolLow.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(3)});
        etPoolLow.setText(String.valueOf(savedLow));
        etPoolLow.setTextSize(12);
        etPoolLow.setGravity(Gravity.CENTER);
        etPoolLow.setSingleLine(true);
        etPoolLow.setPadding(dp(4), 0, dp(4), 0);
        LinearLayout.LayoutParams lowLp = new LinearLayout.LayoutParams(dp(52), dp(40));
        lowLp.setMargins(dp(6), 0, dp(6), 0);
        rpRow.addView(etPoolLow, lowLp);
        rpRow.addView(makeTv("时自动喝，补到 ≥", 11, C_TEXT));
        etPoolLow.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(android.text.Editable s) {
                try {
                    int v = Integer.parseInt(s.toString().trim());
                    if (v >= 20 && v <= 999) prefs.edit().putInt("pool_support_low", v).apply();
                } catch (Exception ignored) {}
                refreshPoolUi();
            }
        });
        etPoolHigh = new EditText(this);
        etPoolHigh.setInputType(InputType.TYPE_CLASS_NUMBER);
        etPoolHigh.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(3)});
        etPoolHigh.setText(String.valueOf(savedHigh));
        etPoolHigh.setTextSize(12);
        etPoolHigh.setGravity(Gravity.CENTER);
        etPoolHigh.setSingleLine(true);
        etPoolHigh.setPadding(dp(4), 0, dp(4), 0);
        LinearLayout.LayoutParams highLp = new LinearLayout.LayoutParams(dp(58), dp(40));
        highLp.setMargins(dp(6), 0, 0, 0);
        rpRow.addView(etPoolHigh, highLp);
        etPoolHigh.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(android.text.Editable s) {
                try {
                    int v = Integer.parseInt(s.toString().trim());
                    if (v >= 20 && v <= 999) prefs.edit().putInt("pool_support_high", v).apply();
                } catch (Exception ignored) {}
                refreshPoolUi();
            }
        });
        box.addView(rpRow);

        // 自动喝药
        LinearLayout drinkHead = new LinearLayout(this);
        drinkHead.setOrientation(LinearLayout.HORIZONTAL);
        drinkHead.setGravity(Gravity.CENTER_VERTICAL);
        drinkHead.setPadding(0, dp(8), 0, 0);
        drinkHead.setClickable(true);
        TextView drinkLabel = makeTv("自动喝 RP 药（恢复 RP）", 11, C_TEXT);
        drinkLabel.setTypeface(Typeface.DEFAULT_BOLD);
        drinkHead.addView(drinkLabel, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        poolSupDrinkSw = new android.widget.Switch(this);
        poolSupDrinkSw.setBackgroundColor(Color.TRANSPARENT);
        poolSupDrinkSw.setPadding(0, 0, 0, 0);
        poolSupDrinkSw.setChecked(poolSupDrink);
        poolSupDrinkSw.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(android.widget.CompoundButton buttonView, boolean isChecked) {
                playSwitchSound();
                poolSupDrink = isChecked;
                prefs.edit().putBoolean("pool_support_auto_drink", isChecked).apply();
                refreshPoolUi();
            }
        });
        drinkHead.addView(poolSupDrinkSw, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        drinkHead.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (poolSupDrinkSw != null && poolSupDrinkSw.isEnabled()) {
                    poolSupDrinkSw.setChecked(!poolSupDrinkSw.isChecked());
                }
            }
        });
        box.addView(drinkHead);

        poolSupDrinkRow = new LinearLayout(this);
        poolSupDrinkRow.setOrientation(LinearLayout.HORIZONTAL);
        btnPoolDrinkEvent = makeChipBtn("只喝活动药", 11);
        btnPoolDrinkAll = makeChipBtn("活动药 + 普通药", 11);
        btnPoolDrinkEvent.setMinHeight(dp(38));
        btnPoolDrinkEvent.setMinimumHeight(dp(38));
        btnPoolDrinkAll.setMinHeight(dp(38));
        btnPoolDrinkAll.setMinimumHeight(dp(38));
        LinearLayout.LayoutParams dp0 = new LinearLayout.LayoutParams(0, dp(38), 1f);
        dp0.setMargins(0, dp(6), dp(4), 0);
        poolSupDrinkRow.addView(btnPoolDrinkEvent, dp0);
        LinearLayout.LayoutParams dp1 = new LinearLayout.LayoutParams(0, dp(38), 1f);
        dp1.setMargins(dp(4), dp(6), 0, 0);
        poolSupDrinkRow.addView(btnPoolDrinkAll, dp1);
        btnPoolDrinkEvent.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                poolSupScope = "event_only";
                prefs.edit().putString("pool_support_drink_scope", poolSupScope).apply();
                refreshPoolUi();
            }
        });
        btnPoolDrinkAll.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                poolSupScope = "all";
                prefs.edit().putString("pool_support_drink_scope", poolSupScope).apply();
                refreshPoolUi();
            }
        });
        box.addView(poolSupDrinkRow);

        // EXTRA 兜底
        final LinearLayout fbRow = new LinearLayout(this);
        fbRow.setOrientation(LinearLayout.HORIZONTAL);
        fbRow.setGravity(Gravity.CENTER_VERTICAL);
        fbRow.setPadding(0, dp(8), 0, 0);
        fbRow.setClickable(true);
        TextView fbLabel = makeTv("体力耗尽后改刷 EXTRA 支援（0 消耗）", 11, C_TEXT);
        fbLabel.setTypeface(Typeface.DEFAULT_BOLD);
        fbRow.addView(fbLabel, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        poolSupFallbackSw = new android.widget.Switch(this);
        poolSupFallbackSw.setBackgroundColor(Color.TRANSPARENT);
        poolSupFallbackSw.setPadding(0, 0, 0, 0);
        poolSupFallbackSw.setChecked(poolSupFallback);
        poolSupFallbackSw.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(android.widget.CompoundButton buttonView, boolean isChecked) {
                playSwitchSound();
                poolSupFallback = isChecked;
                prefs.edit().putBoolean("pool_support_fallback", isChecked).apply();
                refreshPoolUi();
            }
        });
        fbRow.addView(poolSupFallbackSw, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        fbRow.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (poolSupFallbackSw != null && poolSupFallbackSw.isEnabled()) {
                    poolSupFallbackSw.setChecked(!poolSupFallbackSw.isChecked());
                }
            }
        });
        box.addView(fbRow);

        poolSupNote = makeTv("", 10, C_SUBTEXT);
        poolSupNote.setPadding(dp(2), dp(8), 0, 0);
        poolSupNote.setLineSpacing(0, 1.22f);
        box.addView(poolSupNote);
        refreshPoolUi();
        return box;
    }

    private void refreshPoolUi() {
        if (poolSupDrinkRow != null) poolSupDrinkRow.setVisibility(poolSupDrink ? View.VISIBLE : View.GONE);
        if (btnPoolDrinkEvent != null) styleChip(btnPoolDrinkEvent, !"all".equals(poolSupScope));
        if (btnPoolDrinkAll != null) styleChip(btnPoolDrinkAll, "all".equals(poolSupScope));
        int low = 20, high = 100;
        try { low = Integer.parseInt(etPoolLow == null || etPoolLow.getText() == null ? "20" : etPoolLow.getText().toString().trim()); } catch (Exception ignored) {}
        try { high = Integer.parseInt(etPoolHigh == null || etPoolHigh.getText() == null ? "100" : etPoolHigh.getText().toString().trim()); } catch (Exception ignored) {}
        if (low < 20) low = 20;
        if (high < low) high = low;
        if (poolSupNote != null) {
            String s = poolSupDrink
                    ? ("自动喝药只使用团体战饮料（" + ("all".equals(poolSupScope) ? "活动药 + 普通药" : "只喝活动药") + "），绝不使用原神石；当前 RP＜" + low + " 时补到 ≥" + high + "。")
                    : "未开启自动喝药：遇到恢复 RP 弹窗会直接停下" + (poolSupFallback ? "，或按兜底改刷 0 消耗 EXTRA 支援。" : "。");
            if (poolSupFallback) s += "\n体力耗尽且无法继续补给 RP 时，自动把筛选切到仅 EXTRA 并改刷 0 消耗 EXTRA 支援。";
            s += "\n掉线重连沿用团体战/共斗页面里的开关。";
            poolSupNote.setText(s);
        }
    }

    private void updatePeopleEditEnabled() {
        if (etPeople == null || cbNoPeopleLimit == null) return;
        boolean unlimited = cbNoPeopleLimit.isChecked();
        etPeople.setEnabled(!unlimited);
        etPeople.setAlpha(unlimited ? 0.45f : 1.0f);
    }

    private void refreshDrinkUi() {
        if (supDrinkOptionsRow != null) {
            supDrinkOptionsRow.setVisibility(supDrinkEnabled ? View.VISIBLE : View.GONE);
        }
        if (supDrinkNote != null) {
            supDrinkNote.setVisibility(supDrinkEnabled ? View.VISIBLE : View.GONE);
        }
        if (btnDrinkEventOnly != null) styleChip(btnDrinkEventOnly, !"all".equals(supDrinkScope));
        if (btnDrinkAll != null) styleChip(btnDrinkAll, "all".equals(supDrinkScope));
    }

    private String shortBossName(int i) {
        String n = BOSS_NAMES[i];
        int p = n.indexOf('（');
        return p > 0 ? n.substring(0, p) : n;
    }

    private void refreshSupportModeUi() {
        if (btnSupManual == null) return;
        styleChip(btnSupManual, supportManual);
        styleChip(btnSupScript, !supportManual);
        if (supportManualTip != null) supportManualTip.setVisibility(supportManual ? View.VISIBLE : View.GONE);
        if (supportScriptBox != null) supportScriptBox.setVisibility(supportManual ? View.GONE : View.VISIBLE);
    }

    private LinearLayout buildRerollBox() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(0, dp(10), 0, 0);
        TextView tip = makeTv("请先把游戏切到「能力锻造」主界面（仅台服 EROLABS 简体）。选好对象、栏位和目标，达到或更高即保留。", 10, C_SUBTEXT);
        tip.setLineSpacing(0, 1.22f);
        box.addView(tip);

        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        rrTypeSp = new Spinner(this);
        rrModeSp = new Spinner(this);
        LinearLayout typeCol = makeLabeledSelect("对象", rrTypeSp, new String[]{"魂友", "神器"}, 0);
        LinearLayout modeCol = makeLabeledSelect("模式", rrModeSp, new String[]{"单词条", "角色洗"}, 0);
        LinearLayout.LayoutParams l1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        l1.setMargins(0, 0, dp(4), 0);
        row1.addView(typeCol, l1);
        LinearLayout.LayoutParams l2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        l2.setMargins(dp(4), 0, dp(4), 0);
        row1.addView(modeCol, l2);
        LinearLayout maxCol = new LinearLayout(this);
        maxCol.setOrientation(LinearLayout.VERTICAL);
        TextView maxLab = makeTv("每词条次数", 9, C_SUBTEXT);
        maxLab.setPadding(dp(2), 0, 0, dp(3));
        maxCol.addView(maxLab);
        rrMaxEt = new EditText(this);
        rrMaxEt.setText("500");
        rrMaxEt.setTextSize(13);
        rrMaxEt.setTextColor(C_TEXT);
        rrMaxEt.setTypeface(Typeface.DEFAULT_BOLD);
        rrMaxEt.setInputType(InputType.TYPE_CLASS_NUMBER);
        rrMaxEt.setGravity(Gravity.CENTER);
        rrMaxEt.setPadding(dp(4), 0, dp(4), 0);
        rrMaxEt.setSingleLine(true);
        rrMaxEt.setSelectAllOnFocus(true);
        addThemeApplier(new Runnable() {
            @Override public void run() {
                rrMaxEt.setBackground(roundedBg(tInputBg(), 12, 1,
                        nightMode ? Color.parseColor("#475569") : Color.parseColor("#CBD5E1")));
                rrMaxEt.setTextColor(tTextPrimary());
            }
        });
        maxCol.addView(rrMaxEt, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(44)));
        LinearLayout.LayoutParams l3 = new LinearLayout.LayoutParams(dp(74), ViewGroup.LayoutParams.WRAP_CONTENT);
        l3.setMargins(dp(4), 0, 0, 0);
        row1.addView(maxCol, l3);
        LinearLayout.LayoutParams row1Lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        row1Lp.setMargins(0, dp(8), 0, 0);
        box.addView(row1, row1Lp);

        LinearLayout row2 = new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        rrSubSp = new Spinner(this);
        rrElemSp = new Spinner(this);
        rrWeapSp = new Spinner(this);
        rrSubBox = makeLabeledSelect("类型", rrSubSp, new String[]{"物理", "魔法"}, 0);
        rrElemBox = makeLabeledSelect("属性", rrElemSp, new String[]{"炎", "水", "风", "土", "光", "暗"}, 0);
        rrWeapBox = makeLabeledSelect("擅长武器", rrWeapSp,
                new String[]{"剑", "杖", "魔具", "枪", "斧槌", "武具", "弓", "特殊剑", "枪炮"}, 0);
        LinearLayout.LayoutParams r2a = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        r2a.setMargins(0, 0, dp(4), 0);
        row2.addView(rrSubBox, r2a);
        LinearLayout.LayoutParams r2b = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        r2b.setMargins(0, 0, dp(4), 0);
        row2.addView(rrElemBox, r2b);
        LinearLayout.LayoutParams r2c = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        row2.addView(rrWeapBox, r2c);
        LinearLayout.LayoutParams row2Lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        row2Lp.setMargins(0, dp(7), 0, 0);
        box.addView(row2, row2Lp);

        rrSingleSlotSp = new Spinner(this);
        rrSingleSlotBox = makeLabeledSelect("单词条栏位", rrSingleSlotSp,
                new String[]{"栏位 1", "栏位 2", "栏位 3"}, 0);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.setMargins(0, dp(7), 0, 0);
        box.addView(rrSingleSlotBox, slp);

        rrSlotTabsBox = new LinearLayout(this);
        rrSlotTabsBox.setOrientation(LinearLayout.HORIZONTAL);
        rrSlotTabsBox.setVisibility(View.GONE);
        for (int i = 0; i < 3; i++) {
            final int ti = i;
            Button tab = makeChipBtn("词条 " + (i + 1), 11);
            tab.setMinHeight(dp(36));
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, dp(36), 1f);
            tlp.setMargins(i == 0 ? 0 : dp(3), 0, i == 2 ? 0 : dp(3), 0);
            tab.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    rrMultiSlotIdx = ti;
                    applyRerollSlotVisibility();
                }
            });
            rrSlotTabBtns[i] = tab;
            rrSlotTabsBox.addView(tab, tlp);
        }
        LinearLayout.LayoutParams stlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        stlp.setMargins(0, dp(7), 0, 0);
        box.addView(rrSlotTabsBox, stlp);

        final String[] cats = {"攻击", "防御", "体力", "其他"};
        ColorStateList cbTint = new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{C_PRIMARY, Color.parseColor("#94A3B8")});
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            final LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            addThemeApplier(new Runnable() {
                @Override public void run() {
                    card.setBackground(roundedBg(tSurface(), 12, 1, tChipOffStroke()));
                }
            });
            card.setPadding(dp(10), dp(8), dp(10), dp(9));
            LinearLayout head = new LinearLayout(this);
            head.setOrientation(LinearLayout.HORIZONTAL);
            head.setGravity(Gravity.CENTER_VERTICAL);
            TextView ht = makeTv("词条 " + (i + 1), 11, C_PRIMARY_DARK);
            ht.setTypeface(Typeface.DEFAULT_BOLD);
            head.addView(ht, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            if (i > 0) {
                CheckBox cb = new CheckBox(this);
                cb.setText("开槽");
                cb.setTextSize(11);
                cb.setTextColor(C_TEXT);
                cb.setButtonTintList(cbTint);
                cb.setChecked(false);
                cb.setPadding(0, 0, 0, 0);
                cb.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
                    @Override public void onCheckedChanged(android.widget.CompoundButton buttonView, boolean isChecked) {
                        applyRerollSlotVisibility();
                    }
                });
                rrEnableCb[i] = cb;
                head.addView(cb);
            }
            card.addView(head);

            LinearLayout body = new LinearLayout(this);
            body.setOrientation(LinearLayout.VERTICAL);
            LinearLayout ctRow = new LinearLayout(this);
            ctRow.setOrientation(LinearLayout.HORIZONTAL);
            rrCatSp[i] = new Spinner(this);
            rrTierSp[i] = new Spinner(this);
            LinearLayout catCol = makeLabeledSelect("类型", rrCatSp[i], cats, 0);
            LinearLayout tierCol = makeLabeledSelect("材料", rrTierSp[i], new String[]{"金书", "银书", "铜书"}, 1);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            clp.setMargins(0, 0, dp(4), 0);
            ctRow.addView(catCol, clp);
            ctRow.addView(tierCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            LinearLayout.LayoutParams ctlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            ctlp.setMargins(0, dp(6), 0, 0);
            body.addView(ctRow, ctlp);
            rrTargetSp[i] = new Spinner(this);
            LinearLayout targetCol = makeLabeledSelect("目标（达到或更高即保留）", rrTargetSp[i], new String[]{"加载中…"}, 0);
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            tlp.setMargins(0, dp(6), 0, 0);
            body.addView(targetCol, tlp);
            card.addView(body, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            rrSlotBody[i] = body;
            rrSlotCards[i] = card;
            LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cardLp.setMargins(0, dp(8), 0, 0);
            box.addView(card, cardLp);
        }

        AdapterView.OnItemSelectedListener refreshAll = new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (!rrUpdating) rrRefreshRerollUi(true);
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        };
        rrTypeSp.setOnItemSelectedListener(refreshAll);
        rrSubSp.setOnItemSelectedListener(refreshAll);
        rrElemSp.setOnItemSelectedListener(refreshAll);
        rrWeapSp.setOnItemSelectedListener(refreshAll);
        rrModeSp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                applyRerollSlotVisibility();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
        rrSingleSlotSp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                applyRerollSlotVisibility();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            rrCatSp[i].setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    if (!rrUpdating) rrRefreshTargetFor(idx, true);
                }
                @Override public void onNothingSelected(AdapterView<?> parent) {}
            });
        }
        rrRefreshRerollUi(true);
        return box;
    }

    private String spinnerText(Spinner sp, String def) {
        if (sp == null || sp.getSelectedItem() == null) return def;
        return String.valueOf(sp.getSelectedItem());
    }

    private void applyRerollSlotVisibility() {
        if (rrModeSp == null) return;
        boolean multi = rrModeSp.getSelectedItemPosition() == 1;
        if (rrSingleSlotBox != null) rrSingleSlotBox.setVisibility(multi ? View.GONE : View.VISIBLE);
        if (rrSlotTabsBox != null) rrSlotTabsBox.setVisibility(multi ? View.VISIBLE : View.GONE);
        int singleIdx = Math.max(0, rrSingleSlotSp.getSelectedItemPosition());
        int active = multi ? rrMultiSlotIdx : singleIdx;
        for (int i = 0; i < 3; i++) {
            if (rrSlotTabBtns[i] != null) styleChip(rrSlotTabBtns[i], i == active);
            if (rrSlotCards[i] == null) continue;
            rrSlotCards[i].setVisibility(i == active ? View.VISIBLE : View.GONE);
            boolean bodyVisible = multi ? (i == 0 || (rrEnableCb[i] != null && rrEnableCb[i].isChecked())) : true;
            if (rrSlotBody[i] != null) rrSlotBody[i].setVisibility(bodyVisible ? View.VISIBLE : View.GONE);
            if (rrEnableCb[i] != null) rrEnableCb[i].setVisibility(multi ? View.VISIBLE : View.GONE);
        }
    }

    private JSONObject rrCategoryTable(String objType, String sub, String category) {
        if (rrData == null) return null;
        JSONObject d = rrData.optJSONObject(objType);
        if (d == null) return null;
        if ("subtype".equals(d.optString("_ui"))) {
            JSONObject sd = d.optJSONObject(sub);
            return sd == null ? null : sd.optJSONObject(category);
        }
        return d.optJSONObject(category);
    }

    private List<String> rrTargetOptions(String objType, String sub, String elem, String weap, String category) {
        List<String> out = new ArrayList<>();
        try {
            JSONObject table = rrCategoryTable(objType, sub, category);
            if (table == null) return out;
            JSONObject d = rrData.optJSONObject(objType);
            boolean subtype = "subtype".equals(d.optString("_ui"));
            Iterator<String> it = table.keys();
            while (it.hasNext()) {
                String tmpl = it.next();
                JSONObject info = table.optJSONObject(tmpl);
                if (info == null) continue;
                String name = subtype ? tmpl : tmpl.replace("X", elem).replace("Y", weap);
                String unit = info.optString("unit", "");
                JSONArray vals = info.optJSONArray("values");
                if (vals == null) continue;
                for (int i = 0; i < vals.length(); i++) {
                    out.add(name + "+" + vals.opt(i) + unit);
                }
            }
        } catch (Exception ignored) {}
        return out;
    }

    private String rrDefaultTarget(String objType, String sub, String elem, String weap, String category) {
        try {
            JSONObject table = rrCategoryTable(objType, sub, category);
            if (table == null) return null;
            JSONObject d = rrData.optJSONObject(objType);
            boolean subtype = "subtype".equals(d.optString("_ui"));
            if ("魂友".equals(objType) && "其他".equals(category)) {
                JSONObject pref = table.optJSONObject("能力伤害上限提升");
                JSONArray prefVals = pref == null ? null : pref.optJSONArray("values");
                if (prefVals != null) {
                    for (int i = 0; i < prefVals.length(); i++) {
                        String val = String.valueOf(prefVals.opt(i));
                        if ("9".equals(val) || "9.0".equals(val)) {
                            String name = subtype ? "能力伤害上限提升"
                                    : "能力伤害上限提升".replace("X", elem).replace("Y", weap);
                            return name + "+" + prefVals.opt(i) + pref.optString("unit", "");
                        }
                    }
                }
            }
            Iterator<String> it = table.keys();
            if (!it.hasNext()) return null;
            String tmpl = it.next();
            JSONObject info = table.optJSONObject(tmpl);
            if (info == null) return null;
            JSONArray vals = info.optJSONArray("values");
            if (vals == null || vals.length() == 0) return null;
            String name = subtype ? tmpl : tmpl.replace("X", elem).replace("Y", weap);
            String unit = info.optString("unit", "");
            return name + "+" + vals.opt(vals.length() - 1) + unit;
        } catch (Exception e) {
            return null;
        }
    }

    private void rrRefreshTargetFor(int i, boolean reset) {
        rrRefreshTargetFor(i, reset, null);
    }

    private void rrRefreshTargetFor(int i, boolean reset, String catOverride) {
        if (rrTypeSp == null || rrTargetSp[i] == null) return;
        String objType = rrTypeSp.getSelectedItemPosition() == 1 ? "神器" : "魂友";
        String sub = spinnerText(rrSubSp, "物理");
        String elem = spinnerText(rrElemSp, "炎");
        String weap = spinnerText(rrWeapSp, "剑");
        String cat = catOverride != null ? catOverride : spinnerText(rrCatSp[i], "攻击");
        List<String> opts = rrTargetOptions(objType, sub, elem, weap, cat);
        if (opts.isEmpty()) opts.add("（无可用目标）");
        String prev = null;
        if (!reset && rrTargetSp[i].getAdapter() != null) prev = spinnerText(rrTargetSp[i], null);
        int sel = 0;
        if (prev != null) {
            int idx = opts.indexOf(prev);
            if (idx >= 0) sel = idx;
        } else {
            int defIdx = opts.indexOf(rrDefaultTarget(objType, sub, elem, weap, cat));
            if (defIdx >= 0) sel = defIdx;
        }
        rrTargetSp[i].setAdapter(new SelectAdapter(opts.toArray(new String[0])));
        rrTargetSp[i].setSelection(Math.max(0, Math.min(opts.size() - 1, sel)));
    }

    private void rrRefreshRerollUi(boolean resetTargets) {
        if (rrUpdating || rrTypeSp == null) return;
        rrUpdating = true;
        try {
            boolean summon = rrTypeSp.getSelectedItemPosition() == 1;
            String objType = summon ? "神器" : "魂友";
            boolean enteredSoulFriend = !summon && !"魂友".equals(rrLastObjType);
            rrLastObjType = objType;
            rrSubBox.setVisibility(summon ? View.GONE : View.VISIBLE);
            rrElemBox.setVisibility(summon ? View.VISIBLE : View.GONE);
            rrWeapBox.setVisibility(summon ? View.VISIBLE : View.GONE);
            String[] cats = {"攻击", "防御", "体力", "其他"};
            for (int i = 0; i < 3; i++) {
                int oldSel = Math.max(0, rrCatSp[i].getSelectedItemPosition());
                rrCatSp[i].setAdapter(new SelectAdapter(cats));
                // 魂友默认词条类型「其他」、材料「银书」、目标「能力伤害上限提升+9%」
                rrCatSp[i].setSelection(enteredSoulFriend ? 3 : Math.min(oldSel, cats.length - 1));
                if (enteredSoulFriend) rrTierSp[i].setSelection(1);
                rrRefreshTargetFor(i, resetTargets || enteredSoulFriend,
                        enteredSoulFriend ? "其他" : null);
            }
            applyRerollSlotVisibility();
        } finally {
            rrUpdating = false;
        }
    }

    private void buildPanel() {
        panel = new SwipePanel(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        addThemeApplier(new Runnable() {
            @Override public void run() {
                panel.setBackground(roundedBg(tPanelBg(), 24, 1, tPanelStroke()));
            }
        });
        panel.setElevation(dp(12));
        panel.setClipToOutline(true);
        panel.setPadding(0, 0, 0, 0);

        // 顶部：圆角头像 + 标题 + 刷新/收起（固定不随内容滚动）
        LinearLayout headerRow = new LinearLayout(this);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);
        headerRow.setPadding(dp(18), dp(16), dp(18), dp(12));

        avatarView = new ImageView(this);
        avatarView.setImageResource(R.drawable.butler_avatar);
        avatarView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        avatarView.setClipToOutline(true);
        avatarView.setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dp(15));
            }
        });
        LinearLayout.LayoutParams avLp = new LinearLayout.LayoutParams(dp(52), dp(52));
        avLp.setMargins(0, 0, dp(11), 0);
        headerRow.addView(avatarView, avLp);

        LinearLayout titleCol = new LinearLayout(this);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        titleCol.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = makeTv("华利弗随身管家", 17, C_PRIMARY_DARK);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setSingleLine(true);
        titleCol.addView(title);
        LinearLayout enRow = new LinearLayout(this);
        enRow.setOrientation(LinearLayout.HORIZONTAL);
        enRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView enTitle = makeTv("Valefor's Butler", 10, Color.parseColor("#64748B"));
        enTitle.setTypeface(Typeface.defaultFromStyle(Typeface.ITALIC));
        enTitle.setPadding(0, dp(2), 0, 0);
        enRow.addView(enTitle);
        nightToggleBtn = new ImageButton(this);
        nightToggleBtn.setImageResource(R.drawable.ic_sun);
        nightToggleBtn.setScaleType(ImageView.ScaleType.FIT_CENTER);
        nightToggleBtn.setBackgroundColor(Color.TRANSPARENT);
        nightToggleBtn.setBackground(null);
        nightToggleBtn.setPadding(0, 0, 0, 0);
        nightToggleBtn.setMinimumWidth(0);
        nightToggleBtn.setMinimumHeight(0);
        nightToggleBtn.setContentDescription("切换到夜间模式");
        LinearLayout.LayoutParams moonLp = new LinearLayout.LayoutParams(dp(15), dp(15));
        moonLp.setMargins(dp(4), dp(2), 0, 0);
        nightToggleBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { toggleNightMode(); }
        });
        enRow.addView(nightToggleBtn, moonLp);
        titleCol.addView(enRow);
        TextView subtitle = makeTv("团体战 · 关卡连战 · Crave Saga", 9, Color.parseColor("#94A3B8"));
        subtitle.setPadding(0, dp(2), 0, 0);
        subtitle.setSingleLine(true);
        titleCol.addView(subtitle);
        headerRow.addView(titleCol, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        LinearLayout headerRight = new LinearLayout(this);
        headerRight.setOrientation(LinearLayout.VERTICAL);
        headerRight.setGravity(Gravity.END);
        LinearLayout headerBtns = new LinearLayout(this);
        headerBtns.setOrientation(LinearLayout.HORIZONTAL);
        headerBtns.setGravity(Gravity.CENTER_VERTICAL);

        ImageButton refresh = new ImageButton(this);
        refresh.setImageResource(R.drawable.ic_refresh);
        refresh.setScaleType(ImageView.ScaleType.FIT_CENTER);
        addThemeApplier(new Runnable() {
            @Override public void run() {
                refresh.setBackground(ghostPillBg());
                refresh.setColorFilter(nightMode ? Color.parseColor("#CBD5E1") : Color.parseColor("#334155"));
            }
        });
        refresh.setBackgroundTintList(null);
        refresh.setPadding(dp(8), dp(8), dp(8), dp(8));
        refresh.setContentDescription("刷新游戏页");
        refresh.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { reloadGamePage(); }
        });
        LinearLayout.LayoutParams refLp = new LinearLayout.LayoutParams(dp(38), dp(38));
        refLp.setMargins(0, 0, dp(7), 0);
        headerBtns.addView(refresh, refLp);

        Button hide = makeGhostBtn("收起");
        hide.setTextSize(11);
        hide.setMinHeight(dp(38));
        hide.setMinimumHeight(dp(38));
        hide.setPadding(dp(14), 0, dp(14), 0);
        addThemeApplier(new Runnable() {
            @Override public void run() {
                hide.setBackground(ghostPillBg());
                hide.setTextColor(tGhostText());
            }
        });
        hide.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { collapsePanel(); }
        });
        headerBtns.addView(hide);
        headerRight.addView(headerBtns);
        headerRow.addView(headerRight);
        panel.addView(headerRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        View headerLine = new View(this);
        addThemeApplier(new Runnable() {
            @Override public void run() {
                headerLine.setBackgroundColor(tHeaderLine());
            }
        });
        panel.addView(headerLine, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));

        // 主内容放进纵向滚动区，日志区始终保留固定高度，可以往下滑查看
        panelBody = new FrameLayout(this);
        panelScroll = new ScrollView(this);
        panelScroll.setVerticalScrollBarEnabled(true);
        panelScroll.setScrollbarFadingEnabled(false);
        panelScroll.setScrollBarStyle(View.SCROLLBARS_INSIDE_INSET);
        panelScroll.setClipToPadding(false);
        panelScroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(18), dp(14), dp(18), dp(20));
        panelScroll.addView(content, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        panelBody.addView(panelScroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        panel.addView(panelBody, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        homeBlock = new LinearLayout(this);
        homeBlock.setOrientation(LinearLayout.VERTICAL);
        content.addView(homeBlock, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // 主界面顶部只保留「状态」与「当前界面」两块信息，其余统计移入对应功能页
        LinearLayout statRow = new LinearLayout(this);
        statRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams statRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        statRowLp.setMargins(0, 0, 0, dp(16));
        homeBlock.addView(statRow, statRowLp);

        LinearLayout statusValRow = new LinearLayout(this);
        statusValRow.setOrientation(LinearLayout.HORIZONTAL);
        statusValRow.setGravity(Gravity.CENTER_VERTICAL);
        statusDot = new View(this);
        statusDot.setBackground(ovalBg(COLOR_IDLE));
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(8), dp(8));
        dotLp.setMargins(0, 0, dp(6), 0);
        statusValRow.addView(statusDot, dotLp);
        statusStateTv = makeTv("待机", 13, Color.parseColor("#334155"));
        statusStateTv.setTypeface(Typeface.DEFAULT_BOLD);
        statusStateTv.setSingleLine(true);
        statusValRow.addView(statusStateTv);

        screenValueTv = makeTv("-", 13, C_TEXT);
        screenValueTv.setTypeface(Typeface.DEFAULT_BOLD);
        screenValueTv.setSingleLine(true);
        screenValueTv.setEllipsize(android.text.TextUtils.TruncateAt.END);
        roundValueTv = makeTv("0", 13, C_TEXT);
        roundValueTv.setTypeface(Typeface.DEFAULT_BOLD);
        roundValueTv.setSingleLine(true);

        LinearLayout cardStatus = makeStatCard("状态", statusValRow);
        cardScreen = makeStatCard("当前界面", screenValueTv);
        cardRound = makeStatCard("轮次", roundValueTv);
        drinkStatTv = makeTv("活动 0 · 普通 0", 11, C_TEXT);
        drinkStatTv.setTypeface(Typeface.DEFAULT_BOLD);
        drinkStatTv.setSingleLine(true);
        cardDrink = makeStatCard("吃药统计", drinkStatTv, "重置", new Runnable() {
            @Override public void run() { resetDrinkStats(); }
        });
        cardDrink.setVisibility(View.GONE);
        LinearLayout.LayoutParams c0 = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        c0.setMargins(0, 0, dp(4), 0);
        statRow.addView(cardStatus, c0);
        LinearLayout.LayoutParams c1 = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        c1.setMargins(dp(4), 0, 0, 0);
        statRow.addView(cardScreen, c1);
        updateDrinkStatsViews();

        mvpCard = makeMvpStatsCard();
        updateMvpStatsViews(0, 0, 0);

        // 运行中回到首页时的快捷返回条
        homeRunningBar = new LinearLayout(this);
        homeRunningBar.setOrientation(LinearLayout.HORIZONTAL);
        homeRunningBar.setGravity(Gravity.CENTER_VERTICAL);
        homeRunningBar.setBackground(roundedBg(Color.parseColor("#172554"), 14, 1, Color.parseColor("#D9AB5C")));
        homeRunningBar.setPadding(dp(12), dp(9), dp(10), dp(9));
        homeRunningBar.setVisibility(View.GONE);
        View runDot = new View(this);
        runDot.setBackground(ovalBg(Color.parseColor("#4ADE80")));
        LinearLayout.LayoutParams runDotLp = new LinearLayout.LayoutParams(dp(7), dp(7));
        runDotLp.setMargins(0, 0, dp(8), 0);
        homeRunningBar.addView(runDot, runDotLp);
        TextView runTv = makeTv("脚本运行中", 11, Color.parseColor("#E6EDF7"));
        runTv.setTypeface(Typeface.DEFAULT_BOLD);
        homeRunningBar.addView(runTv, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        Button backToTask = makeGhostBtn("返回任务");
        backToTask.setTextSize(10);
        backToTask.setMinHeight(dp(30));
        backToTask.setMinimumHeight(dp(30));
        backToTask.setPadding(dp(11), 0, dp(11), 0);
        backToTask.setBackground(roundedBg(Color.parseColor("#24324A"), 999, 1, Color.parseColor("#D9AB5C")));
        backToTask.setTextColor(Color.parseColor("#F4D08A"));
        backToTask.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { openModePage(currentModePos); }
        });
        homeRunningBar.addView(backToTask);
        LinearLayout.LayoutParams runLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        runLp.setMargins(0, 0, 0, dp(12));
        homeBlock.addView(homeRunningBar, runLp);

        // 运行模式标题 + 服务器切换入口
        LinearLayout modeHead = new LinearLayout(this);
        modeHead.setOrientation(LinearLayout.HORIZONTAL);
        modeHead.setGravity(Gravity.CENTER_VERTICAL);
        View modeBar = new View(this);
        modeBar.setBackground(roundedBg(C_PRIMARY, 2, 0, Color.TRANSPARENT));
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(dp(3), dp(14));
        barLp.setMargins(0, 0, dp(7), 0);
        modeHead.addView(modeBar, barLp);
        TextView modeLabel = makeTv("选择脚本", 12, C_TEXT);
        modeLabel.setTypeface(Typeface.DEFAULT_BOLD);
        modeHead.addView(modeLabel, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        serverTag = makeTv("日服 • 点击更换服务器", 10, C_PRIMARY_DARK);
        serverTag.setTypeface(Typeface.DEFAULT_BOLD);
        serverTag.setPadding(dp(10), dp(6), dp(10), dp(6));
        serverTag.setSingleLine(true);
        addThemeApplier(new Runnable() {
            @Override public void run() {
                serverTag.setBackground(roundedBg(tInputBg(), 999, 1,
                        nightMode ? Color.parseColor("#1E40AF") : Color.parseColor("#BFDBFE")));
            }
        });
        serverTag.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { showServerSwitchDialog(); }
        });
        modeHead.addView(serverTag);

        ImageButton gear = new ImageButton(this);
        settingsBtn = gear;
        gear.setImageResource(R.drawable.ic_settings);
        gear.setScaleType(ImageView.ScaleType.FIT_CENTER);
        gear.setPadding(dp(7), dp(7), dp(7), dp(7));
        gear.setContentDescription("设置");
        gear.setBackgroundTintList(null);
        addThemeApplier(new Runnable() {
            @Override public void run() {
                gear.setBackground(ghostPillBg());
                gear.setColorFilter(nightMode ? Color.parseColor("#CBD5E1") : Color.parseColor("#475569"));
            }
        });
        gear.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { showSettingsDialog(); }
        });
        LinearLayout.LayoutParams gearLp = new LinearLayout.LayoutParams(dp(32), dp(32));
        gearLp.setMargins(dp(7), 0, 0, 0);
        modeHead.addView(gear, gearLp);
        homeBlock.addView(modeHead);
        updateServerTag();

        // 选择脚本：团体战/共斗、无限池/降临战、关卡连战、能力锻造
        LinearLayout scriptGrid = buildFunctionGrid(new int[]{0, 3, 1, 2, 7}, 2);
        LinearLayout.LayoutParams scriptGridLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        scriptGridLp.setMargins(0, dp(10), 0, 0);
        homeBlock.addView(scriptGrid, scriptGridLp);

        TextView toolLabel = makeTv("工具箱", 11, tTextSub());
        toolLabel.setTypeface(Typeface.DEFAULT_BOLD);
        toolLabel.setPadding(dp(2), dp(16), 0, dp(7));
        homeBlock.addView(toolLabel);
        LinearLayout toolGrid = buildFunctionGrid(new int[]{4, 5, 6}, 2);
        homeBlock.addView(toolGrid, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // 独立功能页：只放当前功能配置、掉线重连和启动/停止
        modePage = new LinearLayout(this);
        modePage.setOrientation(LinearLayout.VERTICAL);
        modePage.setVisibility(View.GONE);
        content.addView(modePage, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout pageHead = new LinearLayout(this);
        pageHead.setOrientation(LinearLayout.HORIZONTAL);
        pageHead.setGravity(Gravity.CENTER_VERTICAL);
        Button pageBack = makeGhostBtn("‹ 返回");
        pageBack.setTextSize(11);
        pageBack.setMinHeight(dp(34));
        pageBack.setMinimumHeight(dp(34));
        pageBack.setPadding(dp(13), 0, dp(13), 0);
        addThemeApplier(new Runnable() {
            @Override public void run() {
                pageBack.setBackground(ghostPillBg());
                pageBack.setTextColor(tGhostText());
            }
        });
        pageBack.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { closeModePage(); }
        });
        pageHead.addView(pageBack);
        modePageTitle = makeTv("", 16, tTextPrimary());
        modePageTitle.setTypeface(Typeface.DEFAULT_BOLD);
        modePageTitle.setPadding(dp(12), 0, 0, 0);
        pageHead.addView(modePageTitle, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        modePage.addView(pageHead);

        // 合并面板的二级选项卡：直接切换，不再进第三级页面
        modeTabsWrap = new LinearLayout(this);
        modeTabsWrap.setOrientation(LinearLayout.VERTICAL);
        modeTabsWrap.setVisibility(View.GONE);

        raidTabsRow = new LinearLayout(this);
        raidTabsRow.setOrientation(LinearLayout.HORIZONTAL);
        raidTabSupport = makeChipBtn("团体战支援", 11);
        raidTabSelfhost = makeChipBtn("团体战自发", 11);
        raidTabSupport.setAllCaps(false);
        raidTabSelfhost.setAllCaps(false);
        raidTabSupport.setGravity(Gravity.CENTER);
        raidTabSelfhost.setGravity(Gravity.CENTER);
        raidTabSupport.setMinHeight(dp(42));
        raidTabSupport.setMinimumHeight(dp(42));
        raidTabSelfhost.setMinHeight(dp(42));
        raidTabSelfhost.setMinimumHeight(dp(42));
        raidTabSupport.setPadding(dp(8), 0, dp(8), 0);
        raidTabSelfhost.setPadding(dp(8), 0, dp(8), 0);
        raidTabSupport.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { switchModeTab(0); }
        });
        raidTabSelfhost.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { switchModeTab(1); }
        });
        LinearLayout.LayoutParams rtl0 = new LinearLayout.LayoutParams(0, dp(42), 1f);
        rtl0.setMargins(0, 0, dp(4), 0);
        LinearLayout.LayoutParams rtl1 = new LinearLayout.LayoutParams(0, dp(42), 1f);
        rtl1.setMargins(dp(4), 0, 0, 0);
        raidTabsRow.addView(raidTabSupport, rtl0);
        raidTabsRow.addView(raidTabSelfhost, rtl1);
        modeTabsWrap.addView(raidTabsRow);

        poolTabsRow = new LinearLayout(this);
        poolTabsRow.setOrientation(LinearLayout.HORIZONTAL);
        poolTabsRow.setVisibility(View.GONE);
        poolTabSelfhost = makeChipBtn("无限池自发", 11);
        poolTabSupport = makeChipBtn("无限池支援", 11);
        poolTabBox = makeChipBtn("自动抽Box", 11);
        poolTabSelfhost.setAllCaps(false);
        poolTabSupport.setAllCaps(false);
        poolTabBox.setAllCaps(false);
        poolTabSelfhost.setGravity(Gravity.CENTER);
        poolTabSupport.setGravity(Gravity.CENTER);
        poolTabBox.setGravity(Gravity.CENTER);
        poolTabSelfhost.setMinHeight(dp(42));
        poolTabSelfhost.setMinimumHeight(dp(42));
        poolTabSupport.setMinHeight(dp(42));
        poolTabSupport.setMinimumHeight(dp(42));
        poolTabBox.setMinHeight(dp(42));
        poolTabBox.setMinimumHeight(dp(42));
        poolTabSelfhost.setPadding(dp(4), 0, dp(4), 0);
        poolTabSupport.setPadding(dp(4), 0, dp(4), 0);
        poolTabBox.setPadding(dp(4), 0, dp(4), 0);
        poolTabSelfhost.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { switchModeTab(4); }
        });
        poolTabSupport.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { switchModeTab(5); }
        });
        poolTabBox.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { switchModeTab(6); }
        });
        LinearLayout.LayoutParams ptl0 = new LinearLayout.LayoutParams(0, dp(42), 1f);
        ptl0.setMargins(0, 0, dp(3), 0);
        LinearLayout.LayoutParams ptl1 = new LinearLayout.LayoutParams(0, dp(42), 1f);
        ptl1.setMargins(dp(3), 0, dp(3), 0);
        LinearLayout.LayoutParams ptl2 = new LinearLayout.LayoutParams(0, dp(42), 1f);
        ptl2.setMargins(dp(3), 0, 0, 0);
        poolTabsRow.addView(poolTabSelfhost, ptl0);
        poolTabsRow.addView(poolTabSupport, ptl1);
        poolTabsRow.addView(poolTabBox, ptl2);
        modeTabsWrap.addView(poolTabsRow);

        LinearLayout.LayoutParams tabsLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tabsLp.setMargins(0, dp(10), 0, 0);
        modePage.addView(modeTabsWrap, tabsLp);

        // 统计卡片随功能页显示：轮次用于关卡连战/能力锻造，吃药统计与本轮统计用于团体战/共斗、无限池/降临战
        LinearLayout modeStatsWrap = new LinearLayout(this);
        modeStatsWrap.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams modeStatsLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        modeStatsLp.setMargins(0, dp(10), 0, 0);
        modePage.addView(modeStatsWrap, modeStatsLp);
        LinearLayout.LayoutParams roundLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        modeStatsWrap.addView(cardRound, roundLp);
        LinearLayout.LayoutParams drinkLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        drinkLp.setMargins(0, 0, 0, dp(8));
        modeStatsWrap.addView(cardDrink, drinkLp);
        LinearLayout.LayoutParams mvpLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        modeStatsWrap.addView(mvpCard, mvpLp);

        // 配置卡片：各功能配置（模式由首页卡片决定）
        configCard = new LinearLayout(this);
        configCard.setOrientation(LinearLayout.VERTICAL);
        addThemeApplier(new Runnable() {
            @Override public void run() {
                configCard.setBackground(roundedBg(tSurface(), 18, 1, tSurfaceStroke()));
            }
        });
        configCard.setPadding(dp(12), dp(12), dp(12), dp(12));
        LinearLayout.LayoutParams configLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        configLp.setMargins(0, dp(10), 0, 0);
        modePage.addView(configCard, configLp);

        // 团体战支援 / 自主配置共用的筛选记忆
        loadTeamFilterPrefs();

        // 团体战支援配置：玩家自行筛选 / 脚本筛选（带 BOSS 头像）
        supportBox = buildSupportBox();
        configCard.addView(supportBox);

        // 团体战自发配置：BOSS 头像单选 + 难度单选（不再用下拉框）
        selfhostBox = new LinearLayout(this);
        selfhostBox.setOrientation(LinearLayout.VERTICAL);
        selfhostBox.setPadding(0, dp(12), 0, 0);
        selfhostBox.setVisibility(View.GONE);
        TextView selfBossLabel = makeTv("目标 BOSS（单选）", 10, C_SUBTEXT);
        selfBossLabel.setTypeface(Typeface.DEFAULT_BOLD);
        selfhostBox.addView(selfBossLabel);
        for (int i = 0; i < 12; i++) selfBossCards[i] = null;
        LinearLayout selfBossGrid = buildBossGrid(false, null, selfBossSel, selfBossCards, selfBossLabels);
        selfhostBox.addView(selfBossGrid);
        TextView selfDiffLabel = makeTv("难度（单选）", 10, C_SUBTEXT);
        selfDiffLabel.setTypeface(Typeface.DEFAULT_BOLD);
        selfDiffLabel.setPadding(0, dp(10), 0, dp(4));
        selfhostBox.addView(selfDiffLabel);
        LinearLayout selfDiffGrid = new LinearLayout(this);
        selfDiffGrid.setOrientation(LinearLayout.VERTICAL);
        for (int r = 0; r < 2; r++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < 3; c++) {
                final int idx = r * 3 + c;
                Button chip = makeChipBtn(DIFF_NAMES[idx], 10);
                styleChip(chip, idx == selfDiffIdx);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(36), 1f);
                lp.setMargins(c == 0 ? 0 : dp(3), dp(3), c == 2 ? 0 : dp(3), dp(3));
                chip.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        selfDiffIdx = idx;
                        refreshSelfDiffUi();
                        saveTeamFilterPrefs();
                    }
                });
                selfDiffBtns[idx] = chip;
                row.addView(chip, lp);
            }
            selfDiffGrid.addView(row);
        }
        selfhostBox.addView(selfDiffGrid);
        TextView tip2 = makeTv("自动发救援；体力/挑战次数不足即停，不喝药。", 10, Color.parseColor("#94A3B8"));
        tip2.setPadding(0, dp(8), 0, 0);
        selfhostBox.addView(tip2);
        configCard.addView(selfhostBox);

        // 关卡连战配置
        questBox = new LinearLayout(this);
        questBox.setOrientation(LinearLayout.VERTICAL);
        questBox.setPadding(0, dp(12), 0, 0);
        questBox.setVisibility(View.GONE);
        TextView questTip = makeTv("请先把游戏停在关卡编队页或出击确认弹窗。\n自动选当前最高可打倍率（最高 ×6），不使用体力药，不打原神石。", 10, C_SUBTEXT);
        questTip.setLineSpacing(0, 1.25f);
        questBox.addView(questTip);
        configCard.addView(questBox);

        // 能力锻造配置
        rerollBox = buildRerollBox();
        rerollBox.setVisibility(View.GONE);
        configCard.addView(rerollBox);

        // 无限池/降临战配置（纯节点/接口，不含图片检索）
        poolSelfhostBox = buildPoolSelfhostBox();
        poolSelfhostBox.setVisibility(View.GONE);
        configCard.addView(poolSelfhostBox);
        poolSupportBox = buildPoolSupportBox();
        poolSupportBox.setVisibility(View.GONE);
        configCard.addView(poolSupportBox);
        poolAutoBoxBox = buildPoolAutoBoxBox();
        poolAutoBoxBox.setVisibility(View.GONE);
        configCard.addView(poolAutoBoxBox);
        dailyBox = buildDailyBox();
        dailyBox.setVisibility(View.GONE);
        configCard.addView(dailyBox);

        // 掉线重连：跟随团体战/共斗页面（支持、自发）
        reconnectRow = buildReconnectToggleRow();
        LinearLayout.LayoutParams reconnectLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        reconnectLp.setMargins(0, dp(10), 0, 0);
        modePage.addView(reconnectRow, reconnectLp);

        // 开始/停止
        LinearLayout actionRow = new LinearLayout(this);
        actionRow.setOrientation(LinearLayout.HORIZONTAL);
        btnStart = makeBtn("▶ 启动", COLOR_START);
        btnStop = makeBtn("■ 停止", COLOR_STOP);
        btnStart.setTextSize(15);
        btnStop.setTextSize(15);
        btnStart.setMinHeight(dp(46));
        btnStart.setMinimumHeight(dp(46));
        btnStop.setMinHeight(dp(46));
        btnStop.setMinimumHeight(dp(46));
        btnStart.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (scriptRunning) return;
                onStartClicked();
            }
        });
        btnStop.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (!scriptRunning) return;
                clearSavedTaskForReconnect();
                sendCommand("stop", null, null);
                appendLog("WARN", "已请求停止");
                updateRunControls(false);
            }
        });
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, dp(46), 1f);
        blp.setMargins(0, dp(14), dp(5), 0);
        actionRow.addView(btnStart, blp);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0, dp(46), 1f);
        slp.setMargins(dp(5), dp(14), 0, 0);
        actionRow.addView(btnStop, slp);
        modePage.addView(actionRow);
        updateRunControls(false);
        refreshModeVisibility();
        styleHomeTiles();

        // 原生资源缓存卡片（点击选择战斗/RAID 或全量）
        cacheCard = new LinearLayout(this);
        cacheCard.setOrientation(LinearLayout.HORIZONTAL);
        cacheCard.setGravity(Gravity.CENTER_VERTICAL);
        cacheCard.setBackground(cacheCardBg());
        cacheCard.setPadding(dp(12), dp(12), dp(10), dp(12));
        cacheCard.setClickable(true);
        cacheCard.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { showCacheScopeDialog(); }
        });

        ImageView cacheIcon = new ImageView(this);
        cacheIconView = cacheIcon;
        cacheIcon.setImageResource(R.drawable.ic_download);
        cacheIcon.setPadding(dp(8), dp(8), dp(8), dp(8));
        addThemeApplier(new Runnable() {
            @Override public void run() {
                applyCacheTheme();
            }
        });
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(36), dp(36));
        iconLp.setMargins(0, 0, dp(11), 0);
        cacheCard.addView(cacheIcon, iconLp);

        LinearLayout cacheTextCol = new LinearLayout(this);
        cacheTextCol.setOrientation(LinearLayout.VERTICAL);
        cacheTitleTv = makeTv("缓存游戏资源", 12, C_TEXT);
        cacheTitleTv.setTypeface(Typeface.DEFAULT_BOLD);
        cacheTitleTv.setSingleLine(true);
        cacheTextCol.addView(cacheTitleTv);
        cacheSubTv = makeTv("读取游戏资源清单 · 战斗 / 全量可选", 10, C_SUBTEXT);
        cacheSubTv.setPadding(0, dp(2), 0, 0);
        cacheSubTv.setSingleLine(true);
        cacheSubTv.setEllipsize(android.text.TextUtils.TruncateAt.END);
        cacheTextCol.addView(cacheSubTv);
        cacheProgress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        cacheProgress.setMax(100);
        cacheProgress.setProgress(0);
        cacheProgress.setProgressTintList(ColorStateList.valueOf(C_PRIMARY));
        cacheProgress.setProgressBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#DBEAFE")));
        cacheProgress.setPadding(0, 0, 0, 0);
        cacheProgress.setMinimumHeight(0);
        cacheProgress.setMinimumWidth(0);
        cacheProgress.setVisibility(View.GONE);
        LinearLayout.LayoutParams cpLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(6));
        cpLp.setMargins(0, dp(6), 0, 0);
        cacheTextCol.addView(cacheProgress, cpLp);
        cacheCard.addView(cacheTextCol, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView cacheArrow = makeTv("›", 20, Color.parseColor("#94A3B8"));
        cacheArrowTv = cacheArrow;
        cacheArrow.setPadding(dp(6), 0, dp(2), 0);
        cacheArrow.setGravity(Gravity.CENTER);
        cacheCard.addView(cacheArrow);
        // 缓存入口已移到右上角齿轮设置窗口里，不再占主面板位置
        cacheExecutor.execute(new Runnable() {
            @Override public void run() { refreshCacheSizeAsync(); }
        });

        // 运行日志标题
        LinearLayout logHead = new LinearLayout(this);
        logHead.setOrientation(LinearLayout.HORIZONTAL);
        logHead.setGravity(Gravity.CENTER_VERTICAL);
        View logDot = new View(this);
        addThemeApplier(new Runnable() {
            @Override public void run() {
                logDot.setBackground(ovalBg(tAccent()));
            }
        });
        LinearLayout.LayoutParams ldLp = new LinearLayout.LayoutParams(dp(6), dp(6));
        ldLp.setMargins(0, 0, dp(6), 0);
        logHead.addView(logDot, ldLp);
        TextView logTitle = makeTv("运行日志", 12, C_TEXT);
        logTitle.setTypeface(Typeface.DEFAULT_BOLD);
        logHead.addView(logTitle, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final TextView[] liveHolder = new TextView[1];
        TextView liveTag = makeTv("● 实时", 9, Color.parseColor("#047857"));
        liveHolder[0] = liveTag;
        liveTag.setBackground(roundedBg(Color.parseColor("#ECFDF5"), 999, 0, Color.TRANSPARENT));
        liveTag.setPadding(dp(7), dp(3), dp(7), dp(3));
        addThemeApplier(new Runnable() {
            @Override public void run() {
                if (liveHolder[0] == null) return;
                liveHolder[0].setBackground(roundedBg(
                        nightMode ? Color.parseColor("#052E1F") : Color.parseColor("#ECFDF5"),
                        999, 0, Color.TRANSPARENT));
                liveHolder[0].setTextColor(nightMode ? Color.parseColor("#6EE7B7") : Color.parseColor("#047857"));
            }
        });
        logHead.addView(liveTag);
        Button clearLog = makeGhostBtn("清空");
        clearLog.setTextSize(10);
        clearLog.setMinHeight(dp(28));
        clearLog.setMinimumHeight(dp(28));
        clearLog.setPadding(dp(10), 0, dp(10), 0);
        addThemeApplier(new Runnable() {
            @Override public void run() {
                clearLog.setBackground(ghostPillBg());
                clearLog.setTextColor(tTextSub());
            }
        });
        clearLog.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (logText != null) logText.setText("");
                logLineCount = 0;
            }
        });
        LinearLayout.LayoutParams clLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clLp.setMargins(dp(8), 0, 0, 0);
        logHead.addView(clearLog, clLp);
        LinearLayout.LayoutParams lhLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lhLp.setMargins(0, dp(18), 0, dp(8));
        content.addView(logHead, lhLp);

        logScroll = new ScrollView(this);
        logScroll.setPadding(dp(12), dp(11), dp(12), dp(11));
        logScroll.setVerticalScrollBarEnabled(true);
        logScroll.setScrollbarFadingEnabled(false);
        logScroll.setNestedScrollingEnabled(true);
        View.OnTouchListener logTouch = new View.OnTouchListener() {
            @Override public boolean onTouch(View v, MotionEvent event) {
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    try { if (v.getParent() != null) v.getParent().requestDisallowInterceptTouchEvent(true); } catch (Exception ignored) {}
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    try { if (v.getParent() != null) v.getParent().requestDisallowInterceptTouchEvent(false); } catch (Exception ignored) {}
                }
                return false;
            }
        };
        logScroll.setOnTouchListener(logTouch);
        logText = new TextView(this);
        logText.setTextSize(10);
        logText.setTypeface(Typeface.MONOSPACE);
        logText.setLineSpacing(dp(2), 1.25f);
        logText.setOnTouchListener(logTouch);
        addThemeApplier(new Runnable() {
            @Override public void run() {
                logScroll.setBackground(roundedBg(tLogBg(), 16, 1, tLogStroke()));
                logText.setTextColor(tLogText());
            }
        });
        logScroll.addView(logText);
        LinearLayout.LayoutParams logLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(210));
        logLp.setMargins(0, 0, 0, 0);
        content.addView(logScroll, logLp);
    }

    private static final String[] FUNCTION_TILE_LABELS = {
            "团体战/共斗", "关卡连战", "能力锻造", "无限池/降临战", "检视当前队伍", "账号管理", "游戏百科", "自动日常"
    };
    private static final String[] FUNCTION_TILE_SUBS = {
            "RAID / CO-OP", "QUEST LOOP", "ABILITY FORGE", "POOL / DESCENT", "TEAM INSPECT", "ACCOUNTS", "GAME WIKI", "DAILY AUTO"
    };
    private static final int[] FUNCTION_TILE_ICONS = {
            R.drawable.ic_valefor_raid,
            R.drawable.ic_valefor_quest,
            R.drawable.ic_valefor_forge,
            R.drawable.ic_valefor_pool,
            R.drawable.ic_valefor_inspect,
            R.drawable.ic_valefor_account,
            R.drawable.ic_valefor_wiki,
            R.drawable.ic_valefor_daily
    };
    private static final int[] FUNCTION_TILE_ICONS_DAY = {
            R.drawable.ic_valefor_raid_day,
            R.drawable.ic_valefor_quest_day,
            R.drawable.ic_valefor_forge_day,
            R.drawable.ic_valefor_pool_day,
            R.drawable.ic_valefor_inspect_day,
            R.drawable.ic_valefor_account_day,
            R.drawable.ic_valefor_wiki_day,
            R.drawable.ic_valefor_daily_day
    };

    private LinearLayout buildFunctionGrid(int[] ids, int columns) {
        LinearLayout grid = new LinearLayout(this);
        grid.setOrientation(LinearLayout.VERTICAL);
        for (int start = 0; start < ids.length; start += columns) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < columns; c++) {
                int idx = start + c;
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                lp.setMargins(c == 0 ? 0 : dp(5), 0, c == columns - 1 ? 0 : dp(5), dp(9));
                if (idx < ids.length) {
                    row.addView(makeFunctionTile(ids[idx]), lp);
                } else {
                    View spacer = new View(this);
                    row.addView(spacer, lp);
                }
            }
            grid.addView(row);
        }
        return grid;
    }

    private LinearLayout makeFunctionTile(final int id) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setPadding(dp(8), dp(11), dp(8), dp(10));
        card.setClickable(true);
        card.setFocusable(true);

        ImageView icon = new ImageView(this);
        icon.setImageResource(nightMode ? FUNCTION_TILE_ICONS[id] : FUNCTION_TILE_ICONS_DAY[id]);
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        icon.setAdjustViewBounds(true);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(dp(30), dp(30));
        card.addView(icon, ilp);

        TextView label = makeTv(FUNCTION_TILE_LABELS[id], 12,
                nightMode ? Color.parseColor("#F1F5FB") : Color.parseColor("#1E293B"));
        label.setTypeface(Typeface.DEFAULT_BOLD);
        label.setGravity(Gravity.CENTER);
        label.setSingleLine(true);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.setMargins(0, dp(6), 0, 0);
        card.addView(label, tlp);

        TextView sub = makeTv(FUNCTION_TILE_SUBS[id], 8,
                nightMode ? Color.parseColor("#8FA3BF") : Color.parseColor("#7A8BA3"));
        sub.setTypeface(Typeface.DEFAULT_BOLD);
        sub.setGravity(Gravity.CENTER);
        sub.setSingleLine(true);
        sub.setLetterSpacing(0.08f);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.setMargins(0, dp(2), 0, 0);
        card.addView(sub, slp);

        homeTileCards.put(id, card);
        homeTileIcons.put(id, icon);
        homeTileLabels.put(id, label);
        homeTileSubs.put(id, sub);
        card.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (id == 0) {
                    int target = (currentModePos == 0 || currentModePos == 1) ? currentModePos : 0;
                    openModePage(target);
                } else if (id == 1) {
                    openModePage(2);
                } else if (id == 2) {
                    openModePage(3);
                } else if (id == 3) {
                    int target = (currentModePos == 4 || currentModePos == 5 || currentModePos == 6) ? currentModePos : 4;
                    openModePage(target);
                } else if (id == 4) {
                    openTeamInspectPage();
                } else if (id == 6) {
                    openGameWikiPage();
                } else if (id == 7) {
                    openModePage(7);
                } else {
                    openAccountManagerPage();
                }
            }
        });
        return card;
    }

    private void styleHomeTiles() {
        // 主界面功能卡片只作为入口，不再显示黄色选中高亮；页内二级选项卡保留选中态
        for (Map.Entry<Integer, LinearLayout> e : homeTileCards.entrySet()) {
            int id = e.getKey();
            LinearLayout card = e.getValue();
            if (card == null) continue;
            int bg = nightMode ? Color.parseColor("#182235") : Color.parseColor("#FFFFFF");
            int pressed = nightMode ? Color.parseColor("#22304A") : Color.parseColor("#F1F5F9");
            int stroke = nightMode ? Color.parseColor("#33455F") : Color.parseColor("#DCE5F2");
            StateListDrawable sd = new StateListDrawable();
            sd.addState(new int[]{android.R.attr.state_pressed},
                    roundedBg(pressed, 16, 1, stroke));
            sd.addState(new int[]{}, roundedBg(bg, 16, 1, stroke));
            card.setBackground(sd);
            card.setElevation(dp(nightMode ? 1 : 0));
            TextView label = homeTileLabels.get(id);
            if (label != null) {
                label.setTextColor(nightMode ? Color.parseColor("#F1F5FB") : Color.parseColor("#1E293B"));
            }
            TextView sub = homeTileSubs.get(id);
            if (sub != null) {
                sub.setTextColor(nightMode ? Color.parseColor("#8FA3BF") : Color.parseColor("#7A8BA3"));
            }
            ImageView icon = homeTileIcons.get(id);
            if (icon != null) {
                icon.setImageResource(nightMode ? FUNCTION_TILE_ICONS[id] : FUNCTION_TILE_ICONS_DAY[id]);
                icon.setAlpha(0.94f);
            }
        }
    }

    private void openModePage(int pos) {
        if (pos < 0 || pos > 7) return;
        if (scriptRunning && pos != currentModePos) {
            Toast.makeText(this, "当前脚本运行中，请先停止再切换功能", Toast.LENGTH_SHORT).show();
            return;
        }
        currentModePos = pos;
        if (modePageTitle != null) modePageTitle.setText(modeTitleFor(pos));
        refreshModeVisibility();
        if (homeBlock != null) homeBlock.setVisibility(View.GONE);
        if (modePage != null) modePage.setVisibility(View.VISIBLE);
        if (panelScroll != null) panelScroll.scrollTo(0, 0);
        scrollLogToBottom();
        updateHomeRunningBar();
        styleHomeTiles();
    }

    private void switchModeTab(int pos) {
        if (pos < 0 || pos > 7) return;
        if (scriptRunning && pos != currentModePos) {
            Toast.makeText(this, "当前脚本运行中，请先停止再切换功能", Toast.LENGTH_SHORT).show();
            return;
        }
        if (pos == currentModePos) return;
        currentModePos = pos;
        if (modePageTitle != null) modePageTitle.setText(modeTitleFor(pos));
        refreshModeVisibility();
        if (panelScroll != null) panelScroll.scrollTo(0, 0);
        scrollLogToBottom();
        styleHomeTiles();
    }

    private void closeModePage() {
        if (modePage != null) modePage.setVisibility(View.GONE);
        if (homeBlock != null) homeBlock.setVisibility(View.VISIBLE);
        refreshModeVisibility();
        if (panelScroll != null) panelScroll.scrollTo(0, 0);
        updateHomeRunningBar();
        styleHomeTiles();
    }

    private void refreshSelfDiffUi() {
        for (int i = 0; i < selfDiffBtns.length; i++) {
            styleChip(selfDiffBtns[i], i == selfDiffIdx);
        }
    }
    private void onStartClicked() {
        int modePos = currentModePos;
        try {
            JSONObject cfg = new JSONObject();
            String mode = "";
            if (modePos == 0) {
                mode = "support";
                cfg.put("manualFilter", supportManual);
                if (!supportManual) {
                    org.json.JSONArray diffs = new org.json.JSONArray();
                    for (int i = 0; i < DIFF_KEYS.length; i++) {
                        if (supDiffOn[i]) diffs.put(DIFF_KEYS[i]);
                    }
                    if (diffs.length() == 0) {
                        Toast.makeText(this, "至少勾选一个难度", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    org.json.JSONArray bossIds = new org.json.JSONArray();
                    int bossCount = 0;
                    for (int i = 0; i < BOSS_IDS.length; i++) {
                        if (supBossOn[i]) {
                            bossIds.put(BOSS_IDS[i]);
                            bossCount++;
                        }
                    }
                    if (bossCount == 0) {
                        Toast.makeText(this, "至少勾选一个 BOSS", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    JSONObject filter = new JSONObject();
                    filter.put("difficulties", diffs);
                    filter.put("allBosses", bossCount == BOSS_IDS.length);
                    if (bossCount < BOSS_IDS.length) filter.put("bossIds", bossIds);
                    cfg.put("filter", filter);
                }
                int maxPeople;
                boolean noLimit = cbNoPeopleLimit != null && cbNoPeopleLimit.isChecked();
                SharedPreferences prefs = getSharedPreferences("butler_prefs", MODE_PRIVATE);
                if (noLimit) {
                    maxPeople = 0;
                    prefs.edit().putBoolean("no_people_limit", true).apply();
                } else {
                    int parsedPeople = 0;
                    boolean peopleOk = false;
                    try {
                        String pt = etPeople == null || etPeople.getText() == null
                                ? "" : etPeople.getText().toString().trim();
                        parsedPeople = Integer.parseInt(pt);
                        peopleOk = true;
                    } catch (Exception ignored) {}
                    if (!peopleOk || parsedPeople < 1 || parsedPeople > 99) {
                        Toast.makeText(this, "进房人数要求请输入 1-99 的数字", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    maxPeople = parsedPeople;
                    prefs.edit().putInt("max_people", maxPeople)
                            .putBoolean("no_people_limit", false).apply();
                }
                cfg.put("maxPeople", maxPeople);
                cfg.put("autoDrink", supDrinkEnabled);
                cfg.put("drinkScope", "all".equals(supDrinkScope) ? "all" : "event_only");
            } else if (modePos == 1) {
                mode = "selfhost";
                cfg.put("bossId", BOSS_IDS[selfBossSel[0]]);
                cfg.put("difficulty", DIFF_KEYS[selfDiffIdx]);
            } else if (modePos == 2) {
                mode = "quest";
            } else if (modePos == 4) {
                mode = "pool_selfhost";
                cfg.put("fallbackExtra", poolSelfFallback);
                cfg.put("maxPeople", 2);
            } else if (modePos == 5) {
                mode = "pool_support";
                SharedPreferences prefs = getSharedPreferences("butler_prefs", MODE_PRIVATE);
                int ppl = 0, lowRp = 0, highRp = 0;
                try {
                    ppl = Integer.parseInt(etPoolPeople == null || etPoolPeople.getText() == null
                            ? "" : etPoolPeople.getText().toString().trim());
                } catch (Exception ignored) {}
                if (ppl < 1 || ppl > 99) {
                    Toast.makeText(this, "无限池支援人数请输入 1-99 的数字", Toast.LENGTH_SHORT).show();
                    return;
                }
                try {
                    lowRp = Integer.parseInt(etPoolLow == null || etPoolLow.getText() == null
                            ? "" : etPoolLow.getText().toString().trim());
                    highRp = Integer.parseInt(etPoolHigh == null || etPoolHigh.getText() == null
                            ? "" : etPoolHigh.getText().toString().trim());
                } catch (Exception ignored) {}
                if (lowRp < 20 || lowRp > 999) {
                    Toast.makeText(this, "RP 下限请输入 20-999 的数字", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (highRp < lowRp || highRp > 999) {
                    Toast.makeText(this, "RP 补到目标需 ≥ 下限且不超过 999", Toast.LENGTH_SHORT).show();
                    return;
                }
                prefs.edit().putInt("pool_support_max_people", ppl)
                        .putInt("pool_support_low", lowRp)
                        .putInt("pool_support_high", highRp)
                        .putBoolean("pool_support_auto_drink", poolSupDrink)
                        .putString("pool_support_drink_scope", "all".equals(poolSupScope) ? "all" : "event_only")
                        .putBoolean("pool_support_fallback", poolSupFallback).apply();
                cfg.put("maxPeople", ppl);
                cfg.put("autoDrink", poolSupDrink);
                cfg.put("drinkScope", "all".equals(poolSupScope) ? "all" : "event_only");
                cfg.put("lowRp", lowRp);
                cfg.put("highRp", highRp);
                cfg.put("fallbackExtra", poolSupFallback);
            } else if (modePos == 6) {
                mode = "auto_box";
            } else if (modePos == 7) {
                mode = "daily_auto";
                JSONObject steps = new JSONObject();
                int enabledCount = 0;
                for (String id : DAILY_STEP_IDS) {
                    android.widget.Switch sw = dailySwitches.get(id);
                    boolean on = sw == null || sw.isChecked();
                    steps.put(id, on);
                    if (on) enabledCount++;
                }
                if (enabledCount == 0) {
                    Toast.makeText(this, "自动日常至少需要开启一个环节", Toast.LENGTH_SHORT).show();
                    return;
                }
                cfg.put("steps", steps);
            } else if (modePos == 3) {
                mode = "reroll";
                if (!SERVER_INTL.equals(currentServer)) {
                    Toast.makeText(this, "能力锻造只支持台服 EROLABS（简体），请先点服务器标签切换", Toast.LENGTH_LONG).show();
                    appendLog("WARN", "能力锻造只支持台服 EROLABS（简体），请先点服务器标签切换");
                    return;
                }
                String objType = rrTypeSp.getSelectedItemPosition() == 1 ? "神器" : "魂友";
                boolean multi = rrModeSp.getSelectedItemPosition() == 1;
                int maxAttempts = 500;
                try {
                    String mt = rrMaxEt.getText() == null ? "" : rrMaxEt.getText().toString().trim();
                    if (mt.length() > 0) maxAttempts = Integer.parseInt(mt);
                } catch (Exception ignored) { maxAttempts = 500; }
                maxAttempts = Math.max(1, Math.min(99999, maxAttempts));
                JSONArray slots = new JSONArray();
                int singleIdx = Math.max(0, rrSingleSlotSp.getSelectedItemPosition());
                for (int i = 0; i < 3; i++) {
                    if (multi) {
                        if (i > 0 && (rrEnableCb[i] == null || !rrEnableCb[i].isChecked())) continue;
                    } else if (i != singleIdx) {
                        continue;
                    }
                    String cat = spinnerText(rrCatSp[i], "攻击");
                    String tier = spinnerText(rrTierSp[i], "银书");
                    String target = spinnerText(rrTargetSp[i], "");
                    if (target.length() == 0 || target.startsWith("（")) {
                        Toast.makeText(this, "词条 " + (i + 1) + " 还没有可用的目标词条", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    JSONObject slot = new JSONObject();
                    slot.put("slot", i + 1);
                    slot.put("category", cat);
                    slot.put("tier", tier);
                    slot.put("target", target);
                    slots.put(slot);
                }
                if (slots.length() == 0) {
                    Toast.makeText(this, "请至少启用一个词条栏位", Toast.LENGTH_SHORT).show();
                    return;
                }
                cfg.put("type", objType);
                cfg.put("mode", multi ? "multi" : "single");
                cfg.put("maxAttempts", maxAttempts);
                cfg.put("slots", slots);
            }
            lastStartMode = mode;
            lastStartConfigJson = cfg.toString();
            reconnectResumeArmed = false;
            sendCommand("start", mode, lastStartConfigJson);
            updateRunControls(true);
            appendLog("OK", "开始指令已发送；若几秒内没有反应，点右上角刷新图标刷新游戏页");
        } catch (Exception e) {
            appendLog("ERR", "开始失败：" + e.getMessage());
        }
    }

    // ---------------- 游戏静态资源本地缓存 ----------------

    private int countMissingCache(List<String> urls) {
        if (urls == null) return 0;
        int missing = 0;
        for (int i = 0; i < urls.size(); i++) {
            File f = cacheFileFor(urls.get(i));
            if (!f.exists() || f.length() <= 0) missing++;
        }
        return missing;
    }

    private long[] inspectMissingCache(List<String> urls, List<Long> sizes) {
        int missing = 0;
        long missingBytes = 0;
        if (urls != null) {
            for (int i = 0; i < urls.size(); i++) {
                File f = cacheFileFor(urls.get(i));
                if (!f.exists() || f.length() <= 0) {
                    missing++;
                    if (sizes != null && i < sizes.size()) {
                        long sz = sizes.get(i) == null ? 0L : sizes.get(i);
                        if (sz > 0) missingBytes += sz;
                    }
                }
            }
        }
        return new long[]{missing, missingBytes};
    }

    private void markCacheDone(final String scope, final boolean done) {
        final String safeScope = "all".equals(scope) ? "all" : "raid";
        if ("all".equals(safeScope)) {
            cacheDoneAll = done;
            cacheProbeKnownAll = true;
            cacheMissingAll = done ? 0 : -1;
            cacheMissingBytesAll = done ? 0 : -1;
        } else {
            cacheDoneRaid = done;
            cacheProbeKnownRaid = true;
            cacheMissingRaid = done ? 0 : -1;
            cacheMissingBytesRaid = done ? 0 : -1;
        }
        getSharedPreferences("butler_prefs", MODE_PRIVATE).edit()
                .putBoolean("cache_done_" + safeScope, done).apply();
        runOnUiThread(new Runnable() {
            @Override public void run() { updateCacheDialogState(); }
        });
    }

    private void updateCacheIdleUi(final long size) {
        runOnUiThread(new Runnable() {
            @Override public void run() {
                if (cacheTitleTv != null) {
                    cacheTitleTv.setText("缓存游戏资源");
                    if (cacheDoneRaid && cacheDoneAll) {
                        cacheSubTv.setText("当前资源已下载完毕");
                    } else {
                        cacheSubTv.setText("已缓存 " + formatBytes(size) + " · 点击可选战斗 / 全量");
                    }
                    cacheProgress.setVisibility(View.GONE);
                }
            }
        });
    }

    private void refreshCacheSizeAsync() {
        final long size = dirSize(assetCacheDir);
        if (!assetPreloadRunning) updateCacheIdleUi(size);
    }

    private void showStopCacheDialog() {
        new AlertDialog.Builder(this)
                .setTitle("资源缓存进行中")
                .setMessage("后台正在下载游戏资源，是否停止当前缓存？")
                .setPositiveButton("停止缓存", new android.content.DialogInterface.OnClickListener() {
                    @Override public void onClick(android.content.DialogInterface d, int w) { stopAssetPreload(); }
                })
                .setNegativeButton("继续", null)
                .show();
    }

    private String formatGbEstimate(long bytes) {
        if (bytes <= 0) return "";
        double gb = bytes / 1073741824.0;
        if (gb < 0.01) return "不足 0.01 GB";
        return String.format(Locale.US, "约 %.2f GB", gb);
    }

    private void setCacheOptionsEnabled(boolean enabled) {
        CacheOptionViews[] views = new CacheOptionViews[]{cacheRaidV, cacheAllV};
        for (int i = 0; i < views.length; i++) {
            CacheOptionViews v = views[i];
            if (v == null || v.card == null) continue;
            v.card.setEnabled(enabled);
            v.card.setClickable(enabled);
            v.card.setAlpha(enabled ? 1.0f : 0.55f);
        }
    }

    private void setCacheDownloadBtnEnabled(boolean enabled) {
        if (cacheDownloadBtn == null) return;
        cacheDownloadBtn.setEnabled(enabled);
        if (enabled) {
            cacheDownloadBtn.setBackground(gradientPillBg(Color.parseColor("#3B82F6"), C_PRIMARY, Color.parseColor("#1D4ED8")));
            cacheDownloadBtn.setTextColor(Color.WHITE);
        } else {
            int greyBg = nightMode ? Color.parseColor("#334155") : Color.parseColor("#E2E8F0");
            cacheDownloadBtn.setBackground(roundedBg(greyBg, 22, 1, tSurfaceStroke()));
            cacheDownloadBtn.setTextColor(nightMode ? Color.parseColor("#94A3B8") : Color.parseColor("#64748B"));
        }
        cacheDownloadBtn.setAlpha(1.0f);
    }

    private void finishCacheDialogRun(final String scope, final boolean ok, final String message) {
        final String safeScope = "all".equals(scope) ? "all" : "raid";
        cacheManifestPending = false;
        cacheRunMessage = message;
        cacheRunMessageScope = safeScope;
        cacheRunMessageOk = ok;
        runOnUiThread(new Runnable() {
            @Override public void run() {
                setCacheOptionsEnabled(true);
                if (cacheDialogProgress != null) {
                    cacheDialogProgress.setIndeterminate(false);
                    cacheDialogProgress.setVisibility(View.GONE);
                }
                if (cacheDialogCancelBtn != null) cacheDialogCancelBtn.setText("关闭");
                if (cacheDialog != null) cacheDialog.setCancelable(true);
                updateCacheDialogState();
                updateCacheIdleUi(dirSize(assetCacheDir));
            }
        });
    }

    private void beginCacheDownload(final AlertDialog scopeDialog, final String scope) {
        final String safeScope = "all".equals(scope) ? "all" : "raid";
        final String cn = "all".equals(safeScope) ? "全量静态资源" : "战斗/RAID 核心资源";
        cacheChosenScope = safeScope;
        cacheRunMessage = null;
        cacheRunMessageScope = null;
        cacheRunMessageOk = false;
        final int seq = ++cacheManifestSeq;
        List<String> cachedUrls = "all".equals(safeScope) ? cacheUrlsAll : cacheUrlsRaid;
        if (cachedUrls != null && !cachedUrls.isEmpty()) {
            // 检查阶段已经拿到完整清单，直接开始下载，避免重复生成 5.8 万项清单。
            cacheManifestPending = false;
            startAssetPreload(cachedUrls, safeScope);
            return;
        }
        cacheManifestPending = true;
        setCacheOptionsEnabled(false);
        if (cacheStatusTv != null) {
            cacheStatusTv.setText("正在读取" + cn + "清单…");
            cacheStatusTv.setTextColor(tTextSub());
        }
        if (cacheDialogProgress != null) {
            cacheDialogProgress.setIndeterminate(true);
            cacheDialogProgress.setVisibility(View.VISIBLE);
        }
        if (cacheDownloadBtn != null) {
            setCacheDownloadBtnEnabled(false);
            cacheDownloadBtn.setText("准备中…");
        }
        if (cacheDialogCancelBtn != null) cacheDialogCancelBtn.setText("后台运行");
        if (scopeDialog != null) scopeDialog.setCancelable(false);
        requestManifestPreload(safeScope);
        ui.postDelayed(new Runnable() {
            @Override public void run() {
                if (seq != cacheManifestSeq || !cacheManifestPending) return;
                cacheManifestPending = false;
                appendLog("ERR", "读取" + cn + "清单超时：脚本未响应");
                finishCacheDialogRun(safeScope, false, "读取资源清单超时：请确认已进入游戏主页后重试");
            }
        }, "all".equals(safeScope) ? 20000 : 8000);
    }

    private void updateCacheDialogState() {
        if (cacheManifestPending || assetPreloadRunning) return;
        boolean isAll = "all".equals(cacheChosenScope);
        boolean done = isAll ? cacheDoneAll : cacheDoneRaid;
        boolean known = isAll ? cacheProbeKnownAll : cacheProbeKnownRaid;
        boolean complete = known && done;
        int missing = isAll ? cacheMissingAll : cacheMissingRaid;
        long missingBytes = isAll ? cacheMissingBytesAll : cacheMissingBytesRaid;
        String scopeKey = isAll ? "all" : "raid";
        boolean hasRunMessage = cacheRunMessage != null && cacheRunMessageScope != null
                && cacheRunMessageScope.equals(scopeKey);
        if (cacheRaidV != null) {
            styleCacheOptionCard(cacheRaidV, !isAll);
            if (cacheRaidV.check != null) {
                cacheRaidV.check.setVisibility(cacheProbeKnownRaid && cacheDoneRaid ? View.VISIBLE : View.GONE);
            }
        }
        if (cacheAllV != null) {
            styleCacheOptionCard(cacheAllV, isAll);
            if (cacheAllV.check != null) {
                cacheAllV.check.setVisibility(cacheProbeKnownAll && cacheDoneAll ? View.VISIBLE : View.GONE);
            }
        }
        if (cacheDialogProgress != null) {
            cacheDialogProgress.setIndeterminate(false);
            cacheDialogProgress.setVisibility(View.GONE);
        }
        String err = isAll ? cacheProbeErrAll : cacheProbeErrRaid;
        boolean probing = isAll ? cacheProbeAllRunning : cacheProbeRaidRunning;
        boolean timedOut = isAll ? cacheProbeTimedOutAll : cacheProbeTimedOutRaid;
        if (cacheStatusTv != null) {
            if (hasRunMessage) {
                cacheStatusTv.setText(cacheRunMessage);
                cacheStatusTv.setTextColor(cacheRunMessageOk
                        ? (nightMode ? Color.parseColor("#6EE7B7") : Color.parseColor("#047857"))
                        : (nightMode ? Color.parseColor("#FCA5A5") : Color.parseColor("#B91C1C")));
            } else if (complete && err == null) {
                cacheStatusTv.setText("当前资源已下载完毕");
                cacheStatusTv.setTextColor(nightMode ? Color.parseColor("#6EE7B7") : Color.parseColor("#047857"));
            } else if (known && missing >= 0) {
                if (missing == 0) {
                    cacheStatusTv.setText("当前资源已下载完毕");
                    cacheStatusTv.setTextColor(nightMode ? Color.parseColor("#6EE7B7") : Color.parseColor("#047857"));
                } else {
                    String est = missingBytes > 0 ? "（预计" + formatGbEstimate(missingBytes) + "）" : "";
                    cacheStatusTv.setText("还有 " + missing + " 项未下载" + est + "，点击下方「下载」开始缓存");
                    cacheStatusTv.setTextColor(tTextSub());
                }
            } else if (known && missing < 0) {
                cacheStatusTv.setText("上次下载未完成，点击「重试下载」");
                cacheStatusTv.setTextColor(nightMode ? Color.parseColor("#FCA5A5") : Color.parseColor("#B91C1C"));
            } else if (err != null) {
                cacheStatusTv.setText("检查失败：" + err);
                cacheStatusTv.setTextColor(nightMode ? Color.parseColor("#FCA5A5") : Color.parseColor("#B91C1C"));
            } else if (probing) {
                cacheStatusTv.setText(isAll ? "正在检查全量资源状态（项目较多，需要几秒）…" : "正在检查资源状态…");
                cacheStatusTv.setTextColor(tTextSub());
            } else if (timedOut) {
                cacheStatusTv.setText("检查超时：脚本未响应，请确认已进入游戏主页后重试");
                cacheStatusTv.setTextColor(nightMode ? Color.parseColor("#FCA5A5") : Color.parseColor("#B91C1C"));
            } else {
                cacheStatusTv.setText("正在检查资源状态…");
                cacheStatusTv.setTextColor(tTextSub());
            }
        }
        if (cacheDownloadBtn != null) {
            setCacheDownloadBtnEnabled(!complete);
            if (complete) cacheDownloadBtn.setText("已下载");
            else if (hasRunMessage && !cacheRunMessageOk) cacheDownloadBtn.setText("重试下载");
            else cacheDownloadBtn.setText("下载");
        }
    }

    private void sendSilentCommand(String type, String configJson) {
        try {
            JSONObject o = new JSONObject();
            o.put("type", type);
            if (configJson != null) o.put("config", new JSONObject(configJson));
            synchronized (commandLock) {
                pendingCommand = o.toString();
            }
        } catch (Exception ignored) {}
    }

    private void probeCacheStatus() {
        requestCacheProbe("raid");
    }

    private void requestCacheProbe(final String scope) {
        if (web == null) return;
        final String safeScope = "all".equals(scope) ? "all" : "raid";
        final AlertDialog d = cacheDialog;
        if ("all".equals(safeScope)) {
            if (cacheProbeKnownAll || cacheProbeAllRunning) return;
            cacheProbeAllRunning = true;
            cacheProbeTimedOutAll = false;
        } else {
            if (cacheProbeKnownRaid || cacheProbeRaidRunning) return;
            cacheProbeRaidRunning = true;
            cacheProbeTimedOutRaid = false;
        }
        // 走已验证可用的指令队列直达游戏脚本，避免顶层 relay 在中间 iframe 断链。
        sendSilentCommand("cacheProbe", "{\"scope\":\"" + safeScope + "\"}");
        updateCacheDialogState();
        ui.postDelayed(new Runnable() {
            @Override public void run() {
                if (cacheDialog != d || d == null || !d.isShowing()) return;
                if ("all".equals(safeScope)) {
                    if (cacheProbeKnownAll || cacheProbeErrAll != null) return;
                    cacheProbeAllRunning = false;
                    cacheProbeTimedOutAll = true;
                } else {
                    if (cacheProbeKnownRaid || cacheProbeErrRaid != null) return;
                    cacheProbeRaidRunning = false;
                    cacheProbeTimedOutRaid = true;
                }
                updateCacheDialogState();
            }
        }, "all".equals(safeScope) ? 15000 : 5000);
    }

    private void showCacheScopeDialog() {
        if (assetPreloadRunning) {
            showStopCacheDialog();
            return;
        }
        final AlertDialog[] holder = new AlertDialog[1];
        cacheChosenScope = "raid";
        cacheManifestPending = false;
        cacheRunMessage = null;
        cacheRunMessageScope = null;
        cacheRunMessageOk = false;
        cacheProbeKnownRaid = false;
        cacheProbeKnownAll = false;
        cacheMissingRaid = -1;
        cacheMissingAll = -1;
        cacheMissingBytesRaid = -1;
        cacheMissingBytesAll = -1;
        cacheProbeErrRaid = null;
        cacheProbeErrAll = null;
        cacheProbeTimedOut = false;
        cacheProbeTimedOutRaid = false;
        cacheProbeTimedOutAll = false;
        cacheProbeRaidRunning = false;
        cacheProbeAllRunning = false;
        cacheUrlsRaid = null;
        cacheUrlsAll = null;
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(roundedBg(tPanelBg(), 20, 0, Color.TRANSPARENT));
        box.setPadding(dp(20), dp(20), dp(20), dp(16));

        TextView title = makeTv("缓存游戏资源", 17, tTextPrimary());
        title.setTypeface(Typeface.DEFAULT_BOLD);
        box.addView(title);
        TextView desc = makeTv("先选择缓存范围，再点下方「下载」。资源会保存到应用私有目录，不进入系统相册。", 11, tTextSub());
        desc.setLineSpacing(0, 1.25f);
        desc.setPadding(0, dp(6), 0, dp(14));
        box.addView(desc);

        final CacheOptionViews raidV = new CacheOptionViews();
        final CacheOptionViews allV = new CacheOptionViews();
        cacheRaidV = raidV;
        cacheAllV = allV;
        raidV.card = makeCacheOptionCard(raidV, "战斗 / RAID 核心资源",
                "技能、敌人、特效、音效与 BGM 等战斗常用资源，体积较小",
                new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        cacheChosenScope = "raid";
                        updateCacheDialogState();
                    }
                });
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.setMargins(0, 0, 0, dp(10));
        box.addView(raidV.card, rlp);

        allV.card = makeCacheOptionCard(allV, "全量静态资源",
                "全部静态资源，体积较大，建议在 Wi-Fi 环境下使用",
                new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        cacheChosenScope = "all";
                        if (!cacheProbeKnownAll && !cacheProbeAllRunning) requestCacheProbe("all");
                        updateCacheDialogState();
                    }
                });
        box.addView(allV.card, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        cacheStatusTv = makeTv("正在检查资源状态…", 10, tTextSub());
        cacheStatusTv.setPadding(dp(2), dp(10), dp(2), 0);
        box.addView(cacheStatusTv);

        cacheDialogProgress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        cacheDialogProgress.setMax(100);
        cacheDialogProgress.setProgress(0);
        cacheDialogProgress.setProgressTintList(ColorStateList.valueOf(nightMode ? Color.parseColor("#60A5FA") : C_PRIMARY));
        cacheDialogProgress.setProgressBackgroundTintList(ColorStateList.valueOf(
                nightMode ? Color.parseColor("#334155") : Color.parseColor("#DBEAFE")));
        cacheDialogProgress.setPadding(0, 0, 0, 0);
        cacheDialogProgress.setMinimumHeight(0);
        cacheDialogProgress.setMinimumWidth(0);
        cacheDialogProgress.setVisibility(View.GONE);
        LinearLayout.LayoutParams dpp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(8));
        dpp.setMargins(0, dp(8), 0, 0);
        box.addView(cacheDialogProgress, dpp);

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        Button cancel = makeGhostBtn("取消");
        cacheDialogCancelBtn = cancel;
        cancel.setBackground(ghostPillBg());
        cancel.setTextColor(nightMode ? Color.parseColor("#E2E8F0") : Color.parseColor("#475569"));
        cancel.setTextSize(13);
        cancel.setMinHeight(dp(44));
        cancel.setMinimumHeight(dp(44));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, dp(44), 1f);
        clp.setMargins(0, 0, dp(5), 0);
        btnRow.addView(cancel, clp);

        Button download = makeBtn("下载", C_PRIMARY);
        cacheDownloadBtn = download;
        download.setTextSize(14);
        download.setMinHeight(dp(44));
        download.setMinimumHeight(dp(44));
        download.setBackground(gradientPillBg(Color.parseColor("#3B82F6"), C_PRIMARY, Color.parseColor("#1D4ED8")));
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(0, dp(44), 1.3f);
        dlp.setMargins(dp(5), 0, 0, 0);
        btnRow.addView(download, dlp);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(44));
        blp.setMargins(0, dp(14), 0, 0);
        box.addView(btnRow, blp);

        final AlertDialog dialog = new AlertDialog.Builder(this).setView(box).create();
        holder[0] = dialog;
        cacheDialog = dialog;
        dialog.setOnDismissListener(new android.content.DialogInterface.OnDismissListener() {
            @Override public void onDismiss(android.content.DialogInterface d) {
                if (cacheDialog == dialog) {
                    cacheDialog = null;
                    cacheDownloadBtn = null;
                    cacheDialogCancelBtn = null;
                    cacheDialogProgress = null;
                    cacheStatusTv = null;
                    cacheRaidV = null;
                    cacheAllV = null;
                }
            }
        });
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (cacheManifestPending || assetPreloadRunning) {
                    dialog.dismiss();
                    Toast.makeText(MainActivity.this, "下载已转入后台，可在设置页查看进度", Toast.LENGTH_SHORT).show();
                } else {
                    dialog.dismiss();
                }
            }
        });
        download.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                boolean isAll = "all".equals(cacheChosenScope);
                boolean done = isAll ? cacheDoneAll : cacheDoneRaid;
                if (done) {
                    Toast.makeText(MainActivity.this, "当前资源已下载完毕", Toast.LENGTH_SHORT).show();
                    return;
                }
                confirmCacheDownload(dialog, cacheChosenScope);
            }
        });
        dialog.show();
        Window win = dialog.getWindow();
        if (win != null) {
            win.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            WindowManager.LayoutParams wlp = win.getAttributes();
            wlp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.88f);
            win.setAttributes(wlp);
        }
        updateCacheDialogState();
        probeCacheStatus();
    }

    private boolean isNetworkConnected() {
        try {
            ConnectivityManager cm = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
            if (cm == null) return false;
            Network active = cm.getActiveNetwork();
            if (active == null) return false;
            NetworkCapabilities caps = cm.getNetworkCapabilities(active);
            return caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
        } catch (Exception ignored) {
            return false;
        }
    }

    private boolean isOnWifi() {
        try {
            ConnectivityManager cm = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
            if (cm == null) return false;
            Network active = cm.getActiveNetwork();
            if (active == null) return false;
            NetworkCapabilities caps = cm.getNetworkCapabilities(active);
            if (caps != null && (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                    || caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET))) {
                return true;
            }
            // 开启 VPN 时活动网络可能是 VPN，继续检查底层是否有可用 Wi-Fi。
            if (caps != null && caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) {
                for (Network net : cm.getAllNetworks()) {
                    NetworkCapabilities c = cm.getNetworkCapabilities(net);
                    if (c != null && c.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                            && c.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
                        return true;
                    }
                }
            }
            return false;
        } catch (Exception ignored) {
            return false;
        }
    }

    private void confirmCacheDownload(final AlertDialog scopeDialog, final String scope) {
        if (!isNetworkConnected()) {
            new AlertDialog.Builder(this)
                    .setTitle("无法下载")
                    .setMessage("当前没有网络连接，请连接网络后再试。")
                    .setPositiveButton("确定", null)
                    .show();
            return;
        }
        if (isOnWifi()) {
            beginCacheDownload(scopeDialog, scope);
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("流量下载确认")
                .setMessage("当前没有连接WiFi，使用手机流量下载将会消耗大量流量。您确定吗？")
                .setPositiveButton("是", new android.content.DialogInterface.OnClickListener() {
                    @Override public void onClick(android.content.DialogInterface d, int which) {
                        beginCacheDownload(scopeDialog, scope);
                    }
                })
                .setNegativeButton("否", null)
                .show();
    }

    private LinearLayout makeCacheOptionCard(final CacheOptionViews out, String title, String desc, View.OnClickListener onClick) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(14), dp(12), dp(14), dp(12));

        View dot = new View(this);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(10), dp(10));
        dlp.setMargins(0, 0, dp(10), 0);
        card.addView(dot, dlp);

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView t = makeTv(title, 13, tTextPrimary());
        t.setTypeface(Typeface.DEFAULT_BOLD);
        texts.addView(t);
        TextView d = makeTv(desc, 10, tTextSub());
        d.setPadding(0, dp(3), 0, 0);
        d.setLineSpacing(0, 1.2f);
        texts.addView(d);
        card.addView(texts, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView check = makeTv("✓", 15, C_PRIMARY);
        check.setTypeface(Typeface.DEFAULT_BOLD);
        check.setPadding(dp(6), 0, dp(2), 0);
        check.setVisibility(View.GONE);
        card.addView(check);
        card.setClickable(true);
        card.setOnClickListener(onClick);
        out.card = card;
        out.dot = dot;
        out.title = t;
        out.desc = d;
        out.check = check;
        return card;
    }

    private void styleCacheOptionCard(CacheOptionViews v, boolean highlight) {
        if (v == null || v.card == null) return;
        int bg = highlight
                ? (nightMode ? Color.parseColor("#172554") : Color.parseColor("#EFF6FF"))
                : tInputBg();
        int pressedBg = highlight
                ? (nightMode ? Color.parseColor("#1E3A8A") : Color.parseColor("#DBEAFE"))
                : (nightMode ? Color.parseColor("#334155") : Color.parseColor("#F1F5F9"));
        int border = highlight ? tAccent() : tSurfaceStroke();
        StateListDrawable sd = new StateListDrawable();
        sd.addState(new int[]{android.R.attr.state_pressed}, roundedBg(pressedBg, 14, 1, border));
        sd.addState(new int[]{}, roundedBg(bg, 14, highlight ? 2 : 1, border));
        v.card.setBackground(sd);
        if (v.dot != null) v.dot.setBackground(ovalBg(highlight ? tAccent() : tTextMuted()));
        if (v.title != null) v.title.setTextColor(highlight ? tAccentText() : tTextPrimary());
        if (v.desc != null) v.desc.setTextColor(highlight ? tTextNormal() : tTextSub());
    }

    private void requestManifestPreload(String scope) {
        if (web == null) {
            appendLog("WARN", "游戏页面尚未加载完成，无法读取资源清单");
            return;
        }
        final String safeScope = "all".equals(scope) ? "all" : "raid";
        String cn = "all".equals(safeScope) ? "全量静态资源" : "战斗/RAID 核心资源";
        appendLog("INFO", "正在读取" + cn + "清单…");
        // 走指令队列交给游戏帧脚本处理，结果通过 AndroidBridge.onPreloadManifest 回传。
        sendCommand("preloadManifest", null, "{\"scope\":\"" + safeScope + "\"}");
    }

    private void stopAssetPreload() {
        if (!assetPreloadRunning) return;
        assetPreloadStopRequested = true;
        appendLog("WARN", "正在停止资源缓存…");
    }

    private void startAssetPreload(final List<String> urls, final String scope) {
        if (assetPreloadRunning) {
            appendLog("INFO", "资源缓存仍在进行中，请稍候…");
            return;
        }
        if (urls == null || urls.isEmpty()) return;
        assetPreloadRunning = true;
        assetPreloadStopRequested = false;
        final int totalCount = urls.size();
        final String referer = lastUrl;
        final boolean isAll = "all".equals(scope);
        final String scopeLabel = isAll ? "全量静态资源" : "战斗/RAID 核心资源";
        appendLog("INFO", "开始后台缓存" + scopeLabel + "，共 " + totalCount + " 项");
        runOnUiThread(new Runnable() {
            @Override public void run() {
                if (cacheTitleTv != null) {
                    cacheTitleTv.setText("正在缓存" + (isAll ? "全量资源" : "战斗资源"));
                    cacheSubTv.setText("0 / " + totalCount + " · 正在下载…");
                    cacheProgress.setMax(totalCount);
                    cacheProgress.setProgress(0);
                    cacheProgress.setVisibility(View.VISIBLE);
                }
                if (cacheDialogProgress != null) {
                    cacheDialogProgress.setIndeterminate(false);
                    cacheDialogProgress.setMax(totalCount);
                    cacheDialogProgress.setProgress(0);
                    cacheDialogProgress.setVisibility(View.VISIBLE);
                }
                if (cacheStatusTv != null) {
                    cacheStatusTv.setText("正在下载" + scopeLabel + "：0 / " + totalCount);
                    cacheStatusTv.setTextColor(tTextSub());
                }
                if (cacheDownloadBtn != null) {
                    setCacheDownloadBtnEnabled(false);
                    cacheDownloadBtn.setText("下载中…");
                }
                if (cacheDialogCancelBtn != null) cacheDialogCancelBtn.setText("后台运行");
                if (cacheDialog != null) cacheDialog.setCancelable(false);
            }
        });
        cacheExecutor.execute(new Runnable() {
            @Override public void run() {
                // 12 并发：双服助手原生预下载为 4，葛卜出击游戏加载器默认 6、加速时 16。
                final int workers = Math.min(12, Math.max(1, totalCount));
                ExecutorService pool = Executors.newFixedThreadPool(workers);
                final AtomicInteger done = new AtomicInteger(0);
                final AtomicInteger ok = new AtomicInteger(0);
                final AtomicInteger skip = new AtomicInteger(0);
                final AtomicInteger fail = new AtomicInteger(0);
                final AtomicLong totalSize = new AtomicLong(dirSize(assetCacheDir));
                final AtomicLong lastUiAt = new AtomicLong(0);
                final AtomicReference<String> firstError = new AtomicReference<>(null);
                for (int i = 0; i < totalCount; i++) {
                    final String u = urls.get(i);
                    pool.execute(new Runnable() {
                        @Override public void run() {
                            try {
                                if (assetPreloadStopRequested) return;
                                File dest = cacheFileFor(u);
                                if (dest.exists() && dest.length() > 0) {
                                    skip.incrementAndGet();
                                } else {
                                    long n = downloadToCache(u, referer, dest, MAX_SINGLE_ASSET_BYTES, firstError);
                                    if (n > 0) {
                                        totalSize.addAndGet(n);
                                        ok.incrementAndGet();
                                    } else if (!assetPreloadStopRequested) {
                                        fail.incrementAndGet();
                                    }
                                }
                            } finally {
                                final int d = done.incrementAndGet();
                                long now = System.currentTimeMillis();
                                long last = lastUiAt.get();
                                // 按时间而不是按固定条数刷新，避免 5.8 万项时很久都停在 0 / 58808。
                                if (d == totalCount || now - last >= 700) {
                                    if (lastUiAt.compareAndSet(last, now)) {
                                        final long cachedSoFar = totalSize.get();
                                        runOnUiThread(new Runnable() {
                                            @Override public void run() {
                                                if (cacheProgress != null) {
                                                    cacheProgress.setMax(totalCount);
                                                    cacheProgress.setProgress(d);
                                                    cacheSubTv.setText(d + " / " + totalCount
                                                            + " · 已缓存 " + formatBytes(cachedSoFar));
                                                }
                                                if (cacheDialogProgress != null) {
                                                    cacheDialogProgress.setMax(totalCount);
                                                    cacheDialogProgress.setProgress(d);
                                                }
                                                if (cacheStatusTv != null) {
                                                    cacheStatusTv.setText("正在下载" + scopeLabel + "："
                                                            + d + " / " + totalCount
                                                            + " · 已缓存 " + formatBytes(cachedSoFar));
                                                }
                                            }
                                        });
                                    }
                                }
                            }
                        }
                    });
                }
                pool.shutdown();
                try { pool.awaitTermination(24, TimeUnit.HOURS); } catch (InterruptedException ignored) {}
                final long cached = dirSize(assetCacheDir);
                final int okF = ok.get(), skipF = skip.get(), failF = fail.get();
                final boolean stopped = assetPreloadStopRequested;
                final String firstErr = firstError.get();
                assetPreloadRunning = false;
                assetPreloadStopRequested = false;
                if (stopped) {
                    appendLog("WARN", "资源缓存已停止：新增 " + okF + " 项，本地共占用 " + formatBytes(cached));
                    markCacheDone(scope, false);
                    finishCacheDialogRun(scope, false,
                            "下载已停止：新增 " + okF + " 项，本地共占用 " + formatBytes(cached));
                } else {
                    appendLog("OK", "资源缓存完成（" + scopeLabel + "）：新增 " + okF
                            + "，已有 " + skipF + "，失败 " + failF + "，共占用 " + formatBytes(cached));
                    if (failF > 0 && firstErr != null && !firstErr.isEmpty()) {
                        appendLog("WARN", "首个下载失败原因：" + firstErr);
                    }
                    appendLog("INFO", "点右上角刷新图标后，游戏会优先读取本地缓存");
                    boolean okAll = failF == 0;
                    markCacheDone(scope, okAll);
                    String summary = okAll
                            ? ("下载完成：新增 " + okF + " 项，已有 " + skipF + " 项，共占用 " + formatBytes(cached))
                            : ("下载未完成：新增 " + okF + " 项，失败 " + failF + " 项"
                            + (firstErr != null && !firstErr.isEmpty() ? "（" + firstErr + "）" : ""));
                    finishCacheDialogRun(scope, okAll, summary);
                }
            }
        });
    }
    // ---------------- 多账号会话管理（仅保存 App 私有目录） ----------------

    private File accountsFile() {
        return new File(getFilesDir(), "accounts.json");
    }

    private void loadAccounts() {
        JSONArray arr = new JSONArray();
        try {
            File f = accountsFile();
            if (f.exists() && f.length() > 0) {
                FileInputStream fis = new FileInputStream(f);
                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                byte[] buf = new byte[4096];
                int n;
                while ((n = fis.read(buf)) > 0) bos.write(buf, 0, n);
                fis.close();
                arr = new JSONArray(new String(bos.toByteArray(), StandardCharsets.UTF_8));
            }
        } catch (Exception e) {
            appendLog("WARN", "读取账号列表失败：" + e.getMessage());
        }
        accounts = arr;
        accountsLoaded = true;
        pendingLoginAccountId = "";
    }

    private void saveAccounts() {
        try {
            File f = accountsFile();
            FileOutputStream fos = new FileOutputStream(f);
            fos.write(accounts.toString().getBytes(StandardCharsets.UTF_8));
            fos.close();
        } catch (Exception e) {
            appendLog("ERR", "保存账号列表失败：" + e.getMessage());
        }
    }

    private int findAccountIndex(String id) {
        if (id == null || id.isEmpty()) return -1;
        for (int i = 0; i < accounts.length(); i++) {
            JSONObject acc = accounts.optJSONObject(i);
            if (acc != null && id.equals(acc.optString("id", ""))) return i;
        }
        return -1;
    }

    private JSONObject findAccount(String id) {
        int idx = findAccountIndex(id);
        return idx >= 0 ? accounts.optJSONObject(idx) : null;
    }

    private void putAccountObject(JSONObject acc) {
        if (acc == null) return;
        int idx = findAccountIndex(acc.optString("id", ""));
        if (idx >= 0) {
            try { accounts.put(idx, acc); } catch (Exception ignored) {}
        } else {
            accounts.put(acc);
        }
    }

    private String newAccountId() {
        return "acc_" + System.currentTimeMillis() + "_"
                + java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    }

    private JSONObject snapshotCookies() {
        JSONObject out = new JSONObject();
        try {
            CookieManager cm = CookieManager.getInstance();
            for (String url : ACCOUNT_COOKIE_URLS) {
                String c = cm.getCookie(url);
                if (c != null && !c.trim().isEmpty()) out.put(url, c);
            }
            cm.flush();
        } catch (Exception ignored) {}
        return out;
    }

    private void applyCookies(JSONObject cookies) {
        if (cookies == null) return;
        try {
            CookieManager cm = CookieManager.getInstance();
            Iterator<String> it = cookies.keys();
            while (it.hasNext()) {
                String url = it.next();
                String raw = cookies.optString(url, "");
                if (raw == null || raw.trim().isEmpty()) continue;
                String[] parts = raw.split(";");
                for (String part : parts) {
                    String kv = part == null ? "" : part.trim();
                    if (kv.isEmpty() || kv.indexOf('=') <= 0) continue;
                    cm.setCookie(url, kv + "; Path=/");
                }
            }
            cm.flush();
        } catch (Exception ignored) {}
    }

    private void captureSessionToAccount(final String accountId, final boolean markActive, final Runnable after) {
        final JSONObject acc = findAccount(accountId);
        if (acc == null) {
            if (after != null) after.run();
            return;
        }
        final JSONObject cookies = snapshotCookies();
        if (web == null) {
            finishCaptureSession(accountId, cookies, new JSONObject(), markActive, after);
            return;
        }
        final AtomicBoolean finished = new AtomicBoolean(false);
        final Runnable timeout = new Runnable() {
            @Override public void run() {
                if (finished.compareAndSet(false, true)) {
                    finishCaptureSession(accountId, cookies, new JSONObject(), markActive, after);
                }
            }
        };
        ui.postDelayed(timeout, 1600);
        String js = "(function(){try{var o={};for(var i=0;i<localStorage.length;i++){var k=localStorage.key(i);var v=localStorage.getItem(k);if(v!==null)o[k]=v;}return JSON.stringify(o);}catch(e){return '{}';}})()";
        try {
            web.evaluateJavascript(js, new ValueCallback<String>() {
                @Override public void onReceiveValue(String value) {
                    if (!finished.compareAndSet(false, true)) return;
                    ui.removeCallbacks(timeout);
                    JSONObject ls = new JSONObject();
                    try {
                        String raw = decodeJsStringResult(value);
                        if (raw != null && raw.trim().startsWith("{")) ls = new JSONObject(raw);
                    } catch (Exception ignored) {}
                    finishCaptureSession(accountId, cookies, ls, markActive, after);
                }
            });
        } catch (Exception e) {
            if (finished.compareAndSet(false, true)) {
                ui.removeCallbacks(timeout);
                finishCaptureSession(accountId, cookies, new JSONObject(), markActive, after);
            }
        }
    }

    private void finishCaptureSession(String accountId, JSONObject cookies, JSONObject localStorage,
                                      boolean markActive, Runnable after) {
        JSONObject acc = findAccount(accountId);
        if (acc != null) {
            try {
                acc.put("cookies", cookies != null ? cookies : new JSONObject());
                if (localStorage != null && localStorage.length() > 0) {
                    acc.put("localStorage", localStorage);
                }
                acc.put("savedAt", System.currentTimeMillis());
                acc.put("pending", false);
                putAccountObject(acc);
                saveAccounts();
            } catch (Exception e) {
                appendLog("WARN", "保存账号会话失败：" + e.getMessage());
            }
        }
        if (markActive) {
            activeAccountId = accountId;
            getSharedPreferences("butler_prefs", MODE_PRIVATE).edit()
                    .putString("active_account_id", accountId).apply();
        }
        refreshAccountListIfVisible();
        if (after != null) after.run();
    }

    private boolean restoreActiveAccountOnStart() {
        if (activeAccountId == null || activeAccountId.isEmpty()) return false;
        JSONObject acc = findAccount(activeAccountId);
        if (acc == null) return false;
        final String server = normalizeServer(acc.optString("server", SERVER_JP));
        currentServer = server;
        updateServerTag();
        final String url = serverUrl(server);
        lastUrl = url;
        if (acc.optBoolean("pending", false)) {
            pendingLoginAccountId = activeAccountId;
            pendingLoginStartedAt = System.currentTimeMillis();
            if (web != null) web.loadUrl(url);
            appendLog("INFO", "上次账号登录未完成，正在恢复" + serverShortName(server) + "登录入口…");
            return true;
        } else {
            pendingLoginAccountId = "";
        }
        final JSONObject cookies = acc.optJSONObject("cookies");
        final JSONObject ls = acc.optJSONObject("localStorage");
        if ((cookies == null || cookies.length() == 0) && (ls == null || ls.length() == 0)) {
            if (web != null) web.loadUrl(url);
            appendLog("INFO", "正在加载上次账号（" + acc.optString("name", "未命名") + "）所在服务器…");
            return true;
        }
        pendingLocalStorageAccountId = (ls != null && ls.length() > 0) ? activeAccountId : "";
        if (web != null) {
            CookieManager cm = CookieManager.getInstance();
            cm.removeAllCookies(new ValueCallback<Boolean>() {
                @Override public void onReceiveValue(Boolean value) {
                    applyCookies(cookies);
                    CookieManager.getInstance().flush();
                    if (web != null) web.loadUrl(url);
                }
            });
        }
        appendLog("INFO", "正在恢复上次账号（" + acc.optString("name", "未命名") + "）的登录会话…");
        return true;
    }

    private void maybeCapturePendingLogin(String url) {
        if (pendingLoginAccountId == null || pendingLoginAccountId.isEmpty()) return;
        if (!isGameHtml(url)) return;
        if (System.currentTimeMillis() - pendingLoginStartedAt < 700L) return;
        final String id = pendingLoginAccountId;
        JSONObject acc = findAccount(id);
        if (acc == null) {
            pendingLoginAccountId = "";
            return;
        }
        pendingLoginAccountId = "";
        final String name = acc.optString("name", "账号");
        appendLog("INFO", "检测到已进入游戏，正在保存账号「" + name + "」的登录会话…");
        ui.postDelayed(new Runnable() {
            @Override public void run() {
                captureSessionToAccount(id, true, new Runnable() {
                    @Override public void run() {
                        appendLog("OK", "账号「" + name + "」已保存并切换为当前账号");
                        Toast.makeText(MainActivity.this, "账号「" + name + "」已保存", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        }, 900L);
    }

    private void maybeRestorePendingLocalStorage(String url) {
        if (pendingLocalStorageAccountId == null || pendingLocalStorageAccountId.isEmpty()) return;
        if (!isGameHtml(url) && !isDmmFrameHtml(url)) return;
        JSONObject acc = findAccount(pendingLocalStorageAccountId);
        pendingLocalStorageAccountId = "";
        if (acc == null || web == null) return;
        JSONObject ls = acc.optJSONObject("localStorage");
        if (ls == null || ls.length() == 0) return;
        String json = ls.toString();
        String js = "(function(){try{var o=" + json + ";for(var k in o){if(Object.prototype.hasOwnProperty.call(o,k))localStorage.setItem(k,o[k]);}return '1';}catch(e){return '0';}})()";
        try { web.evaluateJavascript(js, null); } catch (Exception ignored) {}
    }

    private void showAddAccountDialog() {
        final LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(roundedBg(tPanelBg(), 20, 0, Color.TRANSPARENT));
        box.setPadding(dp(20), dp(20), dp(20), dp(14));
        TextView title = makeTv("添加账号", 17, tTextPrimary());
        title.setTypeface(Typeface.DEFAULT_BOLD);
        box.addView(title);
        TextView desc = makeTv("填写备注并选择服务器，然后到登录页手动完成登录。进入游戏后会自动保存这次登录会话，下次直接切换即可。", 10, tTextSub());
        desc.setLineSpacing(0, 1.22f);
        desc.setPadding(0, dp(6), 0, dp(12));
        box.addView(desc);

        final EditText etName = new EditText(this);
        etName.setSingleLine(true);
        etName.setText("账号 " + (accounts.length() + 1));
        etName.setHint("账号备注，例如：日服主号");
        etName.setTextSize(13);
        etName.setTextColor(tTextPrimary());
        etName.setHintTextColor(tTextMuted());
        etName.setBackground(roundedBg(tInputBg(), 12, 1, tInputStroke()));
        etName.setPadding(dp(13), dp(11), dp(13), dp(11));
        LinearLayout.LayoutParams enLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        enLp.setMargins(0, 0, 0, dp(10));
        box.addView(etName, enLp);

        final Spinner spServer = new Spinner(this);
        int defaultSel = 0;
        for (int i = 0; i < ACCOUNT_SERVER_IDS.length; i++) {
            if (ACCOUNT_SERVER_IDS[i].equals(currentServer)) { defaultSel = i; break; }
        }
        View serverBox = makeSelectBox(spServer, ACCOUNT_SERVER_NAMES, defaultSel);
        box.addView(serverBox, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(44)));

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        Button cancel = makeGhostBtn("取消");
        cancel.setTextSize(13);
        cancel.setMinHeight(dp(44));
        cancel.setMinimumHeight(dp(44));
        cancel.setBackground(ghostPillBg());
        cancel.setTextColor(tGhostText());
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, dp(44), 1f);
        clp.setMargins(0, 0, dp(5), 0);
        btnRow.addView(cancel, clp);
        Button ok = makeBtn("开始登录", C_PRIMARY);
        ok.setTextSize(13);
        ok.setMinHeight(dp(44));
        ok.setMinimumHeight(dp(44));
        LinearLayout.LayoutParams olp = new LinearLayout.LayoutParams(0, dp(44), 1.3f);
        olp.setMargins(dp(5), 0, 0, 0);
        btnRow.addView(ok, olp);
        LinearLayout.LayoutParams brlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(44));
        brlp.setMargins(0, dp(14), 0, 0);
        box.addView(btnRow, brlp);

        final AlertDialog dialog = new AlertDialog.Builder(this).setView(box).create();
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dialog.dismiss(); }
        });
        ok.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String name = etName.getText() == null ? "" : etName.getText().toString().trim();
                if (name.isEmpty()) name = "账号 " + (accounts.length() + 1);
                int sel = spServer.getSelectedItemPosition();
                if (sel < 0 || sel >= ACCOUNT_SERVER_IDS.length) sel = 0;
                String server = ACCOUNT_SERVER_IDS[sel];
                dialog.dismiss();
                startAddAccountLogin(name, server);
            }
        });
        dialog.show();
        Window win = dialog.getWindow();
        if (win != null) {
            win.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            win.setLayout((int) (getResources().getDisplayMetrics().widthPixels * 0.86f),
                    WindowManager.LayoutParams.WRAP_CONTENT);
        }
    }

    private void startAddAccountLogin(String name, String server) {
        if (scriptRunning) {
            Toast.makeText(this, "请先停止当前脚本再添加账号", Toast.LENGTH_SHORT).show();
            return;
        }
        final JSONObject acc = new JSONObject();
        final String id = newAccountId();
        try {
            acc.put("id", id);
            acc.put("name", name);
            acc.put("server", normalizeServer(server));
            acc.put("pending", true);
            acc.put("createdAt", System.currentTimeMillis());
            acc.put("savedAt", 0L);
            acc.put("cookies", new JSONObject());
        } catch (Exception ignored) {}
        accounts.put(acc);
        saveAccounts();
        pendingLoginAccountId = id;
        pendingLoginStartedAt = System.currentTimeMillis();
        final String activeBefore = activeAccountId;
        activeAccountId = id;
        getSharedPreferences("butler_prefs", MODE_PRIVATE).edit()
                .putString("active_account_id", id).apply();
        Runnable proceed = new Runnable() {
            @Override public void run() {
                beginPendingLoginLoad(id);
            }
        };
        if (activeBefore != null && !activeBefore.isEmpty() && !activeBefore.equals(id)
                && findAccount(activeBefore) != null) {
            captureSessionToAccount(activeBefore, false, proceed);
        } else {
            proceed.run();
        }
    }

    private void beginPendingLoginLoad(final String accountId) {
        JSONObject acc = findAccount(accountId);
        if (acc == null) return;
        final String server = normalizeServer(acc.optString("server", SERVER_JP));
        final String name = acc.optString("name", "账号");
        pendingLoginAccountId = accountId;
        pendingLoginStartedAt = System.currentTimeMillis();
        pendingLocalStorageAccountId = "";
        activeAccountId = accountId;
        getSharedPreferences("butler_prefs", MODE_PRIVATE).edit()
                .putString("active_account_id", accountId).apply();
        final String url = serverUrl(server);
        CookieManager cm = CookieManager.getInstance();
        cm.removeAllCookies(new ValueCallback<Boolean>() {
            @Override public void onReceiveValue(Boolean value) {
                CookieManager.getInstance().flush();
                currentServer = server;
                getSharedPreferences("butler_prefs", MODE_PRIVATE).edit()
                        .putString("last_server", server).apply();
                updateServerTag();
                lastUrl = url;
                if (web != null) web.loadUrl(url);
                appendLog("INFO", "请完成「" + name + "」的登录（" + serverDisplayName(server) + "），进入游戏后会自动保存会话");
                Toast.makeText(MainActivity.this, "请在登录页完成「" + name + "」的登录", Toast.LENGTH_LONG).show();
                closeAccountManagerPage();
                collapsePanel();
            }
        });
    }

    private void switchAccountTo(final String id) {
        if (scriptRunning) {
            Toast.makeText(this, "请先停止当前脚本再切换账号", Toast.LENGTH_SHORT).show();
            return;
        }
        final JSONObject acc = findAccount(id);
        if (acc == null) return;
        if (acc.optBoolean("pending", false)) {
            final String activeBeforePending = activeAccountId;
            if (activeBeforePending != null && !activeBeforePending.isEmpty() && !activeBeforePending.equals(id)
                    && findAccount(activeBeforePending) != null) {
                captureSessionToAccount(activeBeforePending, false, new Runnable() {
                    @Override public void run() { beginPendingLoginLoad(id); }
                });
            } else {
                beginPendingLoginLoad(id);
            }
            return;
        }
        final Runnable doSwitch = new Runnable() {
            @Override public void run() {
                final JSONObject cookies = acc.optJSONObject("cookies");
                final JSONObject ls = acc.optJSONObject("localStorage");
                final String server = normalizeServer(acc.optString("server", SERVER_JP));
                final String name = acc.optString("name", "账号");
                CookieManager cm = CookieManager.getInstance();
                cm.removeAllCookies(new ValueCallback<Boolean>() {
                    @Override public void onReceiveValue(Boolean value) {
                        applyCookies(cookies);
                        CookieManager.getInstance().flush();
                        activeAccountId = id;
                        getSharedPreferences("butler_prefs", MODE_PRIVATE).edit()
                                .putString("active_account_id", id)
                                .putString("last_server", server).apply();
                        currentServer = server;
                        updateServerTag();
                        pendingLoginAccountId = "";
                        pendingLocalStorageAccountId = (ls != null && ls.length() > 0) ? id : "";
                        final String url = serverUrl(server);
                        lastUrl = url;
                        if (web != null) web.loadUrl(url);
                        appendLog("INFO", "已切换到账号「" + name + "」（" + serverDisplayName(server) + "）");
                        Toast.makeText(MainActivity.this, "已切换到账号「" + name + "」", Toast.LENGTH_SHORT).show();
                        closeAccountManagerPage();
                        collapsePanel();
                    }
                });
            }
        };
        final String activeBefore = activeAccountId;
        if (activeBefore != null && !activeBefore.isEmpty() && !activeBefore.equals(id)
                && findAccount(activeBefore) != null) {
            captureSessionToAccount(activeBefore, false, doSwitch);
        } else {
            doSwitch.run();
        }
    }

    private void showRenameAccountDialog(final String id) {
        final JSONObject acc = findAccount(id);
        if (acc == null) return;
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(roundedBg(tPanelBg(), 20, 0, Color.TRANSPARENT));
        box.setPadding(dp(20), dp(20), dp(20), dp(14));
        TextView title = makeTv("重命名账号", 16, tTextPrimary());
        title.setTypeface(Typeface.DEFAULT_BOLD);
        box.addView(title);
        final EditText et = new EditText(this);
        et.setSingleLine(true);
        et.setText(acc.optString("name", ""));
        et.setTextSize(13);
        et.setTextColor(tTextPrimary());
        et.setHintTextColor(tTextMuted());
        et.setBackground(roundedBg(tInputBg(), 12, 1, tInputStroke()));
        et.setPadding(dp(13), dp(11), dp(13), dp(11));
        LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        elp.setMargins(0, dp(12), 0, 0);
        box.addView(et, elp);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        Button cancel = makeGhostBtn("取消");
        cancel.setTextSize(13);
        cancel.setMinHeight(dp(42));
        cancel.setMinimumHeight(dp(42));
        cancel.setBackground(ghostPillBg());
        cancel.setTextColor(tGhostText());
        Button ok = makeBtn("保存", C_PRIMARY);
        ok.setTextSize(13);
        ok.setMinHeight(dp(42));
        ok.setMinimumHeight(dp(42));
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, dp(42), 1f);
        lp1.setMargins(0, 0, dp(5), 0);
        row.addView(cancel, lp1);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, dp(42), 1.2f);
        lp2.setMargins(dp(5), 0, 0, 0);
        row.addView(ok, lp2);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(42));
        rlp.setMargins(0, dp(14), 0, 0);
        box.addView(row, rlp);
        final AlertDialog dialog = new AlertDialog.Builder(this).setView(box).create();
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dialog.dismiss(); }
        });
        ok.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String name = et.getText() == null ? "" : et.getText().toString().trim();
                if (name.isEmpty()) {
                    Toast.makeText(MainActivity.this, "备注名不能为空", Toast.LENGTH_SHORT).show();
                    return;
                }
                JSONObject target = findAccount(id);
                if (target != null) {
                    try { target.put("name", name); } catch (Exception ignored) {}
                    putAccountObject(target);
                    saveAccounts();
                }
                dialog.dismiss();
                refreshAccountListIfVisible();
            }
        });
        dialog.show();
        Window win = dialog.getWindow();
        if (win != null) {
            win.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            win.setLayout((int) (getResources().getDisplayMetrics().widthPixels * 0.84f),
                    WindowManager.LayoutParams.WRAP_CONTENT);
        }
    }

    private void confirmDeleteAccount(final String id) {
        JSONObject acc = findAccount(id);
        if (acc == null) return;
        final String name = acc.optString("name", "账号");
        new AlertDialog.Builder(this)
                .setTitle("删除账号")
                .setMessage("确定删除账号「" + name + "」吗？只会删除本地保存的登录会话，不会影响游戏账号本身。")
                .setPositiveButton("删除", new android.content.DialogInterface.OnClickListener() {
                    @Override public void onClick(android.content.DialogInterface d, int w) {
                        JSONArray next = new JSONArray();
                        for (int i = 0; i < accounts.length(); i++) {
                            JSONObject a = accounts.optJSONObject(i);
                            if (a != null && !id.equals(a.optString("id", ""))) next.put(a);
                        }
                        accounts = next;
                        saveAccounts();
                        if (id.equals(activeAccountId)) {
                            activeAccountId = "";
                            getSharedPreferences("butler_prefs", MODE_PRIVATE).edit()
                                    .remove("active_account_id").apply();
                        }
                        if (id.equals(pendingLoginAccountId)) pendingLoginAccountId = "";
                        refreshAccountListIfVisible();
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void showSaveCurrentAccountDialog() {
        if (scriptRunning) {
            Toast.makeText(this, "请先停止当前脚本再保存账号", Toast.LENGTH_SHORT).show();
            return;
        }
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(roundedBg(tPanelBg(), 20, 0, Color.TRANSPARENT));
        box.setPadding(dp(20), dp(20), dp(20), dp(14));
        TextView title = makeTv("保存当前登录", 16, tTextPrimary());
        title.setTypeface(Typeface.DEFAULT_BOLD);
        box.addView(title);
        TextView desc = makeTv("将当前" + serverDisplayName(currentServer) + "的登录会话保存为新账号，下次可直接切换。", 10, tTextSub());
        desc.setLineSpacing(0, 1.22f);
        desc.setPadding(0, dp(6), 0, dp(10));
        box.addView(desc);
        final EditText et = new EditText(this);
        et.setSingleLine(true);
        et.setText("账号 " + (accounts.length() + 1));
        et.setTextSize(13);
        et.setTextColor(tTextPrimary());
        et.setHintTextColor(tTextMuted());
        et.setBackground(roundedBg(tInputBg(), 12, 1, tInputStroke()));
        et.setPadding(dp(13), dp(11), dp(13), dp(11));
        box.addView(et, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        Button cancel = makeGhostBtn("取消");
        cancel.setTextSize(13);
        cancel.setMinHeight(dp(42));
        cancel.setMinimumHeight(dp(42));
        cancel.setBackground(ghostPillBg());
        cancel.setTextColor(tGhostText());
        Button ok = makeBtn("保存", C_PRIMARY);
        ok.setTextSize(13);
        ok.setMinHeight(dp(42));
        ok.setMinimumHeight(dp(42));
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, dp(42), 1f);
        lp1.setMargins(0, 0, dp(5), 0);
        row.addView(cancel, lp1);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, dp(42), 1.2f);
        lp2.setMargins(dp(5), 0, 0, 0);
        row.addView(ok, lp2);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(42));
        rlp.setMargins(0, dp(14), 0, 0);
        box.addView(row, rlp);
        final AlertDialog dialog = new AlertDialog.Builder(this).setView(box).create();
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dialog.dismiss(); }
        });
        ok.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String name = et.getText() == null ? "" : et.getText().toString().trim();
                if (name.isEmpty()) name = "账号 " + (accounts.length() + 1);
                JSONObject acc = new JSONObject();
                String id = newAccountId();
                try {
                    acc.put("id", id);
                    acc.put("name", name);
                    acc.put("server", normalizeServer(currentServer));
                    acc.put("pending", false);
                    acc.put("createdAt", System.currentTimeMillis());
                    acc.put("savedAt", System.currentTimeMillis());
                    acc.put("cookies", new JSONObject());
                } catch (Exception ignored) {}
                accounts.put(acc);
                saveAccounts();
                dialog.dismiss();
                final String savedName = name;
                captureSessionToAccount(id, true, new Runnable() {
                    @Override public void run() {
                        appendLog("OK", "已保存当前登录为账号「" + savedName + "」");
                        Toast.makeText(MainActivity.this, "已保存账号「" + savedName + "」", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
        dialog.show();
        Window win = dialog.getWindow();
        if (win != null) {
            win.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            win.setLayout((int) (getResources().getDisplayMetrics().widthPixels * 0.86f),
                    WindowManager.LayoutParams.WRAP_CONTENT);
        }
    }

    private boolean isAccountPageVisible() {
        return accountPage != null && accountPage.getVisibility() == View.VISIBLE;
    }

    private void openAccountManagerPage() {
        if (panel == null || panelBody == null) return;
        if (panel.getVisibility() != View.VISIBLE) expandPanel();
        if (isAccountPageVisible()) {
            refreshAccountList();
            return;
        }
        closeAccountManagerPage();
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(tPanelBg());
        page.setPadding(dp(16), dp(12), dp(16), dp(12));

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        Button back = makeSmallInspectBtn("返回", false);
        back.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { closeAccountManagerPage(); }
        });
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(32));
        blp.setMargins(0, 0, dp(8), 0);
        head.addView(back, blp);
        TextView title = makeTv("账号管理", 16, tTextPrimary());
        title.setTypeface(Typeface.DEFAULT_BOLD);
        head.addView(title, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        Button add = makeSmallInspectBtn("＋ 添加账号", true);
        add.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { showAddAccountDialog(); }
        });
        head.addView(add, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(32)));
        page.addView(head);

        TextView desc = makeTv("每个账号保存独立的服务器入口与登录会话（仅存应用私有目录）。切换账号时自动恢复；登录过期后重新登录即可覆盖保存。", 10, tTextSub());
        desc.setLineSpacing(0, 1.22f);
        desc.setPadding(0, dp(8), 0, dp(8));
        page.addView(desc);

        Button saveCurrent = makeSmallInspectBtn("保存当前登录为新账号", false);
        saveCurrent.setTextSize(10);
        saveCurrent.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { showSaveCurrentAccountDialog(); }
        });
        LinearLayout.LayoutParams sclp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(34));
        sclp.setMargins(0, 0, 0, dp(10));
        page.addView(saveCurrent, sclp);

        accountScroll = new ScrollView(this);
        accountScroll.setVerticalScrollBarEnabled(true);
        accountScroll.setScrollbarFadingEnabled(false);
        accountListBox = new LinearLayout(this);
        accountListBox.setOrientation(LinearLayout.VERTICAL);
        accountListBox.setPadding(0, dp(2), 0, dp(10));
        accountScroll.addView(accountListBox, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        page.addView(accountScroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        accountPage = page;
        panelBody.addView(page, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        panelScroll.setVisibility(View.GONE);
        refreshAccountList();
    }

    private void closeAccountManagerPage() {
        if (accountPage == null) return;
        if (panelBody != null) panelBody.removeView(accountPage);
        accountPage = null;
        accountListBox = null;
        accountScroll = null;
        if (panelScroll != null) panelScroll.setVisibility(View.VISIBLE);
    }

    private void refreshAccountListIfVisible() {
        runOnUiThread(new Runnable() {
            @Override public void run() {
                if (isAccountPageVisible()) refreshAccountList();
            }
        });
    }

    private Button makeAccountActionBtn(String text, boolean primary) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(10);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setAllCaps(false);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setPadding(dp(11), 0, dp(11), 0);
        if (primary) {
            b.setBackground(roundedBg(Color.parseColor("#D9AB5C"), 9, 0, Color.TRANSPARENT));
            b.setTextColor(Color.parseColor("#172033"));
        } else {
            b.setBackground(roundedBg(tInputBg(), 9, 1, tSurfaceStroke()));
            b.setTextColor(tTextPrimary());
        }
        return b;
    }

    private void refreshAccountList() {
        if (accountListBox == null) return;
        accountListBox.removeAllViews();
        if (accounts.length() == 0) {
            LinearLayout empty = new LinearLayout(this);
            empty.setOrientation(LinearLayout.VERTICAL);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(16), dp(40), dp(16), dp(40));
            TextView t = makeTv("还没有保存的账号", 13, tTextSub());
            t.setTypeface(Typeface.DEFAULT_BOLD);
            t.setGravity(Gravity.CENTER);
            empty.addView(t);
            TextView d = makeTv("点右上角「添加账号」，登录一次后会自动记住；也可以把当前登录保存为新账号。", 10, tTextSub());
            d.setGravity(Gravity.CENTER);
            d.setLineSpacing(0, 1.25f);
            d.setPadding(dp(8), dp(8), dp(8), 0);
            empty.addView(d);
            accountListBox.addView(empty);
            return;
        }
        SimpleDateFormat fmt = new SimpleDateFormat("MM-dd HH:mm", Locale.US);
        for (int i = 0; i < accounts.length(); i++) {
            final JSONObject acc = accounts.optJSONObject(i);
            if (acc == null) continue;
            final String id = acc.optString("id", "");
            final boolean active = id.equals(activeAccountId);
            final boolean pending = acc.optBoolean("pending", false);
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackground(roundedBg(active
                            ? (nightMode ? Color.parseColor("#1B2A46") : Color.parseColor("#F4F8FF"))
                            : tSurface(),
                    14, active ? 2 : 1, active ? Color.parseColor("#D9AB5C") : tSurfaceStroke()));
            card.setPadding(dp(13), dp(11), dp(13), dp(10));

            LinearLayout top = new LinearLayout(this);
            top.setOrientation(LinearLayout.HORIZONTAL);
            top.setGravity(Gravity.CENTER_VERTICAL);
            TextView nameTv = makeTv(acc.optString("name", "未命名账号"), 13, tTextPrimary());
            nameTv.setTypeface(Typeface.DEFAULT_BOLD);
            nameTv.setSingleLine(true);
            nameTv.setEllipsize(android.text.TextUtils.TruncateAt.END);
            top.addView(nameTv, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            if (active) {
                TextView badge = makeTv("当前", 9, Color.parseColor("#172033"));
                badge.setTypeface(Typeface.DEFAULT_BOLD);
                badge.setBackground(roundedBg(Color.parseColor("#D9AB5C"), 999, 0, Color.TRANSPARENT));
                badge.setPadding(dp(8), dp(3), dp(8), dp(3));
                top.addView(badge);
            } else if (pending) {
                TextView badge = makeTv("等待登录", 9, nightMode ? Color.parseColor("#FCD34D") : Color.parseColor("#92400E"));
                badge.setTypeface(Typeface.DEFAULT_BOLD);
                badge.setBackground(roundedBg(nightMode ? Color.parseColor("#3B2F14") : Color.parseColor("#FEF3C7"), 999, 0, Color.TRANSPARENT));
                badge.setPadding(dp(8), dp(3), dp(8), dp(3));
                top.addView(badge);
            }
            card.addView(top);

            long savedAt = acc.optLong("savedAt", 0L);
            String serverLabel = serverShortName(normalizeServer(acc.optString("server", SERVER_JP)));
            String subText;
            if (pending) subText = serverLabel + " · 登录完成后自动保存会话";
            else if (savedAt > 0) subText = serverLabel + " · 上次保存 " + fmt.format(new Date(savedAt));
            else subText = serverLabel + " · 暂无登录会话";
            TextView subTv = makeTv(subText, 10, tTextSub());
            subTv.setPadding(0, dp(4), 0, dp(8));
            card.addView(subTv);

            LinearLayout actions = new LinearLayout(this);
            actions.setOrientation(LinearLayout.HORIZONTAL);
            Button sw = makeAccountActionBtn(pending ? "继续登录" : (active ? "重新加载" : "切换"), true);
            sw.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    if (active && !pending) {
                        if (web != null) {
                            web.reload();
                            Toast.makeText(MainActivity.this, "正在重新加载当前账号", Toast.LENGTH_SHORT).show();
                            closeAccountManagerPage();
                            collapsePanel();
                        }
                    } else {
                        switchAccountTo(id);
                    }
                }
            });
            actions.addView(sw, new LinearLayout.LayoutParams(dp(74), dp(32)));
            Button rn = makeAccountActionBtn("改名", false);
            LinearLayout.LayoutParams rnlp = new LinearLayout.LayoutParams(dp(52), dp(32));
            rnlp.setMargins(dp(6), 0, 0, 0);
            rn.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { showRenameAccountDialog(id); }
            });
            actions.addView(rn, rnlp);
            Button del = makeAccountActionBtn("删除", false);
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(52), dp(32));
            dlp.setMargins(dp(6), 0, 0, 0);
            del.setTextColor(nightMode ? Color.parseColor("#FCA5A5") : Color.parseColor("#B91C1C"));
            del.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { confirmDeleteAccount(id); }
            });
            actions.addView(del, dlp);
            card.addView(actions);

            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.setMargins(0, 0, 0, dp(8));
            accountListBox.addView(card, clp);
        }
    }

    // ---------------- 检视当前队伍（只读读取当前编队页） ----------------

    private static final String[] TEAM_STAT_KEYS = {"hp", "atk", "matk", "def", "mdef", "spd", "mind", "crt"};
    private static final String[] TEAM_STAT_LABELS = {"HP", "ATK", "MATK", "DEF", "MDEF", "SPD", "MIND", "CRT"};

    private static class TeamInspectUnit {
        int slot;
        String name;
        String characterId = "";
        String iconUrl = "";
        String[] iconUrls = new String[0];
        Double[] finalVals = new Double[8];
        Double[] baseVals = new Double[8];
    }

    private static class TeamInspectUnitView {
        TeamInspectUnit unit;
        LinearLayout[] tiles = new LinearLayout[8];
        TextView[] labelTvs = new TextView[8];
        TextView[] valueTvs = new TextView[8];
    }

    private boolean isTeamInspectPageVisible() {
        return teamInspectPage != null && teamInspectPage.getVisibility() == View.VISIBLE;
    }

    private boolean isTeamInspectPageActive() {
        return isTeamInspectPageVisible() && panel != null && panel.getVisibility() == View.VISIBLE;
    }

    private void startTeamInspectAutoPoll() {
        ui.removeCallbacks(teamInspectAutoTick);
        if (isTeamInspectPageActive()) ui.postDelayed(teamInspectAutoTick, TEAM_INSPECT_AUTO_POLL_MS);
    }

    private void stopTeamInspectAutoPoll() {
        ui.removeCallbacks(teamInspectAutoTick);
    }

    private Button makeSmallInspectBtn(String text, boolean primary) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(10);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setAllCaps(false);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setPadding(dp(14), 0, dp(14), 0);
        if (primary) {
            b.setBackground(gradientPillBg(Color.parseColor("#3B82F6"), C_PRIMARY, Color.parseColor("#1D4ED8")));
            b.setTextColor(Color.WHITE);
        } else {
            b.setBackground(roundedBg(tSurface(), 10, 1, tSurfaceStroke()));
            b.setTextColor(tTextPrimary());
        }
        return b;
    }

    private void openTeamInspectPage() {
        if (web == null) {
            Toast.makeText(this, "游戏页面尚未加载完成", Toast.LENGTH_SHORT).show();
            return;
        }
        if (panel == null || panelBody == null) return;
        if (panel.getVisibility() != View.VISIBLE) expandPanel();
        if (isTeamInspectPageVisible()) {
            refreshTeamInspect();
            return;
        }
        closeTeamInspectPage();
        teamInspectMode = "final";
        teamInspectUnitViews.clear();

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(tPanelBg());
        page.setPadding(dp(16), dp(12), dp(16), dp(12));

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        Button back = makeGhostBtn("‹ 返回");
        back.setTextSize(11);
        back.setMinHeight(dp(34));
        back.setMinimumHeight(dp(34));
        back.setPadding(dp(13), 0, dp(13), 0);
        back.setBackground(ghostPillBg());
        back.setTextColor(tGhostText());
        back.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { closeTeamInspectPage(); }
        });
        head.addView(back, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(34)));
        TextView title = makeTv("检视当前队伍", 16, tTextPrimary());
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setPadding(dp(12), 0, dp(8), 0);
        head.addView(title, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        // 手机端空间有限，不显示「出手速度」一栏（PC 小黑屋保持原样）
        teamInspectSpdTv = null;

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        teamInspectRefreshBtn = makeSmallInspectBtn("刷新", false);
        teamInspectRefreshBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { refreshTeamInspect(); }
        });
        actions.addView(teamInspectRefreshBtn, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(32)));
        head.addView(actions);
        page.addView(head, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout meta = new LinearLayout(this);
        meta.setOrientation(LinearLayout.HORIZONTAL);
        meta.setGravity(Gravity.CENTER_VERTICAL);
        meta.setPadding(0, dp(7), 0, 0);
        teamInspectDeckTv = makeTv("正在读取当前队伍…", 11, tTextPrimary());
        teamInspectDeckTv.setTypeface(Typeface.DEFAULT_BOLD);
        teamInspectDeckTv.setSingleLine(true);
        teamInspectDeckTv.setEllipsize(android.text.TextUtils.TruncateAt.END);
        meta.addView(teamInspectDeckTv, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        teamInspectTimeTv = makeTv("", 9, tTextSub());
        teamInspectTimeTv.setPadding(dp(6), 0, 0, 0);
        meta.addView(teamInspectTimeTv);
        page.addView(meta);

        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        tabs.setPadding(0, dp(8), 0, 0);
        teamInspectTabFinal = makeTeamInspectTab("最终数值");
        teamInspectTabBase = makeTeamInspectTab("基础数值");
        teamInspectTabFinal.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if ("final".equals(teamInspectMode)) return;
                teamInspectMode = "final";
                applyTeamInspectMode();
            }
        });
        teamInspectTabBase.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if ("base".equals(teamInspectMode)) return;
                teamInspectMode = "base";
                applyTeamInspectMode();
            }
        });
        LinearLayout.LayoutParams tflp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(32));
        tflp.setMargins(0, 0, dp(6), 0);
        tabs.addView(teamInspectTabFinal, tflp);
        tabs.addView(teamInspectTabBase, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(32)));
        page.addView(tabs);

        teamInspectRuleTv = makeTv("", 9, tTextSub());
        teamInspectRuleTv.setLineSpacing(0, 1.2f);
        teamInspectRuleTv.setPadding(dp(2), dp(6), dp(2), 0);
        teamInspectRuleTv.setText(teamInspectRuleText("final"));
        page.addView(teamInspectRuleTv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        FrameLayout body = new FrameLayout(this);
        teamInspectScroll = new ScrollView(this);
        teamInspectScroll.setVerticalScrollBarEnabled(true);
        teamInspectScroll.setScrollbarFadingEnabled(false);
        teamInspectScroll.setFillViewport(true);
        teamInspectCards = new LinearLayout(this);
        teamInspectCards.setOrientation(LinearLayout.VERTICAL);
        teamInspectCards.setPadding(dp(1), dp(6), dp(1), dp(4));
        teamInspectScroll.addView(teamInspectCards, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        body.addView(teamInspectScroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        teamInspectState = new LinearLayout(this);
        teamInspectState.setOrientation(LinearLayout.VERTICAL);
        teamInspectState.setGravity(Gravity.CENTER);
        teamInspectState.setPadding(dp(18), dp(40), dp(18), dp(30));
        teamInspectStateTitle = makeTv("", 13, tTextSub());
        teamInspectStateTitle.setTypeface(Typeface.DEFAULT_BOLD);
        teamInspectStateTitle.setGravity(Gravity.CENTER);
        teamInspectState.addView(teamInspectStateTitle);
        teamInspectStateDetail = makeTv("", 10, tTextSub());
        teamInspectStateDetail.setGravity(Gravity.CENTER);
        teamInspectStateDetail.setLineSpacing(0, 1.25f);
        teamInspectStateDetail.setPadding(dp(8), dp(8), dp(8), 0);
        teamInspectState.addView(teamInspectStateDetail);
        teamInspectRetryBtn = new Button(this);
        teamInspectRetryBtn.setText("重新读取");
        teamInspectRetryBtn.setTextSize(11);
        teamInspectRetryBtn.setAllCaps(false);
        teamInspectRetryBtn.setMinHeight(dp(36));
        teamInspectRetryBtn.setMinimumHeight(dp(36));
        teamInspectRetryBtn.setPadding(dp(16), 0, dp(16), 0);
        teamInspectRetryBtn.setBackground(gradientPillBg(Color.parseColor("#3B82F6"), C_PRIMARY, Color.parseColor("#1D4ED8")));
        teamInspectRetryBtn.setTextColor(Color.WHITE);
        teamInspectRetryBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { refreshTeamInspect(); }
        });
        LinearLayout.LayoutParams retryLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(36));
        retryLp.setMargins(0, dp(14), 0, 0);
        teamInspectState.addView(teamInspectRetryBtn, retryLp);
        body.addView(teamInspectState, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        page.addView(body, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        teamInspectPage = page;
        panelBody.addView(page, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        panelScroll.setVisibility(View.GONE);
        page.setVisibility(View.VISIBLE);
        refreshTeamInspect();
        startTeamInspectAutoPoll();
    }

    private void closeTeamInspectPage() {
        stopTeamInspectAutoPoll();
        teamInspectSilent = false;
        teamInspectHasCards = false;
        teamInspectLastSig = "";
        if (teamInspectPage == null) return;
        if (panelBody != null) panelBody.removeView(teamInspectPage);
        teamInspectPage = null;
        if (panelScroll != null) panelScroll.setVisibility(View.VISIBLE);
        teamInspectCards = null;
        teamInspectScroll = null;
        teamInspectState = null;
        teamInspectDeckTv = null;
        teamInspectTimeTv = null;
        teamInspectSpdTv = null;
        teamInspectStateTitle = null;
        teamInspectStateDetail = null;
        teamInspectRefreshBtn = null;
        teamInspectRetryBtn = null;
        teamInspectTabFinal = null;
        teamInspectTabBase = null;
        teamInspectRuleTv = null;
        teamInspectUnitViews.clear();
        teamInspectLoading = false;
        teamInspectGen++;
    }
    private Button makeTeamInspectTab(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(10);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setAllCaps(false);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setPadding(dp(15), 0, dp(15), 0);
        return b;
    }

    private void styleTeamInspectTabs() {
        boolean finalSelected = "final".equals(teamInspectMode);
        styleTeamInspectTab(teamInspectTabFinal, finalSelected);
        styleTeamInspectTab(teamInspectTabBase, !finalSelected);
    }

    private String teamInspectRuleText(String mode) {
        if ("base".equals(mode)) {
            return "计算规则：只统计魂友自身基础属性与武器、装备提供的属性，不含魂友、神器等被动加成。";
        }
        return "计算规则：汇总魂友基础、武器与装备属性，并叠加魂友、神器等已生效的被动加成；不含战斗内回合成长类效果。";
    }

    private void styleTeamInspectTab(Button b, boolean selected) {
        if (b == null) return;
        if (selected) {
            b.setBackground(roundedBg(tAccent(), 10, 1, tAccent()));
            b.setTextColor(Color.WHITE);
        } else {
            b.setBackground(roundedBg(tSurface(), 10, 1, tSurfaceStroke()));
            b.setTextColor(tTextSub());
        }
    }

    private void refreshTeamInspect() {
        if (!isTeamInspectPageVisible()) return;
        final int gen = ++teamInspectGen;
        teamInspectLoading = true;
        teamInspectSilent = false;
        teamInspectHasCards = false;
        teamInspectLastSig = "";
        if (teamInspectRefreshBtn != null) {
            teamInspectRefreshBtn.setEnabled(false);
            teamInspectRefreshBtn.setText("读取中…");
        }
        if (teamInspectSpdTv != null) teamInspectSpdTv.setText("出手速度：—");
        if (teamInspectDeckTv != null) teamInspectDeckTv.setText("正在读取当前队伍…");
        if (teamInspectTimeTv != null) teamInspectTimeTv.setText("");
        setTeamInspectState("loading", "正在读取当前队伍…",
                "直接读取当前编队数据，不需要停留在编队页面；不会改动游戏数据。");
        sendTeamInspectCommand(gen, false);
    }

    // 每隔 3 秒静默读取一次当前编队：不闪「读取中」、不隐藏已有卡片，数据变化时才重建卡片。
    private void refreshTeamInspectSilently() {
        if (!isTeamInspectPageActive() || teamInspectLoading || web == null) return;
        final int gen = ++teamInspectGen;
        teamInspectLoading = true;
        teamInspectSilent = true;
        sendTeamInspectCommand(gen, true);
    }

    private void sendTeamInspectCommand(final int gen, final boolean silent) {
        if (web == null) {
            if (silent && teamInspectHasCards) {
                teamInspectLoading = false;
                teamInspectSilent = false;
            } else {
                onTeamInspectError(gen, "游戏页面尚未加载完成，请稍后重试。");
            }
            return;
        }
        try {
            JSONObject cmd = new JSONObject();
            cmd.put("type", "teamInspect");
            synchronized (commandLock) {
                pendingCommand = cmd.toString();
            }
        } catch (Exception e) {
            if (silent && teamInspectHasCards) {
                teamInspectLoading = false;
                teamInspectSilent = false;
            } else {
                onTeamInspectError(gen, "读取当前队伍失败：" + e.getMessage());
            }
            return;
        }
        ui.postDelayed(new Runnable() {
            @Override public void run() {
                if (gen == teamInspectGen && teamInspectLoading && isTeamInspectPageVisible()) {
                    if (silent && teamInspectHasCards) {
                        teamInspectLoading = false;
                        teamInspectSilent = false;
                        if (teamInspectTimeTv != null) teamInspectTimeTv.setText("等待响应…");
                    } else {
                        onTeamInspectError(gen, "读取超时：脚本未响应，请确认游戏已登录并进入主页后重试。");
                    }
                }
            }
        }, 8000);
    }

    private void onTeamInspectRaw(int gen, String value) {
        if (gen != teamInspectGen || !teamInspectLoading) return;
        boolean silent = teamInspectSilent;
        try {
            String raw = decodeJsStringResult(value);
            if (raw == null || raw.trim().isEmpty() || "null".equals(raw.trim())) {
                if (keepTeamInspectCardsOnSilentError(silent, "等待重试…")) return;
                onTeamInspectError(gen, "读取当前队伍失败：游戏页面没有返回数据，请确认已进入游戏主页后重试。");
                return;
            }
            JSONObject payload = new JSONObject(raw);
            if (!payload.optBoolean("ok", false)) {
                String code = payload.optString("code", "");
                if (keepTeamInspectCardsOnSilentError(silent,
                        "not_deck_page".equals(code) ? "等待读取…" : "等待重试…")) return;
                if ("not_deck_page".equals(code)) {
                    onTeamInspectError(gen,
                            "未能读取编队数据。\n请确认游戏已登录并进入主页后，再点「刷新」重试。");
                } else if ("no_engine".equals(code) || "no_scene".equals(code)) {
                    onTeamInspectError(gen, "游戏尚未加载完成。\n请先进入游戏主页，再点「刷新」重试。");
                } else {
                    String msg = payload.optString("message", code);
                    if (msg.length() > 180) msg = msg.substring(0, 180);
                    onTeamInspectError(gen, "读取当前队伍失败：" + msg);
                }
                return;
            }
            List<TeamInspectUnit> units = new ArrayList<>();
            JSONArray arr = payload.optJSONArray("units");
            if (arr != null) {
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject row = arr.optJSONObject(i);
                    if (row == null || row.optBoolean("empty", false)) continue;
                    int slot = row.optInt("slot", i + 1);
                    if (slot <= 0) slot = i + 1;
                    JSONObject rf = row.optJSONObject("final");
                    JSONObject rb = row.optJSONObject("base");
                    TeamInspectUnit unit = new TeamInspectUnit();
                    unit.slot = slot;
                    String nm = row.optString("name", "").trim();
                    unit.name = nm.isEmpty() ? ("#" + slot) : nm;
                    unit.characterId = row.optString("characterId", "").trim();
                    unit.iconUrl = row.optString("iconUrl", "").trim();
                    java.util.ArrayList<String> ius = new java.util.ArrayList<>();
                    try {
                        JSONArray iarr = row.optJSONArray("iconUrls");
                        if (iarr != null) {
                            for (int ia = 0; ia < iarr.length(); ia++) {
                                String iu = iarr.optString(ia, "").trim();
                                if (iu.startsWith("http://") || iu.startsWith("https://")) ius.add(iu);
                            }
                        }
                    } catch (Exception ignored) {}
                    if (ius.isEmpty() && (unit.iconUrl.startsWith("http://") || unit.iconUrl.startsWith("https://"))) {
                        ius.add(unit.iconUrl);
                    }
                    unit.iconUrls = ius.toArray(new String[0]);
                    boolean any = false;
                    for (int k = 0; k < TEAM_STAT_KEYS.length; k++) {
                        unit.finalVals[k] = optNullableDouble(rf, TEAM_STAT_KEYS[k]);
                        unit.baseVals[k] = optNullableDouble(rb, TEAM_STAT_KEYS[k]);
                        if (unit.finalVals[k] != null || unit.baseVals[k] != null) any = true;
                    }
                    if (any) units.add(unit);
                }
            }
            String deckName = payload.optString("deckName", "").trim();
            if (deckName.isEmpty()) {
                if (payload.has("deckId") && !payload.isNull("deckId")) {
                    deckName = "队伍 #" + payload.optString("deckId", "");
                } else {
                    deckName = "当前队伍";
                }
            }
            teamInspectLoading = false;
            teamInspectSilent = false;
            if (teamInspectRefreshBtn != null) {
                teamInspectRefreshBtn.setEnabled(true);
                teamInspectRefreshBtn.setText("刷新");
            }
            if (teamInspectDeckTv != null) teamInspectDeckTv.setText("当前队伍：" + deckName);
            if (teamInspectTimeTv != null) {
                teamInspectTimeTv.setText("读取时间 " + new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date()));
            }
            if (units.isEmpty()) {
                teamInspectHasCards = false;
                teamInspectLastSig = "";
                if (teamInspectSpdTv != null) teamInspectSpdTv.setText("出手速度：—");
                setTeamInspectState("empty", "当前队伍没有读到角色",
                        "请确认已进入游戏主页且当前编队里有角色，然后点「刷新」。");
                return;
            }
            String sig = buildTeamInspectSig(deckName, units);
            boolean changed = !sig.equals(teamInspectLastSig);
            teamInspectLastSig = sig;
            if (changed) {
                final ScrollView sc = teamInspectScroll;
                final int oldScrollY = sc != null ? sc.getScrollY() : 0;
                buildTeamInspectCards(units);
                setTeamInspectState("cards", "", "");
                applyTeamInspectMode();
                if (sc != null) {
                    final int targetY = silent ? oldScrollY : 0;
                    sc.post(new Runnable() {
                        @Override public void run() {
                            if (sc == teamInspectScroll) sc.scrollTo(0, targetY);
                        }
                    });
                }
            } else {
                setTeamInspectState("cards", "", "");
            }
            teamInspectHasCards = true;
        } catch (Exception e) {
            if (keepTeamInspectCardsOnSilentError(silent, "等待重试…")) return;
            onTeamInspectError(gen, "读取当前队伍失败：" + e.getMessage());
        }
    }

    private boolean keepTeamInspectCardsOnSilentError(boolean silent, String hint) {
        if (!silent || !teamInspectHasCards) return false;
        teamInspectLoading = false;
        teamInspectSilent = false;
        if (teamInspectTimeTv != null) teamInspectTimeTv.setText(hint);
        return true;
    }

    private String buildTeamInspectSig(String deckName, List<TeamInspectUnit> units) {
        StringBuilder sb = new StringBuilder();
        sb.append(deckName == null ? "" : deckName);
        for (int i = 0; i < units.size(); i++) {
            TeamInspectUnit u = units.get(i);
            sb.append('|').append(u.slot).append(':').append(u.name).append(':')
                    .append(u.characterId).append(':').append(u.iconUrl);
            for (int k = 0; k < TEAM_STAT_KEYS.length; k++) {
                sb.append(',').append(u.finalVals[k]).append('/').append(u.baseVals[k]);
            }
        }
        return sb.toString();
    }

    private static String decodeJsStringResult(String value) {
        if (value == null) return "";
        String v = value.trim();
        try {
            Object parsed = new JSONTokener(v).nextValue();
            if (parsed instanceof String) return (String) parsed;
        } catch (Exception ignored) {}
        return v;
    }

    private static Double optNullableDouble(JSONObject o, String key) {
        if (o == null || !o.has(key) || o.isNull(key)) return null;
        double d = o.optDouble(key, Double.NaN);
        return Double.isNaN(d) ? null : d;
    }

    private void onTeamInspectError(int gen, String message) {
        if (gen != teamInspectGen) return;
        teamInspectLoading = false;
        teamInspectSilent = false;
        teamInspectHasCards = false;
        teamInspectLastSig = "";
        if (teamInspectRefreshBtn != null) {
            teamInspectRefreshBtn.setEnabled(true);
            teamInspectRefreshBtn.setText("刷新");
        }
        if (teamInspectDeckTv != null) teamInspectDeckTv.setText("当前队伍：未能读取");
        if (teamInspectTimeTv != null) teamInspectTimeTv.setText("");
        if (teamInspectSpdTv != null) teamInspectSpdTv.setText("出手速度：—");
        setTeamInspectState("error", "读取失败", message);
    }

    private void setTeamInspectState(String kind, String title, String detail) {
        if (teamInspectState == null || teamInspectScroll == null) return;
        if ("cards".equals(kind)) {
            teamInspectState.setVisibility(View.GONE);
            teamInspectScroll.setVisibility(View.VISIBLE);
            return;
        }
        teamInspectScroll.setVisibility(View.GONE);
        teamInspectState.setVisibility(View.VISIBLE);
        if (teamInspectStateTitle != null) {
            teamInspectStateTitle.setText(title);
            teamInspectStateTitle.setTextColor("error".equals(kind)
                    ? (nightMode ? Color.parseColor("#FCA5A5") : Color.parseColor("#B91C1C"))
                    : tTextSub());
        }
        if (teamInspectStateDetail != null) {
            teamInspectStateDetail.setText(detail);
            teamInspectStateDetail.setTextColor("error".equals(kind) ? tTextNormal() : tTextSub());
        }
        if (teamInspectRetryBtn != null) {
            teamInspectRetryBtn.setVisibility("error".equals(kind) ? View.VISIBLE : View.GONE);
        }
    }

    private void buildTeamInspectCards(List<TeamInspectUnit> units) {
        if (teamInspectCards == null) return;
        teamInspectCards.removeAllViews();
        teamInspectUnitViews.clear();
        for (int ui = 0; ui < units.size(); ui++) {
            TeamInspectUnit unit = units.get(ui);
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackground(roundedBg(tSurface(), 14, 1, tSurfaceStroke()));
            card.setPadding(dp(9), dp(7), dp(9), dp(7));

            LinearLayout top = new LinearLayout(this);
            top.setOrientation(LinearLayout.HORIZONTAL);
            top.setGravity(Gravity.CENTER_VERTICAL);
            TextView slotTv = makeTv(String.valueOf(unit.slot), 9, tAccentText());
            slotTv.setTypeface(Typeface.DEFAULT_BOLD);
            slotTv.setGravity(Gravity.CENTER);
            top.addView(slotTv, new LinearLayout.LayoutParams(dp(20),
                    ViewGroup.LayoutParams.WRAP_CONTENT));

            FrameLayout avatarBox = new FrameLayout(this);
            avatarBox.setBackground(roundedBg(tInputBg(), 8, 1, tSurfaceStroke()));
            avatarBox.setClipToOutline(true);
            avatarBox.setOutlineProvider(new ViewOutlineProvider() {
                @Override public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dp(8));
                }
            });
            TextView avatarTv = makeTv(unit.name.isEmpty() ? "?" : unit.name.substring(0, 1), 13, tTextPrimary());
            avatarTv.setTypeface(Typeface.DEFAULT_BOLD);
            avatarTv.setGravity(Gravity.CENTER);
            avatarBox.addView(avatarTv, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            ImageView avatarIv = new ImageView(this);
            avatarIv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            avatarIv.setVisibility(View.GONE);
            avatarBox.addView(avatarIv, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            LinearLayout.LayoutParams avLp = new LinearLayout.LayoutParams(dp(34), dp(34));
            avLp.setMargins(dp(6), 0, dp(8), 0);
            top.addView(avatarBox, avLp);
            if (unit.iconUrls != null && unit.iconUrls.length > 0) {
                loadTeamAvatarAsync(unit.iconUrls, avatarIv, avatarTv);
            }

            TextView nameTv = makeTv(unit.name, 11, tTextPrimary());
            nameTv.setTypeface(Typeface.DEFAULT_BOLD);
            nameTv.setSingleLine(true);
            nameTv.setEllipsize(android.text.TextUtils.TruncateAt.END);
            top.addView(nameTv, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            card.addView(top, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            LinearLayout grid = new LinearLayout(this);
            grid.setOrientation(LinearLayout.HORIZONTAL);
            grid.setPadding(0, dp(5), 0, 0);
            TeamInspectUnitView uv = new TeamInspectUnitView();
            uv.unit = unit;
            for (int k = 0; k < TEAM_STAT_KEYS.length; k++) {
                LinearLayout tile = new LinearLayout(this);
                tile.setOrientation(LinearLayout.VERTICAL);
                tile.setPadding(dp(3), dp(3), dp(2), dp(3));
                TextView label = makeTv(TEAM_STAT_LABELS[k], 7, tTextSub());
                label.setTypeface(Typeface.DEFAULT_BOLD);
                label.setSingleLine(true);
                tile.addView(label);
                TextView val = makeTv("—", 9, tTextPrimary());
                val.setTypeface(Typeface.DEFAULT_BOLD);
                val.setSingleLine(true);
                tile.addView(val);
                uv.tiles[k] = tile;
                uv.labelTvs[k] = label;
                uv.valueTvs[k] = val;
                LinearLayout.LayoutParams tileLp = new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                tileLp.setMargins(k == 0 ? 0 : dp(1), 0, 0, 0);
                grid.addView(tile, tileLp);
            }
            card.addView(grid, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cardLp.setMargins(0, ui == 0 ? 0 : dp(1), 0, dp(7));
            teamInspectCards.addView(card, cardLp);
            teamInspectUnitViews.add(uv);
        }
    }

    private File teamAvatarCacheFile(String url) {
        File dir = new File(getFilesDir(), "team_avatar_cache");
        if (!dir.exists()) dir.mkdirs();
        return new File(dir, sha256Hex(url) + ".img");
    }

    private Bitmap decodeCachedTeamAvatar(String url) {
        try {
            File f = teamAvatarCacheFile(url);
            if (!f.exists() || f.length() <= 0 || f.length() > 2L * 1024L * 1024L) return null;
            return BitmapFactory.decodeFile(f.getAbsolutePath());
        } catch (Exception e) {
            return null;
        }
    }

    private Bitmap downloadTeamAvatar(String url, String referer) {
        Bitmap bmp = downloadTeamAvatarAttempt(url, referer);
        if (bmp == null && referer != null && !referer.isEmpty()) {
            // 有些 CDN 对不匹配的 Referer 直接返回 403，去掉 Referer 再试一次。
            bmp = downloadTeamAvatarAttempt(url, null);
        }
        return bmp;
    }

    private Bitmap downloadTeamAvatarAttempt(String url, String referer) {
        HttpURLConnection conn = null;
        File tmp = null;
        try {
            File dest = teamAvatarCacheFile(url);
            URL u = new URL(url);
            conn = (HttpURLConnection) u.openConnection();
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(12000);
            conn.setInstanceFollowRedirects(true);
            conn.setRequestMethod("GET");
            conn.setRequestProperty("User-Agent", DESKTOP_UA);
            conn.setRequestProperty("Accept", "image/*,*/*;q=0.8");
            conn.setRequestProperty("Accept-Encoding", "identity");
            if (referer != null && (referer.startsWith("http://") || referer.startsWith("https://"))) {
                conn.setRequestProperty("Referer", referer);
            }
            try {
                String cookie = CookieManager.getInstance().getCookie(url);
                if (cookie != null && !cookie.isEmpty()) conn.setRequestProperty("Cookie", cookie);
            } catch (Exception ignored) {}
            int status = conn.getResponseCode();
            if (status != 200) return null;
            long len = conn.getContentLengthLong();
            if (len > 2L * 1024L * 1024L) return null;
            tmp = new File(dest.getAbsolutePath() + ".part");
            InputStream in = conn.getInputStream();
            FileOutputStream fos = new FileOutputStream(tmp);
            byte[] buf = new byte[8192];
            long total = 0;
            int n;
            try {
                while ((n = in.read(buf)) > 0) {
                    total += n;
                    if (total > 2L * 1024L * 1024L) throw new Exception("avatar too large");
                    fos.write(buf, 0, n);
                }
            } finally {
                try { fos.close(); } catch (Exception ignored) {}
                try { in.close(); } catch (Exception ignored) {}
            }
            if (tmp.length() <= 0) return null;
            if (dest.exists()) dest.delete();
            if (!tmp.renameTo(dest)) return null;
            tmp = null;
            Bitmap bmp = BitmapFactory.decodeFile(dest.getAbsolutePath());
            if (bmp == null) dest.delete();
            return bmp;
        } catch (Exception e) {
            try { if (tmp != null && tmp.exists()) tmp.delete(); } catch (Exception ignored) {}
            return null;
        } finally {
            try { if (conn != null) conn.disconnect(); } catch (Exception ignored) {}
        }
    }

    private void loadTeamAvatarAsync(final String[] urls, final ImageView iv, final TextView placeholder) {
        if (avatarExecutor == null || urls == null || urls.length == 0) return;
        final int gen = teamInspectGen;
        final String tag = gen + "|" + urls[0];
        final String referer = web != null ? web.getUrl() : null;
        iv.setTag(tag);
        try {
            avatarExecutor.execute(new Runnable() {
                @Override public void run() {
                    Bitmap bmp = null;
                    for (int i = 0; i < urls.length && bmp == null; i++) {
                        bmp = decodeCachedTeamAvatar(urls[i]);
                    }
                    for (int i = 0; i < urls.length && bmp == null; i++) {
                        bmp = downloadTeamAvatar(urls[i], referer);
                    }
                    final Bitmap fb = bmp;
                    if (fb == null) return;
                    runOnUiThread(new Runnable() {
                        @Override public void run() {
                            if (gen != teamInspectGen) return;
                            Object t = iv.getTag();
                            if (t == null || !tag.equals(t)) return;
                            iv.setImageBitmap(fb);
                            iv.setVisibility(View.VISIBLE);
                            placeholder.setVisibility(View.GONE);
                        }
                    });
                }
            });
        } catch (Exception ignored) {}
    }

    private void applyTeamInspectMode() {
        styleTeamInspectTabs();
        if (teamInspectRuleTv != null) {
            teamInspectRuleTv.setText(teamInspectRuleText(teamInspectMode));
        }
        if (teamInspectUnitViews.isEmpty()) return;
        boolean isFinal = "final".equals(teamInspectMode);
        double maxSpd = -Double.MAX_VALUE;
        boolean hasSpd = false;
        List<TeamInspectUnit> spdRows = new ArrayList<>();
        for (TeamInspectUnitView uv : teamInspectUnitViews) {
            Double[] vals = isFinal ? uv.unit.finalVals : uv.unit.baseVals;
            for (int k = 0; k < TEAM_STAT_KEYS.length; k++) {
                uv.valueTvs[k].setText(formatTeamStat(TEAM_STAT_KEYS[k], vals[k]));
            }
            Double spd = vals[5];
            if (spd != null) {
                if (spd > maxSpd) maxSpd = spd;
                hasSpd = true;
                spdRows.add(uv.unit);
            }
        }
        // 普通属性格
        int tileBg = tLogBg();
        for (TeamInspectUnitView uv : teamInspectUnitViews) {
            for (int k = 0; k < TEAM_STAT_KEYS.length; k++) {
                if (k == 5) continue;
                uv.tiles[k].setBackground(roundedBg(tileBg, 6, 0, Color.TRANSPARENT));
                uv.labelTvs[k].setTextColor(tTextSub());
                uv.valueTvs[k].setTextColor(tTextPrimary());
                uv.valueTvs[k].setTextSize(9);
            }
        }
        // SPD 格：最高者红底白字，其余橙色高亮（与 PC 小黑屋一致）
        int spdBg = nightMode ? Color.parseColor("#8A4E12") : Color.parseColor("#FFD08A");
        int spdLabelFg = nightMode ? Color.parseColor("#FFE0B0") : Color.parseColor("#7A4300");
        int spdValueFg = nightMode ? Color.parseColor("#FFF4E2") : Color.parseColor("#3A1F00");
        for (TeamInspectUnitView uv : teamInspectUnitViews) {
            Double[] vals = isFinal ? uv.unit.finalVals : uv.unit.baseVals;
            Double spd = vals[5];
            boolean isTop = spd != null && hasSpd && Math.abs(spd - maxSpd) < 1e-9;
            if (isTop) {
                uv.tiles[5].setBackground(roundedBg(Color.parseColor("#C62828"), 6, 0, Color.TRANSPARENT));
                uv.labelTvs[5].setTextColor(Color.WHITE);
                uv.valueTvs[5].setTextColor(Color.WHITE);
                uv.valueTvs[5].setTextSize(10);
            } else {
                uv.tiles[5].setBackground(roundedBg(spdBg, 6, 0, Color.TRANSPARENT));
                uv.labelTvs[5].setTextColor(spdLabelFg);
                uv.valueTvs[5].setTextColor(spdValueFg);
                uv.valueTvs[5].setTextSize(9);
            }
        }
        if (teamInspectSpdTv != null) {
            if (spdRows.isEmpty()) {
                teamInspectSpdTv.setText("出手速度：—");
            } else {
                java.util.Collections.sort(spdRows, new java.util.Comparator<TeamInspectUnit>() {
                    @Override public int compare(TeamInspectUnit a, TeamInspectUnit b) {
                        Double sa = isFinal ? a.finalVals[5] : a.baseVals[5];
                        Double sb = isFinal ? b.finalVals[5] : b.baseVals[5];
                        double va = sa == null ? -Double.MAX_VALUE : sa;
                        double vb = sb == null ? -Double.MAX_VALUE : sb;
                        return Double.compare(vb, va);
                    }
                });
                StringBuilder sb = new StringBuilder("出手速度：");
                for (int i = 0; i < spdRows.size(); i++) {
                    if (i > 0) {
                        Double prev = isFinal ? spdRows.get(i - 1).finalVals[5] : spdRows.get(i - 1).baseVals[5];
                        Double cur = isFinal ? spdRows.get(i).finalVals[5] : spdRows.get(i).baseVals[5];
                        boolean same = prev != null && cur != null && Math.abs(prev - cur) < 1e-9;
                        sb.append(same ? " ＝ " : " ＞ ");
                    }
                    sb.append(spdRows.get(i).name);
                }
                teamInspectSpdTv.setText(sb.toString());
            }
        }
    }

    private String formatTeamStat(String key, Double value) {
        if (value == null) return "—";
        if ("crt".equals(key)) return String.format(Locale.US, "%.1f%%", value / 10.0);
        return String.valueOf(Math.round(value));
    }

    // ---------------- 检视当前队伍 END ----------------

    // ---------------- 游戏百科（只读游戏内官方 Master 数据） ----------------
    private static final String[] WIKI_KINDS = {"character", "summon", "equipment", "item"};
    private static final String[] WIKI_TAB_LABELS = {"魂友", "神器", "武器", "道具"};

    private static class WikiEntry {
        String kind = "";
        int id = 0;
        String name = "";
        String jpName = "";
        int rarity = 0;
        String rarityLabel = "";
        String attr = "";
        String weaponLabel = "";
        boolean isAwake = false;
        boolean owned = false;
        int level = 0;
        int ownedCount = 0;
        int count = -1;
        String description = "";
        String iconUrl = "";
    }

    private static class WikiRowHolder {
        ImageView iconIv;
        TextView placeholder;
        TextView nameTv;
        TextView subTv;
        TextView stateTv;
    }

    private static class WikiTransTarget {
        final TextView tv;
        final String source;
        final String prefix;
        WikiTransTarget(TextView tv, String source, String prefix) {
            this.tv = tv;
            this.source = source;
            this.prefix = prefix == null ? "" : prefix;
        }
    }

    private class WikiAdapter extends BaseAdapter {
        @Override public int getCount() { return wikiFiltered.size(); }
        @Override public Object getItem(int position) { return wikiFiltered.get(position); }
        @Override public long getItemId(int position) { return wikiFiltered.get(position).id; }

        @Override public View getView(int position, View convertView, ViewGroup parent) {
            LinearLayout row;
            WikiRowHolder h;
            if (convertView == null) {
                row = new LinearLayout(MainActivity.this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(10), dp(8), dp(10), dp(8));

                FrameLayout iconBox = new FrameLayout(MainActivity.this);
                iconBox.setBackground(roundedBg(tLogBg(), 10, 1, tSurfaceStroke()));
                iconBox.setClipToOutline(true);
                TextView ph = makeTv("", 11, tTextSub());
                ph.setTypeface(Typeface.DEFAULT_BOLD);
                ph.setGravity(Gravity.CENTER);
                iconBox.addView(ph, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                ImageView iv = new ImageView(MainActivity.this);
                iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                iv.setVisibility(View.GONE);
                iconBox.addView(iv, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                row.addView(iconBox, new LinearLayout.LayoutParams(dp(48), dp(48)));

                LinearLayout mid = new LinearLayout(MainActivity.this);
                mid.setOrientation(LinearLayout.VERTICAL);
                mid.setPadding(dp(11), 0, dp(8), 0);
                TextView name = makeTv("", 13, tTextPrimary());
                name.setTypeface(Typeface.DEFAULT_BOLD);
                name.setSingleLine(true);
                name.setEllipsize(android.text.TextUtils.TruncateAt.END);
                mid.addView(name, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                TextView sub = makeTv("", 10, tTextSub());
                sub.setSingleLine(true);
                sub.setEllipsize(android.text.TextUtils.TruncateAt.END);
                sub.setPadding(0, dp(3), 0, 0);
                mid.addView(sub, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                row.addView(mid, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                TextView state = makeTv("", 10, tTextSub());
                state.setGravity(Gravity.END);
                state.setSingleLine(true);
                state.setTypeface(Typeface.DEFAULT_BOLD);
                row.addView(state, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

                h = new WikiRowHolder();
                h.iconIv = iv;
                h.placeholder = ph;
                h.nameTv = name;
                h.subTv = sub;
                h.stateTv = state;
                row.setTag(h);
                convertView = row;
            } else {
                row = (LinearLayout) convertView;
                h = (WikiRowHolder) row.getTag();
            }
            WikiEntry e = wikiFiltered.get(position);
            h.nameTv.setText(e.name);
            h.subTv.setText(wikiEntrySubtitle(e));
            h.stateTv.setText(wikiEntryState(e));
            boolean stateAccent = "item".equals(e.kind) ? e.count > 0 : e.owned;
            h.stateTv.setTextColor(stateAccent ? tAccentText() : tTextSub());
            h.placeholder.setText(e.name.isEmpty() ? "?" : e.name.substring(0, 1));

            String key = e.kind + ":" + e.id;
            if (key.equals(wikiHighlightKey)) {
                row.setBackground(roundedBg(nightMode ? Color.parseColor("#1E3A5F") : Color.parseColor("#E0F2FE"),
                        12, 1, tAccent()));
            } else {
                row.setBackground(roundedBg(nightMode ? Color.parseColor("#162033") : Color.WHITE,
                        12, 1, tSurfaceStroke()));
            }
            h.iconIv.setTag(null);
            h.iconIv.setImageDrawable(null);
            h.iconIv.setVisibility(View.GONE);
            h.placeholder.setVisibility(View.VISIBLE);
            if (e.iconUrl != null && !e.iconUrl.isEmpty()) {
                loadWikiIcon(e.iconUrl, h.iconIv, h.placeholder);
            }
            return row;
        }
    }

    private boolean isWikiPageVisible() {
        return wikiPage != null && wikiPage.getVisibility() == View.VISIBLE;
    }

    private String wikiKindLabel(String kind) {
        for (int i = 0; i < WIKI_KINDS.length; i++) {
            if (WIKI_KINDS[i].equals(kind)) return WIKI_TAB_LABELS[i];
        }
        return "图鉴";
    }

    private boolean isWikiKind(String kind) {
        if (kind == null) return false;
        for (int i = 0; i < WIKI_KINDS.length; i++) {
            if (WIKI_KINDS[i].equals(kind)) return true;
        }
        return false;
    }

    private String wikiEntrySubtitle(WikiEntry e) {
        if ("item".equals(e.kind)) {
            String d = e.description == null ? "" : e.description.replaceAll("\\s+", " ").trim();
            if (d.length() > 30) d = d.substring(0, 30) + "…";
            return d.isEmpty() ? "道具素材" : d;
        }
        StringBuilder sb = new StringBuilder();
        if (e.rarityLabel != null && !e.rarityLabel.isEmpty()) sb.append(e.rarityLabel);
        if (e.attr != null && !e.attr.isEmpty() && !"无".equals(e.attr)) {
            if (sb.length() > 0) sb.append(" · ");
            sb.append(e.attr);
        }
        if (e.weaponLabel != null && !e.weaponLabel.isEmpty()) {
            if (sb.length() > 0) sb.append(" · ");
            sb.append(e.weaponLabel);
        }
        if ("equipment".equals(e.kind) && e.isAwake) {
            if (sb.length() > 0) sb.append(" · ");
            sb.append("觉醒");
        }
        if (sb.length() == 0) sb.append(wikiKindLabel(e.kind));
        return sb.toString();
    }

    private String wikiEntryState(WikiEntry e) {
        if ("item".equals(e.kind)) return e.count >= 0 ? ("×" + e.count) : "—";
        if ("equipment".equals(e.kind)) {
            return e.owned ? ("持有×" + Math.max(1, e.ownedCount)) : "未持有";
        }
        return e.owned ? ("Lv." + e.level) : "未持有";
    }

    private void openGameWikiPage() {
        if (web == null) {
            Toast.makeText(this, "游戏页面尚未加载完成", Toast.LENGTH_SHORT).show();
            return;
        }
        if (panel == null || panelBody == null) return;
        if (panel.getVisibility() != View.VISIBLE) expandPanel();
        closeTeamInspectPage();
        closeAccountManagerPage();
        closeGameWikiPage();

        wikiActiveKind = "character";
        wikiCache.clear();
        wikiFiltered.clear();
        wikiHighlightKey = "";
        wikiPendingLocateKind = "";
        wikiPendingLocateId = 0;

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(tPanelBg());
        page.setPadding(dp(16), dp(12), dp(16), dp(12));

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        Button back = makeGhostBtn("‹ 返回");
        back.setTextSize(11);
        back.setMinHeight(dp(34));
        back.setMinimumHeight(dp(34));
        back.setPadding(dp(13), 0, dp(13), 0);
        back.setBackground(ghostPillBg());
        back.setTextColor(tGhostText());
        back.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { closeGameWikiPage(); }
        });
        head.addView(back, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(34)));
        TextView title = makeTv("游戏百科", 16, tTextPrimary());
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setPadding(dp(12), 0, dp(6), 0);
        head.addView(title, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        wikiLocateBtn = makeSmallInspectBtn("定位", true);
        wikiLocateBtn.setTextSize(10);
        wikiLocateBtn.setPadding(dp(10), 0, dp(10), 0);
        wikiLocateBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { requestWikiLocate(); }
        });
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(32));
        llp.setMargins(0, 0, dp(5), 0);
        head.addView(wikiLocateBtn, llp);
        wikiRefreshBtn = makeSmallInspectBtn("刷新", false);
        wikiRefreshBtn.setTextSize(10);
        wikiRefreshBtn.setPadding(dp(10), 0, dp(10), 0);
        wikiRefreshBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                wikiCache.clear();
                wikiHighlightKey = "";
                wikiPendingLocateKind = "";
                wikiPendingLocateId = 0;
                requestWikiList(wikiActiveKind, true);
            }
        });
        head.addView(wikiRefreshBtn, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(32)));
        page.addView(head, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        wikiStatusTv = makeTv("正在准备图鉴…", 10, tTextSub());
        wikiStatusTv.setPadding(0, dp(7), 0, dp(5));
        page.addView(wikiStatusTv);

        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        wikiTabButtons = new Button[4];
        for (int i = 0; i < WIKI_KINDS.length; i++) {
            final String kind = WIKI_KINDS[i];
            Button tab = makeTeamInspectTab(WIKI_TAB_LABELS[i]);
            tab.setTextSize(11);
            tab.setPadding(dp(6), 0, dp(6), 0);
            tab.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { switchWikiTab(kind); }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(32), 1f);
            lp.setMargins(0, 0, i == WIKI_KINDS.length - 1 ? 0 : dp(4), 0);
            tabs.addView(tab, lp);
            wikiTabButtons[i] = tab;
        }
        page.addView(tabs, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        wikiSearchEd = new EditText(this);
        wikiSearchEd.setSingleLine(true);
        wikiSearchEd.setHint("搜索名称…");
        wikiSearchEd.setHintTextColor(tTextSub());
        wikiSearchEd.setTextColor(tTextPrimary());
        wikiSearchEd.setTextSize(12);
        wikiSearchEd.setBackground(roundedBg(tInputBg(), 10, 1, tSurfaceStroke()));
        wikiSearchEd.setPadding(dp(11), 0, dp(11), 0);
        wikiSearchEd.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { applyWikiFilter(); }
        });
        LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(36));
        searchLp.setMargins(0, dp(7), 0, dp(4));
        page.addView(wikiSearchEd, searchLp);

        FrameLayout body = new FrameLayout(this);
        wikiListView = new ListView(this);
        wikiListView.setDivider(new ColorDrawable(Color.TRANSPARENT));
        wikiListView.setDividerHeight(dp(5));
        wikiListView.setClipToPadding(false);
        wikiListView.setPadding(0, dp(2), 0, dp(4));
        wikiListView.setSelector(new ColorDrawable(Color.TRANSPARENT));
        wikiListView.setVerticalScrollBarEnabled(true);
        wikiListView.setScrollbarFadingEnabled(false);
        body.addView(wikiListView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        wikiEmptyTv = makeTv("正在读取图鉴…", 11, tTextSub());
        wikiEmptyTv.setGravity(Gravity.CENTER);
        wikiEmptyTv.setLineSpacing(0, 1.25f);
        wikiEmptyTv.setPadding(dp(24), dp(30), dp(24), dp(30));
        body.addView(wikiEmptyTv, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        wikiListView.setEmptyView(wikiEmptyTv);
        wikiAdapter = new WikiAdapter();
        wikiListView.setAdapter(wikiAdapter);
        wikiListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (position < 0 || position >= wikiFiltered.size()) return;
                WikiEntry e = wikiFiltered.get(position);
                requestWikiDetail(e.kind, e.id);
            }
        });
        page.addView(body, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        wikiPage = page;
        panelBody.addView(page, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        if (panelScroll != null) panelScroll.setVisibility(View.GONE);
        page.setVisibility(View.VISIBLE);
        styleWikiTabs();
        requestWikiList(wikiActiveKind, true);
    }

    private void closeGameWikiPage() {
        if (wikiDetailDialog != null) {
            try { wikiDetailDialog.dismiss(); } catch (Exception ignored) {}
            wikiDetailDialog = null;
        }
        if (wikiPage != null && panelBody != null) panelBody.removeView(wikiPage);
        wikiPage = null;
        wikiListView = null;
        wikiStatusTv = null;
        wikiEmptyTv = null;
        wikiSearchEd = null;
        wikiLocateBtn = null;
        wikiRefreshBtn = null;
        wikiAdapter = null;
        wikiTabButtons = new Button[4];
        wikiCache.clear();
        wikiFiltered.clear();
        wikiHighlightKey = "";
        wikiPendingLocateKind = "";
        wikiPendingLocateId = 0;
        wikiListReqId = 0;
        wikiDetailReqId = 0;
        wikiLocateReqId = 0;
        wikiReqSeq++;
        if (panelScroll != null) panelScroll.setVisibility(View.VISIBLE);
    }

    private void styleWikiTabs() {
        for (int i = 0; i < wikiTabButtons.length && i < WIKI_KINDS.length; i++) {
            styleTeamInspectTab(wikiTabButtons[i], WIKI_KINDS[i].equals(wikiActiveKind));
        }
    }

    private void switchWikiTab(String kind) {
        if (!isWikiKind(kind) || !isWikiPageVisible()) return;
        if (kind.equals(wikiActiveKind) && wikiCache.containsKey(kind) && wikiSearchEd != null
                && wikiSearchEd.getText().length() == 0) {
            return;
        }
        wikiActiveKind = kind;
        styleWikiTabs();
        if (wikiSearchEd != null && wikiSearchEd.getText().length() > 0) {
            wikiSearchEd.setText("");
        }
        if (wikiCache.containsKey(kind)) {
            applyWikiFilter();
        } else {
            wikiFiltered.clear();
            if (wikiAdapter != null) wikiAdapter.notifyDataSetChanged();
            if (wikiEmptyTv != null) wikiEmptyTv.setText("正在读取" + wikiKindLabel(kind) + "图鉴…");
            updateWikiStatus("正在读取" + wikiKindLabel(kind) + "图鉴…");
            requestWikiList(kind, false);
        }
    }

    private void updateWikiStatus(String text) {
        if (wikiStatusTv != null) wikiStatusTv.setText(text);
    }

    private void requestWikiList(String kind, boolean force) {
        if (!isWikiPageVisible() || !isWikiKind(kind)) return;
        if (!force && wikiCache.containsKey(kind)) {
            if (kind.equals(wikiActiveKind)) applyWikiFilter();
            return;
        }
        final int reqId = ++wikiReqSeq;
        wikiListReqId = reqId;
        if (kind.equals(wikiActiveKind) && wikiCache.containsKey(kind) == false) {
            wikiFiltered.clear();
            if (wikiAdapter != null) wikiAdapter.notifyDataSetChanged();
            if (wikiEmptyTv != null) wikiEmptyTv.setText("正在读取" + wikiKindLabel(kind) + "图鉴…");
            updateWikiStatus("正在读取" + wikiKindLabel(kind) + "图鉴…");
        }
        sendWikiCommand("list", kind, 0, reqId);
    }

    private void applyWikiFilter() {
        if (!isWikiPageVisible()) return;
        List<WikiEntry> src = wikiCache.get(wikiActiveKind);
        if (src == null) {
            if (wikiAdapter != null) wikiAdapter.notifyDataSetChanged();
            return;
        }
        String q = wikiSearchEd == null ? "" : wikiSearchEd.getText().toString().trim().toLowerCase(Locale.ROOT);
        wikiFiltered.clear();
        for (int i = 0; i < src.size(); i++) {
            WikiEntry e = src.get(i);
            if (q.isEmpty() || wikiEntryMatches(e, q)) wikiFiltered.add(e);
        }
        if (wikiAdapter != null) wikiAdapter.notifyDataSetChanged();
        if (wikiEmptyTv != null) {
            wikiEmptyTv.setText(q.isEmpty()
                    ? ("暂无" + wikiKindLabel(wikiActiveKind) + "数据")
                    : "没有匹配的条目");
        }
        String status = "共 " + src.size() + " 项";
        if (!q.isEmpty()) status += " · 匹配 " + wikiFiltered.size() + " 项";
        updateWikiStatus(status);
    }

    private boolean wikiEntryMatches(WikiEntry e, String q) {
        if (e == null) return false;
        String hay = (e.name + " " + e.jpName + " " + e.rarityLabel + " " + e.attr + " "
                + e.weaponLabel + " " + e.description + " " + e.id).toLowerCase(Locale.ROOT);
        return hay.contains(q);
    }

    private void sendWikiCommand(final String action, final String kind, int id, final int reqId) {
        if (web == null) {
            Toast.makeText(this, "游戏页面尚未加载完成", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            JSONObject cmd = new JSONObject();
            cmd.put("type", "wikiCommand");
            cmd.put("action", action);
            cmd.put("reqId", reqId);
            if (kind != null && !kind.isEmpty()) cmd.put("kind", kind);
            if (id > 0) cmd.put("id", id);
            synchronized (commandLock) {
                pendingCommand = cmd.toString();
            }
        } catch (Exception e) {
            Toast.makeText(this, "发送百科请求失败：" + e.getMessage(), Toast.LENGTH_SHORT).show();
            return;
        }
        ui.postDelayed(new Runnable() {
            @Override public void run() {
                if (!isWikiPageVisible()) return;
                if ("list".equals(action)) {
                    if (reqId != wikiListReqId) return;
                    if (kind == null || !kind.equals(wikiActiveKind)) return;
                    if (wikiCache.containsKey(kind)) return;
                    wikiFiltered.clear();
                    if (wikiAdapter != null) wikiAdapter.notifyDataSetChanged();
                    if (wikiEmptyTv != null) {
                        wikiEmptyTv.setText("读取超时：请确认已进入游戏主页后重试");
                    }
                    updateWikiStatus("读取超时");
                } else if ("detail".equals(action)) {
                    if (reqId != wikiDetailReqId) return;
                    Toast.makeText(MainActivity.this,
                            "读取详情超时：请确认游戏已进入主页后重试", Toast.LENGTH_LONG).show();
                } else if ("locate".equals(action)) {
                    if (reqId != wikiLocateReqId) return;
                    Toast.makeText(MainActivity.this,
                            "定位超时：请确认游戏已进入主页后再试", Toast.LENGTH_LONG).show();
                }
            }
        }, 8000);
    }

    private void onWikiRaw(String value) {
        if (!isWikiPageVisible()) return;
        try {
            String raw = decodeJsStringResult(value);
            if (raw == null || raw.trim().isEmpty() || "null".equals(raw.trim())) {
                Toast.makeText(this, "游戏百科没有返回数据", Toast.LENGTH_SHORT).show();
                return;
            }
            JSONObject p = new JSONObject(raw);
            int reqId = p.optInt("reqId", 0);
            String action = p.optString("action", "");
            if (!p.optBoolean("ok", false)) {
                String msg = p.optString("message", "读取游戏百科失败");
                if ("list".equals(action)) {
                    if (reqId != wikiListReqId) return;
                    wikiListReqId = 0;
                    String kind = p.optString("kind", wikiActiveKind);
                    if (!kind.equals(wikiActiveKind)) return;
                    wikiCache.remove(kind);
                    wikiFiltered.clear();
                    if (wikiAdapter != null) wikiAdapter.notifyDataSetChanged();
                    if (wikiEmptyTv != null) wikiEmptyTv.setText(msg);
                    updateWikiStatus("读取失败");
                } else if ("detail".equals(action)) {
                    if (reqId != wikiDetailReqId) return;
                    wikiDetailReqId = 0;
                    Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                } else if ("locate".equals(action)) {
                    if (reqId != wikiLocateReqId) return;
                    wikiLocateReqId = 0;
                    Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                }
                return;
            }
            if ("list".equals(action)) {
                if (reqId != wikiListReqId) return;
                wikiListReqId = 0;
                String kind = p.optString("kind", "");
                if (!isWikiKind(kind)) return;
                List<WikiEntry> entries = parseWikiList(p.optJSONArray("list"), kind);
                wikiCache.put(kind, entries);
                if (kind.equals(wikiActiveKind)) {
                    applyWikiFilter();
                    if (kind.equals(wikiPendingLocateKind) && wikiPendingLocateId > 0) {
                        int pid = wikiPendingLocateId;
                        wikiPendingLocateKind = "";
                        wikiPendingLocateId = 0;
                        focusWikiEntry(kind, pid);
                    } else if (wikiListView != null) {
                        wikiListView.setSelection(0);
                    }
                }
            } else if ("detail".equals(action)) {
                if (reqId != wikiDetailReqId) return;
                wikiDetailReqId = 0;
                showWikiDetailDialog(p);
            } else if ("locate".equals(action)) {
                if (reqId != wikiLocateReqId) return;
                wikiLocateReqId = 0;
                String kind = p.optString("kind", "");
                int id = p.optInt("id", 0);
                if (!isWikiKind(kind) || id <= 0 || "item".equals(kind)) {
                    Toast.makeText(this, "未能识别当前打开的详情", Toast.LENGTH_SHORT).show();
                    return;
                }
                wikiPendingLocateKind = kind;
                wikiPendingLocateId = id;
                switchWikiTab(kind);
                if (wikiCache.containsKey(kind)) {
                    wikiPendingLocateKind = "";
                    wikiPendingLocateId = 0;
                    focusWikiEntry(kind, id);
                }
            }
        } catch (Exception e) {
            Toast.makeText(this, "解析游戏百科数据失败：" + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private List<WikiEntry> parseWikiList(JSONArray arr, String kind) {
        List<WikiEntry> out = new ArrayList<>();
        if (arr == null) return out;
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o == null) continue;
            WikiEntry e = new WikiEntry();
            e.kind = kind;
            e.id = o.optInt("id", 0);
            e.name = o.optString("name", "");
            e.jpName = o.optString("jpName", "");
            e.rarity = o.optInt("rarity", 0);
            e.rarityLabel = o.optString("rarityLabel", "");
            e.attr = o.optString("attr", "");
            e.weaponLabel = o.optString("weaponLabel", "");
            e.isAwake = o.optBoolean("isAwake", false);
            e.owned = o.optBoolean("owned", false);
            e.level = o.optInt("level", 0);
            e.ownedCount = o.optInt("ownedCount", 0);
            e.count = o.isNull("count") ? -1 : o.optInt("count", -1);
            e.description = o.optString("description", "");
            e.iconUrl = o.optString("iconPath", "");
            out.add(e);
        }
        return out;
    }

    private void requestWikiDetail(String kind, int id) {
        if (!isWikiPageVisible() || !isWikiKind(kind) || id <= 0) return;
        final int reqId = ++wikiReqSeq;
        wikiDetailReqId = reqId;
        sendWikiCommand("detail", kind, id, reqId);
    }

    private void requestWikiLocate() {
        if (!isWikiPageVisible()) return;
        final int reqId = ++wikiReqSeq;
        wikiLocateReqId = reqId;
        sendWikiCommand("locate", null, 0, reqId);
    }

    private void focusWikiEntry(String kind, int id) {
        if (!isWikiPageVisible() || !kind.equals(wikiActiveKind)) return;
        if (wikiSearchEd != null && wikiSearchEd.getText().length() > 0) {
            wikiSearchEd.setText("");
        }
        applyWikiFilter();
        int found = -1;
        for (int i = 0; i < wikiFiltered.size(); i++) {
            WikiEntry e = wikiFiltered.get(i);
            if (e.kind.equals(kind) && e.id == id) {
                found = i;
                break;
            }
        }
        if (found < 0) {
            Toast.makeText(this, "图鉴中未找到对应条目", Toast.LENGTH_SHORT).show();
            return;
        }
        wikiHighlightKey = kind + ":" + id;
        if (wikiAdapter != null) wikiAdapter.notifyDataSetChanged();
        final int pos = found;
        if (wikiListView != null) {
            wikiListView.post(new Runnable() {
                @Override public void run() {
                    if (wikiListView != null) wikiListView.setSelection(pos);
                }
            });
        }
        Toast.makeText(this, "已定位：" + wikiFiltered.get(found).name, Toast.LENGTH_SHORT).show();
        requestWikiDetail(kind, id);
    }

    private String joinNonEmpty(String sep, String... parts) {
        StringBuilder sb = new StringBuilder();
        if (parts == null) return "";
        for (int i = 0; i < parts.length; i++) {
            String p = parts[i];
            if (p == null) continue;
            p = p.trim();
            if (p.isEmpty()) continue;
            if (sb.length() > 0) sb.append(sep);
            sb.append(p);
        }
        return sb.toString();
    }

    private void addWikiDetailTitle(LinearLayout box, String text) {
        TextView t = makeTv(text, 11, tAccentText());
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(0, dp(12), 0, dp(5));
        box.addView(t);
    }

    private boolean hasJapaneseKana(String text) {
        if (text == null) return false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if ((c >= '\u3040' && c <= '\u30FF') || (c >= '\uFF66' && c <= '\uFF9D')) return true;
        }
        return false;
    }

    private SharedPreferences wikiMtPrefs() {
        if (wikiMtPrefs == null) wikiMtPrefs = getSharedPreferences("wiki_mt_cache", MODE_PRIVATE);
        return wikiMtPrefs;
    }

    private String wikiTranslateKey(String source) {
        return sha256Hex("v1:" + source);
    }

    private String wikiTranslateLookup(String source) {
        if (source == null || source.trim().isEmpty()) return null;
        try {
            String v = wikiMtPrefs().getString(wikiTranslateKey(source), "");
            return v == null || v.isEmpty() ? null : v;
        } catch (Exception e) {
            return null;
        }
    }

    private void wikiTranslateStore(String source, String zh) {
        if (source == null || source.trim().isEmpty() || zh == null || zh.trim().isEmpty()) return;
        try {
            wikiMtPrefs().edit().putString(wikiTranslateKey(source), zh).apply();
        } catch (Exception ignored) {}
    }

    private String postProcessWikiZh(String text) {
        if (text == null) return null;
        String out = text;
        out = out.replaceAll("原神石|神绊之石|神契石", "神绊石");
        out = out.replaceAll("奥尔托|奥尔图|奥尔特|奥托(?!车|马)", "欧特");
        out = out.replaceAll("神绊之导师|渴望传奇|渴求传奇", "神绊的导师");
        out = out.replaceAll("灵魂朋友|灵魂伙伴", "魂友");
        out = out.replaceAll("雷属性", "土属性");
        out = out.replaceAll("火伤|烧伤", "灼烧");
        out = out.replaceAll("撕裂伤", "裂伤");
        out = out.replaceAll("状态异常", "异常状态");
        out = out.replaceAll("维斯特里亚|韦斯特里亚|维斯托里亚", "维斯托利亚");
        out = out.replaceAll("特萨罗尼亚|泰萨罗尼亚", "堤沙罗尼亚");
        out = out.replaceAll("拉皮马尼亚", "拉皮玛尼亚");
        out = out.replaceAll("伊尔瓦尔特|伊尔瓦德", "伊尔瓦尔德");
        out = out.replaceAll("塔斯特罗", "塔斯特洛");
        out = out.replaceAll("格罗斯雷克特罗|格洛斯雷克特罗", "格洛斯雷特洛");
        out = out.replaceAll("戈特弗里特", "戈特弗里德");
        out = out.replaceAll("埃吉斯|艾吉斯", "埃癸斯");
        out = out.replaceAll("阿尔凯|阿尔克", "阿尔基");
        out = out.replaceAll("马盖罗", "马盖洛");
        out = out.replaceAll("艾尔贝尔", "艾尔贝");
        return out;
    }

    private String wikiHttpGet(String urlStr) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(6000);
            conn.setReadTimeout(15000);
            conn.setInstanceFollowRedirects(true);
            conn.setRequestMethod("GET");
            conn.setRequestProperty("User-Agent",
                    "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Mobile Safari/537.36");
            conn.setRequestProperty("Accept", "application/json,text/plain,*/*");
            int status = conn.getResponseCode();
            if (status < 200 || status >= 300) return null;
            InputStream in = conn.getInputStream();
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            int total = 0;
            try {
                while ((n = in.read(buf)) > 0) {
                    total += n;
                    if (total > 4 * 1024 * 1024) break;
                    bos.write(buf, 0, n);
                }
            } finally {
                try { in.close(); } catch (Exception ignored) {}
            }
            return new String(bos.toByteArray(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            return null;
        } finally {
            if (conn != null) {
                try { conn.disconnect(); } catch (Exception ignored) {}
            }
        }
    }

    private String clients5TranslateWikiText(String text) {
        try {
            String q = URLEncoder.encode(text, "UTF-8");
            String body = wikiHttpGet("https://clients5.google.com/translate_a/t?client=dict-chrome-ex&sl=ja&tl=zh-CN&q=" + q);
            if (body == null || body.isEmpty()) return null;
            JSONArray arr = new JSONArray(body);
            StringBuilder out = new StringBuilder();
            for (int i = 0; i < arr.length(); i++) {
                Object item = arr.opt(i);
                if (item instanceof String) out.append((String) item);
                else if (item instanceof JSONArray) {
                    JSONArray inner = (JSONArray) item;
                    for (int j = 0; j < inner.length(); j++) {
                        Object sub = inner.opt(j);
                        if (sub instanceof String) out.append((String) sub);
                    }
                }
            }
            String res = out.toString().trim();
            return res.isEmpty() ? null : res;
        } catch (Exception e) {
            return null;
        }
    }

    private String googleTranslateWikiText(String text) {
        try {
            String q = URLEncoder.encode(text, "UTF-8");
            String body = wikiHttpGet("https://translate.googleapis.com/translate_a/single?client=gtx&sl=ja&tl=zh-CN&dt=t&q=" + q);
            if (body == null || body.isEmpty()) return null;
            JSONArray root = new JSONArray(body);
            JSONArray segs = root.optJSONArray(0);
            if (segs == null) return null;
            StringBuilder out = new StringBuilder();
            for (int i = 0; i < segs.length(); i++) {
                JSONArray seg = segs.optJSONArray(i);
                if (seg == null) continue;
                String piece = seg.optString(0, "");
                if (!piece.isEmpty()) out.append(piece);
            }
            String res = out.toString().trim();
            return res.isEmpty() ? null : res;
        } catch (Exception e) {
            return null;
        }
    }

    private String myMemoryTranslateWikiText(String text) {
        try {
            if (text == null || text.length() > 480) return null;
            String q = URLEncoder.encode(text, "UTF-8");
            String lp = URLEncoder.encode("ja|zh-CN", "UTF-8");
            String body = wikiHttpGet("https://api.mymemory.translated.net/get?q=" + q + "&langpair=" + lp);
            if (body == null || body.isEmpty()) return null;
            JSONObject root = new JSONObject(body);
            JSONObject rd = root.optJSONObject("responseData");
            if (rd == null) return null;
            String res = rd.optString("translatedText", "").trim();
            if (res.isEmpty() || res.toUpperCase(Locale.ROOT).contains("MYMEMORY WARNING")) return null;
            return res;
        } catch (Exception e) {
            return null;
        }
    }

    private String translateWikiTextOnline(String text) {
        String zh = clients5TranslateWikiText(text);
        if (zh == null || zh.trim().isEmpty()) zh = googleTranslateWikiText(text);
        if (zh == null || zh.trim().isEmpty()) zh = myMemoryTranslateWikiText(text);
        if (zh == null || zh.trim().isEmpty()) return null;
        return postProcessWikiZh(zh.trim());
    }

    private void applyWikiTranslatable(TextView tv, String source, String prefix,
                                       List<WikiTransTarget> targets) {
        if (tv == null) return;
        String safePrefix = prefix == null ? "" : prefix;
        if (source == null) {
            tv.setText(safePrefix);
            return;
        }
        if (!hasJapaneseKana(source)) {
            tv.setText(safePrefix + source);
            return;
        }
        String cached = wikiTranslateLookup(source);
        if (cached != null) {
            tv.setText(safePrefix + cached);
            return;
        }
        tv.setText(safePrefix + source);
        if (targets != null) targets.add(new WikiTransTarget(tv, source, safePrefix));
    }

    private void translateWikiTargets(final AlertDialog dialog, final List<WikiTransTarget> targets) {
        if (targets == null || targets.isEmpty() || avatarExecutor == null) return;
        final List<WikiTransTarget> need = new ArrayList<>();
        for (int i = 0; i < targets.size(); i++) {
            WikiTransTarget t = targets.get(i);
            if (t == null || t.source == null || !hasJapaneseKana(t.source)) continue;
            String cached = wikiTranslateLookup(t.source);
            if (cached != null) {
                t.tv.setText(t.prefix + cached);
            } else {
                need.add(t);
            }
        }
        if (need.isEmpty() || wikiTransExecutor == null) return;
        for (int i = 0; i < need.size(); i++) {
            final WikiTransTarget t = need.get(i);
            try {
                wikiTransExecutor.execute(new Runnable() {
                    @Override public void run() {
                        String zh = wikiTranslateLookup(t.source);
                        if (zh == null) {
                            zh = translateWikiTextOnline(t.source);
                            if (zh != null && !zh.trim().isEmpty()) {
                                zh = zh.trim();
                                wikiTranslateStore(t.source, zh);
                            }
                        }
                        if (zh == null || zh.trim().isEmpty()) return;
                        final String finalZh = zh;
                        runOnUiThread(new Runnable() {
                            @Override public void run() {
                                if (wikiDetailDialog != dialog) return;
                                t.tv.setText(t.prefix + finalZh);
                            }
                        });
                    }
                });
            } catch (Exception ignored) {}
        }
    }

    private TextView addWikiDetailText(LinearLayout box, String text, int size, int color, int topPad,
                                       List<WikiTransTarget> targets) {
        if (text == null || text.trim().isEmpty()) return null;
        TextView tv = makeTv(text, size, color);
        tv.setLineSpacing(0, 1.22f);
        tv.setPadding(dp(2), dp(topPad), dp(2), 0);
        applyWikiTranslatable(tv, text, "", targets);
        box.addView(tv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return tv;
    }

    private String formatWikiNum(double v) {
        return String.format(Locale.US, "%,d", Math.round(v));
    }

    private void showWikiDetailDialog(JSONObject p) {
        if (!isWikiPageVisible() || p == null) return;
        if (wikiDetailDialog != null) {
            try { wikiDetailDialog.dismiss(); } catch (Exception ignored) {}
            wikiDetailDialog = null;
        }
        final List<WikiTransTarget> transTargets = new ArrayList<>();
        final String kind = p.optString("kind", "");
        final String name = p.optString("name", "条目");
        String rarity = p.optString("rarityLabel", "");
        String attr = p.optString("attr", "");
        String weaponLabel = p.optString("weaponLabel", "");
        String statusType = p.optString("statusTypeLabel", "");
        String race = p.optString("raceLabel", "");
        String voice = p.optString("voiceActor", "");
        String ill = p.optString("illustrator", "");
        boolean owned = p.optBoolean("owned", false);
        int ownedCount = p.optInt("ownedCount", 0);
        int ownedLevel = p.optInt("ownedLevel", 0);
        boolean maxPreview = p.optBoolean("isMaxPreview", false);
        String iconUrl = p.optString("iconPath", "");
        String description = p.optString("description", "");

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(roundedBg(tPanelBg(), 22, 0, Color.TRANSPARENT));
        root.setPadding(dp(16), dp(14), dp(16), dp(14));

        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(true);
        sv.setScrollbarFadingEnabled(false);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(0, 0, dp(2), 0);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        FrameLayout iconBox = new FrameLayout(this);
        iconBox.setBackground(roundedBg(tLogBg(), 14, 1, tSurfaceStroke()));
        iconBox.setClipToOutline(true);
        TextView iconPh = makeTv(name.isEmpty() ? "?" : name.substring(0, 1), 18, tTextSub());
        iconPh.setTypeface(Typeface.DEFAULT_BOLD);
        iconPh.setGravity(Gravity.CENTER);
        iconBox.addView(iconPh, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        ImageView iconIv = new ImageView(this);
        iconIv.setScaleType(ImageView.ScaleType.CENTER_CROP);
        iconIv.setVisibility(View.GONE);
        iconBox.addView(iconIv, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        header.addView(iconBox, new LinearLayout.LayoutParams(dp(80), dp(80)));
        if (iconUrl != null && !iconUrl.isEmpty()) loadWikiIcon(iconUrl, iconIv, iconPh);

        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);
        info.setPadding(dp(12), 0, 0, 0);
        TextView nameTv = makeTv(name, 16, tTextPrimary());
        nameTv.setTypeface(Typeface.DEFAULT_BOLD);
        applyWikiTranslatable(nameTv, name, "", transTargets);
        info.addView(nameTv);
        String meta = joinNonEmpty(" · ", rarity, "无".equals(attr) ? "" : attr, weaponLabel, statusType);
        if (!meta.isEmpty()) {
            TextView metaTv = makeTv(meta, 11, tTextSub());
            metaTv.setPadding(0, dp(4), 0, 0);
            info.addView(metaTv);
        }
        String extra = joinNonEmpty(" · ", race, voice.isEmpty() ? "" : ("CV " + voice),
                ill.isEmpty() ? "" : ("绘 " + ill));
        if (!extra.isEmpty()) {
            TextView extraTv = makeTv(extra, 10, tTextSub());
            extraTv.setPadding(0, dp(3), 0, 0);
            info.addView(extraTv);
        }
        String ownText;
        if ("item".equals(kind)) {
            ownText = ownedCount >= 0 ? ("持有 ×" + ownedCount) : "持有数量未知";
        } else if ("equipment".equals(kind)) {
            ownText = owned ? ("已持有 ×" + Math.max(1, ownedCount)) : "未持有";
        } else {
            ownText = owned ? ("已持有" + (ownedLevel > 0 ? (" · Lv." + ownedLevel) : "")) : "未持有";
        }
        TextView ownTv = makeTv(ownText, 11, owned ? tAccentText() : tTextSub());
        ownTv.setTypeface(Typeface.DEFAULT_BOLD);
        ownTv.setPadding(0, dp(5), 0, 0);
        info.addView(ownTv);
        LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        header.addView(info, infoLp);
        box.addView(header);

        JSONObject stats = p.optJSONObject("stats");
        if (stats != null) {
            String statTitle = "面板数值";
            if (maxPreview) statTitle += "（满级预览）";
            else if (ownedLevel > 0) statTitle += "（当前 Lv." + ownedLevel + "）";
            addWikiDetailTitle(box, statTitle);
            String[] keys = {"hp", "atk", "matk", "def", "mdef", "spd", "mind", "crt"};
            String[] labels = {"HP", "ATK", "MATK", "DEF", "MDEF", "SPD", "MIND", "CRT"};
            for (int rowIdx = 0; rowIdx < 4; rowIdx++) {
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                for (int col = 0; col < 2; col++) {
                    int idx = rowIdx * 2 + col;
                    LinearLayout cell = new LinearLayout(this);
                    cell.setOrientation(LinearLayout.HORIZONTAL);
                    cell.setGravity(Gravity.CENTER_VERTICAL);
                    cell.setBackground(roundedBg(tLogBg(), 8, 0, Color.TRANSPARENT));
                    cell.setPadding(dp(8), dp(6), dp(8), dp(6));
                    TextView lb = makeTv(labels[idx], 9, tTextSub());
                    lb.setTypeface(Typeface.DEFAULT_BOLD);
                    cell.addView(lb);
                    String statText = "crt".equals(keys[idx])
                            ? String.format(Locale.US, "%.1f%%", stats.optDouble(keys[idx], 0) / 10.0)
                            : formatWikiNum(stats.optDouble(keys[idx], 0));
                    TextView val = makeTv(statText, 12, tTextPrimary());
                    val.setTypeface(Typeface.DEFAULT_BOLD);
                    val.setGravity(Gravity.END);
                    cell.addView(val, new LinearLayout.LayoutParams(0,
                            ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                    LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0,
                            ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                    clp.setMargins(col == 0 ? 0 : dp(3), 0, col == 1 ? 0 : dp(3), 0);
                    row.addView(cell, clp);
                }
                LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rlp.setMargins(0, rowIdx == 0 ? 0 : dp(3), 0, 0);
                box.addView(row, rlp);
            }
            double total = stats.optDouble("total", 0);
            if (total > 0) {
                TextView totalTv = makeTv("综合战力  " + formatWikiNum(total), 11, tTextPrimary());
                totalTv.setTypeface(Typeface.DEFAULT_BOLD);
                totalTv.setPadding(dp(2), dp(6), 0, 0);
                box.addView(totalTv);
            }
        }

        JSONArray skills = p.optJSONArray("skills");
        if (skills != null && skills.length() > 0) {
            addWikiDetailTitle(box, "技能 / 效果");
            for (int i = 0; i < skills.length(); i++) {
                JSONObject s = skills.optJSONObject(i);
                if (s == null) continue;
                String sk = s.optString("kind", "");
                String sn = s.optString("name", "");
                if (sn.isEmpty()) continue;
                String skillPrefix = sk.isEmpty() ? "" : ("[" + sk + "] ");
                TextView nt = makeTv(skillPrefix + sn, 11, tTextPrimary());
                nt.setTypeface(Typeface.DEFAULT_BOLD);
                nt.setPadding(dp(2), i == 0 ? dp(1) : dp(8), dp(2), 0);
                applyWikiTranslatable(nt, sn, skillPrefix, transTargets);
                box.addView(nt, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                String sd = s.optString("description", "");
                if (!sd.isEmpty()) addWikiDetailText(box, sd, 10, tTextSub(), 2, transTargets);
            }
        }

        JSONArray profiles = p.optJSONArray("profiles");
        if (profiles != null && profiles.length() > 0) {
            addWikiDetailTitle(box, "summon".equals(kind) ? "神器档案" : "角色档案");
            for (int i = 0; i < profiles.length(); i++) {
                JSONObject pr = profiles.optJSONObject(i);
                if (pr == null) continue;
                String pt = pr.optString("title", "档案");
                String px = pr.optString("text", "");
                if (px.trim().isEmpty()) continue;
                TextView tt = makeTv(pt, 10, tAccentText());
                tt.setTypeface(Typeface.DEFAULT_BOLD);
                tt.setPadding(dp(2), i == 0 ? dp(1) : dp(8), dp(2), 0);
                box.addView(tt);
                addWikiDetailText(box, px, 10, tTextPrimary(), 2, transTargets);
            }
        } else if (!description.trim().isEmpty()) {
            addWikiDetailTitle(box, "说明");
            addWikiDetailText(box, description, 10, tTextPrimary(), 1, transTargets);
        }

        sv.addView(box, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(sv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        Button close = makeSmallInspectBtn("关闭", true);
        close.setTextSize(12);
        close.setMinHeight(dp(40));
        close.setMinimumHeight(dp(40));
        LinearLayout.LayoutParams closeLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(40));
        closeLp.setMargins(0, dp(12), 0, 0);
        root.addView(close, closeLp);

        final AlertDialog dialog = new AlertDialog.Builder(this).setView(root).create();
        close.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dialog.dismiss(); }
        });
        dialog.setOnDismissListener(new android.content.DialogInterface.OnDismissListener() {
            @Override public void onDismiss(android.content.DialogInterface d) {
                if (wikiDetailDialog == dialog) wikiDetailDialog = null;
            }
        });
        wikiDetailDialog = dialog;
        dialog.show();
        translateWikiTargets(dialog, transTargets);
        Window win = dialog.getWindow();
        if (win != null) {
            win.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int sw = getResources().getDisplayMetrics().widthPixels;
            int sh = getResources().getDisplayMetrics().heightPixels;
            win.setLayout((int) (sw * 0.92f), (int) (sh * 0.82f));
        }
    }

    private File wikiIconCacheFile(String url) {
        File dir = new File(getFilesDir(), "wiki_icon_cache");
        if (!dir.exists()) dir.mkdirs();
        return new File(dir, sha256Hex(url) + ".img");
    }

    private Bitmap decodeWikiIcon(String url) {
        try {
            File f = wikiIconCacheFile(url);
            if (!f.exists() || f.length() <= 0 || f.length() > 1536L * 1024L) return null;
            return BitmapFactory.decodeFile(f.getAbsolutePath());
        } catch (Exception e) {
            return null;
        }
    }

    private Bitmap downloadWikiIcon(String url, String referer) {
        HttpURLConnection conn = null;
        File tmp = null;
        final long maxBytes = 1536L * 1024L;
        try {
            File dest = wikiIconCacheFile(url);
            URL u = new URL(url);
            conn = (HttpURLConnection) u.openConnection();
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(12000);
            conn.setInstanceFollowRedirects(true);
            conn.setRequestMethod("GET");
            conn.setRequestProperty("User-Agent", DESKTOP_UA);
            conn.setRequestProperty("Accept", "image/*,*/*;q=0.8");
            conn.setRequestProperty("Accept-Encoding", "identity");
            if (referer != null && (referer.startsWith("http://") || referer.startsWith("https://"))) {
                conn.setRequestProperty("Referer", referer);
            }
            try {
                String cookie = CookieManager.getInstance().getCookie(url);
                if (cookie != null && !cookie.isEmpty()) conn.setRequestProperty("Cookie", cookie);
            } catch (Exception ignored) {}
            int status = conn.getResponseCode();
            if (status != 200) return null;
            long len = conn.getContentLengthLong();
            if (len > maxBytes) return null;
            tmp = new File(dest.getAbsolutePath() + ".part");
            InputStream in = conn.getInputStream();
            FileOutputStream fos = new FileOutputStream(tmp);
            byte[] buf = new byte[8192];
            long total = 0;
            int n;
            try {
                while ((n = in.read(buf)) > 0) {
                    total += n;
                    if (total > maxBytes) throw new Exception("wiki icon too large");
                    fos.write(buf, 0, n);
                }
            } finally {
                try { fos.close(); } catch (Exception ignored) {}
                try { in.close(); } catch (Exception ignored) {}
            }
            if (tmp.length() <= 0) return null;
            if (dest.exists()) dest.delete();
            if (!tmp.renameTo(dest)) return null;
            tmp = null;
            Bitmap bmp = BitmapFactory.decodeFile(dest.getAbsolutePath());
            if (bmp == null) dest.delete();
            return bmp;
        } catch (Exception e) {
            try { if (tmp != null && tmp.exists()) tmp.delete(); } catch (Exception ignored) {}
            return null;
        } finally {
            try { if (conn != null) conn.disconnect(); } catch (Exception ignored) {}
        }
    }

    private void loadWikiIcon(final String url, final ImageView iv, final TextView placeholder) {
        if (url == null || url.isEmpty() || iv == null) return;
        if (avatarExecutor == null) return;
        iv.setTag(url);
        Bitmap mem = wikiIconMem.get(url);
        if (mem != null) {
            iv.setImageBitmap(mem);
            iv.setVisibility(View.VISIBLE);
            if (placeholder != null) placeholder.setVisibility(View.GONE);
            return;
        }
        iv.setVisibility(View.GONE);
        if (placeholder != null) placeholder.setVisibility(View.VISIBLE);
        final String referer = web != null ? web.getUrl() : null;
        try {
            avatarExecutor.execute(new Runnable() {
                @Override public void run() {
                    Bitmap bmp = decodeWikiIcon(url);
                    if (bmp == null) bmp = downloadWikiIcon(url, referer);
                    if (bmp == null) return;
                    wikiIconMem.put(url, bmp);
                    final Bitmap fb = bmp;
                    runOnUiThread(new Runnable() {
                        @Override public void run() {
                            Object t = iv.getTag();
                            if (t == null || !url.equals(String.valueOf(t))) return;
                            iv.setImageBitmap(fb);
                            iv.setVisibility(View.VISIBLE);
                            if (placeholder != null) placeholder.setVisibility(View.GONE);
                        }
                    });
                }
            });
        } catch (Exception ignored) {}
    }

    // ---------------- 游戏百科 END ----------------

    private boolean isCacheableAssetUrl(String url) {
        if (url == null) return false;
        String lower = url.toLowerCase(Locale.ROOT);
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) return false;
        String path = "";
        try { path = Uri.parse(url).getPath(); } catch (Exception ignored) {}
        if (path == null) path = "";
        path = path.toLowerCase(Locale.ROOT);
        if (path.isEmpty()) return false;
        if (lower.contains("google-analytics") || lower.contains("googletagmanager")
                || lower.contains("doubleclick") || lower.contains("facebook.net")) return false;
        String[] exts = {".png", ".jpg", ".jpeg", ".webp", ".gif", ".svg", ".js", ".css",
                ".json", ".bin", ".dat", ".wasm", ".bundle", ".atlas", ".skel", ".plist",
                ".mp3", ".ogg", ".m4a", ".aac", ".wav", ".flac",
                ".woff", ".woff2", ".ttf", ".otf", ".eot"};
        String ext = extOf(path);
        for (String e : exts) {
            if (e.equals(ext)) return true;
        }
        return false;
    }

    private String extOf(String pathOrUrl) {
        String p = pathOrUrl;
        try {
            int q = p.indexOf('?');
            if (q >= 0) p = p.substring(0, q);
            int h = p.indexOf('#');
            if (h >= 0) p = p.substring(0, h);
        } catch (Exception ignored) {}
        int slash = p.lastIndexOf('/');
        int dot = p.lastIndexOf('.');
        if (dot <= slash) return "";
        return p.substring(dot).toLowerCase(Locale.ROOT);
    }

    private String guessMime(String url) {
        String path = url;
        try { path = Uri.parse(url).getPath(); } catch (Exception ignored) {}
        String ext = extOf(path == null ? "" : path);
        if (".js".equals(ext)) return "application/javascript";
        if (".css".equals(ext)) return "text/css";
        if (".png".equals(ext)) return "image/png";
        if (".jpg".equals(ext) || ".jpeg".equals(ext)) return "image/jpeg";
        if (".webp".equals(ext)) return "image/webp";
        if (".gif".equals(ext)) return "image/gif";
        if (".svg".equals(ext)) return "image/svg+xml";
        if (".json".equals(ext)) return "application/json";
        if (".wasm".equals(ext)) return "application/wasm";
        if (".plist".equals(ext) || ".atlas".equals(ext)) return "text/plain";
        if (".mp3".equals(ext)) return "audio/mpeg";
        if (".ogg".equals(ext)) return "audio/ogg";
        if (".m4a".equals(ext) || ".aac".equals(ext)) return "audio/mp4";
        if (".wav".equals(ext)) return "audio/wav";
        if (".flac".equals(ext)) return "audio/flac";
        if (".woff".equals(ext)) return "font/woff";
        if (".woff2".equals(ext)) return "font/woff2";
        if (".ttf".equals(ext)) return "font/ttf";
        if (".otf".equals(ext)) return "font/otf";
        if (".eot".equals(ext)) return "application/vnd.ms-fontobject";
        return "application/octet-stream";
    }

    private String sha256Hex(String s) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] dig = md.digest(s.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(dig.length * 2);
            for (byte b : dig) sb.append(String.format(Locale.ROOT, "%02x", b & 0xff));
            return sb.toString();
        } catch (Exception e) {
            return Integer.toHexString(s.hashCode());
        }
    }

    private File cacheFileFor(String url) {
        if (assetCacheDir == null) assetCacheDir = new File(getFilesDir(), "asset_cache");
        if (!assetCacheDir.exists()) assetCacheDir.mkdirs();
        return new File(assetCacheDir, sha256Hex(url) + ".cache");
    }

    private boolean hasRangeHeader(WebResourceRequest request) {
        try {
            Map<String, String> h = request.getRequestHeaders();
            if (h == null) return false;
            for (String k : h.keySet()) {
                if (k != null && k.equalsIgnoreCase("range")) return true;
            }
        } catch (Exception ignored) {}
        return false;
    }

    private WebResourceResponse serveCachedAsset(String url) {
        try {
            File f = cacheFileFor(url);
            if (!f.exists() || f.length() <= 0) return null;
            String mime = guessMime(url);
            if (mime.contains("json") && System.currentTimeMillis() - f.lastModified() > 24L * 3600L * 1000L) {
                return null;
            }
            String encoding = (mime.startsWith("text/") || mime.contains("javascript")
                    || mime.contains("json") || mime.contains("xml")) ? "utf-8" : null;
            Map<String, String> headers = new HashMap<>();
            headers.put("Cache-Control", "max-age=604800");
            headers.put("Access-Control-Allow-Origin", "*");
            headers.put("Content-Length", String.valueOf(f.length()));
            return new WebResourceResponse(mime, encoding, 200, "OK", headers, new FileInputStream(f));
        } catch (Exception e) {
            return null;
        }
    }

    private static void setFirstCacheError(AtomicReference<String> ref, String msg) {
        if (ref != null && msg != null && !msg.isEmpty()) ref.compareAndSet(null, msg);
    }

    private HttpURLConnection openCacheConnection(String url, String referer,
                                                  AtomicReference<String> errOut) {
        String current = url;
        for (int depth = 0; depth < 6; depth++) {
            HttpURLConnection conn = null;
            try {
                URL u = new URL(current);
                conn = (HttpURLConnection) u.openConnection();
                conn.setConnectTimeout(12000);
                conn.setReadTimeout(25000);
                // Android 的 HttpURLConnection 不跟随 http/https 跨协议跳转，这里手动跟。
                conn.setInstanceFollowRedirects(false);
                conn.setRequestMethod("GET");
                conn.setRequestProperty("User-Agent", DESKTOP_UA);
                conn.setRequestProperty("Accept", "*/*");
                conn.setRequestProperty("Accept-Encoding", "identity");
                if (referer != null && !referer.isEmpty()) {
                    conn.setRequestProperty("Referer", referer);
                }
                String cookie = CookieManager.getInstance().getCookie(current);
                if (cookie != null && !cookie.isEmpty()) conn.setRequestProperty("Cookie", cookie);
                int status = conn.getResponseCode();
                if (status == 301 || status == 302 || status == 303 || status == 307 || status == 308) {
                    String loc = conn.getHeaderField("Location");
                    conn.disconnect();
                    if (loc == null || loc.trim().isEmpty()) {
                        setFirstCacheError(errOut, "重定向地址为空");
                        return null;
                    }
                    current = new URL(u, loc.trim()).toString();
                    continue;
                }
                if (status != 200 && status != 206) {
                    setFirstCacheError(errOut, "HTTP " + status);
                    conn.disconnect();
                    return null;
                }
                return conn;
            } catch (Exception e) {
                String m = e.getClass().getSimpleName();
                if (e.getMessage() != null && !e.getMessage().isEmpty()) m += ": " + e.getMessage();
                setFirstCacheError(errOut, m);
                if (conn != null) conn.disconnect();
                return null;
            }
        }
        setFirstCacheError(errOut, "重定向次数过多");
        return null;
    }

    private long downloadToCache(String url, String referer, File dest, long remaining,
                                 AtomicReference<String> errOut) {
        HttpURLConnection conn = null;
        File part = new File(dest.getAbsolutePath() + ".part");
        try {
            conn = openCacheConnection(url, referer, errOut);
            if (conn == null) return -1;
            long len = conn.getContentLengthLong();
            if (len > remaining || len > MAX_SINGLE_ASSET_BYTES) {
                setFirstCacheError(errOut, "文件过大（" + formatBytes(len) + "）");
                return -1;
            }
            InputStream raw = conn.getInputStream();
            InputStream in = raw;
            String enc = conn.getContentEncoding();
            if (enc != null) {
                String le = enc.toLowerCase(Locale.ROOT);
                if (le.contains("gzip")) in = new GZIPInputStream(raw);
                else if (le.contains("deflate")) in = new InflaterInputStream(raw);
            }
            FileOutputStream fos = new FileOutputStream(part);
            long total = 0;
            byte[] buf = new byte[16384];
            int n;
            try {
                while ((n = in.read(buf)) > 0) {
                    if (assetPreloadStopRequested) throw new Exception("stopped");
                    total += n;
                    if (total > remaining || total > MAX_SINGLE_ASSET_BYTES) {
                        throw new Exception("asset too large");
                    }
                    fos.write(buf, 0, n);
                }
            } finally {
                try { fos.close(); } catch (Exception ignored) {}
                try { in.close(); } catch (Exception ignored) {}
            }
            if (total <= 0) {
                part.delete();
                setFirstCacheError(errOut, "下载内容为空");
                return -1;
            }
            if (dest.exists()) dest.delete();
            if (!part.renameTo(dest)) {
                part.delete();
                setFirstCacheError(errOut, "写入缓存文件失败");
                return -1;
            }
            return dest.exists() ? dest.length() : -1;
        } catch (Exception e) {
            try { part.delete(); } catch (Exception ignored) {}
            if (!assetPreloadStopRequested) {
                String m = e.getMessage() != null && !e.getMessage().isEmpty()
                        ? e.getMessage() : e.getClass().getSimpleName();
                setFirstCacheError(errOut, m);
            }
            return -1;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private long dirSize(File dir) {
        if (dir == null || !dir.exists()) return 0;
        if (dir.isFile()) return dir.length();
        long total = 0;
        File[] files = dir.listFiles();
        if (files != null) {
            for (File f : files) {
                if (f.isDirectory()) total += dirSize(f);
                else total += f.length();
            }
        }
        return total;
    }

    private String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024L * 1024L) return String.format(Locale.US, "%.0f KB", bytes / 1024.0);
        return String.format(Locale.US, "%.1f MB", bytes / 1048576.0);
    }

    private void updateCacheButtonText() {
        if (!assetPreloadRunning) updateCacheIdleUi(dirSize(assetCacheDir));
    }

    private boolean isNoiseLog(String msg) {
        if (msg == null) return false;
        String m = msg.trim();
        if (m.isEmpty()) return false;
        String lower = m.toLowerCase(Locale.ROOT);
        if (lower.contains("platform.twitter.com") || lower.contains("twitter.com/widgets")
                || lower.contains("tweet_button") || lower.contains("twimg.com")
                || lower.contains("type=share") || lower.contains("original_referer")
                || lower.contains("%3a%2f%2f")
                || lower.contains("failed to load resource") || lower.contains("net::err_")
                || lower.contains("google-analytics") || lower.contains("googletagmanager")
                || lower.contains("facebook.net")) {
            return true;
        }
        // 过长的 URL / 网页资源日志不进入运行日志
        if (m.length() > 260 && (lower.contains("http") || lower.contains("www."))) return true;
        return false;
    }

    private int countLogLines(CharSequence cs) {
        if (cs == null) return 0;
        int n = 0;
        for (int i = 0; i < cs.length(); i++) {
            if (cs.charAt(i) == '\n') n++;
        }
        return n;
    }

    private void scrollLogToBottom() {
        if (logScroll == null || logText == null) return;
        final Runnable r = new Runnable() {
            @Override public void run() {
                if (logScroll == null || logText == null) return;
                int viewH = logScroll.getHeight() - logScroll.getPaddingTop() - logScroll.getPaddingBottom();
                int target = Math.max(0, logText.getHeight() - Math.max(0, viewH));
                logScroll.scrollTo(0, target);
            }
        };
        logScroll.post(r);
        logScroll.postDelayed(r, 80);
        logScroll.postDelayed(r, 220);
    }

    private void appendLog(final String level, final String msg) {
        if (isNoiseLog(msg)) return;
        if (debuggable) {
            String lv = level == null ? "INFO" : level.toUpperCase(Locale.ROOT);
            if ("ERR".equals(lv)) Log.e("ValeforButler", "[" + lv + "] " + msg);
            else if ("WARN".equals(lv)) Log.w("ValeforButler", "[" + lv + "] " + msg);
            else Log.i("ValeforButler", "[" + lv + "] " + msg);
        }
        Runnable r = new Runnable() {
            @Override public void run() {
                if (logText == null || logScroll == null) return;
                String ts = timeFmt.format(new Date());
                String lv = level == null ? "INFO" : level.toUpperCase(Locale.ROOT);
                String line = ts + " [" + lv + "] " + msg + "\n";
                logText.append(line);
                logLineCount++;
                CharSequence cur = logText.getText();
                if (cur != null && cur.length() > 20000) {
                    CharSequence tail = cur.subSequence(cur.length() - 14000, cur.length());
                    logText.setText(tail);
                    cur = tail;
                    logLineCount = countLogLines(cur);
                }
                while (logLineCount > MAX_LOG_LINES) {
                    CharSequence c = logText.getText();
                    if (c == null) break;
                    int nl = c.toString().indexOf('\n');
                    if (nl < 0) break;
                    logText.setText(c.subSequence(nl + 1, c.length()));
                    logLineCount--;
                }
                scrollLogToBottom();
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) r.run();
        else ui.post(r);
    }

    @Override
    public void onBackPressed() {
        if (popupOverlay != null) { closeLoginPopup(); return; }
        if (isTeamInspectPageVisible()) { closeTeamInspectPage(); return; }
        if (isWikiPageVisible()) { closeGameWikiPage(); return; }
        if (panel != null && panel.getVisibility() == View.VISIBLE) { collapsePanel(); return; }
        if (web != null && web.canGoBack()) { web.goBack(); return; }
        super.onBackPressed();
    }

    @Override
    protected void onDestroy() {
        try {
            cancelReconnectTimeout();
            if (iconPulseAnim != null) { iconPulseAnim.cancel(); iconPulseAnim = null; }
            if (switchTone != null) { switchTone.release(); switchTone = null; }
            if (loginPopup != null) loginPopup.destroy();
            if (web != null) web.destroy();
            if (cacheExecutor != null) cacheExecutor.shutdownNow();
            if (avatarExecutor != null) avatarExecutor.shutdownNow();
        } catch (Exception ignored) {}
        super.onDestroy();
    }
}
