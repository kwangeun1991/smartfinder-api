package dev.kwangeun.smartfinder.config;

import dev.kwangeun.smartfinder.category.Category;
import dev.kwangeun.smartfinder.category.CategoryRepository;
import dev.kwangeun.smartfinder.finder.FinderConfig;
import dev.kwangeun.smartfinder.finder.FinderConfigRepository;
import dev.kwangeun.smartfinder.finder.FinderVersion;
import dev.kwangeun.smartfinder.product.Product;
import dev.kwangeun.smartfinder.product.ProductRepository;
import dev.kwangeun.smartfinder.product.ProductType;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * 로컬 실행용 예시 데이터. 실제 상품·분류와 무관한 가상의 데이터다.
 *
 * <p>LAW 사업군은 V2, LABOR 사업군은 설정 행이 없어 V1 으로 동작한다.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@ConditionalOnProperty(name = "app.demo-data.enabled", havingValue = "true")
public class DemoDataInitializer implements ApplicationRunner {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final FinderConfigRepository configRepository;

    public DemoDataInitializer(CategoryRepository categoryRepository, ProductRepository productRepository,
                               FinderConfigRepository configRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.configRepository = configRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (categoryRepository.count() > 0) {
            return;
        }
        Category lawRoot = categoryRepository.save(new Category("LAW", null, "로스쿨 입시", 1));
        Category basic = categoryRepository.save(new Category("LAW", lawRoot.getId(), "기본 강의", 1));
        Category verbal = categoryRepository.save(new Category("LAW", basic.getId(), "언어이해", 1));
        Category logic = categoryRepository.save(new Category("LAW", basic.getId(), "추리논증", 2));
        Category essay = categoryRepository.save(new Category("LAW", lawRoot.getId(), "논술", 2));

        productRepository.save(new Product("LAW", verbal.getId(), "언어이해 기본 이론", ProductType.SINGLE, "김강사", 120_000, 1, false));
        productRepository.save(new Product("LAW", verbal.getId(), "언어이해 기출 분석", ProductType.SINGLE, "김강사", 90_000, 2, false));
        productRepository.save(new Product("LAW", logic.getId(), "추리논증 기본 이론", ProductType.SINGLE, "이강사", 120_000, 1, false));
        productRepository.save(new Product("LAW", logic.getId(), "추리논증 패스 구성 강의", ProductType.SINGLE, "이강사", 0, 2, true));
        productRepository.save(new Product("LAW", essay.getId(), "논술 첨삭반", ProductType.SINGLE, "박강사", 150_000, 1, false));
        productRepository.save(new Product("LAW", basic.getId(), "기본 강의 프리패스", ProductType.PASS, null, 390_000, 1, false));
        productRepository.save(new Product("LAW", lawRoot.getId(), "합격 시 환급반", ProductType.REFUND, null, 590_000, 1, false));
        productRepository.save(new Product("LAW", lawRoot.getId(), "평생 수강반", ProductType.LIFETIME, null, 890_000, 2, false));
        configRepository.save(new FinderConfig("LAW", FinderVersion.V2));

        Category laborRoot = categoryRepository.save(new Category("LABOR", null, "노무사 1차", 1));
        productRepository.save(new Product("LABOR", laborRoot.getId(), "노동법 기본", ProductType.SINGLE, "최강사", 110_000, 1, false));
        productRepository.save(new Product("LABOR", laborRoot.getId(), "1차 프리패스", ProductType.PASS, null, 350_000, 2, false));
    }
}
