# 4A 班级学生成绩管理系统

JavaEE 课程设计仓库。教师登录后可维护班级学生名单、录入与修改成绩、查看各科统计；学生登录后只能查看本人成绩、班级排名与科目对比。

- 题目：学生成绩管理系统（4A 班级）
- 抽题编号：`<待填写，与题目清单一致>`
- 仓库命名：`javaee-cd-2026-24110741021-liuhang`
- 学期：2026—2027 学年第一学期（JavaEE 课程设计）

## 技术栈

| 层次 | 选型 |
| --- | --- |
| 运行环境 | JDK 8、Tomcat 9.x（Servlet 4.0，`javax.servlet` 命名空间） |
| 构建 | Maven 3.9（`war` 打包，`finalName` 为 `StudentGradeSystem`） |
| 数据访问 | 原生 JDBC + `PreparedStatement`，不使用 ORM 框架 |
| 数据库 | MySQL 8.0（InnoDB、utf8mb4） |
| 前端 | 原生 HTML + CSS + 浏览器原生 `fetch`，无前端框架 |
| 依赖 | 仅 `javax.servlet-api`（provided）与 `mysql-connector-j` |

技术选型理由与放弃的备选方案见 [docs/设计/ADR.md](docs/设计/ADR.md)。

## 运行步骤

前置条件：JDK 8、Maven 3.9、MySQL 8.0、Tomcat 9.x 已安装并可用。

1. 建库并初始化数据（两条命令顺序执行，`db/schema.sql` 会重建表，重复执行会清空数据）：

   ```bash
   mysql -uroot -p < db/schema.sql
   mysql -uroot -p < db/data.sql
   ```

2. 配置数据库连接：把 `src/main/resources/db.properties.example` 复制为同目录下的 `db.properties`，填写本机 MySQL 账号密码。

   ```properties
   DB_URL=jdbc:mysql://localhost:3306/student_grade_system?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
   DB_USERNAME=root
   DB_PASSWORD=你的密码
   ```

   `db.properties` 已列入 `.gitignore`，不会进入仓库；也可改用环境变量 `DB_URL`、`DB_USERNAME`、`DB_PASSWORD`。

3. 打包：

   ```bash
   mvn clean package
   ```

4. 部署与访问：把 `target/StudentGradeSystem.war` 复制到 Tomcat 9 的 `webapps/` 目录，启动 Tomcat，浏览器访问 <http://localhost:8080/StudentGradeSystem/>。

5. 登录账号（初始化脚本内置）：

   | 角色 | 账号 | 密码 |
   | --- | --- | --- |
   | 教师 | `teacher` | `123456` |
   | 学生 | `A001` ~ `A005` | `123456` |

## 目录说明

```text
.
├── README.md                    题目、技术栈、运行步骤、目录说明、AI 使用声明
├── AI_LOG.md                    AI 协作记录（时间、工具、目的、采纳与否及理由）
├── pom.xml                      Maven 构建配置
├── db/
│   ├── schema.sql               建库脚本：数据库 + student / score / account 三张表
│   └── data.sql                 初始化数据：5 名学生、15 条成绩、6 个账号
├── docs/
│   ├── 需求/需求规格说明书.md     用例图、用例描述、功能与非功能清单、验收标准
│   ├── 设计/架构设计说明书.md     分层图、模块图、部署图、关键流程
│   ├── 设计/ADR.md              架构决策记录（含放弃的备选方案）
│   ├── 设计/数据库设计说明书.md   ER 图、表结构、约束与索引
│   ├── 设计/接口清单.md          接口、入参、出参、错误码、鉴权
│   ├── 测试/测试用例集.md        正常路径与异常路径用例
│   ├── 测试/测试报告.md          执行环境、执行结果、未执行项说明
│   └── 测试/缺陷记录与回归.md    缺陷、影响、处理状态与回归结论
└── src/main/
    ├── java/com/javaee/grade/
    │   ├── web/                 控制器层：Servlet、Filter、统一 JSON 输出
    │   ├── service/             业务层：成绩录入校验、统计、登录校验
    │   ├── dao/                 数据访问层：JDBC 与 SQL
    │   ├── model/               领域模型：Student、Account、统计对象
    │   └── util/                JDBC 连接、JSON 转义、密码摘要
    ├── resources/               db.properties.example（连接模板）
    └── webapp/                  页面与前端脚本：index / login / teacher / student
```

## 接口一览

| 方法 | 路径 | 说明 | 鉴权 |
| --- | --- | --- | --- |
| GET | `/api/me` | 当前登录状态 | 公开 |
| POST | `/api/login` | 登录 | 公开 |
| POST | `/api/logout` | 退出登录 | 公开（无会话时幂等返回） |
| GET | `/api/teacher/students?keyword=` | 学生名单，按学号/姓名模糊查询 | 教师 |
| GET | `/api/teacher/stats` | 各科平均分、及格率与全班汇总 | 教师 |
| POST | `/api/teacher/score` | 录入或修改成绩 | 教师 |
| GET | `/api/student/profile` | 本人成绩、班级统计与排名 | 学生 |

请求参数、响应示例与错误码见 [docs/设计/接口清单.md](docs/设计/接口清单.md)。

## 开发过程规范

- 分支模型：`main` 为可运行主干，`dev` 为集成分支，`feature/功能名` 为功能分支；功能通过 Pull Request 合入 `dev`，节点验收后由 `dev` 合入 `main`。
- 提交信息：`类型: 范围 说明`，类型取 `feat`、`fix`、`refactor`、`docs`、`test`、`chore` 之一，说明写清做了什么、为什么。示例：`fix: 需求文档 修正仓库命名年份为 2026`、`docs: 需求 补全 UC-01 登录用例流程`、`feat: 成绩 事务化录入与更新`。
- 提交节奏：每周有效提交不少于 3 次，单次提交只做一件事。
- 文档修订走独立分支：`docs-polish`（或 `docs/修改点`），通过 Pull Request 合入 `dev`，再由 `dev` 合入 `main`，便于评审追踪文档变更范围。
- 里程碑标签：`v0.1` 需求冻结、`v0.2` 架构评审通过、`v0.5` 功能联调通过、`v1.0` 验收通过。

## 文档索引

- 需求：[需求规格说明书](docs/需求/需求规格说明书.md)
- 设计：[架构设计说明书](docs/设计/架构设计说明书.md) ・ [ADR](docs/设计/ADR.md) ・ [数据库设计说明书](docs/设计/数据库设计说明书.md) ・ [接口清单](docs/设计/接口清单.md)
- 测试：[测试用例集](docs/测试/测试用例集.md) ・ [测试报告](docs/测试/测试报告.md) ・ [缺陷记录与回归](docs/测试/缺陷记录与回归.md)

## AI 工具使用声明

本仓库仅在**代码实现阶段**使用 AI 编程助手 DeepSeek 协助（后端接口、JDBC 数据访问、业务校验、前端页面脚本），需求、设计、测试各类文档由本人编写与核对，未使用 AI 生成。

AI 给出的代码与建议均经人工审阅后决定采纳或改写，最终代码由本人负责；逐条记录（时间、工具、目的、提示要点、采纳/不采纳及理由）见 [AI_LOG.md](AI_LOG.md)。[测试报告](docs/测试/测试报告.md) 中的执行记录均为实际运行结果。

## 已知限制

- 统计与排名在应用层内存计算，适合单班级规模数据，不做分页。
- 登录未做失败次数限制与验证码，属于课程范围内的已知缺口，记录见 [缺陷记录与回归](docs/测试/缺陷记录与回归.md)。
- 姓名、班级以首次录入为准，后续录入成绩不会修改姓名（设计取舍，见 ADR-004）。
