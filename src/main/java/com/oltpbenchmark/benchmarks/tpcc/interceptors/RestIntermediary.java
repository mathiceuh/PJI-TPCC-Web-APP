package com.oltpbenchmark.benchmarks.tpcc.interceptors;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Interface fondamentale du framework de profilage.
 * Toute classe implémentant cette interface sera automatiquement scannée
 * et injectée dans la chaîne REST, avec génération des métriques joule-profiler.
 */
public interface RestIntermediary {
    
    /**
     * Le nom unique de la phase (qui sera préfixé et suffixé par __ lors des logs Joule).
     * @return Par ex: "AUTH", "LOGGING", "CACHE"
     */
    String getPhaseName();

    /**
     * Permet l'activation/désactivation dynamique par le tableau de bord.
     */
    boolean isEnabled();

    /**
     * L'opération technique de l'intermédiaire lui-même.
     */
    void execute(HttpServletRequest request, HttpServletResponse response) throws Exception;
}
