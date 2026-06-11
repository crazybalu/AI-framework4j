## 1. 准备与验证

- [ ] 1.1 创建特性分支 `feat/upgrade-langchain4j-1-13`
- [ ] 1.2 验证 `ChatMemoryStore` 接口在 1.13.0 中的方法签名是否与 1.0.0-beta3 兼容
- [ ] 1.3 验证 `EmbeddingStore<TextSegment>` 接口在 1.13.0 中的方法签名是否与 1.0.0-beta3 兼容
- [ ] 1.4 验证 `StreamingChatResponseHandler` 接口在 1.13.0 中的回调方法签名是否变化
- [ ] 1.5 验证 `dev.langchain4j.community.model.dashscope.QwenChatModel` 包路径在 1.13.0 中是否存在
- [ ] 1.6 验证 `langchain4j-bom` 1.13.0 是否覆盖所有 starter 版本（特别是 `langchain4j-community-dashscope-spring-boot-starter`）
- [ ] 1.7 验证 Spring Boot 3.2.6 与 LangChain4j 1.13.0 Spring Boot Starters 的兼容性（修改 pom.xml 版本号后执行 `mvn compile`）

## 2. Maven 依赖升级

- [ ] 2.1 修改 `lynx-ai-parent/pom.xml` 中 `<langchain4j.version>` 从 `1.0.0-beta3` 改为 `1.13.0`
- [ ] 2.2 如果 BOM 未覆盖某些 starter 版本，在 `lynx-ai-web/pom.xml` 中显式指定版本号
- [ ] 2.3 如果 Spring Boot 3.2.6 不兼容，升级 `<spring-boot.version>` 到最低兼容版本
- [ ] 2.4 执行 `mvn dependency:resolve`，确认依赖树无冲突
- [ ] 2.5 执行 `mvn compile`，记录所有编译错误（预期为 API 重命名导致的错误）

## 3. ChatLanguageModel → ChatModel 重命名

- [ ] 3.1 替换 `ModelConfigService.java` 中的 `ChatLanguageModel` → `ChatModel`（import + 3 个方法签名）
- [ ] 3.2 替换 `ModelConfigServiceImpl.java` 中的 `ChatLanguageModel` → `ChatModel`（import + 8 个方法签名/返回值）
- [ ] 3.3 替换 `LLMServiceImpl.java` 中的 `ChatLanguageModel` → `ChatModel`（import + 变量声明/使用）
- [ ] 3.4 替换 `SelfRagServiceImpl.java` 中的 `ChatLanguageModel` → `ChatModel`（import + 3 处方法内使用）
- [ ] 3.5 替换 `QueryRewritingServiceImpl.java` 中的 `ChatLanguageModel` → `ChatModel`（import + 4 处方法内使用）
- [ ] 3.6 替换 `IntentRecognitionServiceImpl.java` 中的 `ChatLanguageModel` → `ChatModel`（import + 2 处方法内使用）
- [ ] 3.7 替换 `ConversationSummaryServiceImpl.java` 中的 `ChatLanguageModel` → `ChatModel`（import + 3 处方法内使用）
- [ ] 3.8 替换 `MultimodalServiceImpl.java` 中的 `ChatLanguageModel` → `ChatModel`（import + 3 处方法内使用）
- [ ] 3.9 替换 `LLMNodeExecutor.java` 中的 `ChatLanguageModel` → `ChatModel`（import + 使用）
- [ ] 3.10 替换 `AgentNodeExecutor.java` 中的 `ChatLanguageModel` → `ChatModel`（import + 使用）
- [ ] 3.11 替换 `ClassifierNodeExecutor.java` 中的 `ChatLanguageModel` → `ChatModel`（import + 使用）
- [ ] 3.12 替换 `QuestionNodeExecutor.java` 中的 `ChatLanguageModel` → `ChatModel`（import + 3 处使用）
- [ ] 3.13 替换 `ExtractorNodeExecutor.java` 中的 `ChatLanguageModel` → `ChatModel`（import + 使用）

## 4. StreamingChatLanguageModel → StreamingChatModel 重命名

- [ ] 4.1 替换 `ModelConfigService.java` 中的 `StreamingChatLanguageModel` → `StreamingChatModel`（import + 2 个方法签名）
- [ ] 4.2 替换 `ModelConfigServiceImpl.java` 中的 `StreamingChatLanguageModel` → `StreamingChatModel`（import + 4 个方法签名）
- [ ] 4.3 替换 `LLMServiceImpl.java` 中的 `StreamingChatLanguageModel` → `StreamingChatModel`（import + 变量声明）
- [ ] 4.4 替换 `DynamicChatServiceImpl.java` 中的 `StreamingChatLanguageModel` → `StreamingChatModel`（import + 使用）
- [ ] 4.5 替换 `PromptGeneratorController.java` 中的 `StreamingChatLanguageModel` → `StreamingChatModel`（import + 使用）

## 5. 注释与社区模块适配

- [ ] 5.1 更新 `RerankModel.java` Javadoc 中 "ChatLanguageModel" 引用
- [ ] 5.2 更新 `LLMServiceImpl.java` Javadoc 中 "ChatLanguageModel" 引用
- [ ] 5.3 验证并适配 `MultimodalServiceImpl.java` 中 `QwenChatModel` 的 import 路径（如包路径变化）

## 6. 接口兼容性适配（根据验证结果）

- [ ] 6.1 如果 `ChatMemoryStore` 接口签名变化，适配 `RedisChatMemoryStore.java`
- [ ] 6.2 如果 `ChatMessageSerializer/Deserializer` 包路径变化，更新 `RedisChatMemoryStore.java` 的 import
- [ ] 6.3 如果 `EmbeddingStore` 接口签名变化，适配 `ElasticsearchEmbeddingStore.java`
- [ ] 6.4 如果 `StreamingChatResponseHandler` 回调方法变化，适配 `LLMServiceImpl.java`、`DynamicChatServiceImpl.java`、`PromptGeneratorController.java`
- [ ] 6.5 如果 `EmbeddingStoreContentRetriever` Builder 变化，适配 `RagRetrievalServiceImpl.java`

## 7. 编译验证与功能测试

- [ ] 7.1 执行 `mvn compile`，确保零编译错误
- [ ] 7.2 启动应用，验证 Spring 上下文加载成功
- [ ] 7.3 测试对话功能：非流式对话（ChatModel）正常响应
- [ ] 7.4 测试对话功能：流式对话（StreamingChatModel + SSE）正常响应
- [ ] 7.5 测试 Redis 记忆：历史对话可正常读取和写入
- [ ] 7.6 测试知识库：RAG 检索功能正常
- [ ] 7.7 测试工作流：LLM 节点、分类节点、提取节点、问答节点正常执行
- [ ] 7.8 测试多模态：图片理解功能正常
- [ ] 7.9 测试模型配置：OpenAI / Ollama / DashScope 三种 Provider 的模型创建正常
