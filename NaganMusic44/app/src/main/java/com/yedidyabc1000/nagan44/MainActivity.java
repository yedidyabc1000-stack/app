package com.yedidyabc1000.nagan44;

import android.Manifest;
import android.app.Activity;
import android.app.PendingIntent;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.database.ContentObserver;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.Path;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.ClipDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.StateListDrawable;
import android.util.Log;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.MediaMetadataRetriever;
import android.media.RemoteControlClient;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.SystemClock;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.SeekBar;
import android.widget.ProgressBar;
import android.widget.EditText;
import android.widget.ScrollView;
import android.widget.TextView;
import android.text.Editable;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.TextWatcher;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FileInputStream;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.InputStreamReader;
import java.io.RandomAccessFile;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Calendar;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONException;

/**
 * A small, keyboard-first music player designed for Android 4.4 devices.
 * It intentionally uses platform widgets only (no AndroidX/AppCompat).
 */
public class MainActivity extends Activity implements MediaPlayer.OnPreparedListener,
        MediaPlayer.OnCompletionListener, MediaPlayer.OnErrorListener {

    private static final int REQUEST_STORAGE = 410;
    private static final int TAB_SONGS = 0;
    private static final int TAB_ARTISTS = 1;
    private static final int TAB_ALBUMS = 2;
    private static final int TAB_PLAYLISTS = 3;
    private static final int TAB_NOW_PLAYING = 4;
    private static final int TAB_MIXES = 5;
    private static final int MIX_ACTION_BASE = 100;
    private static final int MIX_HAPPY = 101;
    private static final int MIX_SAD = 102;
    private static final int MIX_THOUGHTFUL = 103;
    private static final int MIX_RELAXED = 104;
    private static final int MIX_ENERGETIC = 105;
    private static final int MIX_DRAMATIC = 106;
    private static final int MIX_SUPER = 107;
    private static final int SUPER_MIX_MIN_TRACKS = 10;
    private static final int SUPER_MIX_MIN_PLAYS = 30;
    private static final long MIN_COUNTED_PLAY_MS = 60000L;
    private static final long STATS_PERSIST_INTERVAL_MS = 10000L;
    private static final long CROSSFADE_MAX_MS = 4000L;
    private static final int REQUEST_IMPORT_PLAYLIST = 411;
    private static final int REQUEST_EXPORT_BACKUP = 412;
    private static final int REQUEST_IMPORT_BACKUP = 413;
    private static final int REQUEST_EXPORT_CRASH_LOG = 414;
    private static final String PLAYBACK_QUEUE_KEY = "playback_queue_v1";
    private static final String PLAYBACK_QUEUE_INDEX_KEY = "playback_queue_index_v1";
    private static final String PLAYBACK_FORCED_NEXT_KEY = "playback_forced_next_v1";
    private static final String PLAYBACK_CROSSFADE_QUEUE_KEY = "playback_crossfade_queue_v1";
    private static final String LAST_SONG_ID_KEY = "last_song_id";
    private static final String RECENT_SONG_IDS_KEY = "recent_song_ids_v1";
    private static final long LONG_TRACK_RESUME_THRESHOLD_MS = 20L * 60L * 1000L;
    private static final int CUSTOM_PLAYLIST_BASE = 1000;
    private static final int PLAYLIST_FAVORITES = 4;
    private static final int PLAYLIST_YOUR_STYLE = 5;
    private static final int MIN_HIGH_RATING = 4;
    private static final int YOUR_STYLE_MIN_ARTIST_SCORE = 4;
    private static final int YOUR_STYLE_MAX_SONGS = 35;
    private int COLOR_DARK = 0xff252525;
    private int COLOR_BAR = 0xff383838;
    private int COLOR_ACCENT = 0xff00b9cc;
    private int COLOR_BG = 0xffcfd3d7;
    private int COLOR_ROW = 0xffe1e4e7;
    private int COLOR_TEXT = 0xff202020;
    private int COLOR_SUB = 0xff777777;
    private static final String PREFS = "nagan_player_stats";
    private static final String NIGHT_MODE_KEY = "night_mode_enabled";
    private static final String GREEN_THEME_INITIALIZED_KEY = "green_dark_theme_initialized_v1";
    private static final String LIBRARY_CACHE_KEY = "library_cache_v4";
    private static final String LIBRARY_CACHE_FILE_NAME = "library-cache-v1.bin";
    private static final int LIBRARY_CACHE_FILE_MAGIC = 0x4e47434c;
    private static final int LIBRARY_CACHE_FILE_VERSION = 1;
    private static final String LIBRARY_SONG_COUNT_KEY = "library_song_count";
    private static final String LIBRARY_ARTIST_COUNT_KEY = "library_artist_count";
    private static final String LIBRARY_ALBUM_COUNT_KEY = "library_album_count";
    private static final int MOOD_TAG_READER_VERSION = 2;
    private static final int MAX_ARTWORK_SIZE = 1200;
    private static final String TAG = "NaganMusic44";
    static final String ACTION_APP_MEDIA_BUTTON = "com.yedidyabc1000.nagan44.ACTION_MEDIA_BUTTON";
    static final String EXTRA_MEDIA_KEY_CODE = "media_key_code";
    private int COLOR_FOCUS = 0xffb7d2d6;
    private int COLOR_FOCUS_PRESSED = 0xff9dbfc4;

    private final ArrayList<Song> allSongs = new ArrayList<Song>();
    private final ArrayList<Song> queue = new ArrayList<Song>();
    private final ArrayList<UserPlaylist> customPlaylists = new ArrayList<UserPlaylist>();
    private HashMap<Integer, ArrayList<Song>> moodMixIndex = new HashMap<Integer, ArrayList<Song>>();
    private boolean moodTagScanRunning = false;
    private int moodTagScanToken = 0;
    private final Handler handler = new Handler();
    private final Random random = new Random();
    // Artwork decoding can be memory-heavy; serialize it so rapid skips cannot
    // create many concurrent full-resolution bitmap decoders on Android 4.4.
    private final ThreadPoolExecutor artworkExecutor = new ThreadPoolExecutor(1, 1,
            0L, TimeUnit.MILLISECONDS, new LinkedBlockingQueue<Runnable>());
    private Future<?> pendingArtworkTask;
    private Thread.UncaughtExceptionHandler previousCrashHandler;
    private boolean crashPromptScheduled = false;
    private View volumePopup;
    private VolumeMeterView volumeMeter;
    private final Runnable hideVolumePopupRunnable = new Runnable() {
        @Override public void run() {
            if (volumePopup == null) return;
            volumePopup.animate().translationX(dp(86)).alpha(0f).setDuration(180L)
                    .withEndAction(new Runnable() {
                        @Override public void run() {
                            if (volumePopup != null) volumePopup.setVisibility(View.GONE);
                        }
                    }).start();
        }
    };
    private volatile int scanAddedCount = 0;
    private volatile int scanUpdatedCount = 0;
    private volatile int scanRemovedCount = 0;
    private volatile boolean lastScanWasFull = false;
    private volatile int artworkRequestToken = 0;
    private int playbackGeneration = 0;
    private final HashMap<Integer, ArrayList<Entry>> browserEntriesCache = new HashMap<Integer, ArrayList<Entry>>();
    private final android.util.LruCache<Long, Bitmap> artworkCache = new android.util.LruCache<Long, Bitmap>(12 * 1024 * 1024) {
        @Override protected int sizeOf(Long key, Bitmap bitmap) { return bitmap == null ? 0 : bitmap.getByteCount(); }
    };
    private int libraryRevision = 0;
    private int tabLoadToken = 0;

    private MediaPlayer player;
    private AudioManager audioManager;
    private RemoteControlClient remoteControlClient;
    private boolean audioFocusGranted = false;
    private boolean resumeAfterTransientFocusLoss = false;
    private final AudioManager.OnAudioFocusChangeListener audioFocusListener =
            new AudioManager.OnAudioFocusChangeListener() {
        @Override public void onAudioFocusChange(int focusChange) {
            switch (focusChange) {
                case AudioManager.AUDIOFOCUS_GAIN:
                    audioFocusGranted = true;
                    if (player != null && playerPrepared) {
                        try { player.setVolume(1f, 1f); } catch (IllegalStateException ignored) { }
                    }
                    if (resumeAfterTransientFocusLoss && playerPrepared && player != null) {
                        resumeAfterTransientFocusLoss = false;
                        try {
                            player.start();
                            if (crossfadeActive && nextPlayer != null && nextPlayerPrepared) nextPlayer.start();
                        } catch (IllegalStateException error) {
                            Log.w(TAG, "Could not resume after temporary audio focus loss", error);
                        }
                        updatePlayerButtons();
                    }
                    break;
                case AudioManager.AUDIOFOCUS_LOSS_TRANSIENT:
                    resumeAfterTransientFocusLoss = isPlaying();
                    pauseForAudioFocusLoss();
                    audioFocusGranted = false;
                    break;
                case AudioManager.AUDIOFOCUS_LOSS:
                    resumeAfterTransientFocusLoss = false;
                    pauseForAudioFocusLoss();
                    audioFocusGranted = false;
                    break;
                case AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK:
                    try { if (player != null && isPlaying()) player.setVolume(0.25f, 0.25f); }
                    catch (IllegalStateException ignored) { }
                    break;
            }
        }
    };
    private ComponentName mediaButtonReceiverComponent;
    private PendingIntent mediaButtonPendingIntent;
    private BroadcastReceiver mediaCommandReceiver;
    private Bitmap remoteArtworkBitmap;
    private final HashSet<Long> failedTrackIds = new HashSet<Long>();
    private MediaPlayer nextPlayer;
    private Song nextSong;
    private int nextQueueIndex = -1;
    private boolean nextPlayerPrepared = false;
    private boolean nextTrackUsesUri = true;
    private boolean crossfadeEnabledForQueue = false;
    private boolean crossfadeActive = false;
    private long crossfadeDurationMs = CROSSFADE_MAX_MS;
    private long crossfadeElapsedMs = 0L;
    private long crossfadeLastTickRealtime = 0L;
    private long currentTrackListenMs = 0L;
    private long currentTrackUnpersistedMs = 0L;
    private long lastListenSampleRealtime = 0L;
    private boolean currentTrackCounted = false;
    private Song currentSong;
    private int queueIndex = -1;
    private long forcedNextSongId = -1L;
    private int activeTab = TAB_SONGS;
    private int lastContentTab = TAB_SONGS;
    private int repeatMode = 0; // 0=off, 1=all, 2=one
    private boolean shuffle = false;
    private boolean loading = false;
    private boolean backupOperationRunning = false;
    private boolean showingNowPlaying = false;
    private boolean showingSettings = false;
    private boolean showingStatistics = false;
    private int statisticsPeriod = 2; // 0=week, 1=month, 2=all time
    private boolean ratingModeActive = false;
    private boolean ratingArtistsMode = false;
    private final ArrayList<Song> quickSongRatingQueue = new ArrayList<Song>();
    private final ArrayList<String> quickArtistRatingQueue = new ArrayList<String>();
    private final HashMap<String, Song> quickArtistRatingRepresentatives = new HashMap<String, Song>();
    private int quickRatingPosition = 0;
    private boolean softLeftKeyConsumed = false;
    private long lastResumeSaveRealtime = 0L;
    private int detailLevel = 0;
    private String detailTitle = "";
    private int selectedPosition = 0;
    private boolean nightMode = false;
    private int cachedSongCount = -1;
    private int cachedArtistCount = -1;
    private int cachedAlbumCount = -1;
    private long mediaObserverIgnoreUntil = 0L;
    private final ArrayList<BrowserNavigationState> navigationStack =
            new ArrayList<BrowserNavigationState>();

    private LinearLayout root;
    private LinearLayout toolbar;
    private TextView toolbarTitle;
    private TextView toolbarBack;
    private HorizontalScrollView tabsScroll;
    private LinearLayout tabsRow;
    private ListView listView;
    private LinearLayout miniPlayer;
    private ImageView miniArtwork;
    private FrameLayout browserBannerView;
    private Song browserBannerSong;
    private String browserBannerKind;
    private int browserBannerRequestToken = 0;
    private final java.util.Set<Long> thumbnailRequests =
            Collections.synchronizedSet(new HashSet<Long>());
    private final HashMap<Long, ArrayList<java.lang.ref.WeakReference<ImageView>>> thumbnailWaiters =
            new HashMap<Long, ArrayList<java.lang.ref.WeakReference<ImageView>>>();
    private Bitmap miniArtworkTintSource;
    private ScrollView homeScrollView;
    private ScrollView statisticsScrollView;
    private FrameLayout miniProgressTrack;
    private View miniProgressFill;
    private int homeScrollPosition = 0;
    private Bitmap currentBlurredArtwork;
    private final android.util.LruCache<Long, Bitmap> thumbnailCache =
            new android.util.LruCache<Long, Bitmap>(2 * 1024 * 1024) {
        @Override protected int sizeOf(Long key, Bitmap bitmap) {
            return bitmap == null ? 0 : bitmap.getByteCount();
        }
    };
    private TextView miniTitle;
    private TextView miniSubtitle;
    private ImageButton miniPlay;
    private BrowserAdapter adapter;
    private ArrayList<Entry> visibleEntries = new ArrayList<Entry>();

    private LinearLayout nowPlayingRoot;
    private ImageView nowArt;
    private TextView nowTitle;
    private TextView nowArtist;
    private TextView elapsedText;
    private TextView durationText;
    private SeekBar seekBar;
    private TransportButton nowPlayButton;
    private TextView shuffleButton;
    private TextView repeatButton;
    private boolean userSeeking = false;
    private int seekDirection = 0;
    private int heldSeekPosition = 0;
    private int heldSeekDuration = 0;
    private boolean playerPrepared = false;
    private boolean activeTrackUsesUri = true;
    private boolean playbackFallbackAttempted = false;
    private final Runnable heldSeekRunnable = new Runnable() {
        @Override public void run() {
            if (seekDirection == 0 || player == null || !playerPrepared) return;
            try {
                heldSeekPosition = Math.max(0, Math.min(heldSeekDuration,
                        heldSeekPosition + seekDirection * 2500));
                cancelCrossfadeForSeek();
                player.seekTo(heldSeekPosition);
                if (seekBar != null) updateSeekBarTimeline(heldSeekPosition, heldSeekDuration);
                if (elapsedText != null) elapsedText.setText(formatTime(heldSeekPosition));
            } catch (IllegalStateException ignored) { }
            if (seekDirection != 0) handler.postDelayed(this, 450L);
        }
    };
    private ContentObserver mediaObserver;
    private final Runnable scanChangedMedia = new Runnable() {
        @Override public void run() {
            if (isFinishing() || !hasStoragePermission()) return;
            detailLevel = 0;
            navigationStack.clear();
            loadLibraryAsync(false);
        }
    };

    private final Runnable crossfadeRunnable = new Runnable() {
        @Override public void run() {
            if (!crossfadeActive || player == null || nextPlayer == null) return;
            long now = SystemClock.elapsedRealtime();
            if (isMediaPlayerPlaying(player) && isMediaPlayerPlaying(nextPlayer)) {
                if (crossfadeLastTickRealtime > 0L) {
                    long delta = now - crossfadeLastTickRealtime;
                    if (delta > 0L) crossfadeElapsedMs += Math.min(150L, delta);
                }
            }
            crossfadeLastTickRealtime = now;
            float fraction = crossfadeDurationMs <= 0L ? 1f
                    : Math.min(1f, crossfadeElapsedMs / (float) crossfadeDurationMs);
            double angle = fraction * Math.PI / 2.0;
            try {
                float oldVolume = (float) Math.cos(angle);
                float newVolume = (float) Math.sin(angle);
                player.setVolume(oldVolume, oldVolume);
                nextPlayer.setVolume(newVolume, newVolume);
            } catch (IllegalStateException error) {
                Log.w(TAG, "Crossfade volume update failed", error);
                cancelPreloadedPlayer();
                return;
            }
            if (fraction >= 1f) finishCrossfade();
            else handler.postDelayed(this, 50L);
        }
    };

    private final Runnable progressRunnable = new Runnable() {
        @Override public void run() {
            // Read from one stable player instance. Rapid track changes can replace
            // the global player between UI ticks on older Android 4.4 devices.
            final MediaPlayer tickPlayer = player;
            if (tickPlayer != null && playerPrepared) {
                int position = 0;
                int duration = 0;
                boolean valid = false;
                try {
                    if (tickPlayer.isPlaying()) {
                        position = tickPlayer.getCurrentPosition();
                        duration = tickPlayer.getDuration();
                        valid = true;
                    }
                } catch (RuntimeException error) {
                    Log.w(TAG, "Playback timeline tick failed", error);
                }
                if (tickPlayer == player && playerPrepared && valid) {
                    updateListenTracker();
                    if (SystemClock.elapsedRealtime() - lastResumeSaveRealtime >= 8000L) {
                        persistCurrentTrackPosition(tickPlayer, position, duration);
                        lastResumeSaveRealtime = SystemClock.elapsedRealtime();
                    }
                    if (seekBar != null && !userSeeking) updateSeekBarTimeline(position, duration);
                    if (elapsedText != null) elapsedText.setText(formatTime(position));
                    if (durationText != null) durationText.setText(formatTime(duration));
                    beginCrossfadeIfNeeded(position, duration);
                    updateRemotePlaybackState();
                } else if (tickPlayer != player) {
                    lastListenSampleRealtime = 0L;
                }
            } else {
                lastListenSampleRealtime = 0L;
            }
            updateMiniPlayerProgress();
            handler.postDelayed(this, 500);
        }
    };

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        installCrashReportHandler();
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        setVolumeControlStream(AudioManager.STREAM_MUSIC);
        android.content.SharedPreferences themePreferences = getSharedPreferences(PREFS, MODE_PRIVATE);
        if (!themePreferences.getBoolean(GREEN_THEME_INITIALIZED_KEY, false)) {
            nightMode = true;
            themePreferences.edit()
                    .putBoolean(NIGHT_MODE_KEY, true)
                    .putBoolean(GREEN_THEME_INITIALIZED_KEY, true)
                    .apply();
        } else {
            nightMode = themePreferences.getBoolean(NIGHT_MODE_KEY, true);
        }
        cachedSongCount = getSharedPreferences(PREFS, MODE_PRIVATE).getInt(LIBRARY_SONG_COUNT_KEY, -1);
        cachedArtistCount = getSharedPreferences(PREFS, MODE_PRIVATE).getInt(LIBRARY_ARTIST_COUNT_KEY, -1);
        cachedAlbumCount = getSharedPreferences(PREFS, MODE_PRIVATE).getInt(LIBRARY_ALBUM_COUNT_KEY, -1);
        applyThemePalette();
        registerMediaControls();
        handler.post(progressRunnable);
        loadUserPlaylists();
        if (hasStoragePermission()) {
            // Render the home shell immediately; cached library parsing happens off the UI thread.
            loading = true;
            renderBrowser();
            final int startupToken = nextLibraryLoadToken();
            Thread cacheWorker = new Thread(new Runnable() {
                @Override public void run() {
                    final ArrayList<Song> cachedSongs = readLibraryCache();
                    final HashMap<Integer, ArrayList<Entry>> preparedEntries = cachedSongs.size() == 0
                            ? new HashMap<Integer, ArrayList<Entry>>() : prepareBaseBrowserEntries(cachedSongs);
                    handler.post(new Runnable() {
                        @Override public void run() {
                            if (isFinishing() || !isCurrentLibraryLoad(startupToken)) return;
                            if (cachedSongs.size() > 0) {
                                reconcileLibrary(cachedSongs);
                                browserEntriesCache.putAll(preparedEntries);
                                updateCachedLibraryCounts(preparedEntries, cachedSongs.size());
                                loading = false;
                                renderAfterLibraryLoad();
                                // Show the cached library immediately, then reconcile changes
                                // made while the app was closed without rereading unchanged tags.
                                loadLibraryAsync(false, false);
                            } else {
                                // Keep the home screen visible while the first full scan runs.
                                loadLibraryAsync(false);
                            }
                        }
                    });
                }
            }, "nagan-cache-startup");
            cacheWorker.setPriority(Thread.NORM_PRIORITY);
            cacheWorker.start();
        } else {
            renderPermissionScreen();
        }
        scheduleCrashReportPrompt();
    }


    private void registerMediaControls() {
        mediaCommandReceiver = new BroadcastReceiver() {
            @Override public void onReceive(Context context, Intent intent) {
                if (intent == null || !ACTION_APP_MEDIA_BUTTON.equals(intent.getAction())) return;
                int keyCode = intent.getIntExtra(EXTRA_MEDIA_KEY_CODE, -1);
                switch (keyCode) {
                    case KeyEvent.KEYCODE_MEDIA_PLAY:
                        if (!isPlaying()) togglePlayback();
                        break;
                    case KeyEvent.KEYCODE_MEDIA_PAUSE:
                    case KeyEvent.KEYCODE_MEDIA_STOP:
                        if (isPlaying() && player != null) {
                            try { player.pause(); } catch (IllegalStateException ignored) { }
                            updatePlayerButtons();
                        }
                        break;
                    case KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE:
                    case KeyEvent.KEYCODE_HEADSETHOOK:
                        togglePlayback();
                        break;
                    case KeyEvent.KEYCODE_MEDIA_NEXT:
                        playNext(true);
                        break;
                    case KeyEvent.KEYCODE_MEDIA_PREVIOUS:
                        playPrevious();
                        break;
                }
            }
        };
        try {
            registerReceiver(mediaCommandReceiver, new android.content.IntentFilter(ACTION_APP_MEDIA_BUTTON));
        } catch (RuntimeException error) {
            Log.w(TAG, "Could not register media command receiver", error);
            mediaCommandReceiver = null;
        }

        try {
            audioManager = (AudioManager) getSystemService(AUDIO_SERVICE);
            if (audioManager == null) return;
            mediaButtonReceiverComponent = new ComponentName(this, MediaButtonReceiver.class);
            Intent mediaButtonIntent = new Intent(Intent.ACTION_MEDIA_BUTTON);
            mediaButtonIntent.setComponent(mediaButtonReceiverComponent);
            mediaButtonPendingIntent = PendingIntent.getBroadcast(this, 0, mediaButtonIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT);
            audioManager.registerMediaButtonEventReceiver(mediaButtonReceiverComponent);
            remoteControlClient = new RemoteControlClient(mediaButtonPendingIntent);
            remoteControlClient.setTransportControlFlags(
                    RemoteControlClient.FLAG_KEY_MEDIA_PLAY
                    | RemoteControlClient.FLAG_KEY_MEDIA_PAUSE
                    | RemoteControlClient.FLAG_KEY_MEDIA_PLAY_PAUSE
                    | RemoteControlClient.FLAG_KEY_MEDIA_NEXT
                    | RemoteControlClient.FLAG_KEY_MEDIA_PREVIOUS
                    | RemoteControlClient.FLAG_KEY_MEDIA_STOP
                    | RemoteControlClient.FLAG_KEY_MEDIA_POSITION_UPDATE);
            remoteControlClient.setOnGetPlaybackPositionListener(
                    new RemoteControlClient.OnGetPlaybackPositionListener() {
                @Override public long onGetPlaybackPosition() {
                    return playerPrepared ? safePosition() : -1L;
                }
            });
            remoteControlClient.setPlaybackPositionUpdateListener(
                    new RemoteControlClient.OnPlaybackPositionUpdateListener() {
                @Override public void onPlaybackPositionUpdate(long newPositionMs) {
                    seekToAbsolute((int) Math.max(0L, Math.min(Integer.MAX_VALUE, newPositionMs)));
                }
            });
            audioManager.registerRemoteControlClient(remoteControlClient);
            updateRemoteMetadata(null);
            updateRemotePlaybackState();
        } catch (RuntimeException error) {
            Log.w(TAG, "Could not register Android remote media controls", error);
            remoteControlClient = null;
        }
    }

    private void unregisterMediaControls() {
        if (remoteControlClient != null) {
            try { remoteControlClient.setPlaybackState(RemoteControlClient.PLAYSTATE_STOPPED); }
            catch (RuntimeException ignored) { }
            if (audioManager != null) {
                try { audioManager.unregisterRemoteControlClient(remoteControlClient); }
                catch (RuntimeException ignored) { }
            }
            remoteControlClient = null;
        }
        if (audioManager != null && mediaButtonReceiverComponent != null) {
            try { audioManager.unregisterMediaButtonEventReceiver(mediaButtonReceiverComponent); }
            catch (RuntimeException ignored) { }
        }
        if (mediaCommandReceiver != null) {
            try { unregisterReceiver(mediaCommandReceiver); } catch (RuntimeException ignored) { }
            mediaCommandReceiver = null;
        }
        mediaButtonPendingIntent = null;
        mediaButtonReceiverComponent = null;
        remoteArtworkBitmap = null;
    }


    private boolean requestPlaybackAudioFocus() {
        if (audioManager == null) audioManager = (AudioManager) getSystemService(AUDIO_SERVICE);
        if (audioManager == null) return false;
        try {
            int result = audioManager.requestAudioFocus(audioFocusListener,
                    AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN);
            audioFocusGranted = result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
            return audioFocusGranted;
        } catch (RuntimeException error) {
            Log.w(TAG, "Audio focus request failed", error);
            audioFocusGranted = false;
            return false;
        }
    }

    private void pauseForAudioFocusLoss() {
        try { if (player != null && playerPrepared && player.isPlaying()) player.pause(); }
        catch (IllegalStateException ignored) { }
        try { if (nextPlayer != null && nextPlayerPrepared && nextPlayer.isPlaying()) nextPlayer.pause(); }
        catch (IllegalStateException ignored) { }
        updatePlayerButtons();
    }

    private void abandonPlaybackAudioFocus() {
        resumeAfterTransientFocusLoss = false;
        if (audioManager != null && audioFocusGranted) {
            try { audioManager.abandonAudioFocus(audioFocusListener); }
            catch (RuntimeException ignored) { }
        }
        audioFocusGranted = false;
    }

    private void updateRemotePlaybackState() {
        if (remoteControlClient == null) return;
        try {
            boolean playing = isPlaying();
            int state = player == null ? RemoteControlClient.PLAYSTATE_STOPPED
                    : (playing ? RemoteControlClient.PLAYSTATE_PLAYING : RemoteControlClient.PLAYSTATE_PAUSED);
            remoteControlClient.setPlaybackState(state, playerPrepared ? safePosition() : -1L,
                    playing ? 1.0f : 0.0f);
        } catch (RuntimeException error) {
            Log.d(TAG, "Could not update remote playback state", error);
        }
    }

    private void updateRemoteMetadata(Bitmap artwork) {
        if (remoteControlClient == null) return;
        try {
            RemoteControlClient.MetadataEditor editor = remoteControlClient.editMetadata(true);
            Song song = currentSong;
            if (song != null) {
                editor.putString(MediaMetadataRetriever.METADATA_KEY_TITLE, displaySongTitle(song.title));
                editor.putString(MediaMetadataRetriever.METADATA_KEY_ARTIST, clean(song.artist, "אמן לא ידוע"));
                editor.putString(MediaMetadataRetriever.METADATA_KEY_ALBUM, clean(song.album, ""));
                editor.putLong(MediaMetadataRetriever.METADATA_KEY_DURATION, Math.max(0L, song.duration));
            } else {
                editor.putString(MediaMetadataRetriever.METADATA_KEY_TITLE, "נגן מוזיקה");
                editor.putString(MediaMetadataRetriever.METADATA_KEY_ARTIST, "");
                editor.putString(MediaMetadataRetriever.METADATA_KEY_ALBUM, "");
                editor.putLong(MediaMetadataRetriever.METADATA_KEY_DURATION, 0L);
            }
            if (artwork != null && !artwork.isRecycled()) {
                int largest = Math.max(artwork.getWidth(), artwork.getHeight());
                if (largest > 512) {
                    float scale = 512f / largest;
                    remoteArtworkBitmap = Bitmap.createScaledBitmap(artwork,
                            Math.max(1, Math.round(artwork.getWidth() * scale)),
                            Math.max(1, Math.round(artwork.getHeight() * scale)), true);
                } else {
                    remoteArtworkBitmap = artwork;
                }
            } else {
                remoteArtworkBitmap = null;
            }
            editor.putBitmap(RemoteControlClient.MetadataEditor.BITMAP_KEY_ARTWORK, remoteArtworkBitmap);
            editor.apply();
        } catch (OutOfMemoryError memoryError) {
            Log.w(TAG, "Not enough memory for remote artwork metadata", memoryError);
            remoteArtworkBitmap = null;
        } catch (RuntimeException error) {
            Log.d(TAG, "Could not update lock-screen metadata", error);
        }
    }

    private boolean hasStoragePermission() {
        return Build.VERSION.SDK_INT < 23 || checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void requestStoragePermission() {
        if (Build.VERSION.SDK_INT >= 23) {
            requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, REQUEST_STORAGE);
        }
    }

    private void renderPermissionScreen() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(dp(16), dp(16), dp(16), dp(16));
        root.setBackgroundColor(COLOR_BG);
        TextView title = text("נגן מוזיקה", 21, COLOR_TEXT, true);
        TextView help = text("כדי להציג ולהשמיע את השירים במכשיר, יש לאפשר גישה לקובצי המוזיקה.", 15, COLOR_SUB, false);
        help.setGravity(Gravity.CENTER);
        help.setPadding(0, dp(12), 0, dp(16));
        TextView button = text("אישור גישה", 16, 0xffffffff, true);
        button.setGravity(Gravity.CENTER);
        button.setBackground(roundRect(COLOR_ACCENT, 6));
        button.setPadding(dp(20), dp(10), dp(20), dp(10));
        button.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { requestStoragePermission(); }
        });
        root.addView(title, new LinearLayout.LayoutParams(-1, -2));
        root.addView(help, new LinearLayout.LayoutParams(-1, -2));
        root.addView(button, new LinearLayout.LayoutParams(-2, -2));
        setMainContentView(root);
    }

    @Override protected void onResume() {
        super.onResume();
        if (hasStoragePermission()) registerMediaObserver();
    }

    @Override protected void onPause() {
        persistQueueState();
        if (player != null && playerPrepared) {
            if (isPlaying()) updateListenTracker();
            persistCurrentTrackListenDuration();
            persistCurrentTrackPosition(player,safePosition(),safeDuration());
        }
        seekDirection=0;
        handler.removeCallbacks(heldSeekRunnable);
        super.onPause();
    }

    private void registerMediaObserver() {
        if (mediaObserver != null || !hasStoragePermission()) return;
        mediaObserverIgnoreUntil = SystemClock.elapsedRealtime() + 5000L;
        mediaObserver = new ContentObserver(handler) {
            @Override public void onChange(boolean selfChange) { onChange(selfChange, null); }
            @Override public void onChange(boolean selfChange, Uri uri) {
                if (SystemClock.elapsedRealtime() < mediaObserverIgnoreUntil) return;
                handler.removeCallbacks(scanChangedMedia); handler.postDelayed(scanChangedMedia, 1400L);
            }
        };
        try {
            getContentResolver().registerContentObserver(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, true, mediaObserver);
            getContentResolver().registerContentObserver(MediaStore.Audio.Albums.EXTERNAL_CONTENT_URI, true, mediaObserver);
        } catch (RuntimeException error) { Log.w(TAG, "Cannot observe media library", error); }
    }

    private void unregisterMediaObserver() {
        if (mediaObserver == null) return;
        try { getContentResolver().unregisterContentObserver(mediaObserver); } catch (RuntimeException ignored) { }
        mediaObserver = null;
    }

    @Override public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null && data.getData() != null) {
            if (requestCode == REQUEST_IMPORT_PLAYLIST) importPlaylistFile(data.getData());
            else if (requestCode == REQUEST_EXPORT_BACKUP) exportBackup(data.getData());
            else if (requestCode == REQUEST_IMPORT_BACKUP) importBackup(data.getData());
            else if (requestCode == REQUEST_EXPORT_CRASH_LOG) exportCrashReport(data.getData());
        }
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == REQUEST_STORAGE) {
            if (results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) {
                registerMediaObserver();
                loadLibraryAsync();
            } else {
                Toast.makeText(this, "נדרשת הרשאת אחסון כדי לסרוק שירים", Toast.LENGTH_LONG).show();
                renderPermissionScreen();
            }
        }
    }

    /**
     * Scan MediaStore away from the UI thread. Older Android devices can take
     * several seconds to answer MediaStore queries, especially on large SD cards.
     * Keeping this work off the main thread prevents the blank-screen/ANR issue.
     */
    private final Object libraryCacheLock = new Object();
    private int libraryLoadToken = 0;

    private int nextLibraryLoadToken() {
        synchronized (libraryCacheLock) { return ++libraryLoadToken; }
    }

    private boolean isCurrentLibraryLoad(int token) {
        synchronized (libraryCacheLock) { return token == libraryLoadToken; }
    }

    private void invalidateLibraryLoadToken() {
        synchronized (libraryCacheLock) { libraryLoadToken++; }
    }

    private void loadLibraryAsync() { loadLibraryAsync(true); }

        private void loadLibraryAsync(final boolean showLoading) { loadLibraryAsync(showLoading,false); }

    private void loadLibraryAsync(final boolean showLoading,final boolean forceFullScan) {
        final int token=nextLibraryLoadToken();
        final int previousCount=allSongs.size();
        loading=true;
        if(showLoading&&allSongs.size()==0)renderLoadingScreen();
        Thread worker=new Thread(new Runnable(){
            @Override public void run(){
                final ArrayList<Song> loadedSongs;
                final HashMap<Integer,ArrayList<Entry>> preparedEntries;
                try{
                    loadedSongs=scanLibrary(forceFullScan);
                    if(loadedSongs==null)throw new IOException("MediaStore scan was incomplete");
                    removeHiddenSongs(loadedSongs);
                    synchronized (libraryCacheLock) {
                        if (token == libraryLoadToken) {
                            try {
                                writeLibraryCacheFile(loadedSongs);
                            } catch (IOException cacheError) {
                                Log.w(TAG, "Could not save the streamed music-library cache", cacheError);
                            }
                        }
                    }
                    preparedEntries=prepareBaseBrowserEntries(loadedSongs);
                }catch(final Exception error){
                    Log.e(TAG,"Library scan incomplete; preserving previous library",error);
                    handler.post(new Runnable(){
                        @Override public void run(){
                            if(isFinishing()||!isCurrentLibraryLoad(token))return;
                            loading=false;
                            if(allSongs.size()>0)renderAfterLibraryLoad();
                            Toast.makeText(MainActivity.this,"הסריקה לא הושלמה. הספרייה הקודמת נשמרה.",Toast.LENGTH_LONG).show();
                        }
                    });
                    return;
                }
                runOnUiThread(new Runnable(){
                    @Override public void run(){
                        if(isFinishing()||!isCurrentLibraryLoad(token))return;
                        reconcileLibrary(loadedSongs);
                        browserEntriesCache.putAll(preparedEntries);
                        updateCachedLibraryCounts(preparedEntries,loadedSongs.size());
                        loading=false;renderAfterLibraryLoad();
                        if(showLoading&&previousCount==0&&loadedSongs.size()==0){
                            Toast.makeText(MainActivity.this,"לא נמצאו שירים במכשיר",Toast.LENGTH_LONG).show();
                        }else if(previousCount>0&&lastScanWasFull){
                            Toast.makeText(MainActivity.this,"הסריקה המלאה הושלמה: "+loadedSongs.size()+" שירים",Toast.LENGTH_LONG).show();
                        }else if(previousCount>0
                                &&(scanAddedCount>0||scanUpdatedCount>0||scanRemovedCount>0)){
                            Toast.makeText(MainActivity.this,"הספרייה עודכנה: נוספו "+scanAddedCount
                                    +", שונו "+scanUpdatedCount+", הוסרו "+scanRemovedCount,Toast.LENGTH_LONG).show();
                        }
                    }
                });
            }
        },"nagan-library-scan");
        worker.setPriority(Thread.NORM_PRIORITY-1);worker.start();
    }

    /** Read the last successful MediaStore snapshot without loading a large JSON tree. */
    private ArrayList<Song> readLibraryCache() {
        ArrayList<Song> fileCache = readLibraryCacheFile();
        android.content.SharedPreferences preferences = getSharedPreferences(PREFS, MODE_PRIVATE);
        if (fileCache != null) {
            if (preferences.contains(LIBRARY_CACHE_KEY)) preferences.edit().remove(LIBRARY_CACHE_KEY).apply();
            return fileCache;
        }
        // One-time migration path for caches created by older versions.
        ArrayList<Song> songs = new ArrayList<Song>();
        String saved = preferences.getString(LIBRARY_CACHE_KEY, "");
        if (saved == null || saved.length() == 0) return songs;
        try {
            JSONArray array = new JSONArray(saved);
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.optJSONObject(i);
                if (item == null) continue;
                long id = item.optLong("id", -1L);
                if (id < 0) continue;
                Song song = new Song();
                song.id = id;
                song.title = item.optString("title", "ללא שם");
                song.artist = item.optString("artist", "אמן לא ידוע");
                song.album = item.optString("album", "אלבום לא ידוע");
                song.albumId = item.optLong("albumId", -1L);
                song.duration = item.optLong("duration", 0L);
                song.dateAdded = item.optLong("dateAdded", 0L);
                song.fileSize = item.optLong("fileSize", 0L);
                song.fileModified = item.optLong("fileModified", 0L);
                song.path = emptyToNull(item.optString("path", ""));
                song.displayName = emptyToNull(item.optString("displayName", ""));
                song.albumArtPath = emptyToNull(item.optString("albumArtPath", ""));
                song.albumArtist = emptyToNull(item.optString("albumArtist", ""));
                song.key = emptyToNull(item.optString("musicKey", ""));
                song.bpm = item.optInt("bpm", 0);
                song.genre = emptyToNull(item.optString("genre", ""));
                song.moodTagsScanned = item.optBoolean("moodTagsScanned", false);
                song.moodTagReaderVersion = item.optInt("moodTagReaderVersion", 0);
                song.uri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id);
                songs.add(song);
            }
            if (songs.size() > 0) {
                try {
                    writeLibraryCacheFile(songs);
                    preferences.edit().remove(LIBRARY_CACHE_KEY).apply();
                } catch (IOException migrationError) {
                    Log.w(TAG, "Could not migrate the old music-library cache", migrationError);
                }
            }
        } catch (Exception error) {
            Log.w(TAG, "Ignoring invalid music-library cache", error);
            preferences.edit().remove(LIBRARY_CACHE_KEY).apply();
            songs.clear();
        } catch (OutOfMemoryError memoryError) {
            Log.e(TAG, "Legacy music-library cache exceeded available memory; rebuilding it", memoryError);
            preferences.edit().remove(LIBRARY_CACHE_KEY).apply();
            songs.clear();
        }
        return songs;
    }

    private String emptyToNull(String value) {
        return value == null || value.length() == 0 ? null : value;
    }

    private File getLibraryCacheFile() {
        return new File(getFilesDir(), LIBRARY_CACHE_FILE_NAME);
    }

    private ArrayList<Song> readLibraryCacheFile() {
        File file = getLibraryCacheFile();
        if (!file.isFile() || file.length() <= 0L) return null;
        ArrayList<Song> songs = new ArrayList<Song>();
        try {
            DataInputStream input = new DataInputStream(new BufferedInputStream(new FileInputStream(file)));
            try {
                if (input.readInt() != LIBRARY_CACHE_FILE_MAGIC
                        || input.readInt() != LIBRARY_CACHE_FILE_VERSION) {
                    throw new IOException("Unsupported music-library cache format");
                }
                int count = input.readInt();
                if (count < 0 || count > 250000) throw new IOException("Invalid cached track count: " + count);
                for (int i = 0; i < count; i++) {
                    Song song = new Song();
                    song.id = input.readLong();
                    song.title = input.readUTF();
                    song.artist = input.readUTF();
                    song.album = input.readUTF();
                    song.albumId = input.readLong();
                    song.duration = input.readLong();
                    song.dateAdded = input.readLong();
                    song.fileSize = input.readLong();
                    song.fileModified = input.readLong();
                    song.path = emptyToNull(input.readUTF());
                    song.displayName = emptyToNull(input.readUTF());
                    song.albumArtPath = emptyToNull(input.readUTF());
                    song.albumArtist = emptyToNull(input.readUTF());
                    song.key = emptyToNull(input.readUTF());
                    song.bpm = input.readInt();
                    song.genre = emptyToNull(input.readUTF());
                    song.moodTagsScanned = input.readBoolean();
                    song.moodTagReaderVersion = input.readInt();
                    song.uri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, song.id);
                    songs.add(song);
                }
                if (input.read() != -1) Log.w(TAG, "Ignoring trailing bytes in music-library cache");
            } finally {
                try { input.close(); } catch (IOException ignored) { }
            }
            return songs;
        } catch (Exception error) {
            Log.w(TAG, "Music-library file cache is invalid; it will be rebuilt", error);
            try { file.delete(); } catch (Exception ignored) { }
            return null;
        }
    }

    private void writeLibraryCacheString(DataOutputStream output, String value) throws IOException {
        output.writeUTF(value == null ? "" : value);
    }

    /** Stream the library cache to disk without allocating a second full-size JSON object. */
    private void writeLibraryCacheFile(ArrayList<Song> songs) throws IOException {
        File target = getLibraryCacheFile();
        File temporary = new File(getFilesDir(), LIBRARY_CACHE_FILE_NAME + ".tmp");
        File backup = new File(getFilesDir(), LIBRARY_CACHE_FILE_NAME + ".bak");
        if (temporary.exists()) temporary.delete();
        if (backup.exists()) backup.delete();
        DataOutputStream output = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(temporary)));
        try {
            output.writeInt(LIBRARY_CACHE_FILE_MAGIC);
            output.writeInt(LIBRARY_CACHE_FILE_VERSION);
            output.writeInt(songs == null ? 0 : songs.size());
            if (songs != null) {
                for (Song song : songs) {
                    output.writeLong(song.id);
                    writeLibraryCacheString(output, song.title);
                    writeLibraryCacheString(output, song.artist);
                    writeLibraryCacheString(output, song.album);
                    output.writeLong(song.albumId);
                    output.writeLong(song.duration);
                    output.writeLong(song.dateAdded);
                    output.writeLong(song.fileSize);
                    output.writeLong(song.fileModified);
                    writeLibraryCacheString(output, song.path);
                    writeLibraryCacheString(output, song.displayName);
                    writeLibraryCacheString(output, song.albumArtPath);
                    writeLibraryCacheString(output, song.albumArtist);
                    writeLibraryCacheString(output, song.key);
                    output.writeInt(song.bpm);
                    writeLibraryCacheString(output, song.genre);
                    output.writeBoolean(song.moodTagsScanned);
                    output.writeInt(song.moodTagReaderVersion);
                }
            }
            output.flush();
        } finally {
            try { output.close(); } catch (IOException ignored) { }
        }
        boolean hadPrevious = target.exists();
        if (hadPrevious && !target.renameTo(backup)) {
            temporary.delete();
            throw new IOException("Could not preserve the previous music-library cache");
        }
        if (!temporary.renameTo(target)) {
            if (hadPrevious) backup.renameTo(target);
            temporary.delete();
            throw new IOException("Could not replace the music-library cache file");
        }
        if (backup.exists()) backup.delete();
    }

    private void renderLoadingScreen() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(dp(18), dp(18), dp(18), dp(18));
        root.setBackgroundColor(COLOR_BG);
        TextView title = text("נגן מוזיקה", 21, COLOR_TEXT, true);
        title.setGravity(Gravity.CENTER);
        TextView message = text("סורק את ספריית המוזיקה...", 15, COLOR_SUB, false);
        message.setGravity(Gravity.CENTER);
        ProgressBar progress = new ProgressBar(this);
        progress.setIndeterminate(true);
        root.addView(title, new LinearLayout.LayoutParams(-1, -2));
        LinearLayout.LayoutParams progressParams = new LinearLayout.LayoutParams(-2, -2);
        progressParams.topMargin = dp(20);
        progressParams.bottomMargin = dp(12);
        root.addView(progress, progressParams);
        root.addView(message, new LinearLayout.LayoutParams(-1, -2));
        setMainContentView(root);
    }

    /**
     * Reads Album Artist from this exact audio file. Never substitutes the
     * regular Artist tag, folder name, or album-level MediaStore artist.
     */
    private String readAlbumArtistTag(Song song) {
        if (song == null) return null;
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        String value = null;
        try {
            if (song.path != null && song.path.length() > 0) {
                retriever.setDataSource(song.path);
            } else if (song.uri != null) {
                retriever.setDataSource(this, song.uri);
            } else {
                return null;
            }
            value = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUMARTIST);
        } catch (Exception error) {
            // An unreadable/missing Album Artist tag means "unknown" by design.
            Log.d(TAG, "Album Artist tag unavailable for audio id " + song.id);
        } finally {
            try { retriever.release(); } catch (Exception ignored) { }
        }
        if (value == null) return null;
        value = value.trim();
        if (value.length() == 0 || "<unknown>".equalsIgnoreCase(value)) return null;
        return value;
    }

        private ArrayList<Song> scanLibrary() { return scanLibrary(false); }

    /** Reuses file metadata for unchanged tracks while still detecting additions and removals. */
    private ArrayList<Song> scanLibrary(boolean forceFullScan) {
        ArrayList<Song> songs=new ArrayList<Song>();
        Cursor cursor=null;
        HashMap<Long,String> artworkByAlbum=new HashMap<Long,String>();
        HashMap<String,Boolean> visibleDirectoryCache=new HashMap<String,Boolean>();
        HashMap<Long,Song> cachedById=new HashMap<Long,Song>();
        if(!forceFullScan){
            ArrayList<Song> cached=readLibraryCache();
            for(Song old:cached)cachedById.put(old.id,old);
        }
        final HashSet<Long> seenCachedIds=new HashSet<Long>();
        int added=0,updated=0,reused=0;
        Cursor albumsCursor=null;
        try{
            albumsCursor=getContentResolver().query(MediaStore.Audio.Albums.EXTERNAL_CONTENT_URI,
                    new String[]{MediaStore.Audio.Albums._ID,MediaStore.Audio.Albums.ALBUM_ART},null,null,null);
            if(albumsCursor!=null){
                int idCol=albumsCursor.getColumnIndex(MediaStore.Audio.Albums._ID);
                int artCol=albumsCursor.getColumnIndex(MediaStore.Audio.Albums.ALBUM_ART);
                if(idCol>=0)while(albumsCursor.moveToNext()){
                    long albumId=albumsCursor.getLong(idCol);
                    if(artCol>=0){String art=albumsCursor.getString(artCol);if(art!=null&&art.length()>0)artworkByAlbum.put(albumId,art);}
                }
            }
        }catch(Exception error){Log.w(TAG,"Album artwork scan failed; continuing without artwork paths",error);}
        finally{if(albumsCursor!=null)try{albumsCursor.close();}catch(Exception ignored){}}

        String[] projection=new String[]{MediaStore.Audio.Media._ID,MediaStore.Audio.Media.TITLE,
                MediaStore.Audio.Media.ARTIST,MediaStore.Audio.Media.ALBUM,MediaStore.Audio.Media.ALBUM_ID,
                MediaStore.Audio.Media.DURATION,MediaStore.Audio.Media.DATA,MediaStore.MediaColumns.DISPLAY_NAME,
                MediaStore.Audio.Media.DATE_ADDED,MediaStore.Audio.Media.IS_MUSIC};
        try{
            String selection=MediaStore.Audio.Media.IS_MUSIC+"=1 AND "+MediaStore.Audio.Media.DATA+" NOT LIKE ? AND "
                    +MediaStore.Audio.Media.DATA+" NOT LIKE ? AND "+MediaStore.MediaColumns.DISPLAY_NAME+" NOT LIKE ?";
            String[] args=new String[]{"%/.%/%","%/.%",".%"};
            try{
                cursor=getContentResolver().query(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,projection,selection,args,null);
            }catch(Exception unsupported){
                Log.w(TAG,"MediaStore path selection unavailable; applying Java path filter",unsupported);
                cursor=getContentResolver().query(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,projection,
                        MediaStore.Audio.Media.IS_MUSIC+"=1",null,null);
            }
            if(cursor==null){Log.e(TAG,"MediaStore returned no cursor; keeping previous library");return null;}
            int idCol=cursor.getColumnIndex(MediaStore.Audio.Media._ID);
            int titleCol=cursor.getColumnIndex(MediaStore.Audio.Media.TITLE);
            int artistCol=cursor.getColumnIndex(MediaStore.Audio.Media.ARTIST);
            int albumCol=cursor.getColumnIndex(MediaStore.Audio.Media.ALBUM);
            int albumIdCol=cursor.getColumnIndex(MediaStore.Audio.Media.ALBUM_ID);
            int durationCol=cursor.getColumnIndex(MediaStore.Audio.Media.DURATION);
            int pathCol=cursor.getColumnIndex(MediaStore.Audio.Media.DATA);
            int displayCol=cursor.getColumnIndex(MediaStore.MediaColumns.DISPLAY_NAME);
            int dateCol=cursor.getColumnIndex(MediaStore.Audio.Media.DATE_ADDED);
            if(idCol<0){Log.e(TAG,"MediaStore cursor is missing audio id");return null;}
            while(cursor.moveToNext()){
                long id=cursor.getLong(idCol);
                Song song=new Song();song.id=id;
                song.title=titleCol>=0?clean(cursor.getString(titleCol),"ללא שם"):"ללא שם";
                song.artist=artistCol>=0?clean(cursor.getString(artistCol),"אמן לא ידוע"):"אמן לא ידוע";
                song.album=albumCol>=0?clean(cursor.getString(albumCol),"אלבום לא ידוע"):"אלבום לא ידוע";
                song.albumId=albumIdCol>=0?cursor.getLong(albumIdCol):-1;
                song.duration=durationCol>=0?cursor.getLong(durationCol):0;
                song.path=pathCol>=0?cursor.getString(pathCol):null;
                song.displayName=displayCol>=0?cursor.getString(displayCol):null;
                if(!isVisibleAudioPath(song.path,song.displayName,visibleDirectoryCache))continue;
                song.dateAdded=dateCol>=0?cursor.getLong(dateCol):0;
                song.uri=ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,id);
                song.albumArtPath=artworkByAlbum.get(song.albumId);
                File file=song.path==null?null:new File(song.path);
                song.fileSize=file!=null&&file.isFile()?file.length():0L;
                song.fileModified=file!=null&&file.isFile()?file.lastModified():0L;
                Song previous=cachedById.get(id);
                if(previous!=null)seenCachedIds.add(id);
                boolean unchanged=!forceFullScan&&previous!=null&&samePath(previous.path,song.path)
                        &&previous.fileSize==song.fileSize&&previous.fileModified==song.fileModified;
                if(unchanged){
                    song.albumArtist=previous.albumArtist;song.key=previous.key;song.bpm=previous.bpm;
                    song.genre=previous.genre;song.moodTagsScanned=previous.moodTagsScanned;
                    song.moodTagReaderVersion=previous.moodTagReaderVersion;reused++;
                }else{
                    if(previous==null)added++;else updated++;
                    song.albumArtist=readAlbumArtistTag(song);
                }
                songs.add(song);
            }
        }catch(Exception error){
            Log.e(TAG,"Music library scan failed; partial results will not replace saved library",error);
            return null;
        }finally{if(cursor!=null)try{cursor.close();}catch(Exception ignored){}}
        int removed=0;
        if(!forceFullScan)for(Long oldId:cachedById.keySet())if(!seenCachedIds.contains(oldId))removed++;
        scanAddedCount=forceFullScan?0:added;scanUpdatedCount=forceFullScan?0:updated;
        scanRemovedCount=forceFullScan?0:removed;lastScanWasFull=forceFullScan;
        Collections.sort(songs,new Comparator<Song>(){
            @Override public int compare(Song a,Song b){return STRING_SORT.compare(a.title,b.title);}
        });
        Log.i(TAG,"Library scan completed: "+songs.size()+" tracks; metadata reused "+reused
                +", new "+added+", changed "+updated+", removed "+removed);
        return songs;
    }

    private boolean samePath(String first,String second){
        if(first==null)return second==null;
        return second!=null&&first.equals(second);
    }

    /**
     * Strict visibility check. Check both the MediaStore path and its canonical
     * target so a symlink/alias cannot bypass a hidden parent or .nomedia marker.
     */
    private boolean isVisibleAudioPath(String path, Map<String, Boolean> directoryCache) {
        return isVisibleAudioPath(path, null, directoryCache);
    }

    private boolean isVisibleAudioPath(String path, String displayName, Map<String, Boolean> directoryCache) {
        if (path == null || path.trim().length() == 0) return false;
        String decodedName = decodeHiddenPathText(displayName);
        if (isHiddenPathComponent(decodedName)) return false;

        String normalized = decodeHiddenPathText(path.trim()).replace('\\', '/');
        if (normalized.regionMatches(true, 0, "file://", 0, 7)) {
            try { normalized = decodeHiddenPathText(Uri.parse(normalized).getPath()); }
            catch (Exception ignored) { }
        }
        normalized = normalized.replace('\\', '/');
        String lower = normalized.toLowerCase(Locale.US);
        if (lower.contains("/android/data/") || lower.contains("/android/obb/")
                || lower.contains("/lost.dir/") || lower.contains("/.trash/")) return false;
        if (hasHiddenPathComponent(normalized)) return false;

        File originalFile = new File(normalized);
        if (!originalFile.isFile() || originalFile.isHidden()) return false;
        if (!areAllParentDirectoriesVisible(originalFile, directoryCache)) return false;

        File canonicalFile = originalFile;
        try {
            canonicalFile = new File(originalFile.getCanonicalPath());
        } catch (IOException ignored) {
            canonicalFile = originalFile.getAbsoluteFile();
        }
        if (!canonicalFile.isFile() || canonicalFile.isHidden()) return false;
        if (hasHiddenPathComponent(canonicalFile.getPath())) return false;
        return areAllParentDirectoriesVisible(canonicalFile, directoryCache);
    }

    /** Decode repeatedly, since some OEM MediaStore implementations double-escape DATA. */
    private String decodeHiddenPathText(String value) {
        if (value == null) return null;
        String result = value.trim();
        for (int i = 0; i < 3; i++) {
            String decoded;
            try { decoded = Uri.decode(result); }
            catch (Exception ignored) { break; }
            if (decoded == null || decoded.equals(result)) break;
            result = decoded;
        }
        return result;
    }

    private boolean areAllParentDirectoriesVisible(File file, Map<String, Boolean> directoryCache) {
        File current = file == null ? null : file.getParentFile();
        while (current != null) {
            if (isHiddenPathComponent(current.getName()) || current.isHidden()) return false;
            String key;
            try { key = current.getCanonicalPath(); }
            catch (IOException ignored) { key = current.getAbsolutePath(); }

            Boolean visible = directoryCache == null ? null : directoryCache.get(key);
            if (visible == null) {
                boolean noMedia = new File(current, ".nomedia").exists();
                boolean hiddenMarker = new File(current, ".hidden").exists();
                visible = Boolean.valueOf(current.isDirectory() && !noMedia && !hiddenMarker);
                if (directoryCache != null) directoryCache.put(key, visible);
            }
            if (!visible.booleanValue()) return false;
            current = current.getParentFile();
        }
        return true;
    }

    private boolean isHiddenPathComponent(String component) {
        if (component == null) return false;
        String value = decodeHiddenPathText(component);
        if (value == null) return false;
        value = value.trim();
        return value.length() > 1 && value.charAt(0) == '.';
    }

    private boolean hasHiddenPathComponent(String path) {
        if (path == null) return false;
        String[] parts = path.replace('\\', '/').split("/");
        for (String part : parts) if (isHiddenPathComponent(part)) return true;
        return false;
    }

    /** Final safety pass used before caching or exposing the library to any tab. */
    private void removeHiddenSongs(ArrayList<Song> songs) {
        if (songs == null) return;
        HashMap<String, Boolean> directoryCache = new HashMap<String, Boolean>();
        for (int i = songs.size() - 1; i >= 0; i--) {
            Song song = songs.get(i);
            if (song == null || !isVisibleAudioPath(song.path, song.displayName, directoryCache)) {
                songs.remove(i);
            }
        }
    }

    private void reconcileLibrary(ArrayList<Song> loadedSongs) {
        // MediaStore scans and cache reads validate hidden paths on worker threads.
        // Avoid repeating canonical filesystem checks on the UI thread.
        detailLevel = 0;
        detailTitle = "";
        navigationStack.clear();
        visibleEntries.clear();
        HashMap<Long, Song> byId = new HashMap<Long, Song>();
        for (Song song : loadedSongs) byId.put(song.id, song);
        Song oldCurrent = currentSong;
        moodTagScanToken++;
        moodTagScanRunning = false;
        allSongs.clear(); allSongs.addAll(loadedSongs);
        libraryRevision++;
        tabLoadToken++;
        browserEntriesCache.clear();
        artworkCache.evictAll();
        thumbnailCache.evictAll();
        if (oldCurrent != null) {
            Song updated = byId.get(oldCurrent.id);
            if (updated == null) { releasePlayer(); currentSong = null; queue.clear(); queueIndex = -1; }
            else currentSong = updated;
        } else {
            long savedSongId = getSharedPreferences(PREFS, MODE_PRIVATE).getLong(LAST_SONG_ID_KEY, -1L);
            currentSong = byId.get(savedSongId);
        }
        cancelPreloadedPlayer();
        ArrayList<Song> updatedQueue = new ArrayList<Song>(); int newIndex = -1;
        for (int i = 0; i < queue.size(); i++) {
            Song updated = byId.get(queue.get(i).id);
            if (updated != null) { if (i == queueIndex) newIndex = updatedQueue.size(); updatedQueue.add(updated); }
        }
        queue.clear(); queue.addAll(updatedQueue); queueIndex = currentSong == null ? -1 : newIndex;
        if (queue.size() == 0 && allSongs.size() > 0) restoreQueueFromPreferences(byId);
        else if (currentSong != null && queueIndex < 0) {
            int currentIndex = -1;
            for (int i = 0; i < queue.size(); i++) if (queue.get(i).id == currentSong.id) { currentIndex = i; break; }
            if (currentIndex < 0) { queue.add(0, currentSong); currentIndex = 0; }
            queueIndex = currentIndex;
        }
        if (forcedNextSongId >= 0L && !byId.containsKey(forcedNextSongId)) forcedNextSongId = -1L;
        persistQueueState();
        if (playerPrepared) prepareNextPlayer();
        if (forcedNextSongId >= 0 && !byId.containsKey(forcedNextSongId)) forcedNextSongId = -1L;
        for (UserPlaylist playlist : customPlaylists) {
            for (int j = playlist.songIds.size() - 1; j >= 0; j--) if (!byId.containsKey(playlist.songIds.get(j))) playlist.songIds.remove(j);
        }
        saveUserPlaylists();
    }

    private String clean(String value, String fallback) {
        if (value == null || value.trim().length() == 0 || "<unknown>".equalsIgnoreCase(value.trim())) return fallback;
        return value.trim();
    }

    private GradientDrawable roundedGradientSurface(int startColor, int endColor, int strokeColor, int radiusDp) {
        GradientDrawable drawable = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR, new int[]{startColor, endColor});
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setCornerRadius(dp(radiusDp));
        if (strokeColor != 0) drawable.setStroke(dp(1), strokeColor);
        return drawable;
    }

    private GradientDrawable roundedSurface(int fillColor, int strokeColor, int radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setColor(fillColor);
        drawable.setCornerRadius(dp(radiusDp));
        if (strokeColor != 0) drawable.setStroke(dp(1), strokeColor);
        return drawable;
    }

    private StateListDrawable createRowSelector() {
        StateListDrawable selector = new StateListDrawable();
        selector.addState(new int[]{android.R.attr.state_pressed},
                roundedGradientSurface(COLOR_FOCUS_PRESSED, COLOR_BAR, COLOR_ACCENT, 15));
        selector.addState(new int[]{android.R.attr.state_focused},
                roundedGradientSurface(COLOR_FOCUS, COLOR_BAR, COLOR_ACCENT, 15));
        selector.addState(new int[]{android.R.attr.state_selected},
                roundedGradientSurface(COLOR_FOCUS, COLOR_BAR, COLOR_ACCENT, 15));
        selector.addState(new int[]{},
                roundedGradientSurface(COLOR_ROW, nightMode ? 0xff111d33 : 0xffedf3ff,
                        nightMode ? 0xff2b3d60 : 0xffd8e4fa, 15));
        return selector;
    }

    private StateListDrawable createTabSelector() {
        StateListDrawable selector = new StateListDrawable();
        selector.addState(new int[]{android.R.attr.state_pressed}, new ColorDrawable(COLOR_FOCUS_PRESSED));
        selector.addState(new int[]{android.R.attr.state_focused}, new ColorDrawable(COLOR_FOCUS));
        selector.addState(new int[]{android.R.attr.state_selected}, new ColorDrawable(COLOR_ROW));
        selector.addState(new int[]{}, new ColorDrawable(COLOR_BG));
        return selector;
    }

    private void renderHomeScreen() {
        showingSettings = false;
        showingStatistics = false;
        statisticsScrollView = null;
        showingNowPlaying = false;
        tabsScroll = null;
        tabsRow = null;

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(COLOR_BG);

        ScrollView feed = new ScrollView(this);
        feed.setFillViewport(false);
        feed.setVerticalScrollBarEnabled(false);
        feed.setSmoothScrollingEnabled(true);
        homeScrollView = feed;

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(10), dp(8), dp(10), dp(12));
        page.setBackgroundColor(COLOR_BG);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setGravity(Gravity.CENTER_VERTICAL | Gravity.RIGHT);
        header.setPadding(dp(3), 0, dp(3), dp(6));
        TextView heading = text("המוזיקה שלך", 22, COLOR_TEXT, true);
        heading.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        header.addView(heading, new LinearLayout.LayoutParams(-1, dp(36)));
        page.addView(header, new LinearLayout.LayoutParams(-1, dp(42)));

        // The currently playing track remains a full-width hero at the top.
        if (currentSong != null) {
            addHomeHeroCard(page, currentSong);
        } else {
            addHomeActionCard(page, "מתחילים להאזין", "פתח את ספריית השירים שלך",
                    "♫", 0xff18345f, 0xff315f9b, new Runnable() {
                @Override public void run() { openHomeCategory(TAB_SONGS, "שירים"); }
            });
        }

        addHomeSectionTitle(page, "בשבילך", "");
        LinearLayout mixesRow = addHomeGridRow(page);
        addHomeActionTile(mixesRow, "סופר מיקס", "", 0xff39265f, 0xff65418a,
                new Runnable() { @Override public void run() { openSuperMix(); } });
        addHomeActionTile(mixesRow, "הסגנון שלך", "", 0xff164b4c, 0xff24746f,
                new Runnable() {
            @Override public void run() {
                ArrayList<Song> songs = buildYourStyleSongs(true);
                if (songs.size() == 0) {
                    Toast.makeText(MainActivity.this,
                            "עדיין אין מספיק דירוגים כדי לבנות את הסגנון שלך",
                            Toast.LENGTH_LONG).show();
                } else showTrackList("הסגנון שלך", songs);
            }
        });

        ArrayList<Song> recentSongs = getRecentlyPlayedSongs(4);
        if (recentSongs.size() > 0) {
            addHomeSectionTitle(page, "האזנת לאחרונה", "");
            addHomeSongGrid(page, recentSongs);
        } else {
            ArrayList<Song> newest = getRecentlyAddedSongs(4);
            if (newest.size() > 0) {
                addHomeSectionTitle(page, "נוספו לאחרונה", "");
                addHomeSongGrid(page, newest);
            }
        }

        ArrayList<Song> favorites = buildHighlyRatedSongs(false);
        if (favorites.size() > 0) {
            Collections.sort(favorites, new Comparator<Song>() {
                @Override public int compare(Song a, Song b) {
                    int rating = getSongRating(b.id) - getSongRating(a.id);
                    if (rating != 0) return rating;
                    return getCount(b.id) - getCount(a.id);
                }
            });
            if (favorites.size() > 4) favorites = new ArrayList<Song>(favorites.subList(0, 4));
            addHomeSectionTitle(page, "השירים האהובים", "");
            addHomeSongGrid(page, favorites);
        } else {
            ArrayList<Song> popular = getMostPlayedSongs(4);
            if (popular.size() > 0) {
                addHomeSectionTitle(page, "הכי מושמעים", "");
                addHomeSongGrid(page, popular);
            }
        }

        addHomeSectionTitle(page, "הנתונים שלך", "");
        LinearLayout statisticsRow = addHomeGridRow(page);
        addHomeActionTile(statisticsRow, "סטטיסטיקות", "", 0xff183d63, 0xff286b9c,
                new Runnable() { @Override public void run() { renderStatistics(); } });
        addHomeActionTile(statisticsRow, "השירים המושמעים", "", 0xff3c315f, 0xff65518b,
                new Runnable() {
                    @Override public void run() {
                        ArrayList<Song> popularSongs = getMostPlayedSongs(50);
                        if (popularSongs.size() == 0) {
                            Toast.makeText(MainActivity.this, "עדיין אין נתוני השמעות", Toast.LENGTH_SHORT).show();
                        } else showTrackList("השירים המושמעים", popularSongs);
                    }
                });

        addHomeSectionTitle(page, "הספרייה שלך", "");
        String songsMeta = cachedSongCount >= 0 ? cachedSongCount + " שירים"
                : (loading ? "טוען ספרייה..." : allSongs.size() + " שירים");
        int artistCount = cachedArtistCount;
        ArrayList<Entry> cachedArtists = browserEntriesCache.get(TAB_ARTISTS);
        if (cachedArtists != null) artistCount = cachedArtists.size();
        int albumCount = cachedAlbumCount;
        ArrayList<Entry> cachedAlbums = browserEntriesCache.get(TAB_ALBUMS);
        if (cachedAlbums != null) albumCount = cachedAlbums.size();

        LinearLayout libraryRowOne = addHomeGridRow(page);
        addHomeActionTile(libraryRowOne, "שירים", songsMeta, 0xff18365f, 0xff285b96,
                new Runnable() { @Override public void run() { if (!loading) openHomeCategory(TAB_SONGS, "שירים"); } });
        addHomeActionTile(libraryRowOne, "אמנים",
                artistCount >= 0 ? artistCount + " אמנים" : "אמנים",
                0xff3a2b5b, 0xff63447c,
                new Runnable() { @Override public void run() { if (!loading) openHomeCategory(TAB_ARTISTS, "אמנים"); } });

        LinearLayout libraryRowTwo = addHomeGridRow(page);
        addHomeActionTile(libraryRowTwo, "אלבומים",
                albumCount >= 0 ? albumCount + " אלבומים" : "אלבומים",
                0xff654027, 0xff94613b,
                new Runnable() { @Override public void run() { if (!loading) openHomeCategory(TAB_ALBUMS, "אלבומים"); } });
        addHomeActionTile(libraryRowTwo, "פלייליסטים",
                customPlaylists.size() + " רשימות אישיות",
                0xff17494c, 0xff286b70,
                new Runnable() { @Override public void run() { openHomeCategory(TAB_PLAYLISTS, "פלייליסטים"); } });

        feed.addView(page, new ScrollView.LayoutParams(-1, -2));
        root.addView(feed, new LinearLayout.LayoutParams(-1, 0, 1f));
        miniPlayer = createMiniPlayer();
        root.addView(miniPlayer, new LinearLayout.LayoutParams(-1, dp(60)));
        setMainContentView(root);
        feed.post(new Runnable() {
            @Override public void run() {
                if (homeScrollPosition > 0) feed.scrollTo(0, homeScrollPosition);
                View first = page.getChildAt(1);
                if (first != null && !first.hasFocus()) first.requestFocus();
            }
        });
        animateScreenEntrance(root);
    }


    private void renderAfterLibraryLoad() {
        if (showingSettings) renderSettings(); else if (showingNowPlaying && currentSong != null) renderNowPlaying(); else renderBrowser();
    }
    private File getLatestCrashReportFile() { return new File(getFilesDir(),"crash-report-1.txt"); }

    private void installCrashReportHandler() {
        previousCrashHandler=Thread.getDefaultUncaughtExceptionHandler();
        final Thread.UncaughtExceptionHandler previous=previousCrashHandler;
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler(){
            @Override public void uncaughtException(Thread thread,Throwable error){
                try{
                    File directory=getFilesDir();
                    for(int i=4;i>=1;i--){
                        File oldFile=new File(directory,"crash-report-"+i+".txt");
                        if(i==4){if(oldFile.exists())oldFile.delete();}
                        else if(oldFile.exists()){
                            File next=new File(directory,"crash-report-"+(i+1)+".txt");
                            if(next.exists())next.delete();oldFile.renameTo(next);
                        }
                    }
                    StringWriter details=new StringWriter();PrintWriter writer=new PrintWriter(details);
                    writer.println("NaganMusic44 crash report");
                    writer.println("Time: "+new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss",Locale.US).format(new java.util.Date()));
                    writer.println("Android: "+Build.VERSION.RELEASE+" (API "+Build.VERSION.SDK_INT+")");
                    writer.println("Device: "+Build.MANUFACTURER+" "+Build.MODEL);
                    writer.println("Thread: "+(thread==null?"unknown":thread.getName()));writer.println();
                    if(error!=null)error.printStackTrace(writer);writer.flush();
                    FileOutputStream out=new FileOutputStream(getLatestCrashReportFile(),false);
                    out.write(details.toString().getBytes("UTF-8"));out.flush();out.close();
                }catch(Throwable loggingError){Log.e(TAG,"Could not save crash report",loggingError);}
                if(previous!=null)previous.uncaughtException(thread,error);
                else{android.os.Process.killProcess(android.os.Process.myPid());System.exit(2);}
            }
        });
    }

    private void scheduleCrashReportPrompt() {
        if(crashPromptScheduled)return;crashPromptScheduled=true;
        handler.postDelayed(new Runnable(){
            @Override public void run(){
                if(isFinishing())return;
                File report=getLatestCrashReportFile();if(!report.exists()||report.length()==0L)return;
                new AlertDialog.Builder(MainActivity.this).setTitle("הנגן נסגר בפעם הקודמת")
                        .setMessage("נשמר דוח תקלה מקומי. אפשר לייצא אותו כדי לאתר את הסיבה.")
                        .setPositiveButton("ייצא דוח",new DialogInterface.OnClickListener(){
                            @Override public void onClick(DialogInterface dialog,int which){launchCrashReportExport();}
                        }).setNegativeButton("אחר כך",null).show();
            }
        },1400L);
    }

    private void showCrashReportActions() {
        final File report=getLatestCrashReportFile();
        if(!report.exists()||report.length()==0L){Toast.makeText(this,"לא נשמר דוח קריסה במכשיר",Toast.LENGTH_SHORT).show();return;}
        new AlertDialog.Builder(this).setTitle("דוח התקלה האחרון")
                .setMessage("גודל הדוח: "+report.length()+" בתים. הדוח נשמר מקומית ואינו נשלח אוטומטית.")
                .setPositiveButton("ייצא למחשב / קובץ",new DialogInterface.OnClickListener(){
                    @Override public void onClick(DialogInterface dialog,int which){launchCrashReportExport();}
                }).setNeutralButton("מחק דוח",new DialogInterface.OnClickListener(){
                    @Override public void onClick(DialogInterface dialog,int which){
                        for(int i=1;i<=4;i++){File item=new File(getFilesDir(),"crash-report-"+i+".txt");if(item.exists())item.delete();}
                        Toast.makeText(MainActivity.this,"דוחות התקלה נמחקו",Toast.LENGTH_SHORT).show();
                    }
                }).setNegativeButton("סגור",null).show();
    }

    private void launchCrashReportExport() {
        try{
            Intent intent=new Intent(Intent.ACTION_CREATE_DOCUMENT);intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("text/plain");intent.putExtra(Intent.EXTRA_TITLE,"NaganMusic44-crash-report.txt");
            startActivityForResult(intent,REQUEST_EXPORT_CRASH_LOG);
        }catch(Exception error){Log.e(TAG,"Could not open crash report export picker",error);
            Toast.makeText(this,"לא ניתן לפתוח חלון ייצוא",Toast.LENGTH_LONG).show();}
    }

    private void exportCrashReport(Uri destination) {
        InputStream in=null;OutputStream out=null;
        try{
            in=new FileInputStream(getLatestCrashReportFile());out=getContentResolver().openOutputStream(destination);
            if(out==null)throw new IOException("No output stream");
            byte[] buffer=new byte[4096];int read;while((read=in.read(buffer))!=-1)out.write(buffer,0,read);
            out.flush();Toast.makeText(this,"דוח התקלה יוצא בהצלחה",Toast.LENGTH_LONG).show();
        }catch(Exception error){Log.e(TAG,"Crash report export failed",error);
            Toast.makeText(this,"ייצוא דוח התקלה נכשל",Toast.LENGTH_LONG).show();}
        finally{if(in!=null)try{in.close();}catch(IOException ignored){}if(out!=null)try{out.close();}catch(IOException ignored){}}
    }

    private void renderSettings() {
        showingSettings = true;
        showingStatistics = false;
        statisticsScrollView = null;
        showingNowPlaying = false;
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(COLOR_BG);
        LinearLayout headingBar = new LinearLayout(this);
        headingBar.setGravity(Gravity.CENTER_VERTICAL | Gravity.RIGHT);
        headingBar.setPadding(dp(16), 0, dp(16), 0);
        headingBar.setBackgroundColor(COLOR_DARK);
        TextView heading = text("הגדרות", 19, 0xffffffff, true);
        headingBar.addView(heading, new LinearLayout.LayoutParams(-1, -1));
        root.addView(headingBar, new LinearLayout.LayoutParams(-1, dp(52)));
        ScrollView scroll = new ScrollView(this);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(14), dp(8), dp(14), dp(12));
        addNightModeRow(page);
        addSettingsActionRow(page, "דירוג שירים",
                "מעבר בין השירים ודירוג במקשים 1–5",
                new Runnable() { @Override public void run() { startQuickSongRating(); } });
        addSettingsActionRow(page, "דירוג אמנים",
                "דירוג נפרד לפי תגית Artist",
                new Runnable() { @Override public void run() { startQuickArtistRating(); } });
        addSettingsActionRow(page, "סריקה מהירה של הספרייה",
                "זיהוי שירים חדשים, שינויים ומחיקות בלי לקרוא מחדש את כל התגיות",
                new Runnable() { @Override public void run() { loadLibraryAsync(true, false); } });
        addSettingsActionRow(page, "סריקה מלאה של הספרייה",
                "בנייה מחדש של נתוני הספרייה וקריאת כל התגיות",
                new Runnable() { @Override public void run() { loadLibraryAsync(true, true); } });
        addSettingsActionRow(page, "ייצוא גיבוי",
                "דירוגים, היסטוריית השמעות, פלייליסטים והגדרות",
                new Runnable() { @Override public void run() { launchBackupExport(); } });
        addSettingsActionRow(page, "ייבוא גיבוי",
                "שחזור נתוני הנגן מקובץ גיבוי",
                new Runnable() { @Override public void run() { launchBackupImport(); } });
        addSettingsActionRow(page, "דוח תקלה אחרון",
                "הצגת פרטי הקריסה האחרונה וייצוא הדוח",
                new Runnable() { @Override public void run() { showCrashReportActions(); } });
        scroll.addView(page);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));
        miniPlayer = createMiniPlayer();
        root.addView(miniPlayer, new LinearLayout.LayoutParams(-1, dp(60)));
        setMainContentView(root);
        animateScreenEntrance(root);
    }    private void renderStatistics() {
        persistCurrentTrackListenDuration();
        showingStatistics = true;
        showingSettings = false;
        showingNowPlaying = false;
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(COLOR_BG);

        LinearLayout headingBar = new LinearLayout(this);
        headingBar.setOrientation(LinearLayout.HORIZONTAL);
        headingBar.setGravity(Gravity.CENTER_VERTICAL);
        headingBar.setPadding(dp(8), 0, dp(12), 0);
        headingBar.setBackgroundColor(COLOR_DARK);
        TextView back = text("‹", 27, 0xffffffff, true);
        back.setGravity(Gravity.CENTER);
        back.setFocusable(true);
        back.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) { onBackPressed(); }
        });
        headingBar.addView(back, new LinearLayout.LayoutParams(dp(38), -1));
        TextView heading = text("סטטיסטיקות ההאזנה", 18, 0xffffffff, true);
        heading.setGravity(Gravity.CENTER_VERTICAL | Gravity.RIGHT);
        headingBar.addView(heading, new LinearLayout.LayoutParams(0, -1, 1f));
        root.addView(headingBar, new LinearLayout.LayoutParams(-1, dp(48)));

        statisticsScrollView = new ScrollView(this);
        statisticsScrollView.setFillViewport(false);
        statisticsScrollView.setVerticalScrollBarEnabled(false);
        statisticsScrollView.setFocusable(true);
        statisticsScrollView.setFocusableInTouchMode(true);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(12), dp(10), dp(12), dp(14));

        addStatisticsPeriodSelector(page);
        ListeningStatsSummary summary = buildStatisticsSummary(statisticsPeriod);
        LinearLayout summaryRowOne = addHomeGridRow(page);
        addStatisticsSummaryCard(summaryRowOne, "זמן האזנה",
                formatStatisticsDuration(summary.totalMillis));
        addStatisticsSummaryCard(summaryRowOne, "מספר השמעות",
                String.valueOf(summary.totalPlays));
        LinearLayout summaryRowTwo = addHomeGridRow(page);
        addStatisticsSummaryCard(summaryRowTwo, "שירים שונים",
                String.valueOf(summary.uniqueSongs));
        addStatisticsSummaryCard(summaryRowTwo, "היום בשבוע המוביל",
                summary.mostActiveWeekday);

        TextView activeDay = text("היום העמוס ביותר: " + summary.mostActiveDate,
                12, COLOR_SUB, false);
        activeDay.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        activeDay.setPadding(dp(3), dp(2), dp(3), dp(8));
        page.addView(activeDay, new LinearLayout.LayoutParams(-1, dp(28)));

        addHomeSectionTitle(page, "השירים המושמעים ביותר", "");
        ArrayList<String> dayKeys = getStatisticsDateKeys(statisticsPeriod);
        ArrayList<ListeningStatsItem> topSongs = buildStatisticsItems(statisticsPeriod, dayKeys, false);
        if (topSongs.size() == 0) {
            addStatisticsEmptyMessage(page, "נתוני השירים יופיעו כאן לאחר שתתחיל להאזין.");
        } else {
            for (int i = 0; i < Math.min(5, topSongs.size()); i++) {
                addStatisticsItemRow(page, i + 1, topSongs.get(i), false);
            }
        }

        addHomeSectionTitle(page, "האמנים המובילים", "");
        ArrayList<ListeningStatsItem> topArtists = buildStatisticsItems(statisticsPeriod, dayKeys, true);
        if (topArtists.size() == 0) {
            addStatisticsEmptyMessage(page, "נתוני האמנים יופיעו כאן לאחר שתאזין למוזיקה.");
        } else {
            for (int i = 0; i < Math.min(5, topArtists.size()); i++) {
                addStatisticsItemRow(page, i + 1, topArtists.get(i), true);
            }
        }

        TextView note = text("זמן האזנה נצבר לאורך הנגינה. השמעה נספרת לאחר דקה לפחות.",
                11, COLOR_SUB, false);
        note.setGravity(Gravity.CENTER);
        note.setPadding(dp(4), dp(10), dp(4), dp(5));
        page.addView(note, new LinearLayout.LayoutParams(-1, -2));

        statisticsScrollView.addView(page);
        root.addView(statisticsScrollView, new LinearLayout.LayoutParams(-1, 0, 1f));
        miniPlayer = createMiniPlayer();
        root.addView(miniPlayer, new LinearLayout.LayoutParams(-1, dp(60)));
        setMainContentView(root);
        statisticsScrollView.requestFocus();
        animateScreenEntrance(root);
    }

    private void addStatisticsPeriodSelector(LinearLayout page) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        String[] labels = new String[]{"השבוע", "החודש", "הכול"};
        for (int i = 0; i < labels.length; i++) {
            final int selectedPeriod = i;
            TextView option = text(labels[i], 13,
                    statisticsPeriod == i ? 0xffffffff : COLOR_TEXT, true);
            option.setGravity(Gravity.CENTER);
            option.setFocusable(true);
            option.setClickable(true);
            option.setBackgroundDrawable(roundRect(
                    statisticsPeriod == i ? COLOR_ACCENT : COLOR_ROW, 9));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(36), 1f);
            params.setMargins(dp(3), 0, dp(3), dp(8));
            row.addView(option, params);
            option.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View view) {
                    statisticsPeriod = selectedPeriod;
                    renderStatistics();
                }
            });
        }
        page.addView(row, new LinearLayout.LayoutParams(-1, dp(44)));
    }

    private void addStatisticsSummaryCard(LinearLayout row, String title, String value) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_VERTICAL | Gravity.RIGHT);
        card.setPadding(dp(10), dp(7), dp(10), dp(7));
        card.setBackgroundDrawable(roundRect(COLOR_ROW, 12));
        TextView label = text(title, 11, COLOR_SUB, false);
        TextView number = text(value, 15, COLOR_TEXT, true);
        number.setSingleLine(true);
        card.addView(label, new LinearLayout.LayoutParams(-1, dp(20)));
        card.addView(number, new LinearLayout.LayoutParams(-1, dp(25)));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(62), 1f);
        params.setMargins(dp(3), 0, dp(3), dp(6));
        row.addView(card, params);
    }

    private void addStatisticsEmptyMessage(LinearLayout page, String message) {
        TextView empty = text(message, 12, COLOR_SUB, false);
        empty.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        empty.setPadding(dp(4), dp(5), dp(4), dp(5));
        page.addView(empty, new LinearLayout.LayoutParams(-1, dp(30)));
    }

    private void addStatisticsItemRow(LinearLayout page, int rank,
                                      ListeningStatsItem item, boolean artistItem) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(9), dp(5), dp(9), dp(5));
        row.setBackgroundDrawable(roundRect(COLOR_ROW, 10));

        TextView rankText = text(String.valueOf(rank), 13, COLOR_ACCENT, true);
        rankText.setGravity(Gravity.CENTER);
        row.addView(rankText, new LinearLayout.LayoutParams(dp(25), -1));
        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.setGravity(Gravity.CENTER_VERTICAL | Gravity.RIGHT);
        TextView title = text(item.title, 13, COLOR_TEXT, true);
        title.setSingleLine(true);
        labels.addView(title, new LinearLayout.LayoutParams(-1, dp(20)));
        TextView subtitle = text(artistItem ? "לפי תגית Artist" : item.subtitle,
                10, COLOR_SUB, false);
        subtitle.setSingleLine(true);
        labels.addView(subtitle, new LinearLayout.LayoutParams(-1, dp(17)));
        row.addView(labels, new LinearLayout.LayoutParams(0, -1, 1f));

        TextView metric = text(item.plays + " השמעות\n" + formatStatisticsDuration(item.durationMs),
                10, COLOR_ACCENT, true);
        metric.setGravity(Gravity.CENTER);
        row.addView(metric, new LinearLayout.LayoutParams(dp(94), -1));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, dp(52));
        params.setMargins(dp(2), 0, dp(2), dp(6));
        page.addView(row, params);
    }


    private void addSettingsActionRow(LinearLayout page, String heading, String subtitle, final Runnable action) {
        LinearLayout row = new LinearLayout(this); row.setOrientation(LinearLayout.VERTICAL); row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(14), dp(7), dp(14), dp(7)); row.setBackgroundDrawable(createRowSelector()); row.setFocusable(true); row.setClickable(true);
        row.addView(text(heading, 16, COLOR_TEXT, true), new LinearLayout.LayoutParams(-1, dp(25)));
        row.addView(text(subtitle, 12, COLOR_SUB, false), new LinearLayout.LayoutParams(-1, dp(20)));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, dp(64));
        params.setMargins(dp(2), 0, dp(2), dp(9));
        page.addView(row, params);
        row.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { action.run(); } });
    }
    private void launchBackupExport() {
        startBackupExport(null);
    }
    private void openBackupExportPicker() {
        try {
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("application/json");
            intent.putExtra(Intent.EXTRA_TITLE, "NaganMusic44-backup.json");
            startActivityForResult(intent, REQUEST_EXPORT_BACKUP);
        } catch (Exception error) {
            Toast.makeText(this, "לא ניתן לפתוח חלון לשמירת קובץ במכשיר.", Toast.LENGTH_LONG).show();
        }
    }

    private void launchBackupImport() {
        try {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivityForResult(Intent.createChooser(intent, "בחר קובץ גיבוי"), REQUEST_IMPORT_BACKUP);
        } catch (Exception error) {
            try {
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("*/*");
                startActivityForResult(intent, REQUEST_IMPORT_BACKUP);
            } catch (Exception pickerError) {
                Toast.makeText(this, "לא ניתן לפתוח בחירת קובץ במכשיר", Toast.LENGTH_LONG).show();
            }
        }
    }
    private void startBackupExport(final Uri destinationUri) {
        if (backupOperationRunning) {
            Toast.makeText(this, "פעולת גיבוי אחרת כבר מתבצעת", Toast.LENGTH_SHORT).show();
            return;
        }
        backupOperationRunning = true;
        Toast.makeText(this, "מכין קובץ גיבוי...", Toast.LENGTH_SHORT).show();
        Thread worker = new Thread(new Runnable() {
            @Override public void run() {
                try {
                    byte[] data = createBackupBytes();
                    if (destinationUri == null) writeBackupToDownloads(data);
                    else writeBackupToUri(destinationUri, data);
                    handler.post(new Runnable() {
                        @Override public void run() {
                            backupOperationRunning = false;
                            if (!isFinishing()) Toast.makeText(MainActivity.this,
                                    destinationUri == null
                                            ? "הגיבוי נשמר בתיקיית Download"
                                            : "הגיבוי נשמר בהצלחה",
                                    Toast.LENGTH_LONG).show();
                        }
                    });
                } catch (final Exception error) {
                    Log.e(TAG, "Asynchronous backup export failed", error);
                    handler.post(new Runnable() {
                        @Override public void run() {
                            backupOperationRunning = false;
                            if (isFinishing()) return;
                            Toast.makeText(MainActivity.this,
                                    "שמירת הגיבוי נכשלה. מנסה לפתוח חלון שמירה...",
                                    Toast.LENGTH_LONG).show();
                            if (destinationUri == null) openBackupExportPicker();
                            else Toast.makeText(MainActivity.this,
                                    "לא ניתן לכתוב לקובץ שנבחר.", Toast.LENGTH_LONG).show();
                        }
                    });
                }
            }
        }, "nagan-backup-export");
        worker.setPriority(Thread.NORM_PRIORITY - 1);
        worker.start();
    }

    private void writeBackupToDownloads(byte[] data) throws IOException {
        if (!Environment.MEDIA_MOUNTED.equals(Environment.getExternalStorageState()))
            throw new IOException("External storage is not writable");
        File downloads = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        if (downloads == null || (!downloads.exists() && !downloads.mkdirs()) || !downloads.canWrite())
            throw new IOException("Cannot access Downloads directory");
        File target = new File(downloads, "NaganMusic44-backup.json");
        File temporary = new File(downloads, "NaganMusic44-backup.json.tmp");
        File previous = new File(downloads, "NaganMusic44-backup.json.previous");
        FileOutputStream out = new FileOutputStream(temporary, false);
        try {
            out.write(data);
            out.flush();
            out.getFD().sync();
        } finally {
            out.close();
        }
        if (previous.exists() && !previous.delete())
            throw new IOException("Cannot clear previous backup");
        boolean movedOld = false;
        if (target.exists()) {
            if (!target.renameTo(previous)) throw new IOException("Cannot preserve existing backup");
            movedOld = true;
        }
        if (!temporary.renameTo(target)) {
            if (movedOld) previous.renameTo(target);
            throw new IOException("Cannot finalize backup file");
        }
        if (previous.exists()) previous.delete();
    }

    private void writeBackupToUri(Uri uri, byte[] data) throws IOException {
        OutputStream out = null;
        try {
            out = getContentResolver().openOutputStream(uri);
            if (out == null) throw new IOException("No output stream for backup URI");
            out.write(data);
            out.flush();
        } finally {
            if (out != null) try { out.close(); } catch (IOException ignored) { }
        }
    }

    private byte[] createBackupBytes() throws Exception {
        JSONObject backup = new JSONObject();
        backup.put("format", "nagan44-backup");
        backup.put("formatVersion", 2);
        backup.put("appVersion", "2.10.0");
        backup.put("createdAt", System.currentTimeMillis());
        JSONObject values = new JSONObject();
        Map<String, ?> all = getSharedPreferences(PREFS, MODE_PRIVATE).getAll();
        for (Map.Entry<String, ?> entry : all.entrySet()) {
            String key = entry.getKey();
            // The MediaStore snapshot is large and can always be rebuilt by scanning.
            // Excluding it keeps backup creation fast and avoids duplicating the music library.
            if (LIBRARY_CACHE_KEY.equals(key)
                    || LIBRARY_SONG_COUNT_KEY.equals(key)
                    || LIBRARY_ARTIST_COUNT_KEY.equals(key)
                    || LIBRARY_ALBUM_COUNT_KEY.equals(key)
                    || "voice_clarity_enabled".equals(key)
                    || "color_theme_enabled".equals(key)) continue;
            Object value = entry.getValue();
            JSONObject item = new JSONObject();
            if (value instanceof String) { item.put("type", "string"); item.put("value", value); }
            else if (value instanceof Integer) { item.put("type", "int"); item.put("value", value); }
            else if (value instanceof Long) { item.put("type", "long"); item.put("value", value); }
            else if (value instanceof Boolean) { item.put("type", "boolean"); item.put("value", value); }
            else if (value instanceof Float) { item.put("type", "float"); item.put("value", value); }
            else if (value instanceof java.util.Set) {
                item.put("type", "set");
                JSONArray array = new JSONArray();
                for (Object part : (java.util.Set<?>) value) array.put(String.valueOf(part));
                item.put("value", array);
            } else continue;
            values.put(key, item);
        }
        backup.put("preferences", values);
        return backup.toString().getBytes("UTF-8");
    }

    private void exportBackup(final Uri uri) {
        startBackupExport(uri);
    }
    private void importBackup(final Uri uri) {
        if (backupOperationRunning) {
            Toast.makeText(this, "פעולת גיבוי אחרת כבר מתבצעת", Toast.LENGTH_SHORT).show();
            return;
        }
        backupOperationRunning = true;
        Toast.makeText(this, "קורא את קובץ הגיבוי...", Toast.LENGTH_SHORT).show();
        Thread worker = new Thread(new Runnable() {
            @Override public void run() {
                try {
                    final HashMap<String, Object> restored = readBackupPreferences(uri);
                    handler.post(new Runnable() {
                        @Override public void run() {
                            backupOperationRunning = false;
                            if (!isFinishing()) applyBackupPreferences(restored);
                        }
                    });
                } catch (final Exception error) {
                    Log.e(TAG, "Asynchronous backup import failed", error);
                    handler.post(new Runnable() {
                        @Override public void run() {
                            backupOperationRunning = false;
                            if (!isFinishing()) Toast.makeText(MainActivity.this,
                                    "ייבוא הגיבוי נכשל: הקובץ אינו תקין או שלא ניתן לקרוא אותו.",
                                    Toast.LENGTH_LONG).show();
                        }
                    });
                }
            }
        }, "nagan-backup-import");
        worker.setPriority(Thread.NORM_PRIORITY - 1);
        worker.start();
    }

    private HashMap<String, Object> readBackupPreferences(Uri uri) throws Exception {
        InputStream in = null;
        try {
            in = getContentResolver().openInputStream(uri);
            if (in == null) throw new IOException("No input");
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int read;
            int total = 0;
            while ((read = in.read(buffer)) != -1) {
                total += read;
                if (total > 8 * 1024 * 1024) throw new IOException("Backup is too large");
                bytes.write(buffer, 0, read);
            }
            JSONObject backup = new JSONObject(new String(bytes.toByteArray(), "UTF-8"));
            if (!"nagan44-backup".equals(backup.optString("format", "")))
                throw new JSONException("This is not a NaganMusic44 backup");
            if (backup.optInt("formatVersion", 1) > 2)
                throw new JSONException("Backup version is newer");
            JSONObject values = backup.getJSONObject("preferences");
            HashMap<String, Object> restored = new HashMap<String, Object>();
            java.util.Iterator<String> iterator = values.keys();
            while (iterator.hasNext()) {
                String key = iterator.next();
                // Never replace the local library cache with a potentially huge stale snapshot.
                if (LIBRARY_CACHE_KEY.equals(key)
                        || LIBRARY_SONG_COUNT_KEY.equals(key)
                        || LIBRARY_ARTIST_COUNT_KEY.equals(key)
                        || LIBRARY_ALBUM_COUNT_KEY.equals(key)
                        || "voice_clarity_enabled".equals(key)
                        || "color_theme_enabled".equals(key)) continue;
                JSONObject item = values.getJSONObject(key);
                String type = item.optString("type", "");
                Object value = item.opt("value");
                if ("string".equals(type)) restored.put(key,
                        value == null || value == JSONObject.NULL ? "" : String.valueOf(value));
                else if ("int".equals(type) && value instanceof Number) restored.put(key,
                        Integer.valueOf(((Number) value).intValue()));
                else if ("long".equals(type) && value instanceof Number) restored.put(key,
                        Long.valueOf(((Number) value).longValue()));
                else if ("float".equals(type) && value instanceof Number) restored.put(key,
                        Float.valueOf(((Number) value).floatValue()));
                else if ("boolean".equals(type) && value instanceof Boolean) restored.put(key, value);
                else if ("set".equals(type) && value instanceof JSONArray) {
                    HashSet<String> set = new HashSet<String>();
                    JSONArray array = (JSONArray) value;
                    for (int index = 0; index < array.length(); index++) set.add(array.getString(index));
                    restored.put(key, set);
                } else throw new JSONException("Unsupported backup value: " + key);
            }
            return restored;
        } finally {
            if (in != null) try { in.close(); } catch (IOException ignored) { }
        }
    }

    private void applyBackupPreferences(HashMap<String, Object> restored) {
        try {
            android.content.SharedPreferences preferences = getSharedPreferences(PREFS, MODE_PRIVATE);
            String libraryCache = preferences.getString(LIBRARY_CACHE_KEY, "");
            int songCount = preferences.getInt(LIBRARY_SONG_COUNT_KEY, -1);
            int artistCount = preferences.getInt(LIBRARY_ARTIST_COUNT_KEY, -1);
            int albumCount = preferences.getInt(LIBRARY_ALBUM_COUNT_KEY, -1);

            releasePlayer();
            android.content.SharedPreferences.Editor editor = preferences.edit();
            editor.clear();
            if (libraryCache != null && libraryCache.length() > 0)
                editor.putString(LIBRARY_CACHE_KEY, libraryCache);
            if (songCount >= 0) editor.putInt(LIBRARY_SONG_COUNT_KEY, songCount);
            if (artistCount >= 0) editor.putInt(LIBRARY_ARTIST_COUNT_KEY, artistCount);
            if (albumCount >= 0) editor.putInt(LIBRARY_ALBUM_COUNT_KEY, albumCount);
            for (Map.Entry<String, Object> entry : restored.entrySet()) {
                Object value = entry.getValue();
                String key = entry.getKey();
                if (value instanceof String) editor.putString(key, (String) value);
                else if (value instanceof Integer) editor.putInt(key, ((Integer) value).intValue());
                else if (value instanceof Long) editor.putLong(key, ((Long) value).longValue());
                else if (value instanceof Float) editor.putFloat(key, ((Float) value).floatValue());
                else if (value instanceof Boolean) editor.putBoolean(key, ((Boolean) value).booleanValue());
                else if (value instanceof HashSet) {
                    @SuppressWarnings("unchecked") HashSet<String> set = (HashSet<String>) value;
                    editor.putStringSet(key, set);
                }
            }
            if (!editor.commit()) throw new IOException("Could not safely save restored preferences");

            playerPrepared = false;
            currentTrackUnpersistedMs = 0L;
            currentTrackListenMs = 0L;
            releasePlayer();
            currentSong = null;
            queue.clear();
            queueIndex = -1;
            detailLevel = 0;
            navigationStack.clear();
            loadUserPlaylists();
            nightMode = preferences.getBoolean(NIGHT_MODE_KEY, false);
            cachedSongCount = preferences.getInt(LIBRARY_SONG_COUNT_KEY, -1);
            cachedArtistCount = preferences.getInt(LIBRARY_ARTIST_COUNT_KEY, -1);
            cachedAlbumCount = preferences.getInt(LIBRARY_ALBUM_COUNT_KEY, -1);
            browserEntriesCache.clear();
            applyThemePalette();
            if (allSongs.size() > 0) reconcileLibrary(new ArrayList<Song>(allSongs));
            Toast.makeText(this, "הגיבוי שוחזר בהצלחה.", Toast.LENGTH_LONG).show();
            renderSettings();
        } catch (Exception error) {
            Log.e(TAG, "Applying backup failed", error);
            Toast.makeText(this, "שחזור הגיבוי נכשל.", Toast.LENGTH_LONG).show();
        }
    }


    private String resumePositionKey(Song song){return "resume_position_"+(song==null?-1L:song.id);}
    private int getSavedResumePosition(Song song,int duration){
        if(song==null||duration<LONG_TRACK_RESUME_THRESHOLD_MS)return 0;String k=resumePositionKey(song);int p=getSharedPreferences(PREFS,MODE_PRIVATE).getInt(k,0);
        if(p<5000||p>=duration-20000){getSharedPreferences(PREFS,MODE_PRIVATE).edit().remove(k).apply();return 0;}return p;
    }
    private void clearSavedResumePosition(Song song){if(song!=null)getSharedPreferences(PREFS,MODE_PRIVATE).edit().remove(resumePositionKey(song)).apply();}
    private void persistCurrentTrackPosition(MediaPlayer target,int position,int duration){
        if(target==null||target!=player||!playerPrepared||currentSong==null)return;
        android.content.SharedPreferences.Editor ed=getSharedPreferences(PREFS,MODE_PRIVATE).edit();ed.putLong(LAST_SONG_ID_KEY,currentSong.id);
        if(duration<LONG_TRACK_RESUME_THRESHOLD_MS||position<5000||position>=duration-20000)ed.remove(resumePositionKey(currentSong));else ed.putInt(resumePositionKey(currentSong),position);ed.apply();
    }

    private void addNightModeRow(LinearLayout page) {
        addSettingsActionRow(page,
                nightMode ? "☀  מעבר למצב יום" : "☾  הפעלת מצב לילה",
                "שינוי מראה הנגן בין מצב בהיר לכהה",
                new Runnable() {
                    @Override public void run() {
                        nightMode = !nightMode;
                        getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                                .putBoolean(NIGHT_MODE_KEY, nightMode).apply();
                        applyThemePalette();
                        renderSettings();
                    }
                });
    }

    private void applyThemePalette() {
        if(nightMode){
            COLOR_DARK=0xff0b1425; COLOR_BAR=0xff172746; COLOR_ACCENT=0xff69a4ff;
            COLOR_BG=0xff0a1120; COLOR_ROW=0xff16233d; COLOR_TEXT=0xfff2f6ff;
            COLOR_SUB=0xffa9b8d5; COLOR_FOCUS=0xff213b67; COLOR_FOCUS_PRESSED=0xff2b5794;
        }else{
            COLOR_DARK=0xff19345f; COLOR_BAR=0xff244a83; COLOR_ACCENT=0xff286be6;
            COLOR_BG=0xfff1f5fd; COLOR_ROW=0xffffffff; COLOR_TEXT=0xff17263e;
            COLOR_SUB=0xff62748f; COLOR_FOCUS=0xffe1ebff; COLOR_FOCUS_PRESSED=0xffcbdcff;
        }
        applyStatusBarAppearance();
    }

    private void applyStatusBarAppearance() {
        if(Build.VERSION.SDK_INT>=21){
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            int statusColor=nightMode || Build.VERSION.SDK_INT>=23 ? COLOR_BG : COLOR_DARK;
            getWindow().setStatusBarColor(statusColor);
            if(Build.VERSION.SDK_INT>=23){
                int visibility=getWindow().getDecorView().getSystemUiVisibility();
                if(nightMode) visibility &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                else visibility |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                getWindow().getDecorView().setSystemUiVisibility(visibility);
            }
        }else if(Build.VERSION.SDK_INT>=19){
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            View decor = getWindow().getDecorView();
            int visibility = decor.getSystemUiVisibility();
            visibility &= ~(View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
            decor.setSystemUiVisibility(visibility);
        }
    }

    private void setMainContentView(View content) {
        // Keep all app content below the system status bar on KitKat.
        super.setContentView(content);
    }











    private void addHomeRow(LinearLayout page, String title, String subtitle, String detail,
                            String symbol, boolean compact, int compactRowHeight, final Runnable action) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        card.setPadding(dp(compact ? 10 : 13), dp(compact ? 5 : 8),
                dp(compact ? 10 : 13), dp(compact ? 5 : 8));
        card.setBackgroundDrawable(roundedGradientSurface(COLOR_ROW,
                nightMode ? 0xff111d33 : 0xffedf3ff,
                nightMode ? 0xff2b3d60 : 0xffd8e4fa, 16));
        card.setFocusable(true);
        card.setClickable(true);

        TextView icon = text(symbol, compact ? 22 : 25, COLOR_ACCENT, true);
        icon.setGravity(Gravity.CENTER);
        icon.setBackgroundDrawable(roundRect(nightMode ? 0xff20395f : 0xffe3edff, 13));
        int iconSize = compact ? Math.max(34, compactRowHeight - 16) : 46;
        card.addView(icon, new LinearLayout.LayoutParams(dp(iconSize), dp(iconSize)));

        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.setGravity(Gravity.CENTER_VERTICAL | Gravity.RIGHT);
        labels.setPadding(dp(compact ? 8 : 10), 0, dp(6), 0);
        TextView name = text(title, compact ? 15 : 17, COLOR_TEXT, true);
        name.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        name.setSingleLine(true);
        name.setEllipsize(android.text.TextUtils.TruncateAt.END);
        TextView description = text(subtitle, compact ? 11 : 12, COLOR_SUB, false);
        description.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        description.setSingleLine(true);
        description.setEllipsize(android.text.TextUtils.TruncateAt.END);
        TextView count = text(detail, compact ? 10 : 11, COLOR_SUB, false);
        count.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        count.setSingleLine(true);
        count.setEllipsize(android.text.TextUtils.TruncateAt.END);
        labels.addView(name, new LinearLayout.LayoutParams(-1, -2));
        if (subtitle != null && subtitle.length() > 0) {
            labels.addView(description, new LinearLayout.LayoutParams(-1, dp(compact ? 15 : 19)));
        }
        if (detail != null && detail.length() > 0) {
            labels.addView(count, new LinearLayout.LayoutParams(-1, dp(compact ? 13 : 16)));
        }
        card.addView(labels, new LinearLayout.LayoutParams(0, -2, 1f));

        TextView arrow = text("‹", compact ? 22 : 24, COLOR_SUB, true);
        arrow.setGravity(Gravity.CENTER);
        card.addView(arrow, new LinearLayout.LayoutParams(dp(compact ? 18 : 20), -1));

        card.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override public void onFocusChange(View v, boolean hasFocus) {
                v.setBackgroundDrawable(hasFocus
                        ? roundedGradientSurface(COLOR_FOCUS, COLOR_BAR, COLOR_ACCENT, 16)
                        : roundedGradientSurface(COLOR_ROW,
                                nightMode ? 0xff111d33 : 0xffedf3ff,
                                nightMode ? 0xff2b3d60 : 0xffd8e4fa, 16));
                v.setSelected(hasFocus);
            }
        });
        card.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { action.run(); }
        });
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, dp(compact ? compactRowHeight : 73));
        params.bottomMargin = dp(compact ? 2 : 8);
        page.addView(card, params);
    }



    private void addHomeSectionTitle(LinearLayout page, String title, String subtitle) {
        TextView name = text(title, 17, COLOR_TEXT, true);
        name.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        name.setPadding(dp(2), dp(7), dp(2), dp(3));
        page.addView(name, new LinearLayout.LayoutParams(-1, dp(31)));
    }

    private void addHomeHeroCard(LinearLayout page, final Song song) {
        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.HORIZONTAL);
        hero.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        hero.setGravity(Gravity.CENTER_VERTICAL);
        hero.setPadding(dp(12), dp(10), dp(12), dp(10));
        hero.setBackgroundDrawable(roundedGradientSurface(0xff17345e, 0xff315d91, COLOR_ACCENT, 18));
        hero.setFocusable(true);
        hero.setClickable(true);

        RoundImageView art = new RoundImageView(this);
        art.setScaleType(ImageView.ScaleType.CENTER_CROP);
        art.setImageResource(R.drawable.albumart_mp_unknown_new);
        art.setTag(Long.valueOf(song.id));
        hero.addView(art, new LinearLayout.LayoutParams(dp(70), dp(70)));

        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.setGravity(Gravity.CENTER_VERTICAL | Gravity.RIGHT);
        labels.setPadding(dp(10), 0, dp(4), 0);
        TextView eyebrow = text("המשך האזנה", 11, 0xffbdd5ff, true);
        eyebrow.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        labels.addView(eyebrow, new LinearLayout.LayoutParams(-1, dp(18)));
        TextView name = text(displaySongTitle(song.title), 16, 0xffffffff, true);
        name.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        labels.addView(name, new LinearLayout.LayoutParams(-1, dp(25)));
        TextView artist = text(song.artist, 12, 0xffd7e5fa, false);
        artist.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        labels.addView(artist, new LinearLayout.LayoutParams(-1, dp(20)));
        hero.addView(labels, new LinearLayout.LayoutParams(0, -2, 1f));

        hero.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override public void onFocusChange(View view, boolean focused) {
                view.setBackgroundDrawable(focused
                        ? roundedGradientSurface(0xff244b7a, 0xff3d73b1, 0xff9cc4ff, 18)
                        : roundedGradientSurface(0xff17345e, 0xff315d91, COLOR_ACCENT, 18));
                view.animate().scaleX(focused ? 1.015f : 1f)
                        .scaleY(focused ? 1.015f : 1f).setDuration(130L).start();
            }
        });
        hero.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                if (homeScrollView != null) homeScrollPosition = homeScrollView.getScrollY();
                activeTab = TAB_NOW_PLAYING;
                renderNowPlaying();
            }
        });
        hero.setOnLongClickListener(new View.OnLongClickListener() {
            @Override public boolean onLongClick(View view) {
                showSongActions(song);
                return true;
            }
        });
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, dp(96));
        params.bottomMargin = dp(6);
        page.addView(hero, params);
        loadThumbnailAsync(song, art);
    }

    private void addHomeActionCard(LinearLayout page, String title, String subtitle,
                                   String symbol, final int startColor, final int endColor,
                                   final Runnable action) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        card.setPadding(dp(13), dp(7), dp(13), dp(7));
        card.setBackgroundDrawable(roundedGradientSurface(startColor, endColor, 0, 16));
        card.setFocusable(true);
        card.setClickable(true);

        HomeCategoryIcon icon = new HomeCategoryIcon(this, homeIconKind(title));
        icon.setBackgroundDrawable(roundRect(0x2affffff, 13));
        card.addView(icon, new LinearLayout.LayoutParams(dp(43), dp(43)));

        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.setGravity(Gravity.CENTER_VERTICAL | Gravity.RIGHT);
        labels.setPadding(dp(10), 0, dp(3), 0);
        TextView name = text(title, 15, 0xffffffff, true);
        name.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        labels.addView(name, new LinearLayout.LayoutParams(-1, dp(22)));
        card.addView(labels, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView arrow = text("‹", 22, 0xffffffff, true);
        arrow.setGravity(Gravity.CENTER);
        card.addView(arrow, new LinearLayout.LayoutParams(dp(20), -1));

        card.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override public void onFocusChange(View view, boolean focused) {
                view.setBackgroundDrawable(focused
                        ? roundedGradientSurface(endColor, startColor, 0xffa9c9ff, 16)
                        : roundedGradientSurface(startColor, endColor, 0, 16));
                view.animate().scaleX(focused ? 1.012f : 1f)
                        .scaleY(focused ? 1.012f : 1f).setDuration(130L).start();
            }
        });
        card.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                if (homeScrollView != null) homeScrollPosition = homeScrollView.getScrollY();
                action.run();
            }
        });
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, dp(61));
        params.bottomMargin = dp(6);
        page.addView(card, params);
    }

    private void addHomeCategoryCard(LinearLayout page, String title, String subtitle,
                                    String symbol, int startColor, int endColor,
                                    Runnable action) {
        addHomeActionCard(page, title, subtitle, symbol, startColor, endColor, action);
    }

    private LinearLayout addHomeGridRow(LinearLayout page) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.bottomMargin = dp(6);
        page.addView(row, params);
        return row;
    }

    private void addHomeActionTile(LinearLayout parent, String title, String subtitle,
                                   int startColor, int endColor, final Runnable action) {
        LinearLayout tile = new LinearLayout(this);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.CENTER);
        tile.setPadding(dp(5), dp(6), dp(5), dp(5));
        tile.setBackgroundDrawable(roundedGradientSurface(startColor, endColor, 0, 14));
        tile.setFocusable(true);
        tile.setClickable(true);

        HomeCategoryIcon icon = new HomeCategoryIcon(this, homeIconKind(title));
        icon.setBackgroundDrawable(roundRect(0x2affffff, 10));
        tile.addView(icon, new LinearLayout.LayoutParams(dp(34), dp(34)));

        TextView name = text(title, 13, 0xffffffff, true);
        name.setGravity(Gravity.CENTER);
        name.setSingleLine(true);
        tile.addView(name, new LinearLayout.LayoutParams(-1, dp(22)));
        if (subtitle != null && subtitle.trim().length() > 0) {
            TextView details = text(subtitle, 10, 0xffe3eaf5, false);
            details.setGravity(Gravity.CENTER);
            details.setSingleLine(true);
            tile.addView(details, new LinearLayout.LayoutParams(-1, dp(16)));
        }

        tile.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override public void onFocusChange(View view, boolean focused) {
                view.setBackgroundDrawable(focused
                        ? roundedGradientSurface(endColor, startColor, 0xffa9c9ff, 14)
                        : roundedGradientSurface(startColor, endColor, 0, 14));
                view.animate().scaleX(focused ? 1.015f : 1f)
                        .scaleY(focused ? 1.015f : 1f).setDuration(120L).start();
            }
        });
        tile.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                if (homeScrollView != null) homeScrollPosition = homeScrollView.getScrollY();
                action.run();
            }
        });
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(80), 1f);
        params.setMargins(dp(3), 0, dp(3), 0);
        parent.addView(tile, params);
    }

    private void addHomeSongGrid(LinearLayout page, ArrayList<Song> songs) {
        if (songs == null || songs.size() == 0) return;
        for (int i = 0; i < songs.size(); i += 2) {
            LinearLayout row = addHomeGridRow(page);
            addHomeSongTile(row, songs.get(i), songs, i);
            if (i + 1 < songs.size()) {
                addHomeSongTile(row, songs.get(i + 1), songs, i + 1);
            } else {
                View spacer = new View(this);
                row.addView(spacer, new LinearLayout.LayoutParams(0, dp(92), 1f));
            }
        }
    }

    private void addHomeSongTile(LinearLayout parent, final Song song,
                                final ArrayList<Song> playQueue, final int queuePosition) {
        LinearLayout tile = new LinearLayout(this);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.CENTER);
        tile.setPadding(dp(5), dp(5), dp(5), dp(5));
        tile.setBackgroundDrawable(roundedGradientSurface(COLOR_ROW,
                nightMode ? 0xff111d33 : 0xffedf3ff,
                nightMode ? 0xff2b3d60 : 0xffd8e4fa, 12));
        tile.setFocusable(true);
        tile.setClickable(true);

        RoundImageView art = new RoundImageView(this);
        art.setScaleType(ImageView.ScaleType.CENTER_CROP);
        art.setImageResource(R.drawable.albumart_mp_unknown_new);
        art.setTag(Long.valueOf(song.id));
        tile.addView(art, new LinearLayout.LayoutParams(dp(43), dp(43)));

        TextView name = text(displaySongTitle(song.title), 12, COLOR_TEXT, true);
        name.setGravity(Gravity.CENTER);
        name.setSingleLine(true);
        tile.addView(name, new LinearLayout.LayoutParams(-1, dp(19)));
        TextView artist = text(song.artist, 10, COLOR_SUB, false);
        artist.setGravity(Gravity.CENTER);
        artist.setSingleLine(true);
        tile.addView(artist, new LinearLayout.LayoutParams(-1, dp(15)));

        tile.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override public void onFocusChange(View view, boolean focused) {
                view.setBackgroundDrawable(focused
                        ? roundedGradientSurface(COLOR_FOCUS, COLOR_BAR, COLOR_ACCENT, 12)
                        : roundedGradientSurface(COLOR_ROW,
                                nightMode ? 0xff111d33 : 0xffedf3ff,
                                nightMode ? 0xff2b3d60 : 0xffd8e4fa, 12));
                view.animate().scaleX(focused ? 1.012f : 1f)
                        .scaleY(focused ? 1.012f : 1f).setDuration(110L).start();
            }
        });
        tile.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                if (homeScrollView != null) homeScrollPosition = homeScrollView.getScrollY();
                startTrack(new ArrayList<Song>(playQueue), queuePosition, false);
            }
        });
        tile.setOnLongClickListener(new View.OnLongClickListener() {
            @Override public boolean onLongClick(View view) {
                showSongActions(song);
                return true;
            }
        });
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(92), 1f);
        params.setMargins(dp(3), 0, dp(3), 0);
        parent.addView(tile, params);
        loadThumbnailAsync(song, art);
    }



    private void addHomeSongRow(LinearLayout page, final Song song,
                                final ArrayList<Song> playQueue, final int queuePosition) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        row.setPadding(dp(9), dp(6), dp(9), dp(6));
        row.setBackgroundDrawable(roundedGradientSurface(COLOR_ROW,
                nightMode ? 0xff111d33 : 0xffedf3ff,
                nightMode ? 0xff2b3d60 : 0xffd8e4fa, 13));
        row.setFocusable(true);
        row.setClickable(true);

        RoundImageView art = new RoundImageView(this);
        art.setScaleType(ImageView.ScaleType.CENTER_CROP);
        art.setImageResource(R.drawable.albumart_mp_unknown_new);
        art.setTag(Long.valueOf(song.id));
        row.addView(art, new LinearLayout.LayoutParams(dp(47), dp(47)));

        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.setGravity(Gravity.CENTER_VERTICAL | Gravity.RIGHT);
        labels.setPadding(dp(10), 0, dp(4), 0);
        TextView name = text(displaySongTitle(song.title), 14, COLOR_TEXT, true);
        name.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        labels.addView(name, new LinearLayout.LayoutParams(-1, dp(22)));
        TextView artist = text(song.artist, 11, COLOR_SUB, false);
        artist.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        labels.addView(artist, new LinearLayout.LayoutParams(-1, dp(18)));
        row.addView(labels, new LinearLayout.LayoutParams(0, -2, 1f));

        TextView play = text("▶", 15, COLOR_ACCENT, true);
        play.setGravity(Gravity.CENTER);
        row.addView(play, new LinearLayout.LayoutParams(dp(25), -1));

        row.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override public void onFocusChange(View view, boolean focused) {
                view.setBackgroundDrawable(focused
                        ? roundedGradientSurface(COLOR_FOCUS, COLOR_BAR, COLOR_ACCENT, 13)
                        : roundedGradientSurface(COLOR_ROW,
                                nightMode ? 0xff111d33 : 0xffedf3ff,
                                nightMode ? 0xff2b3d60 : 0xffd8e4fa, 13));
                view.animate().scaleX(focused ? 1.01f : 1f)
                        .scaleY(focused ? 1.01f : 1f).setDuration(120L).start();
            }
        });
        row.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                if (homeScrollView != null) homeScrollPosition = homeScrollView.getScrollY();
                startTrack(new ArrayList<Song>(playQueue), queuePosition, false);
            }
        });
        row.setOnLongClickListener(new View.OnLongClickListener() {
            @Override public boolean onLongClick(View view) {
                showSongActions(song);
                return true;
            }
        });
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, dp(61));
        params.bottomMargin = dp(5);
        page.addView(row, params);
        loadThumbnailAsync(song, art);
    }

    private ArrayList<Song> getRecentlyPlayedSongs(int limit) {
        ArrayList<Song> result = new ArrayList<Song>();
        String saved = getSharedPreferences(PREFS, MODE_PRIVATE).getString(RECENT_SONG_IDS_KEY, "");
        if (saved == null || saved.length() == 0) return result;
        String[] values = saved.split(",");
        for (String value : values) {
            if (result.size() >= limit) break;
            long id;
            try { id = Long.parseLong(value.trim()); }
            catch (NumberFormatException ignored) { continue; }
            for (Song song : allSongs) {
                if (song.id == id) { result.add(song); break; }
            }
        }
        return result;
    }

    private ArrayList<Song> getRecentlyAddedSongs(int limit) {
        ArrayList<Song> songs = new ArrayList<Song>(allSongs);
        Collections.sort(songs, new Comparator<Song>() {
            @Override public int compare(Song a, Song b) {
                if (a.dateAdded == b.dateAdded) return 0;
                return a.dateAdded < b.dateAdded ? 1 : -1;
            }
        });
        if (songs.size() > limit) return new ArrayList<Song>(songs.subList(0, limit));
        return songs;
    }

    private ArrayList<Song> getMostPlayedSongs(int limit) {
        ArrayList<Song> songs = new ArrayList<Song>();
        for (Song song : allSongs) if (getCount(song.id) > 0) songs.add(song);
        Collections.sort(songs, new Comparator<Song>() {
            @Override public int compare(Song a, Song b) {
                int plays = getCount(b.id) - getCount(a.id);
                if (plays != 0) return plays;
                return getSongRating(b.id) - getSongRating(a.id);
            }
        });
        if (songs.size() > limit) return new ArrayList<Song>(songs.subList(0, limit));
        return songs;
    }

    private void markSongRecentlyPlayed(Song song) {
        if (song == null) return;
        android.content.SharedPreferences preferences = getSharedPreferences(PREFS, MODE_PRIVATE);
        String saved = preferences.getString(RECENT_SONG_IDS_KEY, "");
        ArrayList<String> ids = new ArrayList<String>();
        ids.add(String.valueOf(song.id));
        if (saved != null && saved.length() > 0) {
            for (String value : saved.split(",")) {
                String clean = value.trim();
                if (clean.length() == 0 || clean.equals(String.valueOf(song.id)) || ids.contains(clean)) continue;
                ids.add(clean);
                if (ids.size() >= 12) break;
            }
        }
        StringBuilder joined = new StringBuilder();
        for (String id : ids) {
            if (joined.length() > 0) joined.append(",");
            joined.append(id);
        }
        preferences.edit().putString(RECENT_SONG_IDS_KEY, joined.toString()).apply();
    }

    private Song representativeSongForEntry(Entry entry) {
        if (entry == null) return null;
        if (entry.song != null) return entry.song;
        if (entry.songs != null && entry.songs.size() > 0) return entry.songs.get(0);
        return null;
    }

    private void loadThumbnailAsync(final Song song, final ImageView target) {
        if (song == null || artworkExecutor.isShutdown()) return;
        final Long songKey = Long.valueOf(song.id);
        if (target != null) target.setTag(songKey);

        Bitmap cached = thumbnailCache.get(songKey);
        if (cached != null && !cached.isRecycled()) {
            if (target != null) {
                target.setImageBitmap(cached);
                if (target == miniArtwork) {
                    miniArtworkTintSource = cached;
                    if (miniPlayer != null) miniPlayer.setBackgroundDrawable(createMiniPlayerBackground(false));
                }
            }
            return;
        }
        if (target != null) target.setImageResource(R.drawable.albumart_mp_unknown_new);

        boolean startRequest;
        Bitmap cachedDuringRegistration;
        synchronized (thumbnailRequests) {
            cachedDuringRegistration = thumbnailCache.get(songKey);
            if (cachedDuringRegistration != null && !cachedDuringRegistration.isRecycled()) {
                startRequest = false;
            } else {
                if (target != null) {
                    ArrayList<java.lang.ref.WeakReference<ImageView>> waiters = thumbnailWaiters.get(songKey);
                    if (waiters == null) {
                        waiters = new ArrayList<java.lang.ref.WeakReference<ImageView>>();
                        thumbnailWaiters.put(songKey, waiters);
                    }
                    boolean found = false;
                    for (java.lang.ref.WeakReference<ImageView> reference : waiters) {
                        if (reference.get() == target) { found = true; break; }
                    }
                    if (!found) waiters.add(new java.lang.ref.WeakReference<ImageView>(target));
                }
                startRequest = thumbnailRequests.add(songKey);
            }
        }
        if (cachedDuringRegistration != null && !cachedDuringRegistration.isRecycled()) {
            if (target != null) target.setImageBitmap(cachedDuringRegistration);
            return;
        }
        if (!startRequest) return;

        try {
            artworkExecutor.submit(new Runnable() {
                @Override public void run() {
                    Bitmap thumbnail = null;
                    ArrayList<java.lang.ref.WeakReference<ImageView>> waitingTargets = null;
                    try {
                        Bitmap source = loadThumbnailArtwork(song);
                        if (source != null && !source.isRecycled()) {
                            int maxSide = 144;
                            float scale = Math.min(1f, maxSide /
                                    (float) Math.max(source.getWidth(), source.getHeight()));
                            if (scale < 1f) {
                                int width = Math.max(1, Math.round(source.getWidth() * scale));
                                int height = Math.max(1, Math.round(source.getHeight() * scale));
                                thumbnail = Bitmap.createScaledBitmap(source, width, height, true);
                            } else thumbnail = source;
                            if (thumbnail != null && !thumbnail.isRecycled()) thumbnailCache.put(songKey, thumbnail);
                        }
                    } catch (RuntimeException error) {
                        Log.w(TAG, "Could not create a library thumbnail for " + song.id, error);
                    } catch (OutOfMemoryError memoryError) {
                        Log.w(TAG, "Not enough memory for a library thumbnail", memoryError);
                        thumbnailCache.evictAll();
                    } finally {
                        synchronized (thumbnailRequests) {
                            thumbnailRequests.remove(songKey);
                            waitingTargets = thumbnailWaiters.remove(songKey);
                        }
                    }

                    final Bitmap result = thumbnail;
                    final ArrayList<java.lang.ref.WeakReference<ImageView>> targets = waitingTargets;
                    if (result == null || Thread.currentThread().isInterrupted()
                            || targets == null || targets.size() == 0) return;
                    handler.post(new Runnable() {
                        @Override public void run() {
                            if (isFinishing()) return;
                            for (java.lang.ref.WeakReference<ImageView> reference : targets) {
                                ImageView imageView = reference.get();
                                if (imageView == null) continue;
                                Object tag = imageView.getTag();
                                if (!(tag instanceof Long) || ((Long) tag).longValue() != song.id
                                        || imageView.getParent() == null) continue;
                                imageView.setImageBitmap(result);
                                if (imageView == miniArtwork) {
                                    miniArtworkTintSource = result;
                                    if (miniPlayer != null) {
                                        miniPlayer.setBackgroundDrawable(createMiniPlayerBackground(false));
                                    }
                                }
                            }
                        }
                    });
                }
            });
        } catch (RuntimeException error) {
            synchronized (thumbnailRequests) {
                thumbnailRequests.remove(songKey);
                thumbnailWaiters.remove(songKey);
            }
            Log.w(TAG, "Could not queue library thumbnail", error);
        }
    }

    private void prefetchUpcomingThumbnails(int position) {
        if (adapter == null || position < 0) return;
        int end = Math.min(adapter.getCount() - 1, position + 7);
        for (int next = position + 1; next <= end; next++) {
            Object value = adapter.getItem(next);
            if (value instanceof Entry) {
                Song representative = representativeSongForEntry((Entry) value);
                if (representative != null) loadThumbnailAsync(representative, null);
            }
        }
    }

    private void animateScreenEntrance(View view) {
        if (view == null || Build.VERSION.SDK_INT < 12) return;
        view.setAlpha(0.96f);
        view.animate().alpha(1f).setDuration(170L).start();
    }

    private void openHomeCategory(int tab, String title) {
        if (homeScrollView != null) homeScrollPosition = homeScrollView.getScrollY();
        browserBannerSong = null;
        browserBannerKind = null;
        browserBannerRequestToken++;
        activeTab = tab;
        detailLevel = 0;
        navigationStack.clear();
        populateBrowser();
        detailLevel = 1;
        detailTitle = title;
        selectedPosition = 0;
        renderBrowser();
    }


    private void addBrowserArtworkBanner(LinearLayout container, String title, Song song) {
        final FrameLayout banner = new FrameLayout(this);
        browserBannerView = banner;
        banner.setBackgroundColor(COLOR_DARK);
        TextView overlay = text(title, 23, 0xffffffff, true);
        overlay.setGravity(Gravity.RIGHT | Gravity.BOTTOM);
        overlay.setPadding(dp(15), dp(10), dp(15), dp(12));
        overlay.setShadowLayer(dp(4), 0f, dp(2), 0xdd000000);
        overlay.setSingleLine(true);
        overlay.setEllipsize(android.text.TextUtils.TruncateAt.END);
        banner.addView(overlay, new FrameLayout.LayoutParams(-1, -1));
        container.addView(banner, new LinearLayout.LayoutParams(-1, dp(91)));
        loadBrowserBannerArtwork(song, banner);
    }

    private void loadBrowserBannerArtwork(final Song song, final FrameLayout target) {
        if (song == null || artworkExecutor.isShutdown()) return;
        final int token = ++browserBannerRequestToken;
        try {
            artworkExecutor.submit(new Runnable() {
                @Override public void run() {
                    Bitmap blurred = null;
                    try {
                        Bitmap source = loadArtwork(song);
                        if (source != null && !source.isRecycled()) blurred = createBlurredDarkArtwork(source);
                    } catch (RuntimeException error) {
                        Log.w(TAG, "Could not prepare artist / album banner", error);
                    } catch (OutOfMemoryError memoryError) {
                        Log.w(TAG, "Not enough memory for artist / album banner", memoryError);
                    }
                    final Bitmap result = blurred;
                    if (result == null || Thread.currentThread().isInterrupted()) return;
                    handler.post(new Runnable() {
                        @Override public void run() {
                            if (!isFinishing() && token == browserBannerRequestToken
                                    && browserBannerView == target && target.getParent() != null) {
                                target.setBackgroundDrawable(new DarkArtworkDrawable(result));
                            }
                        }
                    });
                }
            });
        } catch (RuntimeException error) {
            Log.w(TAG, "Could not queue artist / album banner", error);
        }
    }

    private void renderBrowser() {
        browserBannerRequestToken++;
        browserBannerView = null;
        showingSettings = false;
        showingStatistics = false;
        statisticsScrollView = null;
        if (detailLevel == 0) { renderHomeScreen(); return; }
        if (activeTab == TAB_NOW_PLAYING) { renderNowPlaying(); return; }
        showingNowPlaying = false;
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(COLOR_BG);

        toolbar = new LinearLayout(this);
        toolbar.setOrientation(LinearLayout.HORIZONTAL);
        toolbar.setGravity(Gravity.CENTER_VERTICAL);
        toolbar.setPadding(dp(8), 0, dp(8), 0);
        toolbar.setBackgroundColor(COLOR_DARK);
        toolbarBack = text("‹", 25, 0xffffffff, true);
        toolbarBack.setGravity(Gravity.CENTER);
        toolbarBack.setFocusable(false);
        toolbarBack.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { onBackPressed(); }
        });
        toolbar.addView(toolbarBack, new LinearLayout.LayoutParams(dp(36), -1));
        toolbarTitle = text(activeTab == TAB_ARTISTS && detailLevel == 2 ? "" : detailTitle, 18, 0xffffffff, true);
        toolbarTitle.setGravity(Gravity.CENTER_VERTICAL | Gravity.RIGHT);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(0, -1, 1);
        toolbar.addView(toolbarTitle, titleParams);
        TextView refresh = text("⟳", 22, COLOR_ACCENT, true);
        refresh.setGravity(Gravity.CENTER);
        refresh.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                try { loadLibraryAsync(); }
                catch (RuntimeException error) { reportUiError("רענון הספרייה", error); }
            }
        });
        toolbar.addView(refresh, new LinearLayout.LayoutParams(dp(36), -1));
        root.addView(toolbar, new LinearLayout.LayoutParams(-1, dp(36)));

        listView = new ListView(this);
        listView.setCacheColorHint(0x00000000);
        listView.setBackgroundColor(COLOR_BG);
        listView.setDivider(new android.graphics.drawable.ColorDrawable(COLOR_BG));
        listView.setDividerHeight(dp(6));
        listView.setSelector(createRowSelector());
        listView.setFocusable(true);
        listView.setFocusableInTouchMode(true);
        listView.setItemsCanFocus(false);
        listView.setChoiceMode(ListView.CHOICE_MODE_SINGLE);
        // Populate the shared browser model before creating the adapter.
        // Each adapter receives its own snapshot so the previous ListView's
        // item count is never changed behind its back during screen navigation.
        populateBrowser();
        adapter = new BrowserAdapter(new ArrayList<Entry>(visibleEntries));
        LinearLayout browserContent = new LinearLayout(this);
        browserContent.setOrientation(LinearLayout.VERTICAL);
        if (browserBannerSong != null
                && ("artist".equals(browserBannerKind) || "album".equals(browserBannerKind))) {
            addBrowserArtworkBanner(browserContent, detailTitle, browserBannerSong);
        }
        if (detailLevel == 1 && activeTab == TAB_SONGS) {
            final EditText search = new EditText(this);
            search.setSingleLine(true);
            search.setFocusable(true);
            search.setFocusableInTouchMode(true);
            search.setMinHeight(dp(42));
            search.setTextSize(16);
            search.setHint("חיפוש שירים");
            search.setTextColor(COLOR_TEXT);
            search.setHintTextColor(COLOR_SUB);
            search.setPadding(dp(12), 0, dp(12), 0);
            search.setBackgroundDrawable(roundRect(COLOR_ROW, 7));
            LinearLayout.LayoutParams searchParams = new LinearLayout.LayoutParams(-1, dp(46));
            searchParams.setMargins(dp(8), dp(7), dp(8), dp(7));
            browserContent.addView(search, searchParams);
            search.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence value, int start, int count, int after) { }
                @Override public void onTextChanged(CharSequence value, int start, int before, int count) {
                    if (adapter != null) {
                        selectedPosition = 0;
                        adapter.filter(value.toString());
                        if (listView != null) listView.setSelection(0);
                    }
                }
                @Override public void afterTextChanged(Editable value) { }
            });
        }
        listView.setAdapter(adapter);
        browserContent.addView(listView, new LinearLayout.LayoutParams(-1, 0, 1));
        root.addView(browserContent, new LinearLayout.LayoutParams(-1, 0, 1));
        listView.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                int dataPosition = position - listView.getHeaderViewsCount();
                if (dataPosition < 0 || adapter == null || dataPosition >= adapter.getCount()) return;
                int previous = selectedPosition;
                selectedPosition = dataPosition;
                if (previous >= 0) {
                    int oldChild = previous + listView.getHeaderViewsCount() - listView.getFirstVisiblePosition();
                    if (oldChild >= 0 && oldChild < listView.getChildCount()) {
                        listView.getChildAt(oldChild).setSelected(false);
                    }
                }
                if (view != null) view.setSelected(true);
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        });
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                int dataPosition = position - listView.getHeaderViewsCount();
                if (dataPosition < 0) return;
                selectedPosition = dataPosition;
                if (view != null) view.setSelected(true);
                if (adapter != null) adapter.notifyDataSetChanged();
                handleEntryClick(dataPosition);
            }
        });
        listView.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                int dataPosition = position - listView.getHeaderViewsCount();
                if (adapter == null || dataPosition < 0 || dataPosition >= adapter.getCount()) return false;
                Object selected = adapter.getItem(dataPosition);
                if (!(selected instanceof Entry)) return false;
                Entry entry = (Entry) selected;
                if (entry.type == Entry.TYPE_SONG && entry.song != null) {
                    showSongActions(entry.song);
                    return true;
                }
                if (entry.type == Entry.TYPE_ARTIST || entry.type == Entry.TYPE_ALBUM
                        || entry.type == Entry.TYPE_ARTIST_ALBUM || entry.type == Entry.TYPE_PLAYLIST) {
                    showEntryShuffleActions(entry);
                    return true;
                }
                return false;
            }
        });

        miniPlayer = createMiniPlayer();
        root.addView(miniPlayer, new LinearLayout.LayoutParams(-1, dp(60)));
        setMainContentView(root);
        animateScreenEntrance(root);
        updateTabs();
        listView.requestFocus();
        if (selectedPosition >= 0 && selectedPosition < (adapter == null ? 0 : adapter.getCount())) listView.setSelection(selectedPosition + listView.getHeaderViewsCount());
    }

    private void addTab(String label, final int tab) {
        TextView item = text(label, 14, COLOR_TEXT, true);
        item.setGravity(Gravity.CENTER);
        item.setPadding(dp(13), 0, dp(13), 0);
        item.setFocusable(true);
        item.setBackgroundDrawable(createTabSelector());
        item.setSelected(tab == activeTab);
        item.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                try {
                    switchToTab(tab);
                } catch (RuntimeException error) {
                    reportUiError("מעבר בין לשוניות", error);
                }
            }
        });
        tabsRow.addView(item, new LinearLayout.LayoutParams(-2, -1));
    }

    private void switchToTab(final int tab) {
        if (detailLevel != 0) {
            detailLevel = 0;
            navigationStack.clear();
        }
        browserBannerSong = null;
        browserBannerKind = null;
        browserBannerRequestToken++;
        activeTab = tab;
        if (tab != TAB_NOW_PLAYING) lastContentTab = tab;
        selectedPosition = 0;
        if (tab == TAB_NOW_PLAYING) {
            tabLoadToken++;
            renderNowPlaying();
            return;
        }
        if (tab == TAB_PLAYLISTS || browserEntriesCache.containsKey(tab)) {
            tabLoadToken++;
            renderBrowser();
            return;
        }

        final int token = ++tabLoadToken;
        final int revision = libraryRevision;
        final ArrayList<Song> snapshot = new ArrayList<Song>(allSongs);
        Thread worker = new Thread(new Runnable() {
            @Override public void run() {
                final HashMap<Integer, ArrayList<Entry>> prepared = prepareBaseBrowserEntries(snapshot);
                handler.post(new Runnable() {
                    @Override public void run() {
                        if (isFinishing() || token != tabLoadToken || revision != libraryRevision
                                || activeTab != tab) return;
                        browserEntriesCache.putAll(prepared);
                        renderBrowser();
                    }
                });
            }
        }, "nagan-tab-switch");
        worker.setPriority(Thread.NORM_PRIORITY);
        worker.start();
        // Do not rebuild the old list on the UI thread while the new tab is prepared.
        updateTabs();
    }

    private void updateTabs() {
        if (tabsRow == null) return;
        for (int i = 0; i < tabsRow.getChildCount(); i++) {
            TextView tab = (TextView) tabsRow.getChildAt(i);
            tab.setTextColor(i == activeTab ? COLOR_ACCENT : COLOR_TEXT);
            tab.setSelected(i == activeTab);
        }
    }

    private void populateBrowser() {
        // Detailed lists are already held in visibleEntries by showEntries().
        if (detailLevel > 0) return;

        visibleEntries.clear();
        ArrayList<Entry> cached = browserEntriesCache.get(activeTab);
        if (cached != null) {
            visibleEntries.addAll(cached);
            return;
        }

        if (activeTab == TAB_SONGS) {
            for (Song song : allSongs) visibleEntries.add(Entry.song(song));
        } else if (activeTab == TAB_ARTISTS) {
            Map<String, ArrayList<Song>> artists = artistIndex();
            ArrayList<String> names = new ArrayList<String>(artists.keySet());
            Collections.sort(names, STRING_SORT);
            for (String name : names) visibleEntries.add(Entry.artist(name, artists.get(name)));
        } else if (activeTab == TAB_ALBUMS) {
            ArrayList<AlbumGroup> albums = albumGroups(allSongs);
            for (AlbumGroup album : albums) visibleEntries.add(Entry.album(album.title, artistLabel(album.songs), album.songs));
        } else if (activeTab == TAB_MIXES) {
            addMoodEntries(visibleEntries);
        } else {
            for (int i = 0; i < customPlaylists.size(); i++) {
                UserPlaylist playlist = customPlaylists.get(i);
                visibleEntries.add(Entry.playlist(playlist.name, playlist.songIds.size() + " שירים", CUSTOM_PLAYLIST_BASE + i));
            }
            visibleEntries.add(Entry.playlist("האהובים", "שירים בדירוג 4–5 כוכבים", PLAYLIST_FAVORITES));
            visibleEntries.add(Entry.playlist("הסגנון שלך", "שירים נוספים מאמנים שאהבת", PLAYLIST_YOUR_STYLE));
            visibleEntries.add(Entry.playlist("המושמעים ביותר", "השירים המושמעים ביותר לפי מספר השמעות", 1));
            visibleEntries.add(Entry.playlist("כל השירים", allSongs.size() + " שירים", 2));
            visibleEntries.add(Entry.playlist("נוספו לאחרונה", "השירים שנוספו למכשיר לאחרונה", 3));
        }
        browserEntriesCache.put(activeTab, new ArrayList<Entry>(visibleEntries));
    }

    private void addMoodEntries(ArrayList<Entry> entries) {
        entries.add(moodEntry("שמח", "מז'ורי וקצב בינוני־מהיר", MIX_HAPPY));
        entries.add(moodEntry("עצוב", "מינורי וקצב איטי־מתון", MIX_SAD));
        entries.add(moodEntry("מהורהר", "מינורי וקצב מתון", MIX_THOUGHTFUL));
        entries.add(moodEntry("רגוע", "קצב איטי", MIX_RELAXED));
        entries.add(moodEntry("אנרגטי", "קצב מהיר", MIX_ENERGETIC));
        entries.add(moodEntry("דרמטי", "מינורי וקצב מהיר", MIX_DRAMATIC));
        SuperMixStats stats = getSuperMixStats();
        String detail = moodTagScanRunning
                ? "סורק נתוני סגנון ומצב רוח..."
                : stats.ready
                        ? "מוכן · מבוסס על " + stats.distinctTracks + " שירים שנשמעו"
                        : "נעול עד 10 שירים שונים ו־30 השמעות · כרגע " + stats.distinctTracks
                                + "/10 שירים ו־" + stats.totalPlays + "/30 השמעות";
        entries.add(Entry.action("סופר מיקס", "התאמה אישית לפי השירים, האמנים, הסגנונות ומצבי הרוח שלך · " + detail, MIX_SUPER));
    }

    private Entry moodEntry(String title, String subtitle, int moodId) {
        ArrayList<Song> candidates = moodMixIndex.get(moodId);
        int count = candidates == null ? 0 : candidates.size();
        String detail = moodTagScanRunning ? "סורק תגיות..." : count + " שירים מתאימים";
        return Entry.action(title, subtitle + " · " + detail, moodId);
    }

    private ArrayList<Integer> moodIdsForSong(Song song) {
        ArrayList<Integer> result = new ArrayList<Integer>();
        if (song == null) return result;
        int mode = keyMode(song.key);
        int bpm = song.bpm;
        boolean hasBpm = bpm >= 30 && bpm <= 300;
        if (mode == 0 && (!hasBpm || (bpm >= 95 && bpm <= 155))) result.add(MIX_HAPPY);
        if (mode == 1 && (!hasBpm || bpm <= 105)) result.add(MIX_SAD);
        if (mode == 1 && (!hasBpm || (bpm >= 75 && bpm <= 125))) result.add(MIX_THOUGHTFUL);
        if (hasBpm && bpm <= 95) result.add(MIX_RELAXED);
        if (hasBpm && bpm >= 120) result.add(MIX_ENERGETIC);
        if (mode == 1 && hasBpm && bpm >= 105) result.add(MIX_DRAMATIC);
        return result;
    }

    /** Returns 0 for major, 1 for minor, and -1 when the key format is unknown. */
    private int keyMode(String rawKey) {
        if (rawKey == null) return -1;
        String value = rawKey.trim().toLowerCase(Locale.US).replace(" ", "");
        if (value.length() == 0) return -1;
        if (value.contains("minor") || value.endsWith("min")) return 1;
        if (value.contains("major") || value.endsWith("maj")) return 0;

        char suffix = value.charAt(value.length() - 1);
        if (suffix == 'a' || suffix == 'b' || suffix == 'm' || suffix == 'd') {
            String number = value.substring(0, value.length() - 1);
            try {
                int circleNumber = Integer.parseInt(number);
                if (circleNumber >= 1 && circleNumber <= 12) {
                    return (suffix == 'a' || suffix == 'm') ? 1 : 0;
                }
            } catch (NumberFormatException ignored) { }
        }

        if (suffix == 'm' && value.length() >= 2) {
            String note = value.substring(0, value.length() - 1);
            if (isMusicNote(note)) return 1;
        }
        return isMusicNote(value) ? 0 : -1;
    }

    private boolean isMusicNote(String value) {
        if (value == null || value.length() < 1 || value.length() > 2) return false;
        char note = value.charAt(0);
        if (note < 'a' || note > 'g') return false;
        return value.length() == 1 || value.charAt(1) == '#' || value.charAt(1) == 'b';
    }

    private void openMoodMix(int moodId) {
        ArrayList<Song> candidates = moodMixIndex.get(moodId);
        if (candidates == null || candidates.size() == 0) {
            String message = moodTagScanRunning
                    ? "תגיות הסולם וה־BPM עדיין נסרקות, נסה שוב בעוד רגע"
                    : "לא נמצאו שירים עם תגיות מתאימות למיקס הזה";
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            return;
        }
        ArrayList<Song> randomized = new ArrayList<Song>(candidates);
        Collections.shuffle(randomized, random);
        // Pick a fresh random subset on every entry, up to 35 tracks.
        int mixSize = Math.min(35, randomized.size());
        ArrayList<Song> mix = new ArrayList<Song>(randomized.subList(0, mixSize));
        showTrackList("מיקס " + moodTitle(moodId), mix);
    }

    private SuperMixStats getSuperMixStats() {
        SuperMixStats stats = new SuperMixStats();
        for (Song song : allSongs) {
            int count = getCount(song.id);
            if (count <= 0) continue;
            stats.distinctTracks++;
            stats.totalPlays += count;
            if (count > stats.maxPlayCount) stats.maxPlayCount = count;
        }
        stats.ready = stats.distinctTracks >= SUPER_MIX_MIN_TRACKS
                && stats.totalPlays >= SUPER_MIX_MIN_PLAYS;
        return stats;
    }

    private void openSuperMix() {
        final SuperMixStats stats = getSuperMixStats();
        if (!stats.ready) {
            Toast.makeText(this, "עדיין אין מספיק נתוני האזנה לסופר מיקס. דרושים לפחות "
                    + SUPER_MIX_MIN_TRACKS + " שירים שונים ו־" + SUPER_MIX_MIN_PLAYS
                    + " השמעות. כרגע: " + stats.distinctTracks + " שירים ו־"
                    + stats.totalPlays + " השמעות.", Toast.LENGTH_LONG).show();
            return;
        }
        if (moodTagScanRunning) {
            Toast.makeText(this, "סריקת תגיות הסגנון ומצב הרוח עדיין מתבצעת. נסה שוב לאחר סיומה.", Toast.LENGTH_LONG).show();
            return;
        }
        if (allSongs.size() == 0) return;

        final HashMap<String, Double> artistPreferences = new HashMap<String, Double>();
        final HashMap<String, Double> regularArtistRatingPreferences = new HashMap<String, Double>();
        final HashSet<String> ratedArtistsAdded = new HashSet<String>();
        final HashMap<String, Double> genrePreferences = new HashMap<String, Double>();
        final HashMap<Integer, Double> moodPreferences = new HashMap<Integer, Double>();
        for (Song song : allSongs) {
            int count = getCount(song.id);
            if (count > 0) {
                double weight = 1.0 + Math.log(1.0 + count);
                String artistCredit = artistCreditForSong(song);
                for (String artist : splitArtists(artistCredit)) {
                    addPreference(artistPreferences, artist.toLowerCase(Locale.US), weight);
                }
                for (String genre : genreTokens(song.genre)) addPreference(genrePreferences, genre, weight);
                for (Integer moodId : moodIdsForSong(song)) {
                    Double old = moodPreferences.get(moodId);
                    moodPreferences.put(moodId, (old == null ? 0.0 : old.doubleValue()) + weight);
                }
            }
            // Ratings are looked up only through the regular Artist tag, never Album Artist.
            for (String artist : splitArtists(artistCreditForYourStyleSong(song))) {
                String key = normalizeArtistRatingName(artist);
                if (key.length() == 0 || "אמן לא ידוע".equals(key) || !ratedArtistsAdded.add(key)) continue;
                int rating = getArtistRating(key);
                if (rating > 0) addPreference(regularArtistRatingPreferences, key, (double) rating);
            }
        }

        double maxArtist = maxPreference(artistPreferences);
        double maxRatedArtist = maxPreference(regularArtistRatingPreferences);
        double maxGenre = maxPreference(genrePreferences);
        double maxMood = maxPreference(moodPreferences);
        double maxDirect = Math.log(1.0 + Math.max(1, stats.maxPlayCount));
        ArrayList<Song> remaining = new ArrayList<Song>(allSongs);
        ArrayList<Song> mix = new ArrayList<Song>();
        int mixSize = Math.min(35, remaining.size());
        while (mix.size() < mixSize && remaining.size() > 0) {
            double totalWeight = 0.0;
            double[] weights = new double[remaining.size()];
            for (int i = 0; i < remaining.size(); i++) {
                Song candidate = remaining.get(i);
                int count = getCount(candidate.id);
                double direct = count > 0 ? Math.log(1.0 + count) / maxDirect : 0.0;
                double artistAffinity = 0.0;
                String credit = artistCreditForSong(candidate);
                for (String artist : splitArtists(credit)) {
                    artistAffinity = Math.max(artistAffinity, preferenceValue(artistPreferences,
                            artist.toLowerCase(Locale.US), maxArtist));
                }
                double artistRatingAffinity = 0.0;
                for (String artist : splitArtists(artistCreditForYourStyleSong(candidate))) {
                    artistRatingAffinity = Math.max(artistRatingAffinity,
                            preferenceValue(regularArtistRatingPreferences,
                                    normalizeArtistRatingName(artist), maxRatedArtist));
                }
                double genreAffinity = 0.0;
                for (String genre : genreTokens(candidate.genre)) {
                    genreAffinity = Math.max(genreAffinity, preferenceValue(genrePreferences, genre, maxGenre));
                }
                double moodAffinity = 0.0;
                for (Integer moodId : moodIdsForSong(candidate)) {
                    Double value = moodPreferences.get(moodId);
                    if (value != null && maxMood > 0) moodAffinity = Math.max(moodAffinity, value / maxMood);
                }
                double score = 1.0 + 4.5 * direct + 3.25 * artistAffinity
                        + 2.75 * artistRatingAffinity + 2.5 * genreAffinity + 2.25 * moodAffinity;
                score *= 0.85 + random.nextDouble() * 0.30;
                weights[i] = score;
                totalWeight += score;
            }
            double chosen = random.nextDouble() * totalWeight;
            int selected = weights.length - 1;
            for (int i = 0; i < weights.length; i++) {
                chosen -= weights[i];
                if (chosen <= 0.0) { selected = i; break; }
            }
            mix.add(remaining.remove(selected));
        }
        showTrackList("סופר מיקס", mix);
    }

    private void addPreference(Map<String, Double> preferences, String key, double weight) {
        if (key == null || key.trim().length() == 0) return;
        Double old = preferences.get(key);
        preferences.put(key, (old == null ? 0.0 : old.doubleValue()) + weight);
    }

    private ArrayList<String> genreTokens(String rawGenre) {
        ArrayList<String> result = new ArrayList<String>();
        if (rawGenre == null) return result;
        String[] values = rawGenre.toLowerCase(Locale.US).split("[,;/|]");
        for (String value : values) {
            String genre = value.trim();
            if (genre.length() > 0 && !result.contains(genre)) result.add(genre);
        }
        return result;
    }

    private double maxPreference(Map<?, Double> preferences) {
        double max = 0.0;
        for (Double value : preferences.values()) if (value != null && value > max) max = value;
        return max;
    }

    private double preferenceValue(Map<String, Double> preferences, String key, double max) {
        if (key == null || max <= 0.0) return 0.0;
        Double value = preferences.get(key);
        return value == null ? 0.0 : Math.min(1.0, value / max);
    }

    private String moodTitle(int moodId) {
        switch (moodId) {
            case MIX_HAPPY: return "שמח";
            case MIX_SAD: return "עצוב";
            case MIX_THOUGHTFUL: return "מהורהר";
            case MIX_RELAXED: return "רגוע";
            case MIX_ENERGETIC: return "אנרגטי";
            case MIX_DRAMATIC: return "דרמטי";
            default: return "מותאם";
        }
    }

    /** Build the heavy song, artist and album tabs away from the UI thread. */
    private HashMap<Integer, ArrayList<Entry>> prepareBaseBrowserEntries(List<Song> songs) {
        HashMap<Integer, ArrayList<Entry>> result = new HashMap<Integer, ArrayList<Entry>>();

        ArrayList<Entry> songEntries = new ArrayList<Entry>();
        for (Song song : songs) songEntries.add(Entry.song(song));
        result.put(TAB_SONGS, songEntries);

        Map<String, ArrayList<Song>> artists = artistIndex(songs);
        ArrayList<String> artistNames = new ArrayList<String>(artists.keySet());
        Collections.sort(artistNames, STRING_SORT);
        ArrayList<Entry> artistEntries = new ArrayList<Entry>();
        for (String name : artistNames) artistEntries.add(Entry.artist(name, artists.get(name)));
        result.put(TAB_ARTISTS, artistEntries);

        ArrayList<Entry> albumEntries = new ArrayList<Entry>();
        ArrayList<AlbumGroup> albums = albumGroups(songs);
        for (AlbumGroup album : albums) albumEntries.add(Entry.album(album.title, artistLabel(album.songs), album.songs));
        result.put(TAB_ALBUMS, albumEntries);
        return result;
    }


    private void updateCachedLibraryCounts(HashMap<Integer, ArrayList<Entry>> preparedEntries, int songCount) {
        ArrayList<Entry> artists = preparedEntries.get(TAB_ARTISTS);
        ArrayList<Entry> albums = preparedEntries.get(TAB_ALBUMS);
        cachedSongCount = songCount;
        cachedArtistCount = artists == null ? 0 : artists.size();
        cachedAlbumCount = albums == null ? 0 : albums.size();
        getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                .putInt(LIBRARY_SONG_COUNT_KEY, cachedSongCount)
                .putInt(LIBRARY_ARTIST_COUNT_KEY, cachedArtistCount)
                .putInt(LIBRARY_ALBUM_COUNT_KEY, cachedAlbumCount).apply();
    }

    private void prepareBrowserEntriesCacheAsync(final ArrayList<Song> snapshot) {
        final int revision = libraryRevision;
        Thread worker = new Thread(new Runnable() {
            @Override public void run() {
                final HashMap<Integer, ArrayList<Entry>> prepared = prepareBaseBrowserEntries(snapshot);
                handler.post(new Runnable() {
                    @Override public void run() {
                        if (isFinishing() || revision != libraryRevision || snapshot.size() != allSongs.size()) return;
                        browserEntriesCache.putAll(prepared);
                    }
                });
            }
        }, "nagan-browser-cache");
        worker.setPriority(Thread.MIN_PRIORITY);
        worker.start();
    }

    private void showEntries(String title, ArrayList<Entry> entries) {
        showEntries(title, entries, null, null);
    }

    private void showEntries(String title, ArrayList<Entry> entries, String bannerKind, Song bannerSong) {
        if (detailLevel > 0) pushBrowserNavigationState();
        detailLevel++;
        detailTitle = title;
        browserBannerKind = bannerKind;
        browserBannerSong = bannerSong;
        visibleEntries.clear();
        visibleEntries.addAll(entries);
        selectedPosition = 0;
        renderBrowser();
    }

    private void pushBrowserNavigationState() {
        BrowserNavigationState state = new BrowserNavigationState();
        state.detailLevel = detailLevel;
        state.title = detailTitle;
        state.entries = new ArrayList<Entry>(visibleEntries);
        state.selectedPosition = selectedPosition;
        state.bannerSong = browserBannerSong;
        state.bannerKind = browserBannerKind;
        if (listView != null) {
            state.firstVisiblePosition = Math.max(0, listView.getFirstVisiblePosition());
            View firstVisible = listView.getChildAt(0);
            state.firstVisibleTop = firstVisible == null ? 0 : firstVisible.getTop();
            state.hasScrollPosition = true;
        }
        navigationStack.add(state);
    }

    private void restoreBrowserNavigationState(BrowserNavigationState state) {
        if (state == null) return;
        detailLevel = state.detailLevel;
        detailTitle = state.title;
        browserBannerSong = state.bannerSong;
        browserBannerKind = state.bannerKind;
        visibleEntries.clear();
        if (state.entries != null) visibleEntries.addAll(state.entries);
        selectedPosition = Math.max(0, state.selectedPosition);
        renderBrowser();
        final ListView restoredList = listView;
        if (state.hasScrollPosition && restoredList != null) {
            final int firstPosition = state.firstVisiblePosition;
            final int firstTop = state.firstVisibleTop;
            final int selected = selectedPosition;
            restoredList.post(new Runnable() {
                @Override public void run() {
                    if (restoredList == listView) {
                        restoredList.setSelectionFromTop(firstPosition, firstTop);
                        selectedPosition = selected;
                    }
                }
            });
        }
    }

    private void showTrackList(String title, ArrayList<Song> songs) {
        ArrayList<Entry> entries = new ArrayList<Entry>();
        for (Song s : songs) entries.add(Entry.song(s));
        showEntries(title, entries);
    }

    private void showTrackListWithBanner(String title, ArrayList<Song> songs,
                                         String bannerKind, Song bannerSong) {
        ArrayList<Entry> entries = new ArrayList<Entry>();
        for (Song song : songs) entries.add(Entry.song(song));
        showEntries(title, entries, bannerKind, bannerSong);
    }

    private void handleEntryClick(int position) {
        try {
            onEntrySelected(position);
        } catch (RuntimeException error) {
            reportUiError("פתיחת פריט", error);
        }
    }

    private void reportUiError(String action, RuntimeException error) {
        Log.e(TAG, action + " failed", error);
        String detail = error.getClass().getSimpleName();
        String message = error.getMessage();
        if (message != null && message.length() > 0) detail += ": " + message;
        Toast.makeText(this, "שגיאה בפתיחת הפריט (" + detail + ")", Toast.LENGTH_LONG).show();
    }

    private void onEntrySelected(int position) {
        ArrayList<Entry> selectionEntries = adapter == null ? visibleEntries : adapter.entries;
        if (position < 0 || position >= selectionEntries.size()) return;
        selectedPosition = position;
        Entry entry = selectionEntries.get(position);
        if (entry == null) return;

        if (entry.type == Entry.TYPE_ACTION) {
            if (entry.actionId == 1) promptCreatePlaylist(null);
            else if (entry.actionId == 2) launchPlaylistPicker();
            else if (entry.actionId == MIX_SUPER) openSuperMix();
            else if (entry.actionId >= MIX_ACTION_BASE) openMoodMix(entry.actionId);
        } else if (entry.type == Entry.TYPE_SONG) {
            if (entry.song == null) return;
            ArrayList<Song> playQueue = new ArrayList<Song>();
            for (Entry e : selectionEntries) {
                if (e != null && e.type == Entry.TYPE_SONG && e.song != null) playQueue.add(e.song);
            }
            int index = playQueue.indexOf(entry.song);
            if (index >= 0) startTrack(playQueue, index, detailLevel > 0);
        } else if (entry.type == Entry.TYPE_ARTIST) {
            ArrayList<Song> artistSongs = entry.songs == null
                    ? new ArrayList<Song>() : new ArrayList<Song>(entry.songs);
            ArrayList<AlbumGroup> albums = albumGroups(artistSongs);
            Song artistBackdrop = artistSongs.size() > 0 ? artistSongs.get(0) : null;
            if (albums.size() > 1) {
                ArrayList<Entry> entries = new ArrayList<Entry>();
                for (AlbumGroup a : albums) {
                    entries.add(Entry.artistAlbum(a.title, artistLabel(a.songs), a.songs));
                }
                showEntries(entry.title, entries, "artist", artistBackdrop);
            } else {
                showTrackListWithBanner(entry.title, artistSongs, "artist", artistBackdrop);
            }
        } else if (entry.type == Entry.TYPE_ALBUM || entry.type == Entry.TYPE_ARTIST_ALBUM) {
            ArrayList<Song> albumSongs = entry.songs == null
                    ? new ArrayList<Song>() : new ArrayList<Song>(entry.songs);
            Song albumBackdrop = albumSongs.size() > 0 ? albumSongs.get(0) : null;
            showTrackListWithBanner(entry.title, albumSongs, "album", albumBackdrop);
        } else if (entry.type == Entry.TYPE_PLAYLIST) {
            ArrayList<Song> playlistSongs = songsForPlaylistEntry(entry);
            if (playlistSongs.size() == 0 && entry.playlistId == PLAYLIST_FAVORITES) {
                Toast.makeText(this, "עדיין אין שירים בדירוג 4 כוכבים ומעלה", Toast.LENGTH_LONG).show();
            } else if (playlistSongs.size() == 0 && entry.playlistId == PLAYLIST_YOUR_STYLE) {
                Toast.makeText(this, "כדי לבנות את הסגנון שלך, דרג אמנים ב-4–5 כוכבים או דרג את השירים שלהם", Toast.LENGTH_LONG).show();
            } else {
                showTrackList(entry.title, playlistSongs);
            }
        }
    }

    private ArrayList<Song> songsForPlaylistEntry(Entry entry) {
        ArrayList<Song> selected = new ArrayList<Song>();
        if (entry == null || entry.type != Entry.TYPE_PLAYLIST) return selected;
        if (entry.playlistId >= CUSTOM_PLAYLIST_BASE) {
            int customIndex = entry.playlistId - CUSTOM_PLAYLIST_BASE;
            if (customIndex >= 0 && customIndex < customPlaylists.size()) {
                selected.addAll(songsForPlaylist(customPlaylists.get(customIndex)));
            }
        } else if (entry.playlistId == 1) {
            Map<Long, Integer> counts = getPlayCounts();
            for (Song song : allSongs) {
                Integer count = counts.get(song.id);
                if (count != null && count.intValue() > 0) selected.add(song);
            }
            Collections.sort(selected, new Comparator<Song>() {
                @Override public int compare(Song a, Song b) {
                    int ca = getCount(a.id), cb = getCount(b.id);
                    if (ca != cb) return cb < ca ? -1 : 1;
                    return STRING_SORT.compare(a.title, b.title);
                }
            });
        } else if (entry.playlistId == 2) {
            selected.addAll(allSongs);
        } else if (entry.playlistId == 3) {
            selected.addAll(allSongs);
            Collections.sort(selected, new Comparator<Song>() {
                @Override public int compare(Song a, Song b) {
                    if (a.dateAdded == b.dateAdded) return 0;
                    return b.dateAdded < a.dateAdded ? -1 : 1;
                }
            });
        } else if (entry.playlistId == PLAYLIST_FAVORITES) {
            selected.addAll(buildHighlyRatedSongs(true));
        } else if (entry.playlistId == PLAYLIST_YOUR_STYLE) {
            selected.addAll(buildYourStyleSongs(true));
        }
        return selected;
    }

    /** Reads the regular Artist field for the Your Style mixer only. */
    private String artistCreditForYourStyleSong(Song song) {
        if (song == null || song.artist == null) return "אמן לא ידוע";
        String artist = song.artist.trim();
        if (artist.length() == 0 || "<unknown>".equalsIgnoreCase(artist)) {
            return "אמן לא ידוע";
        }
        return artist;
    }

    private int getSongRating(long songId) {
        return getSharedPreferences(PREFS, MODE_PRIVATE).getInt("song_rating_" + songId, 0);
    }

    private void saveSongRating(long songId, int rating) {
        android.content.SharedPreferences.Editor editor =
                getSharedPreferences(PREFS, MODE_PRIVATE).edit();
        String key = "song_rating_" + songId;
        if (rating >= 1 && rating <= 5) editor.putInt(key, rating);
        else editor.remove(key);
        editor.apply();
        browserEntriesCache.remove(TAB_PLAYLISTS);
    }

    /** Songs personally rated four or five stars, in a fresh random order. */
    private ArrayList<Song> buildHighlyRatedSongs(boolean randomize) {
        ArrayList<Song> selected = new ArrayList<Song>();
        for (Song song : allSongs) {
            if (getSongRating(song.id) >= MIN_HIGH_RATING) selected.add(song);
        }
        if (randomize && selected.size() > 1) Collections.shuffle(selected, random);
        return selected;
    }

    /**
     * Learns preferred Album Artists from highly rated tracks, then includes
     * every library track by those artists, including tracks not yet rated.
     * Artist and folder names are intentionally not used as fallbacks.
     */
    private ArrayList<Song> buildYourStyleSongs(boolean randomize) {
        LinkedHashMap<String, ArtistMixCandidate> byArtist = new LinkedHashMap<String, ArtistMixCandidate>();
        HashMap<String, Integer> likedCounts = new HashMap<String, Integer>();
        for (Song song : allSongs) {
            HashSet<String> credited = new HashSet<String>();
            for (String artist : splitArtists(artistCreditForYourStyleSong(song))) {
                String key = normalizeArtistRatingName(artist);
                if (key.length() == 0 || "אמן לא ידוע".equals(key)
                        || "<unknown>".equalsIgnoreCase(key) || !credited.add(key)) continue;
                ArtistMixCandidate group = byArtist.get(key);
                if (group == null) { group = new ArtistMixCandidate(key, 0); byArtist.put(key, group); }
                group.songs.add(song);
                if (getSongRating(song.id) >= MIN_HIGH_RATING) {
                    Integer old = likedCounts.get(key);
                    likedCounts.put(key, old == null ? 1 : old + 1);
                }
            }
        }
        ArrayList<ArtistMixCandidate> candidates = new ArrayList<ArtistMixCandidate>();
        for (ArtistMixCandidate group : byArtist.values()) {
            int total = group.songs.size();
            int liked = likedCounts.containsKey(group.key) ? likedCounts.get(group.key) : 0;
            int threshold = total < 10 ? 40 : (total <= 20 ? 30 : 20);
            int artistRating = getArtistRating(group.key);
            boolean enoughTrackRatings = total > 0 && liked * 100 > total * threshold;
            // A four- or five-star Artist rating can qualify the artist on its own.
            if (enoughTrackRatings || artistRating >= 4) {
                int combinedPreference = liked * 2 + artistRating * 2;
                ArtistMixCandidate eligible = new ArtistMixCandidate(group.key,
                        Math.max(1, combinedPreference));
                eligible.songs.addAll(group.songs);
                candidates.add(eligible);
            }
        }
        ArrayList<Song> selected = new ArrayList<Song>();
        ArrayList<ArtistMixCandidate> firstPicks = new ArrayList<ArtistMixCandidate>(candidates);
        while (firstPicks.size() > 0 && selected.size() < YOUR_STYLE_MAX_SONGS) {
            removeEmptyArtistCandidates(firstPicks);
            if (firstPicks.size() == 0) break;
            ArtistMixCandidate artist = chooseWeightedArtist(firstPicks);
            if (artist == null) break;
            firstPicks.remove(artist);
            Song song = takeRandomArtistSong(artist, candidates);
            if (song != null) selected.add(song);
        }
        while (selected.size() < YOUR_STYLE_MAX_SONGS) {
            removeEmptyArtistCandidates(candidates);
            if (candidates.size() == 0) break;
            ArtistMixCandidate artist = chooseWeightedArtist(candidates);
            if (artist == null) break;
            Song song = takeRandomArtistSong(artist, candidates);
            if (song != null) selected.add(song);
        }
        if (!randomize && selected.size() > 1) Collections.sort(selected, new Comparator<Song>() {
            @Override public int compare(Song a, Song b) { return STRING_SORT.compare(a.title, b.title); }
        });
        return selected;
    }

    private ArtistMixCandidate chooseWeightedArtist(List<ArtistMixCandidate> artists) {
        long totalWeight = 0L;
        for (ArtistMixCandidate artist : artists) {
            if (artist != null && artist.songs.size() > 0) {
                totalWeight += Math.max(1, artist.preferenceScore);
            }
        }
        if (totalWeight <= 0L) return null;
        double choice = random.nextDouble() * totalWeight;
        for (ArtistMixCandidate artist : artists) {
            if (artist == null || artist.songs.size() == 0) continue;
            choice -= Math.max(1, artist.preferenceScore);
            if (choice < 0.0) return artist;
        }
        return artists.get(artists.size() - 1);
    }

    private Song takeRandomArtistSong(ArtistMixCandidate artist,
                                      ArrayList<ArtistMixCandidate> allArtists) {
        if (artist == null || artist.songs.size() == 0) return null;
        Song selected = artist.songs.remove(random.nextInt(artist.songs.size()));
        // A compilation track can credit more than one regular Artist. Remove it
        // from every pool after selection so it never appears twice in a mix.
        for (ArtistMixCandidate other : allArtists) {
            for (int i = other.songs.size() - 1; i >= 0; i--) {
                if (other.songs.get(i).id == selected.id) other.songs.remove(i);
            }
        }
        return selected;
    }

    private void removeEmptyArtistCandidates(ArrayList<ArtistMixCandidate> artists) {
        for (int i = artists.size() - 1; i >= 0; i--) {
            if (artists.get(i) == null || artists.get(i).songs.size() == 0) artists.remove(i);
        }
    }

    private void showSongActions(final Song song) {
        final String[] actions = new String[]{"דרג את השיר", "נגן אחרי השיר הנוכחי", "הוסף לרשימת השמעה", "ערבב והשמע את הרשימה"};
        new AlertDialog.Builder(this).setTitle(song.title).setItems(actions, new DialogInterface.OnClickListener() {
            @Override public void onClick(DialogInterface dialog, int which) {
                if (which == 0) showSongRatingDialog(song);
                else if (which == 1) playAfterCurrent(song);
                else if (which == 2) showAddSongToPlaylist(song);
                else shuffleAndPlay(getVisibleSongEntries());
            }
        }).show();
    }

    private void showSongRatingDialog(final Song song) {
        final int currentRating = getSongRating(song.id);
        String title = "דירוג השיר";
        if (currentRating > 0) title += "  •  דירוג נוכחי: " + currentRating + "/5";
        final String[] ratings = new String[]{
                "★☆☆☆☆", "★★☆☆☆", "★★★☆☆", "★★★★☆", "★★★★★", "הסר דירוג"
        };
        new AlertDialog.Builder(this).setTitle(title)
                .setItems(ratings, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        int rating = which == 5 ? 0 : which + 1;
                        saveSongRating(song.id, rating);
                        Toast.makeText(MainActivity.this,
                                rating == 0 ? "הדירוג הוסר" : "הדירוג נשמר: " + rating + "/5",
                                Toast.LENGTH_SHORT).show();
                    }
                }).show();
    }

    private String regularArtistCreditForRating(Song song) {
        if (song == null || song.artist == null) return "אמן לא ידוע";
        String artist = song.artist.trim();
        if (artist.length() == 0 || "<unknown>".equalsIgnoreCase(artist)) return "אמן לא ידוע";
        return artist;
    }

    private String normalizeArtistRatingName(String artist) {
        if (artist == null) return "";
        return artist.trim().replaceAll("\\s+", " ").toLowerCase(Locale.US);
    }

    private int getArtistRating(String artist) {
        String key = normalizeArtistRatingName(artist);
        if (key.length() == 0) return 0;
        return getSharedPreferences(PREFS, MODE_PRIVATE).getInt("artist_rating_" + key, 0);
    }

    private void saveArtistRating(String artist, int rating) {
        String key = normalizeArtistRatingName(artist);
        if (key.length() == 0) return;
        android.content.SharedPreferences.Editor editor =
                getSharedPreferences(PREFS, MODE_PRIVATE).edit();
        String preferenceKey = "artist_rating_" + key;
        if (rating >= 1 && rating <= 5) editor.putInt(preferenceKey, rating);
        else editor.remove(preferenceKey);
        editor.apply();
        browserEntriesCache.remove(TAB_PLAYLISTS);
    }

    private void startQuickSongRating() {
        if (allSongs.size() == 0) {
            Toast.makeText(this, "לא נמצאו שירים לדירוג", Toast.LENGTH_SHORT).show();
            return;
        }
        ratingArtistsMode = false;
        quickSongRatingQueue.clear();
        quickSongRatingQueue.addAll(allSongs);
        quickArtistRatingQueue.clear();
        quickArtistRatingRepresentatives.clear();
        quickRatingPosition = 0;
        ratingModeActive = true;
        renderQuickRatingScreen();
    }

    private void startQuickArtistRating() {
        quickArtistRatingQueue.clear();
        quickArtistRatingRepresentatives.clear();
        HashMap<String, String> displayNames = new HashMap<String, String>();
        for (Song song : allSongs) {
            for (String artist : splitArtists(regularArtistCreditForRating(song))) {
                String normalized = normalizeArtistRatingName(artist);
                if (normalized.length() == 0 || "אמן לא ידוע".equals(normalized)
                        || "<unknown>".equalsIgnoreCase(normalized)) continue;
                if (!quickArtistRatingRepresentatives.containsKey(normalized)) {
                    quickArtistRatingRepresentatives.put(normalized, song);
                    displayNames.put(normalized, artist.trim());
                }
            }
        }
        quickArtistRatingQueue.addAll(displayNames.values());
        Collections.sort(quickArtistRatingQueue, STRING_SORT);
        if (quickArtistRatingQueue.size() == 0) {
            Toast.makeText(this, "לא נמצאו שמות אמנים בתגית Artist", Toast.LENGTH_SHORT).show();
            return;
        }
        ratingArtistsMode = true;
        quickSongRatingQueue.clear();
        quickRatingPosition = 0;
        ratingModeActive = true;
        renderQuickRatingScreen();
    }

    private Song currentQuickRatingSong() {
        if (ratingArtistsMode) {
            if (quickRatingPosition < 0 || quickRatingPosition >= quickArtistRatingQueue.size()) return null;
            String artist = quickArtistRatingQueue.get(quickRatingPosition);
            return quickArtistRatingRepresentatives.get(normalizeArtistRatingName(artist));
        }
        if (quickRatingPosition < 0 || quickRatingPosition >= quickSongRatingQueue.size()) return null;
        return quickSongRatingQueue.get(quickRatingPosition);
    }

    private int currentQuickRatingValue() {
        if (ratingArtistsMode) {
            if (quickRatingPosition < 0 || quickRatingPosition >= quickArtistRatingQueue.size()) return 0;
            return getArtistRating(quickArtistRatingQueue.get(quickRatingPosition));
        }
        Song song = currentQuickRatingSong();
        return song == null ? 0 : getSongRating(song.id);
    }

    private void renderQuickRatingScreen() {
        if (!ratingModeActive) return;
        showingSettings = false;
        showingStatistics = false;
        statisticsScrollView = null;
        showingNowPlaying = false;
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(COLOR_BG);

        LinearLayout headingBar = new LinearLayout(this);
        headingBar.setOrientation(LinearLayout.HORIZONTAL);
        headingBar.setGravity(Gravity.CENTER_VERTICAL);
        headingBar.setPadding(dp(8), 0, dp(12), 0);
        headingBar.setBackgroundColor(COLOR_DARK);
        TextView back = text("‹", 27, 0xffffffff, true);
        back.setGravity(Gravity.CENTER);
        back.setFocusable(true);
        back.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) { exitQuickRatingMode(false); }
        });
        headingBar.addView(back, new LinearLayout.LayoutParams(dp(38), -1));
        TextView heading = text(ratingArtistsMode ? "דירוג אמנים" : "דירוג שירים",
                18, 0xffffffff, true);
        heading.setGravity(Gravity.CENTER_VERTICAL | Gravity.RIGHT);
        headingBar.addView(heading, new LinearLayout.LayoutParams(0, -1, 1f));
        root.addView(headingBar, new LinearLayout.LayoutParams(-1, dp(48)));

        final Song representative = currentQuickRatingSong();
        String itemTitle;
        String itemSubtitle;
        int itemCount = ratingArtistsMode ? quickArtistRatingQueue.size() : quickSongRatingQueue.size();
        if (ratingArtistsMode) {
            itemTitle = quickArtistRatingQueue.get(quickRatingPosition);
            itemSubtitle = "דירוג האמן לפי תגית Artist";
        } else {
            itemTitle = representative == null ? "" : displaySongTitle(representative.title);
            itemSubtitle = representative == null ? "" : clean(representative.artist, "אמן לא ידוע");
        }

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setGravity(Gravity.CENTER);
        body.setPadding(dp(12), dp(5), dp(12), dp(5));

        RoundImageView artwork = new RoundImageView(this);
        artwork.setScaleType(ImageView.ScaleType.CENTER_CROP);
        artwork.setImageResource(R.drawable.albumart_mp_unknown_new);
        if (representative != null) artwork.setTag(Long.valueOf(representative.id));
        body.addView(artwork, new LinearLayout.LayoutParams(dp(112), dp(112)));

        TextView name = text(itemTitle, 19, COLOR_TEXT, true);
        name.setGravity(Gravity.CENTER);
        name.setSingleLine(true);
        LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(-1, dp(30));
        nameParams.topMargin = dp(4);
        body.addView(name, nameParams);

        TextView subtitle = text(itemSubtitle, 12, COLOR_SUB, false);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setSingleLine(true);
        body.addView(subtitle, new LinearLayout.LayoutParams(-1, dp(20)));

        TextView progress = text((ratingArtistsMode ? "אמן " : "שיר ")
                + (quickRatingPosition + 1) + " מתוך " + itemCount,
                11, COLOR_SUB, false);
        progress.setGravity(Gravity.CENTER);
        body.addView(progress, new LinearLayout.LayoutParams(-1, dp(18)));

        int existingRating = currentQuickRatingValue();
        TextView current = text(existingRating > 0
                ? "דירוג קיים: " + existingRating + "/5"
                : "טרם דורג", 12, COLOR_ACCENT, true);
        current.setGravity(Gravity.CENTER);
        body.addView(current, new LinearLayout.LayoutParams(-1, dp(20)));

        TextView keys = text("1 ★     2 ★★     3 ★★★     4 ★★★★     5 ★★★★★",
                11, COLOR_TEXT, true);
        keys.setGravity(Gravity.CENTER);
        body.addView(keys, new LinearLayout.LayoutParams(-1, dp(24)));
        TextView hint = text("הקש 1–5 לדירוג  ·  0 לדילוג  ·  חזרה ליציאה",
                11, COLOR_SUB, false);
        hint.setGravity(Gravity.CENTER);
        body.addView(hint, new LinearLayout.LayoutParams(-1, dp(20)));

        root.addView(body, new LinearLayout.LayoutParams(-1, 0, 1f));
        miniPlayer = createMiniPlayer();
        root.addView(miniPlayer, new LinearLayout.LayoutParams(-1, dp(60)));
        setMainContentView(root);
        if (representative != null) loadThumbnailAsync(representative, artwork);
    }

    private void rateQuickItem(int rating) {
        if (!ratingModeActive || rating < 1 || rating > 5) return;
        if (ratingArtistsMode) {
            if (quickRatingPosition < quickArtistRatingQueue.size()) {
                saveArtistRating(quickArtistRatingQueue.get(quickRatingPosition), rating);
            }
        } else {
            Song song = currentQuickRatingSong();
            if (song != null) saveSongRating(song.id, rating);
        }
        advanceQuickRating();
    }

    private void skipQuickRatingItem() {
        if (ratingModeActive) advanceQuickRating();
    }

    private void advanceQuickRating() {
        int count = ratingArtistsMode ? quickArtistRatingQueue.size() : quickSongRatingQueue.size();
        if (quickRatingPosition + 1 < count) {
            quickRatingPosition++;
            renderQuickRatingScreen();
        } else {
            exitQuickRatingMode(true);
        }
    }

    private void exitQuickRatingMode(boolean completed) {
        if (!ratingModeActive) return;
        ratingModeActive = false;
        quickSongRatingQueue.clear();
        quickArtistRatingQueue.clear();
        quickArtistRatingRepresentatives.clear();
        quickRatingPosition = 0;
        renderSettings();
        if (completed) {
            Toast.makeText(this, "הדירוג הסתיים וכל הדירוגים נשמרו", Toast.LENGTH_LONG).show();
        }
    }



    private void showEntryShuffleActions(final Entry entry) {
        final ArrayList<Song> songs = songsForEntry(entry);
        if (songs.size() == 0) {
            Toast.makeText(this, "לא נמצאו שירים לערבוב", Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(this).setTitle(entry.title)
                .setItems(new String[]{"ערבב והשמע"}, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        shuffleAndPlay(songs);
                    }
                }).show();
    }

    private ArrayList<Song> getVisibleSongEntries() {
        ArrayList<Song> result = new ArrayList<Song>();
        ArrayList<Entry> source = adapter == null ? visibleEntries : adapter.entries;
        for (Entry entry : source) {
            if (entry != null && entry.type == Entry.TYPE_SONG && entry.song != null) result.add(entry.song);
        }
        return result;
    }

    private ArrayList<Song> songsForEntry(Entry entry) {
        if (entry == null) return new ArrayList<Song>();
        if (entry.type == Entry.TYPE_ARTIST || entry.type == Entry.TYPE_ALBUM
                || entry.type == Entry.TYPE_ARTIST_ALBUM) {
            return entry.songs == null ? new ArrayList<Song>() : new ArrayList<Song>(entry.songs);
        }
        if (entry.type == Entry.TYPE_PLAYLIST) return songsForPlaylistEntry(entry);
        return new ArrayList<Song>();
    }

    private void shuffleAndPlay(ArrayList<Song> songs) {
        if (songs == null || songs.size() == 0) return;
        shuffle = true;
        startTrack(new ArrayList<Song>(songs), random.nextInt(songs.size()), detailLevel > 0);
        Toast.makeText(this, "מצב ערבוב הופעל", Toast.LENGTH_SHORT).show();
    }

    private void setShuffleMode(boolean enabled) {
        if (shuffle == enabled) return;
        shuffle = enabled;
        if (enabled && queue.size() > 1 && queueIndex >= 0 && queueIndex < queue.size() - 1) {
            ArrayList<Song> upcoming = new ArrayList<Song>();
            for (int i = queueIndex + 1; i < queue.size(); i++) upcoming.add(queue.get(i));
            Collections.shuffle(upcoming, random);
            while (queue.size() > queueIndex + 1) queue.remove(queue.size() - 1);
            queue.addAll(upcoming);
            cancelPreloadedPlayer();
            if (playerPrepared) prepareNextPlayer();
        }
        updatePlayerButtons();
    }

    private void persistQueueState() {
        if(queue.size()==0)return;
        JSONArray items=new JSONArray();
        for(Song song:queue){
            if(song==null)continue;
            JSONObject item=new JSONObject();
            try{item.put("id",song.id);item.put("path",song.path==null?"":song.path);
                item.put("title",song.title==null?"":song.title);item.put("artist",song.artist==null?"":song.artist);
                item.put("album",song.album==null?"":song.album);item.put("duration",song.duration);items.put(item);}
            catch(JSONException error){Log.w(TAG,"Could not save queue item",error);}
        }
        getSharedPreferences(PREFS,MODE_PRIVATE).edit().putString(PLAYBACK_QUEUE_KEY,items.toString())
                .putInt(PLAYBACK_QUEUE_INDEX_KEY,queueIndex).putLong(PLAYBACK_FORCED_NEXT_KEY,forcedNextSongId)
                .putBoolean(PLAYBACK_CROSSFADE_QUEUE_KEY,crossfadeEnabledForQueue).apply();
    }

    private void restoreQueueFromPreferences(Map<Long,Song> byId) {
        android.content.SharedPreferences prefs=getSharedPreferences(PREFS,MODE_PRIVATE);
        String raw=prefs.getString(PLAYBACK_QUEUE_KEY,"");
        if(raw==null||raw.length()==0)return;
        try{
            JSONArray items=new JSONArray(raw);ArrayList<Song> restored=new ArrayList<Song>();
            for(int i=0;i<items.length();i++){
                JSONObject item=items.optJSONObject(i);if(item==null)continue;
                long id=item.optLong("id",-1L);Song match=id<0L?null:byId.get(id);
                String path=item.optString("path","");
                if(match==null&&path.length()>0)for(Song candidate:allSongs)if(path.equals(candidate.path)){match=candidate;break;}
                if(match==null){
                    String title=item.optString("title",""),artist=item.optString("artist",""),album=item.optString("album","");
                    long duration=item.optLong("duration",0L);
                    for(Song candidate:allSongs)if(title.equals(candidate.title)&&artist.equals(candidate.artist)
                            &&album.equals(candidate.album)&&(duration<=0L||Math.abs(candidate.duration-duration)<=2000L)){match=candidate;break;}
                }
                if(match!=null)restored.add(match);
            }
            if(restored.size()==0)return;
            queue.clear();queue.addAll(restored);
            int requested=prefs.getInt(PLAYBACK_QUEUE_INDEX_KEY,0);
            if(currentSong!=null){
                int matchIndex=-1;for(int i=0;i<queue.size();i++)if(queue.get(i).id==currentSong.id){matchIndex=i;break;}
                if(matchIndex>=0)requested=matchIndex;else{queue.add(0,currentSong);requested=0;}
            }
            queueIndex=Math.max(0,Math.min(queue.size()-1,requested));currentSong=queue.get(queueIndex);
            forcedNextSongId=prefs.getLong(PLAYBACK_FORCED_NEXT_KEY,-1L);
            boolean found=false;for(Song song:queue)if(song.id==forcedNextSongId){found=true;break;}
            if(!found)forcedNextSongId=-1L;
            crossfadeEnabledForQueue=prefs.getBoolean(PLAYBACK_CROSSFADE_QUEUE_KEY,false);
            getSharedPreferences(PREFS,MODE_PRIVATE).edit().putLong(LAST_SONG_ID_KEY,currentSong.id).apply();
        }catch(Exception error){Log.w(TAG,"Saved playback queue could not be restored",error);queue.clear();queueIndex=-1;forcedNextSongId=-1L;}
    }

    private void updateQueueDialogViews(BaseAdapter adapter,TextView current,TextView empty,ListView list) {
        current.setText("מתנגן עכשיו: "+(currentSong==null?"אין שיר נבחר":displaySongTitle(currentSong.title)));
        int count=queueIndex<0?0:Math.max(0,queue.size()-queueIndex-1);
        empty.setVisibility(count==0?View.VISIBLE:View.GONE);list.setVisibility(count==0?View.GONE:View.VISIBLE);
        if(adapter!=null)adapter.notifyDataSetChanged();
    }

    private void showPlaybackQueue() {
        if(!showingNowPlaying)return;
        LinearLayout panel=new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(8),dp(4),dp(8),dp(4));

        final TextView current=text("",13,COLOR_SUB,false);
        current.setPadding(dp(8),dp(4),dp(8),dp(4));
        panel.addView(current,new LinearLayout.LayoutParams(-1,dp(32)));

        // Keep this action above the scrollable songs list, so it is always reachable.
        final TextView clear=text("נקה את הבאים",13,COLOR_ACCENT,true);
        clear.setGravity(Gravity.CENTER);
        clear.setPadding(dp(12),dp(4),dp(12),dp(4));
        clear.setFocusable(true);
        clear.setClickable(true);
        clear.setBackgroundDrawable(createRowSelector());
        panel.addView(clear,new LinearLayout.LayoutParams(-1,dp(44)));

        final TextView empty=text("אין שירים נוספים בתור",14,COLOR_SUB,false);
        empty.setGravity(Gravity.CENTER);
        panel.addView(empty,new LinearLayout.LayoutParams(-1,dp(50)));

        final ListView list=new ListView(this);
        list.setChoiceMode(ListView.CHOICE_MODE_SINGLE);
        final BaseAdapter adapter=new BaseAdapter(){
            @Override public int getCount(){
                return queueIndex<0?0:Math.max(0,queue.size()-queueIndex-1);
            }
            @Override public Object getItem(int position){
                return queue.get(queueIndex+1+position);
            }
            @Override public long getItemId(int position){
                return ((Song)getItem(position)).id;
            }
            @Override public View getView(int position,View convertView,ViewGroup parent){
                LinearLayout row=new LinearLayout(MainActivity.this);
                row.setOrientation(LinearLayout.VERTICAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(12),dp(4),dp(12),dp(4));
                row.setBackgroundDrawable(createRowSelector());
                Song song=(Song)getItem(position);
                TextView title=text((position+1)+". "+displaySongTitle(song.title),14,COLOR_TEXT,true);
                TextView subtitle=text(song.artist+"  •  "+song.album,11,COLOR_SUB,false);
                row.addView(title,new LinearLayout.LayoutParams(-1,dp(24)));
                row.addView(subtitle,new LinearLayout.LayoutParams(-1,dp(19)));
                row.setFocusable(true);
                row.setClickable(true);
                return row;
            }
        };
        list.setAdapter(adapter);
        int screenHeight=getResources().getDisplayMetrics().heightPixels;
        int listHeight=Math.min(dp(210),Math.max(dp(80),(int)(screenHeight*0.28f)));
        panel.addView(list,new LinearLayout.LayoutParams(-1,listHeight));

        final AlertDialog dialog=new AlertDialog.Builder(this)
                .setTitle("תור ההשמעה")
                .setView(panel)
                .setNegativeButton("סגור",null)
                .create();

        list.setOnItemClickListener(new AdapterView.OnItemClickListener(){
            @Override public void onItemClick(AdapterView<?> parent,View view,int position,long id){
                showQueueSongActions(position,dialog,adapter,current,empty,list);
            }
        });
        list.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener(){
            @Override public boolean onItemLongClick(AdapterView<?> parent,View view,int position,long id){
                showQueueSongActions(position,dialog,adapter,current,empty,list);
                return true;
            }
        });
        clear.setOnClickListener(new View.OnClickListener(){
            @Override public void onClick(View view){
                clearUpcomingQueue();
                updateQueueDialogViews(adapter,current,empty,list);
            }
        });

        dialog.show();
        updateQueueDialogViews(adapter,current,empty,list);
        if(queueIndex>=0&&queue.size()>queueIndex+1)list.requestFocus();
        else clear.requestFocus();
    }

    private void showQueueSongActions(final int position,final AlertDialog queueDialog,
            final BaseAdapter adapter,final TextView current,final TextView empty,final ListView list) {
        final int actualIndex=queueIndex+1+position;
        if(actualIndex<=queueIndex||actualIndex>=queue.size())return;
        final Song selected=queue.get(actualIndex);
        final String[] actions=new String[]{"נגן עכשיו","נגן הבא","העבר למעלה","העבר למטה","הסר מהתור"};
        new AlertDialog.Builder(this).setTitle(displaySongTitle(selected.title))
                .setItems(actions,new DialogInterface.OnClickListener(){
                    @Override public void onClick(DialogInterface menu,int which){
                        if(which==0){
                            queueIndex=actualIndex;forcedNextSongId=-1L;cancelPreloadedPlayer();
                            persistQueueState();startCurrentTrack();queueDialog.dismiss();return;
                        }
                        if(which==1){moveQueueItem(actualIndex,queueIndex+1);forcedNextSongId=selected.id;}
                        else if(which==2){if(actualIndex>queueIndex+1)moveQueueItem(actualIndex,actualIndex-1);forcedNextSongId=-1L;}
                        else if(which==3){if(actualIndex<queue.size()-1)moveQueueItem(actualIndex,actualIndex+1);forcedNextSongId=-1L;}
                        else if(which==4){queue.remove(actualIndex);if(forcedNextSongId==selected.id)forcedNextSongId=-1L;}
                        cancelPreloadedPlayer();persistQueueState();if(playerPrepared)prepareNextPlayer();
                        updatePlayerButtons();updateQueueDialogViews(adapter,current,empty,list);
                    }
                }).show();
    }

    private void moveQueueItem(int from,int to) {
        if(from<=queueIndex||from>=queue.size()||to<=queueIndex||to>=queue.size())return;
        Song item=queue.remove(from);int target=Math.max(queueIndex+1,Math.min(queue.size(),to));queue.add(target,item);
    }

    private void clearUpcomingQueue() {
        if(queueIndex<0||queueIndex>=queue.size())return;
        while(queue.size()>queueIndex+1)queue.remove(queue.size()-1);
        forcedNextSongId=-1L;cancelPreloadedPlayer();persistQueueState();updatePlayerButtons();
    }

    private void playAfterCurrent(Song song) {
        if (song == null) return;
        if (currentSong == null || queueIndex < 0 || queue.size() == 0) {
            ArrayList<Song> one = new ArrayList<Song>(); one.add(song); startTrack(one, 0); return;
        }
        int insertAt = Math.min(queue.size(), queueIndex + 1);
        queue.add(insertAt, song);
        forcedNextSongId = song.id;
        persistQueueState();
        cancelPreloadedPlayer();
        prepareNextPlayer();
        Toast.makeText(this, "השיר נוסף אחרי השיר הנוכחי", Toast.LENGTH_SHORT).show();
    }

    private void showAddSongToPlaylist(final Song song) {
        if (customPlaylists.size() == 0) { promptCreatePlaylist(song); return; }
        final String[] options = new String[customPlaylists.size() + 1];
        for (int i = 0; i < customPlaylists.size(); i++) options[i] = customPlaylists.get(i).name;
        options[options.length - 1] = "＋ יצירת רשימת השמעה חדשה";
        new AlertDialog.Builder(this).setTitle("הוסף לרשימת השמעה").setItems(options, new DialogInterface.OnClickListener() {
            @Override public void onClick(DialogInterface dialog, int which) {
                if (which == customPlaylists.size()) promptCreatePlaylist(song); else addSongToPlaylist(customPlaylists.get(which), song);
            }
        }).show();
    }

    private void addSongToPlaylist(UserPlaylist playlist, Song song) {
        if (playlist == null || song == null) return;
        if (!playlist.songIds.contains(song.id)) playlist.songIds.add(song.id);
        browserEntriesCache.remove(TAB_PLAYLISTS);
        saveUserPlaylists();
        Toast.makeText(this, "נוסף ל־" + playlist.name, Toast.LENGTH_SHORT).show();
        if (activeTab == TAB_PLAYLISTS && detailLevel == 0) renderBrowser();
    }

    private void promptCreatePlaylist(final Song firstSong) {
        final EditText input = new EditText(this); input.setSingleLine(true); input.setHint("שם רשימת ההשמעה"); input.setTextSize(18);
        new AlertDialog.Builder(this).setTitle("רשימת השמעה חדשה").setView(input).setNegativeButton("ביטול", null)
                .setPositiveButton("יצירה", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        String name = input.getText().toString().trim();
                        if (name.length() == 0) { Toast.makeText(MainActivity.this, "יש להזין שם", Toast.LENGTH_SHORT).show(); return; }
                        UserPlaylist playlist = new UserPlaylist(name);
                        if (firstSong != null) playlist.songIds.add(firstSong.id);
                        customPlaylists.add(playlist); browserEntriesCache.remove(TAB_PLAYLISTS); saveUserPlaylists();
                        Toast.makeText(MainActivity.this, "רשימת ההשמעה נוצרה", Toast.LENGTH_SHORT).show();
                        if (activeTab == TAB_PLAYLISTS && detailLevel == 1) renderBrowser();
                    }
                }).show();
    }

    private void launchPlaylistPicker() {
        try {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT); intent.addCategory(Intent.CATEGORY_OPENABLE); intent.setType("*/*");
            intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"audio/x-mpegurl", "audio/mpegurl", "application/vnd.apple.mpegurl", "text/plain"});
            startActivityForResult(intent, REQUEST_IMPORT_PLAYLIST);
        } catch (Exception error) { Toast.makeText(this, "לא ניתן לפתוח בורר קבצים במכשיר", Toast.LENGTH_LONG).show(); }
    }

    private void importPlaylistFile(final Uri uri) {
        final ArrayList<Song> librarySnapshot = new ArrayList<Song>(allSongs);
        Toast.makeText(this, "מייבא את רשימת ההשמעה...", Toast.LENGTH_SHORT).show();
        Thread worker = new Thread(new Runnable() {
            @Override public void run() {
                final PlaylistImportResult result = readPlaylistFile(uri, librarySnapshot);
                handler.post(new Runnable() {
                    @Override public void run() {
                        if (isFinishing()) return;
                        if (result.errorMessage != null) {
                            Log.w(TAG, "Playlist import failed: " + result.errorMessage);
                            Toast.makeText(MainActivity.this, "לא ניתן לקרוא את קובץ רשימת ההשמעה", Toast.LENGTH_LONG).show();
                            return;
                        }
                        if (result.songIds.size() == 0) {
                            Toast.makeText(MainActivity.this, "לא נמצאו בקובץ שירים שקיימים בספריית הנגן", Toast.LENGTH_LONG).show();
                            return;
                        }
                        String name = result.displayName;
                        if (name == null || name.length() == 0) name = "רשימה מיובאת";
                        int dot = name.lastIndexOf('.');
                        if (dot > 0) name = name.substring(0, dot);
                        UserPlaylist playlist = new UserPlaylist(name);
                        playlist.songIds.addAll(result.songIds);
                        customPlaylists.add(playlist);
                        browserEntriesCache.remove(TAB_PLAYLISTS);
                        saveUserPlaylists();
                        Toast.makeText(MainActivity.this, "יובאו " + result.songIds.size() + " שירים", Toast.LENGTH_LONG).show();
                        activeTab = TAB_PLAYLISTS;
                        lastContentTab = TAB_PLAYLISTS;
                        detailLevel = 0;
                        renderBrowser();
                    }
                });
            }
        }, "nagan-playlist-import");
        worker.setPriority(Thread.NORM_PRIORITY - 1);
        worker.start();
    }

    private PlaylistImportResult readPlaylistFile(Uri uri, List<Song> songs) {
        PlaylistImportResult result = new PlaylistImportResult();
        Cursor nameCursor = null;
        InputStream input = null;
        BufferedReader reader = null;
        try {
            try {
                nameCursor = getContentResolver().query(uri,
                        new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null);
                if (nameCursor != null && nameCursor.moveToFirst()) {
                    int nameColumn = nameCursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (nameColumn >= 0) result.displayName = nameCursor.getString(nameColumn);
                }
            } catch (Exception error) {
                Log.d(TAG, "Could not read playlist display name", error);
            } finally {
                if (nameCursor != null) nameCursor.close();
            }

            PlaylistMatchIndex index = buildPlaylistMatchIndex(songs);
            input = getContentResolver().openInputStream(uri);
            if (input == null) throw new IllegalStateException("Playlist stream is unavailable");
            reader = new BufferedReader(new InputStreamReader(input, "UTF-8"), 8192);
            HashMap<Long, Boolean> addedIds = new HashMap<Long, Boolean>();
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.length() == 0) continue;
                if (line.charAt(0) == 65279) line = line.substring(1).trim();
                if (line.length() == 0 || line.startsWith("#")) continue;
                if (line.regionMatches(true, 0, "File", 0, 4) && line.indexOf('=') > 0) {
                    line = line.substring(line.indexOf('=') + 1).trim();
                }
                Song song = findPlaylistSong(line, index);
                if (song != null && !addedIds.containsKey(song.id)) {
                    addedIds.put(song.id, Boolean.TRUE);
                    result.songIds.add(song.id);
                }
            }
        } catch (Exception error) {
            result.errorMessage = error.toString();
        } finally {
            if (reader != null) {
                try { reader.close(); } catch (Exception ignored) { }
            } else if (input != null) {
                try { input.close(); } catch (Exception ignored) { }
            }
        }
        return result;
    }

    private PlaylistMatchIndex buildPlaylistMatchIndex(List<Song> songs) {
        PlaylistMatchIndex index = new PlaylistMatchIndex();
        for (Song song : songs) {
            if (song.uri != null) index.byUri.put(song.uri.toString().toLowerCase(Locale.US), song);
            if (song.path != null && song.path.length() > 0) {
                String normalizedPath = normalizePlaylistPath(song.path);
                index.byPath.put(normalizedPath, song);
                String fileName = new File(normalizedPath).getName();
                if (fileName.length() > 0 && !index.byFileName.containsKey(fileName)) {
                    index.byFileName.put(fileName, song);
                }
            }
        }
        return index;
    }

    private String normalizePlaylistPath(String path) {
        String normalized = path == null ? "" : path.trim().replace('\\', '/').toLowerCase(Locale.US);
        while (normalized.startsWith("./")) normalized = normalized.substring(2);
        return normalized;
    }

    private Song findPlaylistSong(String rawPath, PlaylistMatchIndex index) {
        if (rawPath == null || index == null) return null;
        String candidate = rawPath.trim().replace('\\', '/');
        if (candidate.length() == 0) return null;

        String lowerCandidate = candidate.toLowerCase(Locale.US);
        Song directUriMatch = index.byUri.get(lowerCandidate);
        if (directUriMatch != null) return directUriMatch;

        if (lowerCandidate.startsWith("file://")) {
            try { candidate = Uri.decode(Uri.parse(candidate).getPath()); }
            catch (Exception ignored) { }
        }
        String normalized = normalizePlaylistPath(candidate);
        Song pathMatch = index.byPath.get(normalized);
        if (pathMatch != null) return pathMatch;

        String fileName = new File(normalized).getName();
        return fileName.length() == 0 ? null : index.byFileName.get(fileName);
    }

    private ArrayList<Song> songsForPlaylist(UserPlaylist playlist) {
        ArrayList<Song> result = new ArrayList<Song>(); if (playlist == null) return result;
        HashMap<Long, Song> byId = new HashMap<Long, Song>(); for (Song song : allSongs) byId.put(song.id, song);
        for (Long id : playlist.songIds) { Song song = byId.get(id); if (song != null) result.add(song); }
        return result;
    }

    private void loadUserPlaylists() {
        customPlaylists.clear(); String saved = getSharedPreferences(PREFS, MODE_PRIVATE).getString("user_playlists_v1", "[]");
        try {
            JSONArray array = new JSONArray(saved);
            for (int i = 0; i < array.length(); i++) {
                JSONObject object = array.optJSONObject(i); if (object == null) continue;
                UserPlaylist playlist = new UserPlaylist(object.optString("name", "רשימת השמעה"));
                JSONArray ids = object.optJSONArray("songs");
                if (ids != null) for (int j = 0; j < ids.length(); j++) { long id = ids.optLong(j, -1L); if (id >= 0) playlist.songIds.add(id); }
                customPlaylists.add(playlist);
            }
        } catch (Exception error) { Log.w(TAG, "Could not load saved playlists", error); }
    }

    private void saveUserPlaylists() {
        JSONArray array = new JSONArray();
        for (UserPlaylist playlist : customPlaylists) {
            JSONObject object = new JSONObject();
            try {
                object.put("name", playlist.name); JSONArray ids = new JSONArray();
                for (Long id : playlist.songIds) ids.put(id);
                object.put("songs", ids); array.put(object);
            } catch (JSONException ignored) { }
        }
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString("user_playlists_v1", array.toString()).apply();
    }

    private LinkedHashMap<String, Song> buildRegularArtistRepresentativeMap() {
        LinkedHashMap<String, Song> representatives = new LinkedHashMap<String, Song>();
        for (Song song : allSongs) {
            for (String artist : splitArtists(regularArtistCreditForRating(song))) {
                String key = normalizeArtistRatingName(artist);
                if (key.length() == 0 || "אמן לא ידוע".equals(key)
                        || "<unknown>".equalsIgnoreCase(key)) continue;
                if (!representatives.containsKey(key)) representatives.put(key, song);
            }
        }
        return representatives;
    }



    private Map<String, ArrayList<Song>> artistIndex() { return artistIndex(allSongs); }

    private Map<String, ArrayList<Song>> artistIndex(List<Song> sourceSongs) {
        Map<String, ArrayList<Song>> result = new LinkedHashMap<String, ArrayList<Song>>();
        for (Song song : sourceSongs) {
            String artistCredit = artistCreditForSong(song);
            String[] names = splitArtists(artistCredit);
            for (String name : names) {
                if (name.length() == 0) continue;
                ArrayList<Song> list = result.get(name);
                if (list == null) { list = new ArrayList<Song>(); result.put(name, list); }
                if (!list.contains(song)) list.add(song);
            }
        }
        return result;
    }

    private String artistCreditForSong(Song song) {
        if (song == null || song.albumArtist == null) return "אמן לא ידוע";
        String albumArtist = song.albumArtist.trim();
        if (albumArtist.length() == 0 || "<unknown>".equalsIgnoreCase(albumArtist)) {
            return "אמן לא ידוע";
        }
        return albumArtist;
    }

    /** Splits only a standalone X separator, so letters inside normal artist names stay intact. */
    private String[] splitArtists(String raw) {
        String value = clean(raw, "אמן לא ידוע");
        String[] parts = value.split("(?i)\\s+X\\s+");
        if (parts.length == 1) return new String[]{value};
        ArrayList<String> names = new ArrayList<String>();
        for (String p : parts) {
            String name = p.trim();
            if (name.length() > 0 && !names.contains(name)) names.add(name);
        }
        return names.toArray(new String[names.size()]);
    }

    private ArrayList<AlbumGroup> albumGroups(List<Song> songs) {
        LinkedHashMap<String, AlbumGroup> groups = new LinkedHashMap<String, AlbumGroup>();
        for (Song s : songs) {
            String key = s.albumId >= 0 ? "id:" + s.albumId : "name:" + s.album;
            AlbumGroup group = groups.get(key);
            if (group == null) { group = new AlbumGroup(s.album); groups.put(key, group); }
            group.songs.add(s);
        }
        ArrayList<AlbumGroup> values = new ArrayList<AlbumGroup>(groups.values());
        Collections.sort(values, new Comparator<AlbumGroup>() {
            @Override public int compare(AlbumGroup a, AlbumGroup b) { return STRING_SORT.compare(a.title, b.title); }
        });
        return values;
    }

    private String artistLabel(List<Song> songs) {
        if (songs == null || songs.size() == 0) return "";
        String albumArtist = artistCreditForSong(songs.get(0));
        String[] albumCredits = splitArtists(albumArtist);
        return albumCredits.length == 0 ? "אמן לא ידוע" : albumCredits[0];
    }

    private ArrayList<Song> getArtistSongs(String name) {
        ArrayList<Song> songs = artistIndex().get(name);
        return songs == null ? new ArrayList<Song>() : songs;
    }


    private int sampleArtworkTint(Bitmap bitmap) {
        if (bitmap == null || bitmap.isRecycled() || bitmap.getWidth() <= 0 || bitmap.getHeight() <= 0) {
            return COLOR_BAR;
        }
        int stepX = Math.max(1, bitmap.getWidth() / 10);
        int stepY = Math.max(1, bitmap.getHeight() / 10);
        long red = 0, green = 0, blue = 0, count = 0;
        for (int y = stepY / 2; y < bitmap.getHeight(); y += stepY) {
            for (int x = stepX / 2; x < bitmap.getWidth(); x += stepX) {
                int pixel = bitmap.getPixel(x, y);
                red += (pixel >>> 16) & 255;
                green += (pixel >>> 8) & 255;
                blue += pixel & 255;
                count++;
            }
        }
        if (count == 0) return COLOR_BAR;
        float[] hsv = new float[3];
        android.graphics.Color.RGBToHSV((int)(red / count), (int)(green / count),
                (int)(blue / count), hsv);
        hsv[1] = Math.max(0.38f, Math.min(0.88f, hsv[1] * 1.22f));
        hsv[2] = Math.max(0.18f, Math.min(0.43f, hsv[2] * 0.72f));
        return android.graphics.Color.HSVToColor(hsv);
    }

    private int blendArtworkColor(int foreground, int background, float amount) {
        float inverse = 1f - amount;
        int r = Math.round(((foreground >>> 16) & 255) * inverse + ((background >>> 16) & 255) * amount);
        int g = Math.round(((foreground >>> 8) & 255) * inverse + ((background >>> 8) & 255) * amount);
        int b = Math.round((foreground & 255) * inverse + (background & 255) * amount);
        return 0xff000000 | (r << 16) | (g << 8) | b;
    }

    private Drawable createMiniPlayerBackground(boolean focused) {
        Bitmap tintSource = miniArtworkTintSource != null && !miniArtworkTintSource.isRecycled()
                ? miniArtworkTintSource : currentBlurredArtwork;
        int tint = sampleArtworkTint(tintSource);
        int end = blendArtworkColor(tint, nightMode ? 0xff080f1b : 0xffedf3ff, 0.42f);
        GradientDrawable background = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT, new int[]{tint, end});
        background.setCornerRadius(0f);
        if (focused) background.setStroke(dp(1), COLOR_ACCENT);
        return background;
    }

    private LinearLayout createMiniPlayer() {
        LinearLayout dock = new LinearLayout(this);
        dock.setOrientation(LinearLayout.VERTICAL);
        dock.setGravity(Gravity.CENTER_VERTICAL);
        dock.setBackgroundDrawable(createMiniPlayerBackground(false));
        dock.setFocusable(true);
        dock.setClickable(true);

        miniProgressTrack = new FrameLayout(this);
        miniProgressTrack.setBackgroundColor(nightMode ? 0x443c5272 : 0x448095b5);
        miniProgressFill = new View(this);
        miniProgressFill.setBackgroundColor(COLOR_ACCENT);
        miniProgressTrack.addView(miniProgressFill,
                new FrameLayout.LayoutParams(0,dp(2),Gravity.LEFT));
        dock.addView(miniProgressTrack,new LinearLayout.LayoutParams(-1,dp(2)));

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        bar.setPadding(dp(9),dp(5),dp(9),dp(5));

        miniArtwork = new RoundImageView(this);
        miniArtwork.setScaleType(ImageView.ScaleType.CENTER_CROP);
        miniArtwork.setImageResource(R.drawable.albumart_mp_unknown_new);
        if(currentSong!=null){
            miniArtwork.setTag(Long.valueOf(currentSong.id));
            loadThumbnailAsync(currentSong,miniArtwork);
        }
        bar.addView(miniArtwork,new LinearLayout.LayoutParams(dp(45),dp(45)));

        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.setGravity(Gravity.CENTER_VERTICAL | Gravity.RIGHT);
        labels.setPadding(dp(10),0,dp(4),0);
        miniTitle = text(currentSong==null?"בחר שיר להתחלה":displaySongTitle(currentSong.title),
                13,COLOR_TEXT,true);
        miniSubtitle = text(currentSong==null?"הספרייה האישית שלך":currentSong.artist,11,COLOR_SUB,false);
        miniTitle.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        miniSubtitle.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        labels.addView(miniTitle,new LinearLayout.LayoutParams(-1,dp(21)));
        labels.addView(miniSubtitle,new LinearLayout.LayoutParams(-1,dp(18)));
        bar.addView(labels,new LinearLayout.LayoutParams(0,-1,1f));

        miniPlay = new ImageButton(this);
        miniPlay.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        miniPlay.setImageResource(isPlaying()?R.drawable.ic_media_pause_new:R.drawable.ic_media_play_new);
        miniPlay.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
        miniPlay.setPadding(dp(9),dp(8),dp(9),dp(8));
        miniPlay.setFocusable(true);
        miniPlay.setContentDescription("הפעל או השהה");
        miniPlay.setOnClickListener(new View.OnClickListener(){
            @Override public void onClick(View view){togglePlayback();}
        });
        bar.addView(miniPlay,new LinearLayout.LayoutParams(dp(38),dp(38)));
        dock.addView(bar,new LinearLayout.LayoutParams(-1,dp(58)));

        dock.setOnFocusChangeListener(new View.OnFocusChangeListener(){
            @Override public void onFocusChange(View view,boolean focused){
                view.setBackgroundDrawable(createMiniPlayerBackground(focused));
            }
        });
        dock.setOnClickListener(new View.OnClickListener(){
            @Override public void onClick(View view){
                if(currentSong!=null)renderNowPlaying();
                else openHomeCategory(TAB_SONGS,"שירים");
            }
        });
        updateMiniPlayerProgress();
        return dock;
    }
    private void updateMiniPlayerProgress() {
        if(miniProgressTrack==null || miniProgressFill==null)return;
        int width=miniProgressTrack.getWidth();
        if(width<=0)return;
        long duration=safeDuration(),position=safePosition();
        float fraction=currentSong==null || !playerPrepared || duration<=0L
                ? 0f : Math.max(0f,Math.min(1f,position/(float)duration));
        int fillWidth=Math.max(0,Math.min(width,Math.round(width*fraction)));
        FrameLayout.LayoutParams params=(FrameLayout.LayoutParams)miniProgressFill.getLayoutParams();
        if(params==null)params=new FrameLayout.LayoutParams(fillWidth,dp(2),Gravity.LEFT);
        params.width=fillWidth; params.height=dp(2);
        params.gravity=Gravity.LEFT|Gravity.CENTER_VERTICAL;
        miniProgressFill.setLayoutParams(params);
    }


    private void renderNowPlaying() {
        if (activeTab != TAB_NOW_PLAYING) lastContentTab = activeTab;
        activeTab = TAB_NOW_PLAYING;
        showingStatistics = false;
        statisticsScrollView = null;
        showingNowPlaying = true;
        shuffleButton = null;
        repeatButton = null;
        nowPlayingRoot = new LinearLayout(this);
        nowPlayingRoot.setOrientation(LinearLayout.VERTICAL);
        nowPlayingRoot.setBackgroundColor(COLOR_BG);

        // Fixed layout. Artwork leaves enough room for the timeline and controls.
        // after the song details, timeline and transport controls are placed.
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        content.setPadding(dp(12), dp(20), dp(12), 0);

        FrameLayout artHolder = new FrameLayout(this);
        nowArt = new RoundImageView(this);
        nowArt.setScaleType(ImageView.ScaleType.FIT_CENTER);
        nowArt.setScaleX(isPlaying() ? 1f : 0.94f);
        nowArt.setScaleY(isPlaying() ? 1f : 0.94f);
        nowArt.setImageResource(R.drawable.albumart_mp_unknown_new);
        artHolder.setBackgroundDrawable(roundedGradientSurface(COLOR_ROW,
                nightMode ? 0xff111d33 : 0xffedf3ff,
                nightMode ? 0xff2b3d60 : 0xffd8e4fa, 18));
        artHolder.addView(nowArt, new FrameLayout.LayoutParams(-1, -1, Gravity.CENTER));
        LinearLayout.LayoutParams artParams = new LinearLayout.LayoutParams(-1, 0, 1.02f);
        artParams.topMargin = dp(10);
        artParams.bottomMargin = dp(3);
        content.addView(artHolder, artParams);

        nowTitle = text(currentSong == null ? "אין שיר נבחר" : displaySongTitle(currentSong.title), 17, COLOR_TEXT, true);
        nowTitle.setGravity(Gravity.CENTER);
        nowTitle.setSingleLine(true);
        content.addView(nowTitle, new LinearLayout.LayoutParams(-1, dp(20)));
        nowArtist = text(currentSong == null ? "" : currentSong.artist, 13, COLOR_SUB, false);
        nowArtist.setGravity(Gravity.CENTER);
        content.addView(nowArtist, new LinearLayout.LayoutParams(-1, dp(15)));
        content.addView(new View(this), new LinearLayout.LayoutParams(-1, 0, 0.05f));

        LinearLayout timeline = new LinearLayout(this);
        timeline.setOrientation(LinearLayout.VERTICAL);
        timeline.setPadding(0, 0, 0, 0);

        seekBar = new SeekBar(this);
        seekBar.setProgressDrawable(new TimelineProgressDrawable());
        seekBar.setMax(currentSong == null ? 1 : (int)Math.max(1, currentSong.duration));
        seekBar.setProgress(player != null ? safePosition() : 0);
        // Near edge-to-edge, with only a small thumb safety inset.
        seekBar.setPadding(dp(3), dp(3), dp(3), dp(3));
        seekBar.setMinimumHeight(dp(34));
        if (Build.VERSION.SDK_INT >= 17) seekBar.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        seekBar.setThumb(createTimelineThumb());
        seekBar.setThumbOffset(dp(3));
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) { }
            @Override public void onStartTrackingTouch(SeekBar bar) { userSeeking = true; }
            @Override public void onStopTrackingTouch(SeekBar bar) {
                userSeeking = false;
                if (player != null && playerPrepared) {
                    cancelCrossfadeForSeek();
                    try { player.seekTo(bar.getProgress()); } catch (Exception ignored) { }
                }
            }
        });
        timeline.addView(seekBar, new LinearLayout.LayoutParams(-1, dp(34)));

        LinearLayout timeRow = new LinearLayout(this);
        timeRow.setOrientation(LinearLayout.HORIZONTAL);
        if (Build.VERSION.SDK_INT >= 17) timeRow.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        timeRow.setGravity(Gravity.CENTER_VERTICAL);
        timeRow.setPadding(dp(3), 0, dp(3), 0);
        elapsedText = text(formatTime(player == null ? 0 : safePosition()), 10, COLOR_TEXT, false);
        elapsedText.setGravity(Gravity.LEFT | Gravity.CENTER_VERTICAL);
        durationText = text(formatTime(currentSong == null ? 0 : currentSong.duration), 10, COLOR_TEXT, false);
        durationText.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        timeRow.addView(elapsedText, new LinearLayout.LayoutParams(0, dp(15), 1f));
        timeRow.addView(durationText, new LinearLayout.LayoutParams(0, dp(15), 1f));
        timeline.addView(timeRow, new LinearLayout.LayoutParams(-1, dp(16)));

        updateSeekBarTimeline(safePosition(), safeDuration());
        LinearLayout.LayoutParams timelineParams = new LinearLayout.LayoutParams(-1, dp(50));
        timelineParams.topMargin = dp(1);
        content.addView(timeline, timelineParams);

        LinearLayout controls = new LinearLayout(this);
        controls.setGravity(Gravity.CENTER);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        if (Build.VERSION.SDK_INT >= 17) controls.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        controls.setPadding(0, 0, 0, 0);
        TransportButton previous = new TransportButton(this, TransportButton.TYPE_PREVIOUS);
        previous.setContentDescription("השיר הקודם; לחיצה ארוכה: הרצה אחורה");
        previous.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        installHoldSeek(previous, -1, new Runnable() {
            @Override public void run() { playPrevious(); }
        });
        LinearLayout.LayoutParams sideParams = new LinearLayout.LayoutParams(dp(42), dp(42));
        sideParams.rightMargin = dp(28);
        controls.addView(previous, sideParams);

        nowPlayButton = new TransportButton(this, TransportButton.TYPE_PLAY);
        nowPlayButton.setPlaying(isPlaying());
        nowPlayButton.setContentDescription("הפעל או השהה");
        nowPlayButton.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        nowPlayButton.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { togglePlayback(); }
        });
        controls.addView(nowPlayButton, new LinearLayout.LayoutParams(dp(38), dp(38)));

        TransportButton next = new TransportButton(this, TransportButton.TYPE_NEXT);
        next.setContentDescription("השיר הבא; לחיצה ארוכה: הרצה קדימה");
        next.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        installHoldSeek(next, 1, new Runnable() {
            @Override public void run() { playNext(true); }
        });
        LinearLayout.LayoutParams nextParams = new LinearLayout.LayoutParams(dp(42), dp(42));
        nextParams.leftMargin = dp(28);
        controls.addView(next, nextParams);

        content.addView(controls, new LinearLayout.LayoutParams(-1, dp(54)));

        nowPlayingRoot.addView(content, new LinearLayout.LayoutParams(-1, 0, 1f));
        FrameLayout playerFrame = new FrameLayout(this);
        playerFrame.addView(nowPlayingRoot, new FrameLayout.LayoutParams(-1, -1));
        volumePopup = createVolumePopup();
        FrameLayout.LayoutParams volumeParams = new FrameLayout.LayoutParams(dp(76), dp(174),
                Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        volumeParams.rightMargin = dp(8);
        playerFrame.addView(volumePopup, volumeParams);
        setMainContentView(playerFrame);
        animateScreenEntrance(nowPlayingRoot);
        loadArtworkAsync(currentSong, nowArt);
        updatePlayerButtons();
    }

    /** Update the existing player screen in place when the track changes. */
    private void updateNowPlayingForCurrentTrack() {
        if (nowPlayingRoot == null || nowArt == null) {
            renderNowPlaying();
            return;
        }
        if (nowTitle != null) nowTitle.setText(currentSong == null ? "אין שיר נבחר" : displaySongTitle(currentSong.title));
        if (nowArtist != null) nowArtist.setText(currentSong == null ? "" : currentSong.artist);
        int duration = safeDuration();
        if (seekBar != null) {
            userSeeking = false;
            seekBar.setMax(Math.max(1, duration));
            updateSeekBarTimeline(0, duration);
        }
        if (elapsedText != null) elapsedText.setText("0:00");
        if (durationText != null) durationText.setText(formatTime(duration));
        loadArtworkAsync(currentSong, nowArt);
        updatePlayerButtons();
    }

    private void loadArtworkAsync(final Song song, final ImageView target) {
        if (song == null || target == null || artworkExecutor.isShutdown()) return;
        final long songId = song.id;
        final int requestToken = ++artworkRequestToken;
        if (pendingArtworkTask != null) pendingArtworkTask.cancel(true);
        // Remove canceled queued jobs so a rapid series of skips cannot build up a backlog.
        artworkExecutor.purge();
        try {
            pendingArtworkTask = artworkExecutor.submit(new Runnable() {
                @Override public void run() {
                    final Bitmap bitmap;
                    final Bitmap blurredBackground;
                    try {
                        bitmap = loadArtwork(song);
                        if (bitmap == null || Thread.currentThread().isInterrupted()
                                || requestToken != artworkRequestToken) return;
                        blurredBackground = createBlurredDarkArtwork(bitmap);
                    } catch (OutOfMemoryError memoryError) {
                        Log.e(TAG, "Not enough memory to load artwork for track " + songId, memoryError);
                        artworkCache.evictAll();
                        return;
                    }
                    if (Thread.currentThread().isInterrupted() || requestToken != artworkRequestToken) {
                        if (blurredBackground != null && !blurredBackground.isRecycled()) blurredBackground.recycle();
                        return;
                    }
                    handler.post(new Runnable() {
                        @Override public void run() {
                            if (isFinishing() || requestToken != artworkRequestToken
                                    || currentSong == null || currentSong.id != songId || nowArt != target) {
                                if (blurredBackground != null && !blurredBackground.isRecycled()) blurredBackground.recycle();
                                return;
                            }
                            target.setImageBitmap(bitmap);
                            fitArtworkViewToBitmap(target, bitmap);
                            applyNowPlayingBackground(blurredBackground, target);
                            updateRemoteMetadata(bitmap);
                        }
                    });
                }
            });
        } catch (RuntimeException error) {
            Log.w(TAG, "Could not queue artwork request", error);
        }
    }

    private void fitArtworkViewToBitmap(final ImageView target, final Bitmap bitmap) {
        target.post(new Runnable() {
            @Override public void run() {
                if (target != nowArt || target.getParent() == null || bitmap == null) return;
                View holder = (View) target.getParent();
                int maxWidth = holder.getWidth() - holder.getPaddingLeft() - holder.getPaddingRight();
                int maxHeight = holder.getHeight() - holder.getPaddingTop() - holder.getPaddingBottom();
                if (maxWidth <= 0 || maxHeight <= 0 || bitmap.getWidth() <= 0 || bitmap.getHeight() <= 0) return;
                float aspect = bitmap.getWidth() / (float) bitmap.getHeight();
                float width = maxWidth;
                float height = width / aspect;
                if (height > maxHeight) {
                    height = maxHeight;
                    width = height * aspect;
                }
                FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                        Math.max(1, Math.round(width)), Math.max(1, Math.round(height)), Gravity.CENTER);
                target.setScaleType(ImageView.ScaleType.FIT_CENTER);
                target.setLayoutParams(params);
            }
        });
    }

    /**
     * Handle the whole press gesture ourselves. The platform long-click callback
     * can race with ACTION_UP on older touch drivers; this timer-based gesture
     * starts seeking after 450 ms and repeats until the finger is released.
     */
    private void installHoldSeek(final View control, final int direction, final Runnable shortClick) {
        if (!(control instanceof TransportButton)) return;
        ((TransportButton) control).setSeekGesture(direction, shortClick);
    }

    private void beginContinuousSeek(int direction) {
        if (player == null || !playerPrepared) return;
        try {
            int duration = player.getDuration();
            if (duration <= 0) return;
            heldSeekDuration = duration;
            heldSeekPosition = player.getCurrentPosition();
            seekDirection = direction;
            heldSeekPosition = Math.max(0, Math.min(heldSeekDuration,
                    heldSeekPosition + direction * 2500));
            cancelCrossfadeForSeek();
            player.seekTo(heldSeekPosition);
            if (seekBar != null) updateSeekBarTimeline(heldSeekPosition, heldSeekDuration);
            if (elapsedText != null) elapsedText.setText(formatTime(heldSeekPosition));
            handler.removeCallbacks(heldSeekRunnable);
            handler.postDelayed(heldSeekRunnable, 450L);
        } catch (IllegalStateException ignored) {
            seekDirection = 0;
        }
    }

    private void seekByMillis(int deltaMillis) {
        if (player == null || !playerPrepared) return;
        try {
            int duration = player.getDuration();
            if (duration <= 0) return;
            int target = Math.max(0, Math.min(duration, player.getCurrentPosition() + deltaMillis));
            seekDirection = 0;
            handler.removeCallbacks(heldSeekRunnable);
            heldSeekDuration = duration;
            heldSeekPosition = target;
            cancelCrossfadeForSeek();
            player.seekTo(target);
            if (seekBar != null) updateSeekBarTimeline(target, duration);
            if (elapsedText != null) elapsedText.setText(formatTime(target));
            if (durationText != null) durationText.setText(formatTime(duration));
        } catch (IllegalStateException error) {
            Log.w(TAG, "Hardware-key seek failed", error);
        }
    }

    private void seekToAbsolute(int requestedPosition) {
        if (player == null || !playerPrepared) return;
        try {
            int duration = heldSeekDuration > 0 ? heldSeekDuration : player.getDuration();
            int target = Math.max(0, Math.min(duration, requestedPosition));
            cancelCrossfadeForSeek();
            player.seekTo(target);
            if (seekBar != null) updateSeekBarTimeline(target, duration);
            if (elapsedText != null) elapsedText.setText(formatTime(target));
        } catch (IllegalStateException ignored) { }
    }

    private TextView controlText(String label, int color) {
        TextView v = text(label, 22, color, true);
        v.setGravity(Gravity.CENTER);
        v.setFocusable(true);
        return v;
    }

    private ImageButton controlImage(int resource) {
        ImageButton b = new ImageButton(this);
        b.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        b.setImageResource(resource);
        b.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
        b.setPadding(dp(5), dp(5), dp(5), dp(5));
        b.setFocusable(true);
        return b;
    }

    private int artworkSampleSize(int width, int height) {
        int sample = 1;
        int largest = Math.max(width, height);
        while (largest / sample > MAX_ARTWORK_SIZE) sample *= 2;
        return Math.max(1, sample);
    }

    private int artworkSampleSize(int width, int height, int maxSide) {
        int sample = 1;
        int largest = Math.max(width, height);
        int target = Math.max(96, maxSide);
        while (largest / sample > target * 2) sample *= 2;
        return Math.max(1, sample);
    }

    private Bitmap decodeArtworkFile(String path, int maxSide) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(path, bounds);
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = artworkSampleSize(bounds.outWidth, bounds.outHeight, maxSide);
            options.inPreferredConfig = Bitmap.Config.RGB_565;
            options.inDither = true;
            options.inScaled = false;
            return BitmapFactory.decodeFile(path, options);
        } catch (RuntimeException error) {
            Log.w(TAG, "Could not decode thumbnail artwork file " + path, error);
            return null;
        }
    }

    private Bitmap decodeArtworkBytes(byte[] bytes, int maxSide) {
        if (bytes == null || bytes.length == 0) return null;
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(bytes, 0, bytes.length, bounds);
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = artworkSampleSize(bounds.outWidth, bounds.outHeight, maxSide);
            options.inPreferredConfig = Bitmap.Config.RGB_565;
            options.inDither = true;
            options.inScaled = false;
            return BitmapFactory.decodeByteArray(bytes, 0, bytes.length, options);
        } catch (RuntimeException error) {
            Log.w(TAG, "Could not decode embedded thumbnail artwork", error);
            return null;
        }
    }

    private Bitmap decodeArtworkUri(Uri uri, int maxSide) {
        java.io.InputStream input = null;
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            input = getContentResolver().openInputStream(uri);
            if (input == null) return null;
            BitmapFactory.decodeStream(input, null, bounds);
            input.close();
            input = null;
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = artworkSampleSize(bounds.outWidth, bounds.outHeight, maxSide);
            options.inPreferredConfig = Bitmap.Config.RGB_565;
            options.inDither = true;
            options.inScaled = false;
            input = getContentResolver().openInputStream(uri);
            return input == null ? null : BitmapFactory.decodeStream(input, null, options);
        } catch (Exception error) {
            Log.w(TAG, "Could not decode thumbnail artwork URI " + uri, error);
            return null;
        } finally {
            if (input != null) try { input.close(); } catch (Exception ignored) { }
        }
    }

    private Bitmap decodeEmbeddedArtwork(Song song, int maxSide) {
        if (song == null) return null;
        Bitmap bitmap = decodeEmbeddedArtworkFromPath(song.path, maxSide);
        if (bitmap == null) bitmap = decodeEmbeddedArtworkFromUri(song.uri, maxSide);
        return bitmap;
    }

    private Bitmap decodeEmbeddedArtworkFromPath(String path, int maxSide) {
        if (path == null || path.length() == 0) return null;
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        try {
            retriever.setDataSource(path);
            return decodeArtworkBytes(retriever.getEmbeddedPicture(), maxSide);
        } catch (Exception error) {
            Log.d(TAG, "No embedded thumbnail artwork at path " + path, error);
            return null;
        } finally {
            try { retriever.release(); } catch (Exception ignored) { }
        }
    }

    private Bitmap decodeEmbeddedArtworkFromUri(Uri uri, int maxSide) {
        if (uri == null) return null;
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        try {
            retriever.setDataSource(this, uri);
            return decodeArtworkBytes(retriever.getEmbeddedPicture(), maxSide);
        } catch (Exception error) {
            Log.d(TAG, "No embedded thumbnail artwork at URI " + uri, error);
            return null;
        } finally {
            try { retriever.release(); } catch (Exception ignored) { }
        }
    }

    private Bitmap findFolderArtwork(Song song, int maxSide) {
        if (song == null || song.path == null) return null;
        File folder = new File(song.path).getParentFile();
        if (folder == null || !folder.isDirectory()) return null;
        String[] preferred = new String[]{
                "cover.jpg", "cover.jpeg", "cover.png", "folder.jpg", "folder.jpeg",
                "folder.png", "front.jpg", "front.png", "albumart.jpg", "albumart.png"
        };
        for (String name : preferred) {
            File candidate = new File(folder, name);
            if (candidate.isFile()) {
                Bitmap bitmap = decodeArtworkFile(candidate.getAbsolutePath(), maxSide);
                if (bitmap != null) return bitmap;
            }
        }
        File[] images = folder.listFiles();
        if (images == null) return null;
        File best = null;
        for (File candidate : images) {
            if (!candidate.isFile()) continue;
            String name = candidate.getName().toLowerCase(Locale.US);
            if (!(name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png")
                    || name.endsWith(".webp"))) continue;
            if (best == null || candidate.length() > best.length()) best = candidate;
        }
        return best == null ? null : decodeArtworkFile(best.getAbsolutePath(), maxSide);
    }

    private Bitmap loadThumbnailArtwork(Song song) {
        if (song == null) return null;
        Bitmap cached = artworkCache.get(song.id);
        if (cached != null && !cached.isRecycled()) return cached;

        final int maxSide = 160;
        Bitmap bitmap = decodeEmbeddedArtwork(song, maxSide);
        if (bitmap == null) bitmap = findFolderArtwork(song, maxSide);
        if (bitmap == null && song.albumArtPath != null) {
            File file = new File(song.albumArtPath);
            if (file.isFile()) bitmap = decodeArtworkFile(song.albumArtPath, maxSide);
        }
        if (bitmap == null && song.albumId >= 0) {
            Uri artUri = Uri.parse("content://media/external/audio/albumart/" + song.albumId);
            bitmap = decodeArtworkUri(artUri, maxSide);
        }
        // Keep the generated fallback only for tracks without any embedded or folder art.
        if (bitmap == null) bitmap = createGeneratedArtwork(song);
        return bitmap;
    }



    private Bitmap decodeArtworkFile(String path) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(path, bounds);
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = artworkSampleSize(bounds.outWidth, bounds.outHeight);
            options.inPreferredConfig = Bitmap.Config.ARGB_8888;
            options.inDither = false;
            options.inScaled = false;
            return BitmapFactory.decodeFile(path, options);
        } catch (RuntimeException error) {
            Log.w(TAG, "Could not decode album artwork file " + path, error);
            return null;
        }
    }

    private Bitmap decodeArtworkBytes(byte[] bytes) {
        if (bytes == null || bytes.length == 0) return null;
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(bytes, 0, bytes.length, bounds);
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = artworkSampleSize(bounds.outWidth, bounds.outHeight);
            options.inPreferredConfig = Bitmap.Config.ARGB_8888;
            options.inDither = false;
            options.inScaled = false;
            return BitmapFactory.decodeByteArray(bytes, 0, bytes.length, options);
        } catch (RuntimeException error) {
            Log.w(TAG, "Could not decode embedded album artwork", error);
            return null;
        }
    }

    private Bitmap decodeArtworkUri(Uri uri) {
        java.io.InputStream input = null;
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            input = getContentResolver().openInputStream(uri);
            if (input == null) return null;
            BitmapFactory.decodeStream(input, null, bounds);
            input.close();
            input = null;
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = artworkSampleSize(bounds.outWidth, bounds.outHeight);
            options.inPreferredConfig = Bitmap.Config.ARGB_8888;
            options.inDither = false;
            options.inScaled = false;
            input = getContentResolver().openInputStream(uri);
            return input == null ? null : BitmapFactory.decodeStream(input, null, options);
        } catch (Exception error) {
            Log.w(TAG, "Could not decode album artwork URI " + uri, error);
            return null;
        } finally {
            if (input != null) try { input.close(); } catch (Exception ignored) { }
        }
    }

    private Bitmap decodeEmbeddedArtworkFromPath(String path) {
        if (path == null || path.length() == 0) return null;
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        try {
            retriever.setDataSource(path);
            return decodeArtworkBytes(retriever.getEmbeddedPicture());
        } catch (Exception error) {
            Log.d(TAG, "No embedded artwork at path " + path, error);
            return null;
        } finally {
            try { retriever.release(); } catch (Exception ignored) { }
        }
    }

    private Bitmap decodeEmbeddedArtworkFromUri(Uri uri) {
        if (uri == null) return null;
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        try {
            retriever.setDataSource(this, uri);
            return decodeArtworkBytes(retriever.getEmbeddedPicture());
        } catch (Exception error) {
            Log.d(TAG, "No embedded artwork at URI " + uri, error);
            return null;
        } finally {
            try { retriever.release(); } catch (Exception ignored) { }
        }
    }

    private Bitmap decodeEmbeddedArtwork(Song song) {
        if (song == null) return null;
        Bitmap bitmap = decodeEmbeddedArtworkFromPath(song.path);
        if (bitmap == null) bitmap = decodeEmbeddedArtworkFromUri(song.uri);
        return bitmap;
    }

    private Bitmap findFolderArtwork(Song song) {
        if (song == null || song.path == null) return null;
        File folder = new File(song.path).getParentFile();
        if (folder == null || !folder.isDirectory()) return null;

        String[] preferred = new String[]{
                "cover.jpg", "cover.jpeg", "cover.png", "folder.jpg", "folder.jpeg",
                "folder.png", "front.jpg", "front.png", "albumart.jpg", "albumart.png"
        };
        for (String name : preferred) {
            File candidate = new File(folder, name);
            if (candidate.isFile()) {
                Bitmap bitmap = decodeArtworkFile(candidate.getAbsolutePath());
                if (bitmap != null) return bitmap;
            }
        }

        File[] images = folder.listFiles();
        if (images == null) return null;
        File best = null;
        for (File candidate : images) {
            if (!candidate.isFile()) continue;
            String name = candidate.getName().toLowerCase(Locale.US);
            if (!(name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png")
                    || name.endsWith(".webp"))) continue;
            if (best == null || candidate.length() > best.length()) best = candidate;
        }
        return best == null ? null : decodeArtworkFile(best.getAbsolutePath());
    }

    private Bitmap loadArtwork(Song song) {
        if (song == null) return null;
        Bitmap cached = artworkCache.get(song.id);
        if (cached != null && !cached.isRecycled()) return cached;

        // Embedded covers are often the original, highest-resolution image and
        // are not always exposed through MediaStore's ALBUM_ART path.
        Bitmap bitmap = decodeEmbeddedArtwork(song);
        if (bitmap == null) bitmap = findFolderArtwork(song);
        if (bitmap == null && song.albumArtPath != null) {
            File file = new File(song.albumArtPath);
            if (file.isFile()) bitmap = decodeArtworkFile(song.albumArtPath);
        }
        if (bitmap == null && song.albumId >= 0) {
            Uri artUri = Uri.parse("content://media/external/audio/albumart/" + song.albumId);
            bitmap = decodeArtworkUri(artUri);
        }
        if (bitmap == null) bitmap = createGeneratedArtwork(song);
        if (bitmap != null && !bitmap.isRecycled()) artworkCache.put(song.id, bitmap);
        return bitmap;
    }

    private Bitmap createGeneratedArtwork(Song song) {
        final int size = 720;
        String title = displaySongTitle(song.title);
        String artist = clean(song.artist, "אמן לא ידוע");
        if (title.length() > 78) title = title.substring(0, 75) + "…";
        if (artist.length() > 60) artist = artist.substring(0, 57) + "…";

        // A seeded random pair gives every song its own vivid, but not fluorescent, palette.
        // The seed keeps a track's cover consistent between app launches.
        long seed = (song.id * 0x9E3779B97F4A7C15L)
                ^ ((long) title.hashCode() << 32) ^ artist.hashCode();
        Random colorRandom = new Random(seed);
        float hueA = colorRandom.nextInt(360);
        float hueB = (hueA + 62f + colorRandom.nextInt(112)) % 360f;
        float[] hsvA = new float[]{hueA, 0.66f + colorRandom.nextFloat() * 0.16f,
                0.68f + colorRandom.nextFloat() * 0.14f};
        float[] hsvB = new float[]{hueB, 0.64f + colorRandom.nextFloat() * 0.17f,
                0.68f + colorRandom.nextFloat() * 0.14f};
        int colorA = android.graphics.Color.HSVToColor(hsvA);
        int colorB = android.graphics.Color.HSVToColor(hsvB);
        hsvA[2] *= 0.43f;
        hsvB[2] *= 0.43f;
        int darkA = android.graphics.Color.HSVToColor(hsvA);
        int darkB = android.graphics.Color.HSVToColor(hsvB);

        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);

        Paint background = new Paint(Paint.ANTI_ALIAS_FLAG);
        background.setShader(new LinearGradient(0f, 0f, size, size,
                new int[]{darkA, colorA, colorB, darkB},
                new float[]{0f, 0.36f, 0.70f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, size, size, background);

        // Two soft light pools enrich the blend while keeping the composition restrained.
        Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
        glow.setShader(new RadialGradient(size * 0.20f, size * 0.18f, size * 0.74f,
                new int[]{0x39000000 | (colorA & 0x00ffffff), 0x00000000},
                new float[]{0f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawCircle(size * 0.20f, size * 0.18f, size * 0.74f, glow);
        glow.setShader(new RadialGradient(size * 0.86f, size * 0.84f, size * 0.64f,
                new int[]{0x30000000 | (colorB & 0x00ffffff), 0x00000000},
                new float[]{0f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawCircle(size * 0.86f, size * 0.84f, size * 0.64f, glow);

        // Very subtle graphic geometry, not a busy template.
        Paint decoration = new Paint(Paint.ANTI_ALIAS_FLAG);
        decoration.setStyle(Paint.Style.FILL);
        decoration.setColor(0x14ffffff);
        Path angledShape = new Path();
        angledShape.moveTo(0f, size * 0.12f);
        angledShape.lineTo(size * 0.25f, 0f);
        angledShape.lineTo(size * 0.40f, 0f);
        angledShape.lineTo(0f, size * 0.33f);
        angledShape.close();
        canvas.drawPath(angledShape, decoration);

        float[] titleHsv = new float[]{hueA, 0.42f, 1f};
        int titleColor = android.graphics.Color.HSVToColor(titleHsv);
        float[] artistHsv = new float[]{hueB, 0.52f, 1f};
        int artistColor = android.graphics.Color.HSVToColor(artistHsv);

        String[] fontFamilies = new String[]{"sans-serif", "sans-serif-condensed",
                "serif", "casual", "cursive"};
        int fontSeed = (int) (seed ^ (seed >>> 32));
        String titleFamily = fontFamilies[Math.abs(fontSeed % fontFamilies.length)];
        String artistFamily = fontFamilies[Math.abs((fontSeed + 3) % fontFamilies.length)];

        TextPaint titlePaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        titlePaint.setColor(titleColor);
        titlePaint.setTypeface(Typeface.create(titleFamily, Typeface.BOLD));
        titlePaint.setTextSize(title.length() > 48 ? 72f : (title.length() > 28 ? 86f : 100f));
        titlePaint.setShadowLayer(9f, 0f, 3f, 0x88000000);

        TextPaint artistPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        artistPaint.setColor(artistColor);
        artistPaint.setTypeface(Typeface.create(artistFamily, Typeface.BOLD));
        artistPaint.setTextSize(54f);
        artistPaint.setShadowLayer(7f, 0f, 2f, 0x77000000);

        int textWidth = size - 112;
        StaticLayout titleLayout = new StaticLayout(title, titlePaint, textWidth,
                Layout.Alignment.ALIGN_CENTER, 1.08f, 0f, true);
        StaticLayout artistLayout = new StaticLayout(artist, artistPaint, textWidth,
                Layout.Alignment.ALIGN_CENTER, 1.10f, 0f, true);
        int gap = 28;
        int totalHeight = titleLayout.getHeight() + gap + artistLayout.getHeight();
        float y = Math.max(188f, (size - totalHeight) / 2f);

        canvas.save();
        canvas.translate(71f, y);
        titleLayout.draw(canvas);
        canvas.translate(0f, titleLayout.getHeight() + gap);
        artistLayout.draw(canvas);
        canvas.restore();

        Paint border = new Paint(Paint.ANTI_ALIAS_FLAG);
        border.setColor(0x35ffffff);
        border.setStyle(Paint.Style.STROKE);
        border.setStrokeWidth(2f);
        canvas.drawRoundRect(new RectF(18f, 18f, size - 18f, size - 18f), 25f, 25f, border);
        return bitmap;
    }

    /** Remove a leading track number for display only; keep the original metadata untouched. */
    private String displaySongTitle(String rawTitle) {
        if (rawTitle == null) return "";
        int index = 0;
        while (index < rawTitle.length() && Character.isDigit(rawTitle.charAt(index))) index++;
        if (index == 0) return rawTitle;
        while (index < rawTitle.length()) {
            char ch = rawTitle.charAt(index);
            if (Character.isWhitespace(ch) || ch == '-' || ch == '_' || ch == '.' || ch == ')' || ch == ']') {
                index++;
            } else {
                break;
            }
        }
        String display = rawTitle.substring(index).trim();
        return display.length() == 0 ? rawTitle.trim() : display;
    }

    /**
     * Produce a small, darkened blur from the real or generated cover.
     * This runs on the artwork worker thread; the original cached cover is never modified.
     */
    private Bitmap createBlurredDarkArtwork(Bitmap source) {
        if (source == null || source.isRecycled()
                || source.getWidth() <= 0 || source.getHeight() <= 0) return null;
        final int side = 128;
        Bitmap scaled = Bitmap.createScaledBitmap(source, side, side, true);
        if (scaled == source) {
            scaled = source.copy(Bitmap.Config.ARGB_8888, false);
            if (scaled == null) return null;
        }
        int[] pixels = new int[side * side];
        int[] temp = new int[side * side];
        int[] blurred = new int[side * side];
        scaled.getPixels(pixels, 0, side, 0, 0, side, side);
        boxBlurArtwork(pixels, temp, side, side, 9, true);
        boxBlurArtwork(temp, blurred, side, side, 9, false);
        boxBlurArtwork(blurred, temp, side, side, 7, true);
        boxBlurArtwork(temp, blurred, side, side, 7, false);
        for (int i = 0; i < blurred.length; i++) {
            int color = blurred[i];
            int red = (int) (((color >>> 16) & 0xff) * 0.52f);
            int green = (int) (((color >>> 8) & 0xff) * 0.52f);
            int blue = (int) ((color & 0xff) * 0.52f);
            blurred[i] = 0xff000000 | (red << 16) | (green << 8) | blue;
        }
        Bitmap result = Bitmap.createBitmap(blurred, side, side, Bitmap.Config.ARGB_8888);
        if (scaled != source && !scaled.isRecycled()) scaled.recycle();
        return result;
    }

    private void boxBlurArtwork(int[] input, int[] output, int width, int height,
                                int radius, boolean horizontal) {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int count = 0;
                int red = 0;
                int green = 0;
                int blue = 0;
                for (int offset = -radius; offset <= radius; offset++) {
                    int sx = horizontal ? Math.max(0, Math.min(width - 1, x + offset)) : x;
                    int sy = horizontal ? y : Math.max(0, Math.min(height - 1, y + offset));
                    int color = input[sy * width + sx];
                    red += (color >>> 16) & 0xff;
                    green += (color >>> 8) & 0xff;
                    blue += color & 0xff;
                    count++;
                }
                output[y * width + x] = 0xff000000
                        | ((red / count) << 16) | ((green / count) << 8) | (blue / count);
            }
        }
    }

    private void applyNowPlayingBackground(Bitmap blurredArtwork, ImageView target) {
        if (target == null || nowArt != target || currentSong == null
                || target.getParent() == null || blurredArtwork == null) return;
        currentBlurredArtwork = blurredArtwork;
        miniArtworkTintSource = blurredArtwork;
        if (nowPlayingRoot != null) {
            nowPlayingRoot.setBackgroundDrawable(new DarkArtworkDrawable(blurredArtwork));
        }
        if (miniPlayer != null) {
            miniPlayer.setBackgroundDrawable(createMiniPlayerBackground(false));
        }
        View holder = (View) target.getParent();
        holder.setBackgroundColor(android.graphics.Color.TRANSPARENT);

        if (nowTitle != null) {
            nowTitle.setTextColor(0xfffaf9ff);
            nowTitle.setShadowLayer(dp(3), 0f, dp(1), 0xaa000000);
        }
        if (nowArtist != null) {
            nowArtist.setTextColor(0xffdedbe6);
            nowArtist.setShadowLayer(dp(2), 0f, dp(1), 0x99000000);
        }
        if (elapsedText != null) elapsedText.setTextColor(0xfff4f1f8);
        if (durationText != null) durationText.setTextColor(0xfff4f1f8);
    }

    /** Draws the blurred cover without stretching its aspect ratio. */
    private static class DarkArtworkDrawable extends Drawable {
        private final Bitmap bitmap;
        private final Paint imagePaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private final Paint shadePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        DarkArtworkDrawable(Bitmap bitmap) {
            this.bitmap = bitmap;
        }

        @Override public void draw(Canvas canvas) {
            if (bitmap == null || bitmap.isRecycled()) return;
            android.graphics.Rect bounds = getBounds();
            if (bounds.width() <= 0 || bounds.height() <= 0) return;
            float scale = Math.max(bounds.width() / (float) bitmap.getWidth(),
                    bounds.height() / (float) bitmap.getHeight());
            float width = bitmap.getWidth() * scale;
            float height = bitmap.getHeight() * scale;
            RectF destination = new RectF(
                    bounds.centerX() - width / 2f,
                    bounds.centerY() - height / 2f,
                    bounds.centerX() + width / 2f,
                    bounds.centerY() + height / 2f);
            canvas.save();
            canvas.clipRect(bounds);
            canvas.drawBitmap(bitmap, null, destination, imagePaint);
            shadePaint.setShader(new LinearGradient(0f, bounds.top, 0f, bounds.bottom,
                    new int[]{0x42000000, 0x18000000, 0x65000000},
                    new float[]{0f, 0.48f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRect(bounds, shadePaint);
            shadePaint.setShader(null);
            canvas.restore();
        }

        @Override public void setAlpha(int alpha) {
            imagePaint.setAlpha(alpha);
            shadePaint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override public void setColorFilter(android.graphics.ColorFilter colorFilter) {
            imagePaint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override public int getOpacity() {
            return android.graphics.PixelFormat.OPAQUE;
        }
    }

    private void updatePlayerButtons() {
        boolean playing = isPlaying();
        if (nowPlayButton != null) nowPlayButton.setPlaying(playing);
        if (nowArt != null) {
            float targetScale = playing ? 1f : 0.94f;
            nowArt.animate().scaleX(targetScale).scaleY(targetScale).setDuration(240L).start();
        }
        updateRemotePlaybackState();
        if (miniPlay != null) miniPlay.setImageResource(playing ? R.drawable.ic_media_pause_new : R.drawable.ic_media_play_new);
        if (shuffleButton != null) shuffleButton.setTextColor(shuffle ? COLOR_ACCENT : COLOR_SUB);
        if (repeatButton != null) {
            repeatButton.setText(repeatMode == 2 ? "1↻" : "↻");
            repeatButton.setTextColor(repeatMode == 0 ? COLOR_SUB : COLOR_ACCENT);
        }
        updateMiniPlayerText();
    }

    private View createVolumePopup() {
        LinearLayout panel=new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER);
        panel.setPadding(dp(8),dp(8),dp(8),dp(8));
        panel.setBackgroundDrawable(roundRect(0xee292d35,22));
        if(Build.VERSION.SDK_INT>=21)panel.setElevation(dp(8));
        TextView icon=text("♫",21,0xffffffff,true);
        icon.setGravity(Gravity.CENTER);
        panel.addView(icon,new LinearLayout.LayoutParams(-1,dp(32)));
        volumeMeter=new VolumeMeterView(this);
        LinearLayout.LayoutParams meterParams=new LinearLayout.LayoutParams(dp(20),dp(86));
        meterParams.topMargin=dp(5);
        meterParams.bottomMargin=dp(5);
        panel.addView(volumeMeter,meterParams);
        panel.setVisibility(View.GONE);
        panel.setAlpha(0f);
        panel.setClickable(false);
        return panel;
    }

    private void adjustMediaVolume(boolean raise) {
        AudioManager manager=audioManager;
        if(manager==null)manager=(AudioManager)getSystemService(AUDIO_SERVICE);
        if(manager==null)return;
        try{
            int max=manager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            int current=manager.getStreamVolume(AudioManager.STREAM_MUSIC);
            int next=Math.max(0,Math.min(max,current+(raise?1:-1)));
            if(next!=current)manager.setStreamVolume(AudioManager.STREAM_MUSIC,next,0);
            showVolumePopup(next,max);
        }catch(RuntimeException error){Log.w(TAG,"Could not adjust media stream volume",error);}
    }

    private void showVolumePopup(int current,int max) {
        if(volumePopup==null)return;
        if(volumeMeter!=null)volumeMeter.setLevel(current,max);

        boolean alreadyVisible=volumePopup.getVisibility()==View.VISIBLE;
        handler.removeCallbacks(hideVolumePopupRunnable);
        volumePopup.animate().cancel();

        if(!alreadyVisible){
            volumePopup.setVisibility(View.VISIBLE);
            volumePopup.setAlpha(0f);
            volumePopup.setTranslationX(dp(86));
            volumePopup.animate().translationX(0f).alpha(1f).setDuration(180L).start();
        }else{
            // Do not replay the entrance animation for every repeated volume press.
            // This also interrupts a hide animation if the user presses a key as it closes.
            volumePopup.setAlpha(1f);
            volumePopup.setTranslationX(0f);
        }
        handler.postDelayed(hideVolumePopupRunnable,1000L);
    }


    private void readMoodTags(Song song) {
        if (song == null) return;
        MoodTagData data = readMoodTags(song.path);
        song.key = data.key;
        song.bpm = data.bpm;
        song.genre = data.genre;
        song.moodTagsScanned = true;
        song.moodTagReaderVersion = MOOD_TAG_READER_VERSION;
    }

    private MoodTagData readMoodTags(String path) {
        MoodTagData result = new MoodTagData();
        if (path == null || path.length() == 0) return result;
        File file = new File(path);
        if (!file.isFile()) return result;
        String name = path.toLowerCase(Locale.US);
        try {
            // ID3 TKEY/TBPM are used by MP3 and some WAV/AIFF files.
            readId3MoodTags(file, result);
            if (name.endsWith(".flac")) readFlacMoodTags(file, result);
            else if (name.endsWith(".ogg") || name.endsWith(".oga") || name.endsWith(".opus")) {
                readOggMoodTags(file, result);
            }
            if (result.genre == null) result.genre = readMediaGenre(file);
        } catch (Exception error) {
            Log.d(TAG, "Could not read mood tags from " + path, error);
        }
        return result;
    }

    private String readMediaGenre(File file) {
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        try {
            retriever.setDataSource(file.getAbsolutePath());
            return normalizeGenre(retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_GENRE));
        } catch (Exception error) {
            Log.d(TAG, "Embedded genre metadata unavailable for " + file, error);
            return null;
        } finally {
            try { retriever.release(); } catch (Exception ignored) { }
        }
    }

    private String normalizeGenre(String rawGenre) {
        if (rawGenre == null) return null;
        String value = rawGenre.replace("\u0000", " ").trim().replaceAll("\\s+", " ");
        if (value.length() == 0) return null;
        if (value.length() > 96) value = value.substring(0, 96).trim();
        if (value.matches("\\(?\\d{1,3}\\)?")) {
            value = "genre-" + value.replace("(", "").replace(")", "");
        }
        return value.toLowerCase(Locale.US);
    }

    private void readId3MoodTags(File file, MoodTagData result) {
        RandomAccessFile input = null;
        try {
            input = new RandomAccessFile(file, "r");
            if (input.length() < 10) return;
            byte[] header = new byte[10];
            input.readFully(header);
            if (header[0] != 'I' || header[1] != 'D' || header[2] != '3') return;
            int version = header[3] & 255;
            if (version < 2 || version > 4) return;
            int flags = header[5] & 255;
            int tagSize = syncSafeInt(header, 6);
            if (tagSize <= 0) return;
            long tagEnd = Math.min(input.length(), 10L + tagSize);
            input.seek(10L);

            // Skip an extended header if present.
            if ((flags & 0x40) != 0 && version >= 3 && input.getFilePointer() + 4 <= tagEnd) {
                byte[] extSizeBytes = new byte[4];
                input.readFully(extSizeBytes);
                int extSize = version == 4 ? syncSafeInt(extSizeBytes, 0)
                        : bigEndianInt(extSizeBytes, 0);
                long target = version == 4 ? 10L + extSize : 14L + extSize;
                if (target > input.getFilePointer() && target <= tagEnd) input.seek(target);
            }

            int headerLength = version == 2 ? 6 : 10;
            while (input.getFilePointer() + headerLength <= tagEnd) {
                byte[] frameHeader = new byte[headerLength];
                input.readFully(frameHeader);
                int idLength = version == 2 ? 3 : 4;
                boolean empty = true;
                for (int i = 0; i < idLength; i++) if (frameHeader[i] != 0) empty = false;
                if (empty) break;
                String frameId = new String(frameHeader, 0, idLength, "ISO-8859-1");
                int frameSize;
                if (version == 2) {
                    frameSize = ((frameHeader[3] & 255) << 16)
                            | ((frameHeader[4] & 255) << 8) | (frameHeader[5] & 255);
                } else if (version == 4) {
                    frameSize = syncSafeInt(frameHeader, 4);
                } else {
                    frameSize = bigEndianInt(frameHeader, 4);
                }
                if (frameSize <= 0) break;
                long nextFrame = input.getFilePointer() + frameSize;
                if (nextFrame > tagEnd || nextFrame > input.length()) break;

                boolean keyFrame = "TKEY".equals(frameId) || "TKE".equals(frameId);
                boolean bpmFrame = "TBPM".equals(frameId) || "TBP".equals(frameId);
                boolean genreFrame = "TCON".equals(frameId) || "TCO".equals(frameId);
                if ((keyFrame || bpmFrame || genreFrame) && frameSize <= 4096) {
                    byte[] body = new byte[frameSize];
                    input.readFully(body);
                    String value = decodeId3Text(body);
                    if (keyFrame && result.key == null) result.key = value;
                    if (bpmFrame && result.bpm <= 0) result.bpm = parseBpm(value);
                    if (genreFrame && result.genre == null) result.genre = normalizeGenre(value);
                }
                input.seek(nextFrame);
                if (result.key != null && result.bpm > 0 && result.genre != null) break;
            }
        } catch (Exception error) {
            Log.d(TAG, "ID3 mood tag read skipped for " + file, error);
        } finally {
            if (input != null) try { input.close(); } catch (Exception ignored) { }
        }
    }

    private int syncSafeInt(byte[] data, int offset) {
        if (data == null || offset < 0 || offset + 4 > data.length) return 0;
        return ((data[offset] & 127) << 21) | ((data[offset + 1] & 127) << 14)
                | ((data[offset + 2] & 127) << 7) | (data[offset + 3] & 127);
    }

    private int bigEndianInt(byte[] data, int offset) {
        if (data == null || offset < 0 || offset + 4 > data.length) return 0;
        return ((data[offset] & 255) << 24) | ((data[offset + 1] & 255) << 16)
                | ((data[offset + 2] & 255) << 8) | (data[offset + 3] & 255);
    }

    private String decodeId3Text(byte[] body) {
        if (body == null || body.length < 2) return null;
        int encoding = body[0] & 255;
        String charset;
        if (encoding == 1) charset = "UTF-16";
        else if (encoding == 2) charset = "UTF-16BE";
        else if (encoding == 3) charset = "UTF-8";
        else charset = "ISO-8859-1";
        try {
            String value = new String(body, 1, body.length - 1, charset)
                    .replace("\u0000", "").trim();
            return value.length() == 0 ? null : value;
        } catch (Exception ignored) {
            return null;
        }
    }

    private void readFlacMoodTags(File file, MoodTagData result) {
        RandomAccessFile input = null;
        try {
            input = new RandomAccessFile(file, "r");
            if (input.length() < 8) return;
            byte[] signature = new byte[4];
            input.readFully(signature);
            if (signature[0] != 'f' || signature[1] != 'L'
                    || signature[2] != 'a' || signature[3] != 'C') return;
            boolean lastBlock = false;
            while (!lastBlock && input.getFilePointer() + 4 <= input.length()) {
                int blockHeader = input.readUnsignedByte();
                lastBlock = (blockHeader & 128) != 0;
                int blockType = blockHeader & 127;
                int blockSize = (input.readUnsignedByte() << 16)
                        | (input.readUnsignedByte() << 8) | input.readUnsignedByte();
                long next = input.getFilePointer() + blockSize;
                if (next > input.length()) break;
                if (blockType == 4 && blockSize > 0 && blockSize <= 4 * 1024 * 1024) {
                    byte[] comments = new byte[blockSize];
                    input.readFully(comments);
                    parseVorbisComments(comments, 0, result);
                    if (result.key != null && result.bpm > 0) return;
                } else {
                    input.seek(next);
                }
            }
        } catch (Exception error) {
            Log.d(TAG, "FLAC mood tag read skipped for " + file, error);
        } finally {
            if (input != null) try { input.close(); } catch (Exception ignored) { }
        }
    }

    private void readOggMoodTags(File file, MoodTagData result) {
        RandomAccessFile input = null;
        ByteArrayOutputStream packet = new ByteArrayOutputStream();
        try {
            input = new RandomAccessFile(file, "r");
            long readLimit = Math.min(input.length(), 8L * 1024L * 1024L);
            while (input.getFilePointer() + 27 <= readLimit) {
                byte[] pageHeader = new byte[27];
                input.readFully(pageHeader);
                if (pageHeader[0] != 'O' || pageHeader[1] != 'g'
                        || pageHeader[2] != 'g' || pageHeader[3] != 'S') break;
                int segmentCount = pageHeader[26] & 255;
                if (input.getFilePointer() + segmentCount > readLimit) break;
                byte[] lacing = new byte[segmentCount];
                input.readFully(lacing);
                for (int i = 0; i < lacing.length; i++) {
                    int length = lacing[i] & 255;
                    if (input.getFilePointer() + length > readLimit) return;
                    byte[] part = new byte[length];
                    input.readFully(part);
                    packet.write(part, 0, part.length);
                    if (length < 255) {
                        byte[] completed = packet.toByteArray();
                        int offset = -1;
                        if (startsWith(completed, new byte[]{3, 'v', 'o', 'r', 'b', 'i', 's'})) offset = 7;
                        else if (startsWith(completed, new byte[]{'O', 'p', 'u', 's', 'T', 'a', 'g', 's'})) offset = 8;
                        if (offset >= 0) {
                            parseVorbisComments(completed, offset, result);
                            if (result.key != null || result.bpm > 0) return;
                        }
                        packet.reset();
                    }
                }
            }
        } catch (Exception error) {
            Log.d(TAG, "Ogg/Opus mood tag read skipped for " + file, error);
        } finally {
            if (input != null) try { input.close(); } catch (Exception ignored) { }
        }
    }

    private boolean startsWith(byte[] data, byte[] prefix) {
        if (data == null || prefix == null || data.length < prefix.length) return false;
        for (int i = 0; i < prefix.length; i++) if (data[i] != prefix[i]) return false;
        return true;
    }

    private void parseVorbisComments(byte[] data, int offset, MoodTagData result) throws Exception {
        if (data == null || result == null || offset < 0 || offset + 8 > data.length) return;
        int position = offset;
        long vendorLength = littleEndianInt(data, position);
        position += 4;
        if (vendorLength < 0 || vendorLength > data.length - position) return;
        position += (int) vendorLength;
        if (position + 4 > data.length) return;
        long commentCount = littleEndianInt(data, position);
        position += 4;
        if (commentCount < 0 || commentCount > 10000) return;
        for (int i = 0; i < (int) commentCount && position + 4 <= data.length; i++) {
            long length = littleEndianInt(data, position);
            position += 4;
            if (length < 0 || length > data.length - position) return;
            String comment = new String(data, position, (int) length, "UTF-8");
            position += (int) length;
            int equals = comment.indexOf('=');
            if (equals <= 0 || equals >= comment.length() - 1) continue;
            applyMoodComment(comment.substring(0, equals), comment.substring(equals + 1), result);
        }
    }

    private long littleEndianInt(byte[] data, int offset) {
        if (data == null || offset < 0 || offset + 4 > data.length) return -1;
        return (data[offset] & 255L) | ((data[offset + 1] & 255L) << 8)
                | ((data[offset + 2] & 255L) << 16) | ((data[offset + 3] & 255L) << 24);
    }

    private void applyMoodComment(String rawName, String rawValue, MoodTagData result) {
        if (rawName == null || rawValue == null) return;
        String name = rawName.trim().toUpperCase(Locale.US);
        String value = rawValue.trim();
        if (value.length() == 0) return;
        if ("BPM".equals(name) || "TBPM".equals(name) || "TEMPO".equals(name)) {
            int bpm = parseBpm(value);
            if (bpm > 0) result.bpm = bpm;
        } else if ("TKEY".equals(name) || "KEY".equals(name)
                || "INITIALKEY".equals(name) || "INITIAL_KEY".equals(name)) {
            result.key = value;
        } else if ("GENRE".equals(name) || "STYLE".equals(name) || "TCON".equals(name)) {
            if (result.genre == null) result.genre = normalizeGenre(value);
        }
    }

    private int parseBpm(String rawValue) {
        if (rawValue == null) return 0;
        String value = rawValue.trim().replace(',', '.');
        value = value.replaceAll("(?i)\\s*(bpm|beats per minute)\\s*", "").trim();
        int separator = value.indexOf(';');
        if (separator >= 0) value = value.substring(0, separator).trim();
        try {
            double parsed = Double.parseDouble(value);
            if (parsed >= 30.0 && parsed <= 300.0) return (int) Math.round(parsed);
        } catch (NumberFormatException ignored) { }
        return 0;
    }

    private void updateMiniPlayerText() {
        if (miniTitle != null) {
            miniTitle.setText(currentSong == null ? "בחר שיר להתחלה" : displaySongTitle(currentSong.title));
        }
        if (miniSubtitle != null) {
            miniSubtitle.setText(currentSong == null ? "הספרייה האישית שלך" : currentSong.artist);
        }
        updateMiniPlayerProgress();
        updateMiniPlayerProgress();
        if (miniArtwork != null) {
            if (currentSong == null) {
                miniArtwork.setImageResource(R.drawable.albumart_mp_unknown_new);
                miniArtwork.setTag(null);
                miniArtworkTintSource = null;
                if (miniPlayer != null) miniPlayer.setBackgroundDrawable(createMiniPlayerBackground(false));
            } else {
                Object tag = miniArtwork.getTag();
                if (!(tag instanceof Long) || ((Long) tag).longValue() != currentSong.id) {
                    miniArtwork.setImageResource(R.drawable.albumart_mp_unknown_new);
                    miniArtworkTintSource = null;
                    if (miniPlayer != null) miniPlayer.setBackgroundDrawable(createMiniPlayerBackground(false));
                    loadThumbnailAsync(currentSong, miniArtwork);
                }
            }
        }
    }

    private boolean setSongDataSource(MediaPlayer target, Song song) throws Exception {
        return setSongDataSource(target, song, true);
    }

    /**
     * URI-first matches the playback route used by Android's MediaStore player
     * and is more compatible with removable storage on older vendor builds.
     * The local path is retained as a fallback in either direction.
     *
     * @return true when the MediaStore content URI was selected.
     */
    private boolean setSongDataSource(MediaPlayer target, Song song, boolean preferUri) throws Exception {
        if (target == null || song == null) throw new IOException("Missing audio player or song");
        Exception firstError = null;
        File audioFile = song.path == null ? null : new File(song.path);
        boolean hasLocalFile = audioFile != null && audioFile.isFile();

        if (preferUri && song.uri != null) {
            try {
                target.setDataSource(this, song.uri);
                return true;
            } catch (Exception error) {
                firstError = error;
                Log.w(TAG, "MediaStore URI source failed; trying local file for " + song.id, error);
                try { target.reset(); } catch (Exception ignored) { }
            }
        }

        if (hasLocalFile) {
            try {
                target.setDataSource(audioFile.getAbsolutePath());
                return false;
            } catch (Exception error) {
                if (firstError == null) firstError = error;
                Log.w(TAG, "Local path source failed; trying file descriptor for " + song.id, error);
                try { target.reset(); } catch (Exception ignored) { }
            }

            FileInputStream stream = null;
            try {
                stream = new FileInputStream(audioFile);
                target.setDataSource(stream.getFD());
                return false;
            } catch (Exception error) {
                if (firstError == null) firstError = error;
                Log.w(TAG, "File descriptor source failed for " + song.id, error);
                try { target.reset(); } catch (Exception ignored) { }
            } finally {
                if (stream != null) {
                    try { stream.close(); } catch (IOException ignored) { }
                }
            }
        }

        if (!preferUri && song.uri != null) {
            try {
                target.setDataSource(this, song.uri);
                return true;
            } catch (Exception error) {
                if (firstError == null) firstError = error;
                Log.w(TAG, "Fallback MediaStore URI source failed for " + song.id, error);
                try { target.reset(); } catch (Exception ignored) { }
            }
        }

        if (firstError != null) throw firstError;
        throw new IOException("Song has no usable local path or MediaStore URI");
    }

    private MediaPlayer createMediaPlayerSafely(String operation) {
        try {
            return new MediaPlayer();
        } catch (OutOfMemoryError memoryError) {
            Log.e(TAG, "Not enough memory to create MediaPlayer for " + operation, memoryError);
            artworkCache.evictAll();
        } catch (RuntimeException error) {
            Log.e(TAG, "Could not create MediaPlayer for " + operation, error);
        }
        return null;
    }

    private void startTrack(ArrayList<Song> songs, int index) {
        startTrack(songs, index, false);
    }

    private void startTrack(ArrayList<Song> songs, int index, boolean enableCrossfade) {
        if (songs == null || songs.size() == 0 || index < 0 || index >= songs.size()) return;
        forcedNextSongId = -1L;
        crossfadeEnabledForQueue = enableCrossfade;
        queue.clear();
        if (shuffle && songs.size() > 1) {
            ArrayList<Song> upcoming = new ArrayList<Song>(songs);
            Song firstSong = upcoming.remove(index);
            Collections.shuffle(upcoming, random);
            queue.add(firstSong);
            queue.addAll(upcoming);
            queueIndex = 0;
        } else {
            queue.addAll(songs);
            queueIndex = index;
        }
        failedTrackIds.clear();
        persistQueueState();
        startCurrentTrack();
    }

    private void startCurrentTrack() {
        if (queueIndex < 0 || queueIndex >= queue.size()) return;
        releasePlayer();
        currentSong = queue.get(queueIndex);
        persistQueueState();
        markSongRecentlyPlayed(currentSong);
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putLong(LAST_SONG_ID_KEY, currentSong.id).apply();
        lastResumeSaveRealtime = 0L;
        updateRemoteMetadata(null);
        final MediaPlayer newPlayer = createMediaPlayerSafely("track " + currentSong.id);
        if (newPlayer == null) {
            skipFailedTrack("MediaPlayer creation", null);
            return;
        }
        try {
            newPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
            newPlayer.setOnPreparedListener(this);
            newPlayer.setOnCompletionListener(this);
            newPlayer.setOnErrorListener(this);
            activeTrackUsesUri = setSongDataSource(newPlayer, currentSong, true);
            playbackFallbackAttempted = false;
            player = newPlayer;
        } catch (Exception error) {
            Log.e(TAG, "Could not set audio source for track " + currentSong.id, error);
            try { newPlayer.release(); } catch (Exception ignored) { }
            player = null;
            skipFailedTrack("setDataSource", error);
            return;
        }

        boolean reusePlayerScreen = showingNowPlaying && activeTab == TAB_NOW_PLAYING
                && nowPlayingRoot != null && nowArt != null;
        showingNowPlaying = true;
        try {
            if (reusePlayerScreen) updateNowPlayingForCurrentTrack();
            else renderNowPlaying();
        } catch (RuntimeException error) {
            Log.e(TAG, "Could not render now-playing screen", error);
            // Audio remains independent from the artwork and player UI.
            try { renderSafeNowPlaying(); }
            catch (RuntimeException fallbackError) {
                Log.e(TAG, "Fallback player screen failed", fallbackError);
                showingNowPlaying = false;
                activeTab = lastContentTab;
                renderBrowser();
            }
        }

        try {
            newPlayer.prepareAsync();
        } catch (RuntimeException error) {
            Log.e(TAG, "prepareAsync failed for track " + currentSong.id, error);
            if (!retryPlaybackWithAlternateSource("prepareAsync", error)) {
                skipFailedTrack("prepareAsync", error);
            }
        }
        updatePlayerButtons();
    }

    private void resetListenTracker() {
        persistCurrentTrackListenDuration();
        currentTrackListenMs = 0L;
        currentTrackUnpersistedMs = 0L;
        lastListenSampleRealtime = isPlaying() ? SystemClock.elapsedRealtime() : 0L;
        currentTrackCounted = false;
    }

    private void updateListenTracker() {
        if (currentSong == null || !isPlaying()) {
            lastListenSampleRealtime = 0L;
            return;
        }
        long now = SystemClock.elapsedRealtime();
        if (lastListenSampleRealtime > 0L) {
            long delta = now - lastListenSampleRealtime;
            if (delta > 0L) {
                long safeDelta = Math.min(1500L,delta);
                currentTrackListenMs += safeDelta;
                currentTrackUnpersistedMs += safeDelta;
            }
        }
        lastListenSampleRealtime = now;
        if (currentTrackUnpersistedMs >= STATS_PERSIST_INTERVAL_MS) {
            persistCurrentTrackListenDuration();
        }
        if (!currentTrackCounted && currentTrackListenMs >= MIN_COUNTED_PLAY_MS) {
            currentTrackCounted = true;
            recordPlay(currentSong);
        }
    }

    private boolean isMediaPlayerPlaying(MediaPlayer candidate) {
        if (candidate == null) return false;
        if (candidate == player && !playerPrepared) return false;
        if (candidate == nextPlayer && !nextPlayerPrepared) return false;
        try { return candidate.isPlaying(); }
        catch (IllegalStateException ignored) { return false; }
    }

    private int findNextQueueIndex(boolean manual) {
        if (queue.size() == 0) return -1;
        ArrayList<Integer> candidates = new ArrayList<Integer>();
        int forcedIndex = -1;
        if (forcedNextSongId >= 0L) {
            for (int i = Math.max(0, queueIndex + 1); i < queue.size(); i++) {
                if (queue.get(i).id == forcedNextSongId) { forcedIndex = i; break; }
            }
        }

        // Shuffle is applied to the queue once, not re-rolled on every skip.
        // This prevents tracks from repeating before the rest of the queue is played.
        for (int i = Math.max(0, queueIndex + 1); i < queue.size(); i++) candidates.add(i);
        if (repeatMode == 1 || manual) {
            for (int i = 0; i < Math.max(0, queueIndex); i++) candidates.add(i);
        }
        if (forcedIndex >= 0) {
            candidates.remove((Integer) forcedIndex);
            candidates.add(0, forcedIndex);
        }
        for (Integer candidate : candidates) {
            if (candidate != null && candidate >= 0 && candidate < queue.size()
                    && !failedTrackIds.contains(queue.get(candidate).id)) return candidate;
        }
        return -1;
    }

    private void prepareNextPlayer() {
        if (!crossfadeEnabledForQueue || repeatMode == 2 || queue.size() < 2
                || player == null || !playerPrepared || nextPlayer != null) return;
        int index = findNextQueueIndex(false);
        if (index < 0 || index == queueIndex) return;
        final Song song = queue.get(index);
        if (song == null || song.id == (currentSong == null ? -1L : currentSong.id)) return;

        final MediaPlayer preload = createMediaPlayerSafely("preloading track " + song.id);
        if (preload == null) return;
        nextPlayer = preload;
        nextSong = song;
        nextQueueIndex = index;
        nextPlayerPrepared = false;
        try {
            preload.setAudioStreamType(AudioManager.STREAM_MUSIC);
            preload.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                @Override public void onPrepared(MediaPlayer mp) {
                    if (mp != nextPlayer) return;
                    nextPlayerPrepared = true;
                    try { mp.setVolume(0f, 0f); }
                    catch (IllegalStateException error) {
                        Log.w(TAG, "Could not prepare crossfade volume", error);
                        cancelPreloadedPlayer();
                    }
                }
            });
            preload.setOnCompletionListener(this);
            preload.setOnErrorListener(this);
            nextTrackUsesUri = setSongDataSource(preload, song);
            preload.prepareAsync();
        } catch (Exception error) {
            Log.w(TAG, "Could not preload next track for crossfade", error);
            cancelPreloadedPlayer();
        }
    }

    private void cancelPreloadedPlayer() {
        handler.removeCallbacks(crossfadeRunnable);
        crossfadeActive = false;
        crossfadeElapsedMs = 0L;
        crossfadeLastTickRealtime = 0L;
        if (player != null) {
            try { player.setVolume(1f, 1f); } catch (IllegalStateException ignored) { }
        }
        MediaPlayer old = nextPlayer;
        nextPlayer = null;
        nextSong = null;
        nextQueueIndex = -1;
        nextPlayerPrepared = false;
        nextTrackUsesUri = true;
        if (old != null) {
            try {
                old.setOnPreparedListener(null);
                old.setOnCompletionListener(null);
                old.setOnErrorListener(null);
            } catch (Exception ignored) { }
            try { old.release(); } catch (Exception ignored) { }
        }
    }

    private void beginCrossfadeIfNeeded(int position, int duration) {
        if (!crossfadeEnabledForQueue || !nextPlayerPrepared || crossfadeActive
                || player == null || nextPlayer == null || !isMediaPlayerPlaying(player)) return;
        int nextDuration = 0;
        try { nextDuration = nextPlayer.getDuration(); } catch (IllegalStateException ignored) { }
        if (nextDuration <= 0 && nextSong != null) nextDuration = (int)Math.min(Integer.MAX_VALUE, nextSong.duration);
        if (duration <= 0 || nextDuration <= 0) return;
        long fade = Math.min(CROSSFADE_MAX_MS, Math.min(duration / 2L, nextDuration / 2L));
        if (fade < 750L || duration - position > fade) return;
        try {
            crossfadeDurationMs = fade;
            crossfadeElapsedMs = 0L;
            crossfadeLastTickRealtime = SystemClock.elapsedRealtime();
            nextPlayer.setVolume(0f, 0f);
            nextPlayer.start();
            crossfadeActive = true;
            handler.removeCallbacks(crossfadeRunnable);
            handler.post(crossfadeRunnable);
        } catch (IllegalStateException error) {
            Log.w(TAG, "Could not start crossfade", error);
            cancelPreloadedPlayer();
        }
    }

    private void finishCrossfade() {
        if (!crossfadeActive || nextPlayer == null || !nextPlayerPrepared) return;
        promotePreloadedPlayer(true);
    }

    private void promotePreloadedPlayer(boolean alreadyStarted) {
        if (nextPlayer == null || !nextPlayerPrepared || nextSong == null || nextQueueIndex < 0) return;
        playbackGeneration++;
        handler.removeCallbacks(crossfadeRunnable);
        MediaPlayer old = player;
        MediaPlayer promoted = nextPlayer;
        Song promotedSong = nextSong;
        int promotedIndex = nextQueueIndex;
        nextPlayer = null;
        nextSong = null;
        nextQueueIndex = -1;
        nextPlayerPrepared = false;
        crossfadeActive = false;
        crossfadeElapsedMs = 0L;
        crossfadeLastTickRealtime = 0L;

        player = promoted;
        currentSong = promotedSong;
        activeTrackUsesUri = nextTrackUsesUri;
        playbackFallbackAttempted = false;
        queueIndex = promotedIndex;
        persistQueueState();
        updateRemoteMetadata(null);
        if (forcedNextSongId == promotedSong.id) forcedNextSongId = -1L;
        playerPrepared = true;
        try {
            promoted.setVolume(1f, 1f);
            if (!alreadyStarted) promoted.start();
        } catch (IllegalStateException error) {
            Log.e(TAG, "Could not start preloaded track", error);
            try { promoted.release(); } catch (Exception ignored) { }
            player = null;
            playerPrepared = false;
            if (old != null) {
                try { old.setOnCompletionListener(null); old.setOnErrorListener(null); } catch (Exception ignored) { }
                try { old.release(); } catch (Exception ignored) { }
            }
            skipFailedTrack("preloaded start", error);
            return;
        }
        if (old != null) {
            try {
                old.setOnPreparedListener(null);
                old.setOnCompletionListener(null);
                old.setOnErrorListener(null);
            } catch (Exception ignored) { }
            try { old.release(); } catch (Exception ignored) { }
        }
        resetListenTracker();
        if (activeTab == TAB_NOW_PLAYING && showingNowPlaying && nowPlayingRoot != null && nowArt != null) {
            updateNowPlayingForCurrentTrack();
        } else if (showingNowPlaying) {
            renderNowPlaying();
        } else {
            updateMiniPlayerText();
            updatePlayerButtons();
        }
        prepareNextPlayer();
    }

    private void cancelCrossfadeForSeek() {
        if (!crossfadeActive) return;
        cancelPreloadedPlayer();
        prepareNextPlayer();
    }

    /** Minimal controls-only fallback: playback must not depend on artwork rendering. */
    private void renderSafeNowPlaying() {
        activeTab = TAB_NOW_PLAYING;
        showingNowPlaying = true;
        LinearLayout safeRoot = new LinearLayout(this);
        safeRoot.setOrientation(LinearLayout.VERTICAL);
        safeRoot.setGravity(Gravity.CENTER);
        safeRoot.setPadding(dp(16), dp(16), dp(16), dp(16));
        safeRoot.setBackgroundColor(COLOR_BG);

        TextView title = text(currentSong == null ? "אין שיר נבחר" : currentSong.title, 20, COLOR_TEXT, true);
        title.setGravity(Gravity.CENTER);
        safeRoot.addView(title, new LinearLayout.LayoutParams(-1, dp(48)));
        TextView artist = text(currentSong == null ? "" : currentSong.artist, 15, COLOR_SUB, false);
        artist.setGravity(Gravity.CENTER);
        safeRoot.addView(artist, new LinearLayout.LayoutParams(-1, dp(36)));

        LinearLayout controls = new LinearLayout(this);
        controls.setGravity(Gravity.CENTER);
        TransportButton previous = new TransportButton(this, TransportButton.TYPE_PREVIOUS);
        previous.setContentDescription("השיר הקודם; לחיצה ארוכה: הרצה אחורה");
        previous.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        installHoldSeek(previous, -1, new Runnable() {
            @Override public void run() { playPrevious(); }
        });
        controls.addView(previous, new LinearLayout.LayoutParams(dp(44), dp(44)));

        TransportButton play = new TransportButton(this, TransportButton.TYPE_PLAY);
        play.setPlaying(isPlaying());
        play.setContentDescription("הפעל או השהה");
        play.setBackgroundDrawable(modernPlayBackground());
        play.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { togglePlayback(); }
        });
        LinearLayout.LayoutParams playParams = new LinearLayout.LayoutParams(dp(42), dp(42));
        playParams.leftMargin = dp(30);
        playParams.rightMargin = dp(30);
        controls.addView(play, playParams);

        TransportButton next = new TransportButton(this, TransportButton.TYPE_NEXT);
        next.setContentDescription("השיר הבא; לחיצה ארוכה: הרצה קדימה");
        next.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        installHoldSeek(next, 1, new Runnable() {
            @Override public void run() { playNext(true); }
        });
        controls.addView(next, new LinearLayout.LayoutParams(dp(44), dp(44)));

        safeRoot.addView(controls, new LinearLayout.LayoutParams(-1, dp(66)));
        setMainContentView(safeRoot);
        nowPlayButton = play;
        miniPlay = null;
        nowArt = null;
        seekBar = null;
        elapsedText = null;
        durationText = null;
        updatePlayerButtons();
    }

    /**
     * A few Android 4.4 MediaStore providers accept a data source but fail during
     * asynchronous prepare. Retry once through the other source representation.
     */
    private boolean retryPlaybackWithAlternateSource(String reason, Throwable cause) {
        if (playbackFallbackAttempted || currentSong == null || currentSong.uri == null
                || currentSong.path == null || !new File(currentSong.path).isFile()) return false;
        playbackFallbackAttempted = true;
        final boolean preferUri = !activeTrackUsesUri;
        Log.w(TAG, "Retrying track " + currentSong.id + " with alternate source after " + reason, cause);
        cancelPreloadedPlayer();
        MediaPlayer failed = player;
        player = null;
        playerPrepared = false;
        if (failed != null) {
            try {
                failed.setOnPreparedListener(null);
                failed.setOnCompletionListener(null);
                failed.setOnErrorListener(null);
            } catch (Exception ignored) { }
            try { failed.release(); } catch (Exception ignored) { }
        }

        final MediaPlayer retry = createMediaPlayerSafely("fallback for track " + currentSong.id);
        if (retry == null) return false;
        try {
            retry.setAudioStreamType(AudioManager.STREAM_MUSIC);
            retry.setOnPreparedListener(this);
            retry.setOnCompletionListener(this);
            retry.setOnErrorListener(this);
            activeTrackUsesUri = setSongDataSource(retry, currentSong, preferUri);
            player = retry;
            retry.prepareAsync();
            updatePlayerButtons();
            return true;
        } catch (Exception error) {
            Log.e(TAG, "Alternate source retry failed for track " + currentSong.id, error);
            if (player == retry) player = null;
            try { retry.release(); } catch (Exception ignored) { }
            return false;
        }
    }

    @Override public void onPrepared(MediaPlayer mp) {
        if (mp == null || mp != player) return;
        playerPrepared = true;
        resetListenTracker();
        final int resumePosition = getSavedResumePosition(currentSong, safeDuration());
        if (resumePosition > 0) { try { mp.seekTo(resumePosition); } catch (Exception ignored) { } }
        // Some Android 4.4 vendor builds report focus failures spuriously;
        // attempt the normal request without blocking the actual MediaPlayer start.
        requestPlaybackAudioFocus();
        try {
            mp.setVolume(1f, 1f);
            mp.start();
            prepareNextPlayer();
        } catch (RuntimeException error) {
            Log.e(TAG, "MediaPlayer start failed", error);
            skipFailedTrack("start", error);
            return;
        }
        if (elapsedText != null) elapsedText.setText(formatTime(resumePosition));
        int duration = safeDuration();
        if (durationText != null) durationText.setText(formatTime(duration));
        if (seekBar != null) updateSeekBarTimeline(resumePosition, duration);
        updatePlayerButtons();
    }

    @Override public void onCompletion(MediaPlayer mp) {
        if (mp == nextPlayer) {
            if (crossfadeActive) {
                finishCrossfade();
                if (mp == player) playNext(false);
            }
            return;
        }
        if (mp != player) return;
        clearSavedResumePosition(currentSong);
        if (crossfadeActive && nextPlayerPrepared) {
            finishCrossfade();
            return;
        }
        if (repeatMode == 2 && player != null) {
            try { player.seekTo(0); player.start(); return; } catch (Exception ignored) { }
        }
        playNext(false);
    }

    @Override public boolean onError(MediaPlayer mp, int what, int extra) {
        Log.e(TAG, "MediaPlayer error: what=" + what + ", extra=" + extra);
        if (mp == nextPlayer) {
            cancelPreloadedPlayer();
            return true;
        }
        if (mp == player) {
            if (retryPlaybackWithAlternateSource("MediaPlayer error " + what + "/" + extra, null)) return true;
            skipFailedTrack("MediaPlayer error " + what + "/" + extra, null);
            updatePlayerButtons();
        }
        return true;
    }

    private void playNext(boolean manual) {
        if (queue.size() == 0) {
            int index = -1; if (currentSong != null) for (int i = 0; i < allSongs.size(); i++) if (allSongs.get(i).id == currentSong.id) { index = i; break; }
            int next = index + 1; if (next >= allSongs.size()) next = repeatMode == 1 ? 0 : -1; if (next >= 0) startTrack(allSongs, next); return;
        }
        if (nextPlayer != null && nextPlayerPrepared && nextQueueIndex >= 0) {
            boolean alreadyStarted = crossfadeActive;
            promotePreloadedPlayer(alreadyStarted);
            return;
        }
        cancelPreloadedPlayer();
        int next = findNextQueueIndex(manual);
        if (next < 0) {
            releasePlayer();
            abandonPlaybackAudioFocus();
            updatePlayerButtons();
            return;
        }
        forcedNextSongId = -1L;
        queueIndex = next;
        startCurrentTrack();
    }

    private void playPrevious() {
        if (queue.size() == 0) {
            int index = -1; if (currentSong != null) for (int i = 0; i < allSongs.size(); i++) if (allSongs.get(i).id == currentSong.id) { index = i; break; }
            int previous = index - 1; if (previous < 0) previous = allSongs.size() - 1; if (previous >= 0 && previous < allSongs.size()) startTrack(allSongs, previous); return;
        }
        if (player != null && safePosition() > 3000) {
            cancelCrossfadeForSeek();
            try { player.seekTo(0); clearSavedResumePosition(currentSong); return; } catch (Exception ignored) { }
        }
        queueIndex = queueIndex <= 0 ? queue.size() - 1 : queueIndex - 1;
        startCurrentTrack();
    }


    private int findNextUnfailedQueueIndex() {
        if (queue.size() == 0) return -1;
        ArrayList<Integer> candidates = new ArrayList<Integer>();
        int forcedIndex = -1;
        if (forcedNextSongId >= 0L) {
            for (int i = Math.max(0, queueIndex + 1); i < queue.size(); i++) {
                if (queue.get(i).id == forcedNextSongId) { forcedIndex = i; break; }
            }
        }
        for (int i = queueIndex + 1; i < queue.size(); i++) candidates.add(i);
        if (repeatMode == 1) {
            for (int i = 0; i < queueIndex; i++) candidates.add(i);
        }
        if (forcedIndex >= 0) {
            candidates.remove((Integer) forcedIndex);
            candidates.add(0, forcedIndex);
        }
        for (Integer candidate : candidates) {
            if (candidate != null && candidate >= 0 && candidate < queue.size()
                    && !failedTrackIds.contains(queue.get(candidate).id)) return candidate;
        }
        return -1;
    }

    private void skipFailedTrack(String reason, Throwable cause) {
        Song failed = currentSong;
        if (failed != null) failedTrackIds.add(failed.id);
        Log.e(TAG, "Skipping unplayable track "
                + (failed == null ? "(unknown)" : failed.id) + " after " + reason, cause);
        cancelPreloadedPlayer();
        releasePlayer();

        int nextIndex = findNextUnfailedQueueIndex();
        if (nextIndex < 0) {
            currentSong = null;
            queueIndex = -1;
            forcedNextSongId = -1L;
            abandonPlaybackAudioFocus();
            updateRemoteMetadata(null);
            updatePlayerButtons();
            if (showingNowPlaying) renderNowPlaying();
            Toast.makeText(this, "לא נמצאו שירים נוספים שניתן לנגן ברשימה (שגיאה: "
                    + reason + ")", Toast.LENGTH_LONG).show();
            return;
        }

        queueIndex = nextIndex;
        final int expectedGeneration = playbackGeneration;
        Toast.makeText(this, "לא ניתן לנגן את "
                + (failed == null ? "השיר" : failed.title) + " (" + reason
                + ") — מדלג לשיר הבא", Toast.LENGTH_LONG).show();
        final int expectedIndex = nextIndex;
        handler.postDelayed(new Runnable() {
            @Override public void run() {
                if (isFinishing() || player != null || queueIndex != expectedIndex
                        || playbackGeneration != expectedGeneration) return;
                startCurrentTrack();
            }
        }, 120L);
    }

    private void togglePlayback() {
        if (player == null) {
            if (queue.size() > 0 && queueIndex >= 0 && queueIndex < queue.size()) {
                startCurrentTrack();
            } else if (currentSong != null) {
                int restoreIndex = -1; for (int i = 0; i < allSongs.size(); i++) if (allSongs.get(i).id == currentSong.id) { restoreIndex = i; break; }
                if (restoreIndex >= 0) startTrack(allSongs, restoreIndex); else if (queueIndex >= 0) startCurrentTrack();
            } else if (allSongs.size() > 0) startTrack(allSongs, 0);
            return;
        }
        if (!playerPrepared) return;
        try {
            if (player.isPlaying()) {
                updateListenTracker();
                persistCurrentTrackListenDuration();
                player.pause();
                if (crossfadeActive && nextPlayer != null && isMediaPlayerPlaying(nextPlayer)) nextPlayer.pause();
            } else {
                requestPlaybackAudioFocus();
                player.start();
                if (crossfadeActive && nextPlayer != null && !isMediaPlayerPlaying(nextPlayer)) nextPlayer.start();
            }
        } catch (IllegalStateException ignored) { }
        updatePlayerButtons();
    }

    private boolean isPlaying() {
        if (player == null || !playerPrepared) return false;
        try { return player.isPlaying(); }
        catch (IllegalStateException error) { return false; }
    }

    private int safePosition() {
        if (player == null || !playerPrepared) return 0;
        try { return player.getCurrentPosition(); }
        catch (Exception error) { return 0; }
    }

    private int safeDuration() {
        // getDuration() is invalid in MediaPlayer's Initialized state and can
        // move the player into Error. Use the indexed duration until onPrepared.
        if (player != null && playerPrepared) {
            try { return Math.max(1, player.getDuration()); }
            catch (Exception ignored) { }
        }
        return currentSong == null ? 1 : (int)Math.max(1L, Math.min(Integer.MAX_VALUE, currentSong.duration));
    }

    private void updateSeekBarTimeline(int requestedPosition, int requestedDuration) {
        if (seekBar == null) return;
        int max = Math.max(1, requestedDuration);
        int position = Math.max(0, Math.min(max, requestedPosition));
        seekBar.setMax(max);
        seekBar.setProgress(position);
        Drawable progress = seekBar.getProgressDrawable();
        if (progress != null) {
            progress.setLevel((int)(position * 10000L / max));
            progress.invalidateSelf();
        }
        seekBar.invalidate();
    }

    private void releasePlayer() {
        if (player != null && playerPrepared) persistCurrentTrackPosition(player, safePosition(), safeDuration());
        persistCurrentTrackListenDuration();
        playbackGeneration++;
        cancelPreloadedPlayer();
        playerPrepared = false;
        currentTrackListenMs = 0L;
        currentTrackUnpersistedMs = 0L;
        lastListenSampleRealtime = 0L;
        currentTrackCounted = false;
        heldSeekPosition = 0;
        heldSeekDuration = 0;
        seekDirection = 0;
        handler.removeCallbacks(heldSeekRunnable);
        if (player != null) {
            MediaPlayer old = player;
            player = null;
            try {
                old.setOnPreparedListener(null);
                old.setOnCompletionListener(null);
                old.setOnErrorListener(null);
            } catch (Exception ignored) { }
            try { old.release(); } catch (Exception ignored) { }
        }
    }

    private void recordPlay(Song song) {
        if (song == null) return;
        android.content.SharedPreferences prefs = getSharedPreferences(PREFS,MODE_PRIVATE);
        int count = getCount(song.id)+1;
        String day = statisticsDayKey(Calendar.getInstance());
        long daySongPlays = prefs.getLong("listen_day_song_plays_"+day+"_"+song.id,0L);
        long dayTotalPlays = prefs.getLong("listen_day_total_plays_"+day,0L);
        android.content.SharedPreferences.Editor editor = prefs.edit();
        editor.putInt("plays_"+song.id,count);
        editor.putLong("listen_day_song_plays_"+day+"_"+song.id,daySongPlays+1L);
        editor.putLong("listen_day_total_plays_"+day,dayTotalPlays+1L);
        if(!prefs.contains("listen_first_day")) editor.putString("listen_first_day",day);
        editor.apply();
        browserEntriesCache.remove(TAB_MIXES);
        browserEntriesCache.remove(TAB_PLAYLISTS);
        if (activeTab == TAB_MIXES && detailLevel == 0) renderBrowser();
        if (activeTab == TAB_PLAYLISTS && detailLevel == 0) renderBrowser();
    }

    private int getCount(long id) {
        return getSharedPreferences(PREFS, MODE_PRIVATE).getInt("plays_" + id, 0);
    }
    private void persistCurrentTrackListenDuration() {
        if (currentSong == null || currentTrackUnpersistedMs <= 0L) return;
        long listened = currentTrackUnpersistedMs;
        currentTrackUnpersistedMs = 0L;
        android.content.SharedPreferences prefs = getSharedPreferences(PREFS,MODE_PRIVATE);
        String day = statisticsDayKey(Calendar.getInstance());
        long songTotal = prefs.getLong("listen_total_ms_"+currentSong.id,0L);
        long daySongTotal = prefs.getLong("listen_day_song_ms_"+day+"_"+currentSong.id,0L);
        long dayTotal = prefs.getLong("listen_day_total_ms_"+day,0L);
        android.content.SharedPreferences.Editor editor = prefs.edit();
        editor.putLong("listen_total_ms_"+currentSong.id,songTotal+listened);
        editor.putLong("listen_day_song_ms_"+day+"_"+currentSong.id,daySongTotal+listened);
        editor.putLong("listen_day_total_ms_"+day,dayTotal+listened);
        if(!prefs.contains("listen_first_day")) editor.putString("listen_first_day",day);
        editor.apply();
    }


    private Map<Long, Integer> getPlayCounts() {
        Map<Long, Integer> counts = new HashMap<Long, Integer>();
        for (Song s : allSongs) {
            int count = getCount(s.id);
            if (count > 0) counts.put(s.id, count);
        }
        return counts;
    }

    private static class ListeningStatsItem {
        String title;
        String subtitle;
        long durationMs;
        long plays;
        ListeningStatsItem(String title, String subtitle, long durationMs, long plays) {
            this.title = title; this.subtitle = subtitle;
            this.durationMs = durationMs; this.plays = plays;
        }
    }

    private static class ListeningStatsSummary {
        long totalMillis;
        long totalPlays;
        int uniqueSongs;
        String mostActiveDate = "אין נתונים";
        String mostActiveWeekday = "אין נתונים";
    }

    private String statisticsDayKey(Calendar calendar) {
        return String.format(Locale.US,"%04d%02d%02d",
                calendar.get(Calendar.YEAR),calendar.get(Calendar.MONTH)+1,calendar.get(Calendar.DAY_OF_MONTH));
    }

    private Calendar calendarFromStatisticsDay(String dayKey) {
        Calendar calendar = Calendar.getInstance();
        calendar.clear();
        if (dayKey == null || dayKey.length() != 8) return calendar;
        try {
            calendar.set(Integer.parseInt(dayKey.substring(0,4)),
                    Integer.parseInt(dayKey.substring(4,6))-1,
                    Integer.parseInt(dayKey.substring(6,8)),0,0,0);
        } catch (NumberFormatException ignored) { }
        return calendar;
    }

    private ArrayList<String> getStatisticsDateKeys(int period) {
        ArrayList<String> days = new ArrayList<String>();
        Calendar end = Calendar.getInstance();
        end.set(Calendar.HOUR_OF_DAY,0); end.set(Calendar.MINUTE,0);
        end.set(Calendar.SECOND,0); end.set(Calendar.MILLISECOND,0);
        Calendar start = (Calendar) end.clone();
        if (period == 0) start.add(Calendar.DAY_OF_YEAR,-6);
        else if (period == 1) start.add(Calendar.DAY_OF_YEAR,-29);
        else {
            String firstDay = getSharedPreferences(PREFS,MODE_PRIVATE).getString("listen_first_day","");
            if (firstDay != null && firstDay.length() == 8) {
                start = calendarFromStatisticsDay(firstDay);
                if (start.after(end)) start = (Calendar) end.clone();
            }
        }
        while (!start.after(end)) {
            days.add(statisticsDayKey(start));
            start.add(Calendar.DAY_OF_YEAR,1);
        }
        return days;
    }

    private long statisticsSongDuration(long songId,int period,ArrayList<String> dayKeys) {
        android.content.SharedPreferences prefs = getSharedPreferences(PREFS,MODE_PRIVATE);
        if (period == 2) return prefs.getLong("listen_total_ms_"+songId,0L);
        long total=0L;
        for (String day:dayKeys) total += prefs.getLong("listen_day_song_ms_"+day+"_"+songId,0L);
        return total;
    }

    private long statisticsSongPlays(long songId,int period,ArrayList<String> dayKeys) {
        if (period == 2) return getCount(songId);
        android.content.SharedPreferences prefs = getSharedPreferences(PREFS,MODE_PRIVATE);
        long total=0L;
        for (String day:dayKeys) total += prefs.getLong("listen_day_song_plays_"+day+"_"+songId,0L);
        return total;
    }

    private ArrayList<ListeningStatsItem> buildStatisticsItems(final int period,
            ArrayList<String> dayKeys,boolean groupArtists) {
        ArrayList<ListeningStatsItem> items = new ArrayList<ListeningStatsItem>();
        HashMap<String,ListeningStatsItem> artists = new HashMap<String,ListeningStatsItem>();
        for (Song song:allSongs) {
            long duration=statisticsSongDuration(song.id,period,dayKeys);
            long plays=statisticsSongPlays(song.id,period,dayKeys);
            if(duration<=0L && plays<=0L) continue;
            if(!groupArtists) {
                items.add(new ListeningStatsItem(displaySongTitle(song.title),
                        clean(song.artist,"אמן לא ידוע"),duration,plays));
            } else {
                // Artist grouping deliberately follows the regular Artist tag, never Album Artist.
                HashSet<String> credited = new HashSet<String>();
                String[] artistNames = splitArtists(song.artist);
                for (String artistName : artistNames) {
                    String artist = clean(artistName,"אמן לא ידוע");
                    String key=normalizeArtistRatingName(artist);
                    if(key.length()==0 || !credited.add(key)) continue;
                    ListeningStatsItem item=artists.get(key);
                    if(item==null){item=new ListeningStatsItem(artist,"לפי תגית Artist",0L,0L);artists.put(key,item);}
                    item.durationMs+=duration;
                    item.plays+=plays;
                }
            }
        }
        if(groupArtists) items.addAll(artists.values());
        Collections.sort(items,new Comparator<ListeningStatsItem>() {
            @Override public int compare(ListeningStatsItem a,ListeningStatsItem b) {
                if(a.plays!=b.plays) return a.plays>b.plays?-1:1;
                if(a.durationMs!=b.durationMs) return a.durationMs>b.durationMs?-1:1;
                return STRING_SORT.compare(a.title,b.title);
            }
        });
        return items;
    }

    private ListeningStatsSummary buildStatisticsSummary(int period) {
        ListeningStatsSummary summary=new ListeningStatsSummary();
        ArrayList<String> days=getStatisticsDateKeys(period);
        android.content.SharedPreferences prefs=getSharedPreferences(PREFS,MODE_PRIVATE);
        long maxDay=0L;
        long[] weekdayTotals=new long[8];
        for(String day:days) {
            long daily=prefs.getLong("listen_day_total_ms_"+day,0L);
            summary.totalMillis+=daily;
            if(daily>maxDay) {
                maxDay=daily;
                summary.mostActiveDate=day.substring(6,8)+"/"+day.substring(4,6)+"/"+day.substring(0,4);
            }
            int weekday=calendarFromStatisticsDay(day).get(Calendar.DAY_OF_WEEK);
            if(weekday>=1 && weekday<=7) weekdayTotals[weekday]+=daily;
            if(period!=2) summary.totalPlays+=prefs.getLong("listen_day_total_plays_"+day,0L);
        }
        if(period==2) {
            for(Song song:allSongs) summary.totalPlays+=getCount(song.id);
        }
        for(Song song:allSongs) {
            if(statisticsSongDuration(song.id,period,days)>0L
                    || statisticsSongPlays(song.id,period,days)>0L) summary.uniqueSongs++;
        }
        String[] weekdayNames={"","יום ראשון","יום שני","יום שלישי","יום רביעי","יום חמישי","יום שישי","יום שבת"};
        long maxWeekday=0L;
        for(int i=1;i<=7;i++) {
            if(weekdayTotals[i]>maxWeekday){maxWeekday=weekdayTotals[i];summary.mostActiveWeekday=weekdayNames[i];}
        }
        return summary;
    }

    private String formatStatisticsDuration(long milliseconds) {
        long minutes=Math.max(0L,milliseconds/60000L);
        long hours=minutes/60L,remaining=minutes%60L;
        if(hours>0L) return hours+(hours==1L?" שעה":" שעות")
                +(remaining>0L?" ו-"+remaining+" דקות":"");
        if(minutes>0L) return minutes+" דקות";
        return milliseconds>0L?"פחות מדקה":"0 דקות";
    }

    private String formatTime(long milliseconds) {
        long seconds = Math.max(0, milliseconds / 1000);
        long mins = seconds / 60;
        long secs = seconds % 60;
        return String.format(Locale.getDefault(), "%d:%02d", mins, secs);
    }

    @Override public void onBackPressed() {
        if (ratingModeActive) { exitQuickRatingMode(false); return; }
        if (showingStatistics) { showingStatistics = false; statisticsScrollView = null; renderBrowser(); return; }
        if (showingSettings) { showingSettings = false; renderBrowser(); return; }
        if (showingNowPlaying) {
            showingNowPlaying = false; activeTab = lastContentTab; renderBrowser(); return;
        }
        if (detailLevel > 0 && navigationStack.size() > 0) {
            BrowserNavigationState previous = navigationStack.remove(navigationStack.size() - 1);
            restoreBrowserNavigationState(previous);
            return;
        }
        if (detailLevel > 0) {
            detailLevel = 0;
            detailTitle = "";
            browserBannerSong = null;
            browserBannerKind = null;
            browserBannerRequestToken++;
            navigationStack.clear();
            selectedPosition = 0;
            renderBrowser();
            return;
        }
        super.onBackPressed();
    }

    @Override public boolean dispatchKeyEvent(KeyEvent event) {
        int code = event.getKeyCode();
        if (showingNowPlaying && (code == KeyEvent.KEYCODE_DPAD_UP || code == KeyEvent.KEYCODE_DPAD_DOWN)) {
            if (event.getAction() == KeyEvent.ACTION_DOWN) adjustMediaVolume(code == KeyEvent.KEYCODE_DPAD_UP);
            return true;
        }
        if (ratingModeActive && (code == KeyEvent.KEYCODE_SOFT_LEFT || code == KeyEvent.KEYCODE_MENU)) {
            if (event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) {
                exitQuickRatingMode(false);
            }
            return true;
        }
        if (showingNowPlaying && (code == KeyEvent.KEYCODE_DPAD_LEFT || code == KeyEvent.KEYCODE_DPAD_RIGHT)) {
            if (event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) {
                if (code == KeyEvent.KEYCODE_DPAD_LEFT) playPrevious(); else playNext(true);
            }
            return true;
        }
        if (code == KeyEvent.KEYCODE_SOFT_LEFT || code == KeyEvent.KEYCODE_MENU) {
            if (event.getAction() == KeyEvent.ACTION_DOWN) {
                if (!softLeftKeyConsumed && event.getRepeatCount() == 0) {
                    softLeftKeyConsumed = true;
                    if (showingStatistics) { showingStatistics = false; statisticsScrollView = null; renderBrowser(); }
                    else if (showingSettings) { showingSettings = false; renderBrowser(); }
                    else if (showingNowPlaying) showPlaybackQueue();
                    else if (!showingNowPlaying && detailLevel == 0) renderSettings();
                    else if (!showingNowPlaying && activeTab == TAB_PLAYLISTS && detailLevel == 1) {
                        new AlertDialog.Builder(this).setTitle("פלייליסטים")
                            .setItems(new String[]{"יצירת פלייליסט חדש", "ייבוא רשימת השמעה"}, new DialogInterface.OnClickListener() {
                                @Override public void onClick(DialogInterface dialog, int which) {
                                    if (which == 0) promptCreatePlaylist(null); else launchPlaylistPicker();
                                }
                            }).show();
                    }
                }
                return true;
            }
            if (event.getAction() == KeyEvent.ACTION_UP) { softLeftKeyConsumed = false; return true; }
        }
        return super.dispatchKeyEvent(event);
    }

    @Override public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (showingStatistics) {
            if (keyCode == KeyEvent.KEYCODE_DPAD_DOWN) {
                if (statisticsScrollView != null) {
                    View child = statisticsScrollView.getChildAt(0);
                    int maxScroll = child == null ? 0
                            : Math.max(0,child.getHeight()-statisticsScrollView.getHeight());
                    if(statisticsScrollView.getScrollY()>=maxScroll && miniPlayer!=null) miniPlayer.requestFocus();
                    else statisticsScrollView.smoothScrollBy(0,dp(90));
                }
                return true;
            }
            if (keyCode == KeyEvent.KEYCODE_DPAD_UP) {
                if(miniPlayer!=null && miniPlayer.hasFocus()) {
                    if(statisticsScrollView!=null){statisticsScrollView.requestFocus();statisticsScrollView.smoothScrollBy(0,-dp(90));}
                } else if(statisticsScrollView!=null) statisticsScrollView.smoothScrollBy(0,-dp(90));
                return true;
            }
            if(keyCode==KeyEvent.KEYCODE_DPAD_LEFT || keyCode==KeyEvent.KEYCODE_DPAD_RIGHT){
                statisticsPeriod=(statisticsPeriod+(keyCode==KeyEvent.KEYCODE_DPAD_LEFT?1:2))%3;
                renderStatistics();
                return true;
            }
        }
        if (keyCode == KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE || keyCode == KeyEvent.KEYCODE_HEADSETHOOK) {
            togglePlayback(); return true;
        }
        if (keyCode == KeyEvent.KEYCODE_MEDIA_NEXT) { playNext(true); return true; }
        if (keyCode == KeyEvent.KEYCODE_MEDIA_PREVIOUS) { playPrevious(); return true; }

        if (ratingModeActive) {
            int repeat = event == null ? 0 : event.getRepeatCount();
            if (repeat == 0) {
                if (keyCode == KeyEvent.KEYCODE_1 || keyCode == KeyEvent.KEYCODE_NUMPAD_1) { rateQuickItem(1); return true; }
                if (keyCode == KeyEvent.KEYCODE_2 || keyCode == KeyEvent.KEYCODE_NUMPAD_2) { rateQuickItem(2); return true; }
                if (keyCode == KeyEvent.KEYCODE_3 || keyCode == KeyEvent.KEYCODE_NUMPAD_3) { rateQuickItem(3); return true; }
                if (keyCode == KeyEvent.KEYCODE_4 || keyCode == KeyEvent.KEYCODE_NUMPAD_4) { rateQuickItem(4); return true; }
                if (keyCode == KeyEvent.KEYCODE_5 || keyCode == KeyEvent.KEYCODE_NUMPAD_5) { rateQuickItem(5); return true; }
                if (keyCode == KeyEvent.KEYCODE_0 || keyCode == KeyEvent.KEYCODE_NUMPAD_0) { skipQuickRatingItem(); return true; }
            }
            if (keyCode == KeyEvent.KEYCODE_BACK) { onBackPressed(); return true; }
            if (keyCode == KeyEvent.KEYCODE_SOFT_LEFT || keyCode == KeyEvent.KEYCODE_MENU
                    || keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER) return true;
            return true;
        }

        if (player != null && playerPrepared
                && (keyCode == KeyEvent.KEYCODE_1 || keyCode == KeyEvent.KEYCODE_NUMPAD_1)) {
            if (event == null || event.getRepeatCount() == 0) seekByMillis(-10000);
            return true;
        }
        if (player != null && playerPrepared
                && (keyCode == KeyEvent.KEYCODE_3 || keyCode == KeyEvent.KEYCODE_NUMPAD_3)) {
            if (event == null || event.getRepeatCount() == 0) seekByMillis(10000);
            return true;
        }
        if (keyCode == KeyEvent.KEYCODE_BACK) { onBackPressed(); return true; }
        if (!showingNowPlaying && detailLevel == 0 && (keyCode == KeyEvent.KEYCODE_DPAD_LEFT || keyCode == KeyEvent.KEYCODE_DPAD_RIGHT)) {
            return super.onKeyDown(keyCode,event);
        }
        if (showingNowPlaying) {
            if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT) { playPrevious(); return true; }
            if (keyCode == KeyEvent.KEYCODE_DPAD_RIGHT) { playNext(true); return true; }
            if (keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER) { togglePlayback(); return true; }
        }
        return super.onKeyDown(keyCode,event);
    }

    @Override protected void onDestroy() {
        persistQueueState();
        handler.removeCallbacks(hideVolumePopupRunnable);
        if (player != null && playerPrepared && isPlaying()) updateListenTracker();
        persistCurrentTrackListenDuration();
        invalidateLibraryLoadToken();
        tabLoadToken++;
        seekDirection=0; handler.removeCallbacks(heldSeekRunnable);
        unregisterMediaObserver(); handler.removeCallbacks(scanChangedMedia);
        handler.removeCallbacks(progressRunnable);
        artworkRequestToken++;
        thumbnailCache.evictAll();
        if (pendingArtworkTask != null) pendingArtworkTask.cancel(true);
        artworkExecutor.shutdownNow();
        releasePlayer();
        abandonPlaybackAudioFocus();
        unregisterMediaControls();
        super.onDestroy();
    }

    private TextView text(String value, int sp, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER_VERTICAL);
        if (bold) t.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
        if (Build.VERSION.SDK_INT >= 17) t.setTextDirection(View.TEXT_DIRECTION_LOCALE);
        t.setSingleLine(true);
        t.setEllipsize(android.text.TextUtils.TruncateAt.END);
        return t;
    }

    private android.graphics.drawable.GradientDrawable roundRect(int color, int radiusDp) {
        android.graphics.drawable.GradientDrawable d = new android.graphics.drawable.GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radiusDp));
        return d;
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private static final Comparator<String> STRING_SORT = new Comparator<String>() {
        @Override public int compare(String a, String b) {
            return a.toLowerCase(Locale.getDefault()).compareTo(b.toLowerCase(Locale.getDefault()));
        }
    };

    private class BrowserAdapter extends BaseAdapter {
        private final ArrayList<Entry> allEntries = new ArrayList<Entry>();
        private final ArrayList<Entry> entries = new ArrayList<Entry>();

        BrowserAdapter(ArrayList<Entry> snapshot) {
            if (snapshot != null) allEntries.addAll(snapshot);
            entries.addAll(allEntries);
        }

        void filter(String query) {
            String value = query == null ? "" : query.trim().toLowerCase(Locale.getDefault());
            entries.clear();
            if (value.length() == 0) entries.addAll(allEntries);
            else for (Entry entry : allEntries) {
                String title = entry.title == null ? "" : entry.title.toLowerCase(Locale.getDefault());
                String subtitle = entry.subtitle == null ? "" : entry.subtitle.toLowerCase(Locale.getDefault());
                if (title.contains(value) || subtitle.contains(value)) entries.add(entry);
            }
            notifyDataSetChanged();
        }

        @Override public int getCount() { return entries.size(); }
        @Override public Object getItem(int position) { return entries.get(position); }
        @Override public long getItemId(int position) { return position; }
        @Override public View getView(int position, View convertView, ViewGroup parent) {
            LinearLayout row;
            ImageView cover;
            LinearLayout labels;
            TextView title;
            TextView subtitle;
            if (convertView instanceof LinearLayout && ((LinearLayout) convertView).getChildCount() == 3
                    && ((LinearLayout) convertView).getChildAt(0) instanceof ImageView
                    && ((LinearLayout) convertView).getChildAt(1) instanceof LinearLayout) {
                row = (LinearLayout) convertView;
                cover = (ImageView) row.getChildAt(0);
                labels = (LinearLayout) row.getChildAt(1);
                title = (TextView) labels.getChildAt(0);
                subtitle = (TextView) labels.getChildAt(1);
            } else {
                row = new LinearLayout(MainActivity.this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(9), dp(6), dp(9), dp(6));
                row.setBackgroundDrawable(createRowSelector());
                row.setMinimumHeight(dp(64));
                row.setFocusable(false);

                RoundImageView artwork = new RoundImageView(MainActivity.this);
                artwork.setScaleType(ImageView.ScaleType.CENTER_CROP);
                artwork.setImageResource(R.drawable.albumart_mp_unknown_new);
                cover = artwork;
                row.addView(cover, new LinearLayout.LayoutParams(dp(48), dp(48)));

                labels = new LinearLayout(MainActivity.this);
                labels.setOrientation(LinearLayout.VERTICAL);
                labels.setGravity(Gravity.CENTER_VERTICAL | Gravity.RIGHT);
                labels.setPadding(dp(10), 0, dp(5), 0);
                title = text("", 16, COLOR_TEXT, true);
                title.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
                subtitle = text("", 11, COLOR_SUB, false);
                subtitle.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
                labels.addView(title, new LinearLayout.LayoutParams(-1, dp(23)));
                labels.addView(subtitle, new LinearLayout.LayoutParams(-1, dp(18)));
                row.addView(labels, new LinearLayout.LayoutParams(0, -2, 1f));
                TextView arrow = text("‹", 21, COLOR_ACCENT, true);
                arrow.setGravity(Gravity.CENTER);
                row.addView(arrow, new LinearLayout.LayoutParams(dp(20), -1));
            }
            Entry entry = entries.get(position);
            title.setText(entry.title);
            String sub = entry.subtitle;
            if (entry.type == Entry.TYPE_SONG && currentSong != null && currentSong.id == entry.song.id) {
                sub = "מתנגן עכשיו  •  " + currentSong.artist;
            }
            if (sub == null || sub.length() == 0) sub = " ";
            subtitle.setText(sub);

            Song representative = representativeSongForEntry(entry);
            cover.setImageResource(R.drawable.albumart_mp_unknown_new);
            if (representative != null) loadThumbnailAsync(representative, cover);
            else cover.setTag(null);
            prefetchUpcomingThumbnails(position);

            row.setSelected(position == selectedPosition);
            return row;
        }
    }

    private class TimelineProgressDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF track = new RectF();
        private final RectF fill = new RectF();

        @Override public void draw(Canvas canvas) {
            android.graphics.Rect bounds = getBounds();
            if (bounds.width() <= 0 || bounds.height() <= 0) return;
            float inset = dp(2);
            float left = bounds.left + inset;
            float right = bounds.right - inset;
            float centerY = bounds.exactCenterY();
            float halfHeight = Math.max(dp(2), dp(5) / 2f);
            track.set(left, centerY - halfHeight, right, centerY + halfHeight);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(0xff252525);
            canvas.drawRoundRect(track, halfHeight, halfHeight, paint);

            float fraction = Math.max(0f, Math.min(1f, getLevel() / 10000f));
            float progressRight = left + (right - left) * fraction;
            if (progressRight > left) {
                fill.set(left, centerY - halfHeight, progressRight, centerY + halfHeight);
                paint.setColor(0xffffffff);
                canvas.drawRoundRect(fill, halfHeight, halfHeight, paint);
            }
        }

        @Override protected boolean onLevelChange(int level) {
            invalidateSelf();
            return true;
        }

        @Override public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override public void setColorFilter(android.graphics.ColorFilter filter) {
            paint.setColorFilter(filter);
            invalidateSelf();
        }

        @Override public int getOpacity() {
            return android.graphics.PixelFormat.TRANSLUCENT;
        }

        @Override public int getIntrinsicHeight() {
            return dp(42);
        }
    }


    private Drawable createTimelineThumb() {
        GradientDrawable thumb = new GradientDrawable();
        thumb.setShape(GradientDrawable.OVAL);
        thumb.setColor(0xffffffff);
        thumb.setSize(dp(10), dp(10));
        return thumb;
    }

    private Drawable modernPlayBackground() {
        GradientDrawable normal = new GradientDrawable();
        normal.setShape(GradientDrawable.OVAL);
        normal.setColor(COLOR_ACCENT);
        GradientDrawable pressed = new GradientDrawable();
        pressed.setShape(GradientDrawable.OVAL);
        pressed.setColor(COLOR_FOCUS_PRESSED);
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_pressed}, pressed);
        states.addState(new int[]{android.R.attr.state_focused}, pressed);
        states.addState(new int[]{}, normal);
        return states;
    }

    private StateListDrawable stateRoundRect(int normalColor, int pressedColor, int radiusDp) {
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_pressed}, roundRect(pressedColor, radiusDp));
        states.addState(new int[]{android.R.attr.state_focused}, roundRect(pressedColor, radiusDp));
        states.addState(new int[]{}, roundRect(normalColor, radiusDp));
        return states;
    }

    /** Crisp, scalable transport icons drawn locally for reliable Android 4.4 rendering. */

    private String homeIconKind(String title) {
        if (title == null) return "music";
        if (title.contains("שירים")) return "songs";
        if (title.contains("אמנים") || title.contains("אמן")) return "artist";
        if (title.contains("אלבומים") || title.contains("אלבום")) return "album";
        if (title.contains("פלייליסט")) return "playlist";
        if (title.contains("סטטיסט")) return "stats";
        if (title.contains("מיקס")) return "mix";
        return "style";
    }

    private class HomeCategoryIcon extends View {
        private final String kind;
        private final Paint iconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        HomeCategoryIcon(Context context, String kind) {
            super(context);
            this.kind = kind == null ? "music" : kind;
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            float u = Math.min(getWidth(), getHeight()) / 44f;
            iconPaint.setColor(0xfff4f8ff);
            iconPaint.setStyle(Paint.Style.STROKE);
            iconPaint.setStrokeWidth(dp(1.7f));
            iconPaint.setStrokeCap(Paint.Cap.ROUND);
            iconPaint.setStrokeJoin(Paint.Join.ROUND);
            if ("artist".equals(kind)) {
                canvas.drawCircle(cx, cy - 6f * u, 5.2f * u, iconPaint);
                canvas.drawArc(new RectF(cx - 12f * u, cy - 1f * u,
                        cx + 12f * u, cy + 15f * u), 190f, 160f, false, iconPaint);
            } else if ("album".equals(kind)) {
                canvas.drawRoundRect(new RectF(cx - 9f * u, cy - 12f * u,
                        cx + 10f * u, cy + 10f * u), 2.5f * u, 2.5f * u, iconPaint);
                canvas.drawRoundRect(new RectF(cx - 13f * u, cy - 8f * u,
                        cx + 6f * u, cy + 14f * u), 2.5f * u, 2.5f * u, iconPaint);
                canvas.drawCircle(cx - 3.5f * u, cy + 3f * u, 2.4f * u, iconPaint);
            } else if ("playlist".equals(kind)) {
                for (int i = 0; i < 3; i++) {
                    float y = cy - 9f * u + i * 9f * u;
                    canvas.drawCircle(cx - 11f * u, y, 1.4f * u, iconPaint);
                    canvas.drawLine(cx - 5f * u, y, cx + 12f * u, y, iconPaint);
                }
            } else if ("mix".equals(kind)) {
                Path star = new Path();
                star.moveTo(cx, cy - 14f * u);
                star.lineTo(cx + 3.6f * u, cy - 3.6f * u);
                star.lineTo(cx + 14f * u, cy);
                star.lineTo(cx + 3.6f * u, cy + 3.6f * u);
                star.lineTo(cx, cy + 14f * u);
                star.lineTo(cx - 3.6f * u, cy + 3.6f * u);
                star.lineTo(cx - 14f * u, cy);
                star.lineTo(cx - 3.6f * u, cy - 3.6f * u);
                star.close();
                canvas.drawPath(star, iconPaint);
            } else if ("stats".equals(kind)) {
                canvas.drawLine(cx-13f*u,cy+13f*u,cx+13f*u,cy+13f*u,iconPaint);
                canvas.drawRoundRect(new RectF(cx-11f*u,cy+1f*u,cx-5f*u,cy+12f*u),1.5f*u,1.5f*u,iconPaint);
                canvas.drawRoundRect(new RectF(cx-2.5f*u,cy-6f*u,cx+3.5f*u,cy+12f*u),1.5f*u,1.5f*u,iconPaint);
                canvas.drawRoundRect(new RectF(cx+6f*u,cy-13f*u,cx+12f*u,cy+12f*u),1.5f*u,1.5f*u,iconPaint);
            } else if ("style".equals(kind)) {
                float[] heights = new float[]{10f, 19f, 14f, 22f};
                for (int i = 0; i < heights.length; i++) {
                    float x = cx - 11f * u + i * 7.3f * u;
                    float h = heights[i] * u;
                    canvas.drawRoundRect(new RectF(x, cy - h / 2f, x + 3f * u, cy + h / 2f),
                            1.5f * u, 1.5f * u, iconPaint);
                }
            } else {
                canvas.drawCircle(cx - 5f * u, cy + 8f * u, 3.8f * u, iconPaint);
                canvas.drawLine(cx - 1f * u, cy + 8f * u, cx - 1f * u, cy - 12f * u, iconPaint);
                canvas.drawLine(cx - 1f * u, cy - 12f * u, cx + 10f * u, cy - 9f * u, iconPaint);
                canvas.drawLine(cx + 10f * u, cy - 9f * u, cx + 10f * u, cy + 4f * u, iconPaint);
                canvas.drawCircle(cx + 6f * u, cy + 5f * u, 3.8f * u, iconPaint);
            }
        }
    }

    private class TransportButton extends View {
        static final int TYPE_PREVIOUS = 0;
        static final int TYPE_PLAY = 1;
        static final int TYPE_NEXT = 2;

        private final int type;
        private final Paint iconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private boolean playing = false;
        private boolean longSeeking = false;
        private int holdDirection = 0;

        TransportButton(Activity context, int type) {
            super(context);
            this.type = type;
            setFocusable(true);
            setClickable(true);
        }

        void setSeekGesture(final int direction, final Runnable tap) {
            holdDirection = direction;
            setLongClickable(true);
            setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    if (!longSeeking && tap != null) tap.run();
                }
            });
            setOnLongClickListener(new View.OnLongClickListener() {
                @Override public boolean onLongClick(View v) {
                    // Native Android long-click recognition is more reliable than
                    // a manually timed ACTION_DOWN/ACTION_UP state machine on API 19.
                    longSeeking = true;
                    seekDirection = holdDirection;
                    heldSeekPosition = 0;
                    heldSeekDuration = 0;
                    handler.removeCallbacks(heldSeekRunnable);
                    beginContinuousSeek(holdDirection);
                    return true; // suppress the normal click so a held button never skips a track
                }
            });
        }

        void setPlaying(boolean value) {
            if (playing != value) {
                playing = value;
                invalidate();
            }
        }

        @Override public boolean onTouchEvent(MotionEvent event) {
            int action = event.getAction();
            boolean handled = super.onTouchEvent(event);
            if (holdDirection != 0
                    && (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL)
                    && longSeeking) {
                longSeeking = false;
                seekDirection = 0;
                heldSeekPosition = 0;
                heldSeekDuration = 0;
                handler.removeCallbacks(heldSeekRunnable);
            }
            return handled;
        }

        @Override public boolean performClick() {
            super.performClick();
            return true;
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            float unit = Math.min(getWidth(), getHeight()) * (type == TYPE_PLAY ? 0.66f : 0.44f);
            iconPaint.setColor(COLOR_TEXT);
            iconPaint.setStyle(Paint.Style.FILL);
            iconPaint.setStrokeWidth(dp(2.1f));
            iconPaint.setStrokeCap(Paint.Cap.ROUND);
            iconPaint.setStrokeJoin(Paint.Join.ROUND);

            if (type == TYPE_PLAY) {
                if (playing) {
                    float barWidth = unit * 0.18f;
                    float barHeight = unit * 0.58f;
                    canvas.drawRoundRect(new RectF(cx - unit * 0.30f, cy - barHeight / 2f,
                            cx - unit * 0.30f + barWidth, cy + barHeight / 2f),
                            dp(2), dp(2), iconPaint);
                    canvas.drawRoundRect(new RectF(cx + unit * 0.12f, cy - barHeight / 2f,
                            cx + unit * 0.12f + barWidth, cy + barHeight / 2f),
                            dp(2), dp(2), iconPaint);
                } else {
                    Path play = new Path();
                    play.moveTo(cx - unit * 0.25f, cy - unit * 0.43f);
                    play.lineTo(cx + unit * 0.42f, cy);
                    play.lineTo(cx - unit * 0.25f, cy + unit * 0.43f);
                    play.close();
                    canvas.drawPath(play, iconPaint);
                }
                return;
            }

            Path triangle = new Path();
            float halfHeight = unit * 0.39f;
            if (type == TYPE_PREVIOUS) {
                triangle.moveTo(cx + unit * 0.20f, cy - halfHeight);
                triangle.lineTo(cx - unit * 0.32f, cy);
                triangle.lineTo(cx + unit * 0.20f, cy + halfHeight);
                triangle.close();
                canvas.drawPath(triangle, iconPaint);
                canvas.drawRoundRect(new RectF(cx + unit * 0.34f, cy - halfHeight,
                        cx + unit * 0.47f, cy + halfHeight), dp(1.2f), dp(1.2f), iconPaint);
            } else {
                triangle.moveTo(cx - unit * 0.20f, cy - halfHeight);
                triangle.lineTo(cx + unit * 0.32f, cy);
                triangle.lineTo(cx - unit * 0.20f, cy + halfHeight);
                triangle.close();
                canvas.drawPath(triangle, iconPaint);
                canvas.drawRoundRect(new RectF(cx - unit * 0.47f, cy - halfHeight,
                        cx - unit * 0.34f, cy + halfHeight), dp(1.2f), dp(1.2f), iconPaint);
            }
        }
    }

    private class VolumeMeterView extends View {
        private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        private int level=0,maximum=1;
        VolumeMeterView(Context context){super(context);}
        void setLevel(int value,int max){maximum=Math.max(1,max);level=Math.max(0,Math.min(maximum,value));invalidate();}
        @Override protected void onDraw(Canvas canvas){
            super.onDraw(canvas);float cx=getWidth()/2f,top=dp(5),bottom=getHeight()-dp(5),width=dp(4);
            paint.setColor(0xff555b66);paint.setStyle(Paint.Style.FILL);
            canvas.drawRoundRect(new RectF(cx-width/2f,top,cx+width/2f,bottom),width,width,paint);
            float fillTop=bottom-(bottom-top)*(level/(float)maximum);paint.setColor(0xfff2f4f7);
            canvas.drawRoundRect(new RectF(cx-width/2f,fillTop,cx+width/2f,bottom),width,width,paint);
            paint.setColor(0xffffffff);canvas.drawCircle(cx,fillTop,dp(4),paint);
        }
    }

    private class RoundImageView extends ImageView {
        private final Path clipPath = new Path();
        private final RectF imageBounds = new RectF();
        private final float cornerRadius;

        RoundImageView(Activity context) {
            super(context);
            cornerRadius = 15f * getResources().getDisplayMetrics().density;
            setScaleType(ImageView.ScaleType.FIT_CENTER);
        }

        @Override protected void onDraw(Canvas canvas) {
            float contentWidth = getWidth() - getPaddingLeft() - getPaddingRight();
            float contentHeight = getHeight() - getPaddingTop() - getPaddingBottom();
            if (contentWidth <= 0 || contentHeight <= 0 || getDrawable() == null) {
                super.onDraw(canvas);
                return;
            }

            // Clip to the full view area; CENTER_CROP fills it instead of
            // leaving white/empty bands around square or rectangular artwork.
            imageBounds.set(getPaddingLeft(), getPaddingTop(),
                    getPaddingLeft() + contentWidth, getPaddingTop() + contentHeight);
            clipPath.reset();
            float radius = Math.min(cornerRadius, Math.min(imageBounds.width(), imageBounds.height()) / 2f);
            clipPath.addRoundRect(imageBounds, radius, radius, Path.Direction.CW);
            int save = canvas.save();
            canvas.clipPath(clipPath);
            super.onDraw(canvas);
            canvas.restoreToCount(save);
        }
    }

    private static class MoodTagData {
        String key;
        int bpm;
        String genre;
    }

    private static class SuperMixStats {
        int distinctTracks;
        long totalPlays;
        int maxPlayCount;
        boolean ready;
    }

    private static class PlaylistImportResult {
        String displayName;
        String errorMessage;
        final ArrayList<Long> songIds = new ArrayList<Long>();
    }

    private static class PlaylistMatchIndex {
        final HashMap<String, Song> byUri = new HashMap<String, Song>();
        final HashMap<String, Song> byPath = new HashMap<String, Song>();
        final HashMap<String, Song> byFileName = new HashMap<String, Song>();
    }

    private static class UserPlaylist {
        final String name; final ArrayList<Long> songIds = new ArrayList<Long>();
        UserPlaylist(String name) { this.name = name; }
    }

    private static class ArtistMixCandidate {
        final String key;
        final int preferenceScore;
        final ArrayList<Song> songs = new ArrayList<Song>();
        ArtistMixCandidate(String key, int preferenceScore) {
            this.key = key;
            this.preferenceScore = preferenceScore;
        }
    }

    private static class Song {
        long id;
        long albumId;
        long duration;
        long dateAdded;
        long fileSize;
        long fileModified;
        String title;
        String artist;
        String album;
        String path;
        String displayName;
        String albumArtPath;
        String albumArtist;
        String key;
        int bpm;
        String genre;
        boolean moodTagsScanned;
        int moodTagReaderVersion;
        Uri uri;
    }

    private static class AlbumGroup {
        final String title;
        final ArrayList<Song> songs = new ArrayList<Song>();
        AlbumGroup(String title) { this.title = title; }
    }

    private static class Entry {
        static final int TYPE_SONG = 1;
        static final int TYPE_ARTIST = 2;
        static final int TYPE_ALBUM = 3;
        static final int TYPE_PLAYLIST = 4;
        static final int TYPE_ARTIST_ALBUM = 5;
        static final int TYPE_ACTION = 6;
        final int type;
        final String title;
        final String subtitle;
        final Song song;
        final ArrayList<Song> songs;
        final int playlistId;
        final int actionId;
        private Entry(int type, String title, String subtitle, Song song, ArrayList<Song> songs, int playlistId) {
            this.type = type; this.title = title; this.subtitle = subtitle;
            this.song = song; this.songs = songs; this.playlistId = playlistId; this.actionId = 0;
        }
        private Entry(int type, String title, String subtitle, int actionId) {
            this.type = type; this.title = title; this.subtitle = subtitle;
            this.song = null; this.songs = null; this.playlistId = 0; this.actionId = actionId;
        }
        static Entry song(Song song) { return new Entry(TYPE_SONG, song.title, song.artist + "  •  " + song.album, song, null, 0); }
        static Entry artist(String name, ArrayList<Song> songs) { return new Entry(TYPE_ARTIST, name, songs.size() + " שירים", null, songs, 0); }
        static Entry album(String title, String artist, ArrayList<Song> songs) { return new Entry(TYPE_ALBUM, title, artist, null, songs, 0); }
        static Entry artistAlbum(String title, String artist, ArrayList<Song> songs) { return new Entry(TYPE_ARTIST_ALBUM, title, artist, null, songs, 0); }
        static Entry playlist(String title, String subtitle, int id) { return new Entry(TYPE_PLAYLIST, title, subtitle, null, null, id); }
        static Entry action(String title, String subtitle, int actionId) { return new Entry(TYPE_ACTION, title, subtitle, actionId); }
    }

    private static class BrowserNavigationState {
        int detailLevel;
        String title;
        ArrayList<Entry> entries;
        int selectedPosition;
        Song bannerSong;
        String bannerKind;
        int firstVisiblePosition;
        int firstVisibleTop;
        boolean hasScrollPosition;
    }

}

