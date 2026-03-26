package inet.bibliotheque.adapter.inbound.rest;

import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import inet.bibliotheque.application.inbound.usecase.CreateDemoUseCase;
import inet.bibliotheque.application.inbound.usecase.DeleteDemoByIdUseCase;
import inet.bibliotheque.application.inbound.usecase.GetAllDemoUseCase;
import inet.bibliotheque.application.inbound.usecase.GetDemoByIdUseCase;
import inet.bibliotheque.application.inbound.usecase.UpdateDemoUseCase;
import inet.bibliotheque.domain.demo.Demo;
import inet.bibliotheque.domain.demo.DemoDescription;
import inet.bibliotheque.domain.demo.DemoId;
import inet.bibliotheque.domain.demo.DemoName;
import inet.bibliotheque.domain.demo.view.DemoView.DemoView_1;
import inet.generated.bibliotheque.adapter.inbound.rest.dto.CreateDemoDTO;
import inet.generated.bibliotheque.adapter.inbound.rest.dto.CreationResponseDTO;
import inet.generated.bibliotheque.adapter.inbound.rest.dto.DemoDTO;
import inet.generated.bibliotheque.adapter.inbound.rest.dto.UpdateDemoDTO;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

@ExtendWith(MockitoExtension.class)
class DemoControllerTest {

    @Mock
    private CreateDemoUseCase createDemoUseCase;

    @Mock
    private GetAllDemoUseCase getAllDemoUseCase;

    @Mock
    private GetDemoByIdUseCase getDemoByIdUseCase;

    @Mock
    private UpdateDemoUseCase updateDemoUseCase;

    @Mock
    private DeleteDemoByIdUseCase deleteDemoByIdUseCase;

    @Mock
    private DemoRestMapper demoRestMapper;

    private DemoController demoController;

    @BeforeEach
    void setUp() {
        demoController =
                new DemoController(
                        createDemoUseCase,
                        getAllDemoUseCase,
                        getDemoByIdUseCase,
                        updateDemoUseCase,
                        deleteDemoByIdUseCase,
                        demoRestMapper);
    }

    @Test
    void fetchAllDemoShouldReturnAllMappedDemos() {
        UUID firstId = UUID.randomUUID();
        UUID secondId = UUID.randomUUID();
        DemoView_1 firstView =
                new DemoView_1(firstId, "Demo 1", "Description 1", LocalDateTime.now(), LocalDateTime.now());
        DemoView_1 secondView =
                new DemoView_1(secondId, "Demo 2", "Description 2", LocalDateTime.now(), LocalDateTime.now());
        DemoDTO firstDto = new DemoDTO().id(firstId).name("Demo 1").description("Description 1");
        DemoDTO secondDto = new DemoDTO().id(secondId).name("Demo 2").description("Description 2");

        given(getAllDemoUseCase.execute()).willReturn(List.of(firstView, secondView));
        given(demoRestMapper.fromDomain(firstView)).willReturn(firstDto);
        given(demoRestMapper.fromDomain(secondView)).willReturn(secondDto);

        var resultUnderTest =
                given()
                        .standaloneSetup(demoController)
                .when()
                        .get("/demo")
                .then()
                        .statusCode(HttpStatus.OK.value())
                        .extract()
                        .body()
                        .jsonPath()
                        .getList("$", DemoDTO.class);

        assertThat(resultUnderTest).containsExactly(firstDto, secondDto);
    }

    @Test
    void createDemoShouldReturnCreatedResponse() {
        UUID demoId = UUID.randomUUID();
        CreateDemoDTO request = new CreateDemoDTO().name("Demo test").description("Description test");
        CreateDemoUseCase.CreateDemoCommand command =
                new CreateDemoUseCase.CreateDemoCommand(request.getName(), request.getDescription());
        CreationResponseDTO expected = new CreationResponseDTO().newId(demoId);

        given(demoRestMapper.toCreateDemo(request)).willReturn(command);
        given(createDemoUseCase.execute(command)).willReturn(demoId);
        given(demoRestMapper.fromDomain(demoId)).willReturn(expected);

        var response =
                given()
                        .standaloneSetup(demoController)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .body(request)
                .when()
                        .post("/demo")
                .then()
                        .statusCode(HttpStatus.CREATED.value())
                        .extract()
                        .as(CreationResponseDTO.class);

        assertThat(response).isEqualTo(expected);
    }

    @Test
    void fetchDemoByIdShouldReturnMappedDemo() {
        UUID demoId = UUID.randomUUID();
        DemoView_1 view =
                new DemoView_1(demoId, "Demo test", "Description test", LocalDateTime.now(), LocalDateTime.now());
        DemoDTO expected = new DemoDTO().id(demoId).name("Demo test").description("Description test");

        given(getDemoByIdUseCase.execute(any(GetDemoByIdUseCase.DemoQuery.class))).willReturn(view);
        given(demoRestMapper.fromDomain(view)).willReturn(expected);

        var response =
                given()
                        .standaloneSetup(demoController)
                        .pathParam("demoId", demoId)
                .when()
                        .get("/demo/{demoId}")
                .then()
                        .statusCode(HttpStatus.OK.value())
                        .extract()
                        .as(DemoDTO.class);

        assertThat(response).isEqualTo(expected);
    }

    @Test
    void updateDemoShouldReturnMappedDemo() {
        UUID demoId = UUID.randomUUID();
        UpdateDemoDTO request = new UpdateDemoDTO().name("Updated demo").description("Updated description");
        UpdateDemoUseCase.UpdateDemoCommand command =
                new UpdateDemoUseCase.UpdateDemoCommand(demoId, request.getName(), request.getDescription());
        Demo updatedDemo = Demo.of(
                new DemoId(demoId),
                new DemoName(request.getName()),
                new DemoDescription(request.getDescription()),
                LocalDateTime.parse("2026-03-26T09:00:00"),
                LocalDateTime.parse("2026-03-26T09:10:00"));
        DemoDTO expected = new DemoDTO().id(demoId).name("Updated demo").description("Updated description");

        given(demoRestMapper.toUpdateDemo(demoId, request)).willReturn(command);
        given(updateDemoUseCase.execute(command)).willReturn(updatedDemo);
        given(demoRestMapper.fromDomain(updatedDemo)).willReturn(expected);

        var response =
                given()
                        .standaloneSetup(demoController)
                        .pathParam("demoId", demoId)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .body(request)
                .when()
                        .put("/demo/{demoId}")
                .then()
                        .statusCode(HttpStatus.OK.value())
                        .extract()
                        .as(DemoDTO.class);

        assertThat(response).isEqualTo(expected);
    }

    @Test
    void deleteDemoShouldReturnNoContent() {
        UUID demoId = UUID.randomUUID();

        given()
                .standaloneSetup(demoController)
                .pathParam("demoId", demoId)
        .when()
                .delete("/demo/{demoId}")
        .then()
                .statusCode(HttpStatus.NO_CONTENT.value());

        verify(deleteDemoByIdUseCase).execute(demoId);
    }
}
