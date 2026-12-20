package id.minilauncher;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.MotionEvent;
import android.view.View;

import java.text.DateFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/** Native binder drawing. This is still a WIP and does not claim visual parity. */
final class BinderView extends View {
    private static final float W = 960f, H = 600f;
    private static final float CX = 11.55f, CY = 11.05f, GX = 42f, GY = 95f;
    private static final int INK = 0xff1b1b1b, RED = 0xffa04949, PAPER = 0xfff2f2f2;
    private static final Locale ID = new Locale("id", "ID");
    private static final String[] WEEK = {"Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"};
    private static final String[] TABS = {"Absen", "Jurnal", "Nilai", "Materi", "Soal"};
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Typeface hand;
    private final Calendar shown = Calendar.getInstance();
    private final RectF[] tabBounds = new RectF[TABS.length];
    private int selectedTab = -1;
    private String popupText;
    private RectF popupBounds;

    BinderView(Context context) {
        super(context);
        hand = Typeface.createFromAsset(context.getAssets(), "fonts/JustAnotherHand-Regular.ttf");
        shown.set(Calendar.DAY_OF_MONTH, 1);
        setContentDescription("Pratinjau native binder dalam pengembangan");
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
    }

    private void fill(Canvas c, float l, float t, float r, float b, int color) {
        paint.setStyle(Paint.Style.FILL); paint.setColor(color); c.drawRect(l, t, r, b, paint);
    }
    private void line(Canvas c, float x1, float y1, float x2, float y2, int color, float width) {
        paint.setStyle(Paint.Style.STROKE); paint.setColor(color); paint.setStrokeWidth(width);
        c.drawLine(x1, y1, x2, y2, paint);
    }
    private void border(Canvas c, float l, float t, float r, float b, int color, float width) {
        paint.setStyle(Paint.Style.STROKE); paint.setColor(color); paint.setStrokeWidth(width);
        c.drawRect(l, t, r, b, paint);
    }
    private void text(Canvas c, String value, float x, float midY, float size, int color,
                      boolean bold, Paint.Align align) {
        paint.setStyle(Paint.Style.FILL); paint.setColor(color); paint.setTypeface(hand);
        paint.setFakeBoldText(bold); paint.setTextSize(size); paint.setTextAlign(align);
        Paint.FontMetrics fm = paint.getFontMetrics();
        c.drawText(value, x, midY - (fm.ascent + fm.descent)/2f, paint);
        paint.setFakeBoldText(false); paint.setTextAlign(Paint.Align.LEFT);
    }
    private void grid(Canvas c, float left) {
        for (int i=0; i<=36; i++) line(c, left+i*CX, GY, left+i*CX, GY+40*CY,
                0x40808080, i==0 || i==36 ? 1f : .5f);
        for (int i=0; i<=40; i++) line(c, left, GY+i*CY, left+36*CX, GY+i*CY,
                0x40808080, i==0 || i==40 ? 1f : .5f);
    }
    private void raised(Canvas c, float l, float t, float r, float b) {
        float d=1.5f;
        c.save();
        Path strip=new Path(); strip.moveTo(r,t); strip.lineTo(r+d,t+d);
        strip.lineTo(r+d,b+d); strip.lineTo(l+d,b+d); strip.lineTo(l,b);
        strip.lineTo(r,b); strip.close(); c.clipPath(strip);
        for (float x=l-(b-t); x<r+d; x+=1.42f)
            line(c,x,b+d,x+(b-t)+d,t,INK,.5f);
        c.restore();
        line(c,r,t,r+d,t+d,INK,.5f); line(c,r+d,t+d,r+d,b+d,INK,.5f);
        line(c,r+d,b+d,l+d,b+d,INK,.5f); line(c,l+d,b+d,l,b,INK,.5f);
        border(c,l,t,r,b,INK,1f);
    }
    private void header(Canvas c, Calendar now) {
        float x=GX, y=48f;
        fill(c,x,y,x+CX,y+2*CY,INK);
        text(c,"Waktu",x+1.5f*CX,y+.55f*CY,11,INK,false,Paint.Align.LEFT);
        text(c,":",x+6*CX,y+.55f*CY,11,INK,true,Paint.Align.CENTER);
        text(c,new SimpleDateFormat("HH.mm",ID).format(now.getTime()),x+7*CX,y+.55f*CY,13,INK,true,Paint.Align.LEFT);
        line(c,x+CX,y+CY,x+22*CX,y+CY,INK,.8f);
        text(c,"Hari/Tanggal",x+1.5f*CX,y+1.55f*CY,11,INK,false,Paint.Align.LEFT);
        text(c,":",x+6*CX,y+1.55f*CY,11,INK,true,Paint.Align.CENTER);
        text(c,new SimpleDateFormat("EEEE, d MMMM",ID).format(now.getTime()),x+7*CX,y+1.55f*CY,13,INK,true,Paint.Align.LEFT);
        line(c,x+CX,y+2*CY,x+22*CX,y+2*CY,INK,.8f);
        float box=x+23*CX;
        text(c,"CATATAN",box,y-3,8,INK,false,Paint.Align.LEFT);
        border(c,box,y+CY*.15f,x+35*CX,y+2*CY,INK,1f);
        text(c,selectedTab<0 ? "Beranda" : TABS[selectedTab],(box+x+35*CX)/2,y+CY,12,INK,false,Paint.Align.CENTER);
        float status=GX+36*CX+6*CX;
        text(c,"STATUS",status+27*CX,y-3,8,INK,false,Paint.Align.LEFT);
        border(c,status+27*CX,y+CY*.15f,status+35*CX,y+2*CY,INK,1f);
        // Actual device status indicators still need to be implemented.
        text(c,"—",status+31*CX,y+CY,11,INK,false,Paint.Align.CENTER);
    }
    private void rings(Canvas c) {
        for (int i=0;i<14;i++) {
            float y=55+i*36.5f;
            paint.setColor(0xff3d5044); paint.setStyle(Paint.Style.FILL);
            c.drawCircle(466,y,3.3f,paint); c.drawCircle(494,y,3.3f,paint);
            line(c,466,y,494,y,0xff536d5b,3.4f);
            line(c,468,y-.8f,492,y-.8f,0xffb0c1b3,.7f);
        }
    }
    private void tabs(Canvas c) {
        float top=55f, h=90f, overlap=5f;
        for(int i=0;i<TABS.length;i++) {
            float y=top+i*(h-overlap), x=i<=selectedTab?0:930;
            tabBounds[i]=new RectF(x,y,x+30,y+h);
        }
        // Upper tab is in front on the right, lower tab in front on the left.
        for(int i=TABS.length-1;i>=0;i--) if(i>selectedTab) tab(c,i,false);
        for(int i=0;i<=selectedTab;i++) tab(c,i,true);
        float y=top+TABS.length*(h-overlap);
        fill(c,930,y,960,y+24,PAPER); border(c,930,y,960,y+24,0xff777777,.8f);
        text(c,"+",945,y+12,17,INK,false,Paint.Align.CENTER);
    }
    private void tab(Canvas c,int i,boolean left) {
        RectF r=tabBounds[i]; paint.setColor(PAPER); paint.setStyle(Paint.Style.FILL);
        c.drawRoundRect(r,6,6,paint); paint.setColor(0xff777777); paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(.8f); c.drawRoundRect(r,6,6,paint);
        c.save(); c.rotate(left ? -90 : 90,r.centerX(),r.centerY());
        text(c,TABS[i],r.centerX(),r.centerY(),13,INK,false,Paint.Align.CENTER); c.restore();
    }
    private void clock(Canvas c,Calendar now) {
        float x=GX+CX,y=GY+3*CY,w=21*CX,h=2*CY;
        text(c,"Jam",x+3,y-CY,18,INK,true,Paint.Align.LEFT); raised(c,x,y,x+w,y+h);
        for(int i=1;i<7;i++) line(c,x+i*3*CX,y,x+i*3*CX,y+h,INK,1);
        String[] v={String.format(ID,"%02d",now.get(Calendar.HOUR_OF_DAY)),String.format(ID,"%02d",now.get(Calendar.MINUTE)),String.format(ID,"%02d",now.get(Calendar.SECOND)),"","◷","⌛","◴"};
        for(int i=0;i<7;i++) text(c,v[i],x+(i*3+1.5f)*CX,y+CY,15,INK,true,Paint.Align.CENTER);
    }
    private String holiday(Calendar d) {
        int m=d.get(Calendar.MONTH)+1, day=d.get(Calendar.DAY_OF_MONTH);
        if(m==1&&day==1)return "Tahun Baru";
        if(m==5&&day==1)return "Hari Buruh";
        if(m==6&&day==1)return "Hari Lahir Pancasila";
        if(m==8&&day==17)return "Hari Kemerdekaan";
        if(m==12&&day==25)return "Hari Raya Natal";
        return null;
    }
    private Calendar firstCalendarDate() {
        Calendar first=(Calendar)shown.clone(); first.set(Calendar.DAY_OF_MONTH,1);
        int offset=(first.get(Calendar.DAY_OF_WEEK)+5)%7; first.add(Calendar.DAY_OF_MONTH,-offset); return first;
    }
    private void calendar(Canvas c, Calendar now) {
        float x=GX+CX, head=GY+6*CY, y=GY+8*CY, w=21*CX, row=2*CY;
        text(c,"Kalender",x+3,head+CY,18,INK,true,Paint.Align.LEFT);
        text(c,"‹",x+6*CX,head+CY,20,INK,true,Paint.Align.CENTER);
        text(c,"•",x+8*CX,head+CY,14,INK,true,Paint.Align.CENTER);
        text(c,"›",x+10*CX,head+CY,20,INK,true,Paint.Align.CENTER);
        String month=new DateFormatSymbols(ID).getMonths()[shown.get(Calendar.MONTH)];
        if(!month.isEmpty()) month=month.substring(0,1).toUpperCase(ID)+month.substring(1);
        text(c,month+" "+shown.get(Calendar.YEAR),x+w-3,head+CY,17,INK,true,Paint.Align.RIGHT);
        raised(c,x,y,x+w,y+7*row);
        for(int i=1;i<7;i++)line(c,x+i*3*CX,y,x+i*3*CX,y+7*row,INK,1);
        for(int i=1;i<7;i++)line(c,x,y+i*row,x+w,y+i*row,INK,1);
        for(int i=0;i<7;i++) text(c,WEEK[i],x+(i*3+1.5f)*CX,y+CY,15,i>=5?RED:INK,true,Paint.Align.CENTER);
        Calendar d=firstCalendarDate();
        for(int i=0;i<42;i++) {
            int col=i%7, rowIndex=i/7;
            float lx=x+col*3*CX,ty=y+(rowIndex+1)*row;
            boolean outside=d.get(Calendar.MONTH)!=shown.get(Calendar.MONTH), isHoliday=holiday(d)!=null;
            int color=outside?0x661b1b1b:(col>=5 || isHoliday ? RED : INK);
            boolean today=now.get(Calendar.YEAR)==d.get(Calendar.YEAR)&&now.get(Calendar.DAY_OF_YEAR)==d.get(Calendar.DAY_OF_YEAR);
            if(isHoliday) {
                text(c,Integer.toString(d.get(Calendar.DAY_OF_MONTH)),lx+.5f*CX,ty+.5f*CY,9,color,true,Paint.Align.CENTER);
                text(c,"✝",lx+1.5f*CX,ty+CY,15,color,true,Paint.Align.CENTER);
            } else text(c,Integer.toString(d.get(Calendar.DAY_OF_MONTH)),lx+1.5f*CX,ty+CY,12,color,false,Paint.Align.CENTER);
            if(today) {
                paint.setStyle(Paint.Style.STROKE);paint.setColor(color);paint.setStrokeWidth(.6f);
                c.drawCircle(lx+(isHoliday?.5f:1.5f)*CX,ty+(isHoliday?.5f:1f)*CY,5,paint);
            }
            d.add(Calendar.DAY_OF_MONTH,1);
        }
        float sy=GY+37*CY; raised(c,x,sy,x+w,sy+2*CY);
        paint.setColor(INK);paint.setStrokeWidth(1.2f);paint.setStyle(Paint.Style.STROKE);
        c.drawCircle(x+CX,sy+CY-1,4,paint);c.drawLine(x+CX+3,sy+CY+2,x+CX+6,sy+CY+5,paint);
        if(popupText!=null && popupBounds!=null) {
            fill(c,popupBounds.left,popupBounds.top,popupBounds.right,popupBounds.bottom,PAPER);
            border(c,popupBounds.left,popupBounds.top,popupBounds.right,popupBounds.bottom,INK,1);
            text(c,popupText,popupBounds.left+4,popupBounds.centerY(),12,RED,false,Paint.Align.LEFT);
            text(c,"×",popupBounds.right-5,popupBounds.centerY(),14,RED,false,Paint.Align.CENTER);
        }
    }
    private void weather(Canvas c) {
        float x=GX+23*CX,y=GY+3*CY,w=12*CX, row=2*CY;
        text(c,"Cuaca",x+3,y-CY,18,INK,true,Paint.Align.LEFT);
        float main=9*CY, end=y+main+10*CY;
        raised(c,x,y,x+w,end);
        line(c,x,y+main,x+w,y+main,INK,1);
        text(c,"↻",x+w-CX,y+CY,15,INK,false,Paint.Align.CENTER);
        text(c,"—",x+w/2,y+3*CY,24,INK,false,Paint.Align.CENTER);
        text(c,"Cuaca belum tersedia",x+w/2,y+5.4f*CY,12,INK,false,Paint.Align.CENTER);
        text(c,"Rembang - Jawa Tengah",x+w/2,y+6.7f*CY,12,INK,false,Paint.Align.CENTER);
        for(int r=0;r<2;r++) {
            float yy=y+main+r*row;
            if(r>0)line(c,x,yy,x+w,yy,INK,1);
            for(int col=1;col<3;col++)line(c,x+col*4*CX,yy,x+col*4*CX,yy+row,INK,1);
            for(int col=0;col<3;col++) {
                text(c,"--.--",x+(col*4+1)*CX,yy+CY,11,INK,false,Paint.Align.CENTER);
                text(c,"—",x+(col*4+3)*CX,yy+CY,12,INK,false,Paint.Align.CENTER);
            }
        }
        String[] labels={"Hari ini","Besok","Lusa"};
        for(int r=0;r<3;r++) {
            float yy=y+main+4*CY+r*row;
            line(c,x,yy,x+w,yy,INK,1);
            text(c,labels[r],x+2*CX,yy+CY,12,INK,false,Paint.Align.CENTER);
            text(c,"—",x+6*CX,yy+CY,12,INK,false,Paint.Align.CENTER);
            text(c,"—",x+10*CX,yy+CY,12,INK,false,Paint.Align.CENTER);
        }
    }
    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas); canvas.save(); canvas.scale(getWidth()/W,getHeight()/H);
        fill(canvas,0,0,W,H,0xff385642);
        paint.setColor(PAPER);paint.setStyle(Paint.Style.FILL);
        canvas.drawRoundRect(new RectF(18,25,942,575),15,15,paint);
        line(canvas,480,25,480,575,0xffcccccc,1);
        grid(canvas,GX); grid(canvas,502);
        Calendar now=Calendar.getInstance(); header(canvas,now);
        if(selectedTab<0) {clock(canvas,now);weather(canvas);calendar(canvas,now);}
        text(canvas,"01",GX,555,9,INK,false,Paint.Align.LEFT);
        text(canvas,"02",502+35*CX,555,9,INK,false,Paint.Align.RIGHT);
        tabs(canvas);rings(canvas);canvas.restore();
        postInvalidateDelayed(1000);
    }
    @Override public boolean onTouchEvent(MotionEvent event) {
        if(event.getAction()!=MotionEvent.ACTION_UP) return true;
        float x=event.getX()*W/getWidth(), y=event.getY()*H/getHeight();
        for(int i=0;i<TABS.length;i++) if(tabBounds[i]!=null && tabBounds[i].contains(x,y)) {
            selectedTab=i<=selectedTab?i-1:i; popupText=null; invalidate(); performClick(); return true;
        }
        if(selectedTab<0) {
            float left=GX+CX, head=GY+6*CY, top=GY+8*CY;
            if(popupBounds!=null && popupText!=null && popupBounds.contains(x,y)) {popupText=null;invalidate();return true;}
            if(y>=head&&y<head+2*CY && x>=left+5*CX&&x<left+11*CX) {
                if(x<left+7*CX)shown.add(Calendar.MONTH,-1);
                else if(x<left+9*CX){shown.setTimeInMillis(System.currentTimeMillis());shown.set(Calendar.DAY_OF_MONTH,1);}
                else shown.add(Calendar.MONTH,1);
                popupText=null; invalidate();performClick();return true;
            }
            if(x>=left&&x<left+21*CX&&y>=top+2*CY&&y<top+14*CY) {
                int col=(int)((x-left)/(3*CX)), row=(int)((y-top-2*CY)/(2*CY));
                Calendar d=firstCalendarDate();d.add(Calendar.DAY_OF_MONTH,row*7+col);
                String name=holiday(d);
                if(name!=null){float px=col<4?left+col*3*CX:left+(col-3)*3*CX;float py=top+(row+1)*2*CY;popupBounds=new RectF(px,py,px+12*CX,py+2*CY);popupText=d.get(Calendar.DAY_OF_MONTH)+". "+name;}else popupText=null;
                invalidate(); performClick(); return true;
            }
        }
        performClick();return true;
    }
    @Override public boolean performClick(){super.performClick();return true;}
}
