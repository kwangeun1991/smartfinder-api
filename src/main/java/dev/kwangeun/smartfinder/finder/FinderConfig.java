package dev.kwangeun.smartfinder.finder;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/**
 * 사업군별 탐색 엔진 설정. 행이 없는 사업군은 V1 로 동작한다.
 */
@Entity
@Table(name = "finder_config")
public class FinderConfig {

    @Id
    @Column(name = "site_code", length = 20)
    private String siteCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private FinderVersion version;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected FinderConfig() {
    }

    public FinderConfig(String siteCode, FinderVersion version) {
        this.siteCode = siteCode;
        this.version = version;
        this.updatedAt = Instant.now();
    }

    public void changeVersion(FinderVersion version) {
        this.version = version;
        this.updatedAt = Instant.now();
    }

    public String getSiteCode() {
        return siteCode;
    }

    public FinderVersion getVersion() {
        return version;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
