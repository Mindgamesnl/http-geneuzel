package nl.beinformed.router;

@FunctionalInterface
public interface RequestHandler {

    Object handle(Object request);

}
