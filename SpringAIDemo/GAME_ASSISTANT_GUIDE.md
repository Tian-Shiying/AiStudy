# 🎮 游戏攻略助手智能体

一个基于 Spring AI 和 DeepSeek 大语言模型开发的智能游戏攻略助手，提供全方位的游戏辅助功能。

## ✨ 核心功能

### 1. 📚 智能攻略问答
- 支持任意RPG游戏的攻略查询
- 任务流程、玩法技巧、系统解析
- 实时AI回答，准确详细

### 2. ⚔️ 装备推荐系统
- 根据职业、等级、预算推荐装备
- 完整的装备搭配方案
- 获取途径和替代方案说明

### 3. 🎯 角色Build构建
- 专业的角色培养方案
- 技能加点、属性分配、天赋路线
- PVE/PVP不同场景的优化建议

### 4. 🏰 副本详细攻略
- Boss机制详解和应对方法
- 队伍配合和站位建议
- 速通技巧和逃课方法

### 5. 🌟 新手入门引导
- 游戏基本操作介绍
- 前期必做任务和活动
- 避坑指南和发展路线

### 6. 💬 NPC对话生成
- 多种场景类型（任务、商店、剧情等）
- 多种对话风格（友好、神秘、幽默等）
- 符合游戏氛围的沉浸式对话

## 🛠️ 技术栈

- **后端框架**: Spring Boot 3.5.12
- **AI集成**: Spring AI 1.1.3
- **AI模型**: DeepSeek Chat
- **其他模型**: Zhipu AI (GLM), Kimi (Moonshot)
- **构建工具**: Maven
- **Java版本**: Java 20

## 📋 前置要求

1. JDK 20 或更高版本
2. Maven 3.6+
3. DeepSeek API Key（已配置）
4. （可选）智谱AI API Key
5. （可选）Kimi API Key

## 🚀 快速开始

### 1. 克隆项目
```bash
cd D:\Program Files\workspace\AiStudy\SpringAIDemo
```

### 2. 配置API密钥
编辑 `src/main/resources/application.properties` 文件：

```properties
# DeepSeek 配置（必需）
spring.ai.deepseek.api-key=your_deepseek_api_key
spring.ai.deepseek.chat.options.model=deepseek-chat
spring.ai.deepseek.chat.options.temperature=0.8

# 智谱AI 配置（可选）
spring.ai.zhipuai.api-key=your_zhipuai_api_key
spring.ai.zhipuai.chat.options.model=glm-5

# Kimi 配置（可选）
spring.ai.openai.base-url=https://api.moonshot.cn
spring.ai.openai.api-key=your_kimi_api_key
spring.ai.openai.chat.options.model=moonshot-v1-8k
```

### 3. 编译项目
```bash
mvn clean package
```

### 4. 运行应用
```bash
mvn spring-boot:run
```

或者运行打包后的JAR：
```bash
java -jar target/demo-0.0.1-SNAPSHOT.jar
```

### 5. 访问应用
打开浏览器访问：
- **统一门户**: http://localhost:8090/index.html
- **碧蓝航线助手**: http://localhost:8090/azur-lane-assistant.html
- **燕云十六声助手**: http://localhost:8090/yanyun-assistant.html
- **通用 RPG 助手**: http://localhost:8090/game-assistant.html
- **燕云管理后台**: http://localhost:8090/yanyun-admin.html
- **API文档**: 见下方API接口说明

## 📡 API 接口说明

### 基础URL
```
http://localhost:8090/game-assistant
```

## 📡 API 接口说明

### 通用 RPG 助手 `/game-assistant`

| 端点 | 方法 | 说明 |
|------|------|------|
| `/game-assistant/guide` | GET | 攻略问答（同步），支持 `history` 多轮对话 |
| `/game-assistant/guide/stream` | GET | 攻略问答（流式 SSE），支持 `history` 多轮对话 |
| `/game-assistant/dialogue` | POST/GET | NPC 对话生成 |
| `/game-assistant/equipment` | POST | 装备推荐 |
| `/game-assistant/build` | POST | Build 建议 |
| `/game-assistant/dungeon` | POST | 副本攻略 |
| `/game-assistant/beginner` | POST | 新手引导 |

### 碧蓝航线助手 `/azur-lane`

| 端点 | 方法 | 说明 |
|------|------|------|
| `/azur-lane/guide` | GET | 攻略问答（同步），支持 `history` 多轮对话 |
| `/azur-lane/guide/stream` | GET | 攻略问答（流式 SSE），支持 `history` 多轮对话 |
| `/azur-lane/wiki-info` | GET | BWIKI 缓存信息 |
| `/azur-lane/wiki-info/refresh` | POST | 强制刷新 WIKI 缓存 |
| `/azur-lane/ships` | GET | 舰船列表（支持 keyword/type/faction/rarity/buildable 筛选） |
| `/azur-lane/ships/{name}` | GET | 舰船详情 |
| `/azur-lane/equipments` | GET | 装备列表 |
| `/azur-lane/equipments/{name}` | GET | 装备详情 |
| `/azur-lane/compare` | GET | 舰船对比器（`left` + `right`） |
| `/azur-lane/fleet-recommend` | GET | 舰队编成推荐（`scene`: general/boss/farming/exercise/sub） |
| `/azur-lane/equip-recommend` | GET | 装备推荐（`ship` 舰船名称） |
| `/azur-lane/wiki-data/stats` | GET | 统计数据 |

### 燕云十六声助手 `/yanyun`

| 端点 | 方法 | 说明 |
|------|------|------|
| `/yanyun/guide` | POST/GET | RAG 增强问答（同步），支持 `history` 多轮对话 |
| `/yanyun/guide/stream` | GET | RAG 增强问答（流式 SSE），支持 `history` 多轮对话 |
| `/yanyun/martial-arts` | GET | 武学图鉴 |
| `/yanyun/heart-methods` | GET | 心法大全 |
| `/yanyun/equipments` | GET | 装备百科 |
| `/yanyun/skills` | GET | 奇术技能 |
| `/yanyun/dungeons` | GET | 副本攻略 |
| `/yanyun/quests` | GET | 探索任务 |
| `/yanyun/build/recommend` | GET | Build 推荐 |
| `/yanyun/compare` | GET | 装备对比 |

### 鸣潮助手 `/wuthering`

| 端点 | 方法 | 说明 |
|------|------|------|
| `/wuthering/guide` | GET | 攻略问答（同步），支持 `history` 多轮对话 |
| `/wuthering/guide/stream` | GET | 攻略问答（流式 SSE），支持 `history` 多轮对话 |
| `/wuthering/compare/resonators` | GET | 角色对比（`left` + `right`） |
| `/wuthering/compare/echoes` | GET | 声骸/武器对比（`left` + `right`） |
| `/wuthering/compare/options` | GET | 获取可用于对比的实体名称列表 |

### 通用游戏数据管理后台 `/{game}/admin`

| 端点 | 方法 | 说明 |
|------|------|------|
| `/{game}/admin/games` | GET | 获取已注册游戏列表 |
| `/{game}/admin/categories` | GET | 获取某游戏分类列表 |
| `/{game}/admin/items/{category}` | GET | 获取某分类数据列表 |
| `/{game}/admin/items/{category}/{name}` | GET | 获取单条数据详情 |
| `/{game}/admin/items/{category}` | POST | 保存数据 |
| `/{game}/admin/items/{category}/{name}` | DELETE | 删除数据 |
| `/{game}/admin/items/{category}/import` | POST | 批量导入 JSON |
| `/{game}/admin/items/{category}/export` | GET | 导出 JSON |
| `/{game}/admin/save` | POST | 持久化并重建索引 |
| `/{game}/admin/rebuild` | POST | 仅重建索引 |

### 基础对话 `/deepseek`

| 端点 | 方法 | 说明 |
|------|------|------|
| `/deepseek/ai/generate` | GET | DeepSeek 同步对话 |
| `/deepseek/ai/generateStream` | GET | DeepSeek 流式对话 |

## 🎨 使用示例

### 示例1: 查询游戏攻略
```bash
curl "http://localhost:8090/game-assistant/guide?game=原神&question=刻晴应该怎么配队？"
```

### 示例2: 获取装备推荐
```bash
curl -X POST http://localhost:8090/game-assistant/equipment \
  -H "Content-Type: application/json" \
  -d '{
    "gameName": "最终幻想14",
    "profession": "黑魔法师",
    "level": "90级",
    "budget": "高难度副本掉落",
    "specialNeeds": "高魔力、咏唱速度"
  }'
```

### 示例3: 生成NPC对话
```bash
curl "http://localhost:8090/game-assistant/dialogue?scenario=SHOP_TRADE&style=HUMOROUS&input=有什么好货吗？"
```

## 📁 项目结构

```
SpringAIDemo/
├── src/main/java/com/example/demo/
│   ├── config/
│   │   ├── GameAssistantConfig.java      # RPG 助手提示词模板 + 枚举
│   │   ├── YanyunAssistantConfig.java    # 燕云配置 + 枚举
│   │   └── LoggingAspect.java            # AOP 日志切面
│   ├── controller/
│   │   ├── ChatController.java           # DeepSeek 基础对话
│   │   ├── GameAssistantController.java  # 通用 RPG 助手
│   │   ├── AzurLaneAssistantController.java  # 碧蓝航线 AI 问答 + WIKI
│   │   ├── AzurLaneFeatureController.java    # 碧蓝航线对比/编成/装备推荐
│   │   ├── WikiDataController.java       # 碧蓝舰船/装备数据查询
│   │   ├── YanyunAssistantController.java    # 燕云 AI 问答
│   │   ├── YanyunDataController.java     # 燕云数据查询
│   │   ├── YanyunBuildController.java    # 燕云 Build 推荐
│   │   ├── YanyunCompareController.java  # 燕云装备对比
│   │   └── YanyunAdminController.java    # 燕云管理后台
│   ├── model/
│   │   ├── wiki/                         # 碧蓝航线数据模型
│   │   │   ├── ShipInfo.java
│   │   │   ├── EquipmentInfo.java
│   │   │   ├── ShipQuery.java
│   │   │   ├── ShipComparison.java
│   │   │   ├── FleetRecommendation.java
│   │   │   ├── EquipmentRecommendation.java
│   │   │   └── ... 枚举
│   │   └── yanyun/                       # 燕云十六声数据模型
│   │       ├── MartialArt.java
│   │       ├── HeartMethod.java
│   │       └── ...
│   └── service/
│       ├── game/
│       │   └── GameAssistantService.java
│       ├── azurlane/
│       │   ├── AzurLaneAssistantService.java
│       │   ├── AzurLaneCompareService.java
│       │   ├── FleetBuildService.java
│       │   └── EquipmentRecommendService.java
│       ├── wiki/
│       │   ├── WikiCrawlerService.java   # BWIKI 爬虫（重试+降级）
│       │   ├── ShipDatabaseService.java  # 舰船内存数据库（108艘）
│       │   └── EquipmentDatabaseService.java # 装备内存数据库（52件）
│       └── yanyun/
│           ├── YanyunAssistantService.java
│           ├── YanyunRagService.java
│           └── ...
├── src/main/resources/
│   ├── static/
│   │   ├── index.html                    # 统一门户首页
│   │   ├── game-assistant.html           # 通用 RPG 助手
│   │   ├── azur-lane-assistant.html      # 碧蓝航线助手（7 Tab）
│   │   ├── yanyun-assistant.html         # 燕云十六声助手
│   │   └── yanyun-admin.html             # 燕云管理后台
│   ├── application.properties            # 配置文件
│   ├── ships.json                        # 碧蓝航线舰船静态数据
│   └── equipments.json                   # 碧蓝航线装备静态数据
└── pom.xml                               # Maven 配置
```

## 👤 跨助手用户系统

项目已实现统一的匿名用户数据系统，支持在各助手页面收藏结果并保存 AI 问答历史。

### 核心能力
- **⭐ 我的收藏**：Build、配队、装备推荐、装备对比、AI 答案等结果可一键收藏
- **💬 问答历史**：每次 AI 问答完成后自动保存，可在用户中心查看、复制、删除
- **🔑 无需登录**：通过浏览器 localStorage 中的 `deviceId` 区分用户，数据保存在服务端 `.data/user/`

### 数据来源标识
| sourceGame / game | 含义 |
| --- | --- |
| `yanyun` / `燕云十六声` | 燕云十六声助手 |
| `azur-lane` / `碧蓝航线` | 碧蓝航线助手 |
| `wuthering` / `鸣潮` | 鸣潮助手 |
| `game` / `通用助手` | 通用 RPG 助手 |

### 后端 API
| 方法 | 端点 | 说明 |
| --- | --- | --- |
| POST | `/user/favorites` | 添加收藏（Body 含 deviceId, type, title, content, sourceGame） |
| GET | `/user/favorites?deviceId=&sourceGame=` | 查询收藏列表 |
| DELETE | `/user/favorites/{id}?deviceId=` | 删除单条收藏 |
| POST | `/user/history` | 添加问答历史（Body 含 deviceId, game, question, answer） |
| GET | `/user/history?deviceId=&game=` | 查询历史列表 |
| DELETE | `/user/history/{id}?deviceId=` | 删除单条历史 |
| DELETE | `/user/history?deviceId=` | 清空全部历史 |
| GET | `/user/stats?deviceId=` | 统计收藏数和历史数 |
| POST | `/user/favorites/import?deviceId=` | 从 JSON 导入收藏 |
| POST | `/user/favorites/tags/rename?deviceId=&oldTag=&newTag=` | 重命名标签 |
| POST | `/user/favorites/tags/merge?deviceId=&sourceTag=&targetTag=` | 合并标签 |
| DELETE | `/user/favorites/tags?deviceId=&tag=` | 删除标签 |
| GET | `/user/history/search?deviceId=&keyword=` | 搜索问答历史 |
| POST | `/user/feedback?deviceId=` | 提交用户反馈 |

### 前端入口
- 统一门户 `index.html` 新增「用户中心」入口卡片
- 各助手页面导航栏均加入「👤 用户中心」切换选项
- 独立页面 `user-center.html` 提供收藏/历史两个 Tab，支持筛选、复制、删除

## 🔧 自定义开发

### 添加新的功能模块

1. **在 GameAssistantConfig 中添加提示词模板**
```java
public static final String YOUR_PROMPT_TEMPLATE = """
    你的提示词模板...
    【参数1】%s
    【参数2】%s
    """;
```

2. **在 GameAssistantService 接口中添加方法**
```java
String yourNewMethod(String param1, String param2);
```

3. **在 GameAssistantServiceImpl 中实现方法**
```java
@Override
public String yourNewMethod(String param1, String param2) {
    String promptText = String.format(
        GameAssistantConfig.YOUR_PROMPT_TEMPLATE,
        param1, param2
    );
    return chatModel.call(promptText);
}
```

4. **在 GameAssistantController 中添加API端点**
```java
@PostMapping("/your-endpoint")
public Map<String, Object> yourEndpoint(@RequestBody Map<String, String> request) {
    // 实现逻辑
}
```

### 修改提示词模板

编辑 `GameAssistantConfig.java` 中的相应模板，调整AI的回答风格和格式。

## 🎯 最佳实践

### 提示词优化
- 明确指定回答格式和要求
- 提供足够的上下文信息
- 设置合理的temperature参数（0.7-0.9适合创意内容）

### 性能优化
- 对于长回答使用流式响应
- 考虑添加缓存机制
- 异步处理耗时操作

### 用户体验
- 提供加载状态提示
- 错误信息友好化
- 支持多种输入方式

## 🐛 常见问题

### 1. API调用失败
- 检查API Key是否正确
- 确认网络连接正常
- 查看应用日志 `application.log`

### 2. 响应速度慢
- DeepSeek API响应时间通常在2-5秒
- 可以使用流式响应改善体验
- 检查网络延迟

### 3. 回答质量不佳
- 调整temperature参数
- 优化提示词模板
- 提供更多上下文信息

## 📝 许可证

本项目仅供学习和个人使用。

## 🤝 贡献

欢迎提交Issue和Pull Request！

## 📧 联系方式

如有问题或建议，请通过Issue联系。

---

**享受游戏，快乐生活！** 🎮✨
