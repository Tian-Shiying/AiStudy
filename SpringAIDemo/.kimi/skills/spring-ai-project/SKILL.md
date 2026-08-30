# Spring AI 项目规范

## 项目概述

这是一个基于 **Spring Boot 3.5.12 + Spring AI 1.1.3** 的学习项目，集成 **DeepSeek** 大模型，提供多个游戏 AI 助手服务。所有数据以 JSON 文件存储，无数据库依赖。

## 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 20 | 开发语言 |
| Spring Boot | 3.5.12 | 基础框架 |
| Spring AI | 1.1.3 | AI 集成（BOM 管理） |
| Maven | - | 构建工具 |
| DeepSeek | deepseek-v4-flash | AI 对话模型 |
| Lombok | - | 简化 POJO / 日志 |
| Spring AOP | - | 日志切面 |
| Jsoup | 1.17.2 | HTML 解析（Wiki 爬虫） |
| Caffeine | 3.1.8 | 本地缓存 |
| JUnit 5 + Mockito | - | 单元测试 |

## 项目结构

```
AiStudy/
├── .data/yanyun/                              # 运行时持久化数据
└── SpringAIDemo/
    ├── pom.xml                                # Maven 构建文件
    └── src/
        ├── main/java/com/example/demo/
        │   ├── SpringAiStartApplication.java  # 启动入口
        │   ├── config/                        # 配置 + AOP 切面
        │   │   ├── GameAssistantConfig.java   # RPG 助手提示词模板 + 枚举
        │   │   ├── YanyunAssistantConfig.java # 燕云配置 + 枚举
        │   │   └── LoggingAspect.java         # AOP 日志切面
        │   ├── controller/                    # 控制器层（10 个 Controller）
        │   │   ├── ChatController.java        # DeepSeek 基础对话
        │   │   ├── GameAssistantController.java # 通用 RPG 助手
        │   │   ├── AzurLaneAssistantController.java # 碧蓝航线 AI 问答 + WIKI
        │   │   ├── AzurLaneFeatureController.java # 碧蓝航线对比/编成/装备推荐
        │   │   ├── WikiDataController.java    # 碧蓝舰船/装备数据查询
        │   │   ├── YanyunAssistantController.java # 燕云 AI 问答
        │   │   ├── YanyunDataController.java  # 燕云数据查询（武学/心法/装备等）
        │   │   ├── YanyunBuildController.java # 燕云 Build 推荐
        │   │   ├── YanyunCompareController.java # 燕云装备对比
        │   │   └── YanyunAdminController.java # 燕云管理后台
        │   ├── model/
        │   │   ├── wiki/                      # 碧蓝航线数据模型 + 枚举
        │   │   │   ├── ShipInfo.java
        │   │   │   ├── EquipmentInfo.java
        │   │   │   ├── ShipQuery.java
        │   │   │   ├── ShipComparison.java        # 舰船对比结果
        │   │   │   ├── FleetRecommendation.java   # 舰队编成推荐
        │   │   │   ├── EquipmentRecommendation.java # 装备推荐
        │   │   │   ├── ShipType.java
        │   │   │   ├── EquipmentType.java
        │   │   │   ├── ShipFaction.java
        │   │   │   └── ShipRarity.java
        │   │   └── yanyun/                    # 燕云十六声数据模型
        │   │       ├── MartialArt.java
        │   │       ├── HeartMethod.java
        │   │       ├── YanyunEquipment.java
        │   │       ├── Skill.java
        │   │       ├── Dungeon.java
        │   │       ├── Quest.java
        │   │       ├── YanyunDocument.java
        │   │       ├── EquipmentComparison.java
        │   │       └── BuildRecommendation.java
        │   └── service/
        │       ├── game/
        │       │   └── GameAssistantService.java
        │       ├── azurlane/
        │       │   ├── AzurLaneAssistantService.java     # AI 问答
        │       │   ├── AzurLaneCompareService.java       # 舰船对比器
        │       │   ├── FleetBuildService.java            # 舰队编成推荐
        │       │   └── EquipmentRecommendService.java    # 装备推荐
        │       ├── wiki/
        │       │   ├── WikiCrawlerService.java           # BWIKI 爬虫（重试+降级）
        │       │   ├── ShipDatabaseService.java          # 舰船内存数据库
        │       │   └── EquipmentDatabaseService.java     # 装备内存数据库
        │       └── yanyun/
        │           ├── YanyunAssistantService.java
        │           ├── YanyunRagService.java
        │           ├── YanyunKnowledgeBaseService.java
        │           ├── YanyunDatabaseService.java
        │           ├── YanyunBuildService.java
        │           ├── YanyunCompareService.java
        │           └── YanyunAdminService.java
        ├── main/resources/
        │   ├── application.properties         # 应用配置
        │   ├── ships.json                     # 碧蓝航线舰船静态数据
        │   ├── equipments.json                # 碧蓝航线装备静态数据
        │   ├── static/*.html                  # 前端页面（5 个）
        │   │   ├── index.html                 # 首页导航
        │   │   ├── game-assistant.html        # 通用 RPG 助手
        │   │   ├── azur-lane-assistant.html   # 碧蓝航线助手
        │   │   ├── yanyun-assistant.html      # 燕云十六声助手
        │   │   └── yanyun-admin.html          # 燕云管理后台
        │   └── yanyun/*.json                  # 燕云静态数据（武学/心法/装备等）
        └── test/java/com/example/demo/        # 单元测试
            └── controller/
                └── ChatControllerTest.java
```

## 四大功能模块

| 模块 | 前缀 | 说明 |
|------|------|------|
| RPG 游戏助手 | `/game-assistant` | 通用游戏攻略、NPC 对话、Build 推荐 |
| 碧蓝航线助手 | `/azur-lane` | AI 问答 + Wiki 爬虫 + 舰船/装备数据查询 |
| 燕云十六声助手 | `/yanyun` | RAG 增强问答 + 数据查询 + Build 推荐 + 装备对比 + 管理后台 |
| 鸣潮助手 | `/wuthering` | 角色/声骸/武器数据 + 3 人配队 + 声骸武器推荐 + AI 问答 |
| 用户数据 | `/user` | 跨助手收藏夹 + 问答历史（匿名 deviceId） |

## 编码规范

### 1. 包命名
- 基础包名：`com.example.demo`
- 子包按 **业务模块 + 技术分层** 划分：
  - `controller/` — 控制器层（按模块组织 Controller）
  - `service/game/`、`service/azurlane/`、`service/wiki/`、`service/yanyun/` — 服务层按业务模块分包
  - `model/wiki/`、`model/yanyun/` — 数据模型按业务模块分包
  - `config/` — 配置类 + AOP 切面

### 2. 类命名
- Controller 类：以 `Controller` 结尾，如 `YanyunAssistantController`
- Service 类：以 `Service` 结尾，如 `YanyunRagService`
- Config 类：以 `Config` 结尾，如 `GameAssistantConfig`
- 数据模型：根据业务实体命名，如 `MartialArt`、`HeartMethod`

### 3. 依赖注入
**必须**使用构造函数注入，配合 Lombok `@RequiredArgsConstructor`，**不使用** `@Autowired` 字段注入：

```java
// 推荐：构造函数注入（配合 Lombok）
@Service
@RequiredArgsConstructor
public class YanyunAssistantService {
    private final DeepSeekChatModel chatModel;
    private final YanyunRagService ragService;
}
```

### 4. 提示词模板
提示词使用 Java 文本块（`"""..."""`），定义在 `*Config.java` 类中，包含占位符用 `%s` 格式化：

```java
public static final String AZUR_LANE_GUIDE_TEMPLATE = """
    你是一位专业的碧蓝航线攻略助手...

    【BWIKI 最新信息】
    %s

    【玩家问题】%s

    请根据以上信息给出详细攻略：
    """;
```

### 5. 枚举定义
枚举包含 `description` 字段和 `fromValue(String)` 转换方法，转换失败返回默认值：

```java
public enum ShipType {
    DESTROYER("驱逐舰"),
    LIGHT_CRUISER("轻巡洋舰");

    private final String description;

    ShipType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public static ShipType fromValue(String value) {
        try {
            return valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            return DESTROYER; // 默认值
        }
    }
}
```

### 6. API 响应格式
统一返回 `Map<String, Object>`，包含 `success`、`data`/`error`、`timestamp` 三个字段：

```java
private Map<String, Object> success(Object data) {
    Map<String, Object> result = new HashMap<>();
    result.put("success", true);
    result.put("data", data);
    result.put("timestamp", Instant.now().toEpochMilli());
    return result;
}

private Map<String, Object> error(String message) {
    Map<String, Object> result = new HashMap<>();
    result.put("success", false);
    result.put("error", message);
    result.put("timestamp", Instant.now().toEpochMilli());
    return result;
}
```

### 7. 流式响应
使用 `Flux<ChatResponse>` 实现 Server-Sent Events 流式输出：

```java
@GetMapping("/guide/stream")
public Flux<ChatResponse> askGuideStream(
        @RequestParam(value = "question", defaultValue = "...") String question) {
    return assistantService.askGuideStream(question)
            .onErrorResume(e -> Flux.empty());
}
```

### 8. 异常处理
AI 调用需捕获 `NonTransientAiException`，余额不足时给出中文提示：

```java
try {
    String response = chatModel.call(promptText);
    result.put("success", true);
    result.put("data", response);
} catch (NonTransientAiException e) {
    result.put("success", false);
    if (e.getMessage().contains("Insufficient Balance")) {
        result.put("error", "账户余额不足，请充值后重试");
    } else {
        result.put("error", "AI 服务调用失败：" + e.getMessage());
    }
}
```

### 9. 中文优先
代码注释、API 文档、用户提示均使用中文。

## 关键架构模式

### RAG 检索增强（燕云模块）
- `YanyunKnowledgeBaseService`：加载 6 类 JSON 数据，建立中文 2-4 gram + 英文 TF-IDF 倒排索引，支持标题加权
- `YanyunRagService`：检索相关文档片段，组装 Prompt
- `YanyunAssistantService`：RAG + DeepSeek 问答，含 fallback 降级策略

### 数据持久化
- 静态数据：`src/main/resources/` 下的 JSON 文件
- 运行时数据：通过 `YanyunAdminService` 持久化到 `.data/yanyun/` 目录

### AOP 日志
`LoggingAspect` 拦截 AI 调用和 Wiki 爬虫方法，记录参数、耗时和结果概要。

### 缓存
Wiki 内容使用 Caffeine 本地缓存，支持强制刷新。

## 配置文件规范

### application.properties

```properties
spring.application.name=SpringAIStart
server.port=8090

# DeepSeek 配置
spring.ai.deepseek.api-key=${DEEPSEEK_API_KEY:your-default-key}
spring.ai.deepseek.chat.options.model=deepseek-v4-flash
spring.ai.deepseek.chat.options.temperature=0.8
```

**安全注意**：API Key 通过环境变量注入，提供默认占位值，不要硬编码提交到代码仓库。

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
# 进入子模块目录
cd SpringAIDemo

# 编译项目
./mvnw clean compile

# 运行测试
./mvnw test

# 打包
./mvnw clean package

# 运行应用（需设置环境变量）
export DEEPSEEK_API_KEY=your-api-key
./mvnw spring-boot:run
```

## API 端点规范

### 通用 RPG 助手
| 端点 | 方法 | 说明 |
|------|------|------|
| `/game-assistant/guide` | GET | 攻略问答（同步） |
| `/game-assistant/guide/stream` | GET | 攻略问答（流式） |
| `/game-assistant/dialogue` | POST/GET | NPC 对话生成（同步） |
| `/game-assistant/dialogue/stream` | POST/GET | NPC 对话生成（流式） |
| `/game-assistant/equipment` | POST | 装备推荐 |
| `/game-assistant/build` | POST | Build 建议 |
| `/game-assistant/dungeon` | POST | 副本攻略 |
| `/game-assistant/beginner` | POST | 新手引导 |

### 碧蓝航线助手
| 端点 | 方法 | 说明 |
|------|------|------|
| `/azur-lane/guide` | GET | 攻略问答（同步） |
| `/azur-lane/guide/stream` | GET | 攻略问答（流式 SSE） |
| `/azur-lane/wiki-info` | GET | 获取缓存的 WIKI 信息 |
| `/azur-lane/wiki-info/refresh` | POST | 强制刷新 WIKI 缓存 |
| `/azur-lane/ships` | GET | 舰船列表查询（支持类型/阵营/稀有度/可建造筛选） |
| `/azur-lane/ships/{name}` | GET | 舰船详情 |
| `/azur-lane/equipments` | GET | 装备列表查询 |
| `/azur-lane/equipments/{name}` | GET | 装备详情 |
| `/azur-lane/compare` | GET | 舰船对比器（`left` + `right`） |
| `/azur-lane/fleet-recommend` | GET | 舰队编成推荐（`scene`: general/boss/farming/exercise/sub） |
| `/azur-lane/equip-recommend` | GET | 装备推荐（`ship` 舰船名称） |
| `/azur-lane/wiki-data/stats` | GET | 统计数据（舰船数/装备数） |

### 燕云十六声助手
| 端点 | 方法 | 说明 |
|------|------|------|
| `/yanyun/guide` | POST/GET | 攻略问答（同步） |
| `/yanyun/guide/stream` | GET | 攻略问答（流式 SSE） |
| `/yanyun/wiki-info` | GET | 知识库统计信息 |
| `/yanyun/wiki-info/refresh` | POST | 刷新知识库索引 |
| `/yanyun/martial-arts` | GET | 武学图鉴查询 |
| `/yanyun/heart-methods` | GET | 心法大全查询 |
| `/yanyun/equipments` | GET | 装备百科查询 |
| `/yanyun/skills` | GET | 奇术技能查询 |
| `/yanyun/dungeons` | GET | 副本攻略查询 |
| `/yanyun/quests` | GET | 探索任务查询 |
| `/yanyun/build/recommend` | GET | AI Build 推荐 |
| `/yanyun/build/presets` | GET | 经典预设 Build |
| `/yanyun/compare` | GET | 装备对比分析 |
| `/yanyun/equipment-names` | GET | 装备名称列表（供对比器使用） |

### 基础对话
| 端点 | 方法 | 说明 |
|------|------|------|
| `/deepseek/ai/generate` | GET | DeepSeek 同步对话 |
| `/deepseek/ai/generateStream` | GET | DeepSeek 流式对话 |

## 测试规范

### 单元测试
- 框架：JUnit 5 + Mockito
- 使用 `@ExtendWith(MockitoExtension.class)` + `@Mock` + `@InjectMocks`
- 测试类命名：`*Test.java`，放在与被测类相同的包路径下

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
使用 `StepVerifier` 验证 `Flux`：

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

## 开发注意事项

1. **API Key 安全**：不要将 API Key 硬编码在代码中，使用环境变量注入
2. **提示词管理**：提示词模板统一放在 `*Config.java` 类中，使用文本块定义
3. **空值处理**：对用户输入进行空值和空白值校验
4. **异常处理**：AI 调用需要捕获 `NonTransientAiException` 等特定异常
5. **响应格式**：保持 API 响应格式的一致性（`success`/`data`/`error`/`timestamp`）
6. **中文注释**：代码注释、API 文档、用户提示均使用中文
7. **业务分包**：服务层按业务模块分包（`game/`、`azurlane/`、`wiki/`、`yanyun/`），避免所有类平铺在 `service/` 下

## 扩展建议

1. 新增第五款游戏助手（如绝区零），复用鸣潮前端架构
2. 用户系统增强：收藏标签、搜索、导出、云端同步
3. 为燕云/鸣潮添加 BWIKI 爬虫，保持数据实时更新
4. 添加用户认证和权限控制
5. 实现限流、熔断、缓存预热等稳定性机制
6. 支持更多 AI 模型（OpenAI、Claude、Kimi 等）
