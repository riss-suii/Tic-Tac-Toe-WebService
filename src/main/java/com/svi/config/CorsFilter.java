
package com.svi.config;

import javax.servlet.ServletContext;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.container.ContainerResponseFilter;
import javax.ws.rs.ext.Provider;
import javax.ws.rs.core.Context;

@Provider
public class CorsFilter implements ContainerResponseFilter {

    @Context
    private ServletContext servletContext;

    @Override
    public void filter(
            ContainerRequestContext request,
            ContainerResponseContext response) {

        AppConfig config = (AppConfig)
                servletContext.getAttribute("appConfig");

        String origin = request.getHeaderString("Origin");

        if (config == null) {
            return;
        }

        if (config.getAllowedOrigins().contains("*")) {
            response.getHeaders().putSingle(
                    "Access-Control-Allow-Origin", "*");
        } else if (config.isOriginAllowed(origin)) {
            response.getHeaders().putSingle(
                    "Access-Control-Allow-Origin", origin);
            response.getHeaders().add("Vary", "Origin");
        }

        response.getHeaders().putSingle(
                "Access-Control-Allow-Methods", "GET, POST, OPTIONS");

        response.getHeaders().putSingle(
                "Access-Control-Allow-Headers",
                "Content-Type, Accept, Authorization");

        response.getHeaders().putSingle(
                "Access-Control-Max-Age", "3600");
    }
}
