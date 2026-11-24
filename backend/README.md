# 后端适配补丁

本目录保存 SmartCanteen Spring Boot 后端为移动端提供的适配补丁。现有后端仍是独立服务，本目录不重复搭建完整工程，只保存可合入原工程的配置文件与脚本。

## CORS 配置

`src/main/java/com/canteen/config/CorsConfig.java` 提供全局 `CorsConfigurationSource`，包名已与原工程启动类 `com.canteen.CanteenApplication` 对齐，复制到原工程同名目录即可被组件扫描加载。

原工程使用 Spring Boot 2.7 + Spring Security 5.7，需在 `SecurityConfig` 中启用该配置源：

```java
private final CorsConfigurationSource corsConfigurationSource;

http
    .cors().configurationSource(corsConfigurationSource).and()
    .csrf().disable();
```

可通过 `application.yml` 或 `application-mobile.yml` 覆盖允许的来源：

```yaml
app:
  cors:
    allowed-origins: http://localhost:5173,http://127.0.0.1:5173,http://10.0.2.2
```

## 移动端访问配置

`src/main/resources/application-mobile.yml` 提供移动端联调用的 `mobile` profile。

将文件复制到原后端工程的 `src/main/resources` 后，用以下方式启动：

```bash
java -jar app.jar --spring.profiles.active=mobile
```

关键配置：

- `server.address: 0.0.0.0`：允许模拟器和局域网真机访问；
- `server.port: 8080`：与 Android 端 `AppConfig.BASE_URL` 保持一致；
- `app.cors.allowed-origins`：允许 Web 管理端和 Android 模拟器来源；
- 不覆盖数据库与 Redis 配置，继续使用原 `application.yml` 中的 `canteen` 库配置，避免 profile 把数据库密码覆盖为空。

Android 模拟器保持 `http://10.0.2.2:8080/`；真机改为电脑的局域网 IP，例如 `http://192.168.1.20:8080/`。

## SQL 演示数据

根目录 `sql/demo_data.sql` 是按原 Java 系统 `canteen` 库真实表结构编写的**增量演示补丁**，不执行 `TRUNCATE`，由原系统 `init_data.sql` 提供基础账号、食堂、档口和菜品数据。

执行顺序：

1. `sql/schema.sql`
2. `sql/init_data.sql`
3. `sql/patch_rider.sql`
4. `sql/patch_message_complaint.sql`
5. `sql/patch_enhancements.sql`
6. 本仓库 `sql/demo_data.sql`

导入方式：

```bash
mysql -u root -p canteen < sql/demo_data.sql
```

本补丁补充：

- 学生购物车与一张满减券；
- 1 笔待抢单配送单、1 笔已送达配送单、1 笔自取单；
- 配送单 `pickup_code` 为 `NULL`，自取单取餐码为 `A088`；
- 2 元跑腿费担保交易，送达后生成配送员流水 `type=4`；
- 学生、配送员、管理员的站内消息，以及一条待处理投诉。

演示账号沿用原系统：`admin`、`merchant`、`merchant2`、`student`、`rider1`、`rider2`，密码统一为 `123456`。其中 `rider1` 在岗、`rider2` 停用，可用于管理端配送员状态演示。
