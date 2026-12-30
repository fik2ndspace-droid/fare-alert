package my.farealert;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

public class MainActivity extends Activity {
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    SharedPreferences p = getSharedPreferences("s", MODE_PRIVATE);
    LinearLayout box = new LinearLayout(this);
    box.setOrientation(LinearLayout.VERTICAL);
    box.setPadding(40, 120, 40, 40);

    EditText min = new EditText(this);
    min.setHint("Minimum fare (RM)");
    min.setInputType(8194);
    min.setText(p.getString("min", "10"));

    EditText dest = new EditText(this);
    dest.setHint("Destinations, comma separated (empty = any)");
    dest.setText(p.getString("dest", ""));

    Button save = new Button(this);
    save.setText("Save");
    save.setOnClickListener(v -> {
      p.edit().putString("min", min.getText().toString())
          .putString("dest", dest.getText().toString()).apply();
      Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show();
    });

    Button access = new Button(this);
    access.setText("Open Accessibility settings");
    access.setOnClickListener(v ->
        startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));

    box.addView(min);
    box.addView(dest);
    box.addView(save);
    box.addView(access);
    setContentView(box);
  }
}
