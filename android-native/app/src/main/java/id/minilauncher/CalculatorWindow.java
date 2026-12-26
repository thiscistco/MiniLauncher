package id.minilauncher;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** A movable, resizable scientific calculator inspired by a handheld device. */
final class CalculatorWindow extends FrameLayout {
    private final FrameLayout parent;
    private final TextView expressionView,errorView;
    private final Button mode,graphButton;
    private final CalculatorGraph graph;
    private final LinearLayout display,body,column;
    private android.widget.ScrollView schoolPanel;
    private final List<TextView> smallLabels=new ArrayList<>(),largeLabels=new ArrayList<>();
    private String expression="",answer="",draft="";
    private final List<String[]> history=new ArrayList<>();
    private int cursor,historyIndex;
    private boolean degrees=true,userPositioned,historyWritable=true,graphMode;
    boolean isUserPositioned(){return userPositioned;}
    private static final int INK=0xff1b1b1b;
    CalculatorWindow(Context context,FrameLayout parent,Runnable minimize,Runnable close){
        super(context);this.parent=parent;loadHistory();setBackground(shape(0xfff7f7f5,0xff999999,dp(4)));
        column=new LinearLayout(context);column.setOrientation(LinearLayout.VERTICAL);
        addView(column,new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT));
        LinearLayout header=new LinearLayout(context);header.setGravity(Gravity.CENTER_VERTICAL);header.setBackground(shape(0xfff5f5f3,0xffcccccc,0));
        TextView title=new TextView(context);title.setText("Kalkulator");title.setTextColor(INK);title.setSingleLine(true);title.setPadding(dp(3),0,0,0);smallLabels.add(title);
        header.addView(title,new LinearLayout.LayoutParams(0,LayoutParams.MATCH_PARENT,1));
        Button min=button("−",false),exit=button("×",false);min.setContentDescription("Minimalkan kalkulator");exit.setContentDescription("Tutup kalkulator");
        header.addView(min,new LinearLayout.LayoutParams(0,LayoutParams.MATCH_PARENT,.16f));header.addView(exit,new LinearLayout.LayoutParams(0,LayoutParams.MATCH_PARENT,.16f));
        column.addView(header,new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT,0,.06f));min.setOnClickListener(v->minimize.run());exit.setOnClickListener(v->close.run());
        body=new LinearLayout(context);body.setOrientation(LinearLayout.VERTICAL);body.setPadding(dp(5),0,dp(5),dp(3));column.addView(body,new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT,0,.94f));
        LinearLayout brandRow=new LinearLayout(context);brandRow.setGravity(Gravity.CENTER);body.addView(brandRow,new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT,0,.05f));
        TextView brand=new TextView(context);brand.setText("SCIENTIFIC");brand.setTextColor(INK);brand.setGravity(Gravity.CENTER);smallLabels.add(brand);brandRow.addView(brand,new LinearLayout.LayoutParams(0,LayoutParams.MATCH_PARENT,3));
        graphButton=button("f(x)",false);graphButton.setContentDescription("Buka grafik");graphButton.setOnClickListener(v->apply("graph"));brandRow.addView(graphButton,new LinearLayout.LayoutParams(0,LayoutParams.MATCH_PARENT,1));
        Button statsButton=button("Σ",false),equationButton=button("ax²",false);statsButton.setContentDescription("Statistika");equationButton.setContentDescription("Persamaan kuadrat");statsButton.setOnClickListener(v->showSchool(true));equationButton.setOnClickListener(v->showSchool(false));
        brandRow.addView(statsButton,new LinearLayout.LayoutParams(0,LayoutParams.MATCH_PARENT,1));brandRow.addView(equationButton,new LinearLayout.LayoutParams(0,LayoutParams.MATCH_PARENT,1));
        Button algebraButton=button("SMA",false);algebraButton.setContentDescription("Materi SMA lainnya");algebraButton.setOnClickListener(v->showAlgebraMenu());brandRow.addView(algebraButton,new LinearLayout.LayoutParams(0,LayoutParams.MATCH_PARENT,1));
        LinearLayout screenFrame=new LinearLayout(context);screenFrame.setPadding(dp(5),dp(5),dp(5),dp(5));screenFrame.setBackground(shape(0xfffbfbfa,0xffaaaaaa,dp(5)));
        FrameLayout screen=new FrameLayout(context);screen.setBackgroundColor(0xff242424);screenFrame.addView(screen,new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT));
        graph=new CalculatorGraph(context);graph.setVisibility(View.INVISIBLE);FrameLayout.LayoutParams graphParams=new FrameLayout.LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);graphParams.topMargin=dp(24);screen.addView(graph,graphParams);
        display=new LinearLayout(context);display.setOrientation(LinearLayout.VERTICAL);display.setPadding(dp(4),dp(4),dp(4),dp(4));screen.addView(display,new FrameLayout.LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT));
        expressionView=new TextView(context);expressionView.setTextColor(Color.WHITE);expressionView.setGravity(Gravity.RIGHT|Gravity.TOP);expressionView.setSingleLine(true);largeLabels.add(expressionView);display.addView(expressionView,new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT,0,1));
        errorView=new TextView(context);errorView.setTextColor(0xffffca72);errorView.setGravity(Gravity.RIGHT|Gravity.TOP);errorView.setSingleLine(true);smallLabels.add(errorView);display.addView(errorView,new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT,0,1));
        body.addView(screenFrame,new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT,0,.30f));
        LinearLayout nav=new LinearLayout(context);nav.setGravity(Gravity.CENTER_VERTICAL);nav.setPadding(0,dp(2),0,dp(2));body.addView(nav,new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT,0,.17f));
        LinearLayout dpad=new LinearLayout(context);dpad.setOrientation(LinearLayout.VERTICAL);dpad.setBackground(shape(0xffececec,0xff555555,dp(9)));nav.addView(dpad,new LinearLayout.LayoutParams(0,LayoutParams.MATCH_PARENT,1.3f));
        String[][] arrows={{"","△",""},{"◁","","▷"},{"","▽",""}};
        String[][] arrowActions={{"","history-up",""},{"cursor-left","","cursor-right"},{"","history-down",""}};
        String[][] descriptions={{"","Riwayat sebelumnya",""},{"Kursor ke kiri","","Kursor ke kanan"},{"","Riwayat berikutnya",""}};
        for(int r=0;r<3;r++){LinearLayout line=new LinearLayout(context);dpad.addView(line,new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT,0,1));
            for(int c=0;c<3;c++){final String action=arrowActions[r][c];if(action.isEmpty()){View empty=new View(context);line.addView(empty,new LinearLayout.LayoutParams(0,LayoutParams.MATCH_PARENT,1));}
                else{Button arrow=button(arrows[r][c],false);arrow.setBackgroundColor(Color.TRANSPARENT);arrow.setContentDescription(descriptions[r][c]);line.addView(arrow,new LinearLayout.LayoutParams(0,LayoutParams.MATCH_PARENT,1));arrow.setOnClickListener(v->apply(action));}}
        }
        LinearLayout middle=new LinearLayout(context);middle.setOrientation(LinearLayout.VERTICAL);middle.setPadding(dp(2),0,dp(2),0);nav.addView(middle,new LinearLayout.LayoutParams(0,LayoutParams.MATCH_PARENT,1.1f));
        mode=button("DEG",false);mode.setContentDescription("Ganti mode sudut");mode.setBackground(shape(0xfff4ae32,INK,dp(20)));mode.setOnClickListener(v->apply("mode"));middle.addView(mode,new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT,0,1));
        Button clear=button("C",false);clear.setContentDescription("Bersihkan");clear.setTextColor(Color.WHITE);clear.setBackground(shape(0xff333333,INK,dp(20)));clear.setOnClickListener(v->apply("clear"));middle.addView(clear,new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT,0,1));
        Button ok=button("OK",false),back=button("↶",false);ok.setContentDescription("=");back.setContentDescription("Hapus karakter");ok.setOnClickListener(v->apply("="));back.setOnClickListener(v->apply("back"));
        nav.addView(ok,new LinearLayout.LayoutParams(0,LayoutParams.MATCH_PARENT,.7f));nav.addView(back,new LinearLayout.LayoutParams(0,LayoutParams.MATCH_PARENT,.7f));
        String[][] labels={{"eˣ","ln","log","π","xʸ","√"},{"sin","cos","tan","asin","acos","atan"},{"abs","x²","1/x","e","x",")"},{"7","8","9","(",")"},{"4","5","6","×","÷"},{"1","2","3","+","−"},{"0",".","×10ˣ","Ans","EXE"}};
        String[][] actions={{"exp","ln(","log(","π","^","sqrt("},{"sin(","cos(","tan(","asin(","acos(","atan("},{"abs(","square","inverse","e","x",")"},{"7","8","9","(",")"},{"4","5","6","×","÷"},{"1","2","3","+","-"},{"0",".","power10","answer","="}};
        for(int row=0;row<labels.length;row++){
            LinearLayout line=new LinearLayout(context);line.setOrientation(LinearLayout.HORIZONTAL);body.addView(line,new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT,0,row<3?.067f:.07f));
            for(int col=0;col<labels[row].length;col++){
                final String action=actions[row][col];Button key=button(labels[row][col],row>=3);key.setContentDescription(action.equals("=")?"=":labels[row][col]);
                LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,LayoutParams.MATCH_PARENT,1);p.setMargins(dp(1),dp(1),dp(1),dp(1));line.addView(key,p);key.setOnClickListener(v->apply(action));
            }
        }
        TextView grip=new TextView(context);grip.setText("◢");grip.setTextColor(INK);grip.setGravity(Gravity.CENTER);grip.setBackgroundColor(Color.TRANSPARENT);
        grip.setContentDescription("Geser untuk mengubah ukuran kalkulator");addView(grip,new LayoutParams(dp(18),dp(18),Gravity.RIGHT|Gravity.BOTTOM));
        installDrag(title,false);installDrag(header,false);installDrag(grip,true);refresh();
    }
    private int dp(float value){return Math.round(value*getResources().getDisplayMetrics().density);}
    private static GradientDrawable shape(int color,int stroke,float radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setStroke(1,stroke);d.setCornerRadius(radius);return d;}
    private Button button(String text,boolean large){Button b=new Button(getContext());b.setText(text);b.setTextColor(INK);b.setAllCaps(false);b.setTypeface(Typeface.DEFAULT);b.setPadding(0,0,0,0);b.setMinWidth(0);b.setMinimumWidth(0);b.setMinHeight(0);b.setMinimumHeight(0);b.setBackground(shape(0xfff4f4f4,0xff555555,dp(20)));(large?largeLabels:smallLabels).add(b);return b;}
    @Override protected void onSizeChanged(int w,int h,int oldw,int oldh){super.onSizeChanged(w,h,oldw,oldh);float size=Math.max(5,Math.min(w*.047f,h*.028f));for(TextView v:smallLabels)v.setTextSize(TypedValue.COMPLEX_UNIT_PX,size);for(TextView v:largeLabels)v.setTextSize(TypedValue.COMPLEX_UNIT_PX,size*1.3f);}
    private void loadHistory(){
        try{String raw=getContext().getSharedPreferences("calculator_history",Context.MODE_PRIVATE).getString("history_v1","[]");org.json.JSONArray data=new org.json.JSONArray(raw);
            if(data.length()>100)throw new org.json.JSONException("too many entries");
            for(int i=0;i<data.length();i++){org.json.JSONObject item=data.getJSONObject(i);String input=item.getString("input"),result=item.getString("result");if(input.length()>256||result.length()>100)throw new org.json.JSONException("entry too long");history.add(new String[]{input,result});}
            if(!history.isEmpty())answer=history.get(history.size()-1)[1];historyIndex=history.size();
        }catch(org.json.JSONException|ClassCastException e){history.clear();historyIndex=0;historyWritable=false;}
    }
    private void saveHistory(){
        if(!historyWritable)return;
        try{org.json.JSONArray data=new org.json.JSONArray();for(String[] entry:history){org.json.JSONObject item=new org.json.JSONObject();item.put("input",entry[0]);item.put("result",entry[1]);data.put(item);}
            if(!getContext().getSharedPreferences("calculator_history",Context.MODE_PRIVATE).edit().putString("history_v1",data.toString()).commit())historyWritable=false;
        }catch(org.json.JSONException e){historyWritable=false;}
    }
    private void refresh(){
        cursor=Math.max(0,Math.min(cursor,expression.length()));
        expressionView.setText(expression.isEmpty()?"0":cursor<expression.length()?expression.substring(0,cursor)+"│"+expression.substring(cursor):expression);
        mode.setText(degrees?"DEG":"RAD");
    }
    private void browse(int delta){
        if(history.isEmpty())return;
        if(historyIndex==history.size())draft=expression;
        historyIndex=Math.max(0,Math.min(history.size(),historyIndex+delta));
        expression=historyIndex==history.size()?draft:history.get(historyIndex)[0];cursor=expression.length();
        errorView.setText(historyIndex==history.size()?"":"= "+history.get(historyIndex)[1]);
    }
    private void apply(String action){
        switch(action){
            case "clear":expression="";cursor=0;draft="";historyIndex=history.size();errorView.setText("");break;
            case "back":if(cursor>0){int previous=expression.offsetByCodePoints(cursor,-1);expression=expression.substring(0,previous)+expression.substring(cursor);cursor=previous;}errorView.setText("");break;
            case "cursor-left":if(cursor>0)cursor=expression.offsetByCodePoints(cursor,-1);break;
            case "cursor-right":if(cursor<expression.length())cursor=expression.offsetByCodePoints(cursor,1);break;
            case "history-up":browse(-1);break;
            case "history-down":browse(1);break;
            case "graph":graphMode=!graphMode;graph.setVisibility(graphMode?View.VISIBLE:View.INVISIBLE);graphButton.setContentDescription(graphMode?"Tutup grafik":"Buka grafik");graphButton.setBackground(shape(graphMode?0xfff4ae32:0xfff4f4f4,0xff555555,dp(20)));errorView.setText("");if(graphMode&&!expression.isEmpty())plot();break;
            case "mode":degrees=!degrees;if(graphMode&&!expression.isEmpty())plot();break;
            case "square":if(!expression.isEmpty())expression="("+expression+")^2";cursor=expression.length();errorView.setText("");break;
            case "inverse":if(!expression.isEmpty())expression="1/("+expression+")";cursor=expression.length();errorView.setText("");break;
            case "=":if(graphMode){plot();break;}try{String input=expression;double value=ScientificCalculator.evaluate(input,degrees);expression=String.format(Locale.US,"%.12g",value);answer=expression;cursor=expression.length();history.add(new String[]{input,expression});if(history.size()>100)history.remove(0);historyIndex=history.size();draft="";saveHistory();errorView.setText(historyWritable?"":"Riwayat tidak tersimpan");}catch(IllegalArgumentException e){errorView.setText("Ekspresi tidak valid");}break;
            default:String addition=action.equals("exp")?"e^(":action.equals("power10")?"×10^(":action.equals("answer")?(answer.isEmpty()?"":"("+answer+")"):action;
                if(expression.length()+addition.length()<=256){expression=expression.substring(0,cursor)+addition+expression.substring(cursor);cursor+=addition.length();}errorView.setText("");
        }
        refresh();
    }
    private LinearLayout createSchoolForm(String title){
        if(schoolPanel!=null)column.removeView(schoolPanel);
        schoolPanel=new android.widget.ScrollView(getContext());schoolPanel.setFillViewport(false);schoolPanel.setBackgroundColor(0xfff6f6f4);
        LinearLayout form=new LinearLayout(getContext());form.setPadding(dp(6),dp(4),dp(6),dp(4));form.setOrientation(LinearLayout.VERTICAL);schoolPanel.addView(form);form.addView(schoolText(title));
        body.setVisibility(View.GONE);column.addView(schoolPanel,new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT,0,.94f));return form;
    }
    private Button schoolButton(String label){Button b=new Button(getContext());b.setText(label);b.setContentDescription(label);b.setAllCaps(false);b.setTextSize(11);return b;}
    private void closeSchoolForm(){if(schoolPanel!=null){column.removeView(schoolPanel);schoolPanel=null;}body.setVisibility(View.VISIBLE);}
    private void showAlgebraMenu(){
        LinearLayout form=createSchoolForm("Matematika SMA");Button matrix=schoolButton("Matriks"),polynomial=schoolButton("Polinomial"),probability=schoolButton("Peluang binomial"),back=schoolButton("Kembali");
        Button vector=schoolButton("Vektor"),circle=schoolButton("Lingkaran, busur & juring");
        Button sequence=schoolButton("Barisan dan deret"),combinatorics=schoolButton("Permutasi dan kombinasi");
        Button bivariate=schoolButton("Statistika bivariat"),transform=schoolButton("Transformasi geometri"),calculus=schoolButton("Kalkulus numerik"),linear=schoolButton("Sistem persamaan linear");
        form.addView(matrix);form.addView(polynomial);form.addView(probability);form.addView(vector);form.addView(circle);form.addView(sequence);form.addView(combinatorics);form.addView(bivariate);form.addView(transform);form.addView(calculus);form.addView(linear);Button complex=schoolButton("Bilangan kompleks"),inequalities=schoolButton("Sistem pertidaksamaan 2D");form.addView(complex);form.addView(inequalities);complex.setOnClickListener(v->showComplex());inequalities.setOnClickListener(v->showInequalities());form.addView(back);matrix.setOnClickListener(v->showAlgebra(true));polynomial.setOnClickListener(v->showAlgebra(false));probability.setOnClickListener(v->showProbability());vector.setOnClickListener(v->showGeometry(true));circle.setOnClickListener(v->showGeometry(false));sequence.setOnClickListener(v->showDiscrete(true));combinatorics.setOnClickListener(v->showDiscrete(false));bivariate.setOnClickListener(v->showBivariate());transform.setOnClickListener(v->showTransform());calculus.setOnClickListener(v->showCalculus());linear.setOnClickListener(v->showLinearSystem());back.setOnClickListener(v->closeSchoolForm());
    }
    private String complexText(double[] z){return SchoolMath.fmt(z[0])+(z[1]<0?" − ":" + ")+SchoolMath.fmt(Math.abs(z[1]))+"i";}
    private void showComplex(){
        LinearLayout form=createSchoolForm("Bilangan kompleks");form.addView(schoolText("A = a + bi; B = c + di"));String[] names={"a","b","c","d"},defaults={"3","4","1","-2"};android.widget.EditText[] fields=new android.widget.EditText[4];
        for(int i=0;i<4;i++){form.addView(schoolText(names[i]));fields[i]=schoolInput("Kompleks "+names[i],defaults[i],false);form.addView(fields[i]);}
        Button run=schoolButton("Hitung matematika");form.addView(run);TextView output=schoolText("");output.setContentDescription("Hasil matematika");form.addView(output);form.addView(schoolText("Argumen utama A dalam derajat; hasil numerik dibulatkan."));Button back=schoolButton("Kembali ke kalkulator");form.addView(back);back.setOnClickListener(v->closeSchoolForm());
        run.setOnClickListener(v->{try{double[] n=new double[4];for(int i=0;i<4;i++)n[i]=Double.parseDouble(fields[i].getText().toString().trim());SchoolPlane.Complex z=SchoolPlane.complex(n[0],n[1],n[2],n[3]);output.setText("A + B = "+complexText(z.sum)+"\nA − B = "+complexText(z.difference)+"\nA × B = "+complexText(z.product)+"\nA ÷ B = "+(z.quotient==null?"tidak terdefinisi (B = 0)":complexText(z.quotient))+"\n|A| = "+SchoolMath.fmt(z.modulus)+"\nArgumen A = "+(z.argument==null?"tidak terdefinisi":SchoolMath.fmt(z.argument)+"°"));}catch(IllegalArgumentException e){output.setText("Masukan tidak valid atau hasil di luar rentang.");}});
    }
    private void showInequalities(){
        LinearLayout form=createSchoolForm("Pertidaksamaan linear 2D");form.addView(schoolText("Setiap baris: a,b,operator,c"));android.widget.EditText constraints=schoolInput("Daftar pertidaksamaan","1,1,<=,4; 1,0,>=,0; 0,1,>=,0",true),x=schoolInput("Uji titik x","1",false),y=schoolInput("Uji titik y","1",false);form.addView(constraints);form.addView(schoolText("Titik x"));form.addView(x);form.addView(schoolText("Titik y"));form.addView(y);Button run=schoolButton("Uji dan gambar");form.addView(run);TextView output=schoolText("");output.setContentDescription("Hasil matematika");form.addView(output);InequalityPlot plot=new InequalityPlot(getContext());plot.setContentDescription("Arsiran perkiraan daerah pertidaksamaan");form.addView(plot,new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT,dp(120)));form.addView(schoolText("ax + by operator c; pisahkan baris dengan titik koma atau baris baru. Arsiran sampling di −10 ≤ x,y ≤ 10; daerah tipis dan batas mungkin tidak terlihat. < dan > tidak termasuk batas; ≤ dan ≥ termasuk batas. Uji titik memakai floating point. Bukan solusi eksak."));Button back=schoolButton("Kembali ke kalkulator");form.addView(back);back.setOnClickListener(v->closeSchoolForm());
        run.setOnClickListener(v->{try{SchoolPlane.Inequality[] rules=SchoolPlane.parse(constraints.getText().toString());double xx=Double.parseDouble(x.getText().toString().trim()),yy=Double.parseDouble(y.getText().toString().trim());boolean inside=SchoolPlane.contains(rules,xx,yy);plot.setConstraints(rules);output.setText("Titik ("+SchoolMath.fmt(xx)+", "+SchoolMath.fmt(yy)+") "+(inside?"memenuhi":"tidak memenuhi")+" semua pertidaksamaan.");}catch(IllegalArgumentException e){plot.setConstraints(null);output.setText(e.getMessage()==null?"Masukan tidak valid.":e.getMessage());}});
    }
    private void showLinearSystem(){
        LinearLayout form=createSchoolForm("Sistem persamaan linear");android.widget.EditText a=schoolInput("Koefisien sistem","2,1; 1,-1",true),b=schoolInput("Konstanta sistem","5,1",false);
        form.addView(schoolText("Koefisien A"));form.addView(a);form.addView(schoolText("Konstanta b"));form.addView(b);form.addView(schoolText("Ax = b: 2 × 2 atau 3 × 3. Baris dipisah titik koma atau baris baru; hasil numerik."));
        Button run=schoolButton("Hitung matematika");form.addView(run);TextView output=schoolText("");output.setContentDescription("Hasil matematika");form.addView(output);Button back=schoolButton("Kembali ke kalkulator");form.addView(back);back.setOnClickListener(v->closeSchoolForm());
        run.setOnClickListener(v->{try{double[] result=SchoolAlgebra.linearSystem(SchoolAlgebra.parseMatrix(a.getText().toString()),SchoolMath.parseNumbers(b.getText().toString()));StringBuilder text=new StringBuilder();for(int i=0;i<result.length;i++){if(i>0)text.append('\n');text.append("x").append(i+1).append(" ≈ ").append(SchoolMath.fmt(result[i]));}output.setText(text);}catch(IllegalArgumentException e){output.setText(e.getMessage()==null?"Masukan tidak valid.":e.getMessage());}});
    }
    private void showCalculus(){
        LinearLayout form=createSchoolForm("Kalkulus numerik");android.widget.Spinner operation=new android.widget.Spinner(getContext());
        String[] choices={"Pendekatan turunan","Sampel limit satu sisi","Integral tentu (Simpson)"};android.widget.ArrayAdapter<String> adapter=new android.widget.ArrayAdapter<>(getContext(),android.R.layout.simple_spinner_item,choices);adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);operation.setAdapter(adapter);operation.setContentDescription("Operasi kalkulus");form.addView(operation);
        android.widget.EditText function=schoolInput("Fungsi kalkulus","x^2",false),point=schoolInput("Titik atau batas awal","2",false),step=schoolInput("Langkah h","0.00001",false),upper=schoolInput("Batas akhir","3",false),count=schoolInput("Subinterval","100",false);
        form.addView(schoolText("f(x)"));form.addView(function);form.addView(schoolText("Titik x / batas awal a"));form.addView(point);form.addView(schoolText("Langkah h > 0 untuk turunan/limit"));form.addView(step);form.addView(schoolText("Batas akhir b untuk integral"));form.addView(upper);form.addView(schoolText("Subinterval n: kelipatan 4, 4–1000"));form.addView(count);
        Button run=schoolButton("Hitung matematika");form.addView(run);TextView output=schoolText("");output.setContentDescription("Hasil matematika");form.addView(output);
        form.addView(schoolText("Hasil hanya pendekatan. Sampel satu sisi bukan bukti limit. Integral Simpson memerlukan fungsi kontinu; sampling tidak menjamin tidak ada singularitas. Trigonometri mengikuti mode kalkulator."));
        Button back=schoolButton("Kembali ke kalkulator");form.addView(back);back.setOnClickListener(v->closeSchoolForm());
        run.setOnClickListener(v->{try{
            String f=function.getText().toString(),xText=point.getText().toString().trim();if(xText.isEmpty())throw new IllegalArgumentException("Isi semua nilai yang diperlukan.");double x=Double.parseDouble(xText);int op=operation.getSelectedItemPosition();
            if(op==2){String b=upper.getText().toString().trim(),n=count.getText().toString().trim();if(b.isEmpty()||n.isEmpty())throw new IllegalArgumentException("Isi semua nilai yang diperlukan.");SchoolCalculus.Integral r=SchoolCalculus.integral(f,x,Double.parseDouble(b),Double.parseDouble(n),degrees);output.setText("Integral ≈ "+SchoolMath.fmt(r.estimate)+"\nSelisih dua resolusi = "+SchoolMath.fmt(r.refinementDifference));}
            else{String hText=step.getText().toString().trim();if(hText.isEmpty())throw new IllegalArgumentException("Isi semua nilai yang diperlukan.");double h=Double.parseDouble(hText);
                if(op==1){double[] sides=SchoolCalculus.oneSidedSamples(f,x,h,degrees);output.setText("f(x − h) = "+SchoolMath.fmt(sides[0])+"\nf(x + h) = "+SchoolMath.fmt(sides[1])+"\nIni bukan bukti keberadaan limit.");}
                else{SchoolCalculus.Slopes r=SchoolCalculus.derivative(f,x,h,degrees);output.setText("Kemiringan kiri ≈ "+SchoolMath.fmt(r.left)+"\nKemiringan kanan ≈ "+SchoolMath.fmt(r.right)+"\nSelisih tengah ≈ "+(r.central==null?"tidak ditampilkan (sisi berbeda)":SchoolMath.fmt(r.central))+"\nIni bukan bukti turunan ada.");}}
        }catch(IllegalArgumentException e){output.setText(e.getMessage()==null?"Masukan tidak valid.":e.getMessage());}});
    }
    private void showBivariate(){
        LinearLayout form=createSchoolForm("Statistika bivariat");android.widget.EditText x=schoolInput("Data X","",true),y=schoolInput("Data Y","",true);
        form.addView(schoolText("Data X"));form.addView(x);form.addView(schoolText("Data Y"));form.addView(y);form.addView(schoolText("Urutan data harus berpasangan; masukkan 2–500 pasangan."));
        Button run=schoolButton("Hitung matematika");form.addView(run);TextView output=schoolText("");output.setContentDescription("Hasil matematika");form.addView(output);Button back=schoolButton("Kembali ke kalkulator");form.addView(back);back.setOnClickListener(v->closeSchoolForm());
        run.setOnClickListener(v->{try{SchoolAlgebra.Bivariate r=SchoolAlgebra.bivariate(SchoolMath.parseNumbers(x.getText().toString()),SchoolMath.parseNumbers(y.getText().toString()));
            String regression=r.slope==null?"tidak terdefinisi":"y = "+SchoolMath.fmt(r.slope)+"x "+(r.intercept<0?"−":"+")+" "+SchoolMath.fmt(Math.abs(r.intercept));
            output.setText("n = "+r.n+"\nRata-rata X = "+SchoolMath.fmt(r.meanX)+"\nRata-rata Y = "+SchoolMath.fmt(r.meanY)+"\nKovarians sampel = "+SchoolMath.fmt(r.sampleCovariance)+"\nRegresi Y atas X = "+regression+"\nKorelasi r = "+(r.correlation==null?"tidak terdefinisi":SchoolMath.fmt(r.correlation))+"\nR² = "+(r.r2==null?"tidak terdefinisi":SchoolMath.fmt(r.r2)));
        }catch(IllegalArgumentException e){output.setText(e.getMessage()==null?"Masukan tidak valid.":e.getMessage());}});
    }
    private void showTransform(){
        LinearLayout form=createSchoolForm("Transformasi geometri");android.widget.Spinner operation=new android.widget.Spinner(getContext());
        String[] names={"Translasi","Dilatasi","Rotasi","Refleksi sumbu x","Refleksi sumbu y","Refleksi y = x","Refleksi titik asal"},kinds={"translation","dilation","rotation","reflect-x","reflect-y","reflect-line","reflect-origin"};
        android.widget.ArrayAdapter<String> adapter=new android.widget.ArrayAdapter<>(getContext(),android.R.layout.simple_spinner_item,names);adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);operation.setAdapter(adapter);operation.setContentDescription("Jenis transformasi");form.addView(operation);
        String[] labels={"Titik x","Titik y","Parameter transformasi a","Parameter transformasi b","Pusat transformasi x","Pusat transformasi y"},headings={"Titik x","Titik y","a: Δx / faktor / sudut °","b: Δy","Pusat x","Pusat y"},defaults={"1","2","1","0","0","0"};
        android.widget.EditText[] fields=new android.widget.EditText[6];for(int i=0;i<6;i++){form.addView(schoolText(headings[i]));fields[i]=schoolInput(labels[i],defaults[i],false);form.addView(fields[i]);}
        form.addView(schoolText("Pusat untuk dilatasi dan rotasi. Sudut positif berlawanan jarum jam. Refleksi terhadap sumbu/garis global."));
        Button run=schoolButton("Hitung matematika");form.addView(run);TextView output=schoolText("");output.setContentDescription("Hasil matematika");form.addView(output);Button back=schoolButton("Kembali ke kalkulator");form.addView(back);back.setOnClickListener(v->closeSchoolForm());
        run.setOnClickListener(v->{try{double[] value=new double[6];for(int i=0;i<6;i++){String text=fields[i].getText().toString().trim();if(text.isEmpty())throw new IllegalArgumentException("Isi semua nilai.");value[i]=Double.parseDouble(text);}double[] result=SchoolAlgebra.transformPoint(value[0],value[1],kinds[operation.getSelectedItemPosition()],value[2],value[3],value[4],value[5]);output.setText("Titik hasil = ("+SchoolMath.fmt(result[0])+", "+SchoolMath.fmt(result[1])+")");}catch(IllegalArgumentException e){output.setText(e.getMessage()==null?"Masukan tidak valid.":e.getMessage());}});
    }
    private void showDiscrete(boolean sequence){
        LinearLayout form=createSchoolForm(sequence?"Barisan dan deret":"Permutasi dan kombinasi");
        android.widget.Spinner operation=new android.widget.Spinner(getContext());String[] choices=sequence?new String[]{"Aritmetika","Geometri"}:new String[]{"Kombinasi C(n, k)","Permutasi P(n, k)"};android.widget.ArrayAdapter<String> adapter=new android.widget.ArrayAdapter<>(getContext(),android.R.layout.simple_spinner_item,choices);adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);operation.setAdapter(adapter);operation.setContentDescription(sequence?"Jenis barisan":"Operasi kombinatorik");form.addView(operation);
        android.widget.EditText first=schoolInput(sequence?"Suku pertama":"Jumlah n",sequence?"3":"5",false),second=schoolInput(sequence?"Beda atau rasio":"Dipilih k","2",false),count=schoolInput("Jumlah suku n","5",false);
        form.addView(schoolText(sequence?"Suku pertama a":"Jumlah n"));form.addView(first);form.addView(schoolText(sequence?"Beda d / rasio r":"Dipilih k"));form.addView(second);if(sequence){form.addView(schoolText("Jumlah suku n"));form.addView(count);}
        form.addView(schoolText(sequence?"n dari 1 hingga 1.000.000. Hasil numerik dibulatkan.":"Hasil sangat besar ditampilkan sebagai pendekatan numerik."));
        Button run=schoolButton("Hitung matematika");form.addView(run);TextView output=schoolText("");output.setContentDescription("Hasil matematika");form.addView(output);Button back=schoolButton("Kembali ke kalkulator");form.addView(back);back.setOnClickListener(v->closeSchoolForm());
        run.setOnClickListener(v->{try{String fs=first.getText().toString().trim(),ss=second.getText().toString().trim(),ns=count.getText().toString().trim();if(fs.isEmpty()||ss.isEmpty()||(sequence&&ns.isEmpty()))throw new IllegalArgumentException("Isi semua nilai.");double f=Double.parseDouble(fs),s=Double.parseDouble(ss);
            if(sequence){double[] result=SchoolAlgebra.sequence(f,s,Double.parseDouble(ns),operation.getSelectedItemPosition()==1);output.setText("Suku ke-n = "+SchoolMath.fmt(result[0])+"\nJumlah n suku = "+SchoolMath.fmt(result[1]));}
            else{boolean combination=operation.getSelectedItemPosition()==0;double result=SchoolAlgebra.combinatorics(f,s,combination);output.setText((combination?"Kombinasi = ":"Permutasi = ")+SchoolMath.fmt(result));}
        }catch(IllegalArgumentException e){output.setText(e.getMessage()==null?"Masukan tidak valid.":e.getMessage());}});
    }
    private static String vectorText(double[] values){StringBuilder s=new StringBuilder("(");for(int i=0;i<values.length;i++){if(i>0)s.append(", ");s.append(SchoolMath.fmt(values[i]));}return s.append(")").toString();}
    private void showGeometry(boolean vector){
        LinearLayout form=createSchoolForm(vector?"Vektor":"Lingkaran, busur & juring");
        android.widget.EditText a=schoolInput(vector?"Vektor A":"Pusat x",vector?"3, 4":"0",false),b=schoolInput(vector?"Vektor B":"Pusat y",vector?"4, -3":"0",false),radius=schoolInput("Jari-jari","1",false),angle=schoolInput("Sudut pusat","90",false);
        form.addView(schoolText(vector?"Vektor A (2 atau 3 komponen)":"Pusat x"));form.addView(a);form.addView(schoolText(vector?"Vektor B (dimensi sama)":"Pusat y"));form.addView(b);
        if(vector)form.addView(schoolText("Pisahkan komponen dengan koma atau spasi. Sudut dalam derajat."));else{form.addView(schoolText("Jari-jari"));form.addView(radius);form.addView(schoolText("Sudut pusat (derajat)"));form.addView(angle);}
        Button run=schoolButton("Hitung matematika");form.addView(run);TextView output=schoolText("");output.setContentDescription("Hasil matematika");form.addView(output);Button back=schoolButton("Kembali ke kalkulator");form.addView(back);back.setOnClickListener(v->closeSchoolForm());
        run.setOnClickListener(v->{try{
            if(vector){SchoolAlgebra.Vectors r=SchoolAlgebra.vectors(SchoolMath.parseNumbers(a.getText().toString()),SchoolMath.parseNumbers(b.getText().toString()));output.setText("A + B = "+vectorText(r.sum)+"\nA − B = "+vectorText(r.difference)+"\nA · B = "+SchoolMath.fmt(r.dot)+"\n|A| = "+SchoolMath.fmt(r.normA)+"; |B| = "+SchoolMath.fmt(r.normB)+"\nSudut = "+(r.angle==null?"tidak terdefinisi":SchoolMath.fmt(r.angle)+"°")+(r.cross==null?"":"\nA × B = "+vectorText(r.cross)));}
            else{String as=a.getText().toString().trim(),bs=b.getText().toString().trim(),rs=radius.getText().toString().trim(),ts=angle.getText().toString().trim();if(as.isEmpty()||bs.isEmpty()||rs.isEmpty()||ts.isEmpty())throw new IllegalArgumentException("Isi semua nilai.");
                SchoolAlgebra.Circle c=SchoolAlgebra.circle(Double.parseDouble(as),Double.parseDouble(bs),Double.parseDouble(rs),Double.parseDouble(ts));String xt="(x "+(c.x<0?"+":"−")+" "+SchoolMath.fmt(Math.abs(c.x))+")",yt="(y "+(c.y<0?"+":"−")+" "+SchoolMath.fmt(Math.abs(c.y))+")";
                output.setText("Pusat = ("+SchoolMath.fmt(c.x)+", "+SchoolMath.fmt(c.y)+")\nJari-jari = "+SchoolMath.fmt(c.r)+"\n"+xt+"² + "+yt+"² = "+SchoolMath.fmt(c.r*c.r)+"\nKeliling = "+SchoolMath.fmt(c.circumference)+"\nLuas = "+SchoolMath.fmt(c.area)+"\nPanjang busur = "+SchoolMath.fmt(c.arc)+"\nLuas juring = "+SchoolMath.fmt(c.sector));}
        }catch(IllegalArgumentException e){output.setText(e.getMessage()==null?"Masukan tidak valid.":e.getMessage());}});
    }
    private void showProbability(){
        LinearLayout form=createSchoolForm("Peluang binomial");android.widget.EditText n=schoolInput("Jumlah percobaan n","10",false),k=schoolInput("Keberhasilan k","5",false),p=schoolInput("Peluang p","0.5",false);
        form.addView(schoolText("Jumlah percobaan n"));form.addView(n);form.addView(schoolText("Keberhasilan k"));form.addView(k);form.addView(schoolText("Peluang p (0 sampai 1)"));form.addView(p);form.addView(schoolText("Percobaan independen dengan peluang keberhasilan tetap."));
        Button run=schoolButton("Hitung matematika");form.addView(run);TextView output=schoolText("");output.setContentDescription("Hasil matematika");form.addView(output);Button back=schoolButton("Kembali ke kalkulator");form.addView(back);back.setOnClickListener(v->closeSchoolForm());
        run.setOnClickListener(v->{try{String ns=n.getText().toString().trim(),ks=k.getText().toString().trim(),ps=p.getText().toString().trim();if(ns.isEmpty()||ks.isEmpty()||ps.isEmpty())throw new IllegalArgumentException("Isi semua nilai.");double[] r=SchoolAlgebra.binomial(Double.parseDouble(ns),Double.parseDouble(ks),Double.parseDouble(ps));output.setText("P(X = k) = "+SchoolMath.fmt(r[0])+"\nP(X ≤ k) = "+SchoolMath.fmt(r[1])+"\nP(X ≥ k) = "+SchoolMath.fmt(r[2])+"\nE(X) = "+SchoolMath.fmt(r[3])+"\nVarians = "+SchoolMath.fmt(r[4]));}catch(IllegalArgumentException e){output.setText(e.getMessage()==null?"Masukan tidak valid.":e.getMessage());}});
    }
    private void showAlgebra(boolean matrix){
        LinearLayout form=createSchoolForm(matrix?"Matriks (maksimal 3 × 3)":"Polinomial (derajat maksimal 12)");
        android.widget.EditText first=schoolInput(matrix?"Matriks A":"Koefisien polinomial","",true),second=schoolInput(matrix?"Matriks B":"Nilai x",matrix?"":"0",matrix);
        form.addView(schoolText(matrix?"Matriks A":"Koefisien dari pangkat tertinggi"));form.addView(first);form.addView(schoolText(matrix?"Matriks B":"Nilai x"));form.addView(second);
        android.widget.Spinner operation=new android.widget.Spinner(getContext());
        if(matrix){String[] names={"A + B","A × B","Determinan A","Invers A"};android.widget.ArrayAdapter<String> adapter=new android.widget.ArrayAdapter<>(getContext(),android.R.layout.simple_spinner_item,names);adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);operation.setAdapter(adapter);operation.setContentDescription("Operasi matriks");form.addView(operation);form.addView(schoolText("Kolom: koma atau spasi. Baris: titik koma atau baris baru."));}
        Button run=schoolButton("Hitung matematika");form.addView(run);TextView output=schoolText("");output.setContentDescription("Hasil matematika");form.addView(output);Button back=schoolButton("Kembali ke kalkulator");form.addView(back);back.setOnClickListener(v->closeSchoolForm());
        run.setOnClickListener(v->{try{
            if(matrix){double[][] a=SchoolAlgebra.parseMatrix(first.getText().toString()),result=null;int op=operation.getSelectedItemPosition();
                if(op==2)output.setText("Determinan = "+SchoolMath.fmt(SchoolAlgebra.eliminate(a,false).determinant));
                else {if(op==3)result=SchoolAlgebra.eliminate(a,true).inverse;else {double[][] b=SchoolAlgebra.parseMatrix(second.getText().toString());result=op==0?SchoolAlgebra.add(a,b):SchoolAlgebra.multiply(a,b);}StringBuilder text=new StringBuilder();for(double[] row:result){if(text.length()>0)text.append('\n');for(int i=0;i<row.length;i++){if(i>0)text.append("   ");text.append(SchoolMath.fmt(row[i]));}}output.setText(text);}
            }else{String value=second.getText().toString().trim();if(value.isEmpty())throw new IllegalArgumentException("Isi nilai x.");SchoolAlgebra.Polynomial result=SchoolAlgebra.polynomial(SchoolMath.parseNumbers(first.getText().toString()),Double.parseDouble(value));StringBuilder derivative=new StringBuilder();for(double d:result.derivative){if(derivative.length()>0)derivative.append(", ");derivative.append(SchoolMath.fmt(d));}output.setText("P(x) = "+SchoolMath.fmt(result.value)+"\nKoefisien turunan = "+derivative);}
        }catch(IllegalArgumentException e){output.setText(e.getMessage()==null?"Masukan tidak valid.":e.getMessage());}});
    }
    private TextView schoolText(String text){TextView v=new TextView(getContext());v.setText(text);v.setTextColor(INK);v.setTextSize(11);return v;}
    private android.widget.EditText schoolInput(String description,String value,boolean multiline){
        android.widget.EditText field=new android.widget.EditText(getContext());field.setSingleLine(!multiline);field.setText(value);field.setTextColor(INK);field.setTextSize(11);field.setContentDescription(description);field.setPadding(dp(3),dp(2),dp(3),dp(2));return field;
    }
    private void showSchool(boolean stats){
        if(schoolPanel!=null)column.removeView(schoolPanel);
        schoolPanel=new android.widget.ScrollView(getContext());schoolPanel.setFillViewport(false);schoolPanel.setBackgroundColor(0xfff6f6f4);
        LinearLayout form=new LinearLayout(getContext());form.setPadding(dp(6),dp(4),dp(6),dp(4));form.setOrientation(LinearLayout.VERTICAL);schoolPanel.addView(form);
        form.addView(schoolText(stats?"Statistika":"Persamaan: ax² + bx + c = 0"));
        android.widget.EditText data=schoolInput("Data statistik","",true),a=schoolInput("Koefisien a","1",false),b=schoolInput("Koefisien b","0",false),c=schoolInput("Koefisien c","0",false);
        if(stats){form.addView(schoolText("Data (pisahkan koma atau spasi)"));form.addView(data);}else{form.addView(schoolText("a"));form.addView(a);form.addView(schoolText("b"));form.addView(b);form.addView(schoolText("c"));form.addView(c);}
        Button run=new Button(getContext());run.setText("Hitung");run.setContentDescription("Hitung matematika");run.setAllCaps(false);run.setTextSize(11);form.addView(run);
        TextView output=schoolText("");output.setContentDescription("Hasil matematika");form.addView(output);
        if(stats)form.addView(schoolText("Kuartil: median setiap separuh; median tengah tidak disertakan."));
        Button back=new Button(getContext());back.setText("Kembali");back.setContentDescription("Kembali ke kalkulator");back.setAllCaps(false);back.setTextSize(11);form.addView(back);
        back.setOnClickListener(v->{column.removeView(schoolPanel);schoolPanel=null;body.setVisibility(View.VISIBLE);});
        run.setOnClickListener(v->{try{
            if(stats){SchoolMath.Stats s=SchoolMath.statistics(SchoolMath.parseNumbers(data.getText().toString()));StringBuilder modes=new StringBuilder();for(double value:s.modes){if(modes.length()>0)modes.append(", ");modes.append(SchoolMath.fmt(value));}
                output.setText("n = "+s.n+"\nRata-rata = "+SchoolMath.fmt(s.mean)+"\nMedian = "+SchoolMath.fmt(s.median)+"\nModus = "+(modes.length()==0?"tidak ada":modes)+"\nQ1 = "+SchoolMath.fmt(s.q1)+"\nQ3 = "+SchoolMath.fmt(s.q3)+"\nMin = "+SchoolMath.fmt(s.min)+"; maks = "+SchoolMath.fmt(s.max)+"\nVarians populasi = "+SchoolMath.fmt(s.populationVariance)+"\nSimpangan baku populasi = "+SchoolMath.fmt(s.populationStd)+"\nSimpangan baku sampel = "+(s.sampleStd==null?"tidak terdefinisi":SchoolMath.fmt(s.sampleStd)));
            }else{if(a.getText().toString().trim().isEmpty()||b.getText().toString().trim().isEmpty()||c.getText().toString().trim().isEmpty())throw new IllegalArgumentException("Isi semua koefisien.");
                SchoolMath.Equation eq=SchoolMath.quadratic(Double.parseDouble(a.getText().toString().trim()),Double.parseDouble(b.getText().toString().trim()),Double.parseDouble(c.getText().toString().trim()));
                switch(eq.kind){case "none":output.setText("Tidak ada solusi");break;case "infinite":output.setText("Semua nilai x adalah solusi");break;case "complex":output.setText("x = "+SchoolMath.fmt(eq.real)+" ± "+SchoolMath.fmt(eq.imag)+"i");break;case "two":output.setText("x₁ = "+SchoolMath.fmt(eq.roots[0])+"\nx₂ = "+SchoolMath.fmt(eq.roots[1]));break;default:output.setText("x = "+SchoolMath.fmt(eq.roots[0]));}
            }
        }catch(IllegalArgumentException e){output.setText(e.getMessage()==null?"Masukan tidak valid.":e.getMessage());}});
        body.setVisibility(View.GONE);column.addView(schoolPanel,new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT,0,.94f));
    }
    private void plot(){errorView.setText(graph.setFunction(expression,degrees)?"x,y: −10…10":"Fungsi tidak valid");}
    private void installDrag(View target,boolean resize){
        final float[] start=new float[2];final int[] initial=new int[4];
        target.setOnTouchListener((v,event)->{
            int action=event.getActionMasked();
            if(action==MotionEvent.ACTION_DOWN){FrameLayout.LayoutParams lp=(FrameLayout.LayoutParams)getLayoutParams();if(lp==null)return false;start[0]=event.getRawX();start[1]=event.getRawY();initial[0]=lp.leftMargin;initial[1]=lp.topMargin;initial[2]=getWidth();initial[3]=getHeight();return true;}
            if(action==MotionEvent.ACTION_MOVE){userPositioned=true;int dx=Math.round(event.getRawX()-start[0]),dy=Math.round(event.getRawY()-start[1]);FrameLayout.LayoutParams lp=(FrameLayout.LayoutParams)getLayoutParams();
                if(resize){int minWidth=Math.min(dp(160),parent.getWidth()-initial[0]),minHeight=Math.min(dp(160),parent.getHeight()-initial[1]);lp.width=Math.max(minWidth,Math.min(parent.getWidth()-initial[0],initial[2]+dx));lp.height=Math.max(minHeight,Math.min(parent.getHeight()-initial[1],initial[3]+dy));}
                else {lp.leftMargin=Math.max(0,Math.min(parent.getWidth()-initial[2],initial[0]+dx));lp.topMargin=Math.max(0,Math.min(parent.getHeight()-initial[3],initial[1]+dy));}
                setLayoutParams(lp);return true;}
            return action==MotionEvent.ACTION_UP || action==MotionEvent.ACTION_CANCEL;
        });
    }
}
