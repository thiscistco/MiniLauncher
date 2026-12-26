package id.minilauncher;

/** Bounded numeric complex arithmetic and 2D inequality testing. */
final class SchoolPlane {
    private static double checked(double v){if(!Double.isFinite(v)||Math.abs(v)>1e100)throw new IllegalArgumentException("Gunakan angka hingga 1e100.");return v;}
    private static double finite(double v){if(!Double.isFinite(v))throw new IllegalArgumentException("Hasil di luar rentang.");return v;}
    static final class Complex {double[] sum,difference,product,quotient;double modulus;Double argument;}
    static Complex complex(double a,double b,double c,double d){
        checked(a);checked(b);checked(c);checked(d);Complex z=new Complex();z.sum=new double[]{a+c,b+d};z.difference=new double[]{a-c,b-d};z.product=new double[]{finite(a*c-b*d),finite(a*d+b*c)};
        if(c!=0||d!=0){double real,imag;if(Math.abs(c)>=Math.abs(d)){double ratio=d/c,denom=c+d*ratio;real=(a+b*ratio)/denom;imag=(b-a*ratio)/denom;}else{double ratio=c/d,denom=d+c*ratio;real=(a*ratio+b)/denom;imag=(b*ratio-a)/denom;}z.quotient=new double[]{finite(real),finite(imag)};}
        z.modulus=Math.hypot(a,b);if(a!=0||b!=0)z.argument=Math.toDegrees(Math.atan2(b,a));return z;
    }
    static final class Inequality {final double a,b,c;final String op;Inequality(double a,double b,String op,double c){this.a=a;this.b=b;this.op=op;this.c=c;}}
    private static double number(String s){double[] values=SchoolMath.parseNumbers(s);if(values.length!=1)throw new IllegalArgumentException("Setiap koefisien harus satu angka.");return values[0];}
    static Inequality[] parse(String text){
        if(text==null||text.trim().isEmpty())throw new IllegalArgumentException("Masukkan pertidaksamaan.");String[] rows=text.trim().split("[;\\n]+");if(rows.length>8)throw new IllegalArgumentException("Maksimal 8 pertidaksamaan.");Inequality[] out=new Inequality[rows.length];
        for(int i=0;i<rows.length;i++){String[] parts=rows[i].split(",",-1);if(parts.length!=4)throw new IllegalArgumentException("Gunakan a,b,operator,c untuk setiap baris.");String op=parts[2].trim().replace("≤","<=").replace("≥",">=");if(!op.equals("<")&&!op.equals("<=")&&!op.equals(">")&&!op.equals(">="))throw new IllegalArgumentException("Operator harus <, ≤, >, atau ≥.");out[i]=new Inequality(number(parts[0].trim()),number(parts[1].trim()),op,number(parts[3].trim()));}return out;
    }
    static boolean contains(Inequality[] constraints,double x,double y){
        checked(x);checked(y);if(constraints==null||constraints.length==0||constraints.length>8)throw new IllegalArgumentException("Masukkan 1–8 pertidaksamaan.");
        for(Inequality q:constraints){double v=finite(q.a*x+q.b*y);boolean ok;switch(q.op){case "<":ok=v<q.c;break;case "<=":ok=v<=q.c;break;case ">":ok=v>q.c;break;case ">=":ok=v>=q.c;break;default:throw new IllegalArgumentException("Operator tidak valid.");}if(!ok)return false;}return true;
    }
    private SchoolPlane(){}
}
