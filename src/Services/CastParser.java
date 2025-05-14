package Services;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

import java.io.IOException;

public class CastParser {
    private HashSet<Cast> newStarsInMovies = new HashSet<>();
    private HashSet<String> newStars = new HashSet<>();
    private Document dom;
    private String fileName;
    private String logFilePath = "log" + File.separator + "casts_parsing_inconsistencies.log";

    CastParser(String fileName) {
        this.fileName = fileName;
    }

    public void run() {
        parseXmlFile();
        parseDocument();
        getStars();
//        printData();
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
        Element documentElement = dom.getDocumentElement();

        NodeList directorFilmsList = documentElement.getElementsByTagName("dirfilms");
        for (int i = 0; i < directorFilmsList.getLength(); i++) {
            Element directorFilmsElement = (Element) directorFilmsList.item(i);

            NodeList filmcList = directorFilmsElement.getElementsByTagName("filmc");
            for (int k = 0; k < filmcList.getLength(); k++) {
                Element filmcElement = (Element) filmcList.item(k);
                NodeList castList = filmcElement.getElementsByTagName("m");
                for (int j = 0; j < castList.getLength(); j++) {
                    Element castMemberElement = (Element) castList.item(j);
                    Cast cast = parseCast(castMemberElement);
                    if (cast != null && !newStarsInMovies.contains(cast)) {
                        newStarsInMovies.add(cast);
                    }
                }
            }
        }
    }

    private Cast parseCast(Element filmCastElement) {
        String id = getTextValue(filmCastElement, "f");
        String title = getTextValue(filmCastElement, "t");
        String star = getTextValue(filmCastElement, "a");

        if (id != null && !id.isEmpty() &&
                title != null && !title.isEmpty() &&
                star != null && !star.isEmpty())
            return new Cast(id, title, star);
        else {
            if (id == null || id.isEmpty()) logError("f", id, "Skipping cast creation due to invalid film id");
            else if (title == null || title.isEmpty()) logError("t", title, "Skipping cast creation due to invalid title");
            else if (star == null || star.isEmpty()) logError("a", star, "Skipping cast creation due to invalid star name");
        }

        return null;
    }

    private String getTextValue(Element element, String tagName) {
        String textValue = null;
        NodeList nodeList = element.getElementsByTagName(tagName);
        if (nodeList.getLength() > 0) {
            textValue = nodeList.item(0).getTextContent();
        }

        return textValue;
    }

    private int getIntValue(Element element, String tagName) {
        return Integer.parseInt(getTextValue(element, tagName));
    }

    private void printData() {
        for (Cast cast : newStarsInMovies) {
            System.out.println(cast.getId() + "\t" + cast.getTitle() + "\t" + cast.getStar());
        }

        System.out.println("Total parsed " + newStarsInMovies.size() + " stars in movies");
        System.out.println("Stars: " + newStars.size());
    }

    private void getStars() {
        for (Cast cast : newStarsInMovies) {
            String star = cast.getStar();
            if (!newStars.contains(star)) {
                newStars.add(star);
            }
        }
    }

    public HashSet<Cast> getNewStarsInMovies() {
        return newStarsInMovies;
    }

    public HashSet<String> getNewStars() {
        return newStars;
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
//        CastParser castParser = new CastParser("casts124.xml");
//        castParser.run();
//    }
}
