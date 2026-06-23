package alpine;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import java.net.URL;
import java.util.Map;

import static com.github.stefanbirkner.systemlambda.SystemLambda.withEnvironmentVariable;
import static com.github.stefanbirkner.systemlambda.SystemLambda.restoreSystemProperties;
import static org.assertj.core.api.Assertions.assertThat;

class ConfigTest {

    @AfterEach
    protected void tearDown() {
        Config.reset();
    }

    @AfterAll
    protected static void tearDownClass() {
        Config.getInstance().init(); // Ensure we're not affecting other tests
    }

    @Test
    protected void testGetPassThroughPropertiesEmpty() {
        Config.getInstance().init();

        assertThat(Config.getInstance().getPassThroughProperties("datanucleus")).isEmpty();
    }

    @Test
    protected void testGetPassThroughProperties() throws Exception {
        final URL propertiesUrl = ConfigTest.class.getResource("/Config_testGetPassThroughProperties.properties");
        assertThat(propertiesUrl).isNotNull();

        restoreSystemProperties(() -> {
            System.setProperty("alpine.application.properties", propertiesUrl.getPath());

            Config.getInstance().init();

            withEnvironmentVariable("ALPINE_FOO", "fromEnv1")
                .and("ALPINE_DATANUCLEUS", "fromEnv2")
                .and("ALPINE_DATANUCLEUS_FOO", "fromEnv3")
                .and("ALPINE_DATANUCLEUS_FOO_BAR", "fromEnv4")
                .and("ALPINE_DATA_NUCLEUS_FOO", "fromEnv5")
                .and("DATANUCLEUS_FOO", "fromEnv6")
                .and("ALPINE_DATANUCLEUS_FROM_ENV", "fromEnv7")
                .and("alpine_datanucleus_from_env_lowercase", "fromEnv8")
                .and("Alpine_DataNucleus_From_Env_MixedCase", "fromEnv9")
                .execute(() -> {
                    assertThat(Config.getInstance().getPassThroughProperties("datanucleus"))
                        .containsExactlyInAnyOrderEntriesOf(Map.of(
                            "datanucleus.foo", "fromEnv3", // ENV takes precedence over properties
                            "datanucleus.foo.bar", "fromEnv4", // ENV takes precedence over properties
                            "datanucleus.from.env", "fromEnv7",
                            "datanucleus.from.props", "fromProps7"
                        ));
                });
        });
    }

}
