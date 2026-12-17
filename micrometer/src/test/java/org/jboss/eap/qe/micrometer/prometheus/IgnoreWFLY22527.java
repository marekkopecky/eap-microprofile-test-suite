package org.jboss.eap.qe.micrometer.prometheus;

import java.nio.file.Paths;

import org.junit.Assume;
import org.wildfly.extras.creaper.core.online.ModelNodeResult;
import org.wildfly.extras.creaper.core.online.OnlineManagementClient;

/**
 * Helper to ignore tests on WildFly versions affected by WFLY-22527 bug.
 */
public class IgnoreWFLY22527 {

    /**
     * Skip test execution if running on WildFly with major version less than 43.
     *
     * @param client online management client to determine server version
     */
    public static void assume(OnlineManagementClient client) throws Exception {
        if (!serverTypeCheck()) {
            int majorVersion = getWildFlyMajorVersion(client);
            Assume.assumeTrue("Skipping test: WFLY-22527 on WildFly < 43", majorVersion >= 43);
        }
    }

    /**
     * Check whether running server is JBoss EAP or WildFly.
     *
     * @return true if EAP, false if WildFly
     */
    private static boolean serverTypeCheck() {
        String manifectArtifactId = System.getProperty("channel-manifest.artifactId");
        String jbossDist = System.getProperty("jboss.dist");
        // standard distribution
        return (System.getProperty("ts.bootable") == null
                && jbossDist != null
                && Paths.get(jbossDist).getFileName().toString().toLowerCase().contains("eap")) ||
        // bootable jar distribution
                (System.getProperty("ts.bootable") != null && manifectArtifactId != null
                        && manifectArtifactId.toLowerCase().contains("eap"));
    }

    /**
     * Retrieve WildFly major version from product-version attribute via management client.
     *
     * @param client online management client
     * @return major version number
     */
    private static int getWildFlyMajorVersion(OnlineManagementClient client) throws Exception {
        ModelNodeResult result = client.execute(":read-resource");
        if (result.isSuccess() && result.value().hasDefined("product-version")) {
            String productVersion = result.value().get("product-version").asString();
            if (!productVersion.isBlank()) {
                String major = productVersion.split("[.-]")[0];
                return Integer.parseInt(major);
            }
        }
        throw new RuntimeException("Unable to get server version");
    }
}
