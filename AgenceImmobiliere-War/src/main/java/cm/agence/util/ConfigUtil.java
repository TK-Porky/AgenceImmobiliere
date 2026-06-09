package cm.agence.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Utilitaire de configuration portable.
 * Charge les propriétés dans cet ordre de priorité :
 * 1. Propriétés système JVM (-Dkey=value)
 * 2. Variables d'environnement (KEY=VALUE)
 * 3. Fichier src/main/resources/config.properties
 */
public class ConfigUtil {
    private static final Logger LOG = Logger.getLogger(ConfigUtil.class.getName());
    private static final Properties FILE_PROPS = new Properties();
    private static final String CONFIG_FILE = "config.properties";

    static {
        try (InputStream is = ConfigUtil.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (is != null) {
                FILE_PROPS.load(is);
                LOG.info("Fichier " + CONFIG_FILE + " chargé avec succès.");
            } else {
                LOG.fine("Fichier " + CONFIG_FILE + " non trouvé dans le classpath.");
            }
        } catch (IOException e) {
            LOG.log(Level.SEVERE, "Erreur lors du chargement de " + CONFIG_FILE, e);
        }
    }

    /**
     * Récupère une propriété de manière portable.
     * @param key La clé de la propriété (ex: sms.at.username)
     * @param defaultValue Valeur par défaut si non trouvée
     * @return La valeur trouvée ou defaultValue
     */
    public static String getProperty(String key, String defaultValue) {
        // 1. Propriété système (-Dkey=value)
        String value = System.getProperty(key);
        if (value != null) return value;

        // 2. Variable d'environnement (Sms.At.Username -> SMS_AT_USERNAME)
        String envKey = key.replace('.', '_').toUpperCase();
        value = System.getenv(envKey);
        if (value != null) return value;

        // 3. Fichier config.properties
        value = FILE_PROPS.getProperty(key);
        if (value != null) return value;

        return defaultValue;
    }

    public static String getProperty(String key) {
        return getProperty(key, null);
    }
}
