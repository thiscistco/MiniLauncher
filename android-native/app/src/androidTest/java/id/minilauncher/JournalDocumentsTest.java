package id.minilauncher;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Rect;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.zip.ZipInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import static org.junit.Assert.*;
@RunWith(AndroidJUnit4.class)
public final class JournalDocumentsTest {
    @Test public void allSpreadsExportAsTextAndUnreadableDataIsRejected() throws Exception {Context c=ApplicationProvider.getApplicationContext();android.content.SharedPreferences prefs=c.getSharedPreferences("teaching_schedule",Context.MODE_PRIVATE);prefs.edit().clear().commit();JournalStore store=new JournalStore(prefs);JournalStore.Page one=store.load(1,0);one.date="01/01/2026";one.cells[0][1]="=1+1 & <tes>";assertTrue(store.save(1,0,one));JournalStore.Page four=store.load(4,1);four.cells[8][2]="Terakhir";assertTrue(store.save(4,1,four));List<JournalDocuments.Table> tables=JournalDocuments.snapshot(c,2);assertEquals(10,tables.size());assertEquals(9,tables.get(9).rows);byte[] file=JournalDocuments.xlsx(tables);String sheet="";try(ZipInputStream zip=new ZipInputStream(new ByteArrayInputStream(file))){java.util.zip.ZipEntry e;while((e=zip.getNextEntry())!=null)if(e.getName().equals("xl/worksheets/sheet1.xml")){ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] buffer=new byte[4096];int n;while((n=zip.read(buffer))!=-1)out.write(buffer,0,n);sheet=new String(out.toByteArray(),StandardCharsets.UTF_8);}}assertTrue(sheet.contains("=1+1 &amp; &lt;tes&gt;"));assertTrue(sheet.contains("Terakhir"));assertFalse(sheet.contains("<f>"));Bitmap image=Bitmap.createBitmap(595,842,Bitmap.Config.ARGB_8888);JournalDocuments.draw(new Canvas(image),new Rect(24,24,571,818),4,tables);image.recycle();prefs.edit().putString("journal_page_v1:3","broken").commit();try{JournalDocuments.snapshot(c,2);fail("Unreadable table must not be omitted");}catch(java.io.IOException expected){}prefs.edit().clear().commit();}
}
