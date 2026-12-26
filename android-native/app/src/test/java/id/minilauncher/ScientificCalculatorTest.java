package id.minilauncher;

import org.junit.Test;
import static org.junit.Assert.*;

public final class ScientificCalculatorTest {
    @Test public void arithmeticAndPrecedence(){
        assertEquals(14,ScientificCalculator.evaluate("2+3*4",true),1e-10);
        assertEquals(-4,ScientificCalculator.evaluate("-2^2",true),1e-10);
        assertEquals(512,ScientificCalculator.evaluate("2^3^2",true),1e-10);
        assertEquals(0.25,ScientificCalculator.evaluate("2^-2",true),1e-10);
        assertEquals(0.001,ScientificCalculator.evaluate("1e-3",true),1e-10);
    }
    @Test public void scientificFunctionsUseSelectedAngleMode(){
        assertEquals(1,ScientificCalculator.evaluate("sin(90)",true),1e-10);
        assertEquals(1,ScientificCalculator.evaluate("sin(π/2)",false),1e-10);
        assertEquals(60,ScientificCalculator.evaluate("acos(0.5)",true),1e-10);
        assertEquals(5,ScientificCalculator.evaluate("sqrt(9)+log(100)",true),1e-10);
    }
    @Test public void rejectsInvalidInputs(){
        for(String s:new String[]{"1/0","sqrt(-1)","sin(","1+", "foo(1)", "2..1"}){
            try {ScientificCalculator.evaluate(s,true);fail(s);}catch(IllegalArgumentException expected){}
        }
    }
}
