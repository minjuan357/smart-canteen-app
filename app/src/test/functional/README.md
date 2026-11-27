# 功能测试与兼容性测试

## 功能冒烟测试

启动原 Spring Boot 后端并导入演示数据后执行：

```bash
python app/src/test/functional/functional_smoke_test.py --base-url http://127.0.0.1:8080/ --report app/src/test/functional/functional-report.json
```

脚本按顺序验证：三种角色登录、菜品浏览、购物车增删、自取单取餐码、配送单 2 元跑腿费、抢单与送达、订单分页、钱包信息、管理端配送员列表。

结果写入 `functional-report.json`；任一步失败脚本退出码为 1。

## 截图清单

截图放在 `screenshots/` 目录，建议使用以下文件名：

- `login_student.png`：学生登录成功
- `dish_list.png`：菜品浏览
- `cart_and_order.png`：购物车与下单确认
- `pickup_code.png`：自取单取餐码
- `delivery_fee.png`：配送单跑腿费
- `rider_pending.png`：校园配送员抢单大厅
- `rider_delivered.png`：确认送达与结算
- `wallet.png`：钱包与流水

## 兼容性测试矩阵

见 `compatibility_matrix.md`。真机与模拟器结果需要在实际设备上填写；没有设备时保留“待执行”，不要用虚构结果。
