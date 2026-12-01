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
                    String playerID = getPlayerID(player);
                    IO.println("PLAYER ID: " + playerID);
                    IO.println(useFormula(playerID));
                } catch (NullPointerException e) {
                    e.printStackTrace();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } while (!player.equalsIgnoreCase("q"));

    }

    private static String getPlayerID(String player) {
        player = player.replaceAll(" ", "+");
        String urlString = "https://api.bigballsdata.com/v1/players?sport=basketball&league=nba&name=" + player;
        try {
            HttpURLConnection apiConnection = fetchApiResponse(urlString);
            if (apiConnection.getResponseCode() != 200) {
                return null;
            }
            String jsonResponse = readApiResponse(apiConnection);
            JSONParser parser = new JSONParser();
            JSONObject playerData = (JSONObject) parser.parse(jsonResponse);
            JSONArray data = (JSONArray) playerData.get("data");
            return ((JSONObject) data.get(0)).get("id").toString();
        } catch (IOException | ParseException e) {
            throw new RuntimeException(e);
        }
    }

    private static double getStat(String playerID, String stat) {
        String urlString = "https://api.bigballsdata.com/v1/players/" + playerID + "/stats?sport=basketball&season=2026";
        try {
            HttpURLConnection apiConnection = fetchApiResponse(urlString);
            if (apiConnection.getResponseCode() != 200) {
                IO.println("Could not connect");
                return -1;
            }
            String jsonResponse = readApiResponse(apiConnection);
            IO.println(jsonResponse);
            JSONObject root = (JSONObject) new JSONParser().parse(jsonResponse);
            JSONObject data = (JSONObject) root.get("data");
            if (data == null) return -1;
            Object statObject = data.get(stat);
            return statObject == null ? -1 : ((Number) statObject).doubleValue();
        } catch (IOException | ParseException e) {
            throw new RuntimeException(e);
        }
    }

    private static double useFormula(String playerID) {
        double ppg = getStat(playerID, "ppg");
        double rpg = getStat(playerID, "rpg");
        double apg = getStat(playerID, "apg");
        return 5 * Math.log(ppg) + 3 * Math.log(rpg) + 3 * Math.log(apg);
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
