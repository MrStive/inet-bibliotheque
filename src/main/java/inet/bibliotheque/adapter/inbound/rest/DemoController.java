package inet.bibliotheque.adapter.inbound.rest;

import static org.springframework.http.HttpStatus.CREATED;

import inet.bibliotheque.application.inbound.usecase.CreateDemoUseCase;
import inet.bibliotheque.application.inbound.usecase.DeleteDemoByIdUseCase;
import inet.bibliotheque.application.inbound.usecase.GetAllDemoUseCase;
import inet.bibliotheque.application.inbound.usecase.GetDemoByIdUseCase;
import inet.bibliotheque.application.inbound.usecase.UpdateDemoUseCase;
import inet.generated.bibliotheque.adapter.inbound.rest.api.DemoApi;
import inet.generated.bibliotheque.adapter.inbound.rest.dto.CreateDemoDTO;
import inet.generated.bibliotheque.adapter.inbound.rest.dto.CreationResponseDTO;
import inet.generated.bibliotheque.adapter.inbound.rest.dto.DemoDTO;
import inet.generated.bibliotheque.adapter.inbound.rest.dto.UpdateDemoDTO;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DemoController implements DemoApi {

    private final CreateDemoUseCase createDemoUseCase;
    private final GetAllDemoUseCase getAllDemoUseCase;
    private final GetDemoByIdUseCase getDemoByIdUseCase;
    private final UpdateDemoUseCase updateDemoUseCase;
    private final DeleteDemoByIdUseCase deleteDemoByIdUseCase;
    private final DemoRestMapper demoRestMapper;

    public DemoController(
            CreateDemoUseCase createDemoUseCase,
            GetAllDemoUseCase getAllDemoUseCase,
            GetDemoByIdUseCase getDemoByIdUseCase,
            UpdateDemoUseCase updateDemoUseCase,
            DeleteDemoByIdUseCase deleteDemoByIdUseCase,
            DemoRestMapper demoRestMapper) {
        this.createDemoUseCase = createDemoUseCase;
        this.getAllDemoUseCase = getAllDemoUseCase;
        this.getDemoByIdUseCase = getDemoByIdUseCase;
        this.updateDemoUseCase = updateDemoUseCase;
        this.deleteDemoByIdUseCase = deleteDemoByIdUseCase;
        this.demoRestMapper = demoRestMapper;
    }

    @Override
    public ResponseEntity<List<DemoDTO>> fetchAllDemo() {
        List<DemoDTO> response =
                getAllDemoUseCase.execute().stream().map(demoRestMapper::fromDomain).toList();
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<DemoDTO> fetchDemoById(UUID demoId) {
        DemoDTO response =
                demoRestMapper.fromDomain(getDemoByIdUseCase.execute(new GetDemoByIdUseCase.DemoQuery(demoId)));
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<CreationResponseDTO> createDemo(CreateDemoDTO createDemoDTO) {
        CreationResponseDTO response =
                demoRestMapper.fromDomain(
                        createDemoUseCase.execute(demoRestMapper.toCreateDemo(createDemoDTO)));
        return ResponseEntity.status(CREATED)
                .body(response);
    }

    @Override
    public ResponseEntity<DemoDTO> updateDemo(UUID demoId, UpdateDemoDTO updateDemoDTO) {
        DemoDTO response =
                demoRestMapper.fromDomain(
                        updateDemoUseCase.execute(demoRestMapper.toUpdateDemo(demoId, updateDemoDTO)));
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<Void> deleteDemo(UUID demoId) {
        deleteDemoByIdUseCase.execute(demoId);
        return ResponseEntity.noContent().build();
    }
}
