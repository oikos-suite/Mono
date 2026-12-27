package t.helper;

import android.app.*;
import android.content.Intent;
import android.graphics.*;
import android.media.MediaMetadata;
import android.media.session.*;
import android.os.*;

/** Plays a pretend track, runs a timer, gives directions or copies a file, as [what] asks. */
public class Main extends Activity {
    static MediaSession session;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        String what = getIntent().getStringExtra("what");
        if (what != null) show(what);
        if (what != null) finish();
    }

    private void show(String what) {
        NotificationManager manager = getSystemService(NotificationManager.class);
        manager.createNotificationChannel(new NotificationChannel("c", "All", NotificationManager.IMPORTANCE_LOW));
        PendingIntent open = PendingIntent.getActivity(this, 0, new Intent(this, Main.class), PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder n = new Notification.Builder(this, "c").setOngoing(true).setContentIntent(open)
                .setSmallIcon(android.R.drawable.ic_media_play);
        long now = System.currentTimeMillis();
        if (what.equals("music")) {
            Bitmap art = art();
            session = new MediaSession(this, "tunes");
            session.setCallback(new MediaSession.Callback() { });
            session.setMetadata(new MediaMetadata.Builder()
                    .putString(MediaMetadata.METADATA_KEY_TITLE, "Clair de lune")
                    .putString(MediaMetadata.METADATA_KEY_ARTIST, "Claude Debussy")
                    .putString(MediaMetadata.METADATA_KEY_ALBUM, "Suite bergamasque")
                    .putLong(MediaMetadata.METADATA_KEY_DURATION, 302000)
                    .putBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART, art).build());
            session.setPlaybackState(new PlaybackState.Builder()
                    .setActions(PlaybackState.ACTION_PLAY_PAUSE | PlaybackState.ACTION_PLAY | PlaybackState.ACTION_PAUSE
                            | PlaybackState.ACTION_SKIP_TO_NEXT | PlaybackState.ACTION_SKIP_TO_PREVIOUS | PlaybackState.ACTION_SEEK_TO)
                    .setState(PlaybackState.STATE_PLAYING, 84000, 1f).build());
            session.setActive(true);
            n.setContentTitle("Clair de lune").setContentText("Claude Debussy").setLargeIcon(art)
                    .setStyle(new Notification.MediaStyle().setMediaSession(session.getSessionToken()));
        } else if (what.equals("timer")) {
            n.setContentTitle("Pasta").setUsesChronometer(true).setChronometerCountDown(true).setWhen(now + 540000)
                    .setCategory("stopwatch").addAction(new Notification.Action.Builder(null, "Pause", open).build())
                    .addAction(new Notification.Action.Builder(null, "+1 min", open).build());
        } else if (what.equals("way")) {
            n.setContentTitle("250 m").setContentText("Turn right on Rue des Lilas").setCategory("navigation")
                    .addAction(new Notification.Action.Builder(null, "Stop", open).build());
        } else {
            n.setContentTitle("Copying photos").setContentText("12 of 40").setProgress(40, 12, false).setCategory("progress");
        }
        manager.notify(what.hashCode(), n.build());
    }

    private static Bitmap art() {
        Bitmap b = Bitmap.createBitmap(512, 512, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new LinearGradient(0, 0, 512, 512, 0xFF1D3B5C, 0xFFE0A34A, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 512, 512, p);
        p.setShader(null);
        p.setColor(0xFFF5E9C8);
        c.drawCircle(340, 180, 90, p);
        return b;
    }
}
