## MODIFIED Requirements

### Requirement: 创建 ChatModel 实例
ModelConfigService SHALL 根据模型配置 ID 创建 `dev.langchain4j.model.chat.ChatModel`（原 `ChatLanguageModel`）实例，支持 OpenAI、Ollama、DashScope 三种 Provider。

#### Scenario: 通过配置 ID 创建 ChatModel
- **WHEN** 调用 `createChatModel(Long configId)`
- **THEN** SHALL 返回 `ChatModel` 实例（非 `ChatLanguageModel`）
- **AND** 根据 config.provider 选择对应的模型构建器

#### Scenario: OpenAI Provider 创建 ChatModel
- **WHEN** 配置的 provider 为 "openai"
- **THEN** SHALL 使用 `OpenAiChatModel.builder()` 构建 `ChatModel` 实例

#### Scenario: Ollama Provider 创建 ChatModel
- **WHEN** 配置的 provider 为 "ollama"
- **THEN** SHALL 使用 `OllamaChatModel.builder()` 构建 `ChatModel` 实例

#### Scenario: DashScope Provider 创建 ChatModel
- **WHEN** 配置的 provider 为 "dashscope"
- **THEN** SHALL 使用 OpenAI 兼容模式（`OpenAiChatModel.builder().baseUrl("https://dashscope.aliyuncs.com/compatible-mode/v1")`）构建 `ChatModel` 实例

### Requirement: 创建 StreamingChatModel 实例
ModelConfigService SHALL 根据模型配置 ID 创建 `dev.langchain4j.model.chat.StreamingChatModel`（原 `StreamingChatLanguageModel`）实例，支持覆盖 temperature 和 maxTokens 参数。

#### Scenario: 通过配置 ID 创建 StreamingChatModel
- **WHEN** 调用 `createStreamingChatModel(Long configId)`
- **THEN** SHALL 返回 `StreamingChatModel` 实例（非 `StreamingChatLanguageModel`）

#### Scenario: 带参数覆盖创建 StreamingChatModel
- **WHEN** 调用 `createStreamingChatModel(Long configId, Double temperature, Integer maxTokens)`
- **THEN** SHALL 返回 `StreamingChatModel` 实例
- **AND** 使用传入的 temperature 和 maxTokens 覆盖配置中的默认值
