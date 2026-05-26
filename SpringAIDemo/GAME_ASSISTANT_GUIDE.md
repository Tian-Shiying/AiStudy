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
- **前端界面**: http://localhost:8090/game-assistant.html
- **API文档**: 见下方API接口说明

## 📡 API 接口说明

### 基础URL
```
http://localhost:8090/game-assistant
```

### 1. 攻略问答

**GET** `/guide`
```
参数:
- game: 游戏名称（可选）
- question: 玩家问题（必填）

示例:
http://localhost:8090/game-assistant/guide?game=原神&question=如何快速提升冒险等级？
```

**GET** `/guide/stream` (流式响应)
```
参数同上，返回SSE流
```

### 2. 装备推荐

**POST** `/equipment`
```json
{
  "gameName": "暗黑破坏神4",
  "profession": "野蛮人",
  "level": "60级",
  "budget": "传说品质",
  "specialNeeds": "PVP向，高暴击"
}
```

### 3. 角色Build

**POST** `/build`
```json
{
  "gameName": "流放之路",
  "profession": "元素使",
  "playstyle": "PVE",
  "difficulty": "NORMAL"
}
```

### 4. 副本攻略

**POST** `/dungeon`
```json
{
  "gameName": "魔兽世界",
  "dungeonName": "熔火之心",
  "teamComp": "2坦克3治疗5输出",
  "difficulty": "HARD"
}
```

### 5. 新手引导

**POST** `/beginner`
```json
{
  "gameName": "原神",
  "playerBackground": "完全新手",
  "focusArea": "快速升级、资源获取"
}
```

### 6. NPC对话生成

**GET** `/dialogue`
```
参数:
- scenario: 场景类型（CASUAL_CHAT, TASK_QUEST, SHOP_TRADE等）
- style: 对话风格（FRIENDLY, FORMAL, MYSTERIOUS等）
- input: 玩家输入

示例:
http://localhost:8090/game-assistant/dialogue?scenario=TASK_QUEST&style=MYSTERIOUS&input=你有什么任务给我吗？
```

**POST** `/dialogue` (支持请求体)
```json
{
  "input": "你好，我想了解一下这个世界"
}
```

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
│   │   └── GameAssistantConfig.java      # 配置类（提示词模板、枚举）
│   ├── controller/
│   │   ├── GameAssistantController.java  # 主控制器
│   │   ├── ChatController.java           # 通用聊天控制器
│   │   ├── KimiChatController.java       # Kimi聊天控制器
│   │   └── ZhiPuChatController.java      # 智谱聊天控制器
│   ├── service/
│   │   ├── GameAssistantService.java     # 服务接口
│   │   └── impl/
│   │       └── GameAssistantServiceImpl.java  # 服务实现
│   └── SpringAiStartApplication.java     # 启动类
├── src/main/resources/
│   ├── static/
│   │   └── game-assistant.html           # 前端界面
│   └── application.properties            # 配置文件
└── pom.xml                                # Maven配置
```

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
