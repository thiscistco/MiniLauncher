package id.minilauncher;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

/** Small hand-drawn controls with accessible names. */
final class NoteIconButton extends View {
    private final String icon;private boolean selected;private float iconScale=1f;private boolean recording;
    NoteIconButton(Context c,String icon,String description){super(c);this.icon=icon;setContentDescription(description);setClickable(true);setFocusable(true);}
    void setRecording(boolean value){recording=value;setContentDescription(value?"Hentikan rekaman":"Suara dan dikte");invalidate();}
    void setIconScale(float scale){iconScale=scale;invalidate();}
    void setSelectedIcon(boolean value){selected=value;invalidate();}
    @Override protected void onDraw(Canvas canvas){
        super.onDraw(canvas);float w=getWidth(),h=getHeight(),s=Math.min(w,h)*iconScale/24f;canvas.save();canvas.translate((w-24*s)/2,(h-24*s)/2);canvas.scale(s,s);
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setColor(0xff1b1b1b);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.6f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
        if(recording){p.setStyle(Paint.Style.FILL);p.setColor(((android.os.SystemClock.uptimeMillis()/450)%2)==0?0xffb32f35:0x55b32f35);canvas.drawCircle(12,12,7,p);canvas.restore();postInvalidateDelayed(200);return;}
        if(selected){p.setColor(0xffcccccc);p.setStyle(Paint.Style.FILL);canvas.drawRect(1,1,23,23,p);p.setStyle(Paint.Style.STROKE);p.setColor(0xff1b1b1b);}
        android.graphics.Path path=new android.graphics.Path();
        switch(icon){
            case "share":path.moveTo(7,11);path.lineTo(17,6);path.moveTo(7,13);path.lineTo(17,18);path.addCircle(5,12,2,android.graphics.Path.Direction.CW);path.addCircle(19,5,2,android.graphics.Path.Direction.CW);path.addCircle(19,19,2,android.graphics.Path.Direction.CW);break;
            case "print":path.moveTo(6,8);path.lineTo(6,4);path.lineTo(18,4);path.lineTo(18,8);path.moveTo(6,17);path.lineTo(4,17);path.lineTo(4,8);path.lineTo(20,8);path.lineTo(20,17);path.lineTo(18,17);path.moveTo(6,13);path.lineTo(18,13);path.lineTo(18,20);path.lineTo(6,20);path.close();path.moveTo(17,10);path.lineTo(18,10);break;
            case "speaker":path.moveTo(4,9);path.lineTo(8,9);path.lineTo(13,5);path.lineTo(13,19);path.lineTo(8,15);path.lineTo(4,15);path.close();path.moveTo(16,9);path.cubicTo(19,11,19,13,16,15);path.moveTo(18,6);path.cubicTo(22,9,22,15,18,18);break;
            case "pencil":path.moveTo(5,18);path.lineTo(7,13);path.lineTo(16,4);path.lineTo(20,8);path.lineTo(11,17);path.close();path.moveTo(7,13);path.lineTo(11,17);break;
            case "mic":path.moveTo(12,4);path.cubicTo(9,4,9,6,9,8);path.lineTo(9,12);path.cubicTo(9,16,15,16,15,12);path.lineTo(15,8);path.cubicTo(15,6,15,4,12,4);path.moveTo(6,12);path.cubicTo(6,20,18,20,18,12);path.moveTo(12,18);path.lineTo(12,21);path.moveTo(9,21);path.lineTo(15,21);break;
            case "enter":path.moveTo(19,5);path.lineTo(19,12);path.cubicTo(19,15,17,16,14,16);path.lineTo(5,16);path.moveTo(9,12);path.lineTo(5,16);path.lineTo(9,20);break;
            case "send":path.moveTo(3,4);path.lineTo(21,12);path.lineTo(3,20);path.lineTo(6,13);path.lineTo(15,12);path.lineTo(6,11);path.close();break;
            case "undo":path.moveTo(8,7);path.lineTo(4,11);path.lineTo(8,15);path.moveTo(4,11);path.lineTo(14,11);path.cubicTo(21,11,21,19,15,19);break;
            case "trash":path.moveTo(5,7);path.lineTo(19,7);path.moveTo(9,5);path.lineTo(15,5);path.moveTo(7,7);path.lineTo(8,20);path.lineTo(16,20);path.lineTo(17,7);path.moveTo(10,10);path.lineTo(10,17);path.moveTo(14,10);path.lineTo(14,17);break;
            case "save":path.moveTo(5,4);path.lineTo(17,4);path.lineTo(20,7);path.lineTo(20,20);path.lineTo(5,20);path.close();path.moveTo(8,4);path.lineTo(8,10);path.lineTo(16,10);path.lineTo(16,4);path.moveTo(8,20);path.lineTo(8,14);path.lineTo(17,14);path.lineTo(17,20);break;
            case "note":path.moveTo(6,3);path.lineTo(18,3);path.lineTo(18,21);path.lineTo(6,21);path.close();path.moveTo(9,8);path.lineTo(15,8);path.moveTo(9,12);path.lineTo(15,12);path.moveTo(9,16);path.lineTo(14,16);break;
            case "todo":path.moveTo(4,6);path.lineTo(6,8);path.lineTo(9,4);path.moveTo(11,7);path.lineTo(20,7);path.moveTo(4,13);path.lineTo(6,15);path.lineTo(9,11);path.moveTo(11,14);path.lineTo(20,14);path.moveTo(11,19);path.lineTo(20,19);break;
        }
        canvas.drawPath(path,p);canvas.restore();
    }
}
