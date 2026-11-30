import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import javax.net.ssl.HttpsURLConnection;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.*;

public class Main {

    static void main(String[] args) {
            String player = "";
            do {
                try {
                    IO.println("===============================================");
                    player = IO.readln("Enter player (q to quit):\n");
                    if (player.equalsIgnoreCase("q")) {
                        break;
                    }
                    JSONObject playerIDData = (JSONObject) getPlayerID(player);
                    if (playerIDData != null) {
                        JSONArray data = (JSONArray) playerIDData.get("data");
                        String playerID = ((JSONObject) data.get(0)).get("id").toString();
                        IO.println("Player ID: " + playerID);
                    } else {
                        IO.println("jsonobject is null");
                    }
                } catch (NullPointerException e) {
                    e.printStackTrace();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } while (!player.equalsIgnoreCase("q"));

    }

    private static JSONObject getPlayerID(String player) {
        player = player.replaceAll(" ", "+");
        String urlString = "https://api.bigballsdata.com/v1/players?sport=basketball&league=nba&name=" + player;
        try {
            HttpURLConnection apiConnection = fetchApiResponse(urlString);
            if (apiConnection.getResponseCode() != 200) {
                return null;
            }
            String jsonResponse = readApiResponse(apiConnection);
            JSONParser parser = new JSONParser();
            return (JSONObject) parser.parse(jsonResponse);
        } catch (IOException | ParseException e) {
            throw new RuntimeException(e);
        }
    }

    private static String readApiResponse(HttpURLConnection apiConnection) {
        try {
            StringBuilder resultJson = new StringBuilder();
            BufferedReader br = new BufferedReader(new InputStreamReader(apiConnection.getInputStream()));
            String line;
            while ((line = br.readLine()) != null) {
                resultJson.append(line);
            }
            br.close();
            return resultJson.toString();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static HttpURLConnection fetchApiResponse(String urlString) {
        try {
            URI uri = new URI(urlString);
            URL url = uri.toURL();
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Authorization", "Bearer " + System.getenv("API_KEY"));
            connection.setRequestProperty("Accept", "application/json");
            return connection;
        } catch (IOException | URISyntaxException e) {
            throw new RuntimeException(e);
        }
    }

}
