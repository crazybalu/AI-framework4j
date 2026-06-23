## MODIFIED Requirements

### Requirement: EmbeddingStore 接口实现
ElasticsearchEmbeddingStore SHALL 继续正确实现 `dev.langchain4j.store.embedding.EmbeddingStore<TextSegment>` 接口，提供基于 Elasticsearch 8.14.3 的向量存储和检索能力。

#### Scenario: 添加嵌入向量
- **WHEN** 调用 `add(Embedding embedding)` 或 `addAll(List<Embedding> embeddings, List<TextSegment> embedded)`
- **THEN** SHALL 将向量和关联的 TextSegment 存入 Elasticsearch 索引

#### Scenario: 搜索嵌入向量
- **WHEN** 调用 `search(EmbeddingSearchRequest request)`
- **THEN** SHALL 返回 `EmbeddingSearchResult<TextSegment>`
- **AND** 支持余弦相似度搜索、Filter 过滤、minScore 和 maxResults 限制

### Requirement: EmbeddingStore 接口签名兼容
ElasticsearchEmbeddingStore 实现的 `EmbeddingStore<TextSegment>` 接口 SHALL 在 LangChain4j 1.13.0 中保持方法签名兼容，无破坏性变更。

#### Scenario: 接口方法签名不变
- **WHEN** LangChain4j 升级到 1.13.0
- **THEN** `EmbeddingStore<TextSegment>` 的 `add`、`addAll`、`search` 等方法签名 SHALL 与 1.0.0-beta3 兼容
- **AND** ElasticsearchEmbeddingStore 编译通过

#### Scenario: EmbeddingSearchRequest 兼容
- **WHEN** LangChain4j 升级到 1.13.0
- **THEN** `EmbeddingSearchRequest` 的构建方式和字段 SHALL 保持兼容
- **AND** `EmbeddingSearchResult` 的结构和访问方式 SHALL 保持兼容
