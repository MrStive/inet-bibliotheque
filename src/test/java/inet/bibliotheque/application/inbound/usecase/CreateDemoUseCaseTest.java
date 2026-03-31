package inet.bibliotheque.application.inbound.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import inet.bibliotheque.domain.demo.Demo;
import inet.bibliotheque.domain.demo.DemoRepository;
import org.junit.jupiter.api.Test;

class CreateDemoUseCaseTest {

    @Test
    void shouldCreateAndPersistDemo() {
        DemoRepository demoRepository = mock(DemoRepository.class);
        CreateDemoUseCase useCase = new CreateDemoUseCase(demoRepository);

        var newId =
                useCase.execute(
                        new CreateDemoUseCase.CreateDemoCommand(
                                "Use case test", "Creating a demo without proprietary dependencies."));

        assertThat(newId).isNotNull();
        verify(demoRepository)
                .insert(argThat(demo -> isExpectedDemo(demo, newId)));
    }

    private boolean isExpectedDemo(Demo demo, java.util.UUID expectedId) {
        return demo != null
                && demo.id().equals(expectedId)
                && demo.getName().value().equals("Use case test")
                && demo.getDescription().value().equals("Creating a demo without proprietary dependencies.");
    }
}
