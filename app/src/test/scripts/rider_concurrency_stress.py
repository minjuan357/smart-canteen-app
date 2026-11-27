import argparse
import json
import threading
import urllib.error
import urllib.request
from collections import Counter
from concurrent.futures import ThreadPoolExecutor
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
            return {"code": error.code, "message": raw}
    except Exception as error:
        return {"code": -1, "message": str(error)}


def login(base_url, username, password, timeout):
    result = request_json("POST", base_url, "/api/user/login", {"username": username, "password": password}, timeout=timeout)
    if result.get("code") != 200 or not result.get("data", {}).get("token"):
        raise RuntimeError(f"登录失败 {username}: {result.get('message')} (code={result.get('code')})")
    return result["data"]["token"]


def login_all(base_url, usernames, password, timeout):
    return [login(base_url, name, password, timeout) for name in usernames]


def pending_orders(base_url, token, timeout):
    result = request_json("GET", base_url, "/api/rider/orders/pending", token=token, timeout=timeout)
    if result.get("code") != 200:
        raise RuntimeError(f"查询抢单大厅失败: {result.get('message')} (code={result.get('code')})")
    return result.get("data") or []


def dish_detail(base_url, token, dish_id, timeout):
    result = request_json("GET", base_url, f"/api/dish/{dish_id}", token=token, timeout=timeout)
    if result.get("code") != 200:
        raise RuntimeError(f"查询菜品失败: {result.get('message')} (code={result.get('code')})")
    return result.get("data") or {}


def grab_once(base_url, token, order_id, timeout):
    return request_json("POST", base_url, f"/api/rider/orders/{order_id}/grab", token=token, timeout=timeout)


def order_once(base_url, token, dish_id, quantity, timeout):
    body = {
        "deliveryType": 0,
        "items": [{"dishId": dish_id, "quantity": quantity}],
    }
    return request_json("POST", base_url, "/api/order", body, token, timeout)


def run_concurrent(workers):
    barrier = threading.Barrier(len(workers))

    def wrapped(index, work):
        try:
            barrier.wait(timeout=30)
            return work(index)
        except Exception as error:
            return {"code": -1, "message": str(error)}

    with ThreadPoolExecutor(max_workers=len(workers)) as executor:
        return list(executor.map(lambda pair: wrapped(*pair), enumerate(workers)))


def summarize(results):
    successes = sum(1 for item in results if item.get("code") == 200)
    failures = len(results) - successes
    messages = Counter(str(item.get("message")) for item in results if item.get("code") != 200)
    print(f"总请求={len(results)} 成功={successes} 失败={failures}")
    for message, count in messages.most_common(5):
        print(f"  {count} x {message}")
    return successes


def write_report(path, payload):
    if not path:
        return
    report = Path(path)
    report.parent.mkdir(parents=True, exist_ok=True)
    report.write_text(json.dumps(payload, ensure_ascii=False, indent=2), encoding="utf-8")
    print(f"报告已写入: {report}")


def run_grab(args):
    tokens = login_all(args.base_url, args.usernames, args.password, args.timeout)
    order_id = args.order_id
    if not order_id:
        orders = pending_orders(args.base_url, tokens[0], args.timeout)
        if not orders:
            raise RuntimeError("抢单大厅没有待分配配送单，请先导入演示数据或手动指定 --order-id")
        order_id = orders[0]["id"]
        print(f"自动选择待抢单 orderId={order_id}")

    workers = [
        lambda index, token=tokens[i % len(tokens)]: grab_once(args.base_url, token, order_id, args.timeout)
        for i in range(args.users)
    ]
    results = run_concurrent(workers)
    successes = summarize(results)
    write_report(args.report, {"mode": "grab", "orderId": order_id, "users": args.users, "results": results})
    if successes != 1:
        raise SystemExit(f"断言失败：同一配送单应只有 1 人抢单成功，实际 {successes} 人")
    print("通过：并发抢单未超卖，只有 1 人成功")


def run_stock(args):
    tokens = login_all(args.base_url, args.usernames, args.password, args.timeout)
    expected = args.expected
    if expected is None:
        dish = dish_detail(args.base_url, tokens[0], args.dish_id, args.timeout)
        limited = dish.get("isLimited")
        stock = dish.get("dailyStock")
        if limited == 1 and isinstance(stock, int) and stock > 0:
            expected = stock
            print(f"自动读取库存：dishId={args.dish_id} dailyStock={expected}")
        else:
            print(f"菜品不限量或库存为 0，跳过上限断言：isLimited={limited} dailyStock={stock}")

    workers = [
        lambda index, token=tokens[i % len(tokens)]: order_once(args.base_url, token, args.dish_id, args.quantity, args.timeout)
        for i in range(args.users)
    ]
    results = run_concurrent(workers)
    successes = summarize(results)
    write_report(args.report, {"mode": "stock", "dishId": args.dish_id, "users": args.users, "expected": expected, "results": results})
    if expected is not None and successes > expected:
        raise SystemExit(f"断言失败：成功下单 {successes} 单，超过初始库存 {expected}")
    print("通过：并发下单未超卖" if expected is not None else "完成：未限量菜无库存上限断言")


def parse_args():
    parser = argparse.ArgumentParser(description="校园食堂并发抢单 / 防超卖压测脚本")
    parser.add_argument("--base-url", default="http://127.0.0.1:8080/")
    parser.add_argument("--timeout", type=int, default=10)
    parser.add_argument("--report", default="")
    subparsers = parser.add_subparsers(dest="mode")

    grab = subparsers.add_parser("grab", help="并发抢同一配送单，断言只有 1 人成功")
    grab.add_argument("--users", type=int, default=20)
    grab.add_argument("--usernames", default="rider1")
    grab.add_argument("--password", default="123456")
    grab.add_argument("--order-id", type=int)
    grab.set_defaults(func=run_grab)

    stock = subparsers.add_parser("stock", help="并发下单同一限量菜，断言成功数不超过库存")
    stock.add_argument("--users", type=int, default=20)
    stock.add_argument("--usernames", default="student")
    stock.add_argument("--password", default="123456")
    stock.add_argument("--dish-id", type=int, required=True)
    stock.add_argument("--quantity", type=int, default=1)
    stock.add_argument("--expected", type=int)
    stock.set_defaults(func=run_stock)

    args = parser.parse_args()
    if not args.mode:
        parser.error("必须指定模式：grab 或 stock")
    args.usernames = [name.strip() for name in args.usernames.split(",") if name.strip()]
    if not args.usernames:
        parser.error("--usernames 不能为空")
    if args.users < 2:
        parser.error("--users 至少为 2 才能形成并发")
    return args


def main():
    args = parse_args()
    args.func(args)


if __name__ == "__main__":
    main()
