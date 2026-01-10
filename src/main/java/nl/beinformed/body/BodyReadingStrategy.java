package nl.beinformed.body;

import java.io.PrintWriter;

public interface BodyReadingStrategy {

    public void readBody(String body, PrintWriter out);
}
