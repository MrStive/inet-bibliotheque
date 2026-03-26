package inet.bibliotheque.adapter.outbound.persistence.jpa.repository;

import inet.bibliotheque.adapter.outbound.persistence.jpa.repository.mapper.DemoJpaMapper;
import inet.bibliotheque.domain.demo.Demo;
import inet.bibliotheque.domain.demo.DemoId;
import inet.bibliotheque.domain.demo.DemoRepository;
import inet.bibliotheque.domain.demo.view.DemoView.DemoView_1;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public final class JpaDemoRepository implements DemoRepository {

    private final DemoSpringRepository demoSpringRepository;
    private final DemoJpaMapper demoJpaMapper;

    public JpaDemoRepository(DemoSpringRepository demoSpringRepository, DemoJpaMapper demoJpaMapper) {
        this.demoSpringRepository = demoSpringRepository;
        this.demoJpaMapper = demoJpaMapper;
    }

    @Override
    public void save(Demo value) {
        demoSpringRepository.save(demoJpaMapper.fromDomain(value));
    }

    @Override
    public List<DemoView_1> loadAllView_1() {
        return demoSpringRepository.findAllAsView_1();
    }

    @Override
    public Optional<DemoView_1> loadDemoByIdView_1(UUID demoId) {
        return demoSpringRepository.findByIdAsView_1(demoId);
    }

    @Override
    public Optional<Demo> findById(DemoId demoId) {
        return demoSpringRepository.findById(demoId.value()).map(demoJpaMapper::toDomain);
    }

    @Override
    public void deleteById(DemoId demoId) {
        demoSpringRepository.deleteById(demoId.value());
    }
}
