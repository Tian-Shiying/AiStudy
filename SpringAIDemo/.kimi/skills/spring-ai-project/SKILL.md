# Spring AI 项目规范

## 项目概述

这是一个基于 **Spring Boot 3.x + Spring AI** 的 Java 项目，集成了 DeepSeek 和智谱AI (ZhiPu AI) 等大模型能力，提供RPG游戏智能助手服务，包括攻略问答和NPC对话生成等功能。

## 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 20 | 开发语言 |
| Spring Boot | 3.5.12 | 基础框架 |
| Spring AI | 1.1.3 | AI 集成框架 |
| Maven | - | 构建工具 |
| DeepSeek | deepseek-chat | AI 模型 |
| 智谱AI | glm-5 | AI 模型 |

## 项目结构

```
src/
├── main/
│   ├── java/com/example/demo/
│   │   ├── SpringAiStartApplication.java    # 启动类
│   │   ├── config/                          # 配置类
│   │   │   └── GameAssistantConfig.java     # 游戏助手配置
│   │   ├── controller/                      # 控制器层
│   │   │   ├── ChatController.java          # DeepSeek 对话
│   │   │   ├── ZhiPuChatController.java     # 智谱AI 对话
│   │   │   └── GameAssistantController.java # 游戏助手API
│   │   ├── service/                         # 服务层接口
│   │   │   └── GameAssistantService.java
│   │   └── service/impl/                    # 服务层实现
│   │       └── GameAssistantServiceImpl.java
│   └── resources/
│       └── application.properties           # 配置文件
└── test/
    └── java/com/example/demo/
        ├── SpringAiStartApplicationTests.java
        └── controller/                      # 单元测试
            └── ChatControllerTest.java
```

## 编码规范

### 1. 包命名
- 基础包名：`com.example.demo`
- 子包按功能划分：`controller`、`service`、`config` 等

### 2. 类命名
- Controller 类：以 `Controller` 结尾，如 `ChatController`
- Service 接口：以 `Service` 结尾，如 `GameAssistantService`
- Service 实现：以 `Impl` 结尾，如 `GameAssistantServiceImpl`
- Config 类：以 `Config` 结尾，如 `GameAssistantConfig`

### 3. 依赖注入
**必须**使用构造函数注入，不使用 `@Autowired` 字段注入：

```java
// ✅ 推荐：构造函数注入
@RestController
public class ChatController {
    private final DeepSeekChatModel chatModel;

    public ChatController(DeepSeekChatModel chatModel) {
        this.chatModel = chatModel;
    }
}
```

### 4. 提示词模板
提示词使用 Java 文本块（Text Blocks）定义在 Config 类中：

```java
public static final String GUIDE_PROMPT_TEMPLATE = """
    你是一位专业的 RPG 游戏攻略助手...
    
    【游戏名称】%s
    【玩家问题】%s
    
    【回答要求】
    1. ...
    2. ...
    """;
```

### 5. 枚举定义
枚举包含描述字段和 `fromValue()` 转换方法：

```java
public enum ScenarioType {
    TASK_QUEST("任务发布"),
    SHOP_TRADE("商店交易");
    
    private final String description;
    
    ScenarioType(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
    
    public static ScenarioType fromValue(String value) {
        try {
            return valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            return DEFAULT_VALUE;
        }
    }
}
```

### 6. API 响应格式
统一响应结构包含 `success`、`data`、`error`、`timestamp`：

```java
@GetMapping("/guide")
public Map<String, Object> askGuide(...) {
    Map<String, Object> result = new HashMap<>();
    try {
        result.put("success", true);
        result.put("data", Map.of(
            "content", response,
            "gameName", gameName,
            "responseType", "guide"
        ));
        result.put("timestamp", Instant.now().toEpochMilli());
    } catch (Exception e) {
        result.put("success", false);
        result.put("error", "攻略查询失败：" + e.getMessage());
        result.put("timestamp", Instant.now().toEpochMilli());
    }
    return result;
}
```

### 7. 流式响应
使用 `Flux<ChatResponse>` 实现流式输出：

```java
@GetMapping("/guide/stream")
public Flux<ChatResponse> askGuideStream(...) {
    Prompt prompt = new Prompt(new UserMessage(promptText));
    return chatModel.stream(prompt);
}
```

### 8. 异常处理
AI 服务调用需要捕获特定异常：

```java
try {
    result.put("generation", chatModel.call(message));
    result.put("success", true);
} catch (NonTransientAiException e) {
    result.put("success", false);
    result.put("error", "AI 服务调用失败：" + e.getMessage());
    if (e.getMessage().contains("Insufficient Balance")) {
        result.put("error", "账户余额不足，请充值后重试");
    }
}
```

## 配置文件规范

### application.properties

```properties
spring.application.name=SpringAIStart
server.port=8090

# DeepSeek 配置
spring.ai.deepseek.api-key=${DEEPSEEK_API_KEY}
spring.ai.deepseek.chat.options.model=deepseek-chat
spring.ai.deepseek.chat.options.temperature=0.8

# 智谱AI 配置
spring.ai.zhipuai.api-key=${ZHIPU_API_KEY}
spring.ai.zhipuai.chat.options.model=glm-5
```

**安全注意**：API Key 应使用环境变量，不要硬编码提交到代码仓库。

## 测试规范

### 单元测试
- 使用 JUnit 5 + Mockito
- 使用 `@ExtendWith(MockitoExtension.class)`
- 使用 `@Mock` 和 `@InjectMocks` 进行依赖注入

```java
@ExtendWith(MockitoExtension.class)
class ChatControllerTest {
    @Mock
    private DeepSeekChatModel chatModel;

    @InjectMocks
    private ChatController chatController;

    @Test
    void testGenerate_WithDefaultMessage() {
        // 测试代码
    }
}
```

### 流式测试
使用 `StepVerifier` 测试 Flux：

```java
@Test
void testGenerateStream() {
    when(chatModel.stream(any(Prompt.class)))
        .thenReturn(Flux.just(mockResponse1, mockResponse2));

    Flux<ChatResponse> result = chatController.generateStream(message);

    StepVerifier.create(result)
        .expectNextCount(2)
        .expectComplete()
        .verify();
}
```

## Maven 依赖管理

Spring AI 使用 BOM 管理版本：

```xml
<properties>
    <java.version>20</java.version>
    <spring-ai.version>1.1.3</spring-ai.version>
</properties>

<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework.ai</groupId>
            <artifactId>spring-ai-bom</artifactId>
            <version>${spring-ai.version}</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

## 常用开发命令

```bash
# 编译项目
mvn clean compile

# 运行测试
mvn test

# 打包
mvn clean package

# 运行应用
mvn spring-boot:run
```

## API 端点规范

| 端点 | 方法 | 说明 |
|------|------|------|
| `/deepseek/ai/generate` | GET | DeepSeek 同步对话 |
| `/deepseek/ai/generateStream` | GET | DeepSeek 流式对话 |
| `/zhipu/ai/generate` | GET | 智谱AI 同步对话 |
| `/zhipu/ai/generateStream` | GET | 智谱AI 流式对话 |
| `/game-assistant/guide` | GET | 攻略问答（同步） |
| `/game-assistant/guide/stream` | GET | 攻略问答（流式） |
| `/game-assistant/dialogue` | POST/GET | NPC对话生成（同步） |
| `/game-assistant/dialogue/stream` | POST/GET | NPC对话生成（流式） |

## 开发注意事项

1. **API Key 安全**：不要将 API Key 硬编码在代码中，使用环境变量或配置中心
2. **提示词管理**：提示词模板统一放在 Config 类中，便于维护
3. **空值处理**：对用户输入进行空值和空白值校验
4. **异常处理**：AI 调用需要捕获 `NonTransientAiException` 等特定异常
5. **响应格式**：保持 API 响应格式的一致性
6. **中文注释**：代码注释使用中文

## 扩展建议

1. 添加更多 AI 模型支持（OpenAI、Claude 等）
2. 实现对话历史持久化
3. 添加用户认证和权限控制
4. 实现限流和熔断机制
5. 添加更多游戏场景和对话风格
