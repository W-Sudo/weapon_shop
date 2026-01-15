import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class NewWeaponShop {

    public static void main(String[] args) {
        String url = "jdbc:sqlite:shop.db";

        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("ようこそ、ここはすべてが揃っている武器屋「ディー・ビー」だ。");
            System.out.println("まずは、冒険者ランクを教えてくれ。\n");
            System.out.print("冒険者ランク(1~10段階): ");
            int rank = scanner.nextInt();
            System.out.println();
            System.out.println("ほう。じゃあ、次は種族を教えてくれ。");
            System.out.println("種族を以下から選択；");
            System.out.println("1: 人間");
            System.out.println("2: エルフ");
            System.out.println("3: ドワーフ");
            System.out.println("4: 獣人");
            System.out.println("5: 魔族");
            System.out.print("種族：");
            int raceId = scanner.nextInt();
            System.out.println();
            System.out.println("なるほど、最後に所持金を教えてくれ。\n");
            System.out.print("所持金を入力: ");
            int money = scanner.nextInt();
            System.out.println();

            try (Connection conn = DriverManager.getConnection(url)) {
                String sql = """
                    SELECT 
                        w.name AS weapon_name,
                        w.price,
                        w.base_attack,
                        IFNULL(mb.bonus_val, 0) AS bonus,  -- ボーナスがない場合は0にする
                        (w.base_attack + IFNULL(mb.bonus_val, 0)) AS total_attack
                    FROM weapons w
                    LEFT JOIN material_bonuses mb 
                        ON w.material_id = mb.material_id AND mb.race_id = ?
                    WHERE w.price <= ? 
                      AND w.min_rank <= ?
                    ORDER BY total_attack DESC 
                    LIMIT 1
                """;
                
                PreparedStatement query = conn.prepareStatement(sql);
                query.setInt(1, raceId);
                query.setInt(2, money);
                query.setInt(3, rank);

                ResultSet result = query.executeQuery();

                if (result.next()) {
                    System.out.println("この武器がおまえさんの買える最高の武器だよ！まいどあり！");
                    System.out.println("武器名: " + result.getString("weapon_name"));
                    System.out.println("攻撃力: " + result.getInt("total_attack") 
                                     + " (基本攻撃力:" + result.getInt("base_attack") 
                                     + " + 種族ボーナス:" + result.getInt("bonus") + ")");
                    System.out.println("価格  : " + result.getInt("price") + " G");
                } else {
                    System.out.println("なんだ、ひやかしか。さっさと帰りな！");
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        } catch (Exception e) {
            System.out.println("入力エラー");
        }
    }
}