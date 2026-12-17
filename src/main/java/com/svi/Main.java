package com.svi;

import java.util.Collections;
import java.util.Map;
import javax.ws.rs.ApplicationPath;
import javax.ws.rs.core.Application;

@ApplicationPath("/api/v1")
public class Main extends Application {

    @Override
    public Map<String, Object> getProperties() {
        return Collections.singletonMap("jersey.config.server.wadl.disableWadl", true);
    }
}
