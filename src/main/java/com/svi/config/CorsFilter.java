package com.svi.config;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.container.ContainerResponseFilter;
import javax.ws.rs.container.PreMatching;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.Provider;

/** Answers CORS preflight requests and adds the CORS headers to every response. */
@Provider
@PreMatching
@ApplicationScoped
public class CorsFilter implements ContainerRequestFilter, ContainerResponseFilter {

    private final AppConfig config;

    @Inject
    public CorsFilter(AppConfig config) {
        this.config = config;
    }

    /** Required by CDI to create the client proxy. */
    protected CorsFilter() {
        this.config = null;
    }

    @Override
    public void filter(ContainerRequestContext request) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            request.abortWith(Response.ok().build());
        }
    }

    @Override
    public void filter(ContainerRequestContext request, ContainerResponseContext response) {
        String origin = request.getHeaderString("Origin");
        MultivaluedMap<String, Object> headers = response.getHeaders();

        if (config.getAllowedOrigins().contains("*")) {
            headers.putSingle("Access-Control-Allow-Origin", "*");
        } else if (config.isOriginAllowed(origin)) {
            headers.putSingle("Access-Control-Allow-Origin", origin);
            headers.add("Vary", "Origin");
        }

        headers.putSingle("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        headers.putSingle("Access-Control-Allow-Headers", "Content-Type, Accept, Authorization");
        headers.putSingle("Access-Control-Max-Age", "3600");
    }
}
