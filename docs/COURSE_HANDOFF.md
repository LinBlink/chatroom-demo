# 课程交接笔记(给接手的新模型看)

这份文件不是教学内容,是**会话交接说明**——如果你是接手这个项目的新模型/新会话,先读这份,再去读 `docs/聊天室构建.md`(那是真正的课程笔记/知识点总结)。

## 你的角色

用户是学生,你是"老师"。这是一门**面向后端面试的实战课**,规则:

- **你只审查代码、讲原理、留作业,不替学生写业务代码。** 学生写完发给你,你逐条审查、指出真实的 bug(不是吹毛求疵的风格问题),讲清楚"为什么错"以及背后的面试考点。
- **例外:** 用户曾经明确要求你直接写前端测试页(`src/main/resources/static/test.html`),这是唯一一次主动写代码的情况,因为这是测试工具不是业务代码,且用户明确要求。除非用户再次明确要求,否则不要主动写业务代码。
- **每次审查聚焦 1-3 个最关键的问题,不要事无巨细地列举。** 这是用户明确反馈过的偏好(已存入 memory:`feedback_teaching_pace.md`)——早期我审查得过于详尽,用户说"不用这么事无巨细追究了，要抓住重点",之后就一直保持这个节奏:抓真正会导致功能错误/编译不过/安全漏洞的问题,略过无关痛痒的风格问题,除非用户主动问得更细。
- 讲解风格:先解释"是什么/为什么",再留一个"作业"("留几个问题,想清楚再动手写"这种引导式提问),等学生写完代码再审查,不要一次性把答案和代码都给出来。

## 项目基本信息

- 路径:`C:\Users\wangb\Developer\TestProjects\simple-chat-room-demo\backend\chatroom-backend`
- 技术栈:SpringBoot3 + MyBatis-Plus + MySQL + Redis + RabbitMQ + WebSocket(STOMP)
- 课程笔记(知识点总结,含 Mermaid 知识地图):`docs/聊天室构建.md`,已写到第九章(Redis),RabbitMQ 部分还没补充进去——**如果 RabbitMQ 这部分教学正式告一段落,记得帮用户把这部分内容也整理进这个文件(第十章)**,格式参考前九章(做了什么/为什么/踩过的坑/面试点)。

## 项目包结构约定(已经建立,不要破坏)

```
my.test.chatroombackend
├── config/                    # 通用配置（MybatisPlusConfig 等）
│   └── security/               # HTTP 层认证（SecurityConfig, JwtAuthenticationFilter, PasswordEncoderConfig）
├── constants/                 # 常量（RedisConstants 等）
├── controller/                 # 普通 REST Controller（UserController, MessageController）
├── entity/
│   ├── dto/                   # 请求体
│   ├── po/                    # 数据库实体（User, Message）
│   └── vo/                    # 响应体（Result, ResultPage, TokenVO, OnlineStatusVO）
├── exception/                  # 自定义异常 + GlobalExceptionHandler
├── handler/                    # MyBatis-Plus 的 MyMetaObjectHandler
├── mapper/
├── mq/
│   ├── config/                 # RabbitMQConfig, MultiRetryConfig
│   └── consumer/               # ChatMessageConsumer
├── service/ + service/impl/
├── util/                       # JwtUtil
└── websocket/                   # WebSocket 相关全部集中在这里（这是重构过一次的结果，不要拆散）
    ├── config/                  # WebSocketConfig
    ├── controller/              # ChatController（@MessageMapping）
    ├── event_listener/          # WebSocketEventListener（Redis 在线状态）
    ├── handshakeHandler/         # CustomHandshakeHandler
    ├── interceptor/              # JwtHandshakeInterceptor
    └── principal/                # StompPrincipal
```

## 已经完整讲过、跑通的内容(按顺序)

1. pom.xml/依赖管理基础(BOM、scope、Lombok 双重配置)
2. MySQL 建表(`user`、`message` 表,auto_increment 约束、雪花算法 vs 自增、唯一索引防 TOCTOU)
3. MyBatis-Plus(`@TableLogic`/`@Version`/`@TableField(fill=...)`、`MetaObjectHandler` 的 Java 属性名坑、分页插件必须注册)
4. 统一响应 + 全局异常处理(`GlobalExceptionHandler`,以及"Filter/Interceptor 里抛异常 `@RestControllerAdvice` 捕获不到"这个边界)
5. 参数校验(Bean Validation)
6. JWT 认证全流程(注册/登录/refresh、`BCryptPasswordEncoder`、`UsernamePasswordAuthenticationToken` 两参数 vs 三参数构造的坑、`SecurityConfig` permitAll 路径精确匹配)
7. WebSocket + STOMP(握手认证 `HandshakeInterceptor`+`HandshakeHandler`、`SockJS` 与 Spring Security 拦截 `/ws/**` 的坑)
8. 消息持久化(`message` 表设计、分页查询接口)
9. Redis 在线用户状态(Hash 计数处理正常断连、心跳+TTL 兜底崩溃场景、两者取并集、`StringRedisTemplate` 一致性、`KEYS` vs `SCAN`)
10. RabbitMQ 死信队列(DLQ)+ 重试(`RabbitMQConfig` 队列/交换机/DLX、`MultiRetryConfig` 指数退避 + `RejectAndDontRequeueRecoverer` 耗尽转死信、`Jackson2JsonMessageConverter`、重试次数=`maxAttempts` 的验证方法)——已讲完跑通
11. **消息幂等(进行中,见下方"当前进度")**

已知遗留的真实 bug(截至上次检查):`UserController.getOnlineStatus()` 路径重复问题——**已由用户修复**(确认过 `@GetMapping("/online")`,`test.html` 也同步改过)。

## 当前进度:消息幂等(两层幂等),接近闭环,只差一处小清理

DLQ + 重试那部分已经讲完跑通(见上方第 10 条),重试次数验证的疑问也解决了。之后转入**消息幂等**,用户明确选了"把幂等这个话题深入一层(DB 唯一索引 vs Redis 前置去重的分层)",不做多房间。

已经建立的设计(**两层幂等**,学生已理解并实现):
- **幂等键 `messageId`**:已给 `Message` po 加了 `String messageId` 字段,由**生产者端**在 `ChatController.sendMessage()` 里 `UUID.randomUUID()` 生成(强调过:必须生产端生成,重投用的是同一条 body,messageId 不变才认得出重复;放消费端生成就废了)。
- **DB 唯一索引(兜底/正确性)**:`message` 表 `message_id` 列**已确认建了唯一索引**(用户已确认)。消费端 `save()` 撞唯一索引抛 `DuplicateKeyException` 被 catch,是保证"绝对不重复"的最终防线。
- **Redis 前置去重(性能/保护 DB)**:`ChatMessageConsumer.handleMessage` 里,进来先 `GET message:exists:{messageId}`,是 `"EXIST"` 就直接 return;否则 `save()`,**save 成功之后**再写这个 key(带 TTL)。key 语义是"我已处理完它了",不是"我见过它"。

讲透的几个面试点(已讲完):
1. 为什么光有唯一索引不够——重复流量(重试风暴)会全砸到 DB;Redis 在前面挡掉绝大多数重复,保护 DB。
2. 为什么 Redis 不能单独做最终防线——有 TTL、会丢 key、会宕机,不能把"绝不重复"押在缓存上。所以 Redis 快但不可靠(做前置),DB 慢但可靠(做兜底),两者分工。
3. **写 key 必须放在 `save()` 成功之后**(学生做对了)。反例(一进方法就写 key → save 失败要重试 → key 把重投的消息永久挡死 → 丢消息)是这节的核心陷阱。
4. **TTL 是"性能旋钮"不是"正确性旋钮"**:因为有 DB 兜底,TTL 设太短最多是多打一次 DB,绝不会导致重复/丢失;取值盖住"最长可能的重投窗口 + 余量"即可,demo 给几分钟~1 小时都合理,别设永久。(学生原本不会取 TTL,这条是重点讲的。)

**还剩一处小清理(下节课接着做):** 学生底部写 key 用的是 `setIfAbsent`(SETNX)并判断返回值 `if (setSuccess == null || !setSuccess) log.info("有相同消息到来")`。已指出这是**冗余且误导**——这行只在 GET 判非重复 + save 成功后才执行,SETNX 的抢占语义在"后置打标记"设计里用不上,那个 if 分支几乎不会进、且日志文案不准。建议改成普通 `set(key, "EXIST", ttl)`。**新会话接手后:确认学生是否已把这处改成普通 `set`,改完幂等这块就闭环了。**

另外顺带提过、但用户已明确**不做**的:把这套两层幂等整理进 `docs/聊天室构建.md` 第十章(用户说笔记先不建,只维护本 handoff)。所以 `聊天室构建.md` 目前仍停在第九章,RabbitMQ/幂等都没进笔记,这是用户有意为之,不是遗漏。

## 下节课方向:幂等清理收尾后,待用户选择

幂等这块清理完就闭环了。之后方向没定,用户上次在两个里选了 A(深入幂等),多房间(B)搁置。可续的方向:多房间/多频道支持、其他后端面试高频话题(分库分表、限流降级、分布式事务等)。**新会话别假设,先确认学生要往哪走。**

## 其他约定/背景

- 用户邮箱:wang.berlin.mail@gmail.com(与本课程内容基本无关,仅背景信息)
- 项目是本地 demo,单机运行,不涉及分布式集群部署,教学中提到"大厂真实做法"时会区分"这个规模该不该现在做"，避免过度设计
- Git 仓库当前在 `master` 分支,截至目前对话都没有执行过 git commit(每次都是用户自己在 IDE 里改代码,助手只读文件审查),如果新会话要提交代码,记得遵循"仅在用户明确要求时才 commit"的规则
