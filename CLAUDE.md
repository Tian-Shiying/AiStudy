# CLAUDE.md

## 项目概述

这是一个基于 **Spring Boot 3.5.12 + Spring AI 1.1.3** 的学习项目，集成 **DeepSeek** 大模型，提供多个游戏 AI 助手服务。所有数据以 JSON 文件存储，无数据库依赖。

## 技术栈

| 技术 | 版本 | 用途 |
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
├── CLAUDE.md                                  # 本文件
├── .data/yanyun/                              # 运行时持久化数据
└── SpringAIDemo/                              # 唯一子模块
    ├── pom.xml                                # Maven 构建文件
    └── src/
        ├── main/java/com/example/demo/
        │   ├── SpringAiStartApplication.java  # 启动入口
        │   ├── config/                        # 配置 + AOP 切面
        │   │   ├── GameAssistantConfig.java   # RPG 助手提示词模板 + 枚举
        │   │   ├── YanyunAssistantConfig.java # 燕云配置 + 枚举
        │   │   └── LoggingAspect.java         # AOP 日志切面
        │   ├── controller/                    # 控制器层（8 个 Controller）
        │   ├── model/
        │   │   ├── wiki/                      # 碧蓝航线数据模型 + 枚举
        │   │   └── yanyun/                    # 燕云十六声数据模型
        │   └── service/
        │       ├── impl/                      # 服务实现
        │       ├── wiki/                      # 碧蓝航线数据库服务
        │       └── yanyun/                    # 燕云服务（含 TF-IDF 知识库、RAG）
        ├── main/resources/
        │   ├── application.properties         # 应用配置
        │   ├── *.json                         # 静态游戏数据
        │   ├── static/*.html                  # 前端页面（4 个）
        │   └── yanyun/*.json                  # 燕云静态数据
        └── test/java/com/example/demo/        # 单元测试
```

## 三大功能模块

| 模块 | 前缀 | 说明 |
|------|------|------|
| RPG 游戏助手 | `/game-assistant` | 通用游戏攻略、NPC 对话、Build 推荐 |
| 碧蓝航线助手 | `/azur-lane` | AI 问答 + Wiki 爬虫 + 舰船/装备数据查询 |
| 燕云十六声助手 | `/yanyun` | RAG 增强问答 + 数据查询 + Build 推荐 + 装备对比 + 管理后台 |

## 编码规范

### 依赖注入
使用构造函数注入（配合 Lombok `@RequiredArgsConstructor`），**不使用** `@Autowired` 字段注入。

### 提示词模板
提示词使用 Java 文本块（`"""..."""`），定义在 `*Config.java` 类中，包含占位符用 `%s` 格式化。

### API 响应格式
统一返回 `Map<String, Object>`，包含 `success`、`data`/`error`、`timestamp` 三个字段。

### 流式响应
使用 `Flux<ChatResponse>` 实现 Server-Sent Events 流式输出。

### 枚举定义
枚举包含 `description` 字段和 `fromValue(String)` 转换方法，转换失败返回默认值。

### 异常处理
AI 调用需捕获 `NonTransientAiException`，余额不足时给出中文提示。

### 中文优先
代码注释、API 文档、用户提示均使用中文。

## 常用命令

```bash
cd SpringAIDemo                          # 进入子模块目录

./mvnw clean compile                     # 编译
./mvnw test                              # 运行测试
./mvnw spring-boot:run                   # 启动应用
./mvnw clean package                     # 打包

# 运行时需要设置环境变量
export DEEPSEEK_API_KEY=your-api-key
```

## 配置要点

- 服务端口：`8090`
- API Key 通过环境变量 `DEEPSEEK_API_KEY` 注入，提供默认占位值
- 模型：`deepseek-v4-flash`，temperature：`0.8`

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

## 测试规范

- 框架：JUnit 5 + Mockito
- 使用 `@ExtendWith(MockitoExtension.class)` + `@Mock` + `@InjectMocks`
- 流式测试使用 `StepVerifier` 验证 `Flux`
- 测试类命名：`*Test.java`，放在与被测类相同的包路径下
