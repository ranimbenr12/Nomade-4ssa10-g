package com.nomade.transport.controller;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Ajoute l'en-tête X-Instance-Port à chaque réponse et le logue :
 * avec 2 instances lancées, on voit dans Postman / les logs quelle instance la Gateway a choisie
 * (Partie 3 du workshop : observation du load balancing).
 */
@Component
public class InstanceHeaderFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(InstanceHeaderFilter.class);

    @Value("${server.port}")
    private String port;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        response.setHeader("X-Instance-Port", port);
        if (!request.getRequestURI().startsWith("/actuator")) {
            log.info("[transport-service:{}] {} {}", port, request.getMethod(), request.getRequestURI());
        }
        chain.doFilter(request, response);
    }
}
