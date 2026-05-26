import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import java.nio.file.Files;
import java.nio.file.Paths;

public class TestWiki {
    public static void main(String[] args) throws Exception {
        String html = new String(Files.readAllBytes(Paths.get("wiki.html")), "UTF-8");
        Document doc = Jsoup.parse(html);
        Element eventTable = doc.selectFirst("table.eventCalendar");
        System.out.println("eventTable found: " + (eventTable != null));
        if (eventTable != null) {
            Elements fonts = eventTable.select("font[color=red]");
            System.out.println("fonts found: " + fonts.size());
            for (Element font : fonts) {
                String text = font.text().trim();
                System.out.println("font text (" + text.length() + "): " + text.substring(0, Math.min(80, text.length())));
            }
        }
    }
}