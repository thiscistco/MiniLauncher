package id.minilauncher;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;
@RunWith(AndroidJUnit4.class)
public final class AgendaLineWeightTest {
    @Test public void transparentPanelDoesNotCoverPageGrid(){Context c=ApplicationProvider.getApplicationContext();AgendaPanelBackground bg=new AgendaPanelBackground(c.getResources(),20,10,10,2,2,0x80808080,true);Bitmap image=Bitmap.createBitmap(100,100,Bitmap.Config.ARGB_8888);image.eraseColor(Color.TRANSPARENT);bg.setBounds(0,0,100,100);bg.draw(new Canvas(image));assertEquals(0,Color.alpha(image.getPixel(35,35)));assertTrue(Color.alpha(image.getPixel(0,35))>0);image.recycle();}
    @Test public void panelRulesAreThickerWithoutChangingWritingGuides(){
        assertEquals(1.5f,LinedAgendaDialog.panelStroke(10.2f),.001f);assertEquals(2f,LinedAgendaDialog.panelStroke(20.4f),.001f);
        Bitmap frame=Bitmap.createBitmap(80,80,Bitmap.Config.ARGB_8888);frame.eraseColor(Color.WHITE);Drawable border=LinedAgendaDialog.partialBorder(2f,true,true,true,true);border.setBounds(0,0,80,80);border.draw(new Canvas(frame));assertTrue(Color.red(frame.getPixel(0,40))<50);assertTrue(Color.red(frame.getPixel(1,40))<50);assertEquals(255,Color.red(frame.getPixel(3,40)));frame.recycle();
        Context c=ApplicationProvider.getApplicationContext();LinedAgendaView writing=new LinedAgendaView(c,"",2,10f,10f);writing.layout(0,0,80,80);Bitmap paper=Bitmap.createBitmap(80,80,Bitmap.Config.ARGB_8888);writing.draw(new Canvas(paper));int guide=Color.alpha(paper.getPixel(45,20));assertEquals("no panel background or vertical grid",0,Color.alpha(paper.getPixel(10,25)));assertEquals("no duplicate horizontal grid",0,Color.alpha(paper.getPixel(45,10)));assertEquals("empty space remains transparent",0,Color.alpha(paper.getPixel(45,25)));assertTrue("writing guide remains visible",guide>0);assertTrue("writing guide is still finer than panel border",guide<255);paper.recycle();writing.close();
    }
}
