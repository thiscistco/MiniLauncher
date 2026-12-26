package id.minilauncher;

import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class CalculatorWindowTest {
    private static Object field(Object object,String name){try{Field f=object.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(object);}catch(Exception e){throw new AssertionError(e);}}
    private static View find(View root,String description){
        if(description.contentEquals(root.getContentDescription()==null?"":root.getContentDescription()))return root;
        if(root instanceof ViewGroup){ViewGroup g=(ViewGroup)root;for(int i=0;i<g.getChildCount();i++){View found=find(g.getChildAt(i),description);if(found!=null)return found;}}
        return null;
    }
    private static void move(View target,float dx,float dy){
        long t=SystemClock.uptimeMillis();MotionEvent a=MotionEvent.obtain(t,t,MotionEvent.ACTION_DOWN,10,10,0),m=MotionEvent.obtain(t,t+20,MotionEvent.ACTION_MOVE,10+dx,10+dy,0),u=MotionEvent.obtain(t,t+40,MotionEvent.ACTION_UP,10+dx,10+dy,0);
        target.dispatchTouchEvent(a);target.dispatchTouchEvent(m);target.dispatchTouchEvent(u);a.recycle();m.recycle();u.recycle();
    }
    @Test public void calculatorCanEvaluateMoveResizeAndMinimize() throws Exception {
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){
            ViewTestUtils.awaitBinderLayout(scenario);
            scenario.onActivity(activity->{
                Button toggle=(Button)field(activity,"geometryToggle"),dock=(Button)field(activity,"calculatorDock");
                assertEquals(View.INVISIBLE,dock.getVisibility());toggle.performClick();assertEquals(View.VISIBLE,dock.getVisibility());dock.performClick();
                toggle.performClick();assertEquals(View.INVISIBLE,dock.getVisibility());
            });
            androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            scenario.onActivity(activity->{
                CalculatorWindow calculator=(CalculatorWindow)field(activity,"calculatorWindow");assertEquals(View.VISIBLE,calculator.getVisibility());
                FrameLayout root=(FrameLayout)field(activity,"root");FrameLayout.LayoutParams bounds=(FrameLayout.LayoutParams)calculator.getLayoutParams();
                float sx=root.getWidth()/960f,sy=root.getHeight()/600f;
                assertTrue(bounds.leftMargin>=506.1f*sx-1);assertTrue(bounds.leftMargin+bounds.width<=(506.1f+36*10.2f)*sx+1);
                assertTrue(bounds.topMargin>=97.2f*sy-1);assertTrue(bounds.topMargin+bounds.height<=(97.2f+45*9.5f)*sy+1);
                for(String name:new String[]{"sin","9","0",")","="}){View key=find(calculator,name);assertNotNull(name,key);key.performClick();}
                assertEquals(1.0,Double.parseDouble(((TextView)field(calculator,"expressionView")).getText().toString()),1e-10);
                FrameLayout.LayoutParams p=(FrameLayout.LayoutParams)calculator.getLayoutParams();int before=p.leftMargin;
                ViewGroup column=(ViewGroup)calculator.getChildAt(0);ViewGroup header=(ViewGroup)column.getChildAt(0);move(header.getChildAt(0),-50,20);
                assertTrue(((FrameLayout.LayoutParams)calculator.getLayoutParams()).leftMargin<before);
                View grip=find(calculator,"Geser untuk mengubah ukuran kalkulator");assertNotNull(grip);move(grip,20,20);
                find(calculator,"Minimalkan kalkulator").performClick();assertEquals(View.INVISIBLE,calculator.getVisibility());
                Button minimized=(Button)field(activity,"calculatorMinimized");assertEquals(View.VISIBLE,minimized.getVisibility());minimized.performClick();assertEquals(View.VISIBLE,calculator.getVisibility());
                find(calculator,"Tutup kalkulator").performClick();assertEquals(View.INVISIBLE,calculator.getVisibility());
            });
        }
    }
    @Test public void historyAndCursorSurviveReopening() throws Exception {
        android.content.Context context=androidx.test.core.app.ApplicationProvider.getApplicationContext();
        android.content.SharedPreferences prefs=context.getSharedPreferences("calculator_history",android.content.Context.MODE_PRIVATE);prefs.edit().clear().commit();
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){
            ViewTestUtils.awaitBinderLayout(scenario);
            scenario.onActivity(a->{((Button)field(a,"geometryToggle")).performClick();((Button)field(a,"calculatorDock")).performClick();});
            androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            scenario.onActivity(a->{CalculatorWindow calc=(CalculatorWindow)field(a,"calculatorWindow");
                for(String key:new String[]{"1","+","2","="})find(calc,key).performClick();
                find(calc,"Riwayat sebelumnya").performClick();assertEquals("1+2",((TextView)field(calc,"expressionView")).getText().toString());
                find(calc,"Kursor ke kiri").performClick();find(calc,"Hapus karakter").performClick();assertEquals("1│2",((TextView)field(calc,"expressionView")).getText().toString());
                find(calc,"0").performClick();find(calc,"Kursor ke kanan").performClick();assertEquals("102",((TextView)field(calc,"expressionView")).getText().toString());
            });
            scenario.recreate();ViewTestUtils.awaitBinderLayout(scenario);
            scenario.onActivity(a->{((Button)field(a,"geometryToggle")).performClick();((Button)field(a,"calculatorDock")).performClick();});
            androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            scenario.onActivity(a->{CalculatorWindow calc=(CalculatorWindow)field(a,"calculatorWindow");find(calc,"Riwayat sebelumnya").performClick();assertEquals("1+2",((TextView)field(calc,"expressionView")).getText().toString());});
        } finally {prefs.edit().clear().commit();}
    }

    @Test public void graphModePlotsAndReturnsToCalculation() throws Exception {
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){
            ViewTestUtils.awaitBinderLayout(scenario);
            scenario.onActivity(a->{((Button)field(a,"geometryToggle")).performClick();((Button)field(a,"calculatorDock")).performClick();});
            androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            scenario.onActivity(a->{CalculatorWindow calc=(CalculatorWindow)field(a,"calculatorWindow");
                find(calc,"Buka grafik").performClick();for(String key:new String[]{"x","x²","="})find(calc,key).performClick();
                CalculatorGraph graph=(CalculatorGraph)field(calc,"graph");assertEquals(View.VISIBLE,graph.getVisibility());
                assertEquals("x,y: −10…10",((TextView)field(calc,"errorView")).getText().toString());
                find(calc,"Tutup grafik").performClick();assertEquals(View.INVISIBLE,graph.getVisibility());
                find(calc,"Bersihkan").performClick();for(String key:new String[]{"2","+","2","="})find(calc,key).performClick();
                assertEquals(4,Double.parseDouble(((TextView)field(calc,"expressionView")).getText().toString()),1e-10);
            });
        }
    }

    @Test public void schoolStatisticsAndEquationForms() throws Exception {
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){
            ViewTestUtils.awaitBinderLayout(scenario);
            scenario.onActivity(a->{((Button)field(a,"geometryToggle")).performClick();((Button)field(a,"calculatorDock")).performClick();});
            androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            scenario.onActivity(a->{CalculatorWindow calc=(CalculatorWindow)field(a,"calculatorWindow");find(calc,"Statistika").performClick();
                ((android.widget.EditText)find(calc,"Data statistik")).setText("1,2,2,3,4");find(calc,"Hitung matematika").performClick();
                String result=((TextView)find(calc,"Hasil matematika")).getText().toString();assertTrue(result.contains("Rata-rata = 2.4"));assertTrue(result.contains("Q1 = 1.5"));
                find(calc,"Kembali ke kalkulator").performClick();find(calc,"Persamaan kuadrat").performClick();
                ((android.widget.EditText)find(calc,"Koefisien a")).setText("1");((android.widget.EditText)find(calc,"Koefisien b")).setText("-3");((android.widget.EditText)find(calc,"Koefisien c")).setText("2");
                find(calc,"Hitung matematika").performClick();result=((TextView)find(calc,"Hasil matematika")).getText().toString();assertTrue(result.contains("x₁ = 1"));assertTrue(result.contains("x₂ = 2"));
            });
        }
    }

    @Test public void vectorsAndCircleForms() throws Exception {
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){
            ViewTestUtils.awaitBinderLayout(scenario);
            scenario.onActivity(a->{((Button)field(a,"geometryToggle")).performClick();((Button)field(a,"calculatorDock")).performClick();});
            androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            scenario.onActivity(a->{CalculatorWindow calc=(CalculatorWindow)field(a,"calculatorWindow");find(calc,"Materi SMA lainnya").performClick();find(calc,"Vektor").performClick();find(calc,"Hitung matematika").performClick();
                String result=((TextView)find(calc,"Hasil matematika")).getText().toString();assertTrue(result.contains("A · B = 0"));assertTrue(result.contains("Sudut = 90"));
                find(calc,"Kembali ke kalkulator").performClick();find(calc,"Materi SMA lainnya").performClick();find(calc,"Lingkaran, busur & juring").performClick();find(calc,"Hitung matematika").performClick();
                result=((TextView)find(calc,"Hasil matematika")).getText().toString();assertTrue(result.contains("Keliling = 6.2831853"));assertTrue(result.contains("Luas juring = 0.78539816"));
            });
        }
    }

    @Test public void sequenceAndCombinatoricsForms() throws Exception {
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){
            ViewTestUtils.awaitBinderLayout(scenario);
            scenario.onActivity(a->{((Button)field(a,"geometryToggle")).performClick();((Button)field(a,"calculatorDock")).performClick();});
            androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            scenario.onActivity(a->{CalculatorWindow calc=(CalculatorWindow)field(a,"calculatorWindow");find(calc,"Materi SMA lainnya").performClick();find(calc,"Barisan dan deret").performClick();find(calc,"Hitung matematika").performClick();
                String result=((TextView)find(calc,"Hasil matematika")).getText().toString();assertTrue(result.contains("Suku ke-n = 11"));assertTrue(result.contains("Jumlah n suku = 35"));
                find(calc,"Kembali ke kalkulator").performClick();find(calc,"Materi SMA lainnya").performClick();find(calc,"Permutasi dan kombinasi").performClick();find(calc,"Hitung matematika").performClick();
                result=((TextView)find(calc,"Hasil matematika")).getText().toString();assertTrue(result.contains("Kombinasi = 10"));
            });
        }
    }

    @Test public void bivariateAndTransformForms() throws Exception {
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){
            ViewTestUtils.awaitBinderLayout(scenario);
            scenario.onActivity(a->{((Button)field(a,"geometryToggle")).performClick();((Button)field(a,"calculatorDock")).performClick();});
            androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            scenario.onActivity(a->{CalculatorWindow calc=(CalculatorWindow)field(a,"calculatorWindow");find(calc,"Materi SMA lainnya").performClick();find(calc,"Statistika bivariat").performClick();
                ((android.widget.EditText)find(calc,"Data X")).setText("1,2,3,4");((android.widget.EditText)find(calc,"Data Y")).setText("3,5,7,9");find(calc,"Hitung matematika").performClick();
                String result=((TextView)find(calc,"Hasil matematika")).getText().toString();assertTrue(result.contains("Regresi Y atas X = y = 2"));assertTrue(result.contains("Korelasi r = 1"));
                find(calc,"Kembali ke kalkulator").performClick();find(calc,"Materi SMA lainnya").performClick();find(calc,"Transformasi geometri").performClick();find(calc,"Hitung matematika").performClick();
                result=((TextView)find(calc,"Hasil matematika")).getText().toString();assertTrue(result.contains("Titik hasil = (2"));
            });
        }
    }

    @Test public void calculusFormUsesApproximationsAndRejectsUndefinedSamples() throws Exception {
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){
            ViewTestUtils.awaitBinderLayout(scenario);
            scenario.onActivity(a->{((Button)field(a,"geometryToggle")).performClick();((Button)field(a,"calculatorDock")).performClick();});
            androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            scenario.onActivity(a->{CalculatorWindow calc=(CalculatorWindow)field(a,"calculatorWindow");find(calc,"Materi SMA lainnya").performClick();find(calc,"Kalkulus numerik").performClick();find(calc,"Hitung matematika").performClick();
                String result=((TextView)find(calc,"Hasil matematika")).getText().toString();assertTrue(result.contains("Selisih tengah ≈ 4"));assertTrue(result.contains("bukan bukti"));
                ((android.widget.Spinner)find(calc,"Operasi kalkulus")).setSelection(2);((android.widget.EditText)find(calc,"Titik atau batas awal")).setText("0");find(calc,"Hitung matematika").performClick();
                result=((TextView)find(calc,"Hasil matematika")).getText().toString();assertTrue(result.contains("Integral ≈ 9"));
                ((android.widget.EditText)find(calc,"Fungsi kalkulus")).setText("1/x");find(calc,"Hitung matematika").performClick();result=((TextView)find(calc,"Hasil matematika")).getText().toString();assertTrue(result.contains("tidak terdefinisi"));
            });
        }
    }

    @Test public void linearSystemFormSolvesUniqueCase() throws Exception {
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){
            ViewTestUtils.awaitBinderLayout(scenario);
            scenario.onActivity(a->{((Button)field(a,"geometryToggle")).performClick();((Button)field(a,"calculatorDock")).performClick();});
            androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            scenario.onActivity(a->{CalculatorWindow calc=(CalculatorWindow)field(a,"calculatorWindow");find(calc,"Materi SMA lainnya").performClick();find(calc,"Sistem persamaan linear").performClick();find(calc,"Hitung matematika").performClick();
                String result=((TextView)find(calc,"Hasil matematika")).getText().toString();assertTrue(result.contains("x1 ≈ 2"));assertTrue(result.contains("x2 ≈ 1"));
            });
        }
    }

}
