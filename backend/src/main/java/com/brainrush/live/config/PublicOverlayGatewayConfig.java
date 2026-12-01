package com.brainrush.live.config;

import org.apache.catalina.connector.Connector;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Configuration;
import java.net.InetAddress;

/** A loopback-only origin dedicated to the HTTPS tunnel. The request filter is the security boundary. */
@Configuration
public class PublicOverlayGatewayConfig implements WebServerFactoryCustomizer<TomcatServletWebServerFactory> {
    private final BrainRushProperties properties;
    public PublicOverlayGatewayConfig(BrainRushProperties properties){this.properties=properties;}
    @Override public void customize(TomcatServletWebServerFactory factory){
        var connector=new Connector(TomcatServletWebServerFactory.DEFAULT_PROTOCOL);
        connector.setPort(properties.publicGateway().port());
        connector.setProperty("address",InetAddress.getLoopbackAddress().getHostAddress());
        connector.setScheme("http");connector.setSecure(false);
        factory.addAdditionalTomcatConnectors(connector);
    }
}
