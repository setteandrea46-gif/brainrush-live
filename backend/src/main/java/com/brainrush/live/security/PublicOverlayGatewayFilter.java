package com.brainrush.live.security;

import com.brainrush.live.config.BrainRushProperties;
import jakarta.servlet.*;import jakarta.servlet.http.*;
import org.springframework.core.Ordered;import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

/** Deny-by-default filter for the tunnel origin. Admin/control/solution endpoints never reach MVC. */
@Component @Order(Ordered.HIGHEST_PRECEDENCE)
public class PublicOverlayGatewayFilter extends OncePerRequestFilter {
    private final BrainRushProperties properties;
    public PublicOverlayGatewayFilter(BrainRushProperties properties){this.properties=properties;}
    @Override protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,FilterChain chain)throws ServletException,IOException{
        if(request.getLocalPort()!=properties.publicGateway().port()){chain.doFilter(request,response);return;}
        String path=request.getRequestURI();String method=request.getMethod();
        boolean safeMethod="GET".equals(method)||"HEAD".equals(method);
        boolean publicApi=path.equals("/api/public/snapshot")||path.equals("/api/public/leaderboard");
        boolean allowed=safeMethod&&(path.equals("/live")||path.equals("/index.html")||path.equals("/favicon.svg")||path.startsWith("/assets/")||publicApi||path.equals("/ws"));
        if(!allowed){response.sendError(HttpServletResponse.SC_NOT_FOUND);return;}
        response.setHeader("Cache-Control",path.startsWith("/assets/")?"public, max-age=3600":"no-store");
        response.setHeader("X-Robots-Tag","noindex, nofollow, noarchive");
        chain.doFilter(request,response);
    }
}
