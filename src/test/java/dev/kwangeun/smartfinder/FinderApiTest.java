package dev.kwangeun.smartfinder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import dev.kwangeun.smartfinder.category.Category;
import dev.kwangeun.smartfinder.category.CategoryCacheWarmer;
import dev.kwangeun.smartfinder.category.CategoryRepository;
import dev.kwangeun.smartfinder.finder.FinderConfig;
import dev.kwangeun.smartfinder.finder.FinderConfigRepository;
import dev.kwangeun.smartfinder.finder.FinderVersion;
import dev.kwangeun.smartfinder.product.Product;
import dev.kwangeun.smartfinder.product.ProductRepository;
import dev.kwangeun.smartfinder.product.ProductType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.cache.CacheManager;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "app.demo-data.enabled=false")
@AutoConfigureMockMvc
class FinderApiTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    CategoryRepository categoryRepository;
    @Autowired
    ProductRepository productRepository;
    @Autowired
    FinderConfigRepository configRepository;
    @Autowired
    CategoryCacheWarmer cacheWarmer;
    @Autowired
    CacheManager cacheManager;

    Long rootId;
    Long childId;
    Long grandChildId;

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();
        categoryRepository.deleteAll();
        configRepository.deleteAll();
        cacheManager.getCacheNames().forEach(name -> cacheManager.getCache(name).clear());

        rootId = categoryRepository.save(new Category("LAW", null, "입시", 1)).getId();
        childId = categoryRepository.save(new Category("LAW", rootId, "기본", 1)).getId();
        grandChildId = categoryRepository.save(new Category("LAW", childId, "언어이해", 1)).getId();

        productRepository.save(new Product("LAW", grandChildId, "언어이해 이론", ProductType.SINGLE, "김강사", 100, 1, false));
        productRepository.save(new Product("LAW", grandChildId, "패스 구성 강의", ProductType.SINGLE, "김강사", 0, 2, true));
        productRepository.save(new Product("LAW", childId, "기본 프리패스", ProductType.PASS, null, 300, 1, false));
        productRepository.save(new Product("LAW", rootId, "100% 환급반", ProductType.REFUND, null, 500, 1, false));
        Product inactive = new Product("LAW", rootId, "판매 종료 평생반", ProductType.LIFETIME, null, 900, 2, false);
        inactive.deactivate();
        productRepository.save(inactive);

        cacheWarmer.warmUpAll();
    }

    @Test
    @DisplayName("설정 행이 없는 사업군은 V1 으로 동작해 선택한 카테고리의 직속 상품만 보여 준다")
    void siteWithoutConfigUsesV1() throws Exception {
        mockMvc.perform(get("/api/sites/LAW/finder/products").param("categoryId", rootId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value("V1"))
                .andExpect(jsonPath("$.totalCount").value(1))
                .andExpect(jsonPath("$.items[0].name").value("100% 환급반"));
    }

    @Test
    @DisplayName("V2 는 하위 카테고리 상품까지 포함하고, 패키지 구성 전용·판매 종료 상품은 뺀다")
    void v2IncludesDescendantsAndExcludesPackageOnly() throws Exception {
        configRepository.save(new FinderConfig("LAW", FinderVersion.V2));

        mockMvc.perform(get("/api/sites/LAW/finder/products").param("categoryId", rootId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value("V2"))
                .andExpect(jsonPath("$.totalCount").value(3))
                .andExpect(jsonPath("$.typeCounts.SINGLE").value(1))
                .andExpect(jsonPath("$.typeCounts.PASS").value(1))
                .andExpect(jsonPath("$.typeCounts.REFUND").value(1))
                .andExpect(jsonPath("$.typeCounts.LIFETIME").value(0));
    }

    @Test
    @DisplayName("단과 필터를 걸어도 유형별 건수는 유형 조건을 뺀 기준으로 계산한다")
    void typeCountsIgnoreTypeFilter() throws Exception {
        configRepository.save(new FinderConfig("LAW", FinderVersion.V2));

        mockMvc.perform(get("/api/sites/LAW/finder/products")
                        .param("categoryId", rootId.toString())
                        .param("types", "SINGLE"))
                .andExpect(jsonPath("$.totalCount").value(1))
                .andExpect(jsonPath("$.items[0].name").value("언어이해 이론"))
                .andExpect(jsonPath("$.typeCounts.PASS").value(1));
    }

    @Test
    @DisplayName("검색어의 % 는 와일드카드가 아니라 글자로 검색한다")
    void keywordEscapesLikeWildcard() throws Exception {
        configRepository.save(new FinderConfig("LAW", FinderVersion.V2));

        mockMvc.perform(get("/api/sites/LAW/finder/products").param("keyword", "100%"))
                .andExpect(jsonPath("$.totalCount").value(1))
                .andExpect(jsonPath("$.items[0].name").value("100% 환급반"));

        mockMvc.perform(get("/api/sites/LAW/finder/products").param("keyword", "%"))
                .andExpect(jsonPath("$.totalCount").value(1));
    }

    @Test
    @DisplayName("관리 API 로 V2 를 열었다가 V1 로 되돌리면 다음 요청부터 바로 반영된다 (캐시 제거)")
    void switchVersionWithoutDeploy() throws Exception {
        mockMvc.perform(get("/api/sites/LAW/finder/products").param("categoryId", rootId.toString()))
                .andExpect(jsonPath("$.version").value("V1"));

        mockMvc.perform(put("/admin/sites/LAW/finder-config")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"version\":\"V2\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/sites/LAW/finder/products").param("categoryId", rootId.toString()))
                .andExpect(jsonPath("$.version").value("V2"));

        mockMvc.perform(put("/admin/sites/LAW/finder-config")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"version\":\"V1\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/sites/LAW/finder/products").param("categoryId", rootId.toString()))
                .andExpect(jsonPath("$.version").value("V1"));
    }

    @Test
    @DisplayName("카테고리를 추가하면 커밋 후 캐시가 새 트리로 덮어써진다")
    void categoryChangeRefreshesCacheAfterCommit() throws Exception {
        mockMvc.perform(get("/api/sites/LAW/categories"))
                .andExpect(jsonPath("$[0].children.length()").value(1));

        mockMvc.perform(post("/admin/sites/LAW/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"parentId\":" + rootId + ",\"name\":\"논술\",\"sortOrder\":2}"))
                .andExpect(status().isCreated());

        Object cached = cacheManager.getCache("categoryTree").get("LAW").get();
        assertThat(cached).isNotNull();
        mockMvc.perform(get("/api/sites/LAW/categories"))
                .andExpect(jsonPath("$[0].children.length()").value(2))
                .andExpect(jsonPath("$[0].children[1].name").value("논술"));
    }

    @Test
    @DisplayName("다른 사업군 카테고리 아래에는 만들 수 없고, 잘못된 요청은 400 으로 막는다")
    void rejectsInvalidRequests() throws Exception {
        mockMvc.perform(post("/admin/sites/LABOR/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"parentId\":" + rootId + ",\"name\":\"섞임\",\"sortOrder\":1}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/sites/LAW/finder/products").param("size", "1000"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/sites/law/finder/products"))
                .andExpect(status().isBadRequest());
    }
}
