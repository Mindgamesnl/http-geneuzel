package nl.beinformed.router;

public record Route(RequestPath path, RequestHandler handler) {
}
