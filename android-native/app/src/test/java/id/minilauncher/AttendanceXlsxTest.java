package id.minilauncher;
import org.json.JSONObject;
import org.junit.Test;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import static org.junit.Assert.*;

public final class AttendanceXlsxTest {
    private static void put(ZipOutputStream z,String name,String text)throws IOException{z.putNextEntry(new ZipEntry(name));z.write(text.getBytes(StandardCharsets.UTF_8));z.closeEntry();}
    private static byte[] fixture(String sheet,String strings)throws IOException{ByteArrayOutputStream b=new ByteArrayOutputStream();try(ZipOutputStream z=new ZipOutputStream(b)){
        put(z,"xl/workbook.xml","<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\"><sheets><sheet name=\"Kelas\" sheetId=\"1\" r:id=\"rId2\"/></sheets></workbook>");
        put(z,"xl/_rels/workbook.xml.rels","<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\"><Relationship Id=\"rId2\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"/xl/worksheets/sheet1.xml\"/></Relationships>");put(z,"xl/worksheets/sheet1.xml",sheet);if(strings!=null)put(z,"xl/sharedStrings.xml",strings);}return b.toByteArray();}
    private static String sheet(String cells){return "<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\"><sheetData>"+cells+"</sheetData></worksheet>";}
    @Test public void exportAndImportPreservesTextAndStudentCount()throws Exception{JSONObject d=AttendanceData.empty();String c=AttendanceData.addClass(d,"XI A"),p=AttendanceData.addPeriod(d,c,"Jan–Mar",31);AttendanceData.addStudent(d,c,"001234","=1+2 & <Ayu>","P");String id=AttendanceData.classById(d,c).getJSONArray("students").getJSONObject(0).getString("id");AttendanceData.setMark(d,c,p,id,31,"S");byte[] xlsx=AttendanceXlsx.export(d,c,p);List<String[]> got=AttendanceXlsx.parseStudents(xlsx);assertEquals(1,got.size());assertArrayEquals(new String[]{"001234","=1+2 & <Ayu>","P"},got.get(0));}
    @Test public void readsSharedAndInlineStrings()throws Exception{String s="<sst xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\"><si><t>NISN</t></si><si><t>Nama</t></si><si><t>L/P</t></si><si><r><t>Dewi</t></r><r><t> Sari</t></r></si></sst>";String body="<row r=\"1\"><c r=\"A1\" t=\"s\"><v>0</v></c><c r=\"B1\" t=\"s\"><v>1</v></c><c r=\"C1\" t=\"s\"><v>2</v></c></row><row r=\"2\"><c r=\"A2\" t=\"inlineStr\"><is><t>00012</t></is></c><c r=\"B2\" t=\"s\"><v>3</v></c><c r=\"C2\" t=\"inlineStr\"><is><t>P</t></is></c></row>";assertArrayEquals(new String[]{"00012","Dewi Sari","P"},AttendanceXlsx.parseStudents(fixture(sheet(body),s)).get(0));}
    @Test public void rejectsScientificNisnAndExcessiveNesting()throws Exception{String head="<row><c r=\"A1\" t=\"inlineStr\"><is><t>NISN</t></is></c><c r=\"B1\" t=\"inlineStr\"><is><t>Nama</t></is></c><c r=\"C1\" t=\"inlineStr\"><is><t>L/P</t></is></c></row>";String row="<row><c r=\"A2\"><v>1.2E9</v></c><c r=\"B2\" t=\"inlineStr\"><is><t>Ayu</t></is></c><c r=\"C2\" t=\"inlineStr\"><is><t>P</t></is></c></row>";for(byte[] bad:new byte[][]{fixture(sheet(head+row),null),fixture(sheet("<x>".repeat(130)+"</x>".repeat(130)),null)}){try{AttendanceXlsx.parseStudents(bad);fail();}catch(IOException expected){}}}
    @Test public void rejectsExternalEntitiesFormulasAndInflation()throws Exception{String head="<row><c r=\"A1\" t=\"inlineStr\"><is><t>NISN</t></is></c><c r=\"B1\" t=\"inlineStr\"><is><t>Nama</t></is></c><c r=\"C1\" t=\"inlineStr\"><is><t>L/P</t></is></c></row>";String row="<row><c r=\"A2\"><f>1+1</f><v>2</v></c><c r=\"B2\" t=\"inlineStr\"><is><t>Ayu</t></is></c><c r=\"C2\" t=\"inlineStr\"><is><t>P</t></is></c></row>";for(byte[] bad:new byte[][]{fixture(sheet(head+row),null),fixture("<!DOCTYPE worksheet [<!ENTITY e SYSTEM 'file:///etc/passwd'>]>"+sheet(head),null),fixture(sheet(head+" ".repeat(1024*1024)),null),"not zip".getBytes(StandardCharsets.UTF_8)}){try{AttendanceXlsx.parseStudents(bad);fail();}catch(IOException expected){}}}
}
