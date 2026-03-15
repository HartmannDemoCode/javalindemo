package dk.cphbusiness.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import dk.cphbusiness.utils.Utils;
import dk.cphbusiness.security.controllers.SecurityController;
import dk.cphbusiness.rest.routes.IRouteProvider;
import io.javalin.apibuilder.EndpointGroup;
import io.javalin.security.RouteRole;

import java.util.Locale;

import static io.javalin.apibuilder.ApiBuilder.*;

/**
 * Purpose: To handle security in the API
 * Author: Thomas Hartmann
 */
public class SecurityRoutes implements IRouteProvider {

    private final ObjectMapper jsonMapper = new Utils().getObjectMapper();
    private final SecurityController securityController = SecurityController.getInstance();

    @Override
    public EndpointGroup getRouteResource(String resourceName) {
        return switch (resourceName.toLowerCase(Locale.ROOT)) {

            case "auth" -> () -> {
                path("/auth", () -> {
                    get("/test", ctx -> ctx.json(
                            jsonMapper.createObjectNode().put("msg", "Hello from Open")
                    ), Role.ANYONE);

                    post("/login", securityController::login, Role.ANYONE);
                    post("/register", securityController::register, Role.ANYONE);
                    put("/makeadmin/{username}", securityController::makeAdmin, Role.ADMIN);
                    get("/verify", securityController::verify, Role.ANYONE);
                });
            };

            case "protected" -> () -> {
                path("/protected", () -> {
                    get("/user_demo",
                            ctx -> ctx.json(jsonMapper.createObjectNode().put("msg", "Hello from USER Protected")),
                            Role.USER
                    );
                    get("/admin_demo",
                            ctx -> ctx.json(jsonMapper.createObjectNode().put("msg", "Hello from ADMIN Protected")),
                            Role.ADMIN
                    );
                });
            };

            default -> throw new IllegalArgumentException("Unknown resource name: " + resourceName);
        };
    }

    public enum Role implements RouteRole {
        ANYONE, USER, ADMIN
    }
}