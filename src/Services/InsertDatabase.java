package Services;

import java.sql.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class InsertDatabase {
    final String GET_ALL_MOVIE_IDS_QUERY = "SELECT id, title, director FROM movies";
    final String GET_ALL_STAR_IDS_QUERY = "SELECT id FROM stars";
    final String GET_ALL_GENRE_NAMES_QUERY = "SELECT id, name FROM genres";
    final String GET_STAR_ID_QUERY = "SELECT id FROM stars WHERE name = ? LIMIT 1";
    final String CHECK_GENRE_IN_MOVIE_EXISTS_QUERY = "SELECT 1 FROM genres_in_movies WHERE genreId = ? AND movieId = ?";

    final String INSERT_MOVIE_QUERY = "INSERT INTO movies (id, title, year, director) VALUES (?, ?, ?, ?)";
    final String INSERT_STAR_QUERY = "INSERT INTO stars (id, name, birthYear) VALUES (?, ?, ?)";
    final String INSERT_GENRE_QUERY = "INSERT INTO genres (name) VALUES (?)";
    final String INSERT_GENRE_IN_MOVIE_QUERY = "INSERT INTO genres_in_movies (genreId, movieId) VALUES (?, ?)";
    final String INSERT_STAR_IN_MOVIE_QUERY = "INSERT INTO stars_in_movies (starId, movieId) VALUES (?, ?)";

    final String CHECK_MOVIE_EXISTS_QUERY = "SELECT id FROM movies WHERE id = ?";
    final String CHECK_STAR_EXISTS_QUERY = "SELECT id FROM stars WHERE id = ?";
    final String CHECK_GENRE_EXISTS_QUERY = "SELECT 1 FROM genres WHERE name = ?";
    final String CHECK_STAR_IN_MOVIE_EXISTS_QUERY = "SELECT starId, movieId FROM stars_in_movies WHERE starId = ? AND movieId = ?";

    private HashSet<String> existingMovieKeys = new HashSet<>();
    private HashSet<String> existingMovieIds = new HashSet<>();
    private HashSet<String> existingStarIds = new HashSet<>();
    private HashSet<String> existingGenres = new HashSet<>();
    private HashMap<String, String> oldMovieIdMap = new HashMap<>();
    private HashMap<String, Integer> genreToIdMap = new HashMap<>();
    private HashMap<String, ArrayList<String>> movieGenreMap = new HashMap<>();
    private HashSet<String> existingStarMovieRelationships = new HashSet<>();

    private HashSet<Movie> parsedMovies;
    private HashSet<String> parsedStars;
    private static HashSet<String> parsedGenres;
    private HashSet<Cast> parsedStarsInMovies;

    private AtomicInteger movieIdCounter = new AtomicInteger(0);
    private AtomicInteger starIdCounter = new AtomicInteger(0);
    private AtomicInteger genreIdCounter = new AtomicInteger(24);

    private int insertedMovieCount = 0;
    private int insertedStarCount = 0;
    private int insertedGenreCount = 0;
    private int insertedStarInMovieCount = 0;
    private int insertedGenreInMovieCount = 0;

    public InsertDatabase() {
        MovieParser movieParser = new MovieParser("mains243.xml");
        movieParser.run();
        CastParser castParser = new CastParser("casts124.xml");
        castParser.run();

        parsedMovies = movieParser.getNewMovies();
        parsedStars = castParser.getNewStars();
        parsedGenres = movieParser.getNewGenres();
        parsedStarsInMovies = castParser.getNewStarsInMovies();
    }

    public void getExistingMovies(Connection connection) throws SQLException{
        try (PreparedStatement preparedStatement = connection.prepareStatement(GET_ALL_MOVIE_IDS_QUERY)) {
            ResultSet resultSet = preparedStatement.executeQuery();

            while (resultSet.next()) {
                String movieId = resultSet.getString("id");
                String movieTitle = resultSet.getString("title");
                String movieDirector = resultSet.getString("director");
                existingMovieIds.add(movieId);
                existingMovieKeys.add(movieTitle + movieDirector);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void getExistingStarIds(Connection connection) throws SQLException{
        try (PreparedStatement preparedStatement = connection.prepareStatement(GET_ALL_STAR_IDS_QUERY)) {
            ResultSet resultSet = preparedStatement.executeQuery();

            while (resultSet.next()) {
                String starId = resultSet.getString("id");
                existingStarIds.add(starId);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void getExistingGenres(Connection connection) throws SQLException{
        try (PreparedStatement preparedStatement = connection.prepareStatement(GET_ALL_GENRE_NAMES_QUERY)) {
            ResultSet resultSet = preparedStatement.executeQuery();

            while (resultSet.next()) {
                int genreId = resultSet.getInt("id");
                String genre = resultSet.getString("name");
                existingGenres.add(genre);
                genreToIdMap.put(genre, genreId);
            }
        }
    }

    public void insertMovies(Connection connection) throws SQLException {
        connection.setAutoCommit(false);
        try (PreparedStatement statement = connection.prepareStatement(INSERT_MOVIE_QUERY)) {
            int batchSize = 100;
            int count = 0;

            for (Movie movie : parsedMovies) {
                String movieKey = movie.getTitle() + movie.getDirector();
                if (!existingMovieKeys.contains(movieKey)) {
                    String newMovieId = generateUniqueMovieId();

                    statement.setString(1, newMovieId);
                    statement.setString(2, movie.getTitle());
                    statement.setInt(3, movie.getYear());
                    statement.setString(4, movie.getDirector());
                    statement.addBatch();   // Add statement to the batch
                    existingMovieIds.add(newMovieId);
                    existingMovieKeys.add(movieKey);
                    oldMovieIdMap.put(movie.getId(), newMovieId);
                    movieGenreMap.put(newMovieId, movie.getGenres());

                    insertedMovieCount++;
                    count++;
                    if (count % batchSize == 0) {
                        int[] results = statement.executeBatch();
                        connection.commit();
                        count = 0;
                        statement.clearBatch();
                    }
                }
            }

            // Execute any remaining statements in the batch
            if (count > 0) {
                int[] results = statement.executeBatch();
                connection.commit();
                statement.clearBatch();
            }
            processMovieGenres(connection);
        } catch (SQLException e) {
            try {
                connection.rollback();
            } catch (SQLException rollbackEx) {
                System.err.println("Error during rollback: " + rollbackEx.getMessage());
            }
        } finally {
            connection.setAutoCommit(true);
        }
    }

    private void processMovieGenres(Connection connection) throws SQLException {
        for (Map.Entry<String, ArrayList<String>> entry : movieGenreMap.entrySet()) {
            String movieId = entry.getKey();
            ArrayList<String> genres = entry.getValue();
            insertGenresInMovie(connection, movieId, genres);
        }
    }

    public void insertStars(Connection connection) throws SQLException {
        connection.setAutoCommit(false);
        try (PreparedStatement statement = connection.prepareStatement(INSERT_STAR_QUERY)) {
            int batchSize = 100;
            int count = 0;
            for (String star : parsedStars) {
                String newStarId = generateUniqueStarId();
                statement.setString(1, newStarId);
                statement.setString(2, star);
                statement.setNull(3, java.sql.Types.INTEGER);
                statement.addBatch();   // Add statement to the batch
                existingStarIds.add(newStarId);
                insertedStarCount++;

                count++;
                if (count % batchSize == 0) {
                    int[] results = statement.executeBatch();
                    connection.commit();
                    count = 0;
                    statement.clearBatch();
                }
            }

            if (count > 0) {
                int[] results = statement.executeBatch();
                connection.commit();
                statement.clearBatch();
            }
        } catch (SQLException e) {
            try {
                connection.rollback();
            } catch (SQLException rollbackEx) {
                System.err.println("Error during rollback: " + rollbackEx.getMessage());
            }
        } finally {
            connection.setAutoCommit(true);
        }
    }

    public void insertStarsInMovies(Connection connection) throws SQLException {
        connection.setAutoCommit(false);
        try (PreparedStatement statement = connection.prepareStatement(INSERT_STAR_IN_MOVIE_QUERY)) {
            int batchSize = 100;
            int count = 0;
            for (Cast cast : parsedStarsInMovies) {
                try (PreparedStatement starIdStatement = connection.prepareStatement(GET_STAR_ID_QUERY)) {
                    starIdStatement.setString(1, cast.getStar());
                    ResultSet resultSet = starIdStatement.executeQuery();
                    if (resultSet.next()) {
                        String movieId = oldMovieIdMap.get(cast.getId());

                        // no mapping check
                        if (movieId != null) {
                            String starMovieKey = resultSet.getString("id") + movieId;

                            // dupe check
                            if (!existingStarMovieRelationships.contains(starMovieKey)) {
                                statement.setString(1, resultSet.getString("id"));
                                statement.setString(2, movieId);
                                statement.addBatch();
                                insertedStarInMovieCount++;
                                existingStarMovieRelationships.add(starMovieKey);

                                count++;
                                if (count % batchSize == 0) {
                                    int[] results = statement.executeBatch();
                                    connection.commit();
                                    count = 0;
                                    statement.clearBatch();
                                }
                            }
                        }
                    }
                }
            }
            if (count > 0) {
                int[] results = statement.executeBatch();
                connection.commit();
                statement.clearBatch();
            }
        } catch (SQLException e) {
            try {
                connection.rollback();
            } catch (SQLException rollbackEx) {
                System.err.println("Error during rollback: " + rollbackEx.getMessage());
            }
        } finally {
            connection.setAutoCommit(true);
        }
    }


    public void insertGenres(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_GENRE_QUERY)) {
            for (String genre : parsedGenres) {
                if (!existingGenres.contains(genre)) {
                    existingGenres.add(genre);
                    statement.setString(1, genre);
                    statement.executeUpdate();
                    genreToIdMap.put(genre, genreIdCounter.incrementAndGet());
                    insertedGenreCount++;
                }
            }
        }
    }

    public void insertGenresInMovie(Connection connection, String movieId, ArrayList<String> genres) throws SQLException {
        connection.setAutoCommit(false);
        try (
                PreparedStatement insertStatement = connection.prepareStatement(INSERT_GENRE_IN_MOVIE_QUERY);
                PreparedStatement checkStatement = connection.prepareStatement(CHECK_GENRE_IN_MOVIE_EXISTS_QUERY)
        ) {
            int batchSize = 100;
            int count = 0;
            for (String genre : genres) {
                Integer genreId = genreToIdMap.get(genre);
                if (genreId != null) {
                    checkStatement.setInt(1, genreId);
                    checkStatement.setString(2, movieId);
                    ResultSet rs = checkStatement.executeQuery();
                    if (!rs.next()) {
                        insertStatement.setInt(1, genreId);
                        insertStatement.setString(2, movieId);
                        insertStatement.addBatch();   // Add statement to the batch
                        insertedGenreInMovieCount++;
                        count++;
                        if (count % batchSize == 0) {
                            int[] results = insertStatement.executeBatch();
                            connection.commit();
                            count = 0;
                            insertStatement.clearBatch();
                        }
                    }
                }
            }

            if (count > 0) {
                int[] results = insertStatement.executeBatch();
                connection.commit();
                System.out.println("Inserted final batch of " + count + " genres in movies. Results: " + Arrays.toString(results));
                insertStatement.clearBatch();
            }
        } catch (SQLException e) {
            try {
                connection.rollback();
            } catch (SQLException rollbackEx) {
                System.err.println("Error during rollback: " + rollbackEx.getMessage());
            }
        } finally {
            connection.setAutoCommit(true);
        }
    }

    public String generateUniqueMovieId() {
        final String ID_PREFIX = "tt";
        String newMoveId;

        do {
            int currentCount = movieIdCounter.getAndIncrement();
            newMoveId = String.format(ID_PREFIX + "%07d", currentCount);
        } while (existingMovieIds.contains(newMoveId));
        existingMovieIds.add(newMoveId);

        return newMoveId;
    }

    public String generateUniqueStarId() {
        final String ID_PREFIX = "nm";
        String newStarId;

        do {
            int currentCount = starIdCounter.getAndIncrement();
            newStarId = String.format(ID_PREFIX + "%07d", currentCount);
        } while (existingStarIds.contains(newStarId));
        existingStarIds.add(newStarId);

        return newStarId;
    }

    public static void main(String[] args) throws Exception {
        String loginUser = "mytestuser";
        String loginPassword = "My6$Password";
        String loginUrl = "jdbc:mysql://localhost:3306/moviedb";
        Class.forName("com.mysql.cj.jdbc.Driver");
        InsertDatabase inserter = new InsertDatabase();
        Statement foreignKeyCheck = null;

        try (Connection connection = DriverManager.getConnection(loginUrl, loginUser, loginPassword)) {
            foreignKeyCheck = connection.createStatement();
            foreignKeyCheck.execute("SET foreign_key_checks = 0");
            System.out.println("Foreign key checks disabled");
            inserter.getExistingMovies(connection);
            inserter.getExistingStarIds(connection);
            inserter.getExistingGenres(connection);
            System.out.println("Parsed genres: " + parsedGenres);

            inserter.insertGenres(connection);
            inserter.insertStars(connection);
            inserter.insertMovies(connection);
            inserter.insertStarsInMovies(connection);

            System.out.println("Total Movies Inserted: " + inserter.insertedMovieCount);
            System.out.println("Total Stars Inserted: " + inserter.insertedStarCount);
            System.out.println("Total Genres Inserted: " + inserter.insertedGenreCount);
            System.out.println("Total Star-Movie Relationships Inserted: " + inserter.insertedStarInMovieCount);
            System.out.println("Total Genre-Movie Relationships Inserted: " + inserter.insertedGenreInMovieCount);

            foreignKeyCheck.execute("SET foreign_key_checks = 1");
            System.out.println("Foreign key checks re-enabled");
            foreignKeyCheck.close();

        } catch (SQLException e) {
            e.printStackTrace();
        }

        com.mysql.cj.jdbc.AbandonedConnectionCleanupThread.checkedShutdown();
    }

}
