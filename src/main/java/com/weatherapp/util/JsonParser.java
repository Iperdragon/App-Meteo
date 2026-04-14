package util;

import model.WeatherData;

public class JsonParser {

    public WeatherData parse(String json) {

    // 🔹 prendi solo la parte current_weather
    String currentWeather = extractObject(json, "current_weather");

    double temperature = extractValue(currentWeather, "temperature");

    WeatherData data = new WeatherData();
    data.setTemperature(temperature);

    return data;
}

private String extractObject(String json, String key) {
    String search = "\"" + key + "\":{";
    int start = json.indexOf(search);

    if (start == -1) {
        throw new RuntimeException("Oggetto non trovato: " + key);
    }

    start += search.length();

    int braces = 1;
    int end = start;

    while (braces > 0 && end < json.length()) {
        if (json.charAt(end) == '{') braces++;
        if (json.charAt(end) == '}') braces--;
        end++;
    }

    return json.substring(start, end - 1);
}

    // metodo di supporto per estrarre valori dal JSON
    private double extractValue(String json, String key) {
        String search = "\"" + key + "\":";
        int start = json.indexOf(search) + search.length();
        int end = json.indexOf(",", start);

        if (end == -1) {
            end = json.indexOf("}", start);
        }

        return Double.parseDouble(json.substring(start, end).trim());
    }
}