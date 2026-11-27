import argparse
import json
import urllib.error
import urllib.request
from pathlib import Path


def request_json(method, base_url, path, body=None, token=None, timeout=10):
    url = base_url.rstrip("/") + path
    headers = {"Content-Type": "application/json"}
    if token:
        headers["Authorization"] = "Bearer " + token
    data = json.dumps(body, ensure_ascii=False).encode("utf-8") if body is not None else None
    request = urllib.request.Request(url, data=data, headers=headers, method=method)
    try:
        with urllib.request.urlopen(request, timeout=timeout) as response:
            return json.loads(response.read().decode("utf-8"))
    except urllib.error.HTTPError as error:
        raw = error.read().decode("utf-8", "replace")
        try:
            return json.loads(raw)
        except json.JSONDecodeError:
            return {"code": error.code, "message": raw, "data": None}
    except Exception as error:
        return {"code": -1, "message": str(error), "data": None}


def record(name, response):
    item = {
        "name": name,
        "ok": response.get("code") == 200,
        "code": response.get("code"),
        "message": response.get("message"),
        "data": response.get("data"),
    }
    print(("PASS " if item["ok"] else "FAIL ") + name)
    return item


def check(name, condition, detail):
    item = {"name": name, "ok": bool(condition), "code": None, "message": detail}
    print(("PASS " if item["ok"] else "FAIL ") + name)
    return item


def login(base_url, username, password, timeout):
    return request_json("POST", base_url, "/api/user/login", {"username": username, "password": password}, timeout=timeout)


def step(results, name, response):
    item = record(name, response)
    results.append(item)
    return item


def main():
    parser = argparse.ArgumentParser(description="SmartCanteen 功能冒烟测试")
    parser.add_argument("--base-url", default="http://127.0.0.1:8080/")
    parser.add_argument("--password", default="123456")
    parser.add_argument("--dish-id", type=int)
    parser.add_argument("--report", default="app/src/test/functional/functional-report.json")
    parser.add_argument("--timeout", type=int, default=10)
    args = parser.parse_args()

    base_url = args.base_url.rstrip("/")
    results = []
    tokens = {}

    for role, username in [("student", "student"), ("rider", "rider1"), ("admin", "admin")]:
        item = step(results, role + "登录", login(base_url, username, args.password, args.timeout))
        if item["ok"] and item["data"].get("token"):
            tokens[role] = item["data"]["token"]

    if "student" not in tokens or "rider" not in tokens or "admin" not in tokens:
        raise SystemExit("登录失败，无法继续执行功能冒烟测试")

    dishes = step(results, "菜品分页", request_json("GET", base_url, "/api/dish/page?pageNum=1&pageSize=10", token=tokens["student"], timeout=args.timeout))
    dish_id = args.dish_id
    if dish_id is None and dishes["ok"] and dishes["data"].get("list"):
        dish_id = dishes["data"]["list"][0]["id"]
    if dish_id is None:
        raise SystemExit("未获取到可用菜品 ID，请用 --dish-id 指定")

    step(results, "菜品详情", request_json("GET", base_url, "/api/dish/" + str(dish_id), token=tokens["student"], timeout=args.timeout))
    step(results, "热销榜", request_json("GET", base_url, "/api/dish/hot?limit=10", token=tokens["student"], timeout=args.timeout))
    step(results, "加入购物车", request_json("POST", base_url, "/api/cart", {"dishId": dish_id, "quantity": 1}, tokens["student"], args.timeout))
    cart = step(results, "购物车列表", request_json("GET", base_url, "/api/cart", token=tokens["student"], timeout=args.timeout))
    cart_item_id = None
    if cart["ok"] and isinstance(cart["data"], list):
        for item in cart["data"]:
            if item.get("dishId") == dish_id:
                cart_item_id = item.get("id")
                break
    if cart_item_id:
        step(results, "修改购物车数量", request_json("PUT", base_url, "/api/cart/" + str(dish_id), {"quantity": 2}, tokens["student"], args.timeout))
        step(results, "删除购物车单项", request_json("DELETE", base_url, "/api/cart/" + str(cart_item_id), token=tokens["student"], timeout=args.timeout))
    else:
        step(results, "清空购物车", request_json("DELETE", base_url, "/api/cart", token=tokens["student"], timeout=args.timeout))

    pickup = step(results, "自取下单", request_json("POST", base_url, "/api/order", {"deliveryType": 0, "items": [{"dishId": dish_id, "quantity": 1}]}, tokens["student"], args.timeout))
    pickup_code = pickup["data"].get("pickupCode") if pickup["ok"] and pickup["data"] else None
    results.append(check("自取单生成取餐码", pickup_code not in (None, ""), str(pickup_code)))

    delivery = step(results, "配送下单", request_json("POST", base_url, "/api/order", {"deliveryType": 1, "deliveryLocation": "图书馆", "items": [{"dishId": dish_id, "quantity": 1}]}, tokens["student"], args.timeout))
    delivery_fee = delivery["data"].get("deliveryFee") if delivery["ok"] and delivery["data"] else None
    results.append(check("配送单跑腿费为2元", str(delivery_fee) in ("2", "2.0", "2.00"), str(delivery_fee)))

    pending = step(results, "抢单大厅", request_json("GET", base_url, "/api/rider/orders/pending", token=tokens["rider"], timeout=args.timeout))
    target_order_id = None
    if delivery["ok"] and delivery["data"].get("orderId"):
        target_order_id = delivery["data"]["orderId"]
    elif pending["ok"] and pending["data"]:
        target_order_id = pending["data"][0].get("id")
    if target_order_id:
        step(results, "配送员抢单", request_json("POST", base_url, "/api/rider/orders/" + str(target_order_id) + "/grab", token=tokens["rider"], timeout=args.timeout))
        step(results, "配送员确认送达", request_json("POST", base_url, "/api/rider/orders/" + str(target_order_id) + "/deliver", token=tokens["rider"], timeout=args.timeout))
    else:
        results.append(check("抢单目标订单", False, "未获取到配送单 ID"))

    step(results, "订单分页", request_json("GET", base_url, "/api/order/page?pageNum=1&pageSize=10", token=tokens["student"], timeout=args.timeout))
    step(results, "钱包信息", request_json("GET", base_url, "/api/wallet", token=tokens["student"], timeout=args.timeout))
    step(results, "管理端配送员列表", request_json("GET", base_url, "/api/admin/rider/list?pageNum=1&pageSize=10", token=tokens["admin"], timeout=args.timeout))

    passed = all(item["ok"] for item in results)
    report = Path(args.report)
    report.parent.mkdir(parents=True, exist_ok=True)
    report.write_text(json.dumps({"baseUrl": base_url, "dishId": dish_id, "passed": passed, "results": results}, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    total = len(results)
    success = sum(1 for item in results if item["ok"])
    print("功能冒烟测试：{}/{} 通过，报告：{}".format(success, total, report))
    if not passed:
        raise SystemExit(1)


if __name__ == "__main__":
    main()
