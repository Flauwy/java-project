import com.opencsv.CSVReader;
import java.io.FileReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) throws Exception {
        List<Game> games = loadGames("Игры.csv");
        System.out.println("Вариант 8. Продажи видеоигр");
        Map<String, Double> averages;
        try (DbHandler db = new DbHandler("jdbc:sqlite:games.db")) {
            db.saveGames(games);
            System.out.println("Записей из CSV сохранено в SQLite: " + games.size());
            averages = db.getAverageSales();
            System.out.println("\n1. Средние мировые продажи по платформам (млн копий)");
            int count = 0;
            for (String platform : averages.keySet()) {
                System.out.printf("%-5s %5.3f     ", platform, averages.get(platform));
                count++;
                if (count % 4 == 0) System.out.println();
            }
            System.out.println();
            db.printTopEu2000();
            db.printTopSportsJp2000to2006();
        }
        SalesChart.show(averages);
    }

    private static List<Game> loadGames(String fileName) throws Exception {
        List<Game> games = new ArrayList<>();
        try (CSVReader reader = new CSVReader(new FileReader(fileName, StandardCharsets.UTF_8))) {
            reader.readNext();
            String[] row;
            while ((row = reader.readNext()) != null) {
                Integer year = null;
                if (!row[3].equals("N/A")) year = Integer.parseInt(row[3]);
                games.add(new Game(Integer.parseInt(row[0]), row[1], row[2], year, row[4], row[5],
                        Double.parseDouble(row[6]), Double.parseDouble(row[7]),
                        Double.parseDouble(row[8]), Double.parseDouble(row[9]),
                        Double.parseDouble(row[10])));
            }
        }
        return games;
    }
}
