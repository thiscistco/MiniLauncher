package id.minilauncher;

import java.util.Locale;

/** Bounded arithmetic parser; never evaluates code or accesses platform services. */
final class ScientificCalculator {
    private final String input;
    private final boolean degrees;
    private int position,depth;
    private ScientificCalculator(String input,boolean degrees){this.input=input;this.degrees=degrees;}
    static double evaluate(String expression,boolean degrees){
        if(expression==null || expression.length()>256)throw new IllegalArgumentException("Ekspresi terlalu panjang");
        ScientificCalculator p=new ScientificCalculator(expression,degrees);
        double value=p.expression();p.skip();
        if(p.position!=p.input.length() || !Double.isFinite(value))throw new IllegalArgumentException("Ekspresi tidak valid");
        return value;
    }
    private void skip(){while(position<input.length() && Character.isWhitespace(input.charAt(position)))position++;}
    private boolean take(char ch){skip();if(position<input.length() && input.charAt(position)==ch){position++;return true;}return false;}
    private double expression(){
        double value=product();
        for(;;){if(take('+'))value+=product();else if(take('-'))value-=product();else return value;}
    }
    private double product(){
        double value=unary();
        for(;;){if(take('*')||take('×'))value*=unary();else if(take('/')||take('÷'))value/=unary();else return value;}
    }
    private double unary(){if(take('+'))return unary();if(take('-'))return -unary();return power();}
    private double power(){double value=primary();if(take('^'))value=Math.pow(value,unary());return value;}
    private double primary(){
        if(++depth>64)throw new IllegalArgumentException("Ekspresi terlalu dalam");
        try {
            skip();if(take('(')){double value=expression();if(!take(')'))throw new IllegalArgumentException("Kurung belum ditutup");return value;}
            int start=position;
            while(position<input.length() && (Character.isDigit(input.charAt(position))||input.charAt(position)=='.'))position++;
            if(position>start){
                if(position<input.length() && (input.charAt(position)=='e'||input.charAt(position)=='E')){
                    int exponent=position, next=position+1;
                    if(next<input.length() && (input.charAt(next)=='+'||input.charAt(next)=='-'))next++;
                    int digits=next;while(next<input.length() && Character.isDigit(input.charAt(next)))next++;
                    if(next>digits)position=next;else position=exponent;
                }
                try{return Double.parseDouble(input.substring(start,position));}catch(NumberFormatException e){throw new IllegalArgumentException("Angka tidak valid");}
            }
            while(position<input.length() && (Character.isLetter(input.charAt(position))||input.charAt(position)=='π'))position++;
            if(position==start)throw new IllegalArgumentException("Angka diperlukan");
            String name=input.substring(start,position).toLowerCase(Locale.ROOT);
            if(name.equals("pi")||name.equals("π"))return Math.PI;
            if(name.equals("e"))return Math.E;
            if(!take('('))throw new IllegalArgumentException("Gunakan kurung untuk fungsi");
            double value=expression();if(!take(')'))throw new IllegalArgumentException("Kurung belum ditutup");
            switch(name){
                case "sin":return Math.sin(degrees?Math.toRadians(value):value);
                case "cos":return Math.cos(degrees?Math.toRadians(value):value);
                case "tan":return Math.tan(degrees?Math.toRadians(value):value);
                case "asin":return degrees?Math.toDegrees(Math.asin(value)):Math.asin(value);
                case "acos":return degrees?Math.toDegrees(Math.acos(value)):Math.acos(value);
                case "atan":return degrees?Math.toDegrees(Math.atan(value)):Math.atan(value);
                case "sqrt":return Math.sqrt(value);
                case "ln":return Math.log(value);
                case "log":return Math.log10(value);
                case "abs":return Math.abs(value);
                default:throw new IllegalArgumentException("Fungsi tidak dikenal");
            }
        } finally {depth--;}
    }
}
