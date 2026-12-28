package id.minilauncher;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Floating attendance panel, always fitted to one of the two paper work areas. */
final class AttendanceWindow extends FrameLayout {
    private final FrameLayout parent;
    private final Runnable onMinimize,onClose;
    private final boolean rightOnly;
    private boolean closed,positioned;
    private final View.OnLayoutChangeListener parentLayout=(v,l,t,r,b,ol,ot,or,ob)->fitToWorkspace();
    AttendanceWindow(Context c,FrameLayout parent,View content,Runnable minimize,Runnable close){this(c,parent,content,minimize,close,"Buku absen",false);}
    AttendanceWindow(Context c,FrameLayout parent,View content,Runnable minimize,Runnable close,String name,boolean rightOnly){super(c);this.parent=parent;onMinimize=minimize;onClose=close;this.rightOnly=rightOnly;GradientDrawable bg=new GradientDrawable();bg.setColor(0xfff6f6f4);bg.setStroke(Math.max(1,dp(1)),0xff777777);setBackground(bg);setElevation(dp(5));
        LinearLayout column=new LinearLayout(c);column.setOrientation(LinearLayout.VERTICAL);addView(column,new LayoutParams(-1,-1));LinearLayout header=new LinearLayout(c);header.setGravity(Gravity.CENTER_VERTICAL);header.setBackgroundColor(0xffeaeae8);
        TextView title=new TextView(c);title.setText(name);title.setTextColor(0xff1b1b1b);title.setTypeface(LauncherFonts.load(c));title.setTextSize(18);title.setPadding(dp(5),0,0,0);title.setContentDescription("Geser "+name);header.addView(title,new LinearLayout.LayoutParams(0,-1,1));
        Button min=headerButton("−","Minimalkan "+name),exit=headerButton("×","Tutup "+name);header.addView(min,new LinearLayout.LayoutParams(dp(36),-1));header.addView(exit,new LinearLayout.LayoutParams(dp(36),-1));min.setOnClickListener(v->minimize());exit.setOnClickListener(v->dismiss());column.addView(header,new LinearLayout.LayoutParams(-1,dp(32)));column.addView(content,new LinearLayout.LayoutParams(-1,0,1));
        TextView grip=new TextView(c);grip.setText("◢");grip.setTextColor(Color.DKGRAY);grip.setGravity(Gravity.CENTER);grip.setContentDescription("Ubah ukuran "+name);addView(grip,new LayoutParams(dp(22),dp(22),Gravity.RIGHT|Gravity.BOTTOM));installDrag(title,false);installDrag(grip,true);parent.addOnLayoutChangeListener(parentLayout);
    }
    private int dp(float x){return Math.round(x*getResources().getDisplayMetrics().density);}
    private Button headerButton(String label,String desc){Button b=new Button(getContext());b.setText(label);b.setTypeface(LauncherFonts.load(getContext()));b.setTextSize(15);b.setAllCaps(false);b.setPadding(0,0,0,0);b.setMinWidth(0);b.setMinimumWidth(0);b.setMinHeight(0);b.setMinimumHeight(0);b.setBackgroundColor(Color.TRANSPARENT);b.setContentDescription(desc);return b;}
    private Rect workspace(boolean right){float sx=parent.getWidth()/960f,sy=parent.getHeight()/600f;int left=Math.round((right?506.1f:84f)*sx),top=Math.round(97.2f*sy);return new Rect(left,top,left+Math.max(1,(int)Math.floor(36*10.2f*sx)),top+Math.max(1,(int)Math.floor(45*9.5f*sy)));}
    private boolean rightFor(float center){if(rightOnly)return true;Rect a=workspace(false),b=workspace(true);return center>(a.right+b.left)/2f;}
    private static int clamp(int x,int min,int max){return Math.max(min,Math.min(max,x));}
    private void apply(int x,int y,int width,int height,Rect box){width=clamp(width,1,box.width());height=clamp(height,1,box.height());FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(width,height);p.leftMargin=clamp(x,box.left,box.right-width);p.topMargin=clamp(y,box.top,box.bottom-height);setLayoutParams(p);}
    void show(){if(closed)return;if(getParent()==null)parent.addView(this,new FrameLayout.LayoutParams(1,1));setVisibility(VISIBLE);bringToFront();fitToWorkspace();}
    void fitToWorkspace(){if(closed||parent.getWidth()==0||parent.getHeight()==0||getParent()==null)return;if(!positioned){Rect box=workspace(true);int w=Math.max(1,(int)(box.width()*.94f)),h=Math.max(1,(int)(box.height()*.94f));apply(box.left+(box.width()-w)/2,box.top+(box.height()-h)/2,w,h,box);positioned=true;return;}FrameLayout.LayoutParams p=(FrameLayout.LayoutParams)getLayoutParams();Rect box=workspace(rightFor(p.leftMargin+p.width/2f));apply(p.leftMargin,p.topMargin,p.width,p.height,box);}
    boolean isShowing(){return !closed&&getParent()!=null&&getVisibility()==VISIBLE;}
    void minimize(){if(closed)return;setVisibility(GONE);onMinimize.run();}
    void restore(){if(closed)return;setVisibility(VISIBLE);bringToFront();fitToWorkspace();}
    void dismiss(){if(closed)return;closed=true;parent.removeOnLayoutChangeListener(parentLayout);if(getParent() instanceof ViewGroup)((ViewGroup)getParent()).removeView(this);onClose.run();}
    Rect screenBounds(){int[] location=new int[2];getLocationOnScreen(location);return new Rect(location[0],location[1],location[0]+getWidth(),location[1]+getHeight());}
    private void installDrag(View target,boolean resize){final float[] start=new float[2];final int[] initial=new int[4];target.setOnTouchListener((v,e)->{if(e.getActionMasked()==MotionEvent.ACTION_DOWN){FrameLayout.LayoutParams p=(FrameLayout.LayoutParams)getLayoutParams();start[0]=e.getRawX();start[1]=e.getRawY();initial[0]=p.leftMargin;initial[1]=p.topMargin;initial[2]=p.width;initial[3]=p.height;return true;}if(e.getActionMasked()==MotionEvent.ACTION_MOVE){int dx=Math.round(e.getRawX()-start[0]),dy=Math.round(e.getRawY()-start[1]);if(resize){Rect box=workspace(rightFor(initial[0]+initial[2]/2f));int width=clamp(initial[2]+dx,Math.min(dp(140),box.right-initial[0]),box.right-initial[0]),height=clamp(initial[3]+dy,Math.min(dp(140),box.bottom-initial[1]),box.bottom-initial[1]);apply(initial[0],initial[1],width,height,box);}else{int x=initial[0]+dx,y=initial[1]+dy;Rect box=workspace(rightFor(x+initial[2]/2f));apply(x,y,initial[2],initial[3],box);}return true;}return e.getActionMasked()==MotionEvent.ACTION_UP||e.getActionMasked()==MotionEvent.ACTION_CANCEL;});}
}
