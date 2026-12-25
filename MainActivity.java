package com.example.privacyscreen;
import android.app.Activity; import android.content.Intent; import android.graphics.Color;
import android.net.Uri; import android.os.Bundle; import android.provider.Settings;
import android.view.Gravity; import android.widget.*;
public class MainActivity extends Activity {
    SeekBar seek; TextView label;
    protected void onCreate(Bundle b){ super.onCreate(b);
        LinearLayout root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(48,64,48,48); root.setBackgroundColor(Color.rgb(12,12,16));
        TextView title=new TextView(this); title.setText("الشاشة الخاصة"); title.setTextColor(Color.WHITE); title.setTextSize(28);
        label=new TextView(this); label.setTextColor(Color.LTGRAY); label.setTextSize(18);
        seek=new SeekBar(this); seek.setMax(98); seek.setProgress(85); update();
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar s,int p,boolean f){update();}
            public void onStartTrackingTouch(SeekBar s){} public void onStopTrackingTouch(SeekBar s){}
        });
        Button perm=new Button(this); perm.setText("1) ادي صلاحية الظهور فوق التطبيقات");
        perm.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:"+getPackageName()))));
        Button start=new Button(this); start.setText("2) فعّل التعتيم");
        start.setOnClickListener(v->{
            if(!Settings.canDrawOverlays(this)){ Toast.makeText(this,"فعّل الصلاحية الأول",Toast.LENGTH_LONG).show(); return; }
            Intent i=new Intent(this,OverlayService.class); i.putExtra("alpha",seek.getProgress());
            startForegroundService(i); moveTaskToBack(true);
        });
        Button stop=new Button(this); stop.setText("وقف التعتيم");
        stop.setOnClickListener(v->stopService(new Intent(this,OverlayService.class)));
        TextView help=new TextView(this); help.setTextColor(Color.GRAY);
        help.setText("\nبعد التفعيل هتظهر نقطة صغيرة على جنب الشاشة.\nدوس عليها مرتين بسرعة عشان تخفي التعتيم أو ترجعه.\nاسحبها لأي مكان يعجبك.");
        root.addView(title); root.addView(label); root.addView(seek); root.addView(perm); root.addView(start); root.addView(stop); root.addView(help);
        setContentView(root);
    }
    void update(){ label.setText("درجة التعتيم: "+seek.getProgress()+"%"); }
}
