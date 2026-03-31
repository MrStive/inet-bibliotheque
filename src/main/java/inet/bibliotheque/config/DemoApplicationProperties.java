package inet.bibliotheque.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Setter
@Getter
@ConfigurationProperties(prefix = "bibliotheque.demo")
public class DemoApplicationProperties {

    private boolean seedEnabled = true;

}
