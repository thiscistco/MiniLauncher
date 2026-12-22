package id.minilauncher;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.util.Arrays;
import java.util.List;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class InkEraserTest {
    private PageInkStore.Stroke stroke(int tool,float... coordinates){
        PageInkStore.Stroke s=new PageInkStore.Stroke(tool);
        for(int i=0;i<coordinates.length;i+=2)s.points.add(new PageInkStore.Point(coordinates[i],coordinates[i+1]));return s;
    }
    @Test public void cutsOnlyMiddleOfLongStrokeAndKeepsStyle() {
        List<PageInkStore.Stroke> out=InkEraser.erase(Arrays.asList(stroke(1,0,0,100,0)),50,0,4);
        assertEquals(2,out.size());assertEquals(1,out.get(0).tool);assertEquals(1,out.get(1).tool);
        assertEquals(0,out.get(0).points.get(0).x,.001f);assertEquals(45,out.get(0).points.get(1).x,.001f);
        assertEquals(55,out.get(1).points.get(0).x,.001f);assertEquals(100,out.get(1).points.get(1).x,.001f);
    }
    @Test public void leavesOtherStrokesUntouchedAndErasesDot() {
        PageInkStore.Stroke line=stroke(0,0,20,100,20),dot=stroke(0,50,0);
        List<PageInkStore.Stroke> out=InkEraser.erase(Arrays.asList(line,dot),50,0,4);
        assertEquals(1,out.size());assertEquals(20,out.get(0).points.get(0).y,.001f);
        assertEquals(100,out.get(0).points.get(1).x,.001f);
    }
    @Test public void coversLongPointerMovementsUsingSamples() {
        List<PageInkStore.Stroke> out=Arrays.asList(stroke(1,0,0,100,0));
        for(int x=25;x<=75;x+=3)out=InkEraser.erase(out,x,0,4);
        assertEquals(2,out.size());assertTrue(out.get(0).points.get(out.get(0).points.size()-1).x<25);
        assertTrue(out.get(1).points.get(0).x>70);
    }
}
