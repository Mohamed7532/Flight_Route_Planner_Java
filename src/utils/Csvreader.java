package utils;

import model.Airport;
import model.Flight;
import model.Route;

import java.util.ArrayList;
import java.util.List;

/**
 * Csvreader.java - Hardcoded Data Version
 * Bypasses file I/O to ensure data loads regardless of file paths.
 */
public class Csvreader {

    // These remain for compatibility with other classes, but aren't used for reading here.
    public static final String AIRPORTS_FILE = "Data/airports.csv";
    public static final String FLIGHTS_FILE  = "Data/flights.csv";
    public static final String HISTORY_FILE  = "dataset/route_history.csv";

    public static List<Airport> readAirports(String filePath) {
        List<Airport> airports = new ArrayList<>();
        
        // Preselected Airport Data
        airports.add(new Airport("CAI", "Cairo International Airport", "Cairo", "Egypt"));
        airports.add(new Airport("DXB", "Dubai International Airport", "Dubai", "UAE"));
        airports.add(new Airport("LHR", "London Heathrow Airport", "London", "United Kingdom"));
        airports.add(new Airport("JFK", "John F. Kennedy International Airport", "New York", "USA"));
        airports.add(new Airport("CDG", "Charles de Gaulle Airport", "Paris", "France"));
        airports.add(new Airport("FRA", "Frankfurt Airport", "Frankfurt", "Germany"));
        airports.add(new Airport("SIN", "Singapore Changi Airport", "Singapore", "Singapore"));
        airports.add(new Airport("HKG", "Hong Kong International Airport", "Hong Kong", "China"));
        airports.add(new Airport("NRT", "Narita International Airport", "Tokyo", "Japan"));
        airports.add(new Airport("SYD", "Sydney Kingsford Smith Airport", "Sydney", "Australia"));
        airports.add(new Airport("AMS", "Amsterdam Schiphol Airport", "Amsterdam", "Netherlands"));
        airports.add(new Airport("IST", "Istanbul Airport", "Istanbul", "Turkey"));
        airports.add(new Airport("BKK", "Suvarnabhumi Airport", "Bangkok", "Thailand"));

        System.out.println("[Data] Hardcoded load: " + airports.size() + " airports.");
        return airports;
    }

    public static List<Flight> readFlights(String filePath) {
        List<Flight> flights = new ArrayList<>();

        // Preselected Flight Data
        flights.add(new Flight("CAI", "DXB", 350.0, 200, "EgyptAir"));
        flights.add(new Flight("CAI", "LHR", 620.0, 420, "EgyptAir"));
        flights.add(new Flight("CAI", "CDG", 580.0, 360, "Air France"));
        flights.add(new Flight("CAI", "IST", 310.0, 180, "Turkish Airlines"));
        
        flights.add(new Flight("DXB", "LHR", 480.0, 420, "Emirates"));
        flights.add(new Flight("DXB", "JFK", 890.0, 840, "Emirates"));
        flights.add(new Flight("DXB", "SIN", 410.0, 480, "Emirates"));
        
        flights.add(new Flight("LHR", "JFK", 650.0, 420, "British Airways"));
        flights.add(new Flight("LHR", "AMS", 170.0, 65, "British Airways"));
        flights.add(new Flight("LHR", "SIN", 750.0, 780, "British Airways"));
        
        flights.add(new Flight("JFK", "NRT", 950.0, 840, "Japan Airlines"));
        flights.add(new Flight("SIN", "SYD", 550.0, 510, "Singapore Airlines"));
        flights.add(new Flight("IST", "BKK", 400.0, 600, "Turkish Airlines"));

        System.out.println("[Data] Hardcoded load: " + flights.size() + " flights.");
        return flights;
    }

    // Keep history empty or handle as dummy data
    public static List<String> readRouteHistory(String filePath) {
        return new ArrayList<>();
    }

    // No-op methods so other classes don't break when trying to save
    public static void saveAirports(List<Airport> airports, String filePath) {}
    public static void saveFlights(List<Flight> flights, String filePath) {}
    public static void appendRouteHistory(Route route, String filePath) {}
}