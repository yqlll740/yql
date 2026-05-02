# 智能排班系统

该项目为“竢实扬华队-【A33】智能排班系统【慧博云通】”的项目源码，采用前后端分离架构，面向门店/门岗等场景进行排班计算、展示与保存。

## 项目概览
系统以门店维度进行排班：输入门店规则与客流预测，结合员工偏好与工时约束，生成日/周排班表，并支持按员工/岗位分组查看与编辑保存。

核心能力包括：
- 周排班计算与展示（按门店、按员工/岗位分组）
- 日排班展示（支持按员工/岗位过滤）
- 工时统计（按员工汇总周总工时）
- 排班结果保存与落盘（按周保存到 Results/Week）

## 技术栈
- 后端：Spring Boot 2.6.3，MyBatis-Plus，MySQL，Druid，Swagger (Springfox 2.9.2)
- 前端：Vue 2.x，Vue CLI
- 构建：Maven，Node.js + npm

## 目录结构
```
.
├─ springboot/         后端服务
│  ├─ src/             业务代码
│  └─ Results/         排班结果输出样例
└─ vue/                前端工程
```

## 业务流程与计算逻辑
1. 读取门店规则（默认规则 + 门店规则覆盖）。
2. 读取门店每日客流预测，并按时间段处理成可计算的时段序列。
3. 生成班次：
   - 依据开店/关店规则自动扩展班次
   - 根据客流、秩序、最少人数规则动态调整班次数量
   - 保证班次时长不少于 2 小时
4. 为班次分配员工：
   - 依据员工偏好（工作日/工作时间/班次时长）打分
   - 依据工时约束（单日不超 8 小时、单周不超 40 小时、连续工作不超 4 小时）筛选
5. 局部策略优化，尝试调班修正
6. 生成周表与日表返回，并可保存为结果文件。

## 规则与偏好说明
规则由数据库表维护（默认规则 + 门店规则覆盖）：
- 开店规则：开店前准备时长、按门店面积计算当值人数
- 关店规则：关店后值班时长、最少人数、按门店面积计算当值人数
- 客流规则：每 X 客流安排 1 名员工
- 秩序规则：客流达到阈值增加维护秩序人数
- 最少规则：最少在岗人数

员工偏好支持：
- 工作日偏好
- 工作时间偏好
- 班次时长偏好

## 关键模块
后端：
- 控制器层
  - 排班展示：DisplayController
  - 排班保存：SaveController
  - 账号登录：UserController
- 服务层
  - Display：排班生成、周/日表构造、按员工过滤、工时统计
  - Save：周排班表保存至 Results/Week
  - User：账号校验与角色返回

前端：
- 组件：calendar、calendar2、daydatepicker、weekdatepicker、login、global
- 用于周/日排班展示与筛选、登录与基础交互

## API 说明
基础地址：`http://localhost:8080`

登录：
- POST /api/accounts
  - body: { account, password }
  - 返回：administrators | wokers | error!

排班展示：
- GET /api/week-schedules
  - 参数：sid, day
  - 说明：按周返回排班表（含 show 字段）
- GET /api/week-grouped-schedules
  - 参数：sid, day, name
  - 说明：按周 + 员工/岗位过滤
- GET /api/day-schedules
  - 参数：sid, day
  - 说明：按日返回排班表
- GET /api/day-grouped-schedules
  - 参数：sid, day, name
  - 说明：按日 + 员工/岗位过滤
- GET /api/work-times
  - 参数：sid, day
  - 说明：返回员工周工时统计

排班保存：
- POST /api/week-schedules
  - body: { columnList, DataTable, secretKey, day, sid }
  - 说明：保存周排班表，secretKey 正确才允许保存

## 结果文件
排班结果保存在：
- springboot/Results/Week/{sid}{year}{week}.txt


## 后端启动
1. 进入后端目录：
   ```
   cd springboot
   ```
2. 配置数据库连接：
   修改 springboot/src/main/resources/application.properties 中以下项：
   - spring.datasource.url
   - spring.datasource.username
   - spring.datasource.password
3. 启动服务：
   ```
   mvn spring-boot:run
   ```

启动后默认监听 `http://localhost:8080`。

### Swagger 文档
Springfox 2.9.2 默认地址：
```
http://localhost:8080/swagger-ui.html
```

## 前端启动
1. 进入前端目录：
   ```
   cd vue
   ```
2. 安装依赖：
   ```
   npm install
   ```
3. 本地开发：
   ```
   npm run serve
   ```

## 打包构建
- 后端：
  ```
  mvn -f springboot/pom.xml package
  ```
- 前端：
  ```
  npm run build
  ```

## 说明
- 后端输出的排班结果样例位于 springboot/Results/。
- 保存周表需要 secretKey 校验（当前实现为固定值 "123456"）。
- 如需对接实际数据库，请根据业务表结构初始化数据。

## 常见问题
- 启动报数据库连接错误：请检查 MySQL 是否启动、账号密码、端口与库名是否正确。
- Swagger 页面空白：确认后端启动成功，端口与地址一致。
