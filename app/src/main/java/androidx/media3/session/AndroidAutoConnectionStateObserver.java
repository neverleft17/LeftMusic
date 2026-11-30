package androidx.media3.session;

import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import androidx.core.content.ContextCompat;
import androidx.media3.common.util.BackgroundExecutor;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Drop-in replacement for Media3's package-private {@code AndroidAutoConnectionStateObserver}
 * (stripped from {@code media3-session-1.11.0.aar} in {@code app/build.gradle.kts}).
 *
 * <p>Upstream calls {@code ContentResolver.query(content://androidx.car.app.connection, ...)}
 * unconditionally, which makes {@code ActivityThread} emit
 * {@code E/ActivityThread: Failed to find provider info for androidx.car.app.connection} on
 * devices and emulators without Android Auto installed. This copy checks
 * {@link PackageManager#resolveContentProvider(String, int)} first (paired with the
 * {@code <queries><provider android:authorities="androidx.car.app.connection" /></queries>}
 * entry in {@code AndroidManifest.xml}) so Android Auto detection still works when Android Auto
 * is installed while avoiding the missing-provider error when it is absent.
 */
final class AndroidAutoConnectionStateObserver {

  private static final String QUERY_AUTHORITY = "androidx.car.app.connection";
  private static final Uri QUERY_URI = Uri.parse("content://" + QUERY_AUTHORITY);
  private static final String QUERY_COLUMN = "CarConnectionState";
  private static final String BROADCAST_INTENT =
      "androidx.car.app.connection.action.CAR_CONNECTION_UPDATED";

  private final Context context;
  private final Runnable listener;
  private final Executor backgroundExecutor;
  private final AndroidAutoChangeReceiver changeReceiver;
  private final AtomicBoolean isConnected;
  private final AtomicBoolean isReleased;

  @SuppressLint("UnspecifiedRegisterReceiverFlag")
  public AndroidAutoConnectionStateObserver(Context context, Runnable listener) {
    this.context = context.getApplicationContext();
    this.listener = listener;
    this.backgroundExecutor = BackgroundExecutor.get();
    this.changeReceiver = new AndroidAutoChangeReceiver();
    this.isConnected = new AtomicBoolean();
    this.isReleased = new AtomicBoolean();
    this.backgroundExecutor.execute(
        () -> {
          if (isReleased.get()) {
            return;
          }
          IntentFilter filter = new IntentFilter(BROADCAST_INTENT);
          if (Build.VERSION.SDK_INT >= 33) {
            this.context.registerReceiver(changeReceiver, filter, Context.RECEIVER_EXPORTED);
          } else {
            ContextCompat.registerReceiver(
                this.context, changeReceiver, filter, ContextCompat.RECEIVER_EXPORTED);
          }
          updateConnectionState();
        });
  }

  public void release() {
    if (isReleased.getAndSet(true)) {
      return;
    }
    backgroundExecutor.execute(
        () -> {
          try {
            context.unregisterReceiver(changeReceiver);
          } catch (IllegalArgumentException ignored) {
            // Receiver was not registered or already unregistered.
          }
        });
  }

  public boolean isConnected() {
    return isConnected.get();
  }

  private void updateConnectionState() {
    boolean previous = isConnected.get();
    boolean current = queryConnectionState();
    isConnected.set(current);
    if (previous != current && !isReleased.get()) {
      listener.run();
    }
  }

  private boolean queryConnectionState() {
    try {
      PackageManager packageManager = context.getPackageManager();
      if (packageManager == null
          || packageManager.resolveContentProvider(QUERY_AUTHORITY, 0) == null) {
        return false;
      }
      try (Cursor cursor =
          context
              .getContentResolver()
              .query(QUERY_URI, new String[] {QUERY_COLUMN}, null, null, null)) {
        if (cursor == null) {
          return false;
        }
        int columnIndex = cursor.getColumnIndex(QUERY_COLUMN);
        if (columnIndex == -1 || !cursor.moveToNext()) {
          return false;
        }
        return cursor.getInt(columnIndex) != 0;
      }
    } catch (Exception e) {
      return false;
    }
  }

  private final class AndroidAutoChangeReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
      backgroundExecutor.execute(AndroidAutoConnectionStateObserver.this::updateConnectionState);
    }
  }
}
