package id.minilauncher;

import java.util.Locale;
import java.util.regex.Pattern;

/** Bounded numerical estimates, not symbolic differentiation or proof of a limit. */
final class SchoolCalculus {
    private static final Pattern X=Pattern.compile("\\bx\\b",Pattern.CASE_INSENSITIVE);
    private static void expression(String f){if(f==null||f.trim().isEmpty()||f.length()>120)throw new IllegalArgumentException("Masukkan fungsi hingga 120 karakter.");}
    private static double value(String f,double x,boolean degrees){
        if(!Double.isFinite(x)||Math.abs(x)>1e100)throw new IllegalArgumentException("Titik di luar rentang.");
        try{return ScientificCalculator.evaluate(X.matcher(f).replaceAll("("+String.format(Locale.US,"%.17g",x)+")"),degrees);}
        catch(IllegalArgumentException e){throw new IllegalArgumentException("Fungsi tidak terdefinisi atau tidak valid pada salah satu titik sampel.");}
    }
    static double[] oneSidedSamples(String f,double x,double h,boolean degrees){
        expression(f);if(!Double.isFinite(x)||Math.abs(x)>1e100||!Double.isFinite(h)||h<=0||h>1e100||x-h==x||x+h==x)throw new IllegalArgumentException("Gunakan x dan h > 0 yang dapat dibedakan pada ketelitian angka.");
        return new double[]{value(f,x-h,degrees),value(f,x+h,degrees)};
    }
    static final class Slopes {double left,right;Double central;}
    static Slopes derivative(String f,double x,double h,boolean degrees){
        double[] sides=oneSidedSamples(f,x,h,degrees);double center=value(f,x,degrees),left=(center-sides[0])/h,right=(sides[1]-center)/h,central=(sides[1]-sides[0])/(2*h);
        if(!Double.isFinite(left)||!Double.isFinite(right)||!Double.isFinite(central))throw new IllegalArgumentException("Hasil di luar rentang.");
        Slopes result=new Slopes();result.left=left;result.right=right;if(Math.abs(left-right)<=1e-3*Math.max(1,Math.max(Math.abs(left),Math.abs(right))))result.central=central;return result;
    }
    static final class Integral {double estimate,refinementDifference;}
    static Integral integral(String f,double a,double b,double count,boolean degrees){
        expression(f);if(!Double.isFinite(a)||!Double.isFinite(b)||Math.abs(a)>1e100||Math.abs(b)>1e100)throw new IllegalArgumentException("Batas di luar rentang.");
        if(!Double.isFinite(count)||count!=Math.rint(count)||count<4||count>1000||((int)count)%4!=0)throw new IllegalArgumentException("Jumlah subinterval harus kelipatan 4, dari 4 sampai 1000.");
        Integral out=new Integral();if(a==b){value(f,a,degrees);return out;}int n=(int)count;double finest=(b-a)/n;if(a+finest==a||b-finest==b)throw new IllegalArgumentException("Subinterval terlalu kecil untuk ketelitian angka.");
        double fine=simpson(f,a,b,n,degrees),coarse=simpson(f,a,b,n/2,degrees);out.estimate=fine;out.refinementDifference=Math.abs(fine-coarse);if(!Double.isFinite(out.refinementDifference))throw new IllegalArgumentException("Hasil di luar rentang.");return out;
    }
    private static double simpson(String f,double a,double b,int n,boolean degrees){
        double total=value(f,a,degrees)+value(f,b,degrees),step=(b-a)/n;
        for(int i=1;i<n;i++)total+=(i%2==0?2:4)*value(f,a+step*i,degrees);
        double result=total*step/3;if(!Double.isFinite(result))throw new IllegalArgumentException("Hasil di luar rentang.");return result;
    }
    private SchoolCalculus(){}
}
