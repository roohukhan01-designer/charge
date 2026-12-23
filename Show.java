package com.roohu.charge;
import android.app.Activity;
import android.content.*;
import android.graphics.*;
import android.media.*;
import android.os.*;
import android.speech.tts.TextToSpeech;
import android.view.View;
import java.util.Locale;
public class Show extends Activity {
  TextToSpeech tts;
  final Handler h = new Handler(Looper.getMainLooper());
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    getWindow().addFlags(128 | 524288 | 2097152); // keep on, show on lock, turn on
    Intent i = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
    int pct = i == null ? 0 : i.getIntExtra("level", 0) * 100 / i.getIntExtra("scale", 100);
    View v = new Art(this, pct);
    v.setOnClickListener(x -> finish());
    setContentView(v);
    chime();
    tts = new TextToSpeech(this, s -> {
      if (s != TextToSpeech.SUCCESS) return;
      tts.setLanguage(Locale.US); tts.setPitch(1.2f); tts.setSpeechRate(0.85f);
      h.postDelayed(() -> tts.speak("Charging is on, Roohu", 0, null, "a"), 900);
    });
    h.postDelayed(this::finish, 7000);
  }
  void chime() {
    int rate = 22050, len = rate / 5;
    double[] notes = {523.25, 659.25, 783.99, 1046.5};
    short[] d = new short[len * notes.length];
    for (int n = 0; n < notes.length; n++)
      for (int k = 0; k < len; k++) {
        double env = Math.min(1, k / 200.0) * (1 - (double) k / len);
        d[n * len + k] = (short) (Math.sin(2 * Math.PI * notes[n] * k / rate) * env * 9000);
      }
    AudioTrack a = new AudioTrack(AudioManager.STREAM_MUSIC, rate, AudioFormat.CHANNEL_OUT_MONO,
      AudioFormat.ENCODING_PCM_16BIT, d.length * 2, AudioTrack.MODE_STATIC);
    a.write(d, 0, d.length); a.play();
    h.postDelayed(a::release, 1500);
  }
  @Override protected void onDestroy() {
    h.removeCallbacksAndMessages(null);
    if (tts != null) tts.shutdown();
    super.onDestroy();
  }
  static class Art extends View {
    final Paint p = new Paint(1);
    final int pct;
    final long start = System.currentTimeMillis();
    Art(Context c, int pct) { super(c); this.pct = pct; }
    @Override protected void onDraw(Canvas c) {
      float t = (System.currentTimeMillis() - start) / 1000f;
      float w = getWidth(), ht = getHeight(), x = w / 2, y = ht / 2, r = w * .32f;
      c.drawColor(0xFF070B1F);
      p.setStyle(Paint.Style.FILL);
      for (int i = 0; i < 40; i++) { // rising bubbles
        float by = ht - ((t * (60 + i % 7 * 30) + i * 137) % ht);
        p.setColor(Color.HSVToColor(120, new float[]{(i * 23 + t * 40) % 360, .6f, 1}));
        c.drawCircle((i * 97 % 101) / 101f * w, by, 5 + i % 5 * 3, p);
      }
      p.setStyle(Paint.Style.STROKE); p.setStrokeCap(Paint.Cap.ROUND);
      p.setStrokeWidth(36); p.setColor(0x33FFFFFF); c.drawCircle(x, y, r, p);
      c.save(); c.rotate(t * 90, x, y);
      p.setShader(new SweepGradient(x, y, new int[]{0xFF00E5FF, 0xFF7C4DFF, 0xFFFF4081, 0xFF00E5FF}, null));
      c.drawCircle(x, y, r + 45 + (float) Math.sin(t * 4) * 10, p);
      c.restore();
      c.drawArc(x - r, y - r, x + r, y + r, -90, 360 * pct / 100f * Math.min(1, t), false, p);
      p.setShader(null); p.setStyle(Paint.Style.FILL); p.setColor(Color.WHITE);
      p.setTextAlign(Paint.Align.CENTER); p.setTextSize(w * .16f);
      c.drawText(pct + "%", x, y + w * .05f, p);
      p.setTextSize(w * .06f);
      c.drawText("⚡ Charging is on Roohu", x, y + r + w * .25f, p);
      postInvalidateOnAnimation();
    }
  }
}
