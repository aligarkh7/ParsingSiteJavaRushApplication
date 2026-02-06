package testproject.parsingsitejavarush;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.web.client.RestTemplate;

import java.io.*;
import java.nio.charset.StandardCharsets;

@SpringBootApplication
public class ParsingSiteJavaRushApplication {

    static boolean isStarted = false;
    static boolean isError = false;

    static int level = 1;
    static int lecture = 1;

    static final String url = "https://javarush.com/quests/lectures/ru.javarush.java.spring.lecture.level{level}.lecture{lecture}";

    static RestTemplate restTemplate = new RestTemplate();

    static {
        restTemplate.getMessageConverters().removeIf(
                c -> c instanceof StringHttpMessageConverter
        );
        restTemplate.getMessageConverters().add(
                new StringHttpMessageConverter(StandardCharsets.UTF_8)
        );
    }

    public static void main(String[] args) throws IOException {

        File file = new File("./src/main/resources/javarush.java.spring.lecture.md");
        FileWriter fw = new FileWriter(file, true);
        BufferedWriter bw = new BufferedWriter(fw);

        ResponseEntity<String> response;
        Document document;

        String urlTemp;

        while(!isError){
            try {
                urlTemp = nextPage();

                response = restTemplate.getForEntity(urlTemp, String.class);
                document = Jsoup.parse(response.getBody());
                System.out.println("- [ ] [" + document.title() + "]("+urlTemp+")");
                bw.write("- [ ] [" + document.title() + "]("+urlTemp+")");
                bw.flush();
                bw.newLine();

            }catch (Exception e){
                System.out.println(e.getMessage() + " 404");
                bw.close();
                break;
            }
        }

        bw.close();
    }

    private static String nextPage() {
        if (!isStarted) {
            isStarted = true;
        } else {
            if (lecture == 10) {
                nextLevel();
            }
            nextLecture();
        }

        return url
                .replace("{level}", numberToString(level))
                .replace("{lecture}", numberToString(lecture));
    }

    private static void nextLevel() {
        if (level <= 0) {
            level = 1;
        }
        level++;
    }

    private static void nextLecture() {
        if (lecture >= 10 || lecture < 1) {
            lecture = 1;
        } else {
            lecture++;
        }
    }

    private static String numberToString(int number) {
        String result = String.valueOf(number);
        if (result.length() < 2) {
            return "0" + result;
        }
        return result;
    }
}
