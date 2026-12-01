import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import javax.net.ssl.HttpsURLConnection;
import java.io.*;
import java.net.*;
import java.util.ArrayList;

public class Main {

    static void main(String[] args) {
            String player = "";
            ArrayList<String> topTen = new ArrayList<String>();
            ArrayList<Double> topTenScores = new ArrayList<Double>();
            try (BufferedReader br = new BufferedReader(new FileReader("players.txt"))) {
                while ((player = br.readLine()) != null) {
                    try {
                        String playerID = getPlayerID(player);
                        updateTopTen(topTen, topTenScores, player, playerID);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                }
            } catch (IOException e) {
                e.printStackTrace();
            }
            for (int i = 0; i < 10; i++) {
                IO.println((i + 1) + ". " + topTen.get(i) + " -- " + topTenScores.get(i));
            }

    }

    private static String getPlayerID(String player) {
        player = player.replaceAll(" ", "+");
        String urlString = "https://api.bigballsdata.com/v1/players?sport=basketball&league=nba&name=" + player;
        try {
            HttpURLConnection apiConnection = fetchApiResponse(urlString);
            if (apiConnection.getResponseCode() != 200) {
                IO.println("Could not connect to API for " + player);
                return null;
            }
            String jsonResponse = readApiResponse(apiConnection);
            JSONObject root = (JSONObject) new JSONParser().parse(jsonResponse);
            JSONArray data = (JSONArray) root.get("data");
            return ((JSONObject) data.get(0)).get("id").toString();
        } catch (IOException | ParseException e) {
            throw new RuntimeException(e);
        } catch (IndexOutOfBoundsException e) {
            IO.println(player + " failed");
            return null;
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

    private static void updateTopTen(ArrayList<String> topTen,
                                     ArrayList<Double> topTenScores,
                                     String player,
                                     String playerID) {
        double score = useFormula(playerID);
        if (topTen.size() == 0) {
            topTen.add(player);
            topTenScores.add(score);
            return;
        }
        for (int i = 0; i < topTenScores.size(); i++) {
            if (topTenScores.get(i) < score) {
                topTen.add(i, player);
                topTenScores.add(i, score);
                if (topTen.size() > 10) {
                    topTen.remove(10);
                    topTenScores.remove(10);
                }
                return;
            }
        }
        if (topTen.size() < 10) {
            topTen.add(player);
            topTenScores.add(score);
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
