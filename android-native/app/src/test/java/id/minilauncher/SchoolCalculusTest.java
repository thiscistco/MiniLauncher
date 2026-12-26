package id.minilauncher;
import org.junit.Test;
import static org.junit.Assert.*;
public final class SchoolCalculusTest {
    @Test public void centralAndOneSidedEstimates(){SchoolCalculus.Slopes s=SchoolCalculus.derivative("x^2",2,1e-5,true);assertEquals(4,s.central,1e-7);s=SchoolCalculus.derivative("abs(x)",0,1e-5,true);assertNull(s.central);assertEquals(-1,s.left,1e-9);assertEquals(1,s.right,1e-9);assertArrayEquals(new double[]{-100,100},SchoolCalculus.oneSidedSamples("1/x",0,.01,true),1e-9);}
    @Test public void simpson(){assertEquals(9,SchoolCalculus.integral("x^2",0,3,100,true).estimate,1e-9);assertEquals(-2,SchoolCalculus.integral("x",2,0,100,true).estimate,1e-9);assertEquals(Math.PI/180,SchoolCalculus.derivative("sin(x)",0,1e-4,true).central,1e-7);}
    @Test(expected=IllegalArgumentException.class) public void undefinedSample(){SchoolCalculus.integral("1/x",-1,1,100,true);}
}
