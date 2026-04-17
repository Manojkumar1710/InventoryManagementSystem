import java.sql.*;
import java.util.Scanner;

public class InventorySystem {

    static Connection con;

    public static void main(String[] args) {
        try {
            con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/inventory_db",
                "root",
                "Manoj@123"
            );

            Scanner sc = new Scanner(System.in);

            System.out.print("Enter Username: ");
            String user = sc.nextLine();
            System.out.print("Enter Password: ");
            String pass = sc.nextLine();

            if (!login(user, pass)) {
                System.out.println("Invalid Login!");
                return;
            }

            int choice;
            do {
                System.out.println("\n1.Add Product\n2.View Products\n3.Update Product\n4.Sell Product\n5.Sales Report\n6.Exit");
                System.out.print("Enter choice: ");
                choice = sc.nextInt();

                switch (choice) {
                    case 1: addProduct(sc); break;
                    case 2: viewProducts(); break;
                    case 3: updateProduct(sc); break;
                    case 4: sellProduct(sc); break;
                    case 5: salesReport(); break;
                }

            } while (choice != 6);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static boolean login(String user, String pass) throws Exception {
        PreparedStatement ps = con.prepareStatement(
            "SELECT * FROM admin WHERE username=? AND password=?"
        );
        ps.setString(1, user);
        ps.setString(2, pass);
        ResultSet rs = ps.executeQuery();
        return rs.next();
    }

    static void addProduct(Scanner sc) throws Exception {
        sc.nextLine();
        System.out.print("Enter name: ");
        String name = sc.nextLine();
        System.out.print("Enter price: ");
        double price = sc.nextDouble();
        System.out.print("Enter quantity: ");
        int qty = sc.nextInt();

        PreparedStatement ps = con.prepareStatement(
            "INSERT INTO products(name, price, quantity) VALUES (?, ?, ?)"
        );
        ps.setString(1, name);
        ps.setDouble(2, price);
        ps.setInt(3, qty);
        ps.executeUpdate();

        System.out.println("Product Added!");
    }

    static void viewProducts() throws Exception {
        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery("SELECT * FROM products");

        System.out.println("\nID\tName\tPrice\tQty");
        while (rs.next()) {
            System.out.println(rs.getInt(1) + "\t" +
                               rs.getString(2) + "\t" +
                               rs.getDouble(3) + "\t" +
                               rs.getInt(4));
        }
    }

    static void updateProduct(Scanner sc) throws Exception {
        System.out.print("Enter Product ID: ");
        int id = sc.nextInt();
        System.out.print("Enter new quantity: ");
        int qty = sc.nextInt();

        PreparedStatement ps = con.prepareStatement(
            "UPDATE products SET quantity=? WHERE id=?"
        );
        ps.setInt(1, qty);
        ps.setInt(2, id);
        ps.executeUpdate();

        System.out.println("Product Updated!");
    }

    static void sellProduct(Scanner sc) throws Exception {
        System.out.print("Enter Product ID: ");
        int id = sc.nextInt();
        System.out.print("Enter quantity: ");
        int qty = sc.nextInt();

        PreparedStatement ps = con.prepareStatement(
            "SELECT price, quantity FROM products WHERE id=?"
        );
        ps.setInt(1, id);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            int stock = rs.getInt("quantity");
            double price = rs.getDouble("price");

            if (qty > stock) {
                System.out.println("Not enough stock!");
                return;
            }

            double total = qty * price;

            PreparedStatement ps2 = con.prepareStatement(
                "UPDATE products SET quantity=quantity-? WHERE id=?"
            );
            ps2.setInt(1, qty);
            ps2.setInt(2, id);
            ps2.executeUpdate();

            PreparedStatement ps3 = con.prepareStatement(
                "INSERT INTO sales(product_id, quantity, total_price) VALUES (?, ?, ?)"
            );
            ps3.setInt(1, id);
            ps3.setInt(2, qty);
            ps3.setDouble(3, total);
            ps3.executeUpdate();

            System.out.println("Sale Done!");
        }
    }

    static void salesReport() throws Exception {
        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery("SELECT * FROM sales");

        double total = 0;

        while (rs.next()) {
            double t = rs.getDouble("total_price");
            total += t;

            System.out.println(
    "SaleID: " + rs.getInt("sale_id") +
    ", ProductID: " + rs.getInt("product_id") +
    ", Qty: " + rs.getInt("quantity") +
    ", Total: " + t
);
        }

        System.out.println("Total Revenue: " + total);
    }
}