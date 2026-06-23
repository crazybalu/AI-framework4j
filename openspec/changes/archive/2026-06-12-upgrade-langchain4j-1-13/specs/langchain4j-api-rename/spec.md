## ADDED Requirements

### Requirement: ChatLanguageModel 重命名为 ChatModel
系统中所有对 `dev.langchain4j.model.chat.ChatLanguageModel` 的引用 SHALL 替换为 `dev.langchain4j.model.chat.ChatModel`，包括 import 语句、变量声明、方法参数、方法返回值和 Javadoc 注释。

#### Scenario: import 语句替换
- **WHEN** 文件中存在 `import dev.langchain4j.model.chat.ChatLanguageModel;`
- **THEN** SHALL 替换为 `import dev.langchain4j.model.chat.ChatModel;`

#### Scenario: 类型声明替换
- **WHEN** 代码中使用 `ChatLanguageModel` 作为变量类型、方法参数类型或返回类型
- **THEN** SHALL 替换为 `ChatModel`

#### Scenario: Javadoc 注释替换
- **WHEN** Javadoc 注释中引用了 `ChatLanguageModel`
- **THEN** SHALL 替换为 `ChatModel`

### Requirement: StreamingChatLanguageModel 重命名为 StreamingChatModel
系统中所有对 `dev.langchain4j.model.chat.StreamingChatLanguageModel` 的引用 SHALL 替换为 `dev.langchain4j.model.chat.StreamingChatModel`，包括 import 语句、变量声明、方法参数、方法返回值和 Javadoc 注释。

#### Scenario: import 语句替换
- **WHEN** 文件中存在 `import dev.langchain4j.model.chat.StreamingChatLanguageModel;`
- **THEN** SHALL 替换为 `import dev.langchain4j.model.chat.StreamingChatModel;`

#### Scenario: 类型声明替换
- **WHEN** 代码中使用 `StreamingChatLanguageModel` 作为变量类型、方法参数类型或返回类型
- **THEN** SHALL 替换为 `StreamingChatModel`

### Requirement: 重命名后编译通过
所有 API 重命名完成后，项目 SHALL 能够通过 `mvn compile` 编译，零错误。

#### Scenario: 编译验证
- **WHEN** 执行 `mvn compile`
- **THEN** 编译 SHALL 成功，无错误
