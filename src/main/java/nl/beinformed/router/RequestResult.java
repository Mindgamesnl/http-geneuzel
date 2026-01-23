package nl.beinformed.router;

import java.util.Map;

public record RequestResult(boolean isMatch, String hash, Map<String, String> query, Map<String, String> params) {

    public static RequestResult noMatch() {
        return new RequestResult(false, null, null, null);
    }

    public static RequestResult success(String hash, Map<String, String> query, Map<String, String> params) {
        return new RequestResult(true, hash, query, params);
    }

    public boolean isMatch() {
        return isMatch;
    }

    public boolean hasParams() {
        return params != null && !params.isEmpty();
    }

    public boolean hasQuery() {
        return query != null && !query.isEmpty();
    }

    public boolean hasHash() {
        return hash != null && !hash.isEmpty();
    }
}
