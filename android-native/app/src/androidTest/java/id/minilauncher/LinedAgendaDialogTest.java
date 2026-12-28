package id.minilauncher;
import android.app.AlertDialog;
import android.graphics.Rect;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.EditText;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.Assert.*;
@RunWith(AndroidJUnit4.class)
public final class LinedAgendaDialogTest {
    private static View find(View v,String description){if(description.contentEquals(v.getContentDescription()==null?"":v.getContentDescription()))return v;if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++){View x=find(g.getChildAt(i),description);if(x!=null)return x;}}return null;}
    private static void tap(View v,float y){long t=SystemClock.uptimeMillis();MotionEvent down=MotionEvent.obtain(t,t,MotionEvent.ACTION_DOWN,5,y,0),up=MotionEvent.obtain(t,t+2,MotionEvent.ACTION_UP,5,y,0);v.dispatchTouchEvent(down);v.dispatchTouchEvent(up);down.recycle();up.recycle();}
    @Test public void manualEditingWorksWithoutModelAndKeepsStoredLines() throws Exception {AtomicReference<AlertDialog> ref=new AtomicReference<>();AtomicReference<String> result=new AtomicReference<>();try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ViewTestUtils.awaitBinderLayout(scenario);scenario.onActivity(a->{AlertDialog d=LinedAgendaDialog.show(a,"Lama","Satu\n\nTiga","",0,true,null,(category,title,body,audio)->{result.set(category+"|"+title+"|"+body);return true;},()->{});ref.set(d);Rect work=a.attendanceWorkBounds(1);WindowManager.LayoutParams p=d.getWindow().getAttributes();float cx=work.width()/36f,cy=work.height()/45f;assertTrue(Math.abs(p.x-(work.left+cx))<=2);assertTrue(Math.abs(p.y-(work.top+cy))<=2);float shadow=Math.max(2,(int)Math.ceil(2*a.getResources().getDisplayMetrics().density));assertTrue(Math.abs(p.width-shadow-34*cx)<=2);assertTrue(Math.abs(p.height-shadow-43*cy)<=2);});InstrumentationRegistry.getInstrumentation().waitForIdleSync();scenario.onActivity(a->{AlertDialog d=ref.get();View root=d.getWindow().getDecorView();EditText input=(EditText)find(root,"Ketik teks pada baris terpilih");View title=find(root,"Judul catatan. Tulis dengan M-Pen atau ketik pada baris terpilih."),body=find(root,"Isi catatan. Pilih baris, lalu tulis atau ketik.");assertNotNull(input);float cellX=a.attendanceWorkBounds(1).width()/36f,cellY=a.attendanceWorkBounds(1).height()/45f;assertTrue(Math.abs(title.getHeight()-2*cellY)<=1);assertTrue(Math.abs(input.getHeight()-4*cellY)<=1);assertTrue(Math.abs(((View)title.getParent()).getWidth()-title.getRight()-2*cellX)<=1);assertTrue(Math.abs(((View)input.getParent()).getWidth()-input.getRight()-2*cellX)<=1);int[] loc=new int[2];input.getLocationOnScreen(loc);Rect work=a.attendanceWorkBounds(1);assertTrue(Math.abs(loc[0]-(work.left+4*cellX))<=2);assertTrue(Math.abs(loc[1]-(work.top+38*cellY))<=2);View pencil=find(root,"Pilih input tulisan"),voice=find(root,"Suara dan dikte"),save=find(root,"Simpan catatan");pencil.getLocationOnScreen(loc);assertTrue(Math.abs(loc[0]-(work.left+cellX))<=2);assertTrue(Math.abs(loc[1]-(work.top+38*cellY))<=2);voice.getLocationOnScreen(loc);assertTrue(Math.abs(loc[1]-(work.top+40*cellY))<=2);save.getLocationOnScreen(loc);assertTrue(Math.abs(loc[0]-(work.left+23*cellX))<=2);assertTrue(Math.abs(loc[1]-(work.top+42*cellY))<=2);assertTrue(input.isEnabled());assertEquals("Satu",input.getText().toString());tap(title,title.getHeight()/2f);assertEquals("Lama",input.getText().toString());input.setText("Baru");float h=a.attendanceWorkBounds(1).height()/45f*2;tap(body,h*2.5f);assertEquals("Tiga",input.getText().toString());input.setText("Empat");find(root,"To Do List").performClick();find(root,"Simpan catatan").performClick();assertEquals("1|Baru|Satu\n\nEmpat",result.get());assertFalse(d.isShowing());});}}
}
