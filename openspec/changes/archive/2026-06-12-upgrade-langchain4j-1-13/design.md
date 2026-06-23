## Context

Lynx AI 后端基于 Spring Boot 3.2.6 + LangChain4j 1.0.0-beta3 构建，深度使用 LangChain4j 的 Chat Model、Streaming、Memory、RAG、Embedding Store 等核心能力。当前版本 1.0.0-beta3 距最新稳定版 1.13.0 跨越 10+ 个大版本，存在 API 命名过时、缺少关键特性、已知 Bug 未修复等问题。

项目中 LangChain4j 的使用层次：

- **模型层**：通过 `ModelConfigService` 动态创建 `ChatLanguageModel` / `StreamingChatLanguageModel` 实例（OpenAI、Ollama、DashScope 三种 Provider）
- **对话层**：`DynamicChatServiceImpl` 使用 `StreamingChatLanguageModel` + `StreamingChatResponseHandler` 实现流式对话
- **记忆层**：`RedisChatMemoryStore` 实现 `ChatMemoryStore` 接口，使用 `ChatMessageSerializer/Deserializer` 序列化到 Redis
- **RAG 层**：`RagRetrievalServiceImpl` 使用 `EmbeddingStoreContentRetriever`、`EmbeddingModel`、`EmbeddingStore` 等
- **存储层**：自定义 `ElasticsearchEmbeddingStore` 实现 `EmbeddingStore<TextSegment>` 接口
- **工作流层**：5 个 NodeExecutor 使用 `ChatLanguageModel` 执行 LLM/分类/提取/问答/Agent 节点
- **多模态层**：`MultimodalServiceImpl` 使用 `QwenChatModel`（社区模块）

## Goals / Non-Goals

**Goals:**
- 将 LangChain4j 从 1.0.0-beta3 升级到 1.13.0，保持所有现有功能正常工作
- 完成所有 API 重命名适配，确保代码编译通过
- 验证自定义 ElasticsearchEmbeddingStore 的接口兼容性

**Non-Goals:**
- 不升级 Spring Boot 版本（除非 1.13.0 starters 强制要求）
- 不引入 1.13.0 的新特性（Agent Skills、MCP、状态持久化等），留作后续迭代
- 不重构现有架构（如将 DashScope 从 OpenAI 兼容模式切换到原生 QwenChatModel）
- 不修改前端代码

## Decisions

### Decision 1: 升级策略 — 一步到位直接升到 1.13.0

**选择**：直接从 1.0.0-beta3 升级到 1.13.0，不经过中间版本

**理由**：
- LangChain4j 的核心 API 重命名（ChatLanguageModel → ChatModel）发生在 1.0.0-beta4，之后接口签名趋于稳定
- 中间版本没有需要停留的里程碑，渐进升级反而增加工作量
- BOM 机制保证依赖版本统一管理，不存在渐进升级的便利性

**替代方案**：先升到 1.0.0 正式版，再升到 1.13.0 — 多做一次全量适配，无额外价值

### Decision 2: Spring Boot 版本 — 保持 3.2.6 不变

**选择**：先在 3.2.6 下尝试升级，如果 starters 不兼容再升级 Spring Boot

**理由**：
- Spring Boot 升级是更大的变更，可能影响其他依赖（MyBatis-Plus、Sa-Token 等）
- LangChain4j starters 通常对 Spring Boot 版本有一定容忍度
- 如果 3.2.6 不兼容，最低升级到 3.3.x（而非 3.5.x），减少连锁影响

**验证方式**：修改 pom.xml 版本号后执行 `mvn compile`，观察 Spring Boot 自动配置是否报错

### Decision 3: 重命名执行方式 — 全局搜索替换 + 逐文件验证

**选择**：使用 IDE 全局搜索替换完成 API 重命名，然后逐文件检查

**理由**：
- `ChatLanguageModel` → `ChatModel` 是纯文本替换，无逻辑变化
- 涉及 15 个文件约 42 处，机械操作但需确保不遗漏
- 替换后需验证 import 语句正确，避免引入同名但不同包的类

### Decision 4: 社区模块 DashScope — 验证包路径，不切换实现

**选择**：仅验证 `dev.langchain4j.community.model.dashscope.QwenChatModel` 包路径是否变化，不将 DashScope 模型创建从 OpenAI 兼容模式切换到原生 QwenChatModel

**理由**：
- 当前 `ModelConfigServiceImpl` 中 DashScope 的 Chat 和 Streaming 模型都使用 OpenAI 兼容模式（通过 `OpenAiChatModel.builder().baseUrl("https://dashscope.aliyuncs.com/compatible-mode/v1")`），工作稳定
- `QwenChatModel` 仅在 `MultimodalServiceImpl` 中使用
- 切换实现是功能变更，不属于版本升级范围

## Risks / Trade-offs

| 风险 | 影响 | 缓解措施 |
|------|------|---------|
| Spring Boot 3.2.6 与 1.13.0 starters 不兼容 | 应用无法启动 | 先验证编译和启动；不兼容时升级 Spring Boot 到最低兼容版本 |
| EmbeddingStore 接口签名变化 | 自定义 ElasticsearchEmbeddingStore 编译失败 | 升级前查阅 1.13.0 源码确认接口；如有变化则适配 |
| StreamingChatResponseHandler 回调方法变化 | 流式对话功能异常 | 逐方法对比 1.0.0-beta3 与 1.13.0 的接口定义 |
| langchain4j-community-bom 1.13.0 中 DashScope 模块包路径变化 | MultimodalServiceImpl 编译失败 | 验证包路径；如有变化则更新 import |
| BOM 1.13.0 未覆盖某些 starter 版本 | 依赖版本冲突 | 检查 BOM 内容；必要时显式指定版本号 |

## Migration Plan

### 升级步骤

1. 创建特性分支 `feat/upgrade-langchain4j-1-13`
2. 修改 POM 版本号，执行 `mvn compile` 验证依赖解析
3. 执行 API 重命名替换
4. 适配接口变更（如有）
5. 执行 `mvn compile` 确保零编译错误
6. 启动应用验证 Spring 上下文加载
7. 功能测试：对话、知识库、工作流、多模态

### 回滚策略

- 所有变更在特性分支上完成，合并前可随时放弃
- POM 版本号回退到 1.0.0-beta3 即可回滚依赖
- 代码变更通过 git revert 回滚

## Open Questions

1. Spring Boot 3.2.6 与 LangChain4j 1.13.0 Spring Boot Starters 的兼容性需实际验证
2. `langchain4j-community-bom` 1.13.0 是否覆盖了 `langchain4j-community-dashscope-spring-boot-starter` 的版本
