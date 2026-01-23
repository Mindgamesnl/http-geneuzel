package nl.beinformed.router;

import java.util.HashMap;
import java.util.Map;

public class RequestPath {

    private final String pattern;
    private final String[] patternParts;

    // "/" "/users" "/users/:id" "/users/:id/friends/:friendId"
    public RequestPath(String pattern) {
        this.pattern = pattern;
        patternParts = pattern.split("/");
    }

    // "/users/123/friends/456"
    public RequestResult parse(String incomingUrl) {
        int urlEnd = incomingUrl.length();
        int queryIndex = incomingUrl.indexOf("?");
        if (queryIndex != -1) {
            urlEnd = queryIndex;
        } else {
            int hashIndex = incomingUrl.indexOf("#");
            if (hashIndex != -1) {
                urlEnd = hashIndex;
            }
        }

        String meta = null;
        if (urlEnd != incomingUrl.length()) {
            incomingUrl = incomingUrl.substring(0, urlEnd);
            meta = incomingUrl.substring(urlEnd);
        }

        String[] incomingParts = incomingUrl.split("/");
        if (incomingParts.length != patternParts.length) {
            return RequestResult.noMatch();
        }

        Map<String, String> params = new HashMap<>();

        for (int i = 0; i <patternParts.length; i++) {
            String patternPart = patternParts[i];
            var incomingPart = incomingParts[i];

            if (patternPart.startsWith(":")) {
                if (incomingPart.isEmpty()) {
                    return RequestResult.noMatch();
                } else {
                    params.put(patternPart.substring(1), incomingPart);
                    continue;
                }
            }

            if (!patternPart.equals(incomingPart)) {
                return RequestResult.noMatch();
            }
        }

        // meta = "?query=thing&anotherThing=this&nogeen=blap#fragment" "#blabla"
        String hash = null;
        Map<String, String> query = new HashMap<>();
        if (meta != null) {
            //hash parsing
            int hashIndex = meta.indexOf("#");
            if (hashIndex != -1) {
                hash = meta.substring(hashIndex + 1);
                meta = meta.substring(0, hashIndex);
            }

            //query parsing
            if (!meta.isBlank()) {
                meta = meta.substring(1);
                String[] uriParams = meta.split("&");
                for (String part : uriParams) {
                    if (part.isBlank()) {
                        continue;
                    }
                    String[] keyValue = part.split("=");
                    if (keyValue.length == 2) {
                        query.put(keyValue[0], keyValue[1]);
                    } else if (keyValue.length == 1) {
                        query.put(keyValue[0], "");
                    }
                }
            }
        }

        return RequestResult.success(
                hash,
                query,
                params
        );
    }
}
