package com.example.privacyscreen;
import android.app.*; import android.content.Intent; import android.graphics.*;
import android.os.*; import android.view.*; import android.widget.TextView;
public class OverlayService extends Service {
    WindowManager wm; View overlay; TextView handle; boolean hidden=false; int alpha=85; long lastTap=0;
    public IBinder onBind(Intent i){ return null; }
    public int onStartCommand(Intent intent,int flags,int id){
        if(intent!=null) alpha=intent.getIntExtra("alpha",85);
        startForeground(1, notification());
        if(overlay==null) show();
        overlay.setBackgroundColor(Color.argb((int)(255*alpha/100f),0,0,0));
        return START_STICKY;
    }
    Notification notification(){
        String ch="privacy"; NotificationManager nm=getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel(ch,"الشاشة الخاصة",NotificationManager.IMPORTANCE_LOW));
        return new Notification.Builder(this,ch).setContentTitle("التعتيم شغال")
            .setContentText("دوس مرتين على النقطة الصغيرة للإخفاء أو الإظهار")
            .setSmallIcon(android.R.drawable.ic_lock_lock).build();
    }
    void show(){
        wm=getSystemService(WindowManager.class);
        overlay=new View(this);
        WindowManager.LayoutParams p=new WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE|WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT);
        wm.addView(overlay,p);

        handle=new TextView(this); handle.setText("●"); handle.setTextColor(Color.WHITE); handle.setTextSize(22);
        handle.setGravity(Gravity.CENTER); handle.setBackgroundColor(Color.argb(90,80,80,80));
        WindowManager.LayoutParams hp=new WindowManager.LayoutParams(110,110,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
        hp.gravity=Gravity.TOP|Gravity.START; hp.x=0; hp.y=500;
        handle.setOnTouchListener(new View.OnTouchListener(){
            float sx,sy; int ox,oy; boolean moved;
            public boolean onTouch(View v,MotionEvent e){
                if(e.getAction()==MotionEvent.ACTION_DOWN){ sx=e.getRawX(); sy=e.getRawY(); ox=hp.x; oy=hp.y; moved=false; }
                else if(e.getAction()==MotionEvent.ACTION_MOVE){
                    int dx=(int)(e.getRawX()-sx), dy=(int)(e.getRawY()-sy);
                    if(Math.abs(dx)+Math.abs(dy)>20) moved=true;
                    hp.x=ox+dx; hp.y=oy+dy; wm.updateViewLayout(handle,hp);
                } else if(e.getAction()==MotionEvent.ACTION_UP && !moved){
                    long now=System.currentTimeMillis();
                    if(now-lastTap<350){ hidden=!hidden; overlay.setVisibility(hidden?View.GONE:View.VISIBLE); }
                    lastTap=now;
                }
                return true;
            }
        });
        wm.addView(handle,hp);
    }
    public void onDestroy(){
        if(wm!=null){ if(overlay!=null) wm.removeView(overlay); if(handle!=null) wm.removeView(handle); }
        super.onDestroy();
    }
}
