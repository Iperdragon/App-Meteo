package client;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import model.WeatherData;
import model.DailyForecast;

public class WeatherApiClient {

    private static final boolean DEBUG = false; // 🔒 debug controllato

    public WeatherData fetchWeather(String city) throws Exception {

        String encodedCity = URLEncoder.encode(city, StandardCharsets.UTF_8);

        HttpClient client = HttpClient.newHttpClient();

        // 🔹 GEO
        String geoUrl = "https://geocoding-api.open-meteo.com/v1/search?name=" + encodedCity;

        HttpRequest geoRequest = HttpRequest.newBuilder()
                .uri(URI.create(geoUrl))
                .build();

        HttpResponse<String> geoResponse =
                client.send(geoRequest, HttpResponse.BodyHandlers.ofString());

        // 🔒 controllo status code
        if (geoResponse.statusCode() != 200) {
            throw new Exception("Errore API geocoding");
        }

        String geoBody = geoResponse.body();

        if (!geoBody.contains("\"results\":")) {
            throw new Exception("Città non trovata");
        }

        int startResults = geoBody.indexOf("[");
        int endResults = geoBody.indexOf("]");

        String results = geoBody.substring(startResults + 1, endResults);

        int startFirst = results.indexOf("{");
        int endFirst = results.indexOf("}");

        String firstResult = results.substring(startFirst, endFirst);

        double lat = extractValue(firstResult, "latitude");
        double lon = extractValue(firstResult, "longitude");

        // 🔹 METEO
        String weatherUrl = "https://api.open-meteo.com/v1/forecast?latitude="
                + lat + "&longitude=" + lon
                + "&current_weather=true"
                + "&hourly=relativehumidity_2m,precipitation"
                + "&daily=temperature_2m_max,temperature_2m_min"
                + "&timezone=auto";

        HttpRequest weatherRequest = HttpRequest.newBuilder()
                .uri(URI.create(weatherUrl))
                .build();

        HttpResponse<String> weatherResponse =
                client.send(weatherRequest, HttpResponse.BodyHandlers.ofString());

        if (weatherResponse.statusCode() != 200) {
            throw new Exception("Errore API meteo");
        }

        String body = weatherResponse.body();

        // 🔒 debug sicuro
        if (DEBUG) {
            System.out.println("DEBUG JSON: " + body);
        }

        if (!body.contains("current_weather")) {
            throw new Exception("Dati meteo non disponibili");
        }

        // 🔹 CURRENT WEATHER
        int startCW = body.indexOf("\"current_weather\":{");
        startCW += "\"current_weather\":{".length();

        int endCW = startCW;
        int braces = 1;

        while (braces > 0 && endCW < body.length()) {
            if (body.charAt(endCW) == '{') braces++;
            if (body.charAt(endCW) == '}') braces--;
            endCW++;
        }

        String currentWeatherJson = body.substring(startCW, endCW - 1);

        double temperature = extractValue(currentWeatherJson, "temperature");
        double windSpeed = extractValue(currentWeatherJson, "windspeed");

        double humidity = extractArrayValue(body, "relativehumidity_2m");
        double precipitation = extractArrayValue(body, "precipitation");

        // 🔹 FORECAST
        List<DailyForecast> forecast = extractForecast(body);

        WeatherData data = new WeatherData();
        data.setTemperature(temperature);
        data.setWindSpeed(windSpeed);
        data.setHumidity(humidity);
        data.setPrecipitation(precipitation);
        data.setForecast(forecast);

        return data;
    }

    private double extractValue(String json, String key) {
        String search = "\"" + key + "\":";
        int start = json.indexOf(search);

        if (start == -1) throw new RuntimeException("Chiave non trovata: " + key);

        start += search.length();

        while (json.charAt(start) == ' ') start++;

        int end = start;

        while (end < json.length() &&
                (Character.isDigit(json.charAt(end)) ||
                 json.charAt(end) == '.' ||
                 json.charAt(end) == '-')) {
            end++;
        }

        return Double.parseDouble(json.substring(start, end));
    }

    private double extractArrayValue(String json, String key) {
        String search = "\"" + key + "\":[";
        int start = json.indexOf(search);

        if (start == -1) throw new RuntimeException("Chiave non trovata: " + key);

        start += search.length();

        int end = start;

        while (end < json.length() &&
                (Character.isDigit(json.charAt(end)) ||
                 json.charAt(end) == '.' ||
                 json.charAt(end) == '-')) {
            end++;
        }

        return Double.parseDouble(json.substring(start, end));
    }

    private String extractArrayRaw(String json, String key) {
        String search = "\"" + key + "\":[";
        int start = json.indexOf(search);

        start += search.length();

        int end = json.indexOf("]", start);

        return json.substring(start, end);
    }

    private List<DailyForecast> extractForecast(String json) {

        List<DailyForecast> list = new ArrayList<>();

        int dailyStart = json.indexOf("\"daily\":");
        if (dailyStart == -1) {
            throw new RuntimeException("Sezione daily non trovata");
        }

        String dailyJson = json.substring(dailyStart);

        String dates = extractArrayRaw(dailyJson, "time");
        String maxTemps = extractArrayRaw(dailyJson, "temperature_2m_max");
        String minTemps = extractArrayRaw(dailyJson, "temperature_2m_min");

        String[] dateArr = dates.split(",");
        String[] maxArr = maxTemps.split(",");
        String[] minArr = minTemps.split(",");

        int days = Math.min(5, dateArr.length);

        for (int i = 0; i < days; i++) {
            DailyForecast d = new DailyForecast();

            d.setDate(dateArr[i].replace("\"", ""));
            d.setMaxTemp(Double.parseDouble(maxArr[i]));
            d.setMinTemp(Double.parseDouble(minArr[i]));

            list.add(d);
        }

        return list;
    }
}