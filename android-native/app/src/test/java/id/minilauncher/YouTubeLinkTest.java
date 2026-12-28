package id.minilauncher;
import org.junit.Test;
import static org.junit.Assert.*;
public final class YouTubeLinkTest {
 @Test public void acceptsOnlyYoutubeVideoLinks(){String id="dQw4w9WgXcQ";for(String s:new String[]{id,"https://youtu.be/"+id,"https://www.youtube.com/watch?v="+id+"&t=42","https://m.youtube.com/shorts/"+id,"https://www.youtube-nocookie.com/embed/"+id})assertEquals(id,YouTubeLink.videoId(s));for(String s:new String[]{"javascript:alert(1)","http://youtu.be/"+id,"https://youtube.com.attacker.test/watch?v="+id,"https://youtube.com@attacker.test/watch?v="+id,"https://www.youtube.com:444/watch?v="+id,"https://youtu.be/abc","https://youtube.com/embed/"+id+"/extra",null})assertNull(YouTubeLink.videoId(s));}
}
