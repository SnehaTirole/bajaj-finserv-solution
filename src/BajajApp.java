import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;

public class BajajApp {

    public static void main(String[] args) {
        try {
            // STEP 1: Generate Webhook
            String generateUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

            // 👇 Your details here
            String jsonInput = "{"
                    + "\"name\":\"Sneha Tirole\","
                    + "\"regNo\":\"0101IT221065\","
                    + "\"email\":\"snehatirole2226@gmail.com\""
                    + "}";

            HttpURLConnection conn = (HttpURLConnection) new URL(generateUrl).openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json; utf-8");
            conn.setDoOutput(true);

            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonInput.getBytes("utf-8");
                os.write(input, 0, input.length);
            }

            Scanner sc = new Scanner(conn.getInputStream(), "UTF-8");
            String response = sc.useDelimiter("\\A").next();
            sc.close();

            System.out.println("Generate Webhook Response: " + response);

            // Extract webhook and accessToken
            String webhook = response.split("\"webhook\":\"")[1].split("\"")[0];
            String accessToken = response.split("\"accessToken\":\"")[1].split("\"")[0];

            System.out.println("Webhook: " + webhook);
            System.out.println("Access Token: " + accessToken);

            // STEP 2: Final SQL Query (Question 1 → odd regNo)
            String finalQuery = "SELECT p.AMOUNT AS SALARY, "
                    + "CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME, "
                    + "TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE, "
                    + "d.DEPARTMENT_NAME "
                    + "FROM PAYMENTS p "
                    + "JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID "
                    + "JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID "
                    + "WHERE DAY(p.PAYMENT_TIME) <> 1 "
                    + "ORDER BY p.AMOUNT DESC LIMIT 1;";

            String submitJson = "{ \"finalQuery\": \"" + finalQuery.replace("\"", "\\\"") + "\" }";

            // STEP 3: Submit Query
            HttpURLConnection conn2 = (HttpURLConnection) new URL(webhook).openConnection();
            conn2.setRequestMethod("POST");
            conn2.setRequestProperty("Content-Type", "application/json; utf-8");
            conn2.setRequestProperty("Authorization", accessToken);
            conn2.setDoOutput(true);

            try (OutputStream os = conn2.getOutputStream()) {
                byte[] input = submitJson.getBytes("utf-8");
                os.write(input, 0, input.length);
            }

            Scanner sc2 = new Scanner(conn2.getInputStream(), "UTF-8");
            String finalResponse = sc2.useDelimiter("\\A").next();
            sc2.close();

            System.out.println("Final Submission Response: " + finalResponse);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
