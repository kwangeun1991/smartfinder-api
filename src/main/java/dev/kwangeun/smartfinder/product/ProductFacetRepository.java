package dev.kwangeun.smartfinder.product;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import java.util.EnumMap;
import java.util.Map;
import org.springframework.stereotype.Repository;

/**
 * 유형별 건수 집계. 유형마다 count 쿼리를 따로 보내지 않고 GROUP BY 한 번으로 구한다.
 */
@Repository
public class ProductFacetRepository {

    private final EntityManager entityManager;

    public ProductFacetRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public Map<ProductType, Long> countByType(ProductSearchCondition condition) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Tuple> query = cb.createTupleQuery();
        Root<Product> root = query.from(Product.class);

        query.select(cb.tuple(root.get("type"), cb.count(root)))
                .where(condition.toSpecification().toPredicate(root, query, cb))
                .groupBy(root.get("type"));

        Map<ProductType, Long> counts = new EnumMap<>(ProductType.class);
        for (ProductType type : ProductType.values()) {
            counts.put(type, 0L);
        }
        for (Tuple row : entityManager.createQuery(query).getResultList()) {
            counts.put(row.get(0, ProductType.class), row.get(1, Long.class));
        }
        return counts;
    }
}
