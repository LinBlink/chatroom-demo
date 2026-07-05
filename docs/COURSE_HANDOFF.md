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
10. **RabbitMQ(进行中,见下方"当前进度")**

已知遗留的真实 bug(截至上次检查):`UserController.getOnlineStatus()` 路径重复问题——**已由用户修复**(确认过 `@GetMapping("/online")`,`test.html` 也同步改过)。

## 当前进度:RabbitMQ 死信队列(DLQ)+ 重试,进行到验证阶段

学生已经实现:
- `RabbitMQConfig`:`chat.message.queue`(带 `x-dead-letter-exchange`/`x-dead-letter-routing-key` 参数)、死信交换机/队列、`Jackson2JsonMessageConverter`(避免 Java 原生序列化的坑,这个是上一轮作业已经修过的)
- `MultiRetryConfig`:`RetryOperationsInterceptor`(`stateless()`,`maxAttempts(5)`,`backOffOptions(1000, 2.0, 10000)` 指数退避,`RejectAndDontRequeueRecoverer` 耗尽后转死信)+ 对应的 `chatMessageContainerFactory`
- `ChatMessageConsumer`:`handleMessage` 用这个 containerFactory;另有 `handleFailedMessage` 监听死信队列

**上一个未解决的问题(新模型接手后第一件事应该跟进):** 学生做了个测试——在 `handleMessage` 里故意 `log.info(...)` 后紧接着 `throw new RuntimeException(...)`,想验证重试是否真的按 1s/2s/4s/8s 退避执行了 5 次。他反馈"看不到 log.info,直接等十秒看到了 log.error"。

已经给出的分析和引导(还没有得到学生的回复,需要跟进):
1. 退避时间总和(1+2+4+8=15秒)跟他说的"十秒"在同一数量级,大概率重试机制本身是正常工作的。
2. 让他不要凭印象判断,而是**去控制台/日志文件里搜索关键字 `"Chat队列正常处理消息"` 数一下实际打印了几次**,应该等于 `maxAttempts`(5次)。
3. 提醒他检查 IDE 控制台是否有日志级别过滤器(比如 IntelliJ Run 窗口右上角的级别下拉框被调到了 WARN/ERROR,导致 INFO 级别日志不显示,这是纯 IDE UI 问题,不是代码问题)。
4. `application.yaml` 里 `logging.level.root: info`,root 级别本身没有被调高,不是全局配置问题。

**新模型接手后,先问学生"数出来的 log.info 次数是多少"这个问题的答案**,再继续判断重试机制是否真的按预期工作,然后再决定要不要继续深入 DLQ 相关的其他话题(比如死信队列里消息的人工处理策略、监控告警等),或者转向其他方向。

## 下节课方向:待用户选择,尚未决定

之前问过用户"RabbitMQ 死信队列 / 消息幂等性 / 多房间支持 / 其他后端面试高频话题(分库分表、限流降级、分布式事务等)"这几个方向,当时用户没有回应(可能离开了),我按默认判断选择了继续 DLQ 这个话题。**新会话开始时,可以先确认一下学生这次是否还是想继续 DLQ 的深入内容,还是切到其他方向**,不要假设。

## 其他约定/背景

- 用户邮箱:wang.berlin.mail@gmail.com(与本课程内容基本无关,仅背景信息)
- 项目是本地 demo,单机运行,不涉及分布式集群部署,教学中提到"大厂真实做法"时会区分"这个规模该不该现在做"，避免过度设计
- Git 仓库当前在 `master` 分支,截至目前对话都没有执行过 git commit(每次都是用户自己在 IDE 里改代码,助手只读文件审查),如果新会话要提交代码,记得遵循"仅在用户明确要求时才 commit"的规则
