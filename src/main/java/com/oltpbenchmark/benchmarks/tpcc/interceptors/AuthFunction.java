package com.oltpbenchmark.benchmarks.tpcc.interceptors;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.JWTVerifier;
import com.oltpbenchmark.benchmarks.tpcc.config.InterceptorConfigManager;
import org.springframework.stereotype.Component;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class AuthFunction implements RestIntermediary {

    private final InterceptorConfigManager configManager;
    private final Algorithm algorithm;
    private final JWTVerifier verifier;

    public AuthFunction(InterceptorConfigManager configManager) {
        this.configManager = configManager;
        // HMAC256 avec une clé secrète pour simuler une vraie sécurité cryptographique
        this.algorithm = Algorithm.HMAC256("mon-secret-super-securise-pour-le-projet-energie");
        this.verifier = JWT.require(algorithm)
                .withIssuer("auth0")
                .build();
    }

    @Override
    public String getPhaseName() {
        return "AUTH";
    }

    @Override
    public boolean isEnabled() {
        return configManager.isAuthEnabled();
    }

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) {
        String authHeader = request.getHeader("Authorization");
        
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            // Si pas de token, on pourrait bloquer la requête en vrai (response.setStatus(401)),
            // mais on va juste "simuler" la vérification d'un faux token pour forcer le calcul CPU
            authHeader = "Bearer " + JWT.create()
                    .withIssuer("auth0")
                    .sign(algorithm);
        }

        String token = authHeader.substring(7);

        try {
            // C'est ici que la cryptographie et la vérification CPU se produisent réellement !
            DecodedJWT jwt = verifier.verify(token);
        } catch (JWTVerificationException exception){
            // Invalid signature/claims
        }
    }
}
