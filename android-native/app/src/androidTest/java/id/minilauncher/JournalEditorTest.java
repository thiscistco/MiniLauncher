package id.minilauncher;
import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;
@RunWith(AndroidJUnit4.class)
public final class JournalEditorTest {
    private static View find(View root,String description){if(description.contentEquals(String.valueOf(root.getContentDescription())))return root;if(root instanceof ViewGroup){ViewGroup group=(ViewGroup)root;for(int i=0;i<group.getChildCount();i++){View child=find(group.getChildAt(i),description);if(child!=null)return child;}}return null;}
    @Test public void selectedCellIsUpdatedOnlyOnSendAndNeverMoves(){Context c=ApplicationProvider.getApplicationContext();android.content.SharedPreferences prefs=c.getSharedPreferences("teaching_schedule",Context.MODE_PRIVATE);prefs.edit().clear().commit();try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){scenario.onActivity(activity->{JournalEditor editor=new JournalEditor(activity);assertTrue(editor.select(1,0,0,1));EditText input=(EditText)find(editor,"Kotak tulisan jurnal");input.setText("Aljabar");assertEquals("",new JournalStore(prefs).load(1,0).cells[0][1]);assertFalse(editor.select(1,0,1,1));assertFalse(editor.canLeave());find(editor,"Enter jurnal").performClick();assertEquals("Aljabar",new JournalStore(prefs).load(1,0).cells[0][1]);assertTrue(editor.matches(1,0,0,1));input.setText("Geometri");find(editor,"Kirim jurnal").performClick();assertEquals("Geometri",new JournalStore(prefs).load(1,0).cells[0][1]);assertTrue(editor.matches(1,0,0,1));editor.showSpread(1);assertFalse(input.isEnabled());editor.close();});}finally{prefs.edit().clear().commit();}}
}
