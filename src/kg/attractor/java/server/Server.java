package kg.attractor.java.server;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import freemarker.template.TemplateExceptionHandler;
import kg.attractor.java.model.*;
import util.JsonUtils;
import util.Utils;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

public class Server {
    private final HttpServer server;
    private final String dataDir = "data";
    private Map<String, RouteHandler> routes = new HashMap<>();
    private final static Configuration freemarker = initFreeMarker();

    public Server(String host, int port) throws IOException {
        this.server = createServer(host, port);
        registerCommonHandlers();
        registerGet("/", this::candidatesHandler);
        registerPost("/vote", this::voteHandler);
        registerGet("/votes", this::votesHandler);
        registerGet("/thanks", this::thanksHandler);
    }

    private void thanksHandler(HttpExchange exchange) {
        String query = getQueryParams(exchange);
        Map<String, String> params = Utils.parseUrlEncoded(query, "&");

        List<Candidate> candidates = JsonUtils.loadCandidates();

        boolean candidateNotFound = false;
        Candidate voted = null;

        if (!params.containsKey("id")){
            candidateNotFound = true;
        } else {
            int id = Integer.parseInt(params.get("id"));
            voted = candidates.stream()
                    .filter(c -> c.getCandidateId() == id)
                    .findFirst()
                    .orElse(null);

            if (voted == null){
                candidateNotFound = true;
            }
        }
        boolean isVoted = false;
        if (!candidateNotFound) {
            Map<String, String> cookies = Cookie.parse(getCookie(exchange));
            isVoted = cookies.containsKey("votedId");
        }

        Map<String, Object> data = new HashMap<>();
        data.put("voted", voted);
        data.put("candidateNotFound", candidateNotFound);
        data.put("isVoted", isVoted);

        renderTemplate(exchange, "thankyou.ftlh", data);
    }

    private void votesHandler(HttpExchange exchange) {
        List<Candidate> candidates = JsonUtils.loadCandidates();

        int sumVoteCounts = candidates.stream()
                .mapToInt(candidate -> candidate.getVoteCount())
                .sum();

        int percent = 0;

        for (Candidate c : candidates){
            percent = (c.getVoteCount() * 100) / sumVoteCounts;

            c.setPercent(percent);
        }

        JsonUtils.writeCandidates(candidates);

        Map<String, Object> data = new HashMap<>();
        data.put("candidates", candidates);

        renderTemplate(exchange, "votes.ftlh", data);
    }

    private void voteHandler(HttpExchange exchange) {
        String body = getRequestBody(exchange);
        Map<String, String> params = Utils.parseUrlEncoded(body, "&");
        int id = Integer.parseInt(params.get("candidateId"));

        String rawCookie = getCookie(exchange);
        Map<String, String> cookies = Cookie.parse(rawCookie);

        if (cookies.containsKey("votedId")){
            int votedId = Integer.parseInt(cookies.get("votedId"));
            redirect303(exchange, "/thanks?id=" + votedId);
            return;
        }

        List<Candidate> candidates = JsonUtils.loadCandidates();

        candidates.stream()
                .filter(candidate -> candidate.getCandidateId() == id)
                .findFirst()
                .ifPresent(candidate -> candidate.setVoteCount(candidate.getVoteCount() + 1));

        JsonUtils.writeCandidates(candidates);

        Cookie votedCookie = Cookie.make("votedId", String.valueOf(id));
        votedCookie.setHttpOnly(true);
        votedCookie.setMaxAge(600);
        setCookie(exchange, votedCookie);

        redirect303(exchange, "/thanks?id=" + id);
    }

    private void candidatesHandler(HttpExchange exchange) {
        List<Candidate> candidates = JsonUtils.loadCandidates();

        String rawCookie = getCookie(exchange);
        Map<String, String> cookies = Cookie.parse(rawCookie);

        if (!cookies.containsKey("userId")){
            UUID id = UUID.randomUUID();
            Cookie cookie = Cookie.make("userId", id);
            cookie.setHttpOnly(true);
            cookie.setMaxAge(600);
            setCookie(exchange, cookie);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("candidates", candidates);

        renderTemplate(exchange, "candidates.ftlh", data);
    }

    private static Configuration initFreeMarker() {
        try {
            Configuration cfg = new Configuration(Configuration.VERSION_2_3_29);
            // путь к каталогу в котором у нас хранятся шаблоны
            // это может быть совершенно другой путь, чем тот, откуда сервер берёт файлы
            // которые отправляет пользователю
            cfg.setDirectoryForTemplateLoading(new File("data"));

            // прочие стандартные настройки о них читать тут
            // https://freemarker.apache.org/docs/pgui_quickstart_createconfiguration.html
            cfg.setDefaultEncoding("UTF-8");
            cfg.setTemplateExceptionHandler(TemplateExceptionHandler.RETHROW_HANDLER);
            cfg.setLogTemplateExceptions(false);
            cfg.setWrapUncheckedExceptions(true);
            cfg.setFallbackOnNullLoopVariable(false);
            return cfg;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    protected void renderTemplate(HttpExchange exchange, String templateFile, Object dataModel) {
        try {
            // Загружаем шаблон из файла по имени.
            // Шаблон должен находится по пути, указанном в конфигурации
            Template temp = freemarker.getTemplate(templateFile);

            // freemarker записывает преобразованный шаблон в объект класса writer
            // а наш сервер отправляет клиенту массивы байт
            // по этому нам надо сделать "мост" между этими двумя системами

            // создаём поток, который сохраняет всё, что в него будет записано в байтовый массив
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            // создаём объект, который умеет писать в поток и который подходит для freemarker
            try (OutputStreamWriter writer = new OutputStreamWriter(stream)) {

                // обрабатываем шаблон заполняя его данными из модели
                // и записываем результат в объект "записи"
                temp.process(dataModel, writer);
                writer.flush();

                // получаем байтовый поток
                var data = stream.toByteArray();

                // отправляем результат клиенту
                sendByteData(exchange, ResponseCodes.OK, ContentType.TEXT_HTML, data);
            }
        } catch (IOException | TemplateException e) {
            e.printStackTrace();
        }
    }

    private SampleDataModel getSampleDataModel() {
        // возвращаем экземпляр тестовой модели-данных
        // которую freemarker будет использовать для наполнения шаблона
        return new SampleDataModel();
    }

    private static HttpServer createServer(String host, int port) throws IOException {
        var msg = "Starting server on http://%s:%s/%n";
        System.out.printf(msg, host, port);
        var address = new InetSocketAddress(host, port);
        return HttpServer.create(address, 50);
    }

    private void registerCommonHandlers() {
        // самый основной обработчик, который будет определять
        // какие обработчики вызывать в дальнейшем
        server.createContext("/", this::handleIncomingServerRequests);

        // специфичные обработчики, которые выполняют свои действия
        // в зависимости от типа запроса

        // обработчик для корневого запроса
        // именно этот обработчик отвечает что отображать,
        // когда пользователь запрашивает localhost:9889
        registerGet("/", exchange -> sendFile(exchange, makeFilePath("candidates.ftlh"), ContentType.TEXT_FTLH));

        // эти обрабатывают запросы с указанными расширениями
        registerFileHandler(".css", ContentType.TEXT_CSS);
        registerFileHandler(".html", ContentType.TEXT_HTML);
        registerFileHandler(".jpg", ContentType.IMAGE_JPEG);
        registerFileHandler(".png", ContentType.IMAGE_PNG);
        registerFileHandler(".jpeg", ContentType.IMAGE_JPEG);
        registerFileHandler(".ftlh", ContentType.TEXT_FTLH);

    }

    private static String makeKey(String method, String route) {
        route = ensureStartsWithSlash(route);
        return String.format("%s %s", method.toUpperCase(), route);
    }

    private static String makeKey(HttpExchange exchange) {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        if (path.endsWith("/") && path.length() > 1){
            path = path.substring(0, path.length() - 1);
        }

        int index = path.lastIndexOf(".");
        String extOrPath = index != -1 ? path.substring(index).toLowerCase() : path;

        return makeKey(method, extOrPath);
    }

    private static String ensureStartsWithSlash(String route){
        if (route.startsWith(".")) return route;
        return route.startsWith("/") ? route : "/" + route;
    }

    private static void setContentType(HttpExchange exchange, ContentType type) {
        exchange.getResponseHeaders().set("Content-Type", String.valueOf(type));
    }

    protected final void registerPost(String route, RouteHandler handler) {
        registerGenericHandler("POST", route, handler);
    }

    protected final void registerGet(String route, RouteHandler handler) {
        registerGenericHandler("GET", route, handler);
    }

    private void registerGenericHandler(String method, String route, RouteHandler handler){
        getRoutes().put(makeKey(method, route), handler);
    }

    protected final void registerFileHandler(String fileExt, ContentType type) {
        registerGet(fileExt, exchange -> sendFile(exchange, makeFilePath(exchange), type));
    }

    protected final Map<String, RouteHandler> getRoutes() {
        return routes;
    }

    protected final void sendFile(HttpExchange exchange, Path pathToFile, ContentType contentType) {
        try {
            if (Files.notExists(pathToFile)) {
                respond404(exchange);
                return;
            }
            var data = Files.readAllBytes(pathToFile);
            sendByteData(exchange, ResponseCodes.OK, contentType, data);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private Path makeFilePath(HttpExchange exchange) {
        return makeFilePath(exchange.getRequestURI().getPath());
    }

    protected Path makeFilePath(String... s) {
        return Path.of(dataDir, s);
    }

    protected final void sendByteData(HttpExchange exchange, ResponseCodes responseCode,
                                      ContentType contentType, byte[] data) throws IOException {
        try (var output = exchange.getResponseBody()) {
            setContentType(exchange, contentType);
            exchange.sendResponseHeaders(responseCode.getCode(), 0);
            output.write(data);
            output.flush();
        }
    }

    private void respond404(HttpExchange exchange) {
        try {
            var data = "404 Not found".getBytes();
            sendByteData(exchange, ResponseCodes.NOT_FOUND, ContentType.TEXT_PLAIN, data);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void handleIncomingServerRequests(HttpExchange exchange) {
        var route = getRoutes().getOrDefault(makeKey(exchange), this::respond404);
        route.handle(exchange);
    }

    protected static String getContentType(HttpExchange exchange){
        return exchange.getRequestHeaders()
                .getOrDefault("Content-Type", List.of(""))
                .getFirst();
    }

    protected static String getRequestBody(HttpExchange exchange){
        InputStream is = exchange.getRequestBody();
        Charset charset = StandardCharsets.UTF_8;
        InputStreamReader isr = new InputStreamReader(is, charset);


        try(BufferedReader br = new BufferedReader(isr)){
            return br.lines().collect(Collectors.joining(""));
        }catch (IOException e){
            e.printStackTrace();
        }

        return "";
    }

    protected static void setCookie(HttpExchange exchange, Cookie cookie){
        exchange.getResponseHeaders().add("Set-Cookie", cookie.toString());
    }

    protected static String getCookie(HttpExchange exchange){
        return exchange.getRequestHeaders()
                .getOrDefault("Cookie", List.of(""))
                .getFirst();
    }

    protected String getQueryParams(HttpExchange exchange){
        String query = exchange.getRequestURI().getQuery();
        return Objects.nonNull(query) ? query : "";
    }

    protected void redirect303(HttpExchange exchange, String path) {
        try {
            exchange.getResponseHeaders().add("Location", path);

            exchange.sendResponseHeaders(303, 0);

            exchange.getResponseBody().close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public final void start() {
        server.start();
    }
}
