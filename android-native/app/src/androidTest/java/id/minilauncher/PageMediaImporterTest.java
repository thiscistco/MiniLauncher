package id.minilauncher;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.io.File;
import java.io.FileOutputStream;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class PageMediaImporterTest {
    @Test public void imageAndSelectedPdfPageAreStoredLocally() throws Exception {
        Context context=ApplicationProvider.getApplicationContext();
        File imageSource=File.createTempFile("test-image", ".png",context.getCacheDir());
        File pdfSource=File.createTempFile("test-pdf", ".pdf",context.getCacheDir());
        File copied=null;String imageName=null,pdfName=null;
        try {
            Bitmap bitmap=Bitmap.createBitmap(40,20,Bitmap.Config.ARGB_8888);bitmap.eraseColor(Color.BLUE);
            try(FileOutputStream out=new FileOutputStream(imageSource)){assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG,100,out));}bitmap.recycle();
            copied=PageMediaImporter.copySource(context,Uri.fromFile(imageSource));
            imageName=PageMediaImporter.image(context,copied);assertTrue(new File(context.getFilesDir(),imageName).isFile());
            Bitmap image=BitmapFactory.decodeFile(new File(context.getFilesDir(),imageName).getAbsolutePath());
            assertEquals(40,image.getWidth());assertEquals(20,image.getHeight());image.recycle();
            PdfDocument doc=new PdfDocument();
            try {
                for(int i=1;i<=2;i++) {
                    PdfDocument.Page page=doc.startPage(new PdfDocument.PageInfo.Builder(100,200,i).create());
                    Canvas canvas=page.getCanvas();canvas.drawColor(i==1?Color.RED:Color.GREEN);doc.finishPage(page);
                }
                try(FileOutputStream out=new FileOutputStream(pdfSource)){doc.writeTo(out);}
            } finally {doc.close();}
            assertEquals(2,PageMediaImporter.pageCount(pdfSource));
            pdfName=PageMediaImporter.pdfPage(context,pdfSource,1);
            Bitmap page=BitmapFactory.decodeFile(new File(context.getFilesDir(),pdfName).getAbsolutePath());
            assertNotNull(page);assertTrue(page.getHeight()>page.getWidth());
            int pixel=page.getPixel(page.getWidth()/2,page.getHeight()/2);
            assertTrue("Second page should be green",Color.green(pixel)>Color.red(pixel));page.recycle();
        } finally {
            imageSource.delete();pdfSource.delete();if(copied!=null)copied.delete();
            if(imageName!=null)new File(context.getFilesDir(),imageName).delete();
            if(pdfName!=null)new File(context.getFilesDir(),pdfName).delete();
        }
    }
}
