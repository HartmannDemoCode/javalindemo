package dk.cphbusiness.rest.routes;

import dk.cphbusiness.rest.controllers.PersonController;
import dk.cphbusiness.rest.controllers.PersonEntityController;
import dk.cphbusiness.security.controllers.SecurityController;
import dk.cphbusiness.security.SecurityRoutes.Role;
import io.javalin.apibuilder.EndpointGroup;

import static io.javalin.apibuilder.ApiBuilder.*;

/**
 * Purpose: To demonstrate the use of unprotected routes and protected ones
 *
 * Author: Thomas Hartmann
 */
public class RestRoutes implements IRouteProvider {
    PersonController personController = new PersonController(); // IN memory person collection
    PersonEntityController personEntityController = PersonEntityController.getInstance(); // Person collection in DB
    SecurityController securityController = SecurityController.getInstance();

    //    public EndpointGroup getOpenRoutes() {
    @Override
    public EndpointGroup getRouteResource(String resourceName) {
        return switch (resourceName.toLowerCase()) {
            case "open/person" -> () -> {
                path("open", () -> {
                    path("person", () -> {
                        get("/", personController.getAll(), Role.ANYONE);
                        get("/{id}", personController.getById(), Role.ANYONE);
                        get("/email/{email}", personController.getByEmail(), Role.ANYONE);
                        post("/", personController.create(), Role.ANYONE);
                        put("/{id}", personController.update(), Role.ANYONE);
                        delete("/{id}", personController.delete(), Role.ANYONE);
                    });
                });
            };

            case "person" -> () -> {
                path("/person", () -> {
                    before(securityController::authenticate);
                    get("/", personEntityController.getAll(), Role.ANYONE);
                    get("/resetdata", personEntityController.resetData(), Role.ADMIN);
                    get("/{id}", personEntityController.getById(), Role.ANYONE);
                    post("/", personEntityController.create(), Role.ADMIN);
                    put("/{id}", personEntityController.update(), Role.ADMIN);
                    delete("/{id}", personEntityController.delete(), Role.ADMIN);
                });
            };

            default -> throw new IllegalArgumentException("Unknown resource name: " + resourceName);
        };
    }
}