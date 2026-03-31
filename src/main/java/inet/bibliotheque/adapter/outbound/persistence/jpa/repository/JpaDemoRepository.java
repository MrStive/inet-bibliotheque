package inet.bibliotheque.adapter.outbound.persistence.jpa.repository;

import inet.bibliotheque.adapter.exception.DemoNotFoundException;
import inet.bibliotheque.adapter.outbound.persistence.jpa.repository.mapper.DemoJpaMapper;
import inet.bibliotheque.domain.demo.Demo;
import inet.bibliotheque.domain.demo.DemoId;
import inet.bibliotheque.domain.demo.DemoRepository;
import inet.bibliotheque.domain.demo.view.DemoView.DemoView_1;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.EmptyResultDataAccessException;

@RequiredArgsConstructor
public class JpaDemoRepository implements DemoRepository {

    private final DemoSpringRepository demoSpringRepository;
    private final DemoJpaMapper demoJpaMapper;

    @Override
    public void insert(Demo value) {
        demoSpringRepository.save(demoJpaMapper.fromDomain(value));
    }

    @Override
    public void update(Demo value) {
        var demoJpa = demoSpringRepository
                .findById(value.getId().value())
                .orElseThrow(() -> new DemoNotFoundException(value.getId().value()));
        demoJpaMapper.fromDomain(demoJpa, value);
        demoSpringRepository.save(demoJpa);
    }

    @Override
    public List<DemoView_1> loadAllView_1() {
        return demoSpringRepository.findAllAsView_1();
    }

    @Override
    public DemoView_1 loadDemoByIdView_1(UUID demoId) {
        return demoSpringRepository.findByIdAsView_1(demoId).orElseThrow(() -> new DemoNotFoundException(demoId));
    }

    @Override
    public Demo findById(DemoId demoId) {
        return demoSpringRepository
                .findById(demoId.value())
                .map(demoJpaMapper::toDomain)
                .orElseThrow(() -> new DemoNotFoundException(demoId.value()));
    }

    @Override
    public void deleteById(DemoId demoId) {
        try {
            demoSpringRepository.deleteById(demoId.value());
        } catch (EmptyResultDataAccessException exception) {
            throw new DemoNotFoundException(demoId.value());
        }
    }
}
