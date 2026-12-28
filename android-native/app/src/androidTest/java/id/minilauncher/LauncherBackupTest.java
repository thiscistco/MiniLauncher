package id.minilauncher;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import static org.junit.Assert.*;
@RunWith(AndroidJUnit4.class)
public final class LauncherBackupTest {
    @Test public void roundTripIncludesAudioAndRejectsDamageWithoutChangingData() throws Exception {
        Context base=ApplicationProvider.getApplicationContext();File dir=new File(base.getCacheDir(),"backup-test-"+System.nanoTime());assertTrue(dir.mkdirs());String prefix="backup-test-"+System.nanoTime();Context isolated=new ContextWrapper(base){@Override public File getFilesDir(){return dir;}@Override public SharedPreferences getSharedPreferences(String name,int mode){return base.getSharedPreferences(prefix+name,mode);}};
        try{for(String name:LauncherBackup.PREFS)isolated.getSharedPreferences(name,0).edit().clear().commit();String audio="note-test123.audio";byte[] sound={1,2,3,4};try(FileOutputStream out=new FileOutputStream(new File(dir,audio))){out.write(sound);}SharedPreferences agenda=isolated.getSharedPreferences("agenda_v1",0);agenda.edit().putString("agenda_titles_0","[{\"title\":\"note-fake.audio\",\"body\":\"Isi\",\"audio\":\""+audio+"\"}]").commit();isolated.getSharedPreferences("binder_state",0).edit().putInt("font",3).commit();byte[] backup=LauncherBackup.exportData(isolated);assertTrue(backup.length>0);LauncherBackup.Data data=LauncherBackup.parse(new ByteArrayInputStream(backup));agenda.edit().clear().commit();new File(dir,audio).delete();LauncherBackup.restore(isolated,data);assertTrue(Arrays.equals(sound,read(new File(dir,audio))));assertTrue(agenda.getString("agenda_titles_0","").contains("Isi"));assertEquals(3,isolated.getSharedPreferences("binder_state",0).getInt("font",0));try{LauncherBackup.parse(new ByteArrayInputStream("{}".getBytes(StandardCharsets.UTF_8)));fail("invalid backup");}catch(Exception expected){}assertTrue(agenda.getString("agenda_titles_0","").contains("Isi"));try(FileOutputStream out=new FileOutputStream(new File(dir,audio))){out.write(9);}try{LauncherBackup.restore(isolated,data);fail("file conflict");}catch(IOException expected){}assertEquals(9,read(new File(dir,audio))[0]);}finally{for(String name:LauncherBackup.PREFS)isolated.getSharedPreferences(name,0).edit().clear().commit();File[] files=dir.listFiles();if(files!=null)for(File f:files)f.delete();dir.delete();}
    }
    private static byte[] read(File file)throws IOException{try(FileInputStream in=new FileInputStream(file);ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] b=new byte[100];int n;while((n=in.read(b))!=-1)out.write(b,0,n);return out.toByteArray();}}
}
