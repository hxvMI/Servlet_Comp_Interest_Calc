package com.example.comp_interest_calc;

import java.sql.*;
import java.util.HashMap;
import java.util.concurrent.ThreadLocalRandom;

/** Stores and retrieves calculation history using JDBC. */
public class HistoryItemRepo {

    // Controls history visibility in the JSP view.
    public static boolean showHistory = false;

    /** Inserts a calculation result into the history table. */
    protected static void insertItem(HistoryItem item) {
        Connection connection = CalcDAO.connection;
        String insertQuery = "insert into PrevResults values(?,?,?,?,?,?)";
        int rowsAffected;
        int randomNum;

        try {
            PreparedStatement preparedStatement = connection.prepareStatement(insertQuery);
            preparedStatement.setInt(1, item.getId());
            preparedStatement.setDouble(2, item.getPrincipleD());
            preparedStatement.setDouble(3, item.getInterestPercentD());
            preparedStatement.setInt(4, item.getYearsInt());
            preparedStatement.setInt(5, item.getPerYearInt());
            preparedStatement.setDouble(6, item.getResult());

            // Report the number of affected rows.
            rowsAffected = preparedStatement.executeUpdate();
            System.out.printf("Row/s affected : %d\n", rowsAffected);

        } catch (SQLException e) {
            System.out.println("insertItem ERROR");
            System.out.println(e.getErrorCode());
        }
    }

    /** Loads calculation history into a map keyed by retrieval order. */
    public static HashMap<Integer,HistoryItem> getItems() {
        Connection connection = CalcDAO.connection;
        String getQuery = "select * from PrevResults";
        HashMap<Integer, HistoryItem> historyItems = new HashMap<>();
        int count = 0;
        showHistory = true;

        try {
            //create statement and store Result in resultSet
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery(getQuery);

            // Map each database row to a history item.
            while (resultSet.next()) {
                double principleD = resultSet.getDouble("principle");
                double interestPercentD = resultSet.getDouble("interest");
                int yearsInt = resultSet.getInt("years");
                int perYearInt = resultSet.getInt("perYear");
                double result = resultSet.getDouble("result");

                HistoryItem item = new HistoryItem(principleD, interestPercentD, yearsInt, perYearInt, result);
                historyItems.put(count, item);
                count++;

            }
            return historyItems;
        } catch (SQLException e) {
            System.out.println("getItems ERROR");
            System.out.println(e.getErrorCode());
        }
        return null;
    }

    /** Counts stored calculation records using the supplied statement. */
    protected static int countRows(Statement statement) throws SQLException {
        String countQuery = "Select count(*) from PrevResults";
        ResultSet resultSet = statement.executeQuery(countQuery);

        // Advance the result cursor to the count row.
        resultSet.next();

        return resultSet.getInt("count(*)");
    }

    /** Clears history by dropping and recreating the existing table. */
    protected static void clearHistory() {
        Connection connection = CalcDAO.connection;
        String dropQuery = "drop table PrevResults";
        String createQuery = "create table PrevResults (\n" +
                "id int,\n" +
                "principle double, \n" +
                "interest double, \n" +
                "years int, \n" +
                "perYear int, \n" +
                "result double\n" +
                ")";

        try {
            Statement statement = connection.createStatement();
            statement.executeUpdate(dropQuery);
            System.out.println("Table deleted...");

            statement.executeUpdate(createQuery);
            System.out.println("Table created...");
        } catch (SQLException e) {
            System.out.println("clearHistory ERROR");
            System.out.println(e.getErrorCode());
        }
    }
}
