package inet.bibliotheque.e2e.steps;

import static org.assertj.core.api.Assertions.assertThat;

import inet.bibliotheque.adapter.outbound.persistence.jpa.repository.DemoSpringRepository;
import inet.bibliotheque.e2e.HttpClient;
import io.cucumber.java8.En;
import org.springframework.beans.factory.annotation.Autowired;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class CommonSteps implements En {

    @Autowired
    private HttpClient httpClient;

    @Autowired
    private DemoSpringRepository demoSpringRepository;

    public CommonSteps() {
        Before(() -> demoSpringRepository.deleteAll());

        Then(
                "the last response status should be {int}",
                (Integer httpStatus) -> assertThat(httpClient.lastStatus()).isEqualTo(httpStatus));

        Then(
                "the last response body should contain the error code {string}",
                (String errorCode) -> assertThat(httpClient.lastBodyAsString()).contains(errorCode));
    }
}
