package com.pulsecontrol.gt3;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.StatusBarManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.graphics.drawable.LayerDrawable;
import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.PopupWindow;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {

    private static final String TAG = "PulseLightHub";
    // Themeable Layout Containers
    private View layoutRoot;
    private View layoutNavBar;
    private View navTabsLayout;
    private View navTabIndicator;
    private View pageStudioInner;
    private View pageEngineInner;

    // Navigation Tabs (2 tabs: 0 - Glyph Studio, 1 - Settings)
    private TextView navTabStudio;
    private TextView navTabEngine;

    private android.widget.FrameLayout pageContainer;
    private int mCurrentTab = 0;
    private View pageStudio;
    private View pageEngine;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    // --- Page 2: Glyph Studio ---
    private RealmeGlyphView glyphVectorView;
    private ColorSliderView colorSliderPicker;
    private TextView btnToggleCustomColor;
    private LinearLayout layoutCustomColorPicker;
    private ColorWheelView customColorWheel;
    private ModernSwitch switchRainbow;
    private boolean mIsCustomColorExpanded = false;
    private TextView btnPulseAll;

    private SpectrumVisualizerView studioSpectrumVisualizer;
    private TextView btnModeFast, btnModeDeep;
    private View layoutDeepSpectrumSelector;
    private TextView btnSpecNarrow, btnSpecWide;
    private TextView tvSpectrumRmsVal;
    private TextView btnAutoCalibrate;
    private TextView btnRandomConfig;
    private TextView btnResetDefaults;
    private TextView tvDiagramIntervalVal;
    private SeekBar seekDiagramInterval;
    private TextView tvSpectrumGainVal;
    private SeekBar seekSpectrumGain;
    private long mLastDiagramUpdateTime = 0;

    private View containerFastMode, containerDeepMode;
    private LinearLayout layoutQuickTriggersList;
    private final List<TextView> mQuickTriggerButtons = new ArrayList<>();
    private ModernSwitch switchBandEnabled, switchBandColorCycle, switchBandOrRandom;
    private TextView tvSelectedBandTitle, tvSelectedBandGainVal;
    private SeekBar seekBandGain;
    private TextView tvSelectedBandThreshVal;
    private SeekBar seekBandThresh;
    private ColorSliderView bandColorPicker;
    private TextView tvBandColorValue;
    private TextView btnBandColorGlobal;

    private final TextView[] mColPatternButtons = new TextView[20];

    // Preset Dropdown
    private LinearLayout layoutPresetDropdown;
    private TextView tvPresetDropdownName, tvPresetDropdownBadge, tvPresetDropdownArrow;
    private TextView btnStudioAddPreset, btnStudioExportPreset, btnStudioImportPreset;

    // Bluetooth Latency Compensation Offset
    private ModernSwitch switchBluetoothDelay;
    private View layoutBluetoothDelayControls;
    private TextView tvBluetoothDelayValue;
    private SeekBar seekBluetoothDelay;

    // Breathe QS Settings
    private SeekBar seekBreatheInterval, seekBreatheDuration;
    private TextView tvBreatheIntervalVal, tvBreatheDurationVal;

    // Glyph Beat Hold Times
    private ModernSwitch switchGlyphMinTime, switchGlyphMaxTime;
    private View containerGlyphMinTime, containerGlyphMaxTime;
    private TextView tvGlyphMinTimeVal, tvGlyphMaxTimeVal;
    private SeekBar seekGlyphMinTime, seekGlyphMaxTime;

    // Expanded Audio Filters
    private ModernSwitch switchFilterOnset, switchFilterLoudness;
    private View containerLoudnessSlider;
    private TextView tvLoudnessGateVal;
    private SeekBar seekLoudnessGate;
    private ModernSwitch switchFilterFInterp, switchFilterVariation, switchFilterLimiter;
    private View containerFilterFInterp, containerFilterVariation;
    private TextView tvFilterFInterpVal, tvFilterVariationVal;
    private SeekBar seekFilterFInterp, seekFilterVariation;

    private int mSelectedBandIndex = 2;
    private boolean mSelectedBandIsWide = true;

    // Presets Dialog State
    private static final int PRESET_TAB_STANDARD = 0;
    private static final int PRESET_TAB_USER = 1;
    private int mPresetTabMode = PRESET_TAB_STANDARD;
    private String mSelectedSubgenreFilter = null;

    // Device Model Selection (GT 5 vs GT NEO 5)
    private View btnModelGt5, btnModelGtNeo5;
    private RealmeGlyphView previewGlyphGt5, previewGlyphGtNeo5;
    private TextView tvLabelModelGt5, tvLabelModelGtNeo5;
    private View layoutGt3Mode;
    private ModernSwitch switchRealmeGt3;
    private ValueAnimator mGt3SlideAnimator;

    // Screen Mirroring (Edge Illumination)
    private ModernSwitch switchScreenMirror;
    private ScreenMirrorOverlayView screenMirrorOverlay;
    private boolean mIsScreenMirrorActive = false;

    // Band Patterns vs Neo 5 Single Glyph Reaction
    private View containerBandPatterns, containerNeo5BandReaction;
    private TextView btnNeo5Activate, btnNeo5Color, btnNeo5FlashColor, btnNeo5Deactivate;

    // --- Page 3: Settings (Engine & Customization) ---
    private ModernSwitch switchAudioEngine;
    private ModernSwitch switchEngineBandThreshold;
    private TextView tvEngineStatusDesc;
    private SpectrumVisualizerView engineSpectrumVisualizer;
    private ThemePaletteView paletteBgColor, paletteAccentColor;
    private ModernSwitch switchLegacyDesign;
    private TextView btnSliderStyleNew, btnSliderStyleOld;
    private TextView tvSensitivityValue;
    private SeekBar seekSensitivity;
    private TextView tvDecayValue;
    private SeekBar seekDecay;

    private static final int REQUEST_MEDIA_PROJECTION = 1001;
    private boolean mIsUpdatingEngineUI = false;

    private AudioAnalyzer mAudioAnalyzer;

    private final PulseLightingCoordinator.AudioEngineStateListener mAudioEngineListener =
            enabled -> runOnUiThread(() -> {
                updateEngineControls();
                if (!enabled) {
                    if (engineSpectrumVisualizer != null && mAudioAnalyzer != null) {
                        engineSpectrumVisualizer.updateData(mAudioAnalyzer.getEmptyResult());
                    }
                    if (studioSpectrumVisualizer != null && mAudioAnalyzer != null) {
                        studioSpectrumVisualizer.updateData(mAudioAnalyzer.getEmptyResult());
                    }
                    if (PulseLightingCoordinator.getMode(MainActivity.this) == PulseLightingCoordinator.MODE_NONE) {
                        RealmeGlyphDriver.turnOff();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAudioAnalyzer = new AudioAnalyzer(this);

        initViews();
        setupNavigation();
        setupStudioPage();
        setupEnginePage();

        RealmeGlyphDriver.init(this);

        PulseLightingCoordinator.addAudioEngineStateListener(mAudioEngineListener);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO}, 1002);
            }
        }

        // If engine is not already running in background, keep it OFF on cold start
        if (!PulseAudioService.isRunning()) {
            AudioAnalyzer.setEngineEnabled(this, false);
        }

        // Start on Tab 0 (Glyph Studio)
        selectTab(0);
    }

    @Override
    protected void onDestroy() {
        PulseLightingCoordinator.removeAudioEngineStateListener(mAudioEngineListener);
        super.onDestroy();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        checkPendingProjectionRequest(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        ThemeManager.updateAppIcon(this, ThemeManager.getAccentColor(this));
        applyThemeColors(ThemeManager.getBackgroundColor(this), ThemeManager.getAccentColor(this));
        syncColorTargetUI();
        syncBluetoothDelayUI();
        updateEngineControls();
        attachFrameListener();
        checkPendingProjectionRequest(getIntent());
    }

    private void checkPendingProjectionRequest(Intent intent) {
        if (intent != null && intent.getBooleanExtra("request_projection", false)) {
            intent.removeExtra("request_projection");
            requestSystemAudioCapture();
        }
    }

    private void requestSystemAudioCapture() {
        if (PulseAudioService.hasProjectionData()) {
            PulseLightingCoordinator.activateAudio(this);
            return;
        }
        android.media.projection.MediaProjectionManager mpm =
                (android.media.projection.MediaProjectionManager) getSystemService(Context.MEDIA_PROJECTION_SERVICE);
        if (mpm != null) {
            try {
                startActivityForResult(mpm.createScreenCaptureIntent(), REQUEST_MEDIA_PROJECTION);
            } catch (Throwable t) {
                Log.e(TAG, "MediaProjection intent failed: " + t);
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mIsScreenMirrorActive) {
            exitScreenMirror();
        }
        PulseAudioService.setFrameListener(null);
    }

    @Override
    public void onBackPressed() {
        if (mIsScreenMirrorActive) {
            exitScreenMirror();
            return;
        }
        super.onBackPressed();
    }

    private void attachFrameListener() {
        PulseAudioService.setFrameListener((result, currentColor) -> {
            mainHandler.post(() -> {
                long now = System.currentTimeMillis();
                int interval = (mAudioAnalyzer != null) ? mAudioAnalyzer.getDiagramIntervalMs() : 100;
                boolean shouldUpdateDiagram = (now - mLastDiagramUpdateTime >= interval);

                if (mCurrentTab == 0 && studioSpectrumVisualizer != null) {
                    studioSpectrumVisualizer.latchHits(result);
                } else if (mCurrentTab == 1 && engineSpectrumVisualizer != null) {
                    engineSpectrumVisualizer.latchHits(result);
                }

                if (shouldUpdateDiagram) {
                    mLastDiagramUpdateTime = now;
                    int accentColor = ThemeManager.getAccentColor(MainActivity.this);
                    if (mCurrentTab == 0) {
                        if (studioSpectrumVisualizer != null) {
                            studioSpectrumVisualizer.setBarColor(accentColor);
                            studioSpectrumVisualizer.updateData(result);
                        }
                        if (tvSpectrumRmsVal != null) {
                            tvSpectrumRmsVal.setText(String.format(java.util.Locale.US, "RMS %d%%", (int) (result.rmsLoudness * 100)));
                        }
                    } else if (mCurrentTab == 1) {
                        if (engineSpectrumVisualizer != null) {
                            engineSpectrumVisualizer.setBarColor(accentColor);
                            engineSpectrumVisualizer.updateData(result);
                        }
                    }
                }

                if (result.isColorCycle) {
                    if (colorSliderPicker != null && colorSliderPicker.getColor() != currentColor) {
                        colorSliderPicker.setColor(currentColor);
                    }
                }

                if (glyphVectorView != null && (mCurrentTab == 0 || mCurrentTab == 1) && !glyphVectorView.isUserTouching()) {
                    if (result.activeLedMask != 0) {
                        glyphVectorView.setSegmentIntensity(result.activeLedMask, result.intensity, currentColor);
                    } else {
                        glyphVectorView.fadeSegmentToResting(RealmeGlyphDriver.LED_ALL, 120);
                    }
                }

                if (mIsScreenMirrorActive && screenMirrorOverlay != null) {
                    if (result.activeLedMask != 0) {
                        int colA = (glyphVectorView != null) ? glyphVectorView.getSegmentColor(RealmeGlyphDriver.LED_A) : currentColor;
                        int colB = (glyphVectorView != null) ? glyphVectorView.getSegmentColor(RealmeGlyphDriver.LED_B) : currentColor;
                        int colC = (glyphVectorView != null) ? glyphVectorView.getSegmentColor(RealmeGlyphDriver.LED_C) : currentColor;
                        int colD = (glyphVectorView != null) ? glyphVectorView.getSegmentColor(RealmeGlyphDriver.LED_D) : currentColor;
                        screenMirrorOverlay.setSegmentIntensity(result.activeLedMask, result.intensity, colA, colB, colC, colD);
                    } else {
                        int decay = (mAudioAnalyzer != null) ? mAudioAnalyzer.getDecayMs() : 120;
                        screenMirrorOverlay.fadeSegmentToResting(RealmeGlyphDriver.LED_ALL, decay);
                    }
                }
            });
        });
    }

    private void initViews() {
        layoutRoot = findViewById(R.id.layout_root);
        layoutNavBar = findViewById(R.id.layout_nav_bar);
        navTabsLayout = findViewById(R.id.nav_tabs_layout);
        navTabIndicator = findViewById(R.id.nav_tab_indicator);

        if (navTabsLayout != null) {
            navTabsLayout.addOnLayoutChangeListener((v, left, top, right, bottom, oldL, oldT, oldR, oldB) -> {
                if (right - left != oldR - oldL) {
                    animateTabSwitch(mCurrentTab, mCurrentTab, false);
                }
            });
        }

        navTabStudio = findViewById(R.id.nav_tab_studio);
        navTabEngine = findViewById(R.id.nav_tab_engine);

        pageContainer = findViewById(R.id.page_container);
        pageStudio = findViewById(R.id.page_studio);
        pageEngine = findViewById(R.id.page_engine);

        pageStudioInner = findViewById(R.id.page_studio_inner);
        pageEngineInner = findViewById(R.id.page_engine_inner);

        if (pageStudio != null) pageStudio.setVisibility(View.VISIBLE);
        if (pageEngine != null) pageEngine.setVisibility(View.GONE);
    }

    // =========================================================================
    // NAVIGATION (2 Tabs: 0 - Glyph Studio, 1 - Settings)
    // =========================================================================
    private void setupNavigation() {
        navTabStudio.setOnClickListener(v -> selectTab(0));
        navTabEngine.setOnClickListener(v -> selectTab(1));
    }

    private void applyButtonFeedback(View view) {
        if (view == null) return;
        view.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    v.animate()
                            .scaleX(0.975f)
                            .scaleY(0.975f)
                            .setDuration(120)
                            .setInterpolator(ThemeManager.EASE_OUT)
                            .start();
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    v.animate()
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .setDuration(150)
                            .setInterpolator(ThemeManager.EASE_OUT)
                            .start();
                    break;
            }
            return false;
        });
    }

    private View getPageView(int tabIndex) {
        switch (tabIndex) {
            case 0: return pageStudio;
            case 1: return pageEngine;
            default: return null;
        }
    }

    private void selectTab(int index) {
        int oldIndex = mCurrentTab;
        mCurrentTab = index;

        View oldPage = getPageView(oldIndex);
        View newPage = getPageView(index);

        if (oldPage != null && newPage != null && oldIndex != index && oldPage.getVisibility() == View.VISIBLE) {
            float slideDist = 8.0f * getResources().getDisplayMetrics().density;
            float direction = (index > oldIndex) ? 1.0f : -1.0f;

            oldPage.animate()
                    .alpha(0.0f)
                    .translationX(-direction * slideDist)
                    .setDuration(140)
                    .setInterpolator(ThemeManager.EASE_OUT)
                    .withEndAction(() -> {
                        oldPage.setVisibility(View.GONE);
                        oldPage.setAlpha(1.0f);
                        oldPage.setTranslationX(0.0f);
                    })
                    .start();

            newPage.setVisibility(View.VISIBLE);
            newPage.setAlpha(0.0f);
            newPage.setTranslationX(direction * slideDist);
            newPage.animate()
                    .alpha(1.0f)
                    .translationX(0.0f)
                    .setDuration(180)
                    .setInterpolator(ThemeManager.EASE_OUT)
                    .start();
        } else {
            if (pageStudio != null) pageStudio.setVisibility(index == 0 ? View.VISIBLE : View.GONE);
            if (pageEngine != null) pageEngine.setVisibility(index == 1 ? View.VISIBLE : View.GONE);
        }

        if (index == 0) {
            syncColorTargetUI();
            updateStudioSpectrumUI();
            updateStudioPatternsUI();
            updatePresetDropdownUI();
        } else if (index == 1) {
            updateEngineControls();
            if (engineSpectrumVisualizer != null && mAudioAnalyzer != null) {
                engineSpectrumVisualizer.setSpectrumMode(mAudioAnalyzer.getSpectrumMode());
            }
        }

        animateTabSwitch(oldIndex, index, oldIndex != index);
    }

    private void animateTabSwitch(int oldIndex, int newIndex, boolean animate) {
        if (navTabsLayout == null || navTabIndicator == null) return;

        boolean legacy = ThemeManager.isLegacyDesign(this);
        int bgColor = ThemeManager.getBackgroundColor(this);
        int accent = ThemeManager.getAccentColor(this);
        int activeTextColor;
        int inactiveTextColor;

        if (legacy) {
            activeTextColor = ThemeManager.getContrastTextColor(accent);
            inactiveTextColor = getColor(R.color.text_secondary);
            navTabIndicator.setBackground(ThemeManager.createPillDrawable(accent, 999, this));
        } else {
            int raisedBg = ThemeManager.getRaisedSurfaceColor(bgColor);
            activeTextColor = getColor(R.color.text_white);
            inactiveTextColor = getColor(R.color.text_muted);
            // Nested radius math: 12dp outer container - 4dp padding = 8dp inner indicator
            navTabIndicator.setBackground(ThemeManager.createCardDrawable(raisedBg, ThemeManager.HAIRLINE_STRONG, 8, this));
        }

        int usableWidth = navTabsLayout.getWidth() - navTabsLayout.getPaddingLeft() - navTabsLayout.getPaddingRight();
        if (usableWidth <= 0) {
            navTabsLayout.post(() -> animateTabSwitch(oldIndex, newIndex, false));
            return;
        }

        TextView targetTab = (newIndex == 0) ? navTabStudio : navTabEngine;
        int targetWidth;
        float targetX;
        if (targetTab != null && targetTab.getWidth() > 0) {
            targetWidth = targetTab.getWidth();
            targetX = (float) targetTab.getLeft();
        } else {
            targetWidth = usableWidth / 2;
            targetX = (float) (newIndex * targetWidth);
        }

        ViewGroup.LayoutParams lp = navTabIndicator.getLayoutParams();
        if (lp.width != targetWidth) {
            lp.width = targetWidth;
            navTabIndicator.setLayoutParams(lp);
        }

        TextView[] tabs = new TextView[]{navTabStudio, navTabEngine};
        android.graphics.Typeface tabTf = legacy
                ? android.graphics.Typeface.DEFAULT_BOLD
                : android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL);
        for (TextView tab : tabs) {
            if (tab != null) {
                tab.setTypeface(tabTf);
            }
        }

        if (animate) {
            navTabIndicator.animate()
                    .translationX(targetX)
                    .setDuration(legacy ? 220 : 180)
                    .setInterpolator(legacy ? new DecelerateInterpolator(1.8f) : ThemeManager.EASE_OUT)
                    .start();

            for (int i = 0; i < tabs.length; i++) {
                TextView tab = tabs[i];
                if (tab == null) continue;
                boolean isSelected = (i == newIndex);
                int fromColor = tab.getCurrentTextColor();
                int toColor = isSelected ? activeTextColor : inactiveTextColor;

                if (legacy && isSelected) {
                    tab.setScaleX(0.92f);
                    tab.setScaleY(0.92f);
                    tab.animate()
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .setDuration(220)
                            .setInterpolator(new DecelerateInterpolator(1.8f))
                            .start();
                }

                ValueAnimator colorAnim = ValueAnimator.ofObject(new ArgbEvaluator(), fromColor, toColor);
                colorAnim.setDuration(legacy ? 200 : 180);
                colorAnim.setInterpolator(ThemeManager.EASE_OUT);
                colorAnim.addUpdateListener(anim -> tab.setTextColor((int) anim.getAnimatedValue()));
                colorAnim.start();
            }
        } else {
            navTabIndicator.setTranslationX(targetX);
            for (int i = 0; i < tabs.length; i++) {
                if (tabs[i] != null) {
                    tabs[i].setTextColor(i == newIndex ? activeTextColor : inactiveTextColor);
                }
            }
        }
    }

    private static int intervalProgressToMs(int progress) {
        if (progress <= 0) return 10;
        float fraction = progress / 100.0f;
        return Math.max(10, Math.min(1000, (int) Math.round(Math.pow(fraction, 2.0) * 990.0 + 10.0)));
    }

    private static int intervalMsToProgress(int ms) {
        if (ms <= 10) return 0;
        double frac = Math.sqrt((Math.min(1000, Math.max(10, ms)) - 10.0) / 990.0);
        return Math.max(0, Math.min(100, (int) Math.round(frac * 100.0)));
    }

    private static String formatIntervalLabel(int ms) {
        if (ms <= 10) {
            return "10 ms · tiempo real";
        } else {
            return ms + " ms";
        }
    }

    // =========================================================================
    // PAGE 2: GLYPH STUDIO (Direct Settings.Global + Always-On Aura)
    // =========================================================================
    private void setupStudioPage() {
        setupAudioEngineSwitch();
        glyphVectorView = findViewById(R.id.glyph_vector_view);
        colorSliderPicker = findViewById(R.id.color_slider_view);

        int currentDeviceModel = DeviceModelManager.getDeviceModel(this);
        if (glyphVectorView != null) {
            glyphVectorView.setDeviceModel(currentDeviceModel, false);
        }
        if (colorSliderPicker != null) {
            colorSliderPicker.setDeviceModel(currentDeviceModel);
        }

        // Custom Color Toggle & Wheel
        btnToggleCustomColor = findViewById(R.id.btn_toggle_custom_color);
        layoutCustomColorPicker = findViewById(R.id.layout_custom_color_picker);
        customColorWheel = findViewById(R.id.custom_color_wheel);
        switchRainbow = findViewById(R.id.switch_rainbow);

        if (btnToggleCustomColor != null) {
            applyButtonFeedback(btnToggleCustomColor);
            btnToggleCustomColor.setOnClickListener(v -> toggleCustomColorPicker());
        }

        if (customColorWheel != null) {
            customColorWheel.setOnColorChangeListener(new ColorWheelView.OnColorChangeListener() {
                @Override
                public void onColorChanged(int color, boolean fromUser) {
                    if (GlyphColorManager.isRainbowMode(MainActivity.this)) return;
                    if (fromUser) {
                        applyTargetColor(color, false);
                    }
                }
                @Override
                public void onColorChangeStop(int color) {
                    if (GlyphColorManager.isRainbowMode(MainActivity.this)) return;
                    RealmeGlyphDriver.flashSegment(RealmeGlyphDriver.LED_ALL, color, 600);
                    applyTargetColor(color, false);
                }
            });
        }

        if (switchRainbow != null) {
            boolean isRainbow = GlyphColorManager.isRainbowMode(this);
            switchRainbow.setChecked(isRainbow);
            updateRainbowControlsUI(isRainbow, false);
            switchRainbow.setOnCheckedChangeListener((view, isChecked) -> {
                GlyphColorManager.setRainbowMode(this, isChecked);
                updateRainbowControlsUI(isChecked, true);
                if (isChecked) {
                    int rand = GlyphColorManager.getNextRainbowColor();
                    RealmeGlyphDriver.flashSegment(RealmeGlyphDriver.LED_ALL, rand, 400);
                    if (glyphVectorView != null) glyphVectorView.setPreviewColor(rand);
                } else {
                    syncColorTargetUI();
                }
            });
        }

        if (colorSliderPicker != null) {
            colorSliderPicker.setOnColorChangeListener(new ColorSliderView.OnColorChangeListener() {
                @Override
                public void onColorChanged(int color, boolean fromUser) {
                    if (GlyphColorManager.isRainbowMode(MainActivity.this)) return;
                    if (fromUser) {
                        applyTargetColor(color, true);
                    }
                }

                @Override
                public void onColorChangeStop(int color) {
                    if (GlyphColorManager.isRainbowMode(MainActivity.this)) return;
                    RealmeGlyphDriver.flashSegment(RealmeGlyphDriver.LED_ALL, color, 600);
                    applyTargetColor(color, true);
                }
            });
        }

        syncColorTargetUI();

        // Bluetooth Latency Compensation Offset
        switchBluetoothDelay = findViewById(R.id.switch_bluetooth_delay);
        layoutBluetoothDelayControls = findViewById(R.id.layout_bluetooth_delay_controls);
        tvBluetoothDelayValue = findViewById(R.id.tv_bluetooth_delay_value);
        seekBluetoothDelay = findViewById(R.id.seek_bluetooth_delay);
        setupBluetoothDelayControls();

        // Preset Dropdown
        layoutPresetDropdown = findViewById(R.id.layout_preset_dropdown);
        tvPresetDropdownName = findViewById(R.id.tv_preset_dropdown_name);
        tvPresetDropdownBadge = findViewById(R.id.tv_preset_dropdown_badge);
        tvPresetDropdownArrow = findViewById(R.id.tv_preset_dropdown_arrow);
        if (layoutPresetDropdown != null) {
            applyButtonFeedback(layoutPresetDropdown);
            layoutPresetDropdown.setOnClickListener(v -> showPresetDropdownDialog());
        }
        updatePresetDropdownUI();

        btnStudioAddPreset = findViewById(R.id.btn_studio_add_preset);
        btnStudioExportPreset = findViewById(R.id.btn_studio_export_preset);
        btnStudioImportPreset = findViewById(R.id.btn_studio_import_preset);
        if (btnStudioAddPreset != null) {
            applyButtonFeedback(btnStudioAddPreset);
            btnStudioAddPreset.setOnClickListener(v -> showSavePresetDialog());
        }
        if (btnStudioExportPreset != null) {
            applyButtonFeedback(btnStudioExportPreset);
            btnStudioExportPreset.setOnClickListener(v -> exportActivePresetToClipboard());
        }
        if (btnStudioImportPreset != null) {
            applyButtonFeedback(btnStudioImportPreset);
            btnStudioImportPreset.setOnClickListener(v -> showImportPresetDialog());
        }

        // Spectrum Visualizer & Controls
        studioSpectrumVisualizer = findViewById(R.id.studio_spectrum_visualizer);
        btnModeFast = findViewById(R.id.btn_mode_fast);
        btnModeDeep = findViewById(R.id.btn_mode_deep);
        layoutDeepSpectrumSelector = findViewById(R.id.layout_deep_spectrum_selector);
        btnSpecNarrow = findViewById(R.id.btn_spec_narrow);
        btnSpecWide = findViewById(R.id.btn_spec_wide);
        tvSpectrumRmsVal = findViewById(R.id.tv_spectrum_rms_val);
        btnAutoCalibrate = findViewById(R.id.btn_auto_calibrate);
        btnRandomConfig = findViewById(R.id.btn_random_config);
        btnResetDefaults = findViewById(R.id.btn_reset_defaults);
        tvDiagramIntervalVal = findViewById(R.id.tv_diagram_interval_val);
        seekDiagramInterval = findViewById(R.id.seek_diagram_interval);

        applyButtonFeedback(btnModeFast);
        applyButtonFeedback(btnModeDeep);
        applyButtonFeedback(btnSpecNarrow);
        applyButtonFeedback(btnSpecWide);
        applyButtonFeedback(btnAutoCalibrate);
        applyButtonFeedback(btnRandomConfig);
        applyButtonFeedback(btnResetDefaults);

        containerFastMode = findViewById(R.id.container_fast_mode);
        containerDeepMode = findViewById(R.id.container_deep_mode);
        layoutQuickTriggersList = findViewById(R.id.layout_quick_triggers_list);

        tvSelectedBandTitle = findViewById(R.id.tv_selected_band_title);
        tvSelectedBandGainVal = findViewById(R.id.tv_selected_band_gain_val);
        seekBandGain = findViewById(R.id.seek_band_gain);
        tvSelectedBandThreshVal = findViewById(R.id.tv_selected_band_thresh_val);
        seekBandThresh = findViewById(R.id.seek_band_thresh);
        bandColorPicker = findViewById(R.id.band_color_picker);
        tvBandColorValue = findViewById(R.id.tv_band_color_value);
        btnBandColorGlobal = findViewById(R.id.btn_band_color_global);

        if (bandColorPicker != null) {
            bandColorPicker.setOnColorChangeListener(new ColorSliderView.OnColorChangeListener() {
                @Override
                public void onColorChanged(int color, boolean fromUser) {
                    if (!fromUser || mAudioAnalyzer == null) return;
                    if (mSelectedBandIsWide) {
                        mAudioAnalyzer.setWideBandColor(mSelectedBandIndex, color, MainActivity.this);
                    } else {
                        mAudioAnalyzer.setNarrowBandColor(mSelectedBandIndex, color, MainActivity.this);
                    }
                    PulseAudioService.syncLiveParams(mAudioAnalyzer);
                    PulseAudioService.reloadSettings(MainActivity.this);
                    if (studioSpectrumVisualizer != null) {
                        studioSpectrumVisualizer.setBandColor(mSelectedBandIndex, mSelectedBandIsWide, color);
                    }
                    if (engineSpectrumVisualizer != null) {
                        engineSpectrumVisualizer.setBandColor(mSelectedBandIndex, mSelectedBandIsWide, color);
                    }
                    if (tvBandColorValue != null) {
                        tvBandColorValue.setText(ColorSliderView.getColorName(color));
                    }
                    if (btnBandColorGlobal != null) {
                        updatePill(btnBandColorGlobal, false);
                    }
                    RealmeGlyphDriver.flashSegment(RealmeGlyphDriver.LED_ALL, color, 300);
                    if (glyphVectorView != null) {
                        glyphVectorView.setSegmentIntensity(RealmeGlyphDriver.LED_ALL, 1.0f, color);
                        mainHandler.postDelayed(() -> {
                            if (glyphVectorView != null) {
                                glyphVectorView.fadeSegmentToResting(RealmeGlyphDriver.LED_ALL, 180);
                            }
                        }, 300);
                    }
                }
            });
        }

        if (btnBandColorGlobal != null) {
            applyButtonFeedback(btnBandColorGlobal);
            btnBandColorGlobal.setOnClickListener(v -> {
                if (mAudioAnalyzer == null) return;
                if (mSelectedBandIsWide) {
                    mAudioAnalyzer.setWideBandColor(mSelectedBandIndex, 0, MainActivity.this);
                } else {
                    mAudioAnalyzer.setNarrowBandColor(mSelectedBandIndex, 0, MainActivity.this);
                }
                PulseAudioService.syncLiveParams(mAudioAnalyzer);
                PulseAudioService.reloadSettings(MainActivity.this);
                if (studioSpectrumVisualizer != null) {
                    studioSpectrumVisualizer.setBandColor(mSelectedBandIndex, mSelectedBandIsWide, 0);
                }
                if (engineSpectrumVisualizer != null) {
                    engineSpectrumVisualizer.setBandColor(mSelectedBandIndex, mSelectedBandIsWide, 0);
                }
                if (bandColorPicker != null) {
                    bandColorPicker.clearSelection();
                }
                if (tvBandColorValue != null) {
                    tvBandColorValue.setText("Global");
                }
                updatePill(btnBandColorGlobal, true);
            });
        }

        View btnInfoBandColor = findViewById(R.id.btn_info_band_color);
        if (btnInfoBandColor != null) {
            btnInfoBandColor.setOnClickListener(v -> showInfoBubble(v, "Color de esta banda",
                    "Asigna un color o degradado fijo a esta frecuencia. Cuando esta barra dispare el LED, se encenderá en ese color.\n\nPulsa «Global» para volver al color principal o al modo Arcoíris."));
        }

        if (btnAutoCalibrate != null) {
            btnAutoCalibrate.setOnClickListener(v -> showAutoCalibrationDialog());
        }

        if (btnRandomConfig != null) {
            btnRandomConfig.setOnClickListener(v -> {
                if (mAudioAnalyzer != null) {
                    mAudioAnalyzer.generateRandomConfig(this);
                }
                PulseAudioService.randomizeAnalyzerConfig(this);
                mSelectedBandIndex = 0;
                mSelectedBandIsWide = (mAudioAnalyzer != null && mAudioAnalyzer.getSpectrumMode() == AudioAnalyzer.SPECTRUM_MODE_WIDE);
                updateStudioSpectrumUI();
                updateBandGainControls();
                updateBandPatternButtonsUI();
                renderQuickTriggersList();
                updateEngineControls();
                updateAllPresetsUI();

                int curColor = GlyphColorManager.getUnifiedColor(this);
                if (glyphVectorView != null) {
                    glyphVectorView.setSegmentIntensity(RealmeGlyphDriver.LED_ALL, 1.0f, curColor);
                    mainHandler.postDelayed(() -> {
                        if (glyphVectorView != null) {
                            glyphVectorView.fadeSegmentToResting(RealmeGlyphDriver.LED_ALL, 180);
                        }
                    }, 250);
                }
                RealmeGlyphDriver.flashSegment(RealmeGlyphDriver.LED_ALL, curColor, 250);
            });
        }

        if (btnResetDefaults != null) {
            btnResetDefaults.setOnClickListener(v -> {
                new AlertDialog.Builder(this)
                        .setTitle("Restablecer ajustes")
                        .setMessage("¿Restablecer todas las ganancias, umbrales, intervalo del gráfico y patrones LED a sus valores predeterminados?")
                        .setPositiveButton("Restablecer", (dialog, which) -> resetAllToDefaults())
                        .setNegativeButton("Cancelar", null)
                        .show();
            });
        }

        if (seekDiagramInterval != null) {
            int currentMs = (mAudioAnalyzer != null) ? mAudioAnalyzer.getDiagramIntervalMs() : 1;
            int initialProg = intervalMsToProgress(currentMs);
            seekDiagramInterval.setProgress(initialProg);
            if (tvDiagramIntervalVal != null) {
                tvDiagramIntervalVal.setText(formatIntervalLabel(currentMs));
            }

            seekDiagramInterval.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    int intervalMs = intervalProgressToMs(progress);
                    if (fromUser && mAudioAnalyzer != null) {
                        mAudioAnalyzer.setDiagramIntervalMs(intervalMs);
                        mAudioAnalyzer.saveSettings(MainActivity.this);
                    }
                    if (tvDiagramIntervalVal != null) {
                        tvDiagramIntervalVal.setText(formatIntervalLabel(intervalMs));
                    }
                }
                @Override public void onStartTrackingTouch(SeekBar seekBar) {}
                @Override public void onStopTrackingTouch(SeekBar seekBar) {}
            });
        }

        tvSpectrumGainVal = findViewById(R.id.tv_spectrum_gain_val);
        seekSpectrumGain = findViewById(R.id.seek_spectrum_gain);
        if (seekSpectrumGain != null && mAudioAnalyzer != null) {
            float gain = mAudioAnalyzer.getSpectrumVisualGain();
            int prog = Math.round(((gain - 0.5f) / 2.5f) * 50.0f);
            seekSpectrumGain.setProgress(Math.max(0, Math.min(50, prog)));
            if (tvSpectrumGainVal != null) {
                tvSpectrumGainVal.setText(String.format(java.util.Locale.US, "%.2fx", gain));
            }
            if (studioSpectrumVisualizer != null) studioSpectrumVisualizer.setVisualGain(gain);
            if (engineSpectrumVisualizer != null) engineSpectrumVisualizer.setVisualGain(gain);
            seekSpectrumGain.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (fromUser && mAudioAnalyzer != null) {
                        float g = 0.5f + (progress / 50.0f) * 2.5f;
                        g = Math.round(g * 100.0f) / 100.0f;
                        mAudioAnalyzer.setSpectrumVisualGain(g, MainActivity.this);
                        if (studioSpectrumVisualizer != null) studioSpectrumVisualizer.setVisualGain(g);
                        if (engineSpectrumVisualizer != null) engineSpectrumVisualizer.setVisualGain(g);
                        if (tvSpectrumGainVal != null) {
                            tvSpectrumGainVal.setText(String.format(java.util.Locale.US, "%.2fx", g));
                        }
                    }
                }
                @Override public void onStartTrackingTouch(SeekBar seekBar) {}
                @Override public void onStopTrackingTouch(SeekBar seekBar) {}
            });
        }

        View btnInfoSpectrumGain = findViewById(R.id.btn_info_spectrum_gain);
        if (btnInfoSpectrumGain != null) {
            btnInfoSpectrumGain.setOnClickListener(v -> showInfoBubble(v, "Sensibilidad del espectro",
                    "Escala visual de las barras de 0.50x a 3.00x.\n\nPermite realzar canciones suaves o moderar picos en pistas fuertes. No afecta los destellos físicos del LED."));
        }

        switchBandEnabled = findViewById(R.id.switch_band_enabled);
        switchBandColorCycle = findViewById(R.id.switch_band_color_cycle);
        switchBandOrRandom = findViewById(R.id.switch_band_or_random);
        if (switchBandOrRandom != null) {
            switchBandOrRandom.setOnCheckedChangeListener((view, isChecked) -> {
                if (mAudioAnalyzer == null) return;
                if (mSelectedBandIsWide) {
                    mAudioAnalyzer.setWideOrRandom(mSelectedBandIndex, isChecked);
                } else {
                    mAudioAnalyzer.setNarrowOrRandom(mSelectedBandIndex, isChecked);
                }
                mAudioAnalyzer.saveSettings(MainActivity.this);
                PulseAudioService.reloadSettings(MainActivity.this);
            });
        }

        if (btnModeFast != null) btnModeFast.setOnClickListener(v -> setStudioAnalysisMode(AudioAnalyzer.STUDIO_MODE_FAST));
        if (btnModeDeep != null) btnModeDeep.setOnClickListener(v -> setStudioAnalysisMode(AudioAnalyzer.STUDIO_MODE_DEEP));
        if (btnSpecNarrow != null) btnSpecNarrow.setOnClickListener(v -> setStudioSpectrumMode(AudioAnalyzer.SPECTRUM_MODE_NARROW));
        if (btnSpecWide != null) btnSpecWide.setOnClickListener(v -> setStudioSpectrumMode(AudioAnalyzer.SPECTRUM_MODE_WIDE));

        if (studioSpectrumVisualizer != null) {
            studioSpectrumVisualizer.setOnBandSelectedListener((bandIndex, isWide) -> {
                mSelectedBandIndex = bandIndex;
                mSelectedBandIsWide = isWide;
                updateBandGainControls();
                updateBandPatternButtonsUI();
            });
            for (int i = 0; i < 4; i++) {
                studioSpectrumVisualizer.setBandEnabled(i, false, mAudioAnalyzer.isNarrowBandEnabled(i));
            }
            for (int i = 0; i < 12; i++) {
                studioSpectrumVisualizer.setBandEnabled(i, true, mAudioAnalyzer.isWideBandEnabled(i));
            }
        }

        if (seekBandGain != null) {
            seekBandGain.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (fromUser) {
                        float gain = 0.20f + (progress / 280.0f) * 2.80f;
                        if (mSelectedBandIsWide) {
                            mAudioAnalyzer.setWideGain(mSelectedBandIndex, gain);
                        } else {
                            mAudioAnalyzer.setNarrowGain(mSelectedBandIndex, gain);
                        }
                        PulseAudioService.syncLiveParams(mAudioAnalyzer);
                        if (tvSelectedBandGainVal != null) {
                            tvSelectedBandGainVal.setText(String.format(java.util.Locale.US, "%.2fx", gain));
                        }
                    }
                }
                @Override public void onStartTrackingTouch(SeekBar seekBar) {}
                @Override public void onStopTrackingTouch(SeekBar seekBar) {
                    if (mAudioAnalyzer != null) {
                        mAudioAnalyzer.saveSettings(MainActivity.this);
                    }
                }
            });
        }

        if (seekBandThresh != null) {
            seekBandThresh.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (fromUser) {
                        float thresh = progress / 100.0f;
                        if (mSelectedBandIsWide) {
                            mAudioAnalyzer.setWideThreshold(mSelectedBandIndex, thresh);
                        } else {
                            mAudioAnalyzer.setNarrowThreshold(mSelectedBandIndex, thresh);
                        }
                        PulseAudioService.syncLiveParams(mAudioAnalyzer);
                        float eff = mAudioAnalyzer.getEffectiveThreshold(thresh);
                        if (studioSpectrumVisualizer != null) {
                            studioSpectrumVisualizer.setBandThreshold(mSelectedBandIndex, mSelectedBandIsWide, eff);
                        }
                        if (engineSpectrumVisualizer != null) {
                            engineSpectrumVisualizer.setBandThreshold(mSelectedBandIndex, mSelectedBandIsWide, eff);
                        }
                        if (tvSelectedBandThreshVal != null) {
                            tvSelectedBandThreshVal.setText(progress + "%");
                        }
                    }
                }
                @Override public void onStartTrackingTouch(SeekBar seekBar) {}
                @Override public void onStopTrackingTouch(SeekBar seekBar) {
                    if (mAudioAnalyzer != null) {
                        mAudioAnalyzer.saveSettings(MainActivity.this);
                    }
                }
            });
        }

        // Per-Band Pattern Buttons (Deep Mode)
        mColPatternButtons[0] = findViewById(R.id.pattern_col_off);
        mColPatternButtons[1] = findViewById(R.id.pattern_col_top);
        mColPatternButtons[2] = findViewById(R.id.pattern_col_bottom);
        mColPatternButtons[3] = findViewById(R.id.pattern_col_left);
        mColPatternButtons[4] = findViewById(R.id.pattern_col_right);
        mColPatternButtons[5] = findViewById(R.id.pattern_col_top_bottom);
        mColPatternButtons[6] = findViewById(R.id.pattern_col_left_right);
        mColPatternButtons[7] = findViewById(R.id.pattern_col_top_left);
        mColPatternButtons[8] = findViewById(R.id.pattern_col_top_right);
        mColPatternButtons[9] = findViewById(R.id.pattern_col_bottom_left);
        mColPatternButtons[10] = findViewById(R.id.pattern_col_bottom_right);
        mColPatternButtons[11] = findViewById(R.id.pattern_col_top_or_bottom);
        mColPatternButtons[12] = findViewById(R.id.pattern_col_left_or_right);
        mColPatternButtons[13] = findViewById(R.id.pattern_col_top_or_left);
        mColPatternButtons[14] = findViewById(R.id.pattern_col_top_or_right);
        mColPatternButtons[15] = findViewById(R.id.pattern_col_bottom_or_left);
        mColPatternButtons[16] = findViewById(R.id.pattern_col_bottom_or_right);
        mColPatternButtons[17] = findViewById(R.id.pattern_col_random_single);
        mColPatternButtons[18] = findViewById(R.id.pattern_col_random_pattern);
        mColPatternButtons[19] = findViewById(R.id.pattern_col_all);

        final int[] colPatternVals = {
            AudioAnalyzer.PATTERN_OFF,
            AudioAnalyzer.PATTERN_TOP,
            AudioAnalyzer.PATTERN_BOTTOM,
            AudioAnalyzer.PATTERN_LEFT,
            AudioAnalyzer.PATTERN_RIGHT,
            AudioAnalyzer.PATTERN_TOP_BOTTOM,
            AudioAnalyzer.PATTERN_LEFT_RIGHT,
            AudioAnalyzer.PATTERN_TOP_LEFT,
            AudioAnalyzer.PATTERN_TOP_RIGHT,
            AudioAnalyzer.PATTERN_BOTTOM_LEFT,
            AudioAnalyzer.PATTERN_BOTTOM_RIGHT,
            AudioAnalyzer.PATTERN_TOP_OR_BOTTOM,
            AudioAnalyzer.PATTERN_LEFT_OR_RIGHT,
            AudioAnalyzer.PATTERN_TOP_OR_LEFT,
            AudioAnalyzer.PATTERN_TOP_OR_RIGHT,
            AudioAnalyzer.PATTERN_BOTTOM_OR_LEFT,
            AudioAnalyzer.PATTERN_BOTTOM_OR_RIGHT,
            AudioAnalyzer.PATTERN_RANDOM_SINGLE,
            AudioAnalyzer.PATTERN_RANDOM_PATTERN,
            AudioAnalyzer.PATTERN_ALL
        };

        for (int i = 0; i < mColPatternButtons.length; i++) {
            final int pVal = colPatternVals[i];
            if (mColPatternButtons[i] != null) {
                applyButtonFeedback(mColPatternButtons[i]);
                mColPatternButtons[i].setOnClickListener(v -> selectBandPattern(pVal));
            }
        }

        containerBandPatterns = findViewById(R.id.container_band_patterns);
        containerNeo5BandReaction = findViewById(R.id.container_neo5_band_reaction);
        btnNeo5Activate = findViewById(R.id.btn_neo5_activate);
        btnNeo5Color = findViewById(R.id.btn_neo5_color);
        btnNeo5FlashColor = findViewById(R.id.btn_neo5_flash_color);
        btnNeo5Deactivate = findViewById(R.id.btn_neo5_deactivate);

        if (btnNeo5Activate != null) {
            applyButtonFeedback(btnNeo5Activate);
            btnNeo5Activate.setOnClickListener(v -> selectBandPattern(AudioAnalyzer.PATTERN_ALL));
        }
        if (btnNeo5Color != null) {
            applyButtonFeedback(btnNeo5Color);
            btnNeo5Color.setOnClickListener(v -> selectBandPattern(AudioAnalyzer.PATTERN_COLOR_CYCLE));
        }
        if (btnNeo5FlashColor != null) {
            applyButtonFeedback(btnNeo5FlashColor);
            btnNeo5FlashColor.setOnClickListener(v -> selectBandPattern(AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE));
        }
        if (btnNeo5Deactivate != null) {
            applyButtonFeedback(btnNeo5Deactivate);
            btnNeo5Deactivate.setOnClickListener(v -> selectBandPattern(AudioAnalyzer.PATTERN_OFF));
        }

        // Glyph Beat Hold Times
        switchGlyphMinTime = findViewById(R.id.switch_glyph_min_time);
        containerGlyphMinTime = findViewById(R.id.container_glyph_min_time);
        tvGlyphMinTimeVal = findViewById(R.id.tv_glyph_min_time_val);
        seekGlyphMinTime = findViewById(R.id.seek_glyph_min_time);

        switchGlyphMaxTime = findViewById(R.id.switch_glyph_max_time);
        containerGlyphMaxTime = findViewById(R.id.container_glyph_max_time);
        tvGlyphMaxTimeVal = findViewById(R.id.tv_glyph_max_time_val);
        seekGlyphMaxTime = findViewById(R.id.seek_glyph_max_time);

        if (switchGlyphMinTime != null) {
            switchGlyphMinTime.setChecked(mAudioAnalyzer.isEnableMinHoldTime());
            switchGlyphMinTime.setOnCheckedChangeListener((view, isChecked) -> {
                mAudioAnalyzer.setEnableMinHoldTime(isChecked);
                mAudioAnalyzer.saveSettings(MainActivity.this);
                if (containerGlyphMinTime != null) {
                    containerGlyphMinTime.setVisibility(isChecked ? View.VISIBLE : View.GONE);
                }
            });
        }
        if (containerGlyphMinTime != null) {
            containerGlyphMinTime.setVisibility(mAudioAnalyzer.isEnableMinHoldTime() ? View.VISIBLE : View.GONE);
        }
        if (seekGlyphMinTime != null) {
            int holdMs = mAudioAnalyzer.getMinHoldTimeMs();
            seekGlyphMinTime.setProgress(Math.max(0, Math.min(290, holdMs - 10)));
            if (tvGlyphMinTimeVal != null) {
                tvGlyphMinTimeVal.setText(holdMs + " ms");
            }
            seekGlyphMinTime.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (fromUser) {
                        int ms = 10 + progress;
                        mAudioAnalyzer.setMinHoldTimeMs(ms);
                        PulseAudioService.syncLiveParams(mAudioAnalyzer);
                        if (tvGlyphMinTimeVal != null) {
                            tvGlyphMinTimeVal.setText(ms + " ms");
                        }
                    }
                }
                @Override public void onStartTrackingTouch(SeekBar seekBar) {}
                @Override public void onStopTrackingTouch(SeekBar seekBar) {
                    if (mAudioAnalyzer != null) {
                        mAudioAnalyzer.saveSettings(MainActivity.this);
                    }
                }
            });
        }

        if (switchGlyphMaxTime != null) {
            switchGlyphMaxTime.setChecked(mAudioAnalyzer.isEnableMaxHoldTime());
            switchGlyphMaxTime.setOnCheckedChangeListener((view, isChecked) -> {
                mAudioAnalyzer.setEnableMaxHoldTime(isChecked);
                mAudioAnalyzer.saveSettings(MainActivity.this);
                if (containerGlyphMaxTime != null) {
                    containerGlyphMaxTime.setVisibility(isChecked ? View.VISIBLE : View.GONE);
                }
            });
        }
        if (containerGlyphMaxTime != null) {
            containerGlyphMaxTime.setVisibility(mAudioAnalyzer.isEnableMaxHoldTime() ? View.VISIBLE : View.GONE);
        }
        if (seekGlyphMaxTime != null) {
            int maxMs = mAudioAnalyzer.getMaxHoldTimeMs();
            seekGlyphMaxTime.setProgress(Math.max(0, Math.min(950, maxMs - 50)));
            if (tvGlyphMaxTimeVal != null) {
                tvGlyphMaxTimeVal.setText(maxMs + " ms");
            }
            seekGlyphMaxTime.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (fromUser) {
                        int ms = 50 + progress;
                        mAudioAnalyzer.setMaxHoldTimeMs(ms);
                        PulseAudioService.syncLiveParams(mAudioAnalyzer);
                        if (tvGlyphMaxTimeVal != null) {
                            tvGlyphMaxTimeVal.setText(ms + " ms");
                        }
                    }
                }
                @Override public void onStartTrackingTouch(SeekBar seekBar) {}
                @Override public void onStopTrackingTouch(SeekBar seekBar) {
                    if (mAudioAnalyzer != null) {
                        mAudioAnalyzer.saveSettings(MainActivity.this);
                    }
                }
            });
        }

        View btnInfoGlyphMinTime = findViewById(R.id.btn_info_glyph_min_time);
        if (btnInfoGlyphMinTime != null) {
            btnInfoGlyphMinTime.setOnClickListener(v -> showInfoBubble(v, "Tiempo mínimo de retención",
                    "Duración mínima del destello por cada pulso detectado (de 10 a 300 ms).\n\nGarantiza una luz nítida sin microparpadeos."));
        }
        View btnInfoGlyphMaxTime = findViewById(R.id.btn_info_glyph_max_time);
        if (btnInfoGlyphMaxTime != null) {
            btnInfoGlyphMaxTime.setOnClickListener(v -> showInfoBubble(v, "Tiempo máximo de encendido",
                    "Tiempo límite de encendido continuo (de 50 a 1000 ms).\n\nApaga el LED durante graves largos para evitar deslumbramiento."));
        }

        // Audio Analyzer Filters
        switchFilterOnset = findViewById(R.id.switch_filter_onset);
        switchFilterLoudness = findViewById(R.id.switch_filter_loudness);
        containerLoudnessSlider = findViewById(R.id.container_loudness_slider);
        tvLoudnessGateVal = findViewById(R.id.tv_loudness_gate_val);
        seekLoudnessGate = findViewById(R.id.seek_loudness_gate);

        if (switchFilterOnset != null) {
            switchFilterOnset.setChecked(mAudioAnalyzer.isEnableOnset());
            switchFilterOnset.setOnCheckedChangeListener((view, isChecked) -> {
                mAudioAnalyzer.setEnableOnset(isChecked);
                mAudioAnalyzer.saveSettings(MainActivity.this);
            });
        }

        if (switchFilterLoudness != null) {
            switchFilterLoudness.setChecked(mAudioAnalyzer.isEnableLoudnessGate());
            switchFilterLoudness.setOnCheckedChangeListener((view, isChecked) -> {
                mAudioAnalyzer.setEnableLoudnessGate(isChecked);
                mAudioAnalyzer.saveSettings(MainActivity.this);
                if (containerLoudnessSlider != null) {
                    containerLoudnessSlider.setVisibility(isChecked ? View.VISIBLE : View.GONE);
                }
            });
        }
        if (containerLoudnessSlider != null) {
            containerLoudnessSlider.setVisibility(mAudioAnalyzer.isEnableLoudnessGate() ? View.VISIBLE : View.GONE);
        }

        if (seekLoudnessGate != null) {
            float lg = mAudioAnalyzer.getLoudnessGateThreshold();
            seekLoudnessGate.setProgress(Math.round(lg * 100.0f));
            if (tvLoudnessGateVal != null) {
                tvLoudnessGateVal.setText(Math.round(lg * 100.0f) + "%");
            }
            seekLoudnessGate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (fromUser) {
                        float gate = progress / 100.0f;
                        mAudioAnalyzer.setLoudnessGateThreshold(gate);
                        PulseAudioService.syncLiveParams(mAudioAnalyzer);
                        if (tvLoudnessGateVal != null) {
                            tvLoudnessGateVal.setText(progress + "%");
                        }
                    }
                }
                @Override public void onStartTrackingTouch(SeekBar seekBar) {}
                @Override public void onStopTrackingTouch(SeekBar seekBar) {
                    if (mAudioAnalyzer != null) {
                        mAudioAnalyzer.saveSettings(MainActivity.this);
                    }
                }
            });
        }

        // Filter 3: FInterp
        switchFilterFInterp = findViewById(R.id.switch_filter_finterp);
        containerFilterFInterp = findViewById(R.id.container_filter_finterp);
        tvFilterFInterpVal = findViewById(R.id.tv_filter_finterp_val);
        seekFilterFInterp = findViewById(R.id.seek_filter_finterp);

        if (switchFilterFInterp != null) {
            switchFilterFInterp.setChecked(mAudioAnalyzer.isEnableFInterp());
            switchFilterFInterp.setOnCheckedChangeListener((view, isChecked) -> {
                mAudioAnalyzer.setEnableFInterp(isChecked);
                mAudioAnalyzer.saveSettings(MainActivity.this);
                if (containerFilterFInterp != null) {
                    containerFilterFInterp.setVisibility(isChecked ? View.VISIBLE : View.GONE);
                }
            });
        }
        if (containerFilterFInterp != null) {
            containerFilterFInterp.setVisibility(mAudioAnalyzer.isEnableFInterp() ? View.VISIBLE : View.GONE);
        }
        if (seekFilterFInterp != null) {
            float sp = mAudioAnalyzer.getFInterpSpeed();
            seekFilterFInterp.setProgress(Math.max(0, Math.min(45, Math.round(sp - 5.0f))));
            if (tvFilterFInterpVal != null) {
                tvFilterFInterpVal.setText(String.format(java.util.Locale.US, "%.1f", sp));
            }
            seekFilterFInterp.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (fromUser) {
                        float speed = 5.0f + progress;
                        mAudioAnalyzer.setFInterpSpeed(speed);
                        PulseAudioService.syncLiveParams(mAudioAnalyzer);
                        if (tvFilterFInterpVal != null) {
                            tvFilterFInterpVal.setText(String.format(java.util.Locale.US, "%.1f", speed));
                        }
                    }
                }
                @Override public void onStartTrackingTouch(SeekBar seekBar) {}
                @Override public void onStopTrackingTouch(SeekBar seekBar) {
                    if (mAudioAnalyzer != null) {
                        mAudioAnalyzer.saveSettings(MainActivity.this);
                    }
                }
            });
        }

        // Filter 4: Random Variation
        switchFilterVariation = findViewById(R.id.switch_filter_variation);
        containerFilterVariation = findViewById(R.id.container_filter_variation);
        tvFilterVariationVal = findViewById(R.id.tv_filter_variation_val);
        seekFilterVariation = findViewById(R.id.seek_filter_variation);

        if (switchFilterVariation != null) {
            switchFilterVariation.setChecked(mAudioAnalyzer.isEnableRandomVariation());
            switchFilterVariation.setOnCheckedChangeListener((view, isChecked) -> {
                mAudioAnalyzer.setEnableRandomVariation(isChecked);
                mAudioAnalyzer.saveSettings(MainActivity.this);
                if (containerFilterVariation != null) {
                    containerFilterVariation.setVisibility(isChecked ? View.VISIBLE : View.GONE);
                }
            });
        }
        if (containerFilterVariation != null) {
            containerFilterVariation.setVisibility(mAudioAnalyzer.isEnableRandomVariation() ? View.VISIBLE : View.GONE);
        }
        if (seekFilterVariation != null) {
            float depth = mAudioAnalyzer.getRandomVariationDepth();
            seekFilterVariation.setProgress(Math.max(0, Math.min(35, Math.round((depth - 0.05f) * 100.0f))));
            if (tvFilterVariationVal != null) {
                tvFilterVariationVal.setText(Math.round(depth * 100.0f) + "%");
            }
            seekFilterVariation.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (fromUser) {
                        float d = 0.05f + (progress / 100.0f);
                        mAudioAnalyzer.setRandomVariationDepth(d);
                        PulseAudioService.syncLiveParams(mAudioAnalyzer);
                        if (tvFilterVariationVal != null) {
                            tvFilterVariationVal.setText(Math.round(d * 100.0f) + "%");
                        }
                    }
                }
                @Override public void onStartTrackingTouch(SeekBar seekBar) {}
                @Override public void onStopTrackingTouch(SeekBar seekBar) {
                    if (mAudioAnalyzer != null) {
                        mAudioAnalyzer.saveSettings(MainActivity.this);
                    }
                }
            });
        }

        // Filter 5: Peak Limiter
        switchFilterLimiter = findViewById(R.id.switch_filter_limiter);
        if (switchFilterLimiter != null) {
            switchFilterLimiter.setChecked(mAudioAnalyzer.isEnableLimiter());
            switchFilterLimiter.setOnCheckedChangeListener((view, isChecked) -> {
                mAudioAnalyzer.setEnableLimiter(isChecked);
                mAudioAnalyzer.saveSettings(MainActivity.this);
            });
        }

        // Info buttons in Glyph Studio
        View btnInfoAnalysisMode = findViewById(R.id.btn_info_analysis_mode);
        if (btnInfoAnalysisMode != null) {
            btnInfoAnalysisMode.setOnClickListener(v -> showInfoBubble(v, "Modos de análisis espectral",
                    "Rápido — ventana de 1024 muestras con mínima latencia y reacción inmediata a ritmos veloces.\n\nProfundo — ventana de 2048 muestras (resolución de 21.5 Hz) para separar con precisión sub-graves, bombo y melodía."));
        }

        View btnInfoSpectrumMode = findViewById(R.id.btn_info_spectrum_mode);
        if (btnInfoSpectrumMode != null) {
            btnInfoSpectrumMode.setOnClickListener(v -> showInfoBubble(v, "Modos de bandas del espectro",
                    "Estrecho (4 bandas) — división clásica: Sub 20-80 Hz, Kick 80-220 Hz, Snare/melodía 220-2800 Hz y Treble 2.8-16 kHz.\n\nAmplio (12 bandas) — escala musical detallada de 22 Hz a 16.5 kHz con indicadores de pico y umbral en cada barra."));
        }

        View btnInfoDiagramInterval = findViewById(R.id.btn_info_diagram_interval);
        if (btnInfoDiagramInterval != null) {
            btnInfoDiagramInterval.setOnClickListener(v -> showInfoBubble(v, "Intervalo del gráfico",
                    "Frecuencia de actualización del espectro en pantalla (de 0.001 s a 1 s).\n\nControla el consumo de pantalla y batería sin afectar la velocidad del LED físico."));
        }

        View btnInfoQuickTriggers = findViewById(R.id.btn_info_quick_triggers);
        if (btnInfoQuickTriggers != null) {
            btnInfoQuickTriggers.setOnClickListener(v -> showInfoBubble(v, "Combinaciones rápidas de disparo",
                    "Biblioteca de 12 patrones rítmicos predefinidos: divisiones, rotaciones, estéreo lateral, cruz diagonal y ondas."));
        }

        View btnInfoBandSound = findViewById(R.id.btn_info_band_sound);
        if (btnInfoBandSound != null) {
            btnInfoBandSound.setOnClickListener(this::showSelectedBandSoundInfo);
        }

        View btnInfoBandGain = findViewById(R.id.btn_info_band_gain);
        if (btnInfoBandGain != null) {
            btnInfoBandGain.setOnClickListener(v -> showInfoBubble(v, "Sensibilidad de la banda seleccionada",
                    "Multiplicador de volumen de 0.20x a 3.00x para la banda elegida.\n\nPermite reforzar sonidos suaves o atenuar graves excesivos."));
        }

        View btnInfoBandThreshold = findViewById(R.id.btn_info_band_threshold);
        if (btnInfoBandThreshold != null) {
            btnInfoBandThreshold.setOnClickListener(v -> showInfoBubble(v, "Línea blanca de umbral",
                    "Altura de la línea blanca en la barra seleccionada (0% a 200%).\n\nCuando la barra supera la línea blanca, el LED se activa. Los valores mayores a 100% amplían la escala hacia arriba para filtrar drops muy fuertes."));
        }

        View btnInfoBandPattern = findViewById(R.id.btn_info_band_pattern);
        if (btnInfoBandPattern != null) {
            btnInfoBandPattern.setOnClickListener(v -> showInfoBubble(v, "Asignación de LEDs a la frecuencia",
                    "Define qué zonas LED (Arriba, Abajo, Laterales, Diagonales o Todas) se encienden cuando suena esta banda de frecuencia."));
        }

        View btnInfoFilterOnset = findViewById(R.id.btn_info_filter_onset);
        if (btnInfoFilterOnset != null) {
            btnInfoFilterOnset.setOnClickListener(v -> showInfoBubble(v, "Detector de ataques",
                    "Selector principal entre golpes y voz.\n\nON — modo de golpes: el LED destella una vez al cruzar la línea blanca hacia arriba, evitando efecto estrobo en sonidos constantes.\n\nOFF — modo de nivel: el LED permanece encendido mientras la barra supere la línea blanca. Ideal para voces, melodías y graves suaves."));
        }

        View btnInfoFilterLoudness = findViewById(R.id.btn_info_filter_loudness);
        if (btnInfoFilterLoudness != null) {
            btnInfoFilterLoudness.setOnClickListener(v -> showInfoBubble(v, "Puerta de volumen RMS",
                    "Supresor para pasajes silenciosos.\n\nBloquea los destellos en pausas, susurros y transiciones suaves mientras el volumen general esté bajo el porcentaje elegido."));
        }

        View btnInfoFilterFInterp = findViewById(R.id.btn_info_filter_finterp);
        if (btnInfoFilterFInterp != null) {
            btnInfoFilterFInterp.setOnClickListener(v -> showInfoBubble(v, "Suavizado FInterp",
                    "Caída analógica suave.\n\nHace más gradual el descenso de las barras y suaviza el apagado del espejo en pantalla."));
        }

        View btnInfoFilterVariation = findViewById(R.id.btn_info_filter_variation);
        if (btnInfoFilterVariation != null) {
            btnInfoFilterVariation.setOnClickListener(v -> showInfoBubble(v, "Variación orgánica",
                    "Ligera variación aleatoria del umbral en cada fotograma.\n\nAporta dinamismo en ritmos repetitivos para que cada destello se sienta más natural."));
        }

        View btnInfoFilterLimiter = findViewById(R.id.btn_info_filter_limiter);
        if (btnInfoFilterLimiter != null) {
            btnInfoFilterLimiter.setOnClickListener(v -> showInfoBubble(v, "Limitador de picos",
                    "Anti-estrobo espacial para realme GT 3 / GT 5.\n\nSi más de dos bandas se activan a la vez, conserva las dos más intensas para evitar destellos continuos. Los golpes directos «Todos» no se recortan."));
        }

        syncColorTargetUI();
        updateStudioSpectrumUI();
        updateBandGainControls();
        updateStudioPatternsUI();
        updatePresetDropdownUI();
    }

    private void setStudioAnalysisMode(int mode) {
        if (mAudioAnalyzer == null) return;
        mAudioAnalyzer.setStudioAnalysisMode(mode);
        if (mode == AudioAnalyzer.STUDIO_MODE_FAST) {
            mAudioAnalyzer.setSpectrumMode(AudioAnalyzer.SPECTRUM_MODE_NARROW);
            if (studioSpectrumVisualizer != null) {
                studioSpectrumVisualizer.setSpectrumMode(AudioAnalyzer.SPECTRUM_MODE_NARROW);
            }
            mSelectedBandIsWide = false;
            mSelectedBandIndex = Math.max(0, Math.min(AudioAnalyzer.NARROW_BANDS_COUNT - 1, mSelectedBandIndex));
        } else {
            boolean isWide = (mAudioAnalyzer.getSpectrumMode() == AudioAnalyzer.SPECTRUM_MODE_WIDE);
            mSelectedBandIsWide = isWide;
            mSelectedBandIndex = Math.max(0, Math.min((isWide ? AudioAnalyzer.WIDE_BANDS_COUNT : AudioAnalyzer.NARROW_BANDS_COUNT) - 1, mSelectedBandIndex));
        }
        mAudioAnalyzer.saveSettings(this);
        updateStudioSpectrumUI();
        updateBandGainControls();
        updateBandPatternButtonsUI();
    }

    private void setStudioSpectrumMode(int mode) {
        if (mAudioAnalyzer == null) return;
        mAudioAnalyzer.setSpectrumMode(mode);
        mAudioAnalyzer.saveSettings(this);
        if (studioSpectrumVisualizer != null) {
            studioSpectrumVisualizer.setSpectrumMode(mode);
        }
        mSelectedBandIndex = 0;
        mSelectedBandIsWide = (mode == AudioAnalyzer.SPECTRUM_MODE_WIDE);
        updateStudioSpectrumUI();
        updateBandGainControls();
        updateBandPatternButtonsUI();
    }

    private void resetAllToDefaults() {
        if (mAudioAnalyzer != null) {
            mAudioAnalyzer.resetToDefaults(this);
        }
        PulseAudioService.resetAnalyzerDefaults(this);
        boolean isWide = (mAudioAnalyzer != null && mAudioAnalyzer.getSpectrumMode() == AudioAnalyzer.SPECTRUM_MODE_WIDE);
        int firstEnabled = 0;
        if (mAudioAnalyzer != null) {
            int count = isWide ? AudioAnalyzer.WIDE_BANDS_COUNT : AudioAnalyzer.NARROW_BANDS_COUNT;
            for (int i = 0; i < count; i++) {
                boolean en = isWide ? mAudioAnalyzer.isWideBandEnabled(i) : mAudioAnalyzer.isNarrowBandEnabled(i);
                if (en) {
                    firstEnabled = i;
                    break;
                }
            }
        }
        mSelectedBandIndex = firstEnabled;
        mSelectedBandIsWide = isWide;
        if (studioSpectrumVisualizer != null) {
            studioSpectrumVisualizer.setSelectedBand(firstEnabled);
        }
        updateStudioSpectrumUI();
        updateBandGainControls();
        updateBandPatternButtonsUI();
        renderQuickTriggersList();
        updateEngineControls();
        updateHoldTimesUI();
        updateAllPresetsUI();
    }

    private void updateStudioSpectrumUI() {
        if (mAudioAnalyzer == null) return;
        int studioMode = mAudioAnalyzer.getStudioAnalysisMode();
        boolean isNeo5 = DeviceModelManager.isGtNeo5(this);
        updatePill(btnModeFast, studioMode == AudioAnalyzer.STUDIO_MODE_FAST);
        updatePill(btnModeDeep, studioMode == AudioAnalyzer.STUDIO_MODE_DEEP);

        if (studioMode == AudioAnalyzer.STUDIO_MODE_FAST) {
            if (layoutDeepSpectrumSelector != null) layoutDeepSpectrumSelector.setVisibility(View.GONE);
            // Quick 4-zone spatial combos don't apply to single-zone GT 3 / GT Neo 5
            if (containerFastMode != null) containerFastMode.setVisibility(isNeo5 ? View.GONE : View.VISIBLE);
            // Always keep the Band Editor visible so users can disable bands, tune, and set band colors in Narrow mode too
            if (containerDeepMode != null) containerDeepMode.setVisibility(View.VISIBLE);
        } else {
            if (layoutDeepSpectrumSelector != null) layoutDeepSpectrumSelector.setVisibility(View.VISIBLE);
            if (containerFastMode != null) containerFastMode.setVisibility(View.GONE);
            if (containerDeepMode != null) containerDeepMode.setVisibility(View.VISIBLE);
        }

        int specMode = mAudioAnalyzer.getSpectrumMode();
        boolean effectiveIsWide = (studioMode == AudioAnalyzer.STUDIO_MODE_DEEP && specMode == AudioAnalyzer.SPECTRUM_MODE_WIDE);
        mSelectedBandIsWide = effectiveIsWide;
        int maxBand = (effectiveIsWide ? AudioAnalyzer.WIDE_BANDS_COUNT : AudioAnalyzer.NARROW_BANDS_COUNT) - 1;
        mSelectedBandIndex = Math.max(0, Math.min(maxBand, mSelectedBandIndex));
        updatePill(btnSpecNarrow, specMode == AudioAnalyzer.SPECTRUM_MODE_NARROW);
        updatePill(btnSpecWide, specMode == AudioAnalyzer.SPECTRUM_MODE_WIDE);

        float visGain = mAudioAnalyzer.getSpectrumVisualGain();
        if (studioSpectrumVisualizer != null) {
            studioSpectrumVisualizer.setSpectrumMode(specMode);
            studioSpectrumVisualizer.setSelectedBand(mSelectedBandIndex);
            studioSpectrumVisualizer.setVisualGain(visGain);
            int curColor = GlyphColorManager.getUnifiedColor(this);
            studioSpectrumVisualizer.setBarColor(curColor);
            studioSpectrumVisualizer.setShowThresholds(mAudioAnalyzer.isEnableBandThreshold());
            for (int i = 0; i < AudioAnalyzer.NARROW_BANDS_COUNT; i++) {
                studioSpectrumVisualizer.setBandEnabled(i, false, mAudioAnalyzer.isNarrowBandEnabled(i));
                studioSpectrumVisualizer.setBandThreshold(i, false, mAudioAnalyzer.getEffectiveThreshold(mAudioAnalyzer.getNarrowThreshold(i)));
                studioSpectrumVisualizer.setBandColor(i, false, mAudioAnalyzer.getNarrowBandColor(i));
            }
            for (int i = 0; i < AudioAnalyzer.WIDE_BANDS_COUNT; i++) {
                studioSpectrumVisualizer.setBandEnabled(i, true, mAudioAnalyzer.isWideBandEnabled(i));
                studioSpectrumVisualizer.setBandThreshold(i, true, mAudioAnalyzer.getEffectiveThreshold(mAudioAnalyzer.getWideThreshold(i)));
                studioSpectrumVisualizer.setBandColor(i, true, mAudioAnalyzer.getWideBandColor(i));
            }
        }
        if (engineSpectrumVisualizer != null) {
            engineSpectrumVisualizer.setSpectrumMode(specMode);
            engineSpectrumVisualizer.setVisualGain(visGain);
            engineSpectrumVisualizer.setShowThresholds(mAudioAnalyzer.isEnableBandThreshold());
            for (int i = 0; i < AudioAnalyzer.NARROW_BANDS_COUNT; i++) {
                engineSpectrumVisualizer.setBandEnabled(i, false, mAudioAnalyzer.isNarrowBandEnabled(i));
                engineSpectrumVisualizer.setBandThreshold(i, false, mAudioAnalyzer.getEffectiveThreshold(mAudioAnalyzer.getNarrowThreshold(i)));
                engineSpectrumVisualizer.setBandColor(i, false, mAudioAnalyzer.getNarrowBandColor(i));
            }
            for (int i = 0; i < AudioAnalyzer.WIDE_BANDS_COUNT; i++) {
                engineSpectrumVisualizer.setBandEnabled(i, true, mAudioAnalyzer.isWideBandEnabled(i));
                engineSpectrumVisualizer.setBandThreshold(i, true, mAudioAnalyzer.getEffectiveThreshold(mAudioAnalyzer.getWideThreshold(i)));
                engineSpectrumVisualizer.setBandColor(i, true, mAudioAnalyzer.getWideBandColor(i));
            }
        }
        if (seekSpectrumGain != null) {
            int prog = Math.round(((visGain - 0.5f) / 2.5f) * 50.0f);
            seekSpectrumGain.setProgress(Math.max(0, Math.min(50, prog)));
            if (tvSpectrumGainVal != null) {
                tvSpectrumGainVal.setText(String.format(java.util.Locale.US, "%.2fx", visGain));
            }
        }

        updateBandGainControls();
        updateStudioPatternsUI();

        // Diagram Refresh Interval UI
        if (seekDiagramInterval != null) {
            int currentMs = mAudioAnalyzer.getDiagramIntervalMs();
            seekDiagramInterval.setProgress(intervalMsToProgress(currentMs));
            if (tvDiagramIntervalVal != null) {
                tvDiagramIntervalVal.setText(formatIntervalLabel(currentMs));
            }
        }

        // Spectrum Gain UI
        if (seekSpectrumGain != null) {
            float gain = mAudioAnalyzer.getSpectrumVisualGain();
            int prog = Math.round(((gain - 0.5f) / 2.5f) * 50.0f);
            seekSpectrumGain.setProgress(Math.max(0, Math.min(50, prog)));
            if (tvSpectrumGainVal != null) {
                tvSpectrumGainVal.setText(String.format(java.util.Locale.US, "%.2fx", gain));
            }
            if (studioSpectrumVisualizer != null) studioSpectrumVisualizer.setVisualGain(gain);
            if (engineSpectrumVisualizer != null) engineSpectrumVisualizer.setVisualGain(gain);
        }

        // Filters UI
        if (switchFilterOnset != null) {
            switchFilterOnset.setChecked(mAudioAnalyzer.isEnableOnset());
        }
        if (switchFilterLoudness != null) {
            boolean enabled = mAudioAnalyzer.isEnableLoudnessGate();
            switchFilterLoudness.setChecked(enabled);
            if (containerLoudnessSlider != null) {
                containerLoudnessSlider.setVisibility(enabled ? View.VISIBLE : View.GONE);
            }
        }
        if (seekLoudnessGate != null) {
            int progress = Math.round(mAudioAnalyzer.getLoudnessGateThreshold() * 100.0f);
            seekLoudnessGate.setProgress(progress);
            if (tvLoudnessGateVal != null) {
                tvLoudnessGateVal.setText(progress + "%");
            }
        }

        // Filter 3: FInterp
        if (switchFilterFInterp != null) {
            boolean enabled = mAudioAnalyzer.isEnableFInterp();
            switchFilterFInterp.setChecked(enabled);
            if (containerFilterFInterp != null) {
                containerFilterFInterp.setVisibility(enabled ? View.VISIBLE : View.GONE);
            }
        }
        if (seekFilterFInterp != null) {
            float sp = mAudioAnalyzer.getFInterpSpeed();
            seekFilterFInterp.setProgress(Math.max(0, Math.min(45, Math.round(sp - 5.0f))));
            if (tvFilterFInterpVal != null) {
                tvFilterFInterpVal.setText(String.format(java.util.Locale.US, "%.1f", sp));
            }
        }

        // Filter 4: Random Variation
        if (switchFilterVariation != null) {
            boolean enabled = mAudioAnalyzer.isEnableRandomVariation();
            switchFilterVariation.setChecked(enabled);
            if (containerFilterVariation != null) {
                containerFilterVariation.setVisibility(enabled ? View.VISIBLE : View.GONE);
            }
        }
        if (seekFilterVariation != null) {
            float depth = mAudioAnalyzer.getRandomVariationDepth();
            seekFilterVariation.setProgress(Math.max(0, Math.min(35, Math.round((depth - 0.05f) * 100.0f))));
            if (tvFilterVariationVal != null) {
                tvFilterVariationVal.setText(Math.round(depth * 100.0f) + "%");
            }
        }

        // Filter 5: Peak Limiter
        if (switchFilterLimiter != null) {
            switchFilterLimiter.setChecked(mAudioAnalyzer.isEnableLimiter());
        }
    }

    private static final String[] NARROW_BAND_NAMES = {"Sub 20-80 Hz", "Kick 80-220 Hz", "Snare 220-2800 Hz", "Treble 2.8-16 kHz"};
    private static final String[] WIDE_BAND_NAMES = {"30 Hz", "60 Hz", "120 Hz", "250 Hz", "500 Hz", "1 kHz", "2 kHz", "3.5 kHz", "5 kHz", "8 kHz", "11 kHz", "15 kHz"};

    private static final String[] NARROW_BAND_SOUND_TITLES = {
        "Sub · Sub-graves 20–80 Hz",
        "Kick · Bombo y pegada 80–220 Hz",
        "Snare · Caja, voz y melodía 220–2800 Hz",
        "Treble · Hi-hats y agudos 2.8–16 kHz"
    };

    private static final String[] NARROW_BAND_SOUND_DESCS = {
        "Rango subgrave: sub-bajo, bajos 808, sub-drops de sintetizador y vibración.",
        "Golpe principal del bombo, bajo eléctrico y pulso grave compacto.",
        "Cuerpo y ataque de la caja, palmas, toms, voces, teclados y riffs de guitarra.",
        "Hi-hats, platillos crash y ride, percusión, chasquidos y aire."
    };

    private static final String[] WIDE_BAND_SOUND_TITLES = {
        "30 Hz · Sub-grave profundo",
        "60 Hz · Base del bombo",
        "120 Hz · Bajo y pegada",
        "250 Hz · Medios graves",
        "500 Hz · Caja (Snare)",
        "1 kHz · Voz y melodía principal",
        "2 kHz · Ataque y palmas",
        "3.5 kHz · Presencia y nitidez",
        "5 kHz · Percusión alta",
        "8 kHz · Hi-hats",
        "11 kHz · Platillos y brillo",
        "15 kHz · Aire y atmósfera"
    };

    private static final String[] WIDE_BAND_SOUND_DESCS = {
        "22-55 Hz. Sub-bajo, tono profundo de bajos 808 y drops de subwoofer.",
        "55-105 Hz. Base y cuerpo del bombo acústico y electrónico, notas bajas del bajo.",
        "105-200 Hz. Pegada del bombo, registro medio del bajo y bajo sintetizado.",
        "200-380 Hz. Medios graves: voz grave, cuerpo cálido de caja y guitarras rítmicas.",
        "380-700 Hz. Golpe y resonancia principal de la caja, toms y voz masculina.",
        "700-1300 Hz. Medios: tono principal vocal, acordes de teclado, guitarras y leads.",
        "1300-2400 Hz. Ataque de caja, palmas, aro y claridad de la voz.",
        "2400-4000 Hz. Presencia: chasquido del bombo, guitarras y ataque vocal brillante.",
        "4000-6200 Hz. Percusión aguda: shakers, pandereta y hi-hats cerrados.",
        "6200-9200 Hz. Hi-hats rápidos cerrados y abiertos en trap y drum & bass.",
        "9200-12800 Hz. Brillo metálico de platillos crash/ride y cuerdas acústicas.",
        "12800-16500 Hz. Aire, armónicos altos, respiración vocal y colas de reverberación."
    };

    private PopupWindow mCurrentInfoPopup = null;

    private void showInfoBubble(View anchor, String title, String description) {
        if (isFinishing() || isDestroyed()) return;
        if (mCurrentInfoPopup != null && mCurrentInfoPopup.isShowing()) {
            mCurrentInfoPopup.dismiss();
            mCurrentInfoPopup = null;
        }

        View popupView = getLayoutInflater().inflate(R.layout.dialog_info_bubble, null);
        TextView tvTitle = popupView.findViewById(R.id.tv_info_bubble_title);
        TextView tvDesc = popupView.findViewById(R.id.tv_info_bubble_desc);
        TextView btnCloseX = popupView.findViewById(R.id.btn_info_bubble_close_x);
        TextView btnOk = popupView.findViewById(R.id.btn_info_bubble_ok);

        boolean legacy = ThemeManager.isLegacyDesign(this);
        int bgColor = ThemeManager.getBackgroundColor(this);
        int accentColor = ThemeManager.getAccentColor(this);
        int cardBgColor = ThemeManager.getCardBackgroundColor(bgColor, legacy);
        int raisedBgColor = ThemeManager.getRaisedSurfaceColor(bgColor);

        if (legacy) {
            int cardStrokeColor = ThemeManager.getCardStrokeColor(cardBgColor, true);
            popupView.setBackground(ThemeManager.createCardDrawable(cardBgColor, cardStrokeColor, 20, this));
        } else {
            popupView.setBackground(ThemeManager.createCardDrawable(cardBgColor, ThemeManager.HAIRLINE_STRONG, 16, this));
        }

        if (tvTitle != null) {
            tvTitle.setText(title);
            tvTitle.setTextColor(legacy ? accentColor : getColor(R.color.text_white));
        }
        if (tvDesc != null) tvDesc.setText(description);

        int maxWidth = (int) (getResources().getDisplayMetrics().widthPixels * 0.88f);
        int cardWidth = Math.min(maxWidth, (int) ((legacy ? 380 : 360) * getResources().getDisplayMetrics().density));
        PopupWindow popup = new PopupWindow(popupView, cardWidth, ViewGroup.LayoutParams.WRAP_CONTENT, true);
        popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        popup.setOutsideTouchable(true);
        popup.setElevation(legacy ? 20.0f : 0.0f);

        View.OnClickListener dismissListener = v -> popup.dismiss();
        if (btnCloseX != null) btnCloseX.setOnClickListener(dismissListener);
        if (btnOk != null) {
            if (legacy) {
                btnOk.setBackground(ThemeManager.createPillDrawable(accentColor, 999, this));
                btnOk.setTextColor(ThemeManager.getContrastTextColor(accentColor));
            } else {
                btnOk.setBackground(ThemeManager.createCardDrawable(raisedBgColor, ThemeManager.HAIRLINE_SUBTLE, 8, this));
                btnOk.setTextColor(getColor(R.color.text_white));
            }
            applyButtonFeedback(btnOk);
            btnOk.setOnClickListener(dismissListener);
        }

        mCurrentInfoPopup = popup;
        View rootView = findViewById(android.R.id.content);
        if (rootView != null) {
            popup.showAtLocation(rootView, Gravity.CENTER, 0, 0);
        }
    }

    private void showSelectedBandSoundInfo(View anchor) {
        String title;
        String desc;
        if (mSelectedBandIsWide) {
            int idx = Math.max(0, Math.min(WIDE_BAND_SOUND_TITLES.length - 1, mSelectedBandIndex));
            title = WIDE_BAND_SOUND_TITLES[idx];
            desc = WIDE_BAND_SOUND_DESCS[idx];
        } else {
            int idx = Math.max(0, Math.min(NARROW_BAND_SOUND_TITLES.length - 1, mSelectedBandIndex));
            title = NARROW_BAND_SOUND_TITLES[idx];
            desc = NARROW_BAND_SOUND_DESCS[idx];
        }
        showInfoBubble(anchor, title, desc);
    }

    private void updateBandGainControls() {
        if (mAudioAnalyzer == null) return;
        String name;
        float gain;
        float thresh;
        if (mSelectedBandIsWide) {
            int idx = Math.max(0, Math.min(WIDE_BAND_NAMES.length - 1, mSelectedBandIndex));
            name = WIDE_BAND_NAMES[idx];
            gain = mAudioAnalyzer.getWideGain(idx);
            thresh = mAudioAnalyzer.getWideThreshold(idx);
        } else {
            int idx = Math.max(0, Math.min(NARROW_BAND_NAMES.length - 1, mSelectedBandIndex));
            name = NARROW_BAND_NAMES[idx];
            gain = mAudioAnalyzer.getNarrowGain(idx);
            thresh = mAudioAnalyzer.getNarrowThreshold(idx);
        }

        if (tvSelectedBandTitle != null) {
            tvSelectedBandTitle.setText("Banda " + name);
        }
        if (tvSelectedBandGainVal != null) {
            tvSelectedBandGainVal.setText(String.format(java.util.Locale.US, "%.2fx", gain));
        }
        if (seekBandGain != null) {
            int progress = Math.round(((gain - 0.20f) / 2.80f) * 280.0f);
            seekBandGain.setProgress(Math.max(0, Math.min(280, progress)));
        }

        boolean threshEnabled = mAudioAnalyzer.isEnableBandThreshold();
        if (tvSelectedBandThreshVal != null) {
            if (threshEnabled) {
                tvSelectedBandThreshVal.setText(Math.round(thresh * 100.0f) + "%");
                tvSelectedBandThreshVal.setTextColor(ThemeManager.isLegacyDesign(this)
                        ? ThemeManager.getAccentColor(this)
                        : getColor(R.color.text_white));
            } else {
                tvSelectedBandThreshVal.setText("Apagado · " + Math.round(thresh * 100.0f) + "%");
                tvSelectedBandThreshVal.setTextColor(getColor(R.color.text_muted));
            }
        }
        if (seekBandThresh != null) {
            seekBandThresh.setProgress(Math.round(thresh * 100.0f));
            seekBandThresh.setEnabled(threshEnabled);
            seekBandThresh.setAlpha(threshEnabled ? 1.0f : 0.4f);
        }

        if (switchBandEnabled != null) {
            boolean enabled = mSelectedBandIsWide ? mAudioAnalyzer.isWideBandEnabled(mSelectedBandIndex) : mAudioAnalyzer.isNarrowBandEnabled(mSelectedBandIndex);
            switchBandEnabled.setOnCheckedChangeListener(null);
            switchBandEnabled.setChecked(enabled);
            switchBandEnabled.setOnCheckedChangeListener((view, isChecked) -> {
                if (mSelectedBandIsWide) {
                    mAudioAnalyzer.setWideBandEnabled(mSelectedBandIndex, isChecked, MainActivity.this);
                    if (studioSpectrumVisualizer != null) {
                        studioSpectrumVisualizer.setBandEnabled(mSelectedBandIndex, true, isChecked);
                    }
                    if (engineSpectrumVisualizer != null) {
                        engineSpectrumVisualizer.setBandEnabled(mSelectedBandIndex, true, isChecked);
                    }
                } else {
                    mAudioAnalyzer.setNarrowBandEnabled(mSelectedBandIndex, isChecked, MainActivity.this);
                    if (studioSpectrumVisualizer != null) {
                        studioSpectrumVisualizer.setBandEnabled(mSelectedBandIndex, false, isChecked);
                    }
                    if (engineSpectrumVisualizer != null) {
                        engineSpectrumVisualizer.setBandEnabled(mSelectedBandIndex, false, isChecked);
                    }
                }
                PulseAudioService.syncLiveParams(mAudioAnalyzer);
                PulseAudioService.reloadSettings(MainActivity.this);
            });
        }

        int bandColor = mSelectedBandIsWide
                ? mAudioAnalyzer.getWideBandColor(mSelectedBandIndex)
                : mAudioAnalyzer.getNarrowBandColor(mSelectedBandIndex);
        if (bandColorPicker != null) {
            bandColorPicker.setColorOrNone(bandColor);
        }
        if (tvBandColorValue != null) {
            tvBandColorValue.setText(bandColor == 0 ? "Global" : ColorSliderView.getColorName(bandColor));
        }
        if (btnBandColorGlobal != null) {
            updatePill(btnBandColorGlobal, bandColor == 0);
        }
        updateBandPatternButtonsUI();
    }

    private static final int[] COL_PATTERN_VALUES = {
        AudioAnalyzer.PATTERN_OFF,
        AudioAnalyzer.PATTERN_TOP,
        AudioAnalyzer.PATTERN_BOTTOM,
        AudioAnalyzer.PATTERN_LEFT,
        AudioAnalyzer.PATTERN_RIGHT,
        AudioAnalyzer.PATTERN_TOP_BOTTOM,
        AudioAnalyzer.PATTERN_LEFT_RIGHT,
        AudioAnalyzer.PATTERN_TOP_LEFT,
        AudioAnalyzer.PATTERN_TOP_RIGHT,
        AudioAnalyzer.PATTERN_BOTTOM_LEFT,
        AudioAnalyzer.PATTERN_BOTTOM_RIGHT,
        AudioAnalyzer.PATTERN_TOP_OR_BOTTOM,
        AudioAnalyzer.PATTERN_LEFT_OR_RIGHT,
        AudioAnalyzer.PATTERN_TOP_OR_LEFT,
        AudioAnalyzer.PATTERN_TOP_OR_RIGHT,
        AudioAnalyzer.PATTERN_BOTTOM_OR_LEFT,
        AudioAnalyzer.PATTERN_BOTTOM_OR_RIGHT,
        AudioAnalyzer.PATTERN_RANDOM_SINGLE,
        AudioAnalyzer.PATTERN_RANDOM_PATTERN,
        AudioAnalyzer.PATTERN_ALL
    };

    private void selectBandPattern(int patternIndex) {
        if (mAudioAnalyzer == null) return;
        if (mSelectedBandIsWide) {
            mAudioAnalyzer.setWidePattern(mSelectedBandIndex, patternIndex);
        } else {
            mAudioAnalyzer.setNarrowPattern(mSelectedBandIndex, patternIndex);
        }
        mAudioAnalyzer.saveSettings(this);
        PulseAudioService.reloadSettings(this);
        updateBandPatternButtonsUI();

        int mask = AudioAnalyzer.getPatternLedMask(patternIndex);
        if (patternIndex == AudioAnalyzer.PATTERN_RANDOM_SINGLE) {
            int[] all4 = { RealmeGlyphDriver.LED_A, RealmeGlyphDriver.LED_B, RealmeGlyphDriver.LED_C, RealmeGlyphDriver.LED_D };
            mask = all4[new java.util.Random().nextInt(4)];
        } else if (patternIndex == AudioAnalyzer.PATTERN_RANDOM_PATTERN) {
            int[] previewPool = {
                RealmeGlyphDriver.LED_A, RealmeGlyphDriver.LED_B, RealmeGlyphDriver.LED_C, RealmeGlyphDriver.LED_D,
                RealmeGlyphDriver.LED_A | RealmeGlyphDriver.LED_C, RealmeGlyphDriver.LED_D | RealmeGlyphDriver.LED_B,
                RealmeGlyphDriver.LED_A | RealmeGlyphDriver.LED_D, RealmeGlyphDriver.LED_A | RealmeGlyphDriver.LED_B,
                RealmeGlyphDriver.LED_ALL
            };
            mask = previewPool[new java.util.Random().nextInt(previewPool.length)];
        }
        int curColor = GlyphColorManager.getUnifiedColor(this);
        if (DeviceModelManager.isGtNeo5(this)) {
            if (patternIndex == AudioAnalyzer.PATTERN_COLOR_CYCLE || patternIndex == AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE) {
                curColor = GlyphColorManager.getRandomNeo5Color();
                mask = RealmeGlyphDriver.LED_ALL;
            } else {
                mask = (patternIndex != AudioAnalyzer.PATTERN_OFF) ? RealmeGlyphDriver.LED_ALL : 0;
            }
        }
        if (glyphVectorView != null) {
            glyphVectorView.setSegmentIntensity(mask, 1.0f, curColor);
            final int finalMask = mask;
            mainHandler.postDelayed(() -> {
                if (glyphVectorView != null) {
                    glyphVectorView.fadeSegmentToResting(finalMask != 0 ? finalMask : RealmeGlyphDriver.LED_ALL, 180);
                }
            }, 300);
        }
        if (mask != 0) {
            RealmeGlyphDriver.flashSegment(mask, curColor, 300);
        }
    }

    private void updateBandPatternButtonsUI() {
        if (mAudioAnalyzer == null) return;
        int activePattern;
        if (mSelectedBandIsWide) {
            activePattern = mAudioAnalyzer.getWidePattern(mSelectedBandIndex);
        } else {
            activePattern = mAudioAnalyzer.getNarrowPattern(mSelectedBandIndex);
        }

        for (int i = 0; i < mColPatternButtons.length; i++) {
            if (mColPatternButtons[i] != null) {
                int pVal = COL_PATTERN_VALUES[i];
                updatePill(mColPatternButtons[i], pVal == activePattern);
            }
        }

        boolean isColorCycle = (activePattern == AudioAnalyzer.PATTERN_COLOR_CYCLE);
        boolean isFlashColor = (activePattern == AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE);
        boolean isActivated = (activePattern == AudioAnalyzer.PATTERN_ALL || (activePattern != AudioAnalyzer.PATTERN_OFF && !isColorCycle && !isFlashColor));
        boolean isDeactivated = (activePattern == AudioAnalyzer.PATTERN_OFF);

        if (btnNeo5Activate != null) {
            updatePill(btnNeo5Activate, isActivated);
        }
        if (btnNeo5Color != null) {
            updatePill(btnNeo5Color, isColorCycle);
        }
        if (btnNeo5FlashColor != null) {
            updatePill(btnNeo5FlashColor, isFlashColor);
        }
        if (btnNeo5Deactivate != null) {
            updatePill(btnNeo5Deactivate, isDeactivated);
        }
        if (switchBandOrRandom != null) {
            boolean isOrRand = mSelectedBandIsWide
                    ? mAudioAnalyzer.isWideOrRandom(mSelectedBandIndex)
                    : mAudioAnalyzer.isNarrowOrRandom(mSelectedBandIndex);
            switchBandOrRandom.setOnCheckedChangeListener(null);
            switchBandOrRandom.setChecked(isOrRand);
            switchBandOrRandom.setOnCheckedChangeListener((view, isChecked) -> {
                if (mSelectedBandIsWide) {
                    mAudioAnalyzer.setWideOrRandom(mSelectedBandIndex, isChecked);
                } else {
                    mAudioAnalyzer.setNarrowOrRandom(mSelectedBandIndex, isChecked);
                }
                mAudioAnalyzer.saveSettings(MainActivity.this);
                PulseAudioService.reloadSettings(MainActivity.this);
            });
        }

        if (switchBandColorCycle != null) {
            boolean isCycle = mSelectedBandIsWide
                    ? mAudioAnalyzer.isWideColorCycle(mSelectedBandIndex)
                    : mAudioAnalyzer.isNarrowColorCycle(mSelectedBandIndex);
            switchBandColorCycle.setOnCheckedChangeListener(null);
            switchBandColorCycle.setChecked(isCycle);
            switchBandColorCycle.setOnCheckedChangeListener((view, isChecked) -> {
                if (mSelectedBandIsWide) {
                    mAudioAnalyzer.setWideColorCycle(mSelectedBandIndex, isChecked, MainActivity.this);
                } else {
                    mAudioAnalyzer.setNarrowColorCycle(mSelectedBandIndex, isChecked, MainActivity.this);
                }
                PulseAudioService.reloadSettings(MainActivity.this);
                if (isChecked) {
                    int randColor = GlyphColorManager.getNextRainbowColor();
                    RealmeGlyphDriver.flashSegment(RealmeGlyphDriver.LED_ALL, randColor, 300);
                    if (glyphVectorView != null) {
                        glyphVectorView.setSegmentIntensity(RealmeGlyphDriver.LED_ALL, 1.0f, randColor);
                        mainHandler.postDelayed(() -> {
                            if (glyphVectorView != null) glyphVectorView.fadeSegmentToResting(RealmeGlyphDriver.LED_ALL, 180);
                        }, 300);
                    }
                }
            });
        }
    }

    private static final String[] QUICK_PRESET_NAMES = {
        "1. División clásica · Sub: abajo, Kick: arriba, Caja: lados, Agudos: anillo",
        "2. Rotación circular · Abajo → Izq. → Arriba → Der.",
        "3. Graves centrales · Sub: todos, Kick: arr./ab., Caja: lados",
        "4. Solo bombo y bajos · Sub y Kick: todos, medios/agudos: apagado",
        "5. Estéreo lateral · Sub: lados, Kick: arr./ab., Caja: izq., Agudos: der.",
        "6. Pulso vertical · Sub: abajo, Kick: arriba, Caja: arr./ab., Agudos: todos",
        "7. Cruz diagonal · Ab.-Izq., Arr.-Der., Ab.-Der., Arr.-Izq.",
        "8. Energía club · Sub: abajo, Kick: lados, Caja: arr./ab., Agudos: todos",
        "9. Aura completa · Todos los LEDs sincronizados con cada pulso",
        "10. Minimal grave · Solo el LED inferior en sub y bombo fuertes",
        "11. Voz y agudos · Kick: abajo, Caja: arriba, Agudos: arriba y lados",
        "12. Onda horaria · Abajo → Der. → Arriba → Izq."
    };

    private void selectQuickTriggerPreset(int presetIndex) {
        if (mAudioAnalyzer == null) return;
        mAudioAnalyzer.applyQuickTriggerPreset(presetIndex);
        mAudioAnalyzer.saveSettings(this);
        renderQuickTriggersList();

        int curColor = GlyphColorManager.getUnifiedColor(this);
        if (glyphVectorView != null) {
            glyphVectorView.setSegmentIntensity(RealmeGlyphDriver.LED_ALL, 1.0f, curColor);
            mainHandler.postDelayed(() -> {
                if (glyphVectorView != null) {
                    glyphVectorView.fadeSegmentToResting(RealmeGlyphDriver.LED_ALL, 180);
                }
            }, 300);
        }
        RealmeGlyphDriver.flashSegment(RealmeGlyphDriver.LED_ALL, curColor, 300);
    }

    private void renderQuickTriggersList() {
        if (layoutQuickTriggersList == null || mAudioAnalyzer == null) return;
        int activeQuick = mAudioAnalyzer.getQuickTriggerPreset();
        float dp = getResources().getDisplayMetrics().density;

        if (layoutQuickTriggersList.getChildCount() != QUICK_PRESET_NAMES.length) {
            layoutQuickTriggersList.removeAllViews();
            android.graphics.Typeface tfMedium = android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL);
            for (int i = 0; i < QUICK_PRESET_NAMES.length; i++) {
                final int pIndex = i;
                TextView item = new TextView(this);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        (int) (40 * dp)
                );
                lp.setMargins(0, 0, 0, (int) (8 * dp));
                item.setLayoutParams(lp);
                item.setGravity(android.view.Gravity.CENTER_VERTICAL);
                item.setPadding((int) (12 * dp), 0, (int) (12 * dp), 0);
                item.setText(QUICK_PRESET_NAMES[i]);
                item.setTextSize(12);
                item.setTypeface(tfMedium);
                item.setMaxLines(1);
                item.setEllipsize(android.text.TextUtils.TruncateAt.END);
                item.setClickable(true);
                item.setFocusable(true);
                applyButtonFeedback(item);

                item.setOnClickListener(v -> selectQuickTriggerPreset(pIndex));
                layoutQuickTriggersList.addView(item);
            }
        }

        for (int i = 0; i < layoutQuickTriggersList.getChildCount(); i++) {
            View v = layoutQuickTriggersList.getChildAt(i);
            if (v instanceof TextView) {
                TextView item = (TextView) v;
                boolean isActive = (i == activeQuick);
                updatePill(item, isActive);
            }
        }
    }

    private void updateStudioPatternsUI() {
        renderQuickTriggersList();
        updateBandPatternButtonsUI();
    }

    private void toggleCustomColorPicker() {
        if (layoutCustomColorPicker == null) return;
        mIsCustomColorExpanded = !mIsCustomColorExpanded;
        float offsetPx = 8f * getResources().getDisplayMetrics().density;

        if (mIsCustomColorExpanded) {
            layoutCustomColorPicker.setVisibility(View.VISIBLE);
            layoutCustomColorPicker.setAlpha(0f);
            layoutCustomColorPicker.setTranslationY(-offsetPx);
            layoutCustomColorPicker.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(180)
                    .setInterpolator(ThemeManager.EASE_OUT)
                    .start();
            if (btnToggleCustomColor != null) {
                btnToggleCustomColor.setText("Ocultar color personalizado");
            }
            int curColor = GlyphColorManager.getUnifiedColor(this);
            if (customColorWheel != null) {
                customColorWheel.setColor(curColor);
            }
        } else {
            layoutCustomColorPicker.animate()
                    .alpha(0f)
                    .translationY(-offsetPx)
                    .setDuration(160)
                    .setInterpolator(ThemeManager.EASE_OUT)
                    .withEndAction(() -> {
                        if (layoutCustomColorPicker != null) {
                            layoutCustomColorPicker.setVisibility(View.GONE);
                        }
                    })
                    .start();
            if (btnToggleCustomColor != null) {
                btnToggleCustomColor.setText("Color personalizado");
            }
        }
    }

    private void updateRainbowControlsUI(boolean isRainbow, boolean animate) {
        float targetAlpha = isRainbow ? 0.35f : 1.0f;
        boolean enabled = !isRainbow;

        View[] views = new View[]{colorSliderPicker, customColorWheel};
        for (View v : views) {
            if (v == null) continue;
            v.setEnabled(enabled);
            v.setClickable(enabled);
            v.setFocusable(enabled);
            if (animate) {
                v.animate().alpha(targetAlpha).setDuration(180).setInterpolator(ThemeManager.EASE_OUT).start();
            } else {
                v.setAlpha(targetAlpha);
            }
        }
    }

    private void setupBluetoothDelayControls() {
        if (switchBluetoothDelay != null) {
            switchBluetoothDelay.setOnCheckedChangeListener((view, isChecked) -> {
                if (mAudioAnalyzer != null) {
                    mAudioAnalyzer.setBluetoothDelayEnabled(isChecked);
                    mAudioAnalyzer.saveSettings(MainActivity.this);
                }
                int curDelay = (mAudioAnalyzer != null) ? mAudioAnalyzer.getBluetoothDelayMs() : 150;
                updateBluetoothDelayUI(isChecked, curDelay, true);
                if (!isChecked) {
                    PulseAudioService.clearDelayQueue();
                }
            });
        }

        if (seekBluetoothDelay != null) {
            seekBluetoothDelay.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (fromUser && mAudioAnalyzer != null) {
                        int ms = progress * 10;
                        mAudioAnalyzer.setBluetoothDelayMs(ms);
                        mAudioAnalyzer.saveSettings(MainActivity.this);
                        if (tvBluetoothDelayValue != null) {
                            tvBluetoothDelayValue.setText(ms + " ms");
                        }
                    }
                }

                @Override public void onStartTrackingTouch(SeekBar seekBar) {}
                @Override public void onStopTrackingTouch(SeekBar seekBar) {}
            });
        }

        syncBluetoothDelayUI();
    }

    private void syncBluetoothDelayUI() {
        if (mAudioAnalyzer == null) return;
        mAudioAnalyzer.loadSettings(this);
        boolean isEnabled = mAudioAnalyzer.isBluetoothDelayEnabled();
        int delayMs = mAudioAnalyzer.getBluetoothDelayMs();
        if (switchBluetoothDelay != null) {
            switchBluetoothDelay.setChecked(isEnabled);
        }
        if (seekBluetoothDelay != null) {
            seekBluetoothDelay.setProgress(Math.max(0, Math.min(60, delayMs / 10)));
        }
        updateBluetoothDelayUI(isEnabled, delayMs, false);
    }

    private void updateBluetoothDelayUI(boolean enabled, int delayMs, boolean animate) {
        float targetAlpha = enabled ? 1.0f : 0.35f;
        if (layoutBluetoothDelayControls != null) {
            if (animate) {
                layoutBluetoothDelayControls.animate()
                        .alpha(targetAlpha)
                        .setDuration(180)
                        .setInterpolator(ThemeManager.EASE_OUT)
                        .start();
            } else {
                layoutBluetoothDelayControls.setAlpha(targetAlpha);
            }
        }
        if (seekBluetoothDelay != null) {
            seekBluetoothDelay.setEnabled(enabled);
            seekBluetoothDelay.setClickable(enabled);
            seekBluetoothDelay.setFocusable(enabled);
        }
        if (tvBluetoothDelayValue != null) {
            tvBluetoothDelayValue.setText(delayMs + " ms");
        }
    }

    private void saveTargetColor(int color) {
        PulseLightManager.setMusicColor(this, color);
        PulseLightManager.setMusicFlickerColor(this, color);
        PulseLightManager.setAlwaysOnColor(this, color);
        GlyphColorManager.setUnifiedColor(this, color);
        PulseLightingCoordinator.onColorChanged(this, color);
    }

    private long mLastHardwareFlashTime = 0;

    private void applyTargetColor(int color) {
        applyTargetColor(color, true);
    }

    private void applyTargetColor(int color, boolean updateWheel) {
        if (GlyphColorManager.isRainbowMode(this)) {
            return;
        }
        if (colorSliderPicker != null) {
            colorSliderPicker.setColor(color);
        }
        if (updateWheel && customColorWheel != null) {
            customColorWheel.setColor(color);
        }
        if (glyphVectorView != null) {
            glyphVectorView.setPreviewColor(color);
        }
        if (studioSpectrumVisualizer != null) {
            studioSpectrumVisualizer.setBarColor(color);
        }
        long now = System.currentTimeMillis();
        if (now - mLastHardwareFlashTime > 45) {
            mLastHardwareFlashTime = now;
            RealmeGlyphDriver.flashSegment(RealmeGlyphDriver.LED_ALL, color, 600);
        }
        saveTargetColor(color);
    }

    private void syncColorTargetUI() {
        int color = GlyphColorManager.getUnifiedColor(this);
        if (colorSliderPicker != null) {
            colorSliderPicker.setColor(color);
        }
        if (customColorWheel != null) {
            customColorWheel.setColor(color);
        }
        if (glyphVectorView != null) {
            glyphVectorView.updateColorsFromManager();
        }
        if (studioSpectrumVisualizer != null) {
            studioSpectrumVisualizer.setBarColor(color);
        }
    }

    private void updatePill(TextView tv, boolean active) {
        if (tv == null) return;
        boolean legacy = ThemeManager.isLegacyDesign(this);
        int bgColor = ThemeManager.getBackgroundColor(this);
        if (active) {
            int accent = ThemeManager.getAccentColor(this);
            if (legacy) {
                tv.setBackground(ThemeManager.createPillDrawable(accent, 999, this));
                tv.setTextColor(ThemeManager.getContrastTextColor(accent));
            } else {
                tv.setBackground(ThemeManager.createActiveControlDrawable(bgColor, accent, 8, this));
                tv.setTextColor(getColor(R.color.text_white));
            }
        } else {
            if (legacy) {
                tv.setBackground(ThemeManager.createPillDrawable(0xFF1C202A, 999, this));
            } else {
                tv.setBackground(ThemeManager.createInactiveControlDrawable(bgColor, 8, this));
            }
            tv.setTextColor(getColor(R.color.text_secondary));
        }
    }

    private void updateSliderStyleButtons() {
        boolean legacySliders = ThemeManager.isLegacySliders(this);
        updatePill(btnSliderStyleNew, !legacySliders);
        updatePill(btnSliderStyleOld, legacySliders);
    }

    private void setupAudioEngineSwitch() {
        switchAudioEngine = findViewById(R.id.switch_audio_engine);
        if (switchAudioEngine != null) {
            switchAudioEngine.setOnCheckedChangeListener((view, isChecked) -> {
                if (mIsUpdatingEngineUI) return;

                if (isChecked) {
                    PulseLightingCoordinator.stopAll(this);
                    if (PulseAudioService.hasProjectionData()) {
                        PulseLightingCoordinator.activateAudio(this);
                        if (tvEngineStatusDesc != null) {
                            tvEngineStatusDesc.setText("Motor de audio activo · sonido del sistema");
                            tvEngineStatusDesc.setTextColor(ThemeManager.isLegacyDesign(this)
                                    ? ThemeManager.getAccentColor(this)
                                    : getColor(R.color.text_white));
                        }
                    } else {
                        requestSystemAudioCapture();
                    }
                } else {
                    PulseLightingCoordinator.deactivateAudio(this);
                    if (tvEngineStatusDesc != null) {
                        tvEngineStatusDesc.setText("Motor de audio desactivado");
                        tvEngineStatusDesc.setTextColor(getColor(R.color.text_muted));
                    }
                    if (engineSpectrumVisualizer != null && mAudioAnalyzer != null) {
                        engineSpectrumVisualizer.updateData(mAudioAnalyzer.getEmptyResult());
                    }
                    if (studioSpectrumVisualizer != null && mAudioAnalyzer != null) {
                        studioSpectrumVisualizer.updateData(mAudioAnalyzer.getEmptyResult());
                    }
                    RealmeGlyphDriver.turnOffImmediate();
                }
            });
        }
    }

    // =========================================================================
    // PAGE 3: AUDIO ENGINE (Local Music Tracking & Beat Detection)
    // =========================================================================
    private void setupEnginePage() {
        engineSpectrumVisualizer = findViewById(R.id.engine_spectrum_visualizer);
        if (engineSpectrumVisualizer != null && mAudioAnalyzer != null) {
            engineSpectrumVisualizer.setSpectrumMode(mAudioAnalyzer.getSpectrumMode());
            engineSpectrumVisualizer.setBarColor(GlyphColorManager.getUnifiedColor(this));
        }

        paletteBgColor = findViewById(R.id.palette_bg_color);
        paletteAccentColor = findViewById(R.id.palette_accent_color);
        setupThemeControls();
        setupDeviceModelControls();
        setupScreenMirrorControls();
        setupQuickSettingsTileControls();

        tvSensitivityValue = findViewById(R.id.tv_sensitivity_value);
        seekSensitivity = findViewById(R.id.seek_sensitivity);
        tvDecayValue = findViewById(R.id.tv_decay_value);
        seekDecay = findViewById(R.id.seek_decay);


        // Sliders
        if (seekSensitivity != null) {
            seekSensitivity.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (fromUser && mAudioAnalyzer != null) {
                        float s = 0.80f + (progress / 100.0f) * 1.40f;
                        mAudioAnalyzer.setSensitivity(s);
                        PulseAudioService.syncLiveParams(mAudioAnalyzer);
                        if (tvSensitivityValue != null) {
                            tvSensitivityValue.setText(String.format(java.util.Locale.US, "%.2fx", s));
                        }
                        for (int i = 0; i < AudioAnalyzer.NARROW_BANDS_COUNT; i++) {
                            float eff = mAudioAnalyzer.getEffectiveThreshold(mAudioAnalyzer.getNarrowThreshold(i));
                            if (studioSpectrumVisualizer != null) studioSpectrumVisualizer.setBandThreshold(i, false, eff);
                            if (engineSpectrumVisualizer != null) engineSpectrumVisualizer.setBandThreshold(i, false, eff);
                        }
                        for (int i = 0; i < AudioAnalyzer.WIDE_BANDS_COUNT; i++) {
                            float eff = mAudioAnalyzer.getEffectiveThreshold(mAudioAnalyzer.getWideThreshold(i));
                            if (studioSpectrumVisualizer != null) studioSpectrumVisualizer.setBandThreshold(i, true, eff);
                            if (engineSpectrumVisualizer != null) engineSpectrumVisualizer.setBandThreshold(i, true, eff);
                        }
                    }
                }
                @Override public void onStartTrackingTouch(SeekBar seekBar) {}
                @Override public void onStopTrackingTouch(SeekBar seekBar) {
                    if (mAudioAnalyzer != null) {
                        mAudioAnalyzer.saveSettings(MainActivity.this);
                    }
                }
            });
        }

        if (seekDecay != null) {
            seekDecay.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (fromUser && mAudioAnalyzer != null) {
                        int decay = 40 + progress;
                        mAudioAnalyzer.setDecayMs(decay);
                        PulseAudioService.syncLiveParams(mAudioAnalyzer);
                        if (tvDecayValue != null) {
                            tvDecayValue.setText(decay + " ms");
                        }
                    }
                }
                @Override public void onStartTrackingTouch(SeekBar seekBar) {}
                @Override public void onStopTrackingTouch(SeekBar seekBar) {
                    if (mAudioAnalyzer != null) {
                        mAudioAnalyzer.saveSettings(MainActivity.this);
                    }
                }
            });
        }


        // Threshold gate switch
        switchEngineBandThreshold = findViewById(R.id.switch_engine_band_threshold);
        if (switchEngineBandThreshold != null) {
            switchEngineBandThreshold.setChecked(mAudioAnalyzer.isEnableBandThreshold());
            switchEngineBandThreshold.setOnCheckedChangeListener((view, isChecked) -> {
                mAudioAnalyzer.setEnableBandThreshold(isChecked);
                mAudioAnalyzer.saveSettings(MainActivity.this);
                if (studioSpectrumVisualizer != null) {
                    studioSpectrumVisualizer.setShowThresholds(isChecked);
                }
                if (engineSpectrumVisualizer != null) {
                    engineSpectrumVisualizer.setShowThresholds(isChecked);
                }
                updateBandGainControls();
            });
        }

        View btnInfoEngineSensitivity = findViewById(R.id.btn_info_engine_sensitivity);
        if (btnInfoEngineSensitivity != null) {
            btnInfoEngineSensitivity.setOnClickListener(v -> showInfoBubble(v, "Sensibilidad al ritmo",
                    "Desplaza todas las líneas blancas de umbral a la vez (0.80x a 2.20x).\n\nCuanto mayor el valor, más bajan las líneas y más fácil se encienden los LEDs. En 1.30x la altura coincide 1:1 con el porcentaje."));
        }

        View btnInfoEngineDecay = findViewById(R.id.btn_info_engine_decay);
        if (btnInfoEngineDecay != null) {
            btnInfoEngineDecay.setOnClickListener(v -> showInfoBubble(v, "Tiempo de decaimiento",
                    "Tiempo que tarda el LED en apagarse tras cada golpe (40 a 300 ms).\n\nValores bajos crean pulsos secos; valores altos, un resplandor suave."));
        }

        View btnInfoEngineThresholdToggle = findViewById(R.id.btn_info_engine_threshold_toggle);
        if (btnInfoEngineThresholdToggle != null) {
            btnInfoEngineThresholdToggle.setOnClickListener(v -> showInfoBubble(v, "Umbral mínimo de activación",
                    "Activa o desactiva el filtrado por umbral de frecuencia.\n\nAl desactivarlo, la autocalibración no modifica los umbrales individuales."));
        }

        updateEngineControls();
        applyThemeColors(ThemeManager.getBackgroundColor(this), ThemeManager.getAccentColor(this));
    }

    private void setupThemeControls() {
        if (paletteBgColor != null) {
            paletteBgColor.setOptions(ThemeManager.getBgOptions(this), ThemeManager.getBackgroundColor(this));
            paletteBgColor.setOnColorSelectedListener((color, name) -> {
                ThemeManager.setBackgroundColor(MainActivity.this, color);
                applyThemeColors(color, ThemeManager.getAccentColor(MainActivity.this));
            });
        }

        if (paletteAccentColor != null) {
            paletteAccentColor.setOptions(ThemeManager.ACCENT_OPTIONS, ThemeManager.getAccentColor(this));
            paletteAccentColor.setOnColorSelectedListener((color, name) -> {
                ThemeManager.setAccentColor(MainActivity.this, color);
                applyThemeColors(ThemeManager.getBackgroundColor(MainActivity.this), color);
                saveTargetColor(color);
                syncColorTargetUI();
                RealmeGlyphDriver.flashSegment(RealmeGlyphDriver.LED_ALL, color, 400);
            });
        }

        switchLegacyDesign = findViewById(R.id.switch_legacy_design);
        if (switchLegacyDesign != null) {
            switchLegacyDesign.setChecked(ThemeManager.isLegacyDesign(this), false);
            switchLegacyDesign.setOnCheckedChangeListener((view, isChecked) -> {
                ThemeManager.setLegacyDesign(MainActivity.this, isChecked);
                if (paletteBgColor != null) {
                    paletteBgColor.setOptions(ThemeManager.getBgOptions(MainActivity.this),
                            ThemeManager.getBackgroundColor(MainActivity.this));
                }
                applyThemeColors(ThemeManager.getBackgroundColor(MainActivity.this),
                        ThemeManager.getAccentColor(MainActivity.this));
            });
        }

        btnSliderStyleNew = findViewById(R.id.btn_slider_style_new);
        btnSliderStyleOld = findViewById(R.id.btn_slider_style_old);
        if (btnSliderStyleNew != null) {
            applyButtonFeedback(btnSliderStyleNew);
            btnSliderStyleNew.setOnClickListener(v -> {
                ThemeManager.setLegacySliders(MainActivity.this, false);
                updateSliderStyleButtons();
                applySliderStyleToAllSeekBars(false, ThemeManager.getAccentColor(MainActivity.this));
            });
        }
        if (btnSliderStyleOld != null) {
            applyButtonFeedback(btnSliderStyleOld);
            btnSliderStyleOld.setOnClickListener(v -> {
                ThemeManager.setLegacySliders(MainActivity.this, true);
                updateSliderStyleButtons();
                applySliderStyleToAllSeekBars(true, ThemeManager.getAccentColor(MainActivity.this));
            });
        }
    }

    private void setupDeviceModelControls() {
        btnModelGt5 = findViewById(R.id.btn_model_gt5);
        btnModelGtNeo5 = findViewById(R.id.btn_model_gt_neo5);
        previewGlyphGt5 = findViewById(R.id.preview_glyph_gt5);
        previewGlyphGtNeo5 = findViewById(R.id.preview_glyph_gt_neo5);
        tvLabelModelGt5 = findViewById(R.id.tv_label_model_gt5);
        tvLabelModelGtNeo5 = findViewById(R.id.tv_label_model_gt_neo5);
        layoutGt3Mode = findViewById(R.id.layout_gt3_mode);
        switchRealmeGt3 = findViewById(R.id.switch_realme_gt3);

        if (previewGlyphGt5 != null) {
            previewGlyphGt5.setDeviceModel(DeviceModelManager.MODEL_GT_5, true);
        }
        if (previewGlyphGtNeo5 != null) {
            previewGlyphGtNeo5.setDeviceModel(DeviceModelManager.MODEL_GT_NEO_5, true);
        }

        if (btnModelGt5 != null) {
            applyButtonFeedback(btnModelGt5);
            btnModelGt5.setOnClickListener(v -> selectDeviceModel(DeviceModelManager.MODEL_GT_5));
        }
        if (btnModelGtNeo5 != null) {
            applyButtonFeedback(btnModelGtNeo5);
            btnModelGtNeo5.setOnClickListener(v -> selectDeviceModel(DeviceModelManager.MODEL_GT_NEO_5));
        }

        if (switchRealmeGt3 != null) {
            switchRealmeGt3.setChecked(DeviceModelManager.isGt3Mode(this), false);
            switchRealmeGt3.setOnCheckedChangeListener((view, isChecked) -> {
                DeviceModelManager.setGt3Mode(MainActivity.this, isChecked);
                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                int curColor = GlyphColorManager.getUnifiedColor(MainActivity.this);
                RealmeGlyphDriver.flashSegment(RealmeGlyphDriver.LED_ALL, curColor, 350);
            });
        }

        updateDeviceModelUI(DeviceModelManager.getDeviceModel(this), false);
    }

    private void setupScreenMirrorControls() {
        switchScreenMirror = findViewById(R.id.switch_screen_mirror);
        screenMirrorOverlay = findViewById(R.id.screen_mirror_overlay);

        if (screenMirrorOverlay != null) {
            screenMirrorOverlay.setDismissListener(this::exitScreenMirror);
        }

        if (switchScreenMirror != null) {
            switchScreenMirror.setOnCheckedChangeListener((view, isChecked) -> {
                if (isChecked) {
                    enterScreenMirror();
                } else {
                    exitScreenMirror();
                }
            });
        }
    }

    private void enterScreenMirror() {
        if (mIsScreenMirrorActive) return;
        mIsScreenMirrorActive = true;
        if (screenMirrorOverlay != null) {
            screenMirrorOverlay.setVisibility(View.VISIBLE);
            screenMirrorOverlay.show();
        }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        View decor = getWindow().getDecorView();
        decor.setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        );

        if (!PulseAudioService.isRunning() || !PulseAudioService.isEngineEnabled()) {
            if (PulseAudioService.hasProjectionData()) {
                PulseLightingCoordinator.activateAudio(this);
            } else if (switchAudioEngine != null && !switchAudioEngine.isChecked()) {
                switchAudioEngine.setChecked(true);
            }
        }
    }

    private void exitScreenMirror() {
        if (!mIsScreenMirrorActive) return;
        mIsScreenMirrorActive = false;
        if (screenMirrorOverlay != null) {
            screenMirrorOverlay.turnOff();
            screenMirrorOverlay.setVisibility(View.GONE);
        }
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        View decor = getWindow().getDecorView();
        decor.setSystemUiVisibility(View.SYSTEM_UI_FLAG_VISIBLE);

        if (switchScreenMirror != null && switchScreenMirror.isChecked()) {
            switchScreenMirror.setChecked(false);
        }
    }

    private void setupQuickSettingsTileControls() {
        View btnAddEngine = findViewById(R.id.btn_add_tile_engine);
        View btnAddGlow = findViewById(R.id.btn_add_tile_glow);
        View btnAddBreathe = findViewById(R.id.btn_add_tile_breathe);

        if (btnAddEngine != null) {
            applyButtonFeedback(btnAddEngine);
            btnAddEngine.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                requestAddQuickSettingsTile(PulseEngineTileService.class, "Motor de audio", R.drawable.ic_qs_engine);
            });
        }

        if (btnAddGlow != null) {
            applyButtonFeedback(btnAddGlow);
            btnAddGlow.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                requestAddQuickSettingsTile(PulseGlowTileService.class, "Brillo fijo", R.drawable.ic_qs_glow);
            });
        }

        if (btnAddBreathe != null) {
            applyButtonFeedback(btnAddBreathe);
            btnAddBreathe.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                requestAddQuickSettingsTile(PulseBreatheTileService.class, "Pulsación", R.drawable.ic_qs_breathe);
            });
        }

        seekBreatheInterval = findViewById(R.id.seek_breathe_interval);
        tvBreatheIntervalVal = findViewById(R.id.tv_breathe_interval_val);
        seekBreatheDuration = findViewById(R.id.seek_breathe_duration);
        tvBreatheDurationVal = findViewById(R.id.tv_breathe_duration_val);

        int currentInterval = PulseLightingCoordinator.getBreatheIntervalMs(this);
        int currentDuration = PulseLightingCoordinator.getBreatheDurationMs(this);

        if (seekBreatheInterval != null) {
            int prog = Math.max(0, Math.min(99, Math.round((currentInterval - 100) / 100.0f)));
            seekBreatheInterval.setProgress(prog);
            if (tvBreatheIntervalVal != null) {
                float sec = (prog + 1) * 0.1f;
                tvBreatheIntervalVal.setText(String.format(java.util.Locale.US, "%.1f s", sec));
            }
            seekBreatheInterval.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    float sec = (progress + 1) * 0.1f;
                    int ms = Math.round(sec * 1000);
                    if (tvBreatheIntervalVal != null) {
                        tvBreatheIntervalVal.setText(String.format(java.util.Locale.US, "%.1f s", sec));
                    }
                    if (fromUser) {
                        PulseLightingCoordinator.setBreatheIntervalMs(MainActivity.this, ms);
                    }
                }
                @Override public void onStartTrackingTouch(SeekBar seekBar) {}
                @Override public void onStopTrackingTouch(SeekBar seekBar) {}
            });
        }

        if (seekBreatheDuration != null) {
            int prog = Math.max(0, Math.min(99, Math.round((currentDuration - 100) / 100.0f)));
            seekBreatheDuration.setProgress(prog);
            if (tvBreatheDurationVal != null) {
                float sec = (prog + 1) * 0.1f;
                tvBreatheDurationVal.setText(String.format(java.util.Locale.US, "%.1f s", sec));
            }
            seekBreatheDuration.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    float sec = (progress + 1) * 0.1f;
                    int ms = Math.round(sec * 1000);
                    if (tvBreatheDurationVal != null) {
                        tvBreatheDurationVal.setText(String.format(java.util.Locale.US, "%.1f s", sec));
                    }
                    if (fromUser) {
                        PulseLightingCoordinator.setBreatheDurationMs(MainActivity.this, ms);
                    }
                }
                @Override public void onStartTrackingTouch(SeekBar seekBar) {}
                @Override public void onStopTrackingTouch(SeekBar seekBar) {}
            });
        }
    }

    private void requestAddQuickSettingsTile(Class<?> tileServiceClass, String label, int iconRes) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) { // Android 13+
            try {
                StatusBarManager sbm = getSystemService(StatusBarManager.class);
                if (sbm != null) {
                    ComponentName cn = new ComponentName(this, tileServiceClass);
                    Icon icon = Icon.createWithResource(this, iconRes);
                    sbm.requestAddTileService(
                            cn,
                            label,
                            icon,
                            r -> mainHandler.post(r),
                            result -> {}
                    );
                    return;
                }
            } catch (Throwable t) {
                Log.w(TAG, "requestAddTileService failed: " + t);
            }
        }
    }

    private void selectDeviceModel(int model) {
        int currentModel = DeviceModelManager.getDeviceModel(this);
        if (currentModel == model) {
            return;
        }

        // 1. Сохраняем текущие параметры анализатора
        if (mAudioAnalyzer != null) {
            mAudioAnalyzer.saveSettings(this);
        }

        // 2. Переключаем модель устройства
        DeviceModelManager.setDeviceModel(this, model);

        // 3. Загружаем и применяем активный пресет для выбранного режима
        String targetPresetId = AudioPresetManager.getActivePresetId(this, model);
        AudioPreset targetPreset = AudioPresetManager.getPresetById(this, targetPresetId);
        if (mAudioAnalyzer != null && targetPreset != null) {
            mAudioAnalyzer.applyPreset(targetPreset, this);
            if (studioSpectrumVisualizer != null) {
                if (targetPreset.narrowEnabled != null) {
                    for (int i = 0; i < Math.min(4, targetPreset.narrowEnabled.length); i++) {
                        studioSpectrumVisualizer.setBandEnabled(i, false, targetPreset.narrowEnabled[i]);
                    }
                }
                if (targetPreset.wideEnabled != null) {
                    for (int i = 0; i < Math.min(12, targetPreset.wideEnabled.length); i++) {
                        studioSpectrumVisualizer.setBandEnabled(i, true, targetPreset.wideEnabled[i]);
                    }
                }
            }
            if (engineSpectrumVisualizer != null) {
                engineSpectrumVisualizer.setSpectrumMode(mAudioAnalyzer.getSpectrumMode());
                engineSpectrumVisualizer.setBarColor(GlyphColorManager.getUnifiedColor(this));
            }
        }

        // 4. Обновляем все блоки интерфейса
        updateDeviceModelUI(model, true);
        updateStudioSpectrumUI();
        updateBandGainControls();
        updateStudioPatternsUI();
        updateEngineControls();
        updatePresetDropdownUI();
        updateHoldTimesUI();
        syncBluetoothDelayUI();

        if (btnModelGt5 != null) {
            btnModelGt5.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        }
    }

    private void updateDeviceModelUI(int model, boolean pulseMain) {
        boolean isNeo5 = (model == DeviceModelManager.MODEL_GT_NEO_5);
        boolean legacy = ThemeManager.isLegacyDesign(this);
        int bgColor = ThemeManager.getBackgroundColor(this);
        int accentColor = ThemeManager.getAccentColor(this);

        if (legacy) {
            int cardBgColor = ThemeManager.getCardBackgroundColor(bgColor, true);
            int cardStrokeColor = ThemeManager.getCardStrokeColor(cardBgColor, true);
            int activeBg = Color.parseColor("#161B26");
            int inactiveBg = Color.parseColor("#11131A");
            if (btnModelGt5 != null) {
                Drawable bgGt5 = isNeo5
                        ? ThemeManager.createStrokedCardDrawable(inactiveBg, cardStrokeColor, 1.0f, 12, this)
                        : ThemeManager.createStrokedCardDrawable(activeBg, accentColor, 1.8f, 12, this);
                btnModelGt5.setBackground(bgGt5);
            }
            if (btnModelGtNeo5 != null) {
                Drawable bgNeo5 = isNeo5
                        ? ThemeManager.createStrokedCardDrawable(activeBg, accentColor, 1.8f, 12, this)
                        : ThemeManager.createStrokedCardDrawable(inactiveBg, cardStrokeColor, 1.0f, 12, this);
                btnModelGtNeo5.setBackground(bgNeo5);
            }
        } else {
            int deepestBg = ThemeManager.getDeepestSurfaceColor(bgColor);
            if (btnModelGt5 != null) {
                Drawable bgGt5 = isNeo5
                        ? ThemeManager.createStrokedCardDrawable(deepestBg, ThemeManager.HAIRLINE_SUBTLE, 1.0f, 10, this)
                        : ThemeManager.createActiveControlDrawable(bgColor, accentColor, 10, this);
                btnModelGt5.setBackground(bgGt5);
            }
            if (btnModelGtNeo5 != null) {
                Drawable bgNeo5 = isNeo5
                        ? ThemeManager.createActiveControlDrawable(bgColor, accentColor, 10, this)
                        : ThemeManager.createStrokedCardDrawable(deepestBg, ThemeManager.HAIRLINE_SUBTLE, 1.0f, 10, this);
                btnModelGtNeo5.setBackground(bgNeo5);
            }
        }

        if (previewGlyphGt5 != null) {
            previewGlyphGt5.setMiniPreviewTheme(accentColor, !isNeo5);
        }
        if (previewGlyphGtNeo5 != null) {
            previewGlyphGtNeo5.setMiniPreviewTheme(accentColor, isNeo5);
        }

        if (tvLabelModelGt5 != null && tvLabelModelGtNeo5 != null) {
            int activeColor = getColor(R.color.text_white);
            int inactiveColor = getColor(R.color.text_secondary);
            tvLabelModelGt5.setTextColor(isNeo5 ? inactiveColor : activeColor);
            tvLabelModelGtNeo5.setTextColor(isNeo5 ? activeColor : inactiveColor);
        }

        if (glyphVectorView != null) {
            glyphVectorView.setDeviceModel(model, false);
            if (pulseMain) {
                glyphVectorView.pulsePreview(GlyphColorManager.getUnifiedColor(this));
            }
        }

        if (colorSliderPicker != null) {
            colorSliderPicker.setDeviceModel(model);
        }

        if (containerBandPatterns != null) {
            containerBandPatterns.setVisibility(isNeo5 ? View.GONE : View.VISIBLE);
        }
        if (containerNeo5BandReaction != null) {
            containerNeo5BandReaction.setVisibility(isNeo5 ? View.VISIBLE : View.GONE);
        }

        if (switchRealmeGt3 != null) {
            switchRealmeGt3.setChecked(DeviceModelManager.isGt3Mode(this), false);
        }
        updateGt3ToggleVisibility(isNeo5, pulseMain);

        updateStudioSpectrumUI();
        updateBandPatternButtonsUI();
    }

    private void updateGt3ToggleVisibility(boolean show, boolean animate) {
        if (layoutGt3Mode == null) return;

        if (mGt3SlideAnimator != null) {
            mGt3SlideAnimator.cancel();
            mGt3SlideAnimator = null;
        }
        layoutGt3Mode.animate().cancel();

        float slideOffsetPx = 8f * getResources().getDisplayMetrics().density;

        if (!animate) {
            layoutGt3Mode.setAlpha(show ? 1f : 0f);
            layoutGt3Mode.setTranslationY(0f);
            layoutGt3Mode.setVisibility(show ? View.VISIBLE : View.GONE);
            return;
        }

        // Transform & opacity only (never animate layout height)
        if (show) {
            if (layoutGt3Mode.getVisibility() == View.VISIBLE && layoutGt3Mode.getAlpha() >= 0.99f) {
                return;
            }
            layoutGt3Mode.setAlpha(0f);
            layoutGt3Mode.setTranslationY(-slideOffsetPx);
            layoutGt3Mode.setVisibility(View.VISIBLE);
            layoutGt3Mode.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(180)
                    .setInterpolator(ThemeManager.EASE_OUT)
                    .start();
        } else {
            if (layoutGt3Mode.getVisibility() == View.GONE) {
                return;
            }
            layoutGt3Mode.animate()
                    .alpha(0f)
                    .translationY(-slideOffsetPx)
                    .setDuration(160)
                    .setInterpolator(ThemeManager.EASE_OUT)
                    .withEndAction(() -> {
                        if (layoutGt3Mode != null) {
                            layoutGt3Mode.setVisibility(View.GONE);
                            layoutGt3Mode.setAlpha(0f);
                            layoutGt3Mode.setTranslationY(0f);
                        }
                    })
                    .start();
        }
    }

    private void applyThemeColors(int bgColor, int accentColor) {
        boolean legacy = ThemeManager.isLegacyDesign(this);
        boolean legacySliders = ThemeManager.isLegacySliders(this);

        // 1. System status bar, nav bar & decor view
        if (getWindow() != null) {
            getWindow().getDecorView().setBackgroundColor(bgColor);
            getWindow().setStatusBarColor(bgColor);
            getWindow().setNavigationBarColor(bgColor);
        }

        // 2. Main screen surfaces
        if (layoutRoot != null) layoutRoot.setBackgroundColor(bgColor);
        if (layoutNavBar != null) layoutNavBar.setBackgroundColor(bgColor);
        if (pageContainer != null) pageContainer.setBackgroundColor(bgColor);
        if (pageStudio != null) pageStudio.setBackgroundColor(bgColor);
        if (pageStudioInner != null) pageStudioInner.setBackgroundColor(Color.TRANSPARENT);
        if (pageEngine != null) pageEngine.setBackgroundColor(bgColor);
        if (pageEngineInner != null) pageEngineInner.setBackgroundColor(Color.TRANSPARENT);

        // 3. Surface steps & card theming (v1.7.0 classic vs new graphite)
        int deepestBg = ThemeManager.getDeepestSurfaceColor(bgColor);
        int cardBgColor = ThemeManager.getCardBackgroundColor(bgColor, legacy);
        int raisedBgColor = ThemeManager.getRaisedSurfaceColor(bgColor);
        int cardStrokeColor = ThemeManager.getCardStrokeColor(cardBgColor, legacy);
        applyCardTheming(layoutRoot, cardBgColor, cardStrokeColor, legacy ? 22 : 16);

        if (navTabsLayout != null) {
            navTabsLayout.setBackground(legacy
                    ? ThemeManager.createCardDrawable(cardBgColor, cardStrokeColor, 14, this)
                    : ThemeManager.createCardDrawable(deepestBg, cardStrokeColor, 12, this));
        }
        if (layoutPresetDropdown != null) {
            layoutPresetDropdown.setBackground(legacy
                    ? ThemeManager.createCardDrawable(cardBgColor, cardStrokeColor, 14, this)
                    : ThemeManager.createCardDrawable(raisedBgColor, cardStrokeColor, 10, this));
        }
        if (containerDeepMode != null) {
            containerDeepMode.setBackground(legacy
                    ? ThemeManager.createCardDrawable(0xFF12141A, cardStrokeColor, 14, this)
                    : ThemeManager.createCardDrawable(deepestBg, cardStrokeColor, 10, this));
        }

        // Secondary buttons
        View[] secondaryButtons = new View[]{
                btnToggleCustomColor, btnRandomConfig, btnResetDefaults,
                btnStudioExportPreset, btnStudioImportPreset
        };
        for (View btn : secondaryButtons) {
            if (btn != null) {
                btn.setBackground(legacy
                        ? ThemeManager.createPillDrawable(0xFF1C202A, 14, this)
                        : ThemeManager.createCardDrawable(raisedBgColor, cardStrokeColor, 8, this));
            }
        }
        if (btnRandomConfig != null) {
            btnRandomConfig.setTextColor(legacy ? accentColor : getColor(R.color.text_white));
        }

        // QS tile cards and icons
        int[] tileCardIds = new int[]{ R.id.btn_add_tile_engine, R.id.btn_add_tile_glow, R.id.btn_add_tile_breathe };
        for (int id : tileCardIds) {
            View tile = findViewById(id);
            if (tile != null) {
                tile.setBackground(legacy
                        ? ThemeManager.createCardDrawable(0xFF11131A, 0xFF222836, 12, this)
                        : ThemeManager.createCardDrawable(deepestBg, cardStrokeColor, 10, this));
            }
        }
        int[] tileIconIds = new int[]{ R.id.iv_tile_engine_icon, R.id.iv_tile_glow_icon, R.id.iv_tile_breathe_icon };
        int tileIconColor = legacy ? accentColor : getColor(R.color.text_secondary);
        for (int id : tileIconIds) {
            View iv = findViewById(id);
            if (iv instanceof android.widget.ImageView) {
                ((android.widget.ImageView) iv).setImageTintList(ColorStateList.valueOf(tileIconColor));
            }
        }

        // 4. Navigation & active controls
        animateTabSwitch(mCurrentTab, mCurrentTab, false);

        if (mAudioAnalyzer != null) {
            int studioMode = mAudioAnalyzer.getStudioAnalysisMode();
            updatePill(btnModeFast, studioMode == AudioAnalyzer.STUDIO_MODE_FAST);
            updatePill(btnModeDeep, studioMode == AudioAnalyzer.STUDIO_MODE_DEEP);
            int specMode = mAudioAnalyzer.getSpectrumMode();
            updatePill(btnSpecNarrow, specMode == AudioAnalyzer.SPECTRUM_MODE_NARROW);
            updatePill(btnSpecWide, specMode == AudioAnalyzer.SPECTRUM_MODE_WIDE);
        }

        if (switchLegacyDesign != null && switchLegacyDesign.isChecked() != legacy) {
            switchLegacyDesign.setChecked(legacy, false);
        }
        updateSliderStyleButtons();

        // Primary CTAs
        int ctaRadius = legacy ? 999 : 8;
        if (btnAutoCalibrate != null) {
            btnAutoCalibrate.setBackground(ThemeManager.createPillDrawable(accentColor, ctaRadius, this));
            btnAutoCalibrate.setTextColor(ThemeManager.getContrastTextColor(accentColor));
        }
        if (btnStudioAddPreset != null) {
            btnStudioAddPreset.setBackground(ThemeManager.createPillDrawable(accentColor, ctaRadius, this));
            btnStudioAddPreset.setTextColor(ThemeManager.getContrastTextColor(accentColor));
        }

        applySliderStyleToAllSeekBars(legacySliders, accentColor);

        if (studioSpectrumVisualizer != null) {
            studioSpectrumVisualizer.applyDesignStyle(legacy);
            studioSpectrumVisualizer.setBarColor(accentColor);
        }
        if (engineSpectrumVisualizer != null) {
            engineSpectrumVisualizer.applyDesignStyle(legacy);
            engineSpectrumVisualizer.setBarColor(accentColor);
        }

        updatePresetDropdownUI();
        updateAccentElements(accentColor, legacy);
        applyAccentTheming(layoutRoot, accentColor, legacy);
        updateStudioPatternsUI();
        updateDeviceModelUI(DeviceModelManager.getDeviceModel(this), false);
    }

    private void applyAccentTheming(View view, int accentColor, boolean legacy) {
        if (view == null) return;
        Object tag = view.getTag();
        if ("accent_pill".equals(tag)) {
            view.setBackground(ThemeManager.createPillDrawable(accentColor, legacy ? 999 : 8, this));
            if (view instanceof TextView) {
                ((TextView) view).setTextColor(ThemeManager.getContrastTextColor(accentColor));
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                applyAccentTheming(vg.getChildAt(i), accentColor, legacy);
            }
        }
    }

    private void applyCardTheming(View view, int cardBgColor, int cardStrokeColor, float radiusDp) {
        if (view == null) return;
        Object tag = view.getTag();
        if ("themed_card".equals(tag)) {
            view.setBackground(ThemeManager.createCardDrawable(cardBgColor, cardStrokeColor, radiusDp, this));
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                applyCardTheming(vg.getChildAt(i), cardBgColor, cardStrokeColor, radiusDp);
            }
        }
    }

    private void applySliderStyleToAllSeekBars(boolean legacySliders, int accentColor) {
        SeekBar[] seekBars = new SeekBar[]{
                seekDiagramInterval, seekSpectrumGain, seekBandGain, seekBandThresh,
                seekGlyphMinTime, seekGlyphMaxTime, seekLoudnessGate,
                seekFilterFInterp, seekFilterVariation, seekSensitivity, seekDecay,
                seekBluetoothDelay,
                seekBreatheInterval, seekBreatheDuration
        };
        float dp = getResources().getDisplayMetrics().density;
        int padPx = Math.round((legacySliders ? 10f : 8f) * dp);
        int trackRes = legacySliders ? R.drawable.seek_legacy_track : R.drawable.seek_thick_track;
        int thumbRes = legacySliders ? R.drawable.seek_legacy_thumb : R.drawable.seek_thick_thumb;

        for (SeekBar sb : seekBars) {
            if (sb == null) continue;
            int currentProgress = sb.getProgress();
            int currentMax = sb.getMax();
            int level = (currentMax > 0) ? Math.round((currentProgress / (float) currentMax) * 10000f) : 0;

            Drawable oldTrack = sb.getProgressDrawable();
            android.graphics.Rect oldBounds = (oldTrack != null) ? new android.graphics.Rect(oldTrack.getBounds()) : null;

            Drawable newTrack = getDrawable(trackRes);
            if (newTrack != null) {
                newTrack = newTrack.mutate();
                if (newTrack instanceof LayerDrawable) {
                    LayerDrawable ld = (LayerDrawable) newTrack;
                    Drawable progressItem = ld.findDrawableByLayerId(android.R.id.progress);
                    if (progressItem != null) {
                        progressItem.setTint(accentColor);
                        progressItem.setLevel(level);
                    }
                } else {
                    newTrack.setTint(accentColor);
                    newTrack.setLevel(level);
                }
                sb.setProgressDrawable(newTrack);
                if (oldBounds != null && !oldBounds.isEmpty()) {
                    newTrack.setBounds(oldBounds);
                }
            }

            Drawable newThumb = getDrawable(thumbRes);
            if (newThumb != null) {
                newThumb = newThumb.mutate();
                if (legacySliders) {
                    newThumb.setTint(accentColor);
                }
                sb.setThumb(newThumb);
            }

            sb.setPadding(padPx, sb.getPaddingTop(), padPx, sb.getPaddingBottom());
            sb.setThumbOffset(padPx);
            sb.setSplitTrack(false);
            sb.invalidate();
        }
    }

    private void updateAccentElements(int accentColor, boolean legacy) {
        int primaryText = getColor(R.color.text_white);
        int mutedText = getColor(R.color.text_muted);

        // Telemetry readouts: accent in legacy v1.7.0, crisp primary tabular text in new design
        TextView[] telemetryViews = new TextView[]{
                tvSelectedBandGainVal, tvSensitivityValue,
                tvDecayValue, tvGlyphMinTimeVal, tvGlyphMaxTimeVal, tvLoudnessGateVal,
                tvFilterFInterpVal, tvFilterVariationVal, tvDiagramIntervalVal,
                tvSpectrumGainVal, tvBluetoothDelayValue,
                tvBreatheIntervalVal, tvBreatheDurationVal
        };
        int telemetryColor = legacy ? accentColor : primaryText;
        for (TextView tv : telemetryViews) {
            if (tv != null) {
                tv.setTextColor(telemetryColor);
            }
        }
        if (tvSelectedBandThreshVal != null && mAudioAnalyzer != null) {
            tvSelectedBandThreshVal.setTextColor(mAudioAnalyzer.isEnableBandThreshold() ? telemetryColor : mutedText);
        }

        // Section tag headers: ALL-CAPS bold accent in legacy vs sentence-case primary medium in new
        android.graphics.Typeface tfMedium = android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL);
        int[] cardTagIds = new int[]{
                R.id.tag_bluetooth_delay, R.id.tag_presets, R.id.tag_spectrum,
                R.id.tag_quick_triggers, R.id.tag_glyph_time, R.id.tag_filter_dynamics,
                R.id.tag_device_model, R.id.tag_live_spectrum, R.id.tag_detection_decay,
                R.id.tag_screen_mirror, R.id.tag_qs_tiles, R.id.tag_theme,
                R.id.tag_modules_thresholds
        };
        for (int id : cardTagIds) {
            styleSectionTag(findViewById(id), legacy, accentColor, primaryText, tfMedium, 15f);
        }
        styleSectionTag(findViewById(R.id.tag_breathe_settings), legacy, accentColor, primaryText, tfMedium, 14f);
        int[] subTagIds = new int[]{ R.id.tag_band_enabled, R.id.tag_band_pattern, R.id.tag_neo5_band_reaction };
        for (int id : subTagIds) {
            styleSectionTag(findViewById(id), legacy, accentColor, primaryText, tfMedium, 13f);
        }

        if (tvPresetDropdownArrow != null) {
            tvPresetDropdownArrow.setTextColor(legacy ? accentColor : mutedText);
        }

        int[] infoIds = new int[]{
                R.id.btn_info_presets, R.id.btn_info_analysis_mode, R.id.btn_info_spectrum_mode,
                R.id.btn_info_diagram_interval, R.id.btn_info_spectrum_gain, R.id.btn_info_quick_triggers,
                R.id.btn_info_band_sound, R.id.btn_info_band_gain, R.id.btn_info_band_threshold,
                R.id.btn_info_band_pattern, R.id.btn_info_glyph_min_time, R.id.btn_info_glyph_max_time,
                R.id.btn_info_filter_onset, R.id.btn_info_filter_loudness, R.id.btn_info_filter_finterp,
                R.id.btn_info_filter_variation, R.id.btn_info_filter_limiter,
                R.id.btn_info_engine_sensitivity, R.id.btn_info_engine_decay,
                R.id.btn_info_engine_threshold_toggle
        };
        for (int id : infoIds) {
            TextView btn = findViewById(id);
            if (btn != null) {
                if (legacy) {
                    btn.setBackground(ThemeManager.createPillDrawable(0xFF1A1E29, 999, this));
                    btn.setTextColor(accentColor);
                } else {
                    btn.setBackgroundResource(R.drawable.bg_info_button);
                    btn.setTextColor(mutedText);
                }
            }
        }

        if (tvEngineStatusDesc != null && AudioAnalyzer.isEngineEnabled(this)) {
            tvEngineStatusDesc.setTextColor(legacy ? accentColor : primaryText);
        }
    }

    private void styleSectionTag(View view, boolean legacy, int accentColor, int primaryText,
                                 android.graphics.Typeface tfMedium, float newSizeSp) {
        if (!(view instanceof TextView)) return;
        TextView tv = (TextView) view;
        if (legacy) {
            tv.setTextColor(accentColor);
            tv.setAllCaps(true);
            tv.setLetterSpacing(0.08f);
            tv.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            tv.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 11f);
        } else {
            tv.setTextColor(primaryText);
            tv.setAllCaps(false);
            tv.setLetterSpacing(0.0f);
            tv.setTypeface(tfMedium);
            tv.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, newSizeSp);
        }
    }

    private void updatePresetDropdownUI() {
        if (tvPresetDropdownName == null) return;
        String activeId = AudioPresetManager.getActivePresetId(this);
        AudioPreset preset = AudioPresetManager.getPresetById(this, activeId);
        if (preset == null) {
            preset = AudioPresetManager.createStandartPreset();
        }
        tvPresetDropdownName.setText(preset.name);
        boolean legacy = ThemeManager.isLegacyDesign(this);
        int accent = ThemeManager.getAccentColor(this);
        int mutedColor = getColor(R.color.text_muted);
        if (tvPresetDropdownBadge != null) {
            if (legacy) {
                tvPresetDropdownBadge.setText(preset.isBuiltIn ? "INTEGRADO" : "PERSONALIZADO");
                tvPresetDropdownBadge.setTextColor(accent);
            } else {
                tvPresetDropdownBadge.setText(preset.isBuiltIn ? "Integrado" : "Propio");
                tvPresetDropdownBadge.setTextColor(mutedColor);
            }
        }
        if (tvPresetDropdownArrow != null) {
            tvPresetDropdownArrow.setTextColor(legacy ? accent : mutedColor);
        }
    }

    private AlertDialog mCurrentPresetDialog = null;

    private void showPresetDropdownDialog() {
        if (isFinishing() || isDestroyed()) return;
        if (mCurrentPresetDialog != null && mCurrentPresetDialog.isShowing()) {
            mCurrentPresetDialog.dismiss();
            mCurrentPresetDialog = null;
        }

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_preset_picker, null);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        boolean legacy = ThemeManager.isLegacyDesign(this);
        int bgColor = ThemeManager.getBackgroundColor(this);
        int deepestBg = ThemeManager.getDeepestSurfaceColor(bgColor);
        int cardBg = ThemeManager.getCardBackgroundColor(bgColor, legacy);
        int cardStroke = ThemeManager.getCardStrokeColor(cardBg, legacy);
        int raisedBg = ThemeManager.getRaisedSurfaceColor(bgColor);
        int accent = ThemeManager.getAccentColor(this);
        dialogView.setBackground(legacy
                ? ThemeManager.createCardDrawable(cardBg, cardStroke, 20, this)
                : ThemeManager.createCardDrawable(cardBg, ThemeManager.HAIRLINE_STRONG, 16, this));

        TextView tvPresetTag = dialogView.findViewById(R.id.tv_preset_dialog_tag);
        if (tvPresetTag != null) {
            tvPresetTag.setTextColor(legacy ? accent : getColor(R.color.text_muted));
        }

        View layoutPresetTabs = dialogView.findViewById(R.id.layout_preset_tabs);
        if (layoutPresetTabs != null) {
            layoutPresetTabs.setBackground(legacy
                    ? ThemeManager.createCardDrawable(0xFF141720, cardStroke, 12, this)
                    : ThemeManager.createCardDrawable(deepestBg, ThemeManager.HAIRLINE_SUBTLE, 10, this));
        }

        View btnClose = dialogView.findViewById(R.id.btn_preset_dialog_close_x);
        if (btnClose != null) {
            btnClose.setOnClickListener(v -> dialog.dismiss());
        }

        String activePresetId = AudioPresetManager.getActivePresetId(this);
        AudioPreset activePreset = AudioPresetManager.getPresetById(this, activePresetId);
        if (activePreset != null && !activePreset.isBuiltIn) {
            mPresetTabMode = PRESET_TAB_USER;
        } else {
            mPresetTabMode = PRESET_TAB_STANDARD;
        }

        TextView btnTabStandard = dialogView.findViewById(R.id.btn_preset_tab_standard);
        TextView btnTabUser = dialogView.findViewById(R.id.btn_preset_tab_user);
        View scrollChips = dialogView.findViewById(R.id.scroll_subgenre_chips);
        LinearLayout layoutChips = dialogView.findViewById(R.id.layout_subgenre_chips);
        LinearLayout listContainer = dialogView.findViewById(R.id.layout_preset_picker_list);

        float dp = getResources().getDisplayMetrics().density;
        android.graphics.Typeface tfMedium = android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL);
        android.graphics.Typeface tfRegular = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.NORMAL);

        Runnable updateChipsUI = new Runnable() {
            @Override
            public void run() {
                if (layoutChips == null) return;
                layoutChips.removeAllViews();
                List<String> chipList = new ArrayList<>();
                chipList.add("Todos");
                chipList.addAll(GenrePresetCatalog.getAllSubgenres());

                for (String genreName : chipList) {
                    boolean isSelected = (mSelectedSubgenreFilter == null && "Todos".equals(genreName))
                            || (genreName.equals(mSelectedSubgenreFilter));

                    TextView chipView = new TextView(MainActivity.this);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            LinearLayout.LayoutParams.MATCH_PARENT);
                    lp.setMargins(0, 0, (int) ((legacy ? 6 : 8) * dp), 0);
                    chipView.setLayoutParams(lp);
                    chipView.setPadding((int) (12 * dp), 0, (int) (12 * dp), 0);
                    chipView.setGravity(Gravity.CENTER);
                    chipView.setText(genreName);
                    chipView.setTextSize(legacy ? 11 : 12);
                    if (legacy) {
                        chipView.setTypeface(null, isSelected ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
                        chipView.setTextColor(isSelected ? ThemeManager.getContrastTextColor(accent) : getColor(R.color.text_secondary));
                        chipView.setBackground(ThemeManager.createPillDrawable(isSelected ? accent : cardBg, 12, MainActivity.this));
                    } else {
                        chipView.setTypeface(isSelected ? tfMedium : tfRegular);
                        chipView.setTextColor(isSelected ? getColor(R.color.text_white) : getColor(R.color.text_secondary));
                        chipView.setBackground(isSelected
                                ? ThemeManager.createActiveControlDrawable(bgColor, accent, 6, MainActivity.this)
                                : ThemeManager.createCardDrawable(deepestBg, ThemeManager.HAIRLINE_SUBTLE, 6, MainActivity.this));
                    }
                    chipView.setClickable(true);
                    chipView.setFocusable(true);
                    applyButtonFeedback(chipView);

                    chipView.setOnClickListener(v -> {
                        mSelectedSubgenreFilter = "Todos".equals(genreName) ? null : genreName;
                        run();
                        populatePresetPickerList(listContainer, dialog);
                    });

                    layoutChips.addView(chipView);
                }
            }
        };

        Runnable updateTabsUI = () -> {
            boolean isStd = (mPresetTabMode == PRESET_TAB_STANDARD);
            if (legacy) {
                if (btnTabStandard != null) {
                    btnTabStandard.setBackground(isStd ? ThemeManager.createPillDrawable(accent, 10, this) : null);
                    btnTabStandard.setTextColor(isStd ? ThemeManager.getContrastTextColor(accent) : getColor(R.color.text_secondary));
                }
                if (btnTabUser != null) {
                    btnTabUser.setBackground(!isStd ? ThemeManager.createPillDrawable(accent, 10, this) : null);
                    btnTabUser.setTextColor(!isStd ? ThemeManager.getContrastTextColor(accent) : getColor(R.color.text_secondary));
                }
            } else {
                // Nested radius math: 10dp tab bar - 4dp padding = 6dp active tab
                if (btnTabStandard != null) {
                    btnTabStandard.setBackground(isStd ? ThemeManager.createCardDrawable(raisedBg, ThemeManager.HAIRLINE_STRONG, 6, this) : null);
                    btnTabStandard.setTextColor(isStd ? getColor(R.color.text_white) : getColor(R.color.text_muted));
                }
                if (btnTabUser != null) {
                    btnTabUser.setBackground(!isStd ? ThemeManager.createCardDrawable(raisedBg, ThemeManager.HAIRLINE_STRONG, 6, this) : null);
                    btnTabUser.setTextColor(!isStd ? getColor(R.color.text_white) : getColor(R.color.text_muted));
                }
            }
            if (scrollChips != null) {
                scrollChips.setVisibility(isStd ? View.VISIBLE : View.GONE);
            }
            populatePresetPickerList(listContainer, dialog);
        };

        if (btnTabStandard != null) {
            applyButtonFeedback(btnTabStandard);
            btnTabStandard.setOnClickListener(v -> {
                mPresetTabMode = PRESET_TAB_STANDARD;
                updateTabsUI.run();
            });
        }

        if (btnTabUser != null) {
            applyButtonFeedback(btnTabUser);
            btnTabUser.setOnClickListener(v -> {
                mPresetTabMode = PRESET_TAB_USER;
                updateTabsUI.run();
            });
        }

        updateChipsUI.run();
        updateTabsUI.run();

        View btnRandom = dialogView.findViewById(R.id.btn_dialog_random_preset);
        if (btnRandom != null) {
            btnRandom.setBackground(legacy
                    ? ThemeManager.createPillDrawable(0xFF1C202A, 14, this)
                    : ThemeManager.createCardDrawable(raisedBg, ThemeManager.HAIRLINE_SUBTLE, 8, this));
            if (btnRandom instanceof TextView) {
                ((TextView) btnRandom).setTextColor(legacy ? accent : getColor(R.color.text_white));
            }
            applyButtonFeedback(btnRandom);
            btnRandom.setOnClickListener(v -> {
                int model = DeviceModelManager.getDeviceModel(this);
                List<AudioPreset> allPresets = AudioPresetManager.getAllPresets(this, model);
                if (allPresets != null && !allPresets.isEmpty()) {
                    int randIdx = new java.util.Random().nextInt(allPresets.size());
                    AudioPreset chosen = allPresets.get(randIdx);
                    btnRandom.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK);
                    applyAudioPreset(chosen);
                    dialog.dismiss();
                }
            });
        }

        View btnAdd = dialogView.findViewById(R.id.btn_dialog_add_preset);
        if (btnAdd != null) {
            btnAdd.setBackground(ThemeManager.createPillDrawable(accent, legacy ? 999 : 8, this));
            if (btnAdd instanceof TextView) {
                ((TextView) btnAdd).setTextColor(ThemeManager.getContrastTextColor(accent));
            }
            applyButtonFeedback(btnAdd);
            btnAdd.setOnClickListener(v -> {
                dialog.dismiss();
                showSavePresetDialog();
            });
        }

        View btnExport = dialogView.findViewById(R.id.btn_dialog_export_preset);
        if (btnExport != null) {
            btnExport.setBackground(legacy
                    ? ThemeManager.createPillDrawable(0xFF1C202A, 14, this)
                    : ThemeManager.createCardDrawable(raisedBg, ThemeManager.HAIRLINE_SUBTLE, 8, this));
            applyButtonFeedback(btnExport);
            btnExport.setOnClickListener(v -> exportActivePresetToClipboard());
        }

        View btnImport = dialogView.findViewById(R.id.btn_dialog_import_preset);
        if (btnImport != null) {
            btnImport.setBackground(legacy
                    ? ThemeManager.createPillDrawable(0xFF1C202A, 14, this)
                    : ThemeManager.createCardDrawable(raisedBg, ThemeManager.HAIRLINE_SUBTLE, 8, this));
            applyButtonFeedback(btnImport);
            btnImport.setOnClickListener(v -> {
                dialog.dismiss();
                showImportPresetDialog();
            });
        }

        mCurrentPresetDialog = dialog;
        dialog.show();
    }

    private void populatePresetPickerList(LinearLayout listContainer, AlertDialog dialog) {
        if (listContainer == null) return;
        listContainer.removeAllViews();

        int model = DeviceModelManager.getDeviceModel(this);
        List<AudioPreset> rawList;
        if (mPresetTabMode == PRESET_TAB_USER) {
            rawList = AudioPresetManager.getUserPresets(this, model);
        } else {
            rawList = AudioPresetManager.getBuiltInPresets(model);
        }

        boolean legacy = ThemeManager.isLegacyDesign(this);
        float dp = getResources().getDisplayMetrics().density;
        int bgColor = ThemeManager.getBackgroundColor(this);
        int deepestBg = ThemeManager.getDeepestSurfaceColor(bgColor);
        int cardBg = ThemeManager.getCardBackgroundColor(bgColor, legacy);
        int cardStroke = ThemeManager.getCardStrokeColor(cardBg, legacy);
        int accent = ThemeManager.getAccentColor(this);
        android.graphics.Typeface tfMedium = android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL);
        android.graphics.Typeface tfRegular = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.NORMAL);

        if (mPresetTabMode == PRESET_TAB_USER && rawList.isEmpty()) {
            LinearLayout emptyView = new LinearLayout(this);
            emptyView.setOrientation(LinearLayout.VERTICAL);
            emptyView.setGravity(Gravity.CENTER);
            emptyView.setPadding((int) (20 * dp), (int) (40 * dp), (int) (20 * dp), (int) (40 * dp));

            TextView tvEmptyTitle = new TextView(this);
            tvEmptyTitle.setText("Sin presets guardados");
            tvEmptyTitle.setTextSize(14);
            tvEmptyTitle.setTypeface(tfMedium);
            tvEmptyTitle.setTextColor(getColor(R.color.text_white));
            tvEmptyTitle.setGravity(Gravity.CENTER);
            emptyView.addView(tvEmptyTitle);

            TextView tvEmptySub = new TextView(this);
            tvEmptySub.setText("Guarda tus ajustes actuales del Estudio LED con «+ Guardar»");
            tvEmptySub.setTextSize(12);
            tvEmptySub.setTypeface(tfRegular);
            tvEmptySub.setTextColor(getColor(R.color.text_secondary));
            tvEmptySub.setGravity(Gravity.CENTER);
            tvEmptySub.setPadding(0, (int) (8 * dp), 0, 0);
            emptyView.addView(tvEmptySub);

            listContainer.addView(emptyView);
            return;
        }

        List<AudioPreset> list = new ArrayList<>();
        if (mPresetTabMode == PRESET_TAB_STANDARD && mSelectedSubgenreFilter != null) {
            for (AudioPreset p : rawList) {
                if (mSelectedSubgenreFilter.equals(p.genre)) {
                    list.add(p);
                }
            }
        } else {
            list.addAll(rawList);
        }

        String activeId = AudioPresetManager.getActivePresetId(this);
        Set<String> favs = AudioPresetManager.getFavoritePresetIds(this);

        // Sort so favorites are always at the top of the list
        Collections.sort(list, (a, b) -> {
            boolean fa = favs.contains(a.id);
            boolean fb = favs.contains(b.id);
            if (fa && !fb) return -1;
            if (!fa && fb) return 1;
            return 0;
        });

        for (AudioPreset p : list) {
            boolean isActive = p.id.equals(activeId);
            boolean isFav = favs.contains(p.id);

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, (int) (56 * dp));
            rowLp.setMargins(0, 0, 0, (int) (8 * dp));
            row.setLayoutParams(rowLp);
            if (legacy) {
                row.setBackground(isActive
                        ? ThemeManager.createStrokedCardDrawable(0xFF161B26, accent, 1.5f, 14, this)
                        : ThemeManager.createCardDrawable(0xFF12151E, cardStroke, 14, this));
            } else {
                row.setBackground(isActive
                        ? ThemeManager.createActiveControlDrawable(bgColor, accent, 10, this)
                        : ThemeManager.createCardDrawable(deepestBg, ThemeManager.HAIRLINE_SUBTLE, 10, this));
            }
            row.setPadding((int) (16 * dp), 0, (int) (16 * dp), 0);
            row.setClickable(true);
            row.setFocusable(true);
            applyButtonFeedback(row);

            if (isFav) {
                TextView tvStar = new TextView(this);
                tvStar.setText("★");
                tvStar.setTextSize(13);
                tvStar.setTextColor(Color.parseColor("#D4A74A"));
                tvStar.setPadding(0, 0, (int) (8 * dp), 0);
                row.addView(tvStar);
            }

            LinearLayout infoCol = new LinearLayout(this);
            infoCol.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
            infoCol.setLayoutParams(infoLp);

            TextView tvName = new TextView(this);
            tvName.setText(p.name);
            tvName.setTextSize(14);
            tvName.setTypeface(legacy ? android.graphics.Typeface.DEFAULT_BOLD : tfMedium);
            tvName.setTextColor(getColor(R.color.text_white));
            infoCol.addView(tvName);

            String modeDesc;
            if (p.studioAnalysisMode == AudioAnalyzer.STUDIO_MODE_DEEP) {
                modeDesc = (p.spectrumMode == AudioAnalyzer.SPECTRUM_MODE_WIDE)
                        ? "Profundo · 12 bandas"
                        : "Profundo · 4 bandas";
            } else {
                modeDesc = (p.spectrumMode == AudioAnalyzer.SPECTRUM_MODE_WIDE)
                        ? "Rápido · 12 bandas"
                        : "Rápido · 4 bandas";
            }

            String badgeText;
            if (p.name.endsWith("Rastreador de ritmo")) {
                badgeText = modeDesc + " · Ritmo y ataque";
            } else if (p.name.endsWith("Rastreador melódico")) {
                badgeText = modeDesc + " · Voz y sintes";
            } else if (!p.isBuiltIn) {
                badgeText = modeDesc + " · Personalizado";
            } else {
                badgeText = modeDesc + " · " + ((p.genre != null && !p.genre.isEmpty()) ? p.genre : "Base");
            }

            TextView tvBadge = new TextView(this);
            tvBadge.setText(badgeText);
            tvBadge.setTextColor(legacy ? getColor(R.color.text_secondary) : getColor(R.color.text_muted));
            tvBadge.setTypeface(tfRegular);
            tvBadge.setTextSize(12);
            infoCol.addView(tvBadge);

            row.addView(infoCol);

            if (isActive) {
                TextView tvCheck = new TextView(this);
                tvCheck.setText("✓");
                tvCheck.setTextSize(legacy ? 16 : 15);
                tvCheck.setTypeface(legacy ? android.graphics.Typeface.DEFAULT_BOLD : tfMedium);
                tvCheck.setTextColor(accent);
                tvCheck.setPadding((int) (8 * dp), 0, (int) (4 * dp), 0);
                row.addView(tvCheck);
            }

            if (!p.isBuiltIn) {
                TextView btnDel = new TextView(this);
                btnDel.setText("✕");
                btnDel.setTextSize(13);
                btnDel.setTextColor(legacy ? getColor(R.color.text_secondary) : getColor(R.color.text_muted));
                btnDel.setPadding((int) (8 * dp), (int) (8 * dp), (int) (4 * dp), (int) (8 * dp));
                btnDel.setClickable(true);
                btnDel.setFocusable(true);
                applyButtonFeedback(btnDel);
                btnDel.setOnClickListener(v -> showDeletePresetDialog(p));
                row.addView(btnDel);
            }

            row.setOnClickListener(v -> {
                applyAudioPreset(p);
                dialog.dismiss();
            });

            row.setOnLongClickListener(v -> {
                AudioPresetManager.toggleFavorite(this, p.id);
                row.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                populatePresetPickerList(listContainer, dialog);
                return true;
            });

            listContainer.addView(row);
        }
    }

    private int mSelectedCalibDurationMs = 5000;

    private void showAutoCalibrationDialog() {
        if (isFinishing() || isDestroyed()) return;

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_calib_settings, null);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        boolean legacy = ThemeManager.isLegacyDesign(this);
        int bgColor = ThemeManager.getBackgroundColor(this);
        int cardBg = ThemeManager.getCardBackgroundColor(bgColor, legacy);
        int cardStroke = ThemeManager.getCardStrokeColor(cardBg, legacy);
        int raisedBg = ThemeManager.getRaisedSurfaceColor(bgColor);
        int accent = ThemeManager.getAccentColor(this);
        dialogView.setBackground(legacy
                ? ThemeManager.createCardDrawable(cardBg, cardStroke, 20, this)
                : ThemeManager.createCardDrawable(cardBg, ThemeManager.HAIRLINE_STRONG, 16, this));

        TextView tvCalibTag = dialogView.findViewById(R.id.tv_calib_dialog_tag);
        if (tvCalibTag != null) {
            tvCalibTag.setTextColor(legacy ? accent : getColor(R.color.text_muted));
        }

        View btnClose = dialogView.findViewById(R.id.btn_calib_dialog_close_x);
        if (btnClose != null) {
            btnClose.setOnClickListener(v -> dialog.dismiss());
        }

        // Mode Switcher: Простая vs Глубокая
        TextView btnModeSimple = dialogView.findViewById(R.id.btn_calib_mode_simple);
        TextView btnModeDeep = dialogView.findViewById(R.id.btn_calib_mode_deep);
        View containerSimple = dialogView.findViewById(R.id.container_calib_simple);
        View containerDeep = dialogView.findViewById(R.id.container_calib_deep);
        TextView tvDialogTitle = dialogView.findViewById(R.id.tv_calib_dialog_title);

        final boolean[] isDeepMode = {false};

        // Deep Mode: Duration buttons (30s / 60s)
        TextView btnDeepDur30s = dialogView.findViewById(R.id.btn_deep_dur_30s);
        TextView btnDeepDur60s = dialogView.findViewById(R.id.btn_deep_dur_60s);
        final int[] deepDurMs = {30000};

        Runnable updateDeepDurUI = () -> {
            updatePill(btnDeepDur30s, deepDurMs[0] == 30000);
            updatePill(btnDeepDur60s, deepDurMs[0] == 60000);
        };
        updateDeepDurUI.run();

        if (btnDeepDur30s != null) {
            applyButtonFeedback(btnDeepDur30s);
            btnDeepDur30s.setOnClickListener(v -> {
                deepDurMs[0] = 30000;
                updateDeepDurUI.run();
            });
        }
        if (btnDeepDur60s != null) {
            applyButtonFeedback(btnDeepDur60s);
            btnDeepDur60s.setOnClickListener(v -> {
                deepDurMs[0] = 60000;
                updateDeepDurUI.run();
            });
        }

        // Action button start reference
        View btnStart = dialogView.findViewById(R.id.btn_dialog_start_calib);

        Runnable updateTabsUI = () -> {
            updatePill(btnModeSimple, !isDeepMode[0]);
            updatePill(btnModeDeep, isDeepMode[0]);
            if (containerSimple != null) containerSimple.setVisibility(isDeepMode[0] ? View.GONE : View.VISIBLE);
            if (containerDeep != null) containerDeep.setVisibility(isDeepMode[0] ? View.VISIBLE : View.GONE);
            if (btnStart instanceof TextView) {
                ((TextView) btnStart).setText(isDeepMode[0] ? "Iniciar análisis profundo" : "Iniciar medición");
            }
            if (tvDialogTitle != null) {
                tvDialogTitle.setText(isDeepMode[0] ? "Análisis profundo de 12 bandas" : "Adaptación a la música actual");
            }
        };
        updateTabsUI.run();

        if (btnModeSimple != null) {
            applyButtonFeedback(btnModeSimple);
            btnModeSimple.setOnClickListener(v -> {
                isDeepMode[0] = false;
                updateTabsUI.run();
            });
        }
        if (btnModeDeep != null) {
            applyButtonFeedback(btnModeDeep);
            btnModeDeep.setOnClickListener(v -> {
                isDeepMode[0] = true;
                updateTabsUI.run();
            });
        }

        // Switches for Simple Mode
        ModernSwitch switchGains = dialogView.findViewById(R.id.switch_calib_gains);
        ModernSwitch switchThresh = dialogView.findViewById(R.id.switch_calib_thresholds);
        ModernSwitch switchSens = dialogView.findViewById(R.id.switch_calib_sens);
        ModernSwitch switchLoud = dialogView.findViewById(R.id.switch_calib_loudness);
        ModernSwitch switchDecay = dialogView.findViewById(R.id.switch_calib_decay);
        ModernSwitch switchMinHold = dialogView.findViewById(R.id.switch_calib_min_hold);

        if (switchGains != null) switchGains.setChecked(true);
        if (switchThresh != null) switchThresh.setChecked(mAudioAnalyzer != null && mAudioAnalyzer.isEnableBandThreshold());
        if (switchSens != null) switchSens.setChecked(true);
        if (switchLoud != null) switchLoud.setChecked(mAudioAnalyzer != null && mAudioAnalyzer.isEnableLoudnessGate());
        if (switchDecay != null) switchDecay.setChecked(true);
        if (switchMinHold != null) switchMinHold.setChecked(true);

        View btnCancel = dialogView.findViewById(R.id.btn_dialog_cancel_calib);
        if (btnCancel != null) {
            btnCancel.setBackground(legacy
                    ? ThemeManager.createPillDrawable(0xFF1C202A, 14, this)
                    : ThemeManager.createCardDrawable(raisedBg, ThemeManager.HAIRLINE_SUBTLE, 8, this));
            applyButtonFeedback(btnCancel);
            btnCancel.setOnClickListener(v -> dialog.dismiss());
        }

        if (btnStart != null) {
            btnStart.setBackground(ThemeManager.createPillDrawable(accent, legacy ? 14 : 8, this));
            if (btnStart instanceof TextView) {
                ((TextView) btnStart).setTextColor(ThemeManager.getContrastTextColor(accent));
            }
            applyButtonFeedback(btnStart);
            btnStart.setOnClickListener(v -> {
                dialog.dismiss();
                if (isDeepMode[0]) {
                    startDeepCalibrationProcess(deepDurMs[0], AudioAnalyzer.STYLE_AUTO);
                } else {
                    boolean calibG = (switchGains == null || switchGains.isChecked());
                    boolean calibT = (switchThresh == null || switchThresh.isChecked());
                    boolean calibS = (switchSens == null || switchSens.isChecked());
                    boolean calibL = (switchLoud == null || switchLoud.isChecked());
                    boolean calibD = (switchDecay == null || switchDecay.isChecked());
                    boolean calibMH = (switchMinHold == null || switchMinHold.isChecked());
                    startCalibrationProcess(10000, calibG, calibT, calibS, calibL, calibD, calibMH);
                }
            });
        }

        dialog.show();
    }

    private void startDeepCalibrationProcess(int durationMs, int patternStyleIndex) {
        if (!PulseAudioService.isRunning()) {
            return;
        }

        if (btnAutoCalibrate != null) {
            btnAutoCalibrate.setEnabled(false);
            btnAutoCalibrate.setText("Análisis profundo...");
        }

        AudioAnalyzer.CalibrationCallback cb = new AudioAnalyzer.CalibrationCallback() {
            @Override
            public void onCalibrationProgress(int secondsRemaining) {
                runOnUiThread(() -> {
                    if (btnAutoCalibrate != null) {
                        btnAutoCalibrate.setText("Midiendo · " + secondsRemaining + " s");
                    }
                });
            }

            @Override
            public void onCalibrationStage(int stage, String stageTitle, int secondsRemaining) {
                runOnUiThread(() -> {
                    if (btnAutoCalibrate != null) {
                        btnAutoCalibrate.setText(stageTitle + " · " + secondsRemaining + " s");
                    }
                });
            }

            @Override
            public void onCalibrationComplete() {
                runOnUiThread(() -> {
                    if (mAudioAnalyzer != null) {
                        mAudioAnalyzer.loadSettings(MainActivity.this);
                    }
                    int firstEnabled = 0;
                    if (studioSpectrumVisualizer != null) {
                        studioSpectrumVisualizer.setSpectrumMode(AudioAnalyzer.SPECTRUM_MODE_WIDE);
                        for (int i = 0; i < 12; i++) {
                            boolean en = mAudioAnalyzer.isWideBandEnabled(i);
                            studioSpectrumVisualizer.setBandEnabled(i, true, en);
                            if (en && firstEnabled == 0 && !mAudioAnalyzer.isWideBandEnabled(0)) {
                                firstEnabled = i;
                            }
                        }
                    }
                    mSelectedBandIndex = firstEnabled;
                    mSelectedBandIsWide = true;
                    if (studioSpectrumVisualizer != null) {
                        studioSpectrumVisualizer.setSelectedBand(firstEnabled);
                    }
                    updateStudioSpectrumUI();
                    updateBandGainControls();
                    updateBandPatternButtonsUI();
                    updateEngineControls();
                    updateHoldTimesUI();
                    if (btnAutoCalibrate != null) {
                        btnAutoCalibrate.setEnabled(true);
                        btnAutoCalibrate.setText("Autocalibración");
                    }
                    AudioAnalyzer svcAnalyzer = PulseAudioService.getAnalyzer();
                    String summary = (svcAnalyzer != null) ? svcAnalyzer.getLastDeepCalibSummary() : "";
                    if (summary != null && !summary.isEmpty()) {
                        showInfoBubble(btnAutoCalibrate, "Calibración profunda lista", summary);
                    }
                });
            }
        };

        PulseAudioService.startDeepAutoCalibration(durationMs, patternStyleIndex, cb);
    }

    private void startCalibrationProcess(int durationMs, boolean calibGains, boolean calibThresholds,
                                         boolean calibSens, boolean calibLoudness, boolean calibDecay,
                                         boolean calibMinHold) {
        if (!PulseAudioService.isRunning()) {
            return;
        }

        if (btnAutoCalibrate != null) {
            btnAutoCalibrate.setEnabled(false);
            btnAutoCalibrate.setText("Calibrando...");
        }

        AudioAnalyzer.CalibrationCallback cb = new AudioAnalyzer.CalibrationCallback() {
            @Override
            public void onCalibrationProgress(int secondsRemaining) {
                runOnUiThread(() -> {
                    if (btnAutoCalibrate != null) {
                        btnAutoCalibrate.setText("Midiendo · " + secondsRemaining + " s");
                    }
                });
            }

            @Override
            public void onCalibrationComplete() {
                runOnUiThread(() -> {
                    if (mAudioAnalyzer != null) {
                        mAudioAnalyzer.loadSettings(MainActivity.this);
                        if (studioSpectrumVisualizer != null) {
                            for (int i = 0; i < 4; i++) {
                                studioSpectrumVisualizer.setBandEnabled(i, false, mAudioAnalyzer.isNarrowBandEnabled(i));
                            }
                            for (int i = 0; i < 12; i++) {
                                studioSpectrumVisualizer.setBandEnabled(i, true, mAudioAnalyzer.isWideBandEnabled(i));
                            }
                        }
                    }
                    updateStudioSpectrumUI();
                    updateBandGainControls();
                    updateBandPatternButtonsUI();
                    updateEngineControls();
                    updateHoldTimesUI();
                    if (btnAutoCalibrate != null) {
                        btnAutoCalibrate.setEnabled(true);
                        btnAutoCalibrate.setText("Autocalibración");
                    }
                });
            }
        };

        PulseAudioService.startAutoCalibration(durationMs, calibGains, calibThresholds, calibSens, calibLoudness, calibDecay, calibMinHold, cb);
    }

    private void updateHoldTimesUI() {
        if (mAudioAnalyzer == null) return;
        if (switchGlyphMinTime != null) {
            switchGlyphMinTime.setChecked(mAudioAnalyzer.isEnableMinHoldTime());
        }
        if (containerGlyphMinTime != null) {
            containerGlyphMinTime.setVisibility(mAudioAnalyzer.isEnableMinHoldTime() ? View.VISIBLE : View.GONE);
        }
        if (seekGlyphMinTime != null) {
            int holdMs = mAudioAnalyzer.getMinHoldTimeMs();
            seekGlyphMinTime.setProgress(Math.max(0, Math.min(290, holdMs - 10)));
            if (tvGlyphMinTimeVal != null) {
                tvGlyphMinTimeVal.setText(holdMs + " ms");
            }
        }
        if (switchGlyphMaxTime != null) {
            switchGlyphMaxTime.setChecked(mAudioAnalyzer.isEnableMaxHoldTime());
        }
        if (containerGlyphMaxTime != null) {
            containerGlyphMaxTime.setVisibility(mAudioAnalyzer.isEnableMaxHoldTime() ? View.VISIBLE : View.GONE);
        }
        if (seekGlyphMaxTime != null) {
            int maxMs = mAudioAnalyzer.getMaxHoldTimeMs();
            seekGlyphMaxTime.setProgress(Math.max(0, Math.min(950, maxMs - 50)));
            if (tvGlyphMaxTimeVal != null) {
                tvGlyphMaxTimeVal.setText(maxMs + " ms");
            }
        }
    }

    private void applyAudioPreset(AudioPreset preset) {
        if (preset == null) return;
        mAudioAnalyzer.applyPreset(preset, this);
        mSelectedBandIsWide = (mAudioAnalyzer.getSpectrumMode() == AudioAnalyzer.SPECTRUM_MODE_WIDE);
        int firstEnabled = 0;
        if (mSelectedBandIsWide) {
            for (int i = 0; i < 12; i++) {
                if (mAudioAnalyzer.isWideBandEnabled(i)) {
                    firstEnabled = i;
                    break;
                }
            }
        } else {
            for (int i = 0; i < 4; i++) {
                if (mAudioAnalyzer.isNarrowBandEnabled(i)) {
                    firstEnabled = i;
                    break;
                }
            }
        }
        mSelectedBandIndex = firstEnabled;
        if (studioSpectrumVisualizer != null) {
            if (preset.narrowEnabled != null) {
                for (int i = 0; i < Math.min(4, preset.narrowEnabled.length); i++) {
                    studioSpectrumVisualizer.setBandEnabled(i, false, preset.narrowEnabled[i]);
                }
            }
            if (preset.wideEnabled != null) {
                for (int i = 0; i < Math.min(12, preset.wideEnabled.length); i++) {
                    studioSpectrumVisualizer.setBandEnabled(i, true, preset.wideEnabled[i]);
                }
            }
            studioSpectrumVisualizer.setSelectedBand(firstEnabled);
        }
        if (engineSpectrumVisualizer != null) {
            engineSpectrumVisualizer.setSpectrumMode(mAudioAnalyzer.getSpectrumMode());
            engineSpectrumVisualizer.setBarColor(GlyphColorManager.getUnifiedColor(this));
        }
        updateStudioSpectrumUI();
        updateBandGainControls();
        updateStudioPatternsUI();
        updateEngineControls();
        updatePresetDropdownUI();
        updateHoldTimesUI();
        syncBluetoothDelayUI();
    }

    private void updateAllPresetsUI() {
        updatePresetDropdownUI();
    }

    private void showSavePresetDialog() {
        final EditText input = new EditText(this);
        input.setHint("Nombre del preset");
        input.setTextColor(getColor(R.color.text_white));
        input.setHintTextColor(getColor(R.color.text_muted));
        input.setBackgroundResource(R.drawable.bg_dialog_input);
        int pad = (int) (12 * getResources().getDisplayMetrics().density);
        input.setPadding(pad, pad, pad, pad);

        FrameLayout container = new FrameLayout(this);
        int margin = (int) (16 * getResources().getDisplayMetrics().density);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
        );
        lp.setMargins(margin, margin / 2, margin, margin / 2);
        input.setLayoutParams(lp);
        container.addView(input);

        new AlertDialog.Builder(this)
                .setTitle("Guardar ajustes actuales")
                .setMessage("Se creará un preset con la configuración actual de bandas, sensibilidad, filtros y patrones.")
                .setView(container)
                .setPositiveButton("Guardar", (dialog, which) -> {
                    String name = input.getText().toString().trim();
                    if (name.isEmpty()) {
                        name = "Preset " + (AudioPresetManager.getUserPresets(this).size() + 1);
                    }
                    String id = "user_" + System.currentTimeMillis();
                    AudioPreset newPreset = mAudioAnalyzer.exportCurrentAsPreset(id, name);
                    AudioPresetManager.saveUserPreset(this, newPreset);
                    mPresetTabMode = PRESET_TAB_USER;
                    applyAudioPreset(newPreset);
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void showDeletePresetDialog(AudioPreset preset) {
        new AlertDialog.Builder(this)
                .setTitle("¿Eliminar preset?")
                .setMessage("¿Eliminar el preset personalizado «" + preset.name + "»?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    AudioPresetManager.deleteUserPreset(this, preset.id);
                    if (preset.id.equals(AudioPresetManager.getActivePresetId(this))) {
                        AudioPreset def = AudioPresetManager.createStandartPreset();
                        applyAudioPreset(def);
                    } else {
                        updateAllPresetsUI();
                    }
                    if (mCurrentPresetDialog != null && mCurrentPresetDialog.isShowing()) {
                        LinearLayout listContainer = mCurrentPresetDialog.findViewById(R.id.layout_preset_picker_list);
                        if (listContainer != null) {
                            populatePresetPickerList(listContainer, mCurrentPresetDialog);
                        }
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void exportActivePresetToClipboard() {
        if (mAudioAnalyzer == null) return;
        String activeId = AudioPresetManager.getActivePresetId(this);
        AudioPreset preset = AudioPresetManager.getPresetById(this, activeId);
        if (preset == null) {
            preset = mAudioAnalyzer.exportCurrentAsPreset("custom_" + System.currentTimeMillis(), "Preset actual");
        } else if (!preset.isBuiltIn) {
            preset = mAudioAnalyzer.exportCurrentAsPreset(preset.id, preset.name);
        }
        String json = AudioPresetManager.exportPresetToJson(preset);
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            ClipData clip = ClipData.newPlainText("PulseLight Preset", json);
            clipboard.setPrimaryClip(clip);
        }
    }

    private void showImportPresetDialog() {
        String clipText = "";
        try {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null && clipboard.hasPrimaryClip() && clipboard.getPrimaryClip().getItemCount() > 0) {
                CharSequence text = clipboard.getPrimaryClip().getItemAt(0).getText();
                if (text != null && text.toString().trim().startsWith("{")) {
                    clipText = text.toString().trim();
                }
            }
        } catch (Throwable ignored) {}

        final EditText et = new EditText(this);
        et.setHint("Pega el código JSON del preset");
        et.setText(clipText);
        et.setTextColor(getColor(R.color.text_white));
        et.setHintTextColor(getColor(R.color.text_muted));
        et.setTextSize(12);
        et.setMinLines(4);
        et.setMaxLines(10);
        et.setGravity(Gravity.TOP | Gravity.START);
        et.setBackgroundResource(R.drawable.bg_dialog_input);
        int pad = (int) (12 * getResources().getDisplayMetrics().density);
        et.setPadding(pad, pad, pad, pad);

        FrameLayout container = new FrameLayout(this);
        int margin = (int) (16 * getResources().getDisplayMetrics().density);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
        );
        lp.setMargins(margin, margin / 2, margin, margin / 2);
        et.setLayoutParams(lp);
        container.addView(et);

        new AlertDialog.Builder(this)
                .setTitle("Importar preset")
                .setMessage("Pega la configuración JSON del preset:")
                .setView(container)
                .setPositiveButton("Importar", (dialog, which) -> {
                    String input = et.getText().toString().trim();
                    if (input.isEmpty()) {
                        return;
                    }
                    AudioPreset imported = AudioPresetManager.importPresetFromJson(MainActivity.this, input);
                    if (imported != null) {
                        mPresetTabMode = PRESET_TAB_USER;
                        applyAudioPreset(imported);
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void updateEngineControls() {
        if (mAudioAnalyzer == null) return;
        mAudioAnalyzer.loadSettings(this);

        boolean isEngineOn = PulseAudioService.isEngineEnabled();
        mIsUpdatingEngineUI = true;
        if (switchAudioEngine != null) {
            switchAudioEngine.setChecked(isEngineOn);
        }
        mIsUpdatingEngineUI = false;

        if (tvEngineStatusDesc != null) {
            if (isEngineOn) {
                tvEngineStatusDesc.setText("Motor de audio activo · sonido del sistema");
                tvEngineStatusDesc.setTextColor(ThemeManager.isLegacyDesign(this)
                        ? ThemeManager.getAccentColor(this)
                        : getColor(R.color.text_white));
            } else {
                tvEngineStatusDesc.setText("Motor de audio desactivado");
                tvEngineStatusDesc.setTextColor(getColor(R.color.text_muted));
            }
        }

        if (engineSpectrumVisualizer != null) {
            engineSpectrumVisualizer.setSpectrumMode(mAudioAnalyzer.getSpectrumMode());
            engineSpectrumVisualizer.setBarColor(ThemeManager.getAccentColor(this));
        }

        updatePresetDropdownUI();

        // Update Sliders
        float sens = mAudioAnalyzer.getSensitivity();
        int sensProgress = Math.round(((sens - 0.80f) / 1.40f) * 100.0f);
        if (seekSensitivity != null) {
            seekSensitivity.setProgress(Math.max(0, Math.min(100, sensProgress)));
        }
        if (tvSensitivityValue != null) {
            tvSensitivityValue.setText(String.format(java.util.Locale.US, "%.2fx", sens));
        }

        int decay = mAudioAnalyzer.getDecayMs();
        int decayProgress = decay - 40;
        if (seekDecay != null) {
            seekDecay.setProgress(Math.max(0, Math.min(260, decayProgress)));
        }
        if (tvDecayValue != null) {
            tvDecayValue.setText(decay + " ms");
        }


        if (switchEngineBandThreshold != null) {
            switchEngineBandThreshold.setChecked(mAudioAnalyzer.isEnableBandThreshold());
        }

        if (seekLoudnessGate != null) {
            float lg = mAudioAnalyzer.getLoudnessGateThreshold();
            seekLoudnessGate.setProgress(Math.round(lg * 100.0f));
            if (tvLoudnessGateVal != null) {
                tvLoudnessGateVal.setText(Math.round(lg * 100.0f) + "%");
            }
        }
        if (switchFilterLoudness != null) {
            switchFilterLoudness.setChecked(mAudioAnalyzer.isEnableLoudnessGate());
            if (containerLoudnessSlider != null) {
                containerLoudnessSlider.setVisibility(mAudioAnalyzer.isEnableLoudnessGate() ? View.VISIBLE : View.GONE);
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_MEDIA_PROJECTION) {
            if (resultCode == RESULT_OK && data != null) {
                PulseAudioService.startSystemAudioEngine(this, resultCode, data);
                mIsUpdatingEngineUI = true;
                if (switchAudioEngine != null) {
                    switchAudioEngine.setChecked(true);
                }
                mIsUpdatingEngineUI = false;
                if (tvEngineStatusDesc != null) {
                    tvEngineStatusDesc.setText("Motor de audio activo · sonido del sistema");
                    tvEngineStatusDesc.setTextColor(ThemeManager.isLegacyDesign(this)
                            ? ThemeManager.getAccentColor(this)
                            : getColor(R.color.text_white));
                }
            } else {
                mIsUpdatingEngineUI = true;
                if (switchAudioEngine != null) {
                    switchAudioEngine.setChecked(false);
                }
                mIsUpdatingEngineUI = false;
                AudioAnalyzer.setEngineEnabled(this, false);
            }
        }
    }
}

