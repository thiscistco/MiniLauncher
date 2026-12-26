package id.minilauncher;

/** Small matrices and polynomials for high-school numerical work. */
final class SchoolAlgebra {
    private static double finite(double x){if(!Double.isFinite(x))throw new IllegalArgumentException("Hasil di luar rentang.");return x;}
    static double[][] parseMatrix(String text){
        if(text==null||text.trim().isEmpty())throw new IllegalArgumentException("Masukkan matriks.");
        String[] rows=text.trim().split("[;\\n]+");if(rows.length>3)throw new IllegalArgumentException("Maksimal 3 baris.");
        double[][] result=new double[rows.length][];int width=-1;
        for(int i=0;i<rows.length;i++){result[i]=SchoolMath.parseNumbers(rows[i]);if(width<0)width=result[i].length;if(width>3||result[i].length!=width)throw new IllegalArgumentException("Matriks harus persegi panjang, maksimal 3 kolom.");}return result;
    }
    private static double[][] copy(double[][] m){
        if(m==null||m.length<1||m.length>3||m[0]==null||m[0].length<1||m[0].length>3)throw new IllegalArgumentException("Ukuran matriks tidak valid.");
        double[][] result=new double[m.length][];for(int i=0;i<m.length;i++){if(m[i]==null||m[i].length!=m[0].length)throw new IllegalArgumentException("Ukuran matriks tidak valid.");result[i]=m[i].clone();for(double v:result[i])if(!Double.isFinite(v)||Math.abs(v)>1e100)throw new IllegalArgumentException("Gunakan angka hingga 1e100.");}return result;
    }
    static double[][] add(double[][] a,double[][] b){a=copy(a);b=copy(b);if(a.length!=b.length||a[0].length!=b[0].length)throw new IllegalArgumentException("Ukuran matriks harus sama.");for(int i=0;i<a.length;i++)for(int j=0;j<a[0].length;j++)a[i][j]=finite(a[i][j]+b[i][j]);return a;}
    static double[][] multiply(double[][] a,double[][] b){a=copy(a);b=copy(b);if(a[0].length!=b.length)throw new IllegalArgumentException("Kolom A harus sama dengan baris B.");double[][] out=new double[a.length][b[0].length];for(int i=0;i<a.length;i++)for(int j=0;j<b[0].length;j++){for(int k=0;k<b.length;k++)out[i][j]+=a[i][k]*b[k][j];finite(out[i][j]);}return out;}
    static final class Elimination {double determinant;double[][] inverse;}
    static Elimination eliminate(double[][] input,boolean invert){
        double[][] a=copy(input);int n=a.length;if(a[0].length!=n)throw new IllegalArgumentException("Matriks A harus persegi.");double scale=0;for(double[] row:a)for(double v:row)scale=Math.max(scale,Math.abs(v));
        Elimination result=new Elimination();if(scale==0){if(invert)throw new IllegalArgumentException("Matriks singular.");result.determinant=0;return result;}
        double[][] inverse=new double[n][n];for(int i=0;i<n;i++)inverse[i][i]=1;double det=1;
        for(int col=0;col<n;col++){
            int pivot=col;for(int i=col+1;i<n;i++)if(Math.abs(a[i][col])>Math.abs(a[pivot][col]))pivot=i;
            if(a[pivot][col]==0){if(invert)throw new IllegalArgumentException("Matriks singular.");result.determinant=0;return result;}
            if(invert&&Math.abs(a[pivot][col])<=Math.ulp(1.0)*scale*n)throw new IllegalArgumentException("Matriks singular atau terlalu dekat dengan singular.");
            if(pivot!=col){double[] tmp=a[pivot];a[pivot]=a[col];a[col]=tmp;tmp=inverse[pivot];inverse[pivot]=inverse[col];inverse[col]=tmp;det=-det;}
            double value=a[col][col];det=finite(det*value);for(int j=0;j<n;j++){a[col][j]/=value;inverse[col][j]/=value;}
            for(int i=col+1;i<n;i++){double factor=a[i][col];for(int j=0;j<n;j++){a[i][j]-=factor*a[col][j];inverse[i][j]-=factor*inverse[col][j];}}
        }
        result.determinant=det;if(!invert)return result;
        for(int col=n-1;col>=0;col--)for(int i=0;i<col;i++){double factor=a[i][col];for(int j=0;j<n;j++)inverse[i][j]-=factor*inverse[col][j];}
        for(double[] row:inverse)for(double v:row)finite(v);result.inverse=inverse;return result;
    }
    static final class Polynomial {double value;double[] derivative;}
    static Polynomial polynomial(double[] coefficients,double x){
        if(coefficients==null||coefficients.length<1||coefficients.length>13)throw new IllegalArgumentException("Masukkan 1–13 koefisien (derajat maksimal 12).");
        if(!Double.isFinite(x)||Math.abs(x)>1e100)throw new IllegalArgumentException("Gunakan angka hingga 1e100.");double value=0;for(double c:coefficients){if(!Double.isFinite(c)||Math.abs(c)>1e100)throw new IllegalArgumentException("Gunakan angka hingga 1e100.");value=finite(value*x+c);}
        Polynomial out=new Polynomial();out.value=value;out.derivative=new double[Math.max(1,coefficients.length-1)];for(int i=0;i<coefficients.length-1;i++)out.derivative[i]=finite(coefficients[i]*(coefficients.length-i-1));return out;
    }
    static double[] binomial(double nInput,double kInput,double p){
        if(!Double.isFinite(nInput)||!Double.isFinite(kInput)||!Double.isFinite(p)||nInput!=Math.rint(nInput)||kInput!=Math.rint(kInput)||nInput<0||nInput>500||kInput<0||kInput>nInput||p<0||p>1)throw new IllegalArgumentException("Gunakan 0 ≤ k ≤ n ≤ 500 dan 0 ≤ p ≤ 1.");
        int n=(int)nInput,k=(int)kInput;if(p==0)return new double[]{k==0?1:0,1,k==0?1:0,0,0};if(p==1)return new double[]{k==n?1:0,k==n?1:0,1,n,0};
        double[] fact=new double[n+1];for(int i=1;i<=n;i++)fact[i]=fact[i-1]+Math.log(i);double exact=0,atMost=0,atLeast=0;
        for(int i=0;i<=n;i++){double value=Math.exp(fact[n]-fact[i]-fact[n-i]+i*Math.log(p)+(n-i)*Math.log1p(-p));if(i==k)exact=value;if(i<=k)atMost+=value;if(i>=k)atLeast+=value;}
        return new double[]{exact,Math.min(1,atMost),Math.min(1,atLeast),n*p,n*p*(1-p)};
    }
    static final class Vectors {double[] sum,difference,cross;double normA,normB,dot;Double angle;}
    static Vectors vectors(double[] a,double[] b){
        if(a==null||b==null||(a.length!=2&&a.length!=3)||a.length!=b.length)throw new IllegalArgumentException("Gunakan dua vektor dengan 2 atau 3 komponen yang sama.");
        Vectors v=new Vectors();v.sum=new double[a.length];v.difference=new double[a.length];
        for(int i=0;i<a.length;i++){if(!Double.isFinite(a[i])||!Double.isFinite(b[i])||Math.abs(a[i])>1e100||Math.abs(b[i])>1e100)throw new IllegalArgumentException("Gunakan angka hingga 1e100.");v.normA=Math.hypot(v.normA,a[i]);v.normB=Math.hypot(v.normB,b[i]);v.sum[i]=finite(a[i]+b[i]);v.difference[i]=finite(a[i]-b[i]);v.dot=finite(v.dot+a[i]*b[i]);}
        if(v.normA!=0&&v.normB!=0){double cosine=0;for(int i=0;i<a.length;i++)cosine+=(a[i]/v.normA)*(b[i]/v.normB);v.angle=Math.toDegrees(Math.acos(Math.max(-1,Math.min(1,cosine))));}
        if(a.length==3)v.cross=new double[]{finite(a[1]*b[2]-a[2]*b[1]),finite(a[2]*b[0]-a[0]*b[2]),finite(a[0]*b[1]-a[1]*b[0])};return v;
    }
    static final class Circle {double x,y,r,circumference,area,arc,sector;}
    static Circle circle(double x,double y,double r,double angle){
        for(double value:new double[]{x,y,r,angle})if(!Double.isFinite(value)||Math.abs(value)>1e100)throw new IllegalArgumentException("Gunakan angka hingga 1e100.");
        if(r<0)throw new IllegalArgumentException("Jari-jari tidak boleh negatif.");if(angle<0||angle>360)throw new IllegalArgumentException("Sudut pusat harus antara 0° dan 360°.");
        Circle c=new Circle();c.x=x;c.y=y;c.r=r;c.circumference=finite(2*Math.PI*r);c.area=finite(Math.PI*r*r);c.arc=finite(c.circumference*angle/360);c.sector=finite(c.area*angle/360);return c;
    }
    static double[] sequence(double first,double step,double count,boolean geometric){
        if(!Double.isFinite(first)||!Double.isFinite(step)||Math.abs(first)>1e100||Math.abs(step)>1e100)throw new IllegalArgumentException("Gunakan angka hingga 1e100.");
        if(!Double.isFinite(count)||count!=Math.rint(count)||count<1||count>1000000)throw new IllegalArgumentException("n harus bilangan bulat antara 1 dan 1.000.000.");
        int n=(int)count;
        if(!geometric){double nth=finite(first+(n-1)*step);return new double[]{nth,finite(n*(first/2+nth/2))};}
        if(first==0)return new double[]{0,0};if(step==1)return new double[]{first,finite(first*n)};if(step==0)return new double[]{n==1?first:0,first};if(step==-1)return new double[]{n%2==1?first:-first,n%2==1?first:0};
        double nth=finite(first*Math.pow(step,n-1));double factor=step>0?Math.expm1(n*Math.log(step))/Math.expm1(Math.log(step)):(1-Math.pow(step,n))/(1-step);return new double[]{nth,finite(first*factor)};
    }
    static double combinatorics(double nInput,double kInput,boolean combination){
        if(!Double.isFinite(nInput)||!Double.isFinite(kInput)||nInput!=Math.rint(nInput)||kInput!=Math.rint(kInput)||nInput<0||nInput>1000||kInput<0||kInput>nInput)throw new IllegalArgumentException("Gunakan bilangan bulat 0 ≤ k ≤ n ≤ 1000.");
        int n=(int)nInput,k=(int)kInput;double result=1;if(combination){k=Math.min(k,n-k);for(int i=1;i<=k;i++)result=finite(result*(n-k+i)/i);}else for(int i=0;i<k;i++)result=finite(result*(n-i));return result;
    }
    static final class Bivariate {int n;double meanX,meanY,sampleCovariance;Double slope,intercept,correlation,r2;}
    static Bivariate bivariate(double[] xs,double[] ys){
        if(xs==null||ys==null||xs.length!=ys.length||xs.length<2||xs.length>500)throw new IllegalArgumentException("Masukkan 2–500 pasangan data X dan Y dengan jumlah sama.");
        double mx=0,my=0,sxx=0,syy=0,sxy=0;
        for(int i=0;i<xs.length;i++){double x=xs[i],y=ys[i];if(!Double.isFinite(x)||!Double.isFinite(y)||Math.abs(x)>1e100||Math.abs(y)>1e100)throw new IllegalArgumentException("Gunakan angka hingga 1e100.");double dx=x-mx,dy=y-my;mx+=dx/(i+1);my+=dy/(i+1);sxx+=dx*(x-mx);syy+=dy*(y-my);sxy+=dx*(y-my);}
        Bivariate out=new Bivariate();out.n=xs.length;out.meanX=mx;out.meanY=my;out.sampleCovariance=finite(sxy/(xs.length-1));
        if(sxx!=0){out.slope=finite(sxy/sxx);out.intercept=finite(my-out.slope*mx);}
        if(sxx!=0&&syy!=0){out.correlation=Math.max(-1,Math.min(1,finite(sxy/(Math.sqrt(sxx)*Math.sqrt(syy)))));out.r2=out.correlation*out.correlation;}
        return out;
    }
    static double[] transformPoint(double x,double y,String kind,double a,double b,double cx,double cy){
        for(double value:new double[]{x,y,a,b,cx,cy})if(!Double.isFinite(value)||Math.abs(value)>1e100)throw new IllegalArgumentException("Gunakan angka hingga 1e100.");double nx,ny;
        switch(kind){
            case "translation":nx=x+a;ny=y+b;break;
            case "dilation":nx=cx+a*(x-cx);ny=cy+a*(y-cy);break;
            case "rotation":
                if(Math.abs(a)>1e8)throw new IllegalArgumentException("Sudut rotasi maksimal 100.000.000°.");
                double angle=((a%360)+360)%360,turns=angle/90,cos,sin;
                if(turns==Math.rint(turns)){double[] cosines={1,0,-1,0},sines={0,1,0,-1};int t=((int)turns)%4;cos=cosines[t];sin=sines[t];}
                else{cos=Math.cos(Math.toRadians(angle));sin=Math.sin(Math.toRadians(angle));}
                nx=cx+(x-cx)*cos-(y-cy)*sin;ny=cy+(x-cx)*sin+(y-cy)*cos;break;
            case "reflect-x":nx=x;ny=-y;break;case "reflect-y":nx=-x;ny=y;break;case "reflect-line":nx=y;ny=x;break;case "reflect-origin":nx=-x;ny=-y;break;
            default:throw new IllegalArgumentException("Transformasi tidak dikenal.");
        }
        return new double[]{finite(nx),finite(ny)};
    }
    static double[] linearSystem(double[][] matrix,double[] constants){
        double[][] a=copy(matrix);if(a.length<2||a[0].length!=a.length||constants==null||constants.length!=a.length)throw new IllegalArgumentException("Gunakan sistem persegi 2 × 2 atau 3 × 3 dengan jumlah konstanta yang sama.");
        for(double d:constants)if(!Double.isFinite(d)||Math.abs(d)>1e100)throw new IllegalArgumentException("Gunakan angka hingga 1e100.");double[][] inverse;
        try{inverse=eliminate(a,true).inverse;}catch(IllegalArgumentException e){if(e.getMessage()!=null&&e.getMessage().contains("singular"))throw new IllegalArgumentException("Tidak ada solusi unik atau sistem terlalu dekat singular; perlu analisis lanjutan.");throw e;}
        double[] result=new double[a.length];for(int i=0;i<a.length;i++){for(int j=0;j<a.length;j++)result[i]+=inverse[i][j]*constants[j];finite(result[i]);}return result;
    }
    private SchoolAlgebra(){}
}
