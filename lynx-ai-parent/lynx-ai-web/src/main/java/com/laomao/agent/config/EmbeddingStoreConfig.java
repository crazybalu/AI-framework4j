package com.laomao.agent.config;

import com.laomao.agent.service.ModelConfigService;
import com.laomao.agent.store.ElasticsearchEmbeddingStore;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 向量存储配置类
 *
 * <p>配置Embedding向量存储，使用Elasticsearch作为向量数据库</p>
 *
 * @author laomao
 */
@Slf4j
@Configuration
public class EmbeddingStoreConfig {

    @Autowired
    private ModelConfigService modelConfigService;

    @Autowired
    private ElasticsearchEmbeddingStore elasticsearchEmbeddingStore;

    /**
     * 创建向量存储Bean
     *
     * <p>从数据库获取默认Embedding模型配置，初始化Elasticsearch向量存储</p>
     *
     * @return 向量存储实例
     */
    @Bean
    public EmbeddingStore<TextSegment> embeddingStore() {
        // 从数据库动态获取默认的 Embedding 模型配置
        var config = modelConfigService.getDefaultEmbeddingConfig();

        int dimension = 1536; // 默认维度（OpenAI text-embedding-ada-002）
        if (config != null) {
            try {
                EmbeddingModel embeddingModel = modelConfigService.createEmbeddingModel(config.getId());
                if (embeddingModel != null) {
                    dimension = embeddingModel.dimension();
                    log.info("✅ 使用 Embedding 模型: {}, 维度: {}", config.getModelName(), dimension);
                }
            } catch (Exception e) {
                log.warn("⚠️ 无法获取 Embedding 模型维度，使用默认值: 1536", e);
            }
        } else {
            log.warn("⚠️ 未找到默认 Embedding 模型配置，使用默认维度: 1536");
        }

        // 使用 Elasticsearch 向量存储
        log.info("✅ Elasticsearch 向量存储初始化成功，维度: {}", dimension);
        return elasticsearchEmbeddingStore;
    }

}
