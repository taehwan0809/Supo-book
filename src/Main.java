import java.sql.*;
import java.util.Scanner;

public class Main {
    static final String URL =
            "jdbc:oracle:thin:@(DESCRIPTION=(ADDRESS=(PROTOCOL=TCP)(HOST=localhost)(PORT=1521))"
                    + "(CONNECT_DATA=(SERVICE_NAME=xepdb1)))";  // 소문자 그대로
    static final String USER = "system";
    static final String PASS = "****";

    static Connection conn;

    public static void main(String[] args) {
        try {
            Class.forName("oracle.jdbc.OracleDriver");
            conn = DriverManager.getConnection(URL, USER, PASS);
            System.out.println("✅ Oracle 연결 성공!\n");

            Scanner sc = new Scanner(System.in);

            while (true) {
                System.out.println("============== 수학 공식 관리 ==============");
                System.out.println("1. 전체 공식 목록 보기");
                System.out.println("2. 키워드로 검색");
                System.out.println("3. 공식 추가");
                System.out.println("4. 공식 삭제");
                System.out.println("0. 종료");
                System.out.print("➡ 메뉴 선택: ");

                int menu = sc.nextInt();
                sc.nextLine(); // 엔터 제거

                switch (menu) {
                    case 1 -> listFormulas();
                    case 2 -> searchFormula(sc);
                    case 3 -> addFormula(sc);
                    case 4 -> deleteFormula(sc);
                    case 0 -> {
                        System.out.println("👋 프로그램 종료");
                        conn.close();
                        return;
                    }
                    default -> System.out.println("❗ 잘못된 선택\n");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ✅ 1) 전체 공식 목록 조회
    static void listFormulas() throws SQLException {
        String sql = "SELECT f.FORMULA_ID, f.NAME, c.CATEGORY_NAME, f.EXPRESSION, f.DESCRIPTION " +
                "FROM FORMULA f JOIN CATEGORY c ON f.CATEGORY_ID = c.CATEGORY_ID " +
                "ORDER BY f.FORMULA_ID";

        PreparedStatement ps = conn.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        System.out.println("\n----- 전체 공식 목록 -----");
        while (rs.next()) {
            System.out.printf("[%d] %s (%s)\n → %s\n 📘 설명: %s\n\n",
                    rs.getInt("FORMULA_ID"),
                    rs.getString("NAME"),
                    rs.getString("CATEGORY_NAME"),
                    rs.getString("EXPRESSION"),
                    rs.getString("DESCRIPTION") == null ? "설명 없음" : rs.getString("DESCRIPTION")
            );
        }

        rs.close();
        ps.close();
    }


    // ✅ 2) 검색 기능
    // ✅ 2) 검색 기능 (이름 + 설명 동시 검색)
    static void searchFormula(Scanner sc) throws SQLException {
        System.out.print("\n검색 키워드 입력: ");
        String keyword = sc.nextLine();

        String sql =
                "SELECT f.NAME, c.CATEGORY_NAME, f.EXPRESSION, f.DESCRIPTION " +
                        "FROM FORMULA f JOIN CATEGORY c ON f.CATEGORY_ID = c.CATEGORY_ID " +
                        "WHERE f.NAME LIKE ? OR f.DESCRIPTION LIKE ? " +
                        "ORDER BY f.FORMULA_ID";

        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, "%" + keyword + "%");
        ps.setString(2, "%" + keyword + "%");

        ResultSet rs = ps.executeQuery();

        System.out.println("\n----- 검색 결과 -----");
        boolean found = false;
        while (rs.next()) {
            found = true;
            System.out.printf("%s (%s)\n → %s\n 📘 설명: %s\n\n",
                    rs.getString("NAME"),
                    rs.getString("CATEGORY_NAME"),
                    rs.getString("EXPRESSION"),
                    rs.getString("DESCRIPTION") == null ? "설명 없음" : rs.getString("DESCRIPTION"));
        }
        if (!found) System.out.println("❗ 해당 키워드의 공식이 없습니다.\n");

        rs.close();
        ps.close();
    }


    // ✅ 3) 공식 추가
    static void addFormula(Scanner sc) throws SQLException {
        System.out.print("\n공식 이름: ");
        String name = sc.nextLine();

        System.out.print("수식 표현: ");
        String expression = sc.nextLine();

        System.out.print("설명: ");
        String description = sc.nextLine();

        System.out.print("카테고리 이름(예: 대수/통계/수열/삼각/기하/확률): ");
        String categoryName = sc.nextLine();

        // 카테고리 ID 가져오기
        String findCat = "SELECT CATEGORY_ID FROM CATEGORY WHERE CATEGORY_NAME = ?";
        PreparedStatement ps1 = conn.prepareStatement(findCat);
        ps1.setString(1, categoryName);
        ResultSet rs = ps1.executeQuery();

        if (!rs.next()) {
            System.out.println("❗ 존재하지 않는 카테고리입니다. 먼저 CATEGORY 테이블 확인!");
            rs.close();
            ps1.close();
            return;
        }
        int categoryId = rs.getInt(1);
        rs.close();
        ps1.close();

        // INSERT
        String sql = "INSERT INTO FORMULA (NAME, EXPRESSION, DESCRIPTION, CATEGORY_ID, CREATED_AT) " +
                "VALUES (?, ?, ?, ?, SYSDATE)";

        PreparedStatement ps2 = conn.prepareStatement(sql);
        ps2.setString(1, name);
        ps2.setString(2, expression);
        ps2.setString(3, description);
        ps2.setInt(4, categoryId);
        ps2.executeUpdate();
        ps2.close();

        System.out.println("✅ 공식 추가 완료!\n");
    }

    // ✅ 4) 공식 삭제
    static void deleteFormula(Scanner sc) throws SQLException {
        System.out.print("\n삭제할 공식 이름 입력: ");
        String name = sc.nextLine();

        String sql = "DELETE FROM FORMULA WHERE NAME = ?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, name);
        int rows = ps.executeUpdate();
        ps.close();

        if (rows > 0) System.out.println("🗑️ 삭제 완료!\n");
        else System.out.println("❗ 해당 이름의 공식이 없습니다.\n");
    }
}
