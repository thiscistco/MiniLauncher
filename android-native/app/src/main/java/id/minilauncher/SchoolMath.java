package id.minilauncher;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/** Bounded numerical statistics and linear/quadratic equations. */
final class SchoolMath {
    private static final double LIMIT=1e100;
    private static double checked(double n){if(!Double.isFinite(n)||Math.abs(n)>LIMIT)throw new IllegalArgumentException("Gunakan angka hingga 1e100.");return n;}
    static double[] parseNumbers(String input){
        if(input==null||input.trim().isEmpty())throw new IllegalArgumentException("Masukkan data.");
        String[] parts=input.trim().split("[\\s,;]+");if(parts.length>500)throw new IllegalArgumentException("Maksimal 500 data.");double[] values=new double[parts.length];
        for(int i=0;i<parts.length;i++){
            if(!parts[i].matches("[+-]?(?:\\d+(?:\\.\\d*)?|\\.\\d+)(?:[eE][+-]?\\d+)?"))throw new IllegalArgumentException("Data tidak valid: "+parts[i]);
            try{values[i]=checked(Double.parseDouble(parts[i]));}catch(NumberFormatException e){throw new IllegalArgumentException("Data tidak valid.");}
        }
        return values;
    }
    static final class Stats {
        int n;double mean,median,q1,q3,min,max,populationVariance,populationStd;Double sampleStd;List<Double> modes=new ArrayList<>();
    }
    private static double median(double[] values,int start,int end){int n=end-start,m=start+n/2;return n%2==1?values[m]:values[m-1]/2+values[m]/2;}
    static Stats statistics(double[] input){
        if(input==null||input.length==0||input.length>500)throw new IllegalArgumentException("Masukkan 1–500 data.");
        double[] sorted=input.clone();for(double d:sorted)checked(d);Arrays.sort(sorted);int n=sorted.length;double mean=0,m2=0;
        TreeMap<Double,Integer> frequencies=new TreeMap<>();
        for(int i=0;i<n;i++){double d=sorted[i]-mean;mean+=d/(i+1);m2+=d*(sorted[i]-mean);double key=sorted[i]==0?0:sorted[i];frequencies.put(key,frequencies.containsKey(key)?frequencies.get(key)+1:1);}
        Stats s=new Stats();s.n=n;s.mean=mean;s.median=median(sorted,0,n);s.q1=n>1?median(sorted,0,n/2):sorted[0];s.q3=n>1?median(sorted,(n+1)/2,n):sorted[0];s.min=sorted[0];s.max=sorted[n-1];s.populationVariance=m2/n;s.populationStd=Math.sqrt(m2/n);s.sampleStd=n>1?Math.sqrt(m2/(n-1)):null;
        int max=0;for(int count:frequencies.values())max=Math.max(max,count);if(max>1)for(Map.Entry<Double,Integer> entry:frequencies.entrySet())if(entry.getValue()==max)s.modes.add(entry.getKey());return s;
    }
    static final class Equation {String kind;double[] roots;double real,imag;Equation(String k,double...r){kind=k;roots=r;}}
    private static double finite(double d){if(!Double.isFinite(d))throw new IllegalArgumentException("Hasil di luar rentang.");return d;}
    static Equation quadratic(double a,double b,double c){
        checked(a);checked(b);checked(c);
        if(a==0){if(b==0)return new Equation(c==0?"infinite":"none");return new Equation("linear",finite(-c/b));}
        double scale=Math.max(Math.abs(a),Math.max(Math.abs(b),Math.abs(c))),A=a/scale,B=b/scale,C=c/scale,delta=B*B-4*A*C;
        if(delta<0){Equation result=new Equation("complex");result.real=finite(-B/(2*A));result.imag=finite(Math.sqrt(-delta)/Math.abs(2*A));return result;}
        if(delta==0)return new Equation("double",finite(-B/(2*A)));
        double q=-.5*(B+(B>=0?1:-1)*Math.sqrt(delta)),r1=finite(q/A),r2=finite(C/q);return new Equation("two",Math.min(r1,r2),Math.max(r1,r2));
    }
    static String fmt(double n){return String.format(Locale.US,"%.8g",n);}
    private SchoolMath(){}
}
