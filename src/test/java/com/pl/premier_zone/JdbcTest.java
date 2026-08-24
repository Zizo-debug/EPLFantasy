// package com.pl.premier_zone;

// import java.sql.Connection;
// import java.sql.DriverManager;

// public class JdbcTest {
//     public static void main(String[] args) {
//         String url = "jdbc:sqlserver://LAPTOP-COI7Q9N7\\SQLEXPRESS;databaseName=prem_stats;integratedSecurity=true;encrypt=true;trustServerCertificate=true";
//         try {
//             Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
//             System.out.println("Driver loaded. Attempting connection...");
//             Connection conn = DriverManager.getConnection(url);
//             System.out.println("SUCCESS! Connected to: " + conn.getCatalog());
//             conn.close();
//         } catch (Throwable t) {
//             System.out.println("FAILED. Full stack trace below:");
//             t.printStackTrace();
//         }
//     }
// }
