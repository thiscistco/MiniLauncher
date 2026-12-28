package id.minilauncher;

import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

/** Square paper panel with a grid, gray heading and right/bottom pencil hatching. */
final class AgendaPanelBackground extends Drawable {
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float density, heading, gridX, gridY, outline,gridStroke;private final int gridColor;private final boolean transparent;
    AgendaPanelBackground(Resources resources,float headingDp){this(resources,headingDp,10.2f*resources.getDisplayMetrics().widthPixels/960f,9.5f*resources.getDisplayMetrics().heightPixels/600f);}
    AgendaPanelBackground(Resources resources,float headingDp,float gridX,float gridY){this(resources,headingDp,gridX,gridY,resources.getDisplayMetrics().density);}
    AgendaPanelBackground(Resources resources,float headingDp,float gridX,float gridY,float outline){this(resources,headingDp,gridX,gridY,outline,.5f*resources.getDisplayMetrics().density,0x40808080);}
    AgendaPanelBackground(Resources resources,float headingDp,float gridX,float gridY,float outline,float gridStroke,int gridColor){this(resources,headingDp,gridX,gridY,outline,gridStroke,gridColor,false);}
    AgendaPanelBackground(Resources resources,float headingDp,float gridX,float gridY,float outline,float gridStroke,int gridColor,boolean transparent){density=resources.getDisplayMetrics().density;heading=headingDp*density;this.gridX=Math.max(1,gridX);this.gridY=Math.max(1,gridY);this.outline=outline;this.gridStroke=gridStroke;this.gridColor=gridColor;this.transparent=transparent;}
    @Override public void draw(Canvas c){
        Rect b=getBounds();float left=b.left,top=b.top,right=b.right-2*density,bottom=b.bottom-2*density;
        if(!transparent){
        p.setStyle(Paint.Style.FILL);p.setColor(0xfff2f2f2);c.drawRect(left,top,right,bottom,p);
        p.setColor(0xffe4e4e4);c.drawRect(left,top,right,Math.min(bottom,top+heading),p);
        c.save();c.clipRect(left,top,right,bottom);p.setColor(gridColor);p.setStrokeWidth(gridStroke);
        for(float x=left;x<right;x+=gridX)c.drawLine(x,top,x,bottom,p);
        for(float y=top;y<bottom;y+=gridY)c.drawLine(left,y,right,y,p);c.restore();}

        p.setColor(Color.rgb(27,27,27));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(outline);
        c.drawRect(left+.5f*outline,top+.5f*outline,right-.5f*outline,bottom-.5f*outline,p);
        if(heading>0 && top+heading<bottom)c.drawLine(left,top+heading,right,top+heading,p);
        p.setStrokeWidth(.5f*density);
        for(float y=top;y<bottom;y+=2*density)c.drawLine(right,y,right+1.5f*density,Math.min(bottom+1.5f*density,y+1.5f*density),p);
        for(float x=left;x<right;x+=2*density)c.drawLine(x,bottom,Math.min(right+1.5f*density,x+1.5f*density),bottom+1.5f*density,p);
        c.drawLine(right+2*density,top+2*density,right+2*density,bottom+2*density,p);c.drawLine(left+2*density,bottom+2*density,right+2*density,bottom+2*density,p);
    }
    @Override public void setAlpha(int a){p.setAlpha(a);invalidateSelf();}
    @Override public void setColorFilter(android.graphics.ColorFilter filter){p.setColorFilter(filter);invalidateSelf();}
    @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}
