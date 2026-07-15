package Test;
import java.util.Random;
import java.util.Scanner;

public class GoldenGrapeGame {
    public static void main(String[] args) {
        int grapes = 10; // 葡萄总数
        int goldenGrape = new Random().nextInt(grapes) + 1; // 随机一个黄金大葡萄
        Scanner scanner = new Scanner(System.in);

        System.out.println("欢迎来到黄金大葡萄游戏！");
        System.out.println("有10串葡萄，其中有一串是黄金大葡萄。你能找到它吗？");

        while (true) {
            System.out.print("请输入你要采摘的葡萄编号（1-10，0退出）：");
            int choice = scanner.nextInt();
            if (choice == 0) {
                System.out.println("游戏结束！");
                break;
            }
            if (choice < 1 || choice > grapes) {
                System.out.println("编号无效，请重新输入。");
                continue;
            }
            if (choice == goldenGrape) {
                System.out.println("恭喜你，采到了黄金大葡萄！");
                break;
            } else {
                System.out.println("这只是普通葡萄，再试一次吧！");
            }
        }
        scanner.close();
    }
}