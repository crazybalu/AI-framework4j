## MODIFIED Requirements

### Requirement: ChatMemoryStore 接口实现
RedisChatMemoryStore SHALL 继续正确实现 `dev.langchain4j.store.memory.chat.ChatMemoryStore` 接口，提供基于 Redis 的对话记忆持久化存储。

#### Scenario: 获取消息列表
- **WHEN** 调用 `getMessages(Object memoryId)`
- **THEN** SHALL 从 Redis 读取对应 key 的 JSON 字符串
- **AND** 使用 `ChatMessageDeserializer.messagesFromJson()` 反序列化为 `List<ChatMessage>`
- **AND** 如果 key 不存在，返回空列表

#### Scenario: 更新消息列表
- **WHEN** 调用 `updateMessages(Object memoryId, List<ChatMessage> messages)`
- **THEN** SHALL 使用 `ChatMessageSerializer.messagesToJson()` 序列化消息列表
- **AND** 将 JSON 字符串存入 Redis，设置 30 天过期时间

#### Scenario: 删除消息列表
- **WHEN** 调用 `deleteMessages(Object memoryId)`
- **THEN** SHALL 从 Redis 删除对应 key

### Requirement: 序列化工具类兼容
RedisChatMemoryStore 使用的 `ChatMessageSerializer` 和 `ChatMessageDeserializer` SHALL 在 LangChain4j 1.13.0 中保持功能正常，包路径和方法签名无破坏性变更。

#### Scenario: 序列化工具类可正常导入
- **WHEN** LangChain4j 升级到 1.13.0
- **THEN** `dev.langchain4j.data.message.ChatMessageSerializer` 和 `dev.langchain4j.data.message.ChatMessageDeserializer` SHALL 可正常导入
- **AND** `messagesToJson()` 和 `messagesFromJson()` 方法 SHALL 可正常调用
