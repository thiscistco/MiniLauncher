package id.minilauncher;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;
import java.util.Locale;
import java.util.regex.Pattern;

/** A bounded plot of the calculator's arithmetic expression; no code evaluation. */
final class CalculatorGraph extends View {
    private static final Pattern VARIABLE=Pattern.compile("\\bx\\b",Pattern.CASE_INSENSITIVE);
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private String expression="";
    private boolean degrees=true;
    CalculatorGraph(Context context){super(context);setBackgroundColor(0xff242424);}
    boolean setFunction(String text,boolean useDegrees){
        expression=text;degrees=useDegrees;boolean valid=false;
        for(int i=0;i<=100;i++)try{ScientificCalculator.evaluate(substitute(-10+i*.2),degrees);valid=true;break;}catch(IllegalArgumentException ignored){}
        invalidate();return valid;
    }
    private String substitute(double x){return VARIABLE.matcher(expression).replaceAll("("+String.format(Locale.US,"%.9g",x)+")");}
    @Override protected void onDraw(Canvas canvas){
        super.onDraw(canvas);float w=getWidth(),h=getHeight();if(w<=0||h<=0)return;
        paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(1);paint.setColor(0xff777777);
        canvas.drawLine(0,h/2,w,h/2,paint);canvas.drawLine(w/2,0,w/2,h,paint);
        paint.setColor(0xfff4ae32);paint.setStrokeWidth(2);Path path=new Path();boolean penDown=false;float previous=0;
        for(int i=0;i<=150;i++){
            double value;try{value=ScientificCalculator.evaluate(substitute(-10+20.0*i/150),degrees);}catch(IllegalArgumentException e){penDown=false;continue;}
            float x=w*i/150f,y=(float)(h/2-value*h/20);
            if(!Float.isFinite(y)){penDown=false;continue;}
            if(!penDown||Math.abs(y-previous)>h*.8f)path.moveTo(x,y);else path.lineTo(x,y);penDown=true;previous=y;
        }
        canvas.drawPath(path,paint);
    }
}
