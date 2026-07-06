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
11. 消息幂等(两层幂等:生产端生成 `messageId`、DB 唯一索引兜底、Redis `GET`+后置 `set` 前置去重、TTL 是性能旋钮不是正确性旋钮)——已讲完跑通
12. **多房间/多频道(主链路已跑通,见下方"当前进度")**

已知遗留的真实 bug(截至上次检查):`UserController.getOnlineStatus()` 路径重复问题——**已由用户修复**(确认过 `@GetMapping("/online")`,`test.html` 也同步改过)。

## 当前进度:多房间/多频道 —— 主链路已跑通(用户两个标签页实测分房间隔离通过)

幂等那块已经讲完跑通(见第 11 条),之后用户选了"多房间/多频道"这个方向。**主链路(发消息→分房间广播→带 room_id 入库→分房间历史查询)已经实现并通过前端实测。**

已经落地的东西:
- **`room_member` 成员表**(学生自己建的,经过两轮反馈才对):`id` 雪花主键、`room_id`/`user_id` 两列、`(user_id, user_id... 实为 user_id, room_id)` **唯一**联合索引防重复加入(TOCTOU 考点)、**物理删除**退房(有意不加 `deleted`,避开"唯一索引 vs 逻辑删除"打架)。注意:这只是**成员关系表**,跟"房间定义"和"谁在线"都不是一张表(见下)。
- **`Message` po / `message` 表**:加了 `roomId` / `room_id`(NOT NULL),索引 `(room_id, created_at)`。
- **`ChatMessageDTO`**:加了 `roomId`。
- **`ChatController.sendMessage`**:广播到 `/topic/chat/{roomId}`(注意用的是 `/topic/chat/` 前缀不是 `/topic/room.`,前端订阅字符串已对齐);入库对象 `msg2db.setRoomId(...)`。广播前留了 `// TODO 权限校验` 空位。
- **`MessageServiceImpl.queryMessage`**:按 `roomId` 过滤,排序 `created_at` + `id`(tie-breaker)。
- **`test.html`**(助手代写,测试工具例外):加了 roomId 输入框、动态订阅 `/topic/chat/{roomId}`、切房间自动退订上一个、历史查询带 roomId + 表格显示 roomId 列。

讲透/踩过的面试点:
1. **STOMP 动态 topic**:分房间广播靠 destination 字符串,SimpleBroker 按整串精确匹配订阅关系,服务端不用自己维护成员列表(对广播而言)。
2. **联合索引 `(room_id, created_at)` + InnoDB 二级索引自动带主键**:由此白送 `ORDER BY created_at, id` 的排序、引出聚簇索引/回表/覆盖索引一整套(用户追问"InnoDB 自动补主键这么好?"时展开讲的,吃得很透)。
3. **分页 tie-breaker**:`created_at` 不唯一,翻页会重复/跳行,必须加 `id` 兜底 —— 学生第一版 `orderItem2` 建了却忘了 `addOrder`,是审出来的真 bug。
4. **两个"手滑漏一行"的真 bug(都已由学生补上、实测通过)**:① `sendMessage` 组装入库对象时漏 `setRoomId` → room_id 违反 NOT NULL → 消息全进 DLQ(正好反证了 DLQ 的价值);② 上面第 3 条的漏 `addOrder`。

**权限校验 + 加入/退出 + 点对点拒绝反馈 —— 已全部实现并实测通过(happy path / 拒绝 / 幂等退出 / 点对点隔离都验过):**
- **加入/退出房间**:`RoomMemberController`(`POST /room/{roomId}/join`、`/leave`)+ `RoomMemberServiceImpl`。身份从 `SecurityContextHolder` 取(没信前端 userId,安全点抓对了)。`joinRoom` 用 catch `DuplicateKeyException` 做重复加入幂等;`leaveRoom` 改成 `remove(wrapper)` 按条件删(删 0 行不报错,退出未加入的房间也幂等)。`RoomMember` po 主键 `IdType.ASSIGN_ID`(雪花,跟 `Message` 一致)。
- **发消息权限校验**:`ChatController.sendMessage` 广播/入库**之前**调 `checkIfRoomJoined(userId, roomId)`,非成员 `throw`。
- **点对点拒绝反馈**:`WebSocketExceptionHandleController`(`@ControllerAdvice` + `@MessageExceptionHandler` + `@SendToUser("/queue/errors")`)把异常消息只回发给出错的那个用户;`test.html` 订阅 `/user/queue/errors` 显示 `[❌被拒]`,并加了加入/退出房间按钮。

这一轮审出并修好的真 bug(都是"接线"错,非概念不懂):① `checkIfRoomJoined` 查成了 `RoomMember::getId`(主键)应为 `getUserId` → 所有消息被拒;② `RoomMember` 原用 `IdType.AUTO` 但 DDL 无 `auto_increment` → join 插入失败,改 `ASSIGN_ID`;③ `leaveRoom` 用 `.one().getId()` 遇非成员 NPE,改按条件 `remove`;④ **broker 只 `enableSimpleBroker("/topic")`,漏了 `/queue`**,导致 `@SendToUser` 的 `/queue/errors-user...` 被 broker 丢弃、前端收不到拒绝信息——用户当时以为是前端 bug,实为后端配置,已改 `enableSimpleBroker("/topic","/queue")`。这是 STOMP 点对点很经典的坑。

**Redis 成员缓存(热路径优化,缓存一致性)—— 已实现,逻辑经三轮迭代后正确:**
- 数据结构:每房间一个 Set `room:members:{roomId}`,存 `String.valueOf(userId)`(`StringRedisTemplate`)。常量 `ONLINE_ROOM_MEMBERS_KEY = "room:members"`。
- **写路径**(`RoomMemberServiceImpl` join/leave):先写 DB,再 `redisTemplate.delete(key)` **删整键**(cache-aside 删缓存,不是 SREM 单元素也不是改缓存)。
- **读路径**:`checkIfRoomJoined` 命中用 `SISMEMBER`(O(1));miss(`hasKey` 为 false)时回源——`getRoomUserIds` 查 DB 全部成员、**判空后** `SADD` 整批灌入(空房间不 SADD,避免 `SADD` 空参数报错)。`getRoomUserIds` 独立保留给"列全部成员"场景。
- 迭代踩的坑(都已修):最初把"删缓存"误做成 `SREM 单元素` + join 时 SREM 把刚加入的人删掉 + miss 直接 `return true`(安全洞,非成员全放行) + `SADD` 空数组报错 + 热路径误用 `SMEMBERS`+客户端 contains(O(N))而非 `SISMEMBER`。用户中途一度"好懵求救",最后自己收敛成干净正确的版本。
- 关键认知(已讲透):这个缓存跟消息幂等那个 Redis 层**不同**——幂等层判错只是多打一次 DB(DB 兜底,不影响正确性);这个缓存直接决定"放行/拒绝",判错就是**正确性问题**(miss 当 false 会拒真成员),所以 miss 必须回源、不能想当然。

**房间级在线状态 —— 已全部实现并前端实测通过(用户选了语义 a:订阅=在线):**
- 概念钉死:**"成员"(`room_member`,加入了、离线也算,真相在 DB)≠ "在线"(此刻连着 WS 且订阅了该房间的 topic,纯 Redis、无 DB 数据源)**,是两套数据、两个 key。
- **存储**:每房间一个 Set `room:online_members:{roomId}` 存 `String.valueOf(userId)`;常量 `ROOM_ONLINE_MEMBERS_KEY = "room:online_members"`。另有一张会话订阅映射表 `ws:sub:{sessionId}`(Hash,field=subscriptionId,value=roomId),常量 `WS_SUBSCRIPTION = "ws:sub"`。
- **写路径三件套**(全在 `WebSocketEventListener`):
  - `handleSubscribe`(`SessionSubscribeEvent`):过滤只处理 `/topic/chat/` 开头(否则 `/user/queue/errors` 等也会被当房间);抠出 roomId;`SADD room:online_members:{roomId} userId`;并 `HSET ws:sub:{sessionId} subId roomId` 存反查映射。
  - `handleUnsubscribe`(`SessionUnsubscribeEvent`):**退订帧只带 subId、不带 destination**,靠映射表 `HGET ws:sub:{sessionId} subId` 反查 roomId → `SREM` 移人 → `HDEL` 删该条映射。
  - `handleDisconnect`(在原全局在线清理之后追加):`HGETALL ws:sub:{sessionId}` 拿到该 session 所有房间 → 逐个 `SREM` → 最后 `redisTemplate.delete(sessionKey)` 删整张映射表。**必须遍历映射、不能只删 session key**——在线状态存在 `room:online_members:*` 里,删映射表碰不到它(数据 vs 记账结构要分开清)。
- **读路径**:`RoomMemberServiceImpl.getRoomOnlineUsers(roomId)` 直接读 `room:online_members:{roomId}` Set、把 userId 逐个转 username 返回。**有意不做 DB 回源**——在线无 DB 数据源,miss 就是真没在线。`RoomMemberController` 暴露 `GET /room/{roomId}/online-users`。
- **前端 `test.html` 大改**(助手代写,测试工具例外):从朴素表单重做成正经聊天软件三栏布局(左房间栏/中气泡消息流/右房间在线成员),登录门+自动连 WS,进房=join+subscribe+拉历史+刷在线,切房自动退订上一个,右栏每 5s 轮询 `online-users`;原有 token/全局在线/参数化历史查询收进右下"调试面板"未删。

这一轮审出并修好的真 bug(全是"接线手滑",非概念不懂):① `handleSubscribe` 解析 roomId 时 `"/5".split("/")[0]` 取到空串(Java split 删末尾空串、留开头空串)→ 每次订阅 `NumberFormatException`,改 `[1]`;② `handleUnsubscribe` 的 `HDEL` field 误传 `sessionId` 应为 `subscriptionId` → 映射表泄漏;③ 一版 `handleDisconnect` 改用 `SCAN` 扫全部房间键删人,既让映射表失去意义、又多会话误删(关一个标签把另一标签在其它房间的在线也删了),且 `scanKeys` pattern 少通配符、`RedisUtil` 字段没 `final` 注入不进 → 已回退到映射表方案;④ `redisTemplate.opsForHash().delete(sessionId)` 用错(hash 字段删法+缺前缀=空操作),应 `redisTemplate.delete(sessionKey)` 整键删;⑤ **`getIdByUsername` 缓存回源时 `opsForHash().put(key, username, userId)` 塞了 Long 进 `StringRedisTemplate`** → 首次发消息(缓存 miss)`Long cannot be cast to String`,改 `String.valueOf(userId)`。这颗雷的通用教训:`StringRedisTemplate` 一切皆字符串,存非 String 必须自己转。

**~~已知遗留缺陷~~ 已修复:`room:online_members` 从 Set 升级为 Hash 计数,同房间多标签误删问题已解决。** `room:online_members:{roomId}` 现为 **Hash**(field=userId,value=连接数):订阅 `HINCRBY +1`;退订/断开 `HINCRBY -1` 并**用返回值判 `<=0` 才 `HDEL` field**(不再先 GET 后改,避免读-改-写竞态);读路径 `getRoomOnlineUsers` 用 **`HKEYS`(`opsForHash().keys`)** 取 field=userId(注意不是 `values`,`values` 取的是计数)。四处(subscribe/unsubscribe/disconnect/read)已全部改对并闭环。

这一轮 Hash 计数改造踩的真 bug(都已修):① 一版走"先 `GET` 再判断"的读-改-写路径(正是提醒过别走的),连环带出 `(Long)` cast String→ClassCast、`put(key,field,1)` 塞 Integer 进 `StringRedisTemplate`、GET 的 field 误传 Principal `user` 而非 `userId`、判空 `!=null || >0` 写反致 NPE、`HDEL` 漏传 field 成空操作 —— 改用 `increment` 返回值后整段消除;② 读路径把 `keys` 误写成 `values`(取到计数当 userId)。教学要点:**Redis 能一条命令原子完成的读-改-写,别拆两步**;**Hash 里 userId 是 field(`keys`)、计数是 value(`values`)**。

## 情绪/教学提示(重要,新会话请留意)

用户在被连续指出多个 bug 后,表达过明显的挫败情绪("我好笨啊…感觉没有一次真正做对")。当时的处理是:如实指出这些多是"手滑漏一行"而非概念不懂、回顾他一路做对的地方(幂等最难的陷阱一次选对、每轮反馈都精准改对、爱追问)、把"被审出问题"和"做得差"区分开。**新会话继续保持:审查该严还是严(这是课程价值),但要肯定他的进步轨迹、把 bug 的性质讲清楚(手滑 vs 不懂),别让他把"细节被抠"误读成"水平差"。** 这条也已存进 memory(见下)。

## 下节课方向:房间功能已整体收尾,待选下一话题

房间级在线状态已实现并前端实测通过(见上)。房间功能(多房间广播/入库/历史 + 成员表 + 加入退出 + 权限校验 + 拒绝反馈 + 成员缓存 + 房间在线)**至此整体完结**。

房间在线的 Hash 计数收尾**已完成**(见上)。下一步换后端面试高频新话题,**开课先让用户拍板**(用户上次在这几个里选了"先补 Hash 计数",现已做完):
- **缓存穿透/击穿/雪崩**(与现有 Redis 缓存无缝衔接,推荐)
- **分布式锁**(SETNX/Redisson/看门狗/红锁)
- **限流降级**(令牌桶/漏桶/Sentinel,接 `sendMessage` 里 `// TODO Redis 防洪`)
- 分库分表、分布式事务等

**另有一项待办**:课程笔记 `docs/聊天室构建.md` 只写到第九章(Redis),RabbitMQ(死信/重试/幂等)和多房间/房间在线**都还没整理进去**——若教学告一段落,记得帮用户按前九章格式补第十章及之后(做了什么/为什么/踩过的坑/面试点)。

**每步做完先确认再往下,别假设。**

## 其他约定/背景

- 用户邮箱:wang.berlin.mail@gmail.com(与本课程内容基本无关,仅背景信息)
- 项目是本地 demo,单机运行,不涉及分布式集群部署,教学中提到"大厂真实做法"时会区分"这个规模该不该现在做"，避免过度设计
- Git 仓库当前在 `master` 分支,截至目前对话都没有执行过 git commit(每次都是用户自己在 IDE 里改代码,助手只读文件审查),如果新会话要提交代码,记得遵循"仅在用户明确要求时才 commit"的规则
