package id.minilauncher;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.util.UUID;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class AttendanceShareProviderTest {
    @Test public void temporaryExportIsReadOnlyAndExpires() throws Exception {
        Context context=ApplicationProvider.getApplicationContext();File dir=new File(context.getCacheDir(),"attendance-share");assertTrue(dir.isDirectory()||dir.mkdirs());File file=new File(dir,UUID.randomUUID()+".pdf");try(FileOutputStream out=new FileOutputStream(file)){out.write(new byte[]{37,80,68,70});}
        Uri uri=new Uri.Builder().scheme("content").authority(context.getPackageName()+".attendance-share").appendPath(file.getName()).build();
        try{assertEquals("application/pdf",context.getContentResolver().getType(uri));try(Cursor c=context.getContentResolver().query(uri,new String[]{OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE},null,null,null)){assertNotNull(c);assertTrue(c.moveToFirst());assertEquals("absen.pdf",c.getString(0));assertEquals(4,c.getInt(1));}try(ParcelFileDescriptor fd=context.getContentResolver().openFileDescriptor(uri,"r")){assertNotNull(fd);}try{context.getContentResolver().openFileDescriptor(uri,"w");fail("write access must be denied");}catch(FileNotFoundException expected){}assertTrue(file.setLastModified(System.currentTimeMillis()-AttendanceShareProvider.MAX_AGE_MS-1000));try{context.getContentResolver().openFileDescriptor(uri,"r");fail("expired file must be denied");}catch(FileNotFoundException expected){}Uri invalid=uri.buildUpon().appendPath("extra").build();try{context.getContentResolver().openFileDescriptor(invalid,"r");fail("invalid path must be denied");}catch(FileNotFoundException expected){}}finally{file.delete();}
    }
}
