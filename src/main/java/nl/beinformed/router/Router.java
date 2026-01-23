package nl.beinformed.router;

import java.util.ArrayList;
import java.util.List;

public class Router {

    private final List<Route> routes = new ArrayList<>();

    public void on(String url, RequestHandler handler) {
        routes.add(new Route(new RequestPath(url), handler));
    }

    public void handle(String url, Object request) {
        for (Route route : routes) {
            var parseResult = route.path().parse(url);

            if (parseResult.isMatch()) {

                Object request = parseResult;

                Object response =route.handler().handle(request);
            }
        }
    }

}
