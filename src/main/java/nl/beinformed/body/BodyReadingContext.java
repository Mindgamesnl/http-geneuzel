package nl.beinformed.body;

import java.io.PrintWriter;

public class BodyReadingContext {

    private BodyReadingStrategy strategy;

    private String contentType;

    public BodyReadingContext(String contentType) {
        this.contentType = contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public void readBody(String body, PrintWriter out) {
        switch(contentType) {
            case "text/html":
                strategy = new HTMLBodyReader();
                break;
            case "text/json", "application/json":
                strategy = new JSONBodyReader();
                break;
            case "text/xml", "application/xml":
                strategy = new XMLBodyReader();
                break;
            case "text/plain":
                strategy = new TextBodyReader();
                break;
            default:
                System.out.println("Body MIME-Type not handled by us, GTFO TYVM");
                return;
        }
        strategy.readBody(body, out);
    }
}
