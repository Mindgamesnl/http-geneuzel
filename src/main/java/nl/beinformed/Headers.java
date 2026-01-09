package nl.beinformed;

import java.util.HashMap;
import java.util.Map;

public class Headers {

    private Map<String, String> headerMap = new HashMap<>();

    private Headers(String[] rawSewage) {
        for (String header : rawSewage) {
            // header = Ding: anderding
            String[] parse = header.split(":");
            if(parse.length == 2) {
                headerMap.put(parse[0], parse[1]);
            } else if (parse.length == 1) {
                headerMap.put(parse[0], "");
            }
        }
    }

    public static Headers create(String[] rawSewage) {
        return new Headers(rawSewage);
    }

    public Map<String, String> getHeaderMap() {
        return headerMap;
    }

    public boolean hasHeader(String headerName) {
        return headerMap.containsKey(headerName);
    }

    public String getHeader(String headerName) {
        return headerMap.get(headerName);
    }
}
