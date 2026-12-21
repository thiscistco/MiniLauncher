package id.minilauncher;

import org.junit.Test;
import static org.junit.Assert.*;

public final class PageCurlTest {
    @Test public void stationaryPageHasNoFold() {
        PageCurl curl=new PageCurl(480,550,450,200,450,200,18);
        assertEquals(4,curl.front.size());assertTrue(curl.back.isEmpty());
    }
    @Test public void reflectionKeepsCreaseAndFollowsPointer() {
        PageCurl curl=new PageCurl(480,550,450,200,50,200,18);
        PageCurl.Point crease=curl.reflect(new PageCurl.Point(250,100));
        assertEquals(250,crease.x,.001f);assertEquals(100,crease.y,.001f);
        PageCurl.Point pointer=curl.reflect(new PageCurl.Point(450,200));
        assertEquals(50,pointer.x,.001f);assertEquals(200,pointer.y,.001f);
        assertFalse(curl.front.isEmpty());assertFalse(curl.back.isEmpty());
    }
    @Test public void hingeConstraintKeepsSpineOnFront() {
        PageCurl curl=new PageCurl(480,550,450,200,-450,250,18);
        for(PageCurl.Point p:curl.back)assertTrue(p.x>0);
    }
    @Test public void punchedStripRemainsOnStationarySideForDiagonalPulls() {
        float height=501.6f,hinge=18f;
        for(float x:new float[]{440,200,0,-200,-440})for(float y:new float[]{0,80,250,500}) {
            PageCurl curl=new PageCurl(480,height,440,200,x,y,hinge);
            for(float py:new float[]{0,31.6f,200,499,height}) {
                // Entire punched hole (centre 14, radius 3.6) is kept on
                // the pinned side, including at extreme diagonal pulls.
                float signed=17.6f*curl.nx+py*curl.ny-curl.distance;
                assertTrue("punched strip crossed crease",signed<0);
            }
        }
    }
}
