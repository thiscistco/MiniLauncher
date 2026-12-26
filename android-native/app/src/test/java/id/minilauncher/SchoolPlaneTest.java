package id.minilauncher;
import org.junit.Test;
import static org.junit.Assert.*;
public final class SchoolPlaneTest {
    @Test public void complexArithmetic(){SchoolPlane.Complex z=SchoolPlane.complex(3,4,1,-2);assertArrayEquals(new double[]{4,2},z.sum,1e-9);assertArrayEquals(new double[]{11,-2},z.product,1e-9);assertArrayEquals(new double[]{-1,2},z.quotient,1e-9);assertEquals(5,z.modulus,1e-9);assertNull(SchoolPlane.complex(0,0,0,0).argument);assertNull(SchoolPlane.complex(1,2,0,0).quotient);assertArrayEquals(new double[]{1,0},SchoolPlane.complex(1e-300,1e-300,1e-300,1e-300).quotient,1e-9);}
    @Test public void inequalityBoundaries(){SchoolPlane.Inequality[] c=SchoolPlane.parse("1,1,<=,4;1,0,>=,0;0,1,>,0");assertTrue(SchoolPlane.contains(c,1,1));assertFalse(SchoolPlane.contains(c,1,0));assertFalse(SchoolPlane.contains(c,3,2));}
    @Test(expected=IllegalArgumentException.class) public void invalidOperator(){SchoolPlane.parse("1,1,=,2");}
}
