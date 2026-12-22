public class Game {
    public final int rank;
    public final String name;
    public final String platform;
    public final Integer year;
    public final String genre;
    public final String publisher;
    public final double naSales;
    public final double euSales;
    public final double jpSales;
    public final double otherSales;
    public final double globalSales;

    public Game(int rank, String name, String platform, Integer year, String genre, String publisher,
                double naSales, double euSales, double jpSales, double otherSales, double globalSales) {
        this.rank = rank;
        this.name = name;
        this.platform = platform;
        this.year = year;
        this.genre = genre;
        this.publisher = publisher;
        this.naSales = naSales;
        this.euSales = euSales;
        this.jpSales = jpSales;
        this.otherSales = otherSales;
        this.globalSales = globalSales;
    }

    @Override
    public String toString() {
        return name + " (" + platform + ", " + year + ") — Global: " + globalSales;
    }
}