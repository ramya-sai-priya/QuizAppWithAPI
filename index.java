import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;
import org.json.*;

public class QuizAppWithAPI {
    private static final String API_URL = "https://opentdb.com/api.php?amount=5&type=multiple";

    public static void main(String[] args) {
        try {
            JSONArray questions = fetchQuestions();
            if (questions == null) {
                System.out.println("Failed to fetch questions. Exiting.");
                return;
            }

            Scanner sc = new Scanner(System.in);
            int score = 0;

            for (int i = 0; i < questions.length(); i++) {
                JSONObject q = questions.getJSONObject(i);
                String question = htmlUnescape(q.getString("question"));
                String correct = htmlUnescape(q.getString("correct_answer"));

                JSONArray incorrectArr = q.getJSONArray("incorrect_answers");
                List<String> options = new ArrayList<>();
                for (int j = 0; j < incorrectArr.length(); j++) {
                    options.add(htmlUnescape(incorrectArr.getString(j)));
                }
                options.add(correct);
                Collections.shuffle(options);

                System.out.println("\nQ" + (i+1) + ": " + question);

                char optionChar = 'a';
                Map<Character, String> choiceMap = new LinkedHashMap<>();
                for (String opt : options) {
                    choiceMap.put(optionChar, opt);
                    System.out.println(optionChar + ") " + opt);
                    optionChar++;
                }

                System.out.print("Your answer (a–d): ");
                char ans = sc.next().toLowerCase().charAt(0);

                String selected = choiceMap.getOrDefault(ans, "");
                if (selected.equals(correct)) {
                    System.out.println("✅ Correct!");
                    score++;
                } else {
                    System.out.println("❌ Wrong! Correct answer: " + correct);
                }
            }

            System.out.println("\n--- Quiz Over ---");
            System.out.println("Your Score: " + score + "/" + questions.length());
            sc.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static JSONArray fetchQuestions() {
        try {
            URL url = new URL(API_URL);
            HttpURLConnection conn = (HttpURLConnection)url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Accept", "application/json");

            if (conn.getResponseCode() != 200) {
                System.out.println("HTTP Error: " + conn.getResponseCode());
                return null;
            }

            BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
            br.close();
            conn.disconnect();

            JSONObject json = new JSONObject(sb.toString());
            if (json.getInt("response_code") != 0) {
                System.out.println("API Error code: " + json.getInt("response_code"));
                return null;
            }

            return json.getJSONArray("results");
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static String htmlUnescape(String text) {
        return text.replaceAll("&quot;", "\"")
                   .replaceAll("&#039;", "'")
                   .replaceAll("&amp;", "&")
                   .replaceAll("&lt;", "<")
                   .replaceAll("&gt;", ">");
    }
}
