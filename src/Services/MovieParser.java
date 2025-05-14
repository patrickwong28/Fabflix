package Services;
import com.google.protobuf.TextFormat;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import java.io.*;
import java.lang.StringBuilder;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.HashMap;

import java.io.IOException;

public class MovieParser {
    private HashSet<Movie> movies = new HashSet<>();
    private HashSet<String> genres = new HashSet<>();
    private Document dom;
    private String fileName;
    private String logFilePath = "log" + File.separator + "movie_parsing_inconsistencies.log";
    private final HashMap<String, String> genreMap = new HashMap<>(){{
        put("Docu", "Documentary");
        put("Susp", "Thriller");
        put("Comd", "Comedy");
        put("Fant", "Fantasy");
        put("Porn", "Adult");
        put("Actn", "Action");
        put("Dram", "Drama");
        put("Musc", "Music");
        put("Cart", "Animation");
        put("Advt", "Adventure");
        put("Romt", "Romance");
        put("BioP", "Biography");
        put("Horr", "Horror");
        put("CnRb", "Other");
        put("West", "Western");
        put("Hist", "History");
        put("Myst", "Mystery");
        put("ScFi", "Sci-Fi");
        put("Ducu", "Documentary");
        put("Epic", "Other");
        put("Noir", "Noir");
        put("actn", "Action");
        put("Faml", "Family");
        put("Natu", "Other");
        put("UnDr", "Other");
        put("Disa", "Other");
        put("Cond", "Other");
        put("SciF", "Sci-Fi");
        put("Muscl", "Musical");
        put("Avant Garde", "Other");
        put("Dramd", "Drama");
        put("Biop", "Biography");
        put("DraM", "Drama");
        put("Ctxx", "Other");
        put("Romt Comd", "Romantic Comedy");
        put("Duco", "Documentary");
        put("H**", "Other");
        put("CA", "Other");
        put("Romt Dram", "Romance");
        put("Art Video", "Animation");
        put("TVmini", "Reality-TV");
        put("Psyc", "Thriller");
        put("Scat", "Adult");
        put("romt", "Romance");
        put("noir", "Noir");
        put("BioPP", "Biography");
        put("musc", "Music");
        put("CnR", "Other");
        put("DRam", "Drama");
        put("Axtn", "Action");
        put("Romt. Comd", "Romantic Comedy");
        put("Romt Actn", "Romance");
        put("Dram>", "Drama");
        put("BioPx", "Biography");
        put("Adct", "Adventure");
        put("Surr", "Other");
        put("Kinky", "Adult");
        put("comd", "Comedy");
        put("Camp", "Other");
        put("Comd Noir", "Noir");
        put("Scfi", "Sci-Fi");
        put("AvGa", "Other");
        put("anti-Dram", "Other");
        put("TV", "Reality-TV");
        put("Comdx", "Comedy");
        put("dram", "Drama");
        put("BiopP", "Biography");
        put("BioG", "Biography");
        put("Dram.Actn", "Drama");
        put("Act", "Action");
        put("Docu Dram", "Documentary");
        put("CnRbb", "Other");
        put("SxFi", "Sci-Fi");
        put("verite", "Other");
        put("Noir Comd Romt", "Noir");
        put("Romtx", "Romance");
        put("FantH*", "Fantasy");
        put("Ctcxx", "Other");
        put("Ctxxx", "Other");
        put("West1", "Western");
        put("RFP; H*", "Other");
        put("fant", "Fantasy");
        put("Mystp", "Mystery");
        put("Surl", "Fantasy");
        put("Dramn", "Drama");
        put("susp", "Thriller");
        put("RomtAdvt", "Romance");
        put("Dram Docu", "Drama");
        put("Dist", "Other");
        put("Comd West", "Comedy");
        put("Muusc", "Music");
        put("Road", "Other");
        put("stage musical", "Musical");
        put("Allegory", "Other");
        put("Sctn", "Other");
        put("Cult", "Other");
        put("sports", "Sport");
        put("DRAM", "Drama");
        put("H", "Other");
        put("txx", "Other");
        put("Hor", "Horror");
        put("ram", "Other");
        put("Expm", "Other");
        put("Noir Comd", "Noir");
        put("Crim", "Crime");
        put("porn", "Adult");
        put("BioB", "Biography");
        put("Sati", "Satire");
        put("CmR", "Other");
        put("Draam", "Drama");
        put("Romt Fant", "Romantic Fantasy");
        put("Psych Dram", "Thriller");
        put("Dicu", "Documentary");
        put("Porb", "Adult");
        put("surreal", "Other");
        put("Weird", "Other");
        put("Viol", "War");
        put("Adctx", "Adventure");
        put("Ront", "Romance");
        put("Homo", "Adult");
        put("Bio", "Biography");
        put("S.F.", "Sci-Fi");
        put("Drama", "Drama");
        put("H0", "Other");
    }};

    MovieParser(String fileName) {
        this.fileName = fileName;
    }

    public void run() {
        parseXmlFile();
        parseDocument();
//        printData();
        createGenreSet();
    }

    private void parseXmlFile() {
        // This is a factory that we use it to convert the XML file to a DOM representation
        DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();

        try {
            // Use the factory to get an instance of the document builder
            DocumentBuilder documentBuilder = documentBuilderFactory.newDocumentBuilder();
            // Parse the target XML file to get the DOM representation
            dom = documentBuilder.parse(fileName);
        } catch (ParserConfigurationException | SAXException | IOException e) {
            e.printStackTrace();
        }
    }

    private void parseDocument() {
        // This method retrieves the root element in the DOM so we can start reading the information
        Element documentElement = dom.getDocumentElement();

        // Iterate over directorfilms
        NodeList directorFilmsList = documentElement.getElementsByTagName("directorfilms");
        for (int i = 0; i < directorFilmsList.getLength(); i++) {
            // Get the directorfilms element
            // Each directorfilms element contains the director element and films element
            Element directorFilmsElement = (Element) directorFilmsList.item(i);

            // Director element
            Element directorElement = (Element) directorFilmsElement.getElementsByTagName("director").item(0);
            String directorName = getTextValue(directorElement, "dirname");

            if (directorName == null || directorName.isEmpty()) {
                directorName = getTextValue(directorElement, "dirn");
            }

            // Films element
            Element filmsElement = (Element) directorFilmsElement.getElementsByTagName("films").item(0);
            NodeList filmsList = filmsElement.getElementsByTagName("film");
            for (int j = 0; j < filmsList.getLength(); j++) {
                Element filmElement = (Element) filmsList.item(j);
                Movie movie = parseMovie(filmElement, directorName);
                if (movie != null && !movies.contains(movie)) {
                    movies.add(movie);
                }
            }
        }
    }

    private Movie parseMovie(Element element, String directorName) {
        String id = getTextValue(element, "fid");
        String title = getTextValue(element, "t");
        String year = getYearValue(element);
        ArrayList<String> genres = getGenres(element);
        Movie movie = null;

        if (id == null || id.isEmpty()) {
            logError("fid", id, "Skipping movie creation due to missing id.");
            return null;
        }

        if (title == null || title.isEmpty()) {
            logError("t", title, "Skipping movie creation due to missing title.");
            return null;
        }
        if (year != null && !year.isEmpty()) {
            try {
                movie = new Movie(id, title, Integer.parseInt(year), directorName);
            } catch (NumberFormatException e) {
                logError("year", year, "Using null year due to an invalid release year.");
                movie = new Movie(id, title, directorName);
            }
        }
        else {
            movie = new Movie(id, title, directorName);
        }

        if (movie != null) {
            // When should I create the id for the genre
            for (String genre : genres) movie.addGenre(genre);
        }

        return movie;
    }

    private ArrayList<String> getGenres(Element element) {
        ArrayList<String> genres = new ArrayList<>();
        NodeList genresList = element.getElementsByTagName("cats");

        if (genresList.getLength() > 0) {
            Element genreElement = (Element) genresList.item(0);
            NodeList genreNodes = genreElement.getElementsByTagName("cat");
            // Iterate through the elements with the cat tag
            for (int i = 0; i < genreNodes.getLength(); i++) {
                String genre = genreNodes.item(i).getTextContent().trim();
                // If there's a genre inside the cat tag, then add the genre
                if (!genre.isEmpty()) {
                    genres.add(genreMap.get(genre));
                }
            }
        }

        return genres;
    }

    private String getYearValue(Element element) {
        NodeList nodeList = element.getElementsByTagName("year");
        if (nodeList.getLength() > 0) {
            Element yearElement = (Element) nodeList.item(0);
            NodeList releaseYearList = yearElement.getElementsByTagName("released");
            if (releaseYearList.getLength() > 0) {
                return releaseYearList.item(0).getTextContent().trim();
            }
            else {
                return yearElement.getTextContent().trim();
            }
        }

        return null;
    }

    private String getTextValue(Element element, String tagName) {
        String textValue = null;
        NodeList nodeList = element.getElementsByTagName(tagName);
        if (nodeList.getLength() > 0) {
            textValue = nodeList.item(0).getTextContent().trim();
        }

        return textValue;
    }

    private int getIntValue(Element element, String tagName) {
        return Integer.parseInt(getTextValue(element, tagName));
    }

    private void printData() {
        for (Movie movie : movies) {
            System.out.println(movie.getId() + "\t" + movie.getTitle() + "\t" + movie.getYear() + "\t" + movie.getDirector());
        }

        System.out.println("Total parsed " + movies.size() + " movies");
    }

    private void createGenreSet() {
        for (Movie movie : movies) {
            ArrayList<String> genresInMovie = movie.getGenres();
            for (String genre : genresInMovie) {
                if (!genres.contains(genre)) {
                    genres.add(genre);
                }
            }
        }
    }

    public HashSet<Movie> getNewMovies() {
        return movies;
    }

    public HashSet<String> getNewGenres() {
        return genres;
    }

    public void logError(String elementName, String nodeValue, String errorMessage) {
        try (FileWriter fileWriter = new FileWriter(logFilePath, true); PrintWriter writer = new PrintWriter(fileWriter)) {
            String logMessage = String.format("Inconsistent data found while parsing movie: Element='%s', Value='%s'. Reason: %s", elementName, nodeValue, errorMessage);
            writer.println(logMessage);
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

//    public static void main(String[] args) {
//        MovieParser movieParser = new MovieParser("mains243.xml");
//        movieParser.run();
//    }
}
