package id.minilauncher;

import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class StrikeTextViewTest {
    @Test public void strikeRemovesOnlyCharactersActuallyCrossed(){
        String text="ABCDE";TextPaint paint=new TextPaint();paint.setTextSize(36);
        Layout layout=StaticLayout.Builder.obtain(text,0,text.length(),paint,500).build();
        float left=layout.getPrimaryHorizontal(1)+2,right=layout.getPrimaryHorizontal(3)-2;
        float mid=(layout.getLineTop(0)+layout.getLineBottom(0))/2f;
        assertEquals("ADE",StrikeTextView.removeCrossed(text,layout,left,mid,right,mid));
        assertEquals("ADE",StrikeTextView.removeCrossed(text,layout,right,mid,left,mid));
        assertEquals(text,StrikeTextView.removeCrossed(text,layout,left,-20,right,-20));
    }
    @Test public void emojiIsNeverSplit(){
        String text="A😀B";TextPaint paint=new TextPaint();paint.setTextSize(36);
        Layout layout=StaticLayout.Builder.obtain(text,0,text.length(),paint,500).build();
        float left=layout.getPrimaryHorizontal(1)+1,right=layout.getPrimaryHorizontal(3)-1,mid=layout.getLineBottom(0)/2f;
        assertEquals("AB",StrikeTextView.removeCrossed(text,layout,left,mid,right,mid));
    }
}
