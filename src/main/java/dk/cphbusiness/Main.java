package dk.cphbusiness;

import dk.cphbusiness.rest.ApplicationConfig;
import dk.cphbusiness.rest.routes.RestRoutes;
import dk.cphbusiness.security.SecurityRoutes;
import static io.javalin.apibuilder.ApiBuilder.*;

public class Main {
    public static void main(String[] args) {

        RestRoutes restRoutes = new RestRoutes();
        SecurityRoutes securityRoutes = new SecurityRoutes();

        ApplicationConfig.getInstance()
                .security()
                .route(securityRoutes.getRouteResource("auth"))
                .route(securityRoutes.getRouteResource("protected"))
                .route(restRoutes.getRouteResource("open/person"))
                .route(restRoutes.getRouteResource("person"))
                .route(() -> {
                    path("/index", () -> {
                        get("/", ctx -> ctx.render("index.html"));
                    });
                })
                .cors()
                .exceptions()
                .apiExceptions()
                .start(7070);
    }
}