package software.ulpgc.kata5.application.sqlApp;

import software.ulpgc.kata5.application.*;
import software.ulpgc.kata5.model.Movie;
import software.ulpgc.kata5.tasks.HistogramBuilder;
import software.ulpgc.kata5.viewmodel.Histogram;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.stream.Stream;

public class Main {
    private static File database = new File("movies.db");
    static void main() throws SQLException {
        try (Connection connection = openConnection()){
            importMoviesFromRemoteIfRequiredWidth(connection);
            Stream<Movie> movies = new DataBaseStore(connection).movies()
                    .filter(m->m.year() > 1900)
                    .filter(m->m.year() < 2025)
                    .limit(10000);
            Histogram histogram = HistogramBuilder.with(movies)
                    .title("Movies per year")
                    .x("Year")
                    .y("Frecuency")
                    .legend("Movies")
                    .build(Movie::year);
            MainFrame.create()
                    .display(histogram)
                    .setVisible(true);
        }
    }

    private static void importMoviesFromRemoteIfRequiredWidth(Connection connection) throws SQLException{
        if (database.length() > 0) return;
        new DatabaseRecorder(connection).put(new RemoteStore(Deserializer::fromTsv).movies());
    }

    private static Connection openConnection() throws SQLException {
        Connection connection = DriverManager.getConnection("jdbc:sqlite:" + database.getAbsolutePath());
        connection.setAutoCommit(false);
        return connection;
    }

}
