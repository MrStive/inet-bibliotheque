package inet.bibliotheque;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "bibliotheque.demo.seed-enabled=false")
class BibliothequeApplicationTests {

    @Test
    void contextLoads() {}

}
