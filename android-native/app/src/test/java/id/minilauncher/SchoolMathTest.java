package id.minilauncher;
import org.junit.Test;
import static org.junit.Assert.*;
public final class SchoolMathTest {
    @Test public void statisticsAndQuartiles(){SchoolMath.Stats s=SchoolMath.statistics(SchoolMath.parseNumbers("1,2;2 3 4"));assertEquals(5,s.n);assertEquals(2.4,s.mean,1e-10);assertEquals(2,s.median,1e-10);assertEquals(1.5,s.q1,1e-10);assertEquals(3.5,s.q3,1e-10);assertEquals(1.04,s.populationVariance,1e-10);assertEquals(1,s.modes.size());assertEquals(2,s.modes.get(0),1e-10);assertNull(SchoolMath.statistics(new double[]{1}).sampleStd);}
    @Test public void equations(){SchoolMath.Equation q=SchoolMath.quadratic(1,-3,2);assertEquals("two",q.kind);assertEquals(1,q.roots[0],1e-10);assertEquals(2,q.roots[1],1e-10);assertEquals("linear",SchoolMath.quadratic(0,2,-4).kind);assertEquals("infinite",SchoolMath.quadratic(0,0,0).kind);q=SchoolMath.quadratic(1,0,1);assertEquals("complex",q.kind);assertEquals(1,q.imag,1e-10);}
    @Test(expected=IllegalArgumentException.class) public void rejectsInvalidData(){SchoolMath.parseNumbers("1,nope");}
}
