package com.oltpbenchmark.benchmarks.tpcc.interceptors;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.List;

/**
 * Le super-intercepteur qui orchestre toutes nos fonctions (Plugins).
 * Il se charge des logs standardisés pour `joule-profiler` afin que le profilage
 * énergétique soit automatique et propre pour chaque intermédiaire greffé.
 */
@Component
public class MasterProfiledInterceptor implements HandlerInterceptor {

    // Spring injecte automatiquement TOUTES les classes qui "implements RestIntermediary"
    private final List<RestIntermediary> activeFunctions;

    public MasterProfiledInterceptor(List<RestIntermediary> activeFunctions) {
        this.activeFunctions = activeFunctions;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        for (RestIntermediary function : activeFunctions) {
            
            // Si la fonction est activée depuis le dashboard : on l'exécute avec profilage
            if (function.isEnabled()) {
                // 1. Début de la phase pour Joule
                System.out.println("__" + function.getPhaseName() + "_START__");
                System.out.flush();

                // 2. Traitement de la fonction greffée
                function.execute(request, response);

                // 3. Fin de la phase pour Joule
                System.out.println("__" + function.getPhaseName() + "_END__");
                System.out.flush();
            }
            
        }
        return true; // Continuer la chaîne vers le vrai Controller
    }
}
