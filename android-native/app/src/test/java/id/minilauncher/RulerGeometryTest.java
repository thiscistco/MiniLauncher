package id.minilauncher;

import org.junit.Test;
import static org.junit.Assert.*;

public final class RulerGeometryTest {
    @Test public void horizontalEdgeProjectsAndClamps() {
        RulerGeometry r=new RulerGeometry(700,300,0);
        float[] point=r.project(900,345,506,97,873,525);
        assertEquals(805,point[0],.001);assertEquals(288,point[1],.001);
        assertTrue(r.hit(700,300,0));assertFalse(r.hit(700,350,0));
    }
    @Test public void rotatedRulerClipsToPage() {
        RulerGeometry r=new RulerGeometry(700,500,(float)(Math.PI/2));
        float[] point=r.project(800,600,506,97,873,525);
        assertEquals(712,point[0],.001);assertEquals(525,point[1],.001);
    }
    @Test public void rulerOutsidePageHasNoDrawableEdge() {
        assertNull(new RulerGeometry(100,100,0).project(100,100,506,97,873,525));
    }
}
