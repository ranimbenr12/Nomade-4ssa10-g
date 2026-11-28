package com.nomade.gateway.fallback;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.Map;

/**
 * Bonus - Circuit Breaker : réponse de repli quand le Transport Service est indisponible.
 * @RequestMapping (toutes méthodes) car le forward conserve la méthode HTTP d'origine (GET, POST, PATCH).
 * On renvoie 503 plutôt que 200 pour que le client sache que la requête n'a pas été traitée.
 */
@RestController
public class FallbackController {

    @RequestMapping("/fallback/transport")
    public Mono<ResponseEntity<Map<String, Object>>> transportFallback() {
        return Mono.just(ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
                "message", "Service Transport temporairement indisponible",
                "degraded", true)));
    }
}
