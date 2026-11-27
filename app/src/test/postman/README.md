# Postman 接口集合

`smart-canteen-api.postman_collection.json` 覆盖当前 Android 端契约中的登录、菜品、购物车、订单、钱包、校园配送员端和管理端配送员管理接口。

## 使用方式

1. 启动原 Spring Boot 后端，并导入演示数据。
2. 在 Postman 中 Import 该 JSON 文件。
3. 确认集合变量 `baseUrl`：
   - 本机/网页：`http://127.0.0.1:8080`
   - Android 模拟器：`http://10.0.2.2:8080`
4. 先运行「用户 → 学生登录」或「用户 → 管理员登录」，Test 脚本会自动把 token 写入 `token`。
5. 调用配送员接口前，先运行「用户 → 配送员登录」，Test 脚本会自动写入 `riderToken`。
6. 运行「菜品分页」会自动把第一条菜品 ID 写入 `dishId`；运行「抢单大厅」会自动把第一条待分配单 ID 写入 `orderId`。

## 注意

- 管理端接口需要管理员登录后的 token。
- 配送员接口需要 `rider1` 登录后的 `riderToken`。
- 真实响应结构与后端统一返回体 `Result { code, message, data }` 一致，`code=200` 表示成功。
