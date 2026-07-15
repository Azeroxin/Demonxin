package Test;

import java.util.*;

class MenuItem {
    int id;
    String name;
    double price;

    MenuItem(int id, String name, double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }
}

class Order {
    int id;
    String user;
    List<MenuItem> items;
    double total;

    Order(int id, String user, List<MenuItem> items) {
        this.id = id;
        this.user = user;
        this.items = items;
        this.total = items.stream().mapToDouble(i -> i.price).sum();
    }
}

public class TakeawayConsole {
    static List<MenuItem> menu = new ArrayList<>();
    static List<Order> orders = new ArrayList<>();

    public static void main(String[] args) {
        // 初始化菜单
        menu.add(new MenuItem(1, "汉堡", 15.0));
        menu.add(new MenuItem(2, "薯条", 8.0));
        menu.add(new MenuItem(3, "可乐", 5.0));

        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("1. 查看菜单  2. 下单  3. 查看订单  0. 退出");
            int choice = scanner.nextInt();
            scanner.nextLine(); // 吸收换行

            if (choice == 1) {
                System.out.println("菜单：");
                for (MenuItem item : menu) {
                    System.out.println(item.id + ". " + item.name + " - ￥" + item.price);
                }
            } else if (choice == 2) {
                System.out.print("请输入用户名：");
                String user = scanner.nextLine();
                List<MenuItem> orderItems = new ArrayList<>();
                while (true) {
                    System.out.print("请输入菜品编号（0结束）：");
                    int itemId = scanner.nextInt();
                    if (itemId == 0) break;
                    Optional<MenuItem> item = menu.stream().filter(m -> m.id == itemId).findFirst();
                    if (item.isPresent()) {
                        orderItems.add(item.get());
                        System.out.println("已添加：" + item.get().name);
                    } else {
                        System.out.println("菜品不存在！");
                    }
                }
                if (!orderItems.isEmpty()) {
                    Order order = new Order(orders.size() + 1, user, orderItems);
                    orders.add(order);
                    System.out.println("下单成功，订单号：" + order.id + "，总价：￥" + order.total);
                } else {
                    System.out.println("未选择任何菜品，订单未创建。");
                }
                scanner.nextLine(); // 吸收换行
            } else if (choice == 3) {
                for (Order order : orders) {
                    System.out.print("订单号: " + order.id + ", 用户: " + order.user + ", 菜品: ");
                    for (MenuItem item : order.items) {
                        System.out.print(item.name + " ");
                    }
                    System.out.println(", 总价: ￥" + order.total);
                }
            } else if (choice == 0) {
                break;
            }
        }
        scanner.close();
    }
}
