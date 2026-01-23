Router patterns:
- /path/thing (example: /files/script.js)
- /path/:variable/thing (example: /users/daaf/profile)
- /path/:variable/:anothervariable (example: /settings/admin/accounts)
- /path?queryKey=value&anotherKey=value (example: /search?query=daaf)
- /path#hash (example: /profile#about)
- /path?queryKey=value#path (example: /profile?user=mats#about)


API:
```
Servertie server = new Servertie(8080);

server.get("/", (req) -> {
    return Response.OK("Home page");
})
 
server.get("/users", (req) -> {
    return Response.builder()
        .status(200)
        .body("[]")
        .build();
})

server.get("/user/:userName", (req) -> {
    return Response.builder()
        .status(200)
        .body("Over " + req.getParam("userName")) // query is dan req.getQuery, etc etc
        .build();
})
```

Request object has:
- `getBody()` byte array of body (or empty array)
- `getHeader(headerName)` get header name (nullable string)
- `getMethod()` enum of POST/GET/PATCH/OPTIONS, etc
- `getQuery(key)` query param as string, or nullable
- `getParam(key)` get url pattern variable (throw if null, because then the dev fucked up)
- `getUserIP()` InetAddress of the connecting user
- `getCookie(key)` get cookie, or null

Response object has:
- builder
- status
- body
- headers (content type, etc etc)
- set cookie


# TODO
- Request parser
- Resposne builder
- Router API
- Linux server opzetten
- Deployment (lekker manual)
- Hacking (buffer exploitation)
- Website maken
- (moon shot) WebSocket spec impl met notificaties
