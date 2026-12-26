package id.minilauncher;
import android.content.Context;
import android.graphics.pdf.PdfRenderer;
import android.graphics.pdf.PdfDocument;
import android.graphics.Rect;
import android.os.CancellationSignal;
import android.os.ParcelFileDescriptor;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.io.File;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class AttendancePrintAdapterTest {
    @Test public void createsTwoPagePdf() throws Exception {
        Context context=ApplicationProvider.getApplicationContext();JSONObject data=AttendanceData.empty();String c=AttendanceData.addClass(data,"Kelas"),p=AttendanceData.addPeriod(data,c,"Jan–Mar",30);AttendanceData.addStudent(data,c,"00123","Ayu","P");AttendancePrintPlan plan=AttendancePrintPlan.create(data,c,p);AttendancePrintAdapter adapter=new AttendancePrintAdapter(context,plan);File file=new File(context.getCacheDir(),"attendance-print-test.pdf");
        try{InstrumentationRegistry.getInstrumentation().runOnMainSync(()->{PdfDocument document=new PdfDocument();try{for(int i=0;i<2;i++){PdfDocument.Page page=document.startPage(new PdfDocument.PageInfo.Builder(842,595,i).create());adapter.draw(page.getCanvas(),new Rect(36,36,806,559),i,new CancellationSignal());document.finishPage(page);}try(java.io.FileOutputStream out=new java.io.FileOutputStream(file)){document.writeTo(out);}}catch(Exception e){throw new AssertionError(e);}finally{document.close();}});try(ParcelFileDescriptor read=ParcelFileDescriptor.open(file,ParcelFileDescriptor.MODE_READ_ONLY);PdfRenderer pdf=new PdfRenderer(read)){assertEquals(2,pdf.getPageCount());}}finally{file.delete();}
    }
}
