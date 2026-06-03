document.addEventListener('DOMContentLoaded', () => {
    
    const authToggle = document.getElementById('toggle-auth');
    const cacheToggle = document.getElementById('toggle-cache');
    
    const btnReset = document.getElementById('btn-reset');
    const btnInject = document.getElementById('btn-inject');
    const btnInjectGraphql = document.getElementById('btn-inject-graphql');
    const btnFetch = document.getElementById('btn-fetch');
    const btnFetchGraphql = document.getElementById('btn-fetch-graphql');
    const consoleOutput = document.getElementById('console-output');

    // Mettre à jour l'état initial
    fetchConfig();

    async function fetchConfig() {
        try {
            const response = await fetch('/api/settings');
            const data = await response.json();
            authToggle.checked = data.authEnabled;
            cacheToggle.checked = data.cacheEnabled;
        } catch (error) {
            logToConsole('Erreur: Impossible de joindre le backend.', 'red');
        }
    }

    async function toggleSetting(endpoint, isEnabled) {
        try {
            const formData = new URLSearchParams();
            formData.append("enabled", isEnabled);
            
            const response = await fetch(`/api/settings/${endpoint}`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded'
                },
                body: formData.toString()
            });
            await response.json();
            logToConsole(`Architecture mise à jour : '${endpoint}' est ${isEnabled ? 'ON' : 'OFF'}`, isEnabled ? '#f59e0b' : '');
        } catch (error) {
            logToConsole(`Erreur lors de l'activation de ${endpoint}`, 'red');
        }
    }

    authToggle.addEventListener('change', (e) => {
        toggleSetting('auth', e.target.checked);
    });

    cacheToggle.addEventListener('change', (e) => {
        toggleSetting('cache', e.target.checked);
    });

    // Helper for disabling/enabling buttons
    function setButtonsDisabled(disabled) {
        btnReset.disabled = disabled;
        btnInject.disabled = disabled;
        btnInjectGraphql.disabled = disabled;
        btnFetch.disabled = disabled;
        btnFetchGraphql.disabled = disabled;
    }

    // Helper for Auth Header
    function getHeaders() {
        const headers = {
            'Content-Type': 'application/json'
        };
        if (authToggle.checked) {
            // Un vrai token JWT sera demandé et vérifié par l'AuthFunction (simulé ici par un faux token pour forcer l'échec/signature CPU)
            headers['Authorization'] = 'Bearer fake-token-to-trigger-real-cpu-verification';
        }
        return headers;
    }

    btnReset.addEventListener('click', async () => {
        logToConsole(`> Envoi de la requête RESET (DELETE /api/clients)...`);
        setButtonsDisabled(true);
        const start = performance.now();
        
        try {
            await fetch('/api/clients', { 
                method: 'DELETE',
                headers: getHeaders()
            });
            const end = performance.now();
            logToConsole(`✓ BASE DE DONNÉES VIDÉE en ${(end - start).toFixed(2)} ms !`, '#ef4444');
        } catch (error) {
            logToConsole(`❌ Erreur réseau: ${error.message}`, '#ff5f56');
        } finally {
            setTimeout(() => setButtonsDisabled(false), 500);
        }
    });

    btnInject.addEventListener('click', async () => {
        logToConsole(`> Envoi de la requête d'INJECTION REST (POST /api/clients/inject)...`);
        setButtonsDisabled(true);
        const start = performance.now();
        
        try {
            const response = await fetch('/api/clients/inject', { 
                method: 'POST',
                headers: getHeaders()
            });
            const clients = await response.json();
            const end = performance.now();
            logToConsole(`✓ INJECTION REST terminée en ${(end - start).toFixed(2)} ms. ${clients.length} clients insérés en base !`, '#10b981');
        } catch (error) {
            logToConsole(`❌ Erreur réseau: ${error.message}`, '#ff5f56');
        } finally {
            setTimeout(() => setButtonsDisabled(false), 500);
        }
    });

    btnInjectGraphql.addEventListener('click', async () => {
        logToConsole(`> Envoi de la requête d'INJECTION GRAPHQL (POST /graphql)...`);
        setButtonsDisabled(true);
        const start = performance.now();
        
        try {
            const response = await fetch('/graphql', { 
                method: 'POST',
                headers: getHeaders(),
                body: JSON.stringify({ query: 'mutation { insertClients { id nom email } }' })
            });
            const result = await response.json();
            const clients = result.data.insertClients;
            const end = performance.now();
            logToConsole(`✓ INJECTION GRAPHQL terminée en ${(end - start).toFixed(2)} ms. ${clients.length} clients insérés !`, '#e10098');
        } catch (error) {
            logToConsole(`❌ Erreur réseau: ${error.message}`, '#ff5f56');
        } finally {
            setTimeout(() => setButtonsDisabled(false), 500);
        }
    });

    btnFetch.addEventListener('click', async () => {
        logToConsole(`> Envoi de la requête de RÉCUPÉRATION REST (GET /api/clients)...`);
        setButtonsDisabled(true);
        const start = performance.now();
        
        try {
            const response = await fetch('/api/clients', {
                headers: getHeaders()
            });
            const clients = await response.json();
            const end = performance.now();
            logToConsole(`✓ RÉCUPÉRATION REST terminée en ${(end - start).toFixed(2)} ms. ${clients.length} clients lus !`, '#3b82f6');
        } catch (error) {
            logToConsole(`❌ Erreur réseau: ${error.message}`, '#ff5f56');
        } finally {
            setTimeout(() => setButtonsDisabled(false), 500);
        }
    });

    btnFetchGraphql.addEventListener('click', async () => {
        logToConsole(`> Envoi de la requête de RÉCUPÉRATION GRAPHQL (POST /graphql)...`);
        setButtonsDisabled(true);
        const start = performance.now();
        
        try {
            const response = await fetch('/graphql', {
                method: 'POST',
                headers: getHeaders(),
                body: JSON.stringify({ query: '{ clients { id nom email } }' })
            });
            const result = await response.json();
            const clients = result.data.clients;
            const end = performance.now();
            logToConsole(`✓ RÉCUPÉRATION GRAPHQL terminée en ${(end - start).toFixed(2)} ms. ${clients.length} clients lus !`, '#e10098');
        } catch (error) {
            logToConsole(`❌ Erreur réseau: ${error.message}`, '#ff5f56');
        } finally {
            setTimeout(() => setButtonsDisabled(false), 500);
        }
    });

    function logToConsole(message, color = '') {
        const time = new Date().toLocaleTimeString();
        const div = document.createElement('div');
        div.innerHTML = `<span style="color:#64748b">[${time}]</span> ${color ? `<span style="color:${color}">${message}</span>` : message}`;
        
        consoleOutput.appendChild(div);
        consoleOutput.scrollTop = consoleOutput.scrollHeight;
    }
});
