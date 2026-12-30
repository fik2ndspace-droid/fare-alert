package my.farealert;

import android.accessibilityservice.AccessibilityService;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FareService extends AccessibilityService {
  private static final Pattern FARE = Pattern.compile("RM\\s?(\\d+(\\.\\d+)?)");
  private final Set<String> seen = new HashSet<>();
  private final Handler handler = new Handler(Looper.getMainLooper());
  private TextView box;
  private ToneGenerator tone;

  @Override protected void onServiceConnected() {
    super.onServiceConnected();
    box = new TextView(this);
    box.setBackgroundColor(Color.rgb(8, 120, 62));
    box.setTextColor(Color.WHITE);
    box.setTextSize(18);
    box.setPadding(30, 20, 30, 20);
    box.setVisibility(View.GONE);
    WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
            | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
        PixelFormat.TRANSLUCENT);
    lp.gravity = Gravity.TOP;
    lp.y = 150;
    getSystemService(WindowManager.class).addView(box, lp);
    tone = new ToneGenerator(AudioManager.STREAM_MUSIC, 100);
  }

  private void read(AccessibilityNodeInfo n, List<String> out) {
    if (n == null) return;
    CharSequence t = n.getText() != null ? n.getText() : n.getContentDescription();
    if (t != null) {
      for (String s : t.toString().split("\n")) {
        if (!s.trim().isEmpty()) out.add(s.trim());
      }
    }
    for (int i = 0; i < n.getChildCount(); i++) read(n.getChild(i), out);
  }

  @Override public void onAccessibilityEvent(AccessibilityEvent e) {
    if (box == null) return;
    List<String> lines = new ArrayList<>();
    read(getRootInActiveWindow(), lines);

    SharedPreferences p = getSharedPreferences("s", MODE_PRIVATE);
    double min;
    try {
      min = Double.parseDouble(p.getString("min", "10"));
    } catch (NumberFormatException x) {
      min = 10;
    }
    String[] wanted = p.getString("dest", "").toLowerCase().split(",");

    StringBuilder found = new StringBuilder();
    boolean fresh = false;
    int start = 0;
    for (int i = 0; i < lines.size(); i++) {
      Matcher m = FARE.matcher(lines.get(i));
      if (!m.find()) continue;
      String dest = i > start ? lines.get(i - 1) : "";
      for (int j = start + 1; j < i; j++) {
        if (lines.get(j).equalsIgnoreCase("Motorcycle")) dest = lines.get(j - 1);
      }
      start = i + 1;
      boolean ok = false;
      for (String w : wanted) {
        if (w.trim().isEmpty() ? wanted.length == 1
            : dest.toLowerCase().contains(w.trim())) ok = true;
      }
      if (!ok || Double.parseDouble(m.group(1)) < min) continue;
      String card = dest + "  RM" + m.group(1);
      found.append(card).append('\n');
      if (seen.add(card)) fresh = true;
    }
    if (found.length() == 0) return;
    box.setText(found.toString().trim());
    box.setVisibility(View.VISIBLE);
    handler.removeCallbacksAndMessages(null);
    handler.postDelayed(() -> {
      if (box != null) box.setVisibility(View.GONE);
    }, 8000);
    if (fresh && tone != null) tone.startTone(ToneGenerator.TONE_PROP_BEEP2, 600);
    if (seen.size() > 300) seen.clear();
  }

  @Override public void onInterrupt() {}

  @Override public void onDestroy() {
    handler.removeCallbacksAndMessages(null);
    if (box != null) {
      ((WindowManager) getSystemService(WINDOW_SERVICE)).removeView(box);
      box = null;
    }
    if (tone != null) {
      tone.release();
      tone = null;
    }
    super.onDestroy();
  }
}
