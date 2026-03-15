package dk.cphbusiness.rest.routes;

import io.javalin.apibuilder.EndpointGroup;

public interface IRouteProvider {
    EndpointGroup getRouteResource(String resourceName);
}
