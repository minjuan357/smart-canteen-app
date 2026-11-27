# 并发压测脚本

`rider_concurrency_stress.py` 使用 Python 标准库实现，无需安装第三方依赖。运行前需先启动 Spring Boot 后端，并导入演示数据。

## 并发抢单

```bash
python app/src/test/scripts/rider_concurrency_stress.py --base-url http://127.0.0.1:8080/ grab --users 20 --usernames rider1 --password 123456 --report app/src/test/reports/grab-report.json
```

不传 `--order-id` 时会自动从抢单大厅取第一个待分配配送单。断言：同一配送单只能有 1 人抢单成功。

## 并发下单防超卖

```bash
python app/src/test/scripts/rider_concurrency_stress.py --base-url http://127.0.0.1:8080/ stock --dish-id 1 --users 20 --usernames student --password 123456 --report app/src/test/reports/stock-report.json
```

会自动读取菜品 `isLimited` 与 `dailyStock`。断言：成功下单数不超过初始库存；不限量菜品只输出统计，不做上限断言。

## 多账号

`--usernames` 支持逗号分隔，例如 `rider1,rider2`，脚本会循环使用这些账号的 token 发起请求。
