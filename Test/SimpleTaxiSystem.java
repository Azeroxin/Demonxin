package Test;
import java.util.*;

class User {
    private int id;
    private String name;
    private String phone;
    
    public User(int id, String name, String phone) {
        this.id = id;
        this.name = name;
        this.phone = phone;
    }
    
    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    
    @Override
    public String toString() {
        return "用户 [ID: " + id + ", 姓名: " + name + ", 电话: " + phone + "]";
    }
}

class Driver {
    private int id;
    private String name;
    private String carNumber;
    private boolean available;
    
    public Driver(int id, String name, String carNumber) {
        this.id = id;
        this.name = name;
        this.carNumber = carNumber;
        this.available = true;
    }
    
    // Getters and Setters
    public int getId() { return id; }
    public String getName() { return name; }
    public String getCarNumber() { return carNumber; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
    
    @Override
    public String toString() {
        return "司机 [ID: " + id + ", 姓名: " + name + ", 车牌号: " + carNumber + 
               ", 状态: " + (available ? "空闲" : "忙碌") + "]";
    }
}

class Order {
    private int id;
    private User user;
    private Driver driver;
    private String pickupLocation;
    private String destination;
    private double price;
    private String status; // 等待接单、已接单、已完成、已取消
    
    public Order(int id, User user, String pickupLocation, String destination) {
        this.id = id;
        this.user = user;
        this.pickupLocation = pickupLocation;
        this.destination = destination;
        this.price = calculatePrice();
        this.status = "等待接单";
    }
    
    private double calculatePrice() {
        // 简单计算：假设每公里10元，距离为起点和终点名称长度之和
        return (pickupLocation.length() + destination.length()) * 2.0;
    }
    
    // Getters and Setters
    public int getId() { return id; }
    public User getUser() { return user; }
    public Driver getDriver() { return driver; }
    public void setDriver(Driver driver) { this.driver = driver; }
    public String getPickupLocation() { return pickupLocation; }
    public String getDestination() { return destination; }
    public double getPrice() { return price; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    @Override
    public String toString() {
        return "订单 [ID: " + id + ", 用户: " + user.getName() + 
               ", 司机: " + (driver != null ? driver.getName() : "未分配") + 
               ", 上车地点: " + pickupLocation + ", 目的地: " + destination + 
               ", 价格: " + price + "元, 状态: " + status + "]";
    }
}

public class SimpleTaxiSystem {
    private static List<User> users = new ArrayList<>();
    private static List<Driver> drivers = new ArrayList<>();
    private static List<Order> orders = new ArrayList<>();
    private static Scanner scanner = new Scanner(System.in);
    
    public static void main(String[] args) {
        // 初始化一些用户和司机
        initializeData();
        
        boolean running = true;
        while (running) {
            showMainMenu();
            int choice = scanner.nextInt();
            scanner.nextLine(); // 吸收换行符
            
            switch (choice) {
                case 1:
                    userLogin();
                    break;
                case 2:
                    driverLogin();
                    break;
                case 3:
                    adminLogin();
                    break;
                case 0:
                    running = false;
                    System.out.println("感谢使用打车系统，再见！");
                    break;
                default:
                    System.out.println("无效选择，请重新输入！");
            }
        }
        
        scanner.close();
    }
    
    private static void initializeData() {
        // 添加一些默认用户
        users.add(new User(1, "张三", "13800138001"));
        users.add(new User(2, "李四", "13800138002"));
        users.add(new User(3, "王五", "13800138003"));
        
        // 添加一些默认司机
        drivers.add(new Driver(101, "赵师傅", "京A12345"));
        drivers.add(new Driver(102, "钱师傅", "京B67890"));
        drivers.add(new Driver(103, "孙师傅", "京C11223"));
    }
    
    private static void showMainMenu() {
        System.out.println("\n===== 简单打车系统 =====");
        System.out.println("1. 用户登录");
        System.out.println("2. 司机登录");
        System.out.println("3. 管理员登录");
        System.out.println("0. 退出系统");
        System.out.print("请选择: ");
    }
    
    private static void userLogin() {
        System.out.print("请输入用户ID: ");
        int userId = scanner.nextInt();
        scanner.nextLine(); // 吸收换行符
        
        User user = findUserById(userId);
        if (user == null) {
            System.out.println("用户不存在！");
            return;
        }
        
        boolean inUserMode = true;
        while (inUserMode) {
            System.out.println("\n===== 用户模式 - " + user.getName() + " =====");
            System.out.println("1. 叫车");
            System.out.println("2. 查看我的订单");
            System.out.println("0. 返回主菜单");
            System.out.print("请选择: ");
            
            int choice = scanner.nextInt();
            scanner.nextLine(); // 吸收换行符
            
            switch (choice) {
                case 1:
                    createOrder(user);
                    break;
                case 2:
                    viewUserOrders(user);
                    break;
                case 0:
                    inUserMode = false;
                    break;
                default:
                    System.out.println("无效选择，请重新输入！");
            }
        }
    }
    
    private static void driverLogin() {
        System.out.print("请输入司机ID: ");
        int driverId = scanner.nextInt();
        scanner.nextLine(); // 吸收换行符
        
        Driver driver = findDriverById(driverId);
        if (driver == null) {
            System.out.println("司机不存在！");
            return;
        }
        
        boolean inDriverMode = true;
        while (inDriverMode) {
            System.out.println("\n===== 司机模式 - " + driver.getName() + " =====");
            System.out.println("1. 查看待接单");
            System.out.println("2. 接单");
            System.out.println("3. 完成订单");
            System.out.println("0. 返回主菜单");
            System.out.print("请选择: ");
            
            int choice = scanner.nextInt();
            scanner.nextLine(); // 吸收换行符
            
            switch (choice) {
                case 1:
                    viewWaitingOrders();
                    break;
                case 2:
                    acceptOrder(driver);
                    break;
                case 3:
                    completeOrder(driver);
                    break;
                case 0:
                    inDriverMode = false;
                    break;
                default:
                    System.out.println("无效选择，请重新输入！");
            }
        }
    }
    
    private static void adminLogin() {
        System.out.print("请输入管理员密码: ");
        String password = scanner.nextLine();
        
        if (!password.equals("admin123")) {
            System.out.println("密码错误！");
            return;
        }
        
        boolean inAdminMode = true;
        while (inAdminMode) {
            System.out.println("\n===== 管理员模式 =====");
            System.out.println("1. 查看所有用户");
            System.out.println("2. 查看所有司机");
            System.out.println("3. 查看所有订单");
            System.out.println("0. 返回主菜单");
            System.out.print("请选择: ");
            
            int choice = scanner.nextInt();
            scanner.nextLine(); // 吸收换行符
            
            switch (choice) {
                case 1:
                    viewAllUsers();
                    break;
                case 2:
                    viewAllDrivers();
                    break;
                case 3:
                    viewAllOrders();
                    break;
                case 0:
                    inAdminMode = false;
                    break;
                default:
                    System.out.println("无效选择，请重新输入！");
            }
        }
    }
    
    private static User findUserById(int id) {
        for (User user : users) {
            if (user.getId() == id) {
                return user;
            }
        }
        return null;
    }
    
    private static Driver findDriverById(int id) {
        for (Driver driver : drivers) {
            if (driver.getId() == id) {
                return driver;
            }
        }
        return null;
    }
    
    private static Order findOrderById(int id) {
        for (Order order : orders) {
            if (order.getId() == id) {
                return order;
            }
        }
        return null;
    }
    
    private static void createOrder(User user) {
        System.out.print("请输入上车地点: ");
        String pickupLocation = scanner.nextLine();
        System.out.print("请输入目的地: ");
        String destination = scanner.nextLine();
        
        Order order = new Order(orders.size() + 1, user, pickupLocation, destination);
        orders.add(order);
        
        System.out.println("订单创建成功！订单ID: " + order.getId());
        System.out.println("预估价格: " + order.getPrice() + "元");
        System.out.println("状态: " + order.getStatus());
        
        // 尝试自动分配司机
        autoAssignDriver(order);
    }
    
    private static void autoAssignDriver(Order order) {
        // 查找空闲司机
        for (Driver driver : drivers) {
            if (driver.isAvailable()) {
                order.setDriver(driver);
                order.setStatus("已接单");
                driver.setAvailable(false);
                
                System.out.println("已为您分配司机: " + driver.getName());
                System.out.println("车牌号: " + driver.getCarNumber());
                return;
            }
        }
        
        System.out.println("当前暂无空闲司机，请稍后再试。");
    }
    
    private static void viewUserOrders(User user) {
        boolean hasOrders = false;
        for (Order order : orders) {
            if (order.getUser().getId() == user.getId()) {
                if (!hasOrders) {
                    System.out.println("\n您的订单列表:");
                    hasOrders = true;
                }
                System.out.println(order);
            }
        }
        
        if (!hasOrders) {
            System.out.println("您暂无订单记录。");
        }
    }
    
    private static void viewWaitingOrders() {
        boolean hasWaitingOrders = false;
        for (Order order : orders) {
            if (order.getStatus().equals("等待接单")) {
                if (!hasWaitingOrders) {
                    System.out.println("\n待接单列表:");
                    hasWaitingOrders = true;
                }
                System.out.println(order);
            }
        }
        
        if (!hasWaitingOrders) {
            System.out.println("当前暂无待接单的订单。");
        }
    }
    
    private static void acceptOrder(Driver driver) {
        if (!driver.isAvailable()) {
            System.out.println("您当前已有订单在处理中，无法接单。");
            return;
        }
        
        viewWaitingOrders();
        
        System.out.print("请输入要接的订单ID (0表示取消): ");
        int orderId = scanner.nextInt();
        scanner.nextLine(); // 吸收换行符
        
        if (orderId == 0) return;
        
        Order order = findOrderById(orderId);
        if (order == null) {
            System.out.println("订单不存在！");
            return;
        }
        
        if (!order.getStatus().equals("等待接单")) {
            System.out.println("该订单已被其他司机接走！");
            return;
        }
        
        order.setDriver(driver);
        order.setStatus("已接单");
        driver.setAvailable(false);
        
        System.out.println("接单成功！订单详情:");
        System.out.println(order);
    }
    
    private static void completeOrder(Driver driver) {
        boolean hasActiveOrder = false;
        for (Order order : orders) {
            if (order.getDriver() != null && 
                order.getDriver().getId() == driver.getId() && 
                order.getStatus().equals("已接单")) {
                
                order.setStatus("已完成");
                driver.setAvailable(true);
                
                System.out.println("订单完成成功！");
                System.out.println("订单ID: " + order.getId());
                System.out.println("实际价格: " + order.getPrice() + "元");
                
                hasActiveOrder = true;
                break;
            }
        }
        
        if (!hasActiveOrder) {
            System.out.println("您当前没有正在处理的订单。");
        }
    }
    
    private static void viewAllUsers() {
        System.out.println("\n所有用户列表:");
        for (User user : users) {
            System.out.println(user);
        }
    }
    
    private static void viewAllDrivers() {
        System.out.println("\n所有司机列表:");
        for (Driver driver : drivers) {
            System.out.println(driver);
        }
    }
    
    private static void viewAllOrders() {
        System.out.println("\n所有订单列表:");
        for (Order order : orders) {
            System.out.println(order);
        }
    }
}
    