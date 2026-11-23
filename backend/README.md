# 后端适配补丁

本目录保存 SmartCanteen Spring Boot 后端为移动端提供的适配补丁。现有后端仍是独立服务，本目录不重复搭建完整工程，只保存可合入原工程的配置文件与脚本。

## CORS 配置

`src/main/java/com/smartcanteen/config/CorsConfig.java` 提供全局 `CorsConfigurationSource`。

使用时将文件复制到原后端工程，并确认 Spring Security 配置启用了 CORS：

```java
http.cors(cors -> cors.configurationSource(corsConfigurationSource()));
```

可通过 `application.yml` 覆盖允许的来源：

```yaml
app:
  cors:
    allowed-origins: http://localhost:5173,http://127.0.0.1:5173,http://10.0.2.2
```

若原后端包名不是 `com.smartcanteen.config`，复制时同步修改 `package` 声明。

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
- `DB_URL`、`DB_USERNAME`、`DB_PASSWORD`、`REDIS_HOST` 等环境变量：避免把数据库密码写入仓库。

Android 模拟器保持 `http://10.0.2.2:8080/`；真机改为电脑的局域网 IP，例如 `http://192.168.1.20:8080/`。

## SQL 演示数据

根目录 `sql/demo_data.sql` 提供四端演示数据，包括：

- 学生、商家、管理员、校园配送员四类账号；
- 食堂、档口、分类和 4 道演示菜品；
- 待抢单配送单、已完成配送单和自取单；
- 2 元跑腿费担保交易与配送员流水 `type=4`；
- 优惠券与钱包记录。

导入方式：

```bash
mysql -u root -p smart_canteen < sql/demo_data.sql
```

演示账号用户名为 `demo_student`、`demo_merchant`、`demo_admin`、`demo_rider`，密码为 `123456`。若原后端使用不同的密码编码器或表名字段，请以原工程为准调整脚本后再导入。
