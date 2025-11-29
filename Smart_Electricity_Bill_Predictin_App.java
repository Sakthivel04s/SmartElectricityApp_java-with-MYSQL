package eb_predict.eb;

import java.sql.*;
import java.util.*;

//Database Connection
class DataBase {
    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/EB_Database",
            "root",
            "0409"
        );
    }
}


class Electricity {

    // Add Consumer
    public void addConsumer(String name, String location) {
        try {
            Connection con = DataBase.getConnection();
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO consumers(name, location) VALUES(?,?)"
            );
            ps.setString(1, name);
            ps.setString(2, location);
            ps.executeUpdate();
            System.out.println("\nConsumer Added Successfully!");
            con.close();
        } catch (Exception e) { e.printStackTrace(); }
    }

    // Add Consumption
    public void addConsumption(int cid, String month, int units) {
        try {
            Connection con = DataBase.getConnection();
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO consumption(consumer_id, month_name, units) VALUES(?,?,?)"
            );
            ps.setInt(1, cid);
            ps.setString(2, month);
            ps.setInt(3, units);
            ps.executeUpdate();
            System.out.println("\nConsumption Added Successfully!");
            con.close();
        } catch (Exception e) { e.printStackTrace(); }
    }

    // View Single Consumer History
    public void viewHistory(int cid) {
        try {
            Connection con = DataBase.getConnection();

            PreparedStatement psConsumer = con.prepareStatement(
                "SELECT name, location FROM consumers WHERE consumer_id=?"
            );
            psConsumer.setInt(1, cid);
            ResultSet rsConsumer = psConsumer.executeQuery();

            if (!rsConsumer.next()) {
                System.out.println("\n Consumer ID " + cid + " Not Found!");
                con.close();
                return;
            }

            String name = rsConsumer.getString("name");
            String location = rsConsumer.getString("location");

            PreparedStatement ps = con.prepareStatement(
                "SELECT month_name, units FROM consumption WHERE consumer_id=? ORDER BY id DESC"
            );
            ps.setInt(1, cid);
            ResultSet rs = ps.executeQuery();

            System.out.println("\n=== Consumption History ===");
            System.out.println("Consumer ID   : " + cid);
            System.out.println("Name          : " + name);
            System.out.println("Location      : " + location);
            System.out.println("-----------------------------");

            boolean found = false;

            while (rs.next()) {
                found = true;
                System.out.println(rs.getString("month_name") + " : " + rs.getInt("units") + " units");
            }

            if (!found) System.out.println("No Consumption Data Found!");
            System.out.println("============================");

            con.close();
        } catch (Exception e) { e.printStackTrace(); }
    }

    // View All Consumers
    public void viewAllHistory() {
        try {
            Connection con = DataBase.getConnection();
            PreparedStatement ps = con.prepareStatement(
                "SELECT c.consumer_id, c.name, c.location, cons.month_name, cons.units " +
                "FROM consumers c LEFT JOIN consumption cons ON c.consumer_id = cons.consumer_id " +
                "ORDER BY c.consumer_id, cons.id DESC"
            );
            ResultSet rs = ps.executeQuery();

            System.out.println("\n=== All Consumers History ===");
            int lastID = -1;

            while (rs.next()) {
                int cid = rs.getInt("consumer_id");
                String name = rs.getString("name");
                String location = rs.getString("location");

                if (cid != lastID) {
                    System.out.println("\n-----------------------------");
                    System.out.println("Consumer ID : " + cid);
                    System.out.println("Name        : " + name);
                    System.out.println("Location    : " + location);
                    System.out.println("-----------------------------");
                    lastID = cid;
                }

                String month = rs.getString("month_name");

                if (month == null)
                    System.out.println("No consumption data!");
                else
                    System.out.println(month + " : " + rs.getInt("units") + " units");
            }

            System.out.println("==============================");

            con.close();
        } catch (Exception e) { e.printStackTrace(); }
    }

    // Get Units List
    public List<Integer> getUnitsList(int cid) {
        List<Integer> list = new ArrayList<>();
        try {
            Connection con = DataBase.getConnection();
            PreparedStatement ps = con.prepareStatement(
                "SELECT units FROM consumption WHERE consumer_id=? ORDER BY id DESC"
            );
            ps.setInt(1, cid);
            ResultSet rs = ps.executeQuery();

            while (rs.next())
                list.add(rs.getInt("units"));

            con.close();
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // Linear Prediction
    public int linearPrediction(List<Integer> list) {
        int diffSum = 0;
        for (int i = 0; i < list.size() - 1; i++)
            diffSum += (list.get(i) - list.get(i + 1));
        int avgDiff = diffSum / (list.size() - 1);
        return list.get(list.size() - 1) + avgDiff;
    }

    // Billing logic
    public double calculateBill(int units) {
        if (units <= 100) return units * 3;
        else if (units <= 200) return (100 * 3) + (units - 100) * 5;
        else return (100 * 3) + (100 * 5) + (units - 200) * 7;
    }

    // Predict Single consumer
    public void predictIndividualConsumer(int cid) {
        List<Integer> list = getUnitsList(cid);

        if (list.size() < 2) {
            System.out.println("\nNot Enough Data To Predict!");
            return;
        }

        int predictedUnits = linearPrediction(list);
        double predictedBill = calculateBill(predictedUnits);

        System.out.println("\n=== Prediction (Single Consumer) ===");
        System.out.println("Consumer ID     : " + cid);
        System.out.println("Predicted Units : " + predictedUnits);
        System.out.println("Estimated Bill  : ₹" + predictedBill);
        System.out.println("====================================");
    }

    // Predict All consumer
    public void predictAllConsumers() {
        try {
            Connection con = DataBase.getConnection();
            PreparedStatement ps = con.prepareStatement("SELECT consumer_id, name FROM consumers");
            ResultSet rs = ps.executeQuery();

            System.out.println("\n=== Prediction For All Consumers ===");

            while (rs.next()) {
                int cid = rs.getInt("consumer_id");
                String name = rs.getString("name");

                List<Integer> list = getUnitsList(cid);

                System.out.println("\n----------------------");
                System.out.println("Name : " + name);
                System.out.println("ID   : " + cid);

                if (list.size() < 2)
                    System.out.println("Not enough data!");
                else {
                    int predictedUnits = linearPrediction(list);
                    double predictedBill = calculateBill(predictedUnits);

                    System.out.println("Predicted Units : " + predictedUnits);
                    System.out.println("Predicted Bill  : ₹" + predictedBill);
                }
                System.out.println("----------------------");
            }

            con.close();
        } catch (Exception e) { e.printStackTrace(); }
    }
}
class InputValidator {

    private Scanner sc;

    public InputValidator(Scanner sc) {
        this.sc = sc;
    }

    // Accept only integer input
    public int getValidInt(String msg) {
        while (true) {
            System.out.print(msg);
            String input = sc.nextLine();

            if (input.matches("\\d+"))
                return Integer.parseInt(input);

            System.out.println("❌ Invalid Input! Enter numbers only.");
        }
    }

    // Accept only alphabets
    public String getValidString(String msg) {
        while (true) {
            System.out.print(msg);
            String input = sc.nextLine();

            if (input.matches("[a-zA-Z ]+"))
                return input;

            System.out.println("❌ Invalid Input! Enter alphabets only.");
        }
    }
}

public class Smart_Electricity_Bill_Predictin_App {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        InputValidator iv = new InputValidator(sc);
        Electricity el = new Electricity();

        while (true) {

            System.out.println("\n^_^ SMART ELECTRICITY BILL PREDICTION SYSTEM ^_^");
            System.out.println("1. Add Consumer");
            System.out.println("2. Add Consumption");
            System.out.println("3. View Single Consumer History");
            System.out.println("4. View All Consumers History");
            System.out.println("5. Predict Single Consumer Bill");
            System.out.println("6. Predict All Consumers Bill");
            System.out.println("7. Exit");

            int ch = iv.getValidInt("Enter Choice: ");

            switch (ch) {

                case 1:
                    String name = iv.getValidString("Enter Consumer Name: ");
                    String location = iv.getValidString("Enter Location: ");
                    el.addConsumer(name, location);
                    break;

                case 2:
                    int cid = iv.getValidInt("Enter Consumer ID: ");
                    String month = iv.getValidString("Enter Month: ");
                    int units = iv.getValidInt("Enter Units: ");
                    el.addConsumption(cid, month, units);
                    break;

                case 3:
                    int cid2 = iv.getValidInt("Enter Consumer ID: ");
                    el.viewHistory(cid2);
                    break;

                case 4:
                	el.viewAllHistory();
                    break;

                case 5:
                    int cid3 = iv.getValidInt("Enter Consumer ID: ");
                    el.predictIndividualConsumer(cid3);
                    break;

                case 6:
                	el.predictAllConsumers();
                    break;

                case 7:
                    System.out.println("Thank You For Using Smart Electricity Bill Prediction System...\nVisit again...");
                    System.exit(0);

                default:
                    System.out.println("Invalid Choice!");
            }
        }
    }
}
