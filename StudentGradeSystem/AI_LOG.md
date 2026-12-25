# AI 协作记录（AI_LOG）

记录课程设计中使用 AI 协助的情况：时间、工具、目的、提示要点、采纳/不采纳及理由。

## 1. 使用声明

- 使用工具：DeepSeek（对话式编程助手）。
- 使用范围：**仅代码实现阶段**（后端 Servlet / JDBC 数据访问 / 业务校验 / 前端页面脚本）。
- 未使用范围：需求规格说明书、架构设计说明书、ADR、数据库设计说明书、接口清单、测试用例与测试报告均由本人编写与核对，未使用 AI 生成。
- 责任界定：AI 给出的代码与建议逐条人工审阅后决定采纳或改写；最终代码由本人负责，功能行为以 [测试报告](docs/测试/测试报告.md) 中实际执行结果为准。

> 时间取自对应源文件的最后写入时间（2026-12-23），用于和提交记录对账；如实际提交时间不同，以 `git log` 为准微调。

## 2. 逐条记录

### AI-01 登录、会话与角色拦截

- 时间：2026-12-23 14:26（AuthFilter、LoginServlet 写入时间 14:26—14:31）
- 目的：教师/学生两种角色的登录与访问控制
- 提示要点：说明 Tomcat 9 + Servlet 4.0、密码不能明文入库；询问如何统一拦截未登录与跨角色访问
- 采纳：`HttpSession` 保存账号、`AuthFilter` 按路径前缀统一判权（接口 401/403、页面 302）、`PasswordUtil` 做 SHA-256 摘要、会话 30 分钟超时
- 改写/未采纳：AI 建议用 JWT，需自行实现签名、过期与注销黑名单，"退出即失效"反而更难保证，未采纳；AI 初版在 JSP 里逐页判断角色，改为过滤器集中判定
- 对应代码：[AuthFilter.java](src/main/java/com/javaee/grade/web/AuthFilter.java)、[LoginServlet.java](src/main/java/com/javaee/grade/web/LoginServlet.java)

### AI-02 学生名单联表查询

- 时间：2026-12-23 14:25
- 目的：一次取回"学生 + 各科成绩"，支持学号/姓名片段查询
- 提示要点：三张表结构、需要模糊查询并带出成绩、没录成绩的学生也要出现
- 采纳：`student LEFT JOIN score` 一次取数，结果集用 `LinkedHashMap` 按学号聚合；`ORDER BY s.id, sc.subject` 保证顺序稳定
- 改写/未采纳：AI 给的"先查学生再逐个查成绩"存在 N+1，未采纳；AI 初版用 `INNER JOIN` 会漏掉无成绩学生，改为左连接
- 对应代码：[StudentDao.java](src/main/java/com/javaee/grade/dao/StudentDao.java) 76—119 行

### AI-03 成绩录入的事务写法

- 时间：2026-12-23 14:25
- 目的：同一学生反复提交、每次只改部分科目，失败不能留半套数据
- 提示要点：MySQL 下如何做"存在即更新"、两张表如何保持一致
- 采纳：`INSERT ... ON DUPLICATE KEY UPDATE` 写 `student` 与 `score`，`setAutoCommit(false)` 包住两张表，`addBatch/executeBatch` 批量写成绩，异常 `rollback()`
- 改写/未采纳：AI 同时给出"先删后插"（会误删未提交科目）与"先查再分支写"（多一次往返、并发仍冲突），均未采纳，理由记入 [ADR-004](docs/设计/ADR.md)
- 对应代码：[StudentDao.java](src/main/java/com/javaee/grade/dao/StudentDao.java) 76—119 行、[GradeService.java](src/main/java/com/javaee/grade/service/GradeService.java) 40—87 行

### AI-04 录入参数校验

- 时间：2026-12-23 14:25
- 目的：成绩范围、必填、长度校验，提示语可直接展示
- 提示要点：成绩 0~100、学号/姓名/班级长度上限、新增必须带姓名、错误提示要能给学生看
- 采纳：校验集中在 `GradeService#save`，抛 `IllegalArgumentException` 由控制器统一转 400
- 改写/未采纳：AI 初版只判断 `<0` 与 `>100`，本人补充非数字与 `NaN`/`Infinity` 分支；AI 建议在前端用正则拦截即可，服务端仍保留完整校验，未采纳"只靠前端"
- 对应代码：[GradeService.java](src/main/java/com/javaee/grade/service/GradeService.java) 44—83 行

### AI-05 班级统计与个人排名

- 时间：2026-12-23 14:25（统计逻辑）；14:31（学生端排名返回）
- 目的：各科平均分、及格人数/率、全班汇总，以及学生本人总分排名
- 提示要点：单班级三科数据量、需要页面与接口口径一致、排名同分如何处理
- 采纳：`GradeService#computeStats` 与 `StudentServlet#rankOf` 在内存聚合，及格线用常量 `PASS_LINE = 60`；排名 = 1 + 总分高于我的人数（同分并列）
- 改写/未采纳：AI 建议在 SQL 里写多组聚合语句，教师端/学生端口径容易分叉，未采纳（ADR-005）
- 对应代码：[GradeService.java](src/main/java/com/javaee/grade/service/GradeService.java)、[StudentServlet.java](src/main/java/com/javaee/grade/web/StudentServlet.java)

### AI-06 学生端数据边界

- 时间：2026-12-23 14:31
- 目的：保证学生只能查到本人成绩
- 提示要点：如何避免改请求参数查别人
- 采纳：学号只从 `HttpSession` 取，接口不接收 `studentId`；班级维度只返回平均分与及格率
- 改写/未采纳：AI 建议"接收学号再校验是否等于会话学号"，仍留了篡改入口，未采纳，直接去掉参数更彻底
- 对应代码：[StudentServlet.java](src/main/java/com/javaee/grade/web/StudentServlet.java) 32—44 行

### AI-07 前端页面与交互

- 时间：2026-12-23 14:27（common.js、登录逻辑）；15:00（teacher/student 页面）
- 目的：登录、名单搜索、成绩表单、统计卡片四个页面
- 提示要点：无前端构建链、只需 fetch 调用 JSON 接口、需要输入提示与结果渲染
- 采纳：原生 `fetch` 封装 `apiGet/apiPost`、`escapeHtml` 统一转义、表单提交前做 0~100 提示校验
- 改写/未采纳：AI 建议用 Vue + Element，需 Node 构建链、产物集成进 war 变复杂，未采纳（ADR-001）
- 对应代码：[teacher.html](src/main/webapp/teacher.html)、[teacher.js](src/main/webapp/js/teacher.js)、[common.js](src/main/webapp/js/common.js)

### AI-08 数据库配置与凭据管理

- 时间：2026-12-23 14:25
- 目的：连接参数从哪来、密码如何不进入版本库
- 提示要点：本机开发与部署环境读取方式不同，缺失配置要尽快失败
- 采纳：`DBUtil` 优先读 `db.properties`，其次读 `DB_URL`/`DB_USERNAME`/`DB_PASSWORD` 环境变量；只提交 `db.properties.example`，真实配置写入 `.gitignore`
- 改写/未采纳：AI 建议把连接串写成 `DBUtil` 常量，会导致密码进版本库，未采纳（缺陷 D-06）
- 对应代码：[DBUtil.java](src/main/java/com/javaee/grade/util/DBUtil.java)、[db.properties.example](src/main/resources/db.properties.example)

### AI-09 异常与错误码收敛

- 时间：2026-12-23 14:25
- 目的：数据库异常不把堆栈暴露给前端，前端能区分 400/401/403/500
- 提示要点：`SQLException` 如何包装、错误响应格式统一
- 采纳：`DataAccessException` 包装底层异常，Servlet 统一返回中文提示并 `log()` 记录堆栈；`BaseServlet#fail` 统一错误体
- 改写/未采纳：AI 初版把 `e.getMessage()` 直接回传，会泄露表名，未采纳
- 对应代码：[DataAccessException.java](src/main/java/com/javaee/grade/dao/DataAccessException.java)、[BaseServlet.java](src/main/java/com/javaee/grade/web/BaseServlet.java)

### AI-10 JSON 输出与转义

- 时间：2026-12-23 14:25
- 目的：不引入 JSON 库的前提下，手写响应并保证转义正确
- 提示要点：姓名可能含引号/反斜杠、需要统一的学生与统计片段拼装
- 采纳：`Json#esc` 处理 `"`、`\`、换行、制表符与 `\u00xx`；`JsonView` 统一拼装响应
- 改写/未采纳：AI 初版只转义双引号，含反斜杠的姓名会破坏 JSON，本人补齐其余分支
- 对应代码：[Json.java](src/main/java/com/javaee/grade/util/Json.java) 14—45 行、[JsonView.java](src/main/java/com/javaee/grade/web/JsonView.java)

## 3. 不采纳建议汇总

| 建议 | 不采纳原因 | 记录 |
| --- | --- | --- |
| 改用 Spring Boot + MyBatis | 会隐藏分层与 SQL，答辩无法逐层说明；依赖与配置量超出课程范围 | AI-02、AI-03 |
| 认证改用 JWT | 需自行实现签名、过期与注销黑名单，"退出即失效"更难保证 | AI-01 |
| 名单查询先查学生再逐个查成绩 | N+1 查询，实现更啰嗦且易漏成绩 | AI-02 |
| 成绩保存先删后插 / 逐科目自动提交 | 前者误删未提交科目，后者失败留半套数据 | AI-03 |
| 学生接口接收 studentId 再校验 | 参数可被篡改，校验逻辑一旦疏漏即越权 | AI-06 |
| 前端引入 Vue + Element | 需要 Node 构建链，war 部署变复杂 | AI-07 |
| 数据库连接参数写成代码常量 | 密码会进入版本库 | AI-08 |
| 只靠前端校验成绩范围 | 绕过前端直接调接口即可写入非法值 | AI-04 |

## 4. 与代码提交的对应关系

| 记录 | 功能 | 涉及文件 | 建议提交信息 |
| --- | --- | --- | --- |
| AI-01 | 登录、会话与角色拦截 | AuthFilter、LoginServlet、PasswordUtil | `feat: 认证 登录会话与角色过滤器` |
| AI-02 | 名单联表查询 | StudentDao#findAll | `feat: 成绩 学生名单联表查询` |
| AI-03 | 成绩保存事务 | StudentDao#save、GradeService#save | `feat: 成绩 事务化录入与更新` |
| AI-04 | 录入校验 | GradeService#save | `feat: 成绩 录入参数校验` |
| AI-05 | 统计与排名 | GradeService、StudentServlet | `feat: 统计 各科统计与个人排名` |
| AI-06 | 学生端数据边界 | StudentServlet | `feat: 学生端 仅查询本人成绩` |
| AI-07 | 前端页面 | teacher/student/login + js | `feat: 前端 教师工作台与学生成绩单` |
| AI-08 | 配置与凭据 | DBUtil、db.properties.example | `chore: 配置 数据库连接模板与环境变量` |
| AI-09 | 异常与错误码 | DataAccessException、BaseServlet | `refactor: 异常 统一错误码与日志` |
| AI-10 | JSON 输出 | Json、JsonView | `feat: 输出 JSON 转义与统一响应` |

## 5. 分支与提交计划

本机当前未安装 Git，以下分支与 PR 记录**待执行后填写**，执行时按功能拆分提交，不合并成一次"课程设计作业"。

| 分支 | 用途 | 对应记录 | 状态 |
| --- | --- | --- | --- |
| `main` | 可运行主干 | — | 待建立 |
| `dev` | 集成分支 | — | 待建立 |
| `dev-login` | 中期演示最小闭环：AuthFilter → LoginServlet → AccountDao → login.html | AI-01、AI-08 | 待执行 |
| `feature/score-entry` | 成绩录入与事务 | AI-03、AI-04 | 待执行 |
| `feature/stats` | 统计与学生成绩单 | AI-05、AI-06 | 待执行 |
| `docs-polish` | 文档修订（用例、架构图、字段说明） | — | 待执行 |

提交信息示例：`feat: 认证 添加 AuthFilter 基础结构`、`fix: 需求文档 修正仓库命名年份`、`docs: 数据库设计 补全 created_at 字段说明`。
