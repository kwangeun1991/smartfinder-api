package dev.kwangeun.smartfinder.category;

import dev.kwangeun.smartfinder.common.NotFoundException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoryAdminService {

    private final CategoryRepository categoryRepository;
    private final ApplicationEventPublisher eventPublisher;

    public CategoryAdminService(CategoryRepository categoryRepository, ApplicationEventPublisher eventPublisher) {
        this.categoryRepository = categoryRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public Category create(String siteCode, Long parentId, String name, int sortOrder) {
        if (parentId != null) {
            Category parent = categoryRepository.findById(parentId)
                    .orElseThrow(() -> new NotFoundException("상위 카테고리가 없습니다: " + parentId));
            // 다른 사업군 카테고리 밑에 붙이면 트리가 사업군 경계를 넘어 섞인다.
            if (!parent.getSiteCode().equals(siteCode)) {
                throw new IllegalArgumentException("다른 사업군의 카테고리 아래에는 만들 수 없습니다.");
            }
        }
        Category saved = categoryRepository.save(new Category(siteCode, parentId, name, sortOrder));
        eventPublisher.publishEvent(new CategoryChangedEvent(siteCode));
        return saved;
    }
}
