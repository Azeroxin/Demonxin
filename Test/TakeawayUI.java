package Test;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.ArrayList;

class MenuItem {
    int id;
    String name;
    double price;
    MenuItem(int id, String name, double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }
    public String toString() {
        return id + ". " + name + " - ￥" + price;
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
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("订单号: ").append(id).append(", 用户: ").append(user).append(", 菜品: ");
        for (MenuItem item : items) {
            sb.append(item.name).append(" ");
        }
        sb.append(", 总价: ￥").append(total);
        return sb.toString();
    }
}

public class TakeawayUI extends JFrame {
    static java.util.List<MenuItem> menu = new ArrayList<>();
    static java.util.List<Order> orders = new ArrayList<>();
    static int orderId = 1;

    JList<MenuItem> menuList;
    DefaultListModel<MenuItem> menuModel;
    JTextField userField;
    JTextArea orderArea;

    public TakeawayUI() {
        setTitle("外卖点餐平台");
        setSize(500, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // 菜单区
        menuModel = new DefaultListModel<>();
        for (MenuItem item : menu) menuModel.addElement(item);
        menuList = new JList<>(menuModel);
        menuList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        JScrollPane menuScroll = new JScrollPane(menuList);

        // 下单区
        JPanel orderPanel = new JPanel();
        orderPanel.setLayout(new FlowLayout());
        orderPanel.add(new JLabel("用户名:"));
        userField = new JTextField(10);
        orderPanel.add(userField);
        JButton orderBtn = new JButton("下单");
        orderPanel.add(orderBtn);

        // 订单显示区
        orderArea = new JTextArea(10, 40);
        orderArea.setEditable(false);
        JScrollPane orderScroll = new JScrollPane(orderArea);
        JButton showOrdersBtn = new JButton("查看订单");

        // 布局
        add(menuScroll, BorderLayout.WEST);
        add(orderPanel, BorderLayout.NORTH);
        add(orderScroll, BorderLayout.CENTER);
        add(showOrdersBtn, BorderLayout.SOUTH);

        // 下单事件
        orderBtn.addActionListener(e -> {
            String user = userField.getText().trim();
            List<MenuItem> selected = menuList.getSelectedValuesList();
            if (user.isEmpty() || selected.isEmpty()) {
                JOptionPane.showMessageDialog(this, "请输入用户名并选择菜品！");
                return;
            }
            Order order = new Order(orderId++, user, selected);
            orders.add(order);
            JOptionPane.showMessageDialog(this, "下单成功！订单号：" + order.id + " 总价: ￥" + order.total);
            userField.setText("");
            menuList.clearSelection();
        });

        // 查看订单事件
        showOrdersBtn.addActionListener(e -> {
            orderArea.setText("");
            for (Order order : orders) {
                orderArea.append(order.toString() + "\n");
            }
        });
    }

    public static void main(String[] args) {
        // 初始化菜单
        menu.add(new MenuItem(1, "汉堡", 15.0));
        menu.add(new MenuItem(2, "薯条", 8.0));
        menu.add(new MenuItem(3, "可乐", 5.0));
        SwingUtilities.invokeLater(() -> new TakeawayUI().setVisible(true));
    }
}
