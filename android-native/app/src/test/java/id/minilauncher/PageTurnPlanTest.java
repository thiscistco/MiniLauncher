package id.minilauncher;

import org.junit.Test;
import static org.junit.Assert.*;

public class PageTurnPlanTest {
    @Test public void forwardMovesTouchedAndUnturnedTabsAboveOnly() {
        PageTurnPlan plan=new PageTurnPlan(1,4,7);
        assertEquals(2,plan.first);assertEquals(4,plan.last);assertEquals(4,plan.destination);
        assertEquals(1,plan.side);assertEquals(1,plan.stationarySelection(1));assertFalse(plan.includes(1));assertTrue(plan.includes(2));
        assertTrue(plan.includes(4));assertFalse(plan.includes(5));
    }
    @Test public void backMovesTouchedAndTurnedTabsBelowOnly() {
        PageTurnPlan plan=new PageTurnPlan(5,2,7);
        assertEquals(2,plan.first);assertEquals(5,plan.last);assertEquals(1,plan.destination);
        assertEquals(-1,plan.side);assertEquals(1,plan.stationarySelection(5));assertFalse(plan.includes(1));assertTrue(plan.includes(2));
        assertTrue(plan.includes(5));assertFalse(plan.includes(6));
    }
    @Test public void firstAndLastTransitions() {
        PageTurnPlan home=new PageTurnPlan(0,0,5);
        assertEquals(-1,home.destination);assertEquals(-1,home.stationarySelection(0));assertTrue(home.includes(0));
        PageTurnPlan all=new PageTurnPlan(-1,4,5);
        assertEquals(0,all.first);assertEquals(4,all.last);assertEquals(-1,all.stationarySelection(-1));
    }
}
