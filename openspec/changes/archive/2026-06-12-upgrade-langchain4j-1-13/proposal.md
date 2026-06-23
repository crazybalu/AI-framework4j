## Why

当前系统后端使用的 LangChain4j 版本为 1.0.0-beta3，而最新稳定版已到 1.13.0，跨越 10+ 个大版本里程碑。旧版本存在以下问题：

1. **API 命名过时**：`ChatLanguageModel` 和 `StreamingChatLanguageModel` 在 1.0.0-beta4 中已重命名为 `ChatModel` 和 `StreamingChatModel`，旧命名将在未来版本中移除
2. **缺少关键特性**：1.13.0 引入了 Agent Skills、MCP 资源订阅、执行状态持久化等企业级能力，对项目的工作流引擎和智能体系统有直接价值
3. **Bug 修复与安全补丁**：10+ 个版本迭代中修复了大量问题，包括 Ollama 工具调用 ID 缺失、MCP 重连等
4. **社区模块演进**：DashScope 等社区模块的 API 和包路径可能已变化，停留在旧版可能导致兼容性问题

## What Changes

将 LangChain4j 从 1.0.0-beta3 升级到 1.13.0，主要变更包括：

1. **Maven 依赖版本升级**：`langchain4j.version` 从 `1.0.0-beta3` 改为 `1.13.0`，BOM 和所有 starter 随之升级
2. **核心 API 重命名**：全量替换 `ChatLanguageModel` → `ChatModel`、`StreamingChatLanguageModel` → `StreamingChatModel`，涉及 15 个 Java 文件约 42 处
3. **接口兼容性适配**：验证并适配 `ChatMemoryStore`、`EmbeddingStore`、`StreamingChatResponseHandler`、`ChatMessageSerializer/Deserializer` 等接口的签名变化
4. **社区模块适配**：验证 `dev.langchain4j.community.model.dashscope.QwenChatModel` 包路径是否变化

## Capabilities

### New Capabilities
- `langchain4j-api-rename`: 核心模型接口重命名适配（ChatLanguageModel → ChatModel, StreamingChatLanguageModel → StreamingChatModel），覆盖所有引用文件

### Modified Capabilities
- `model-config-service`: ModelConfigService 接口及实现的方法签名需从 ChatLanguageModel/StreamingChatLanguageModel 更新为 ChatModel/StreamingChatModel
- `redis-chat-memory-store`: RedisChatMemoryStore 使用的 ChatMessageSerializer/Deserializer 接口可能变化，需适配
- `elasticsearch-embedding-store`: 自定义 ElasticsearchEmbeddingStore 实现的 EmbeddingStore 接口可能变化，需适配

## Impact

**代码影响**：
- 15 个 Java 文件需要 API 重命名替换
- 4 个 Java 文件需要接口适配验证
- 2 个 Maven POM 文件需要版本号修改
- 2 个 Java 文件的 Javadoc 注释需更新

**依赖影响**：
- `langchain4j-bom` 1.0.0-beta3 → 1.13.0
- `langchain4j-community-bom` 1.0.0-beta3 → 1.13.0
- 9 个 LangChain4j starter 依赖版本随 BOM 升级
- Spring Boot 3.2.6 兼容性需验证（1.13.0 官方适配 3.5.x）

**安全影响**：
- 本次升级为框架版本升级，不涉及认证授权逻辑变更，安全风险低
- 新版本修复了若干已知 Bug，整体安全性提升
