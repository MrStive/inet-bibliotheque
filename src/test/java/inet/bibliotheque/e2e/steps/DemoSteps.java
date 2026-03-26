package inet.bibliotheque.e2e.steps;

import static org.assertj.core.api.Assertions.assertThat;

import inet.bibliotheque.e2e.HttpClient;
import inet.generated.bibliotheque.adapter.inbound.rest.dto.CreateDemoDTO;
import inet.generated.bibliotheque.adapter.inbound.rest.dto.CreationResponseDTO;
import inet.generated.bibliotheque.adapter.inbound.rest.dto.DemoDTO;
import io.cucumber.java8.En;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class DemoSteps implements En {

    @Autowired
    private HttpClient httpClient;

    private CreationResponseDTO creationResponse;
    private DemoDTO fetchedDemo;
    private List<DemoDTO> fetchedDemos;

    public DemoSteps() {
        Given(
                "I create a demo named {string} with description {string}",
                (String name, String description) -> {
                    CreateDemoDTO createDemoDTO = new CreateDemoDTO().name(name).description(description);
                    httpClient.post("/api/demos", createDemoDTO);
                    creationResponse = httpClient.readBody(CreationResponseDTO.class);
                });

        When(
                "I fetch the created demo",
                () -> {
                    httpClient.get("/api/demos/{demoId}", creationResponse.getNewId());
                    fetchedDemo = httpClient.readBody(DemoDTO.class);
                });

        When(
                "I fetch all demos",
                () -> {
                    httpClient.get("/api/demos");
                    fetchedDemos = httpClient.readBodyList(DemoDTO[].class);
                });

        When(
                "I try to create an invalid demo",
                () -> httpClient.post("/api/demos", new CreateDemoDTO().name("").description("")));

        Then(
                "the fetched demo should have name {string} and description {string}",
                (String name, String description) -> {
                    assertThat(fetchedDemo.getId()).isEqualTo(creationResponse.getNewId());
                    assertThat(fetchedDemo.getName()).isEqualTo(name);
                    assertThat(fetchedDemo.getDescription()).isEqualTo(description);
                });

        Then(
                "the fetched demo list should contain the created demo",
                () ->
                        assertThat(fetchedDemos)
                                .anySatisfy(
                                        demo -> {
                                            assertThat(demo.getId()).isEqualTo(creationResponse.getNewId());
                                            assertThat(demo.getName()).isNotBlank();
                                        }));
    }
}
