import java.util.Scanner;

import service.WeatherService;
import model.WeatherData;
import model.DailyForecast;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        WeatherService service = new WeatherService();

        while (true) {
            System.out.print("\nInserisci il nome della città (oppure 'exit' per uscire): ");
            String city = scanner.nextLine().trim();

            if (city.equalsIgnoreCase("exit")) {
                System.out.println("Ciao 👋");
                break;
            }

            // 🔒 Validazione input
            if (city.isBlank()) {
                System.out.println("Inserisci una città valida!");
                continue;
            }

            if (!city.matches("[a-zA-Z\\s]+")) {
                System.out.println("Inserisci solo lettere (no numeri o simboli)");
                continue;
            }

            try {
                WeatherData data = service.getWeather(city);

                System.out.println("\nMeteo per " + city);
                System.out.println("Temperatura: " + data.getTemperature() + "°C");
                System.out.println("Vento: " + data.getWindSpeed() + " km/h");
                System.out.println("Umidità: " + data.getHumidity() + "%");
                System.out.println("Precipitazioni: " + data.getPrecipitation() + " mm");

                System.out.println("\nPrevisioni prossimi giorni:");

                for (DailyForecast d : data.getForecast()) {
                    System.out.println(
                            d.getDate() +
                            " → Min: " + d.getMinTemp() +
                            "°C | Max: " + d.getMaxTemp() + "°C"
                    );
                }

            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());

            } catch (Exception e) {
                // 🔒 Messaggio sicuro (non mostra dettagli tecnici)
                System.out.println("Errore durante il recupero del meteo.");
            }
        }

        scanner.close();
    }
}