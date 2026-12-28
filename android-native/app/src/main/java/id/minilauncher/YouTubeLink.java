package id.minilauncher;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
/** Extract only a public YouTube video ID; never accept arbitrary WebView URLs. */
final class YouTubeLink {
    static String videoId(String input){
        if(input==null)return null;String value=input.trim();if(value.matches("[A-Za-z0-9_-]{11}"))return value;
        try{URI uri=new URI(value);String host=uri.getHost();if(!"https".equalsIgnoreCase(uri.getScheme())||host==null||uri.getUserInfo()!=null||(uri.getPort()!=-1&&uri.getPort()!=443))return null;host=host.toLowerCase(java.util.Locale.ROOT);String path=uri.getPath(),id=null;if("youtu.be".equals(host)){if(path!=null&&path.matches("/[A-Za-z0-9_-]{11}/?"))id=path.substring(1,12);}else if("youtube.com".equals(host)||"www.youtube.com".equals(host)||"m.youtube.com".equals(host)||"www.youtube-nocookie.com".equals(host)){if(path!=null&&path.matches("/(embed|shorts|live)/[A-Za-z0-9_-]{11}/?"))id=path.split("/")[2];else if("/watch".equals(path)&&uri.getRawQuery()!=null)for(String part:uri.getRawQuery().split("&")){String[] kv=part.split("=",2);if(kv.length==2&&"v".equals(kv[0])){id=URLDecoder.decode(kv[1],StandardCharsets.UTF_8.name());break;}}}return id!=null&&id.matches("[A-Za-z0-9_-]{11}")?id:null;}catch(Exception e){return null;}
    }
    private YouTubeLink(){}
}
