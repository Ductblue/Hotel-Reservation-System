import java.sql.*;
import java.util.Scanner;


public class Main {
    private static final String url = "jdbc:mysql://localhost:3306/hotel_db";
    private static final String username = "root";
    private static final String password = "Shreyansh@1975";

    public static void main(String[] args) throws ClassNotFoundException, SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println(e.getMessage());
        }

        try {
            Connection connection = DriverManager.getConnection(url, username, password);
            Statement statement = connection.createStatement();
            while (true) {
                System.out.println();
                System.out.println("HOTEL MANAGEMENT SYSTEM");
                Scanner scanner = new Scanner(System.in);
                System.out.println("1. Reserve a room");
                System.out.println("2. View Reservations");
                System.out.println("3. Get Room Number");
                System.out.println("4. Update Reservations");
                System.out.println("5. Delete Reservations");
                System.out.println("0. Exit");
                System.out.print("Choose an option: ");
                int choice = scanner.nextInt();
                switch (choice) {
                    case 1:
                        reserveRoom(statement, connection, scanner);
                        break;
                    case 2:
                        viewReservations(statement,connection);
                        break;
                    case 3:
                        getRoomNumber(statement,connection, scanner);
                        break;
                    case 4:
                        updateReservation(statement,connection, scanner);
                        break;
                    case 5:
                        deleteReservation(statement,connection, scanner);
                        break;
                    case 0:
                        exit();
                        scanner.close();
                        return;
                    default:
                        System.out.println("Invalid choice. Try again.");
                }
            }
        } catch (SQLException | InterruptedException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void exit() throws InterruptedException {
        System.out.print("Exiting System");
        int i = 5;
        while(i!=0){
            System.out.print(".");
            Thread.sleep(500);
            i--;
        }
        System.out.println();
        System.out.println("ThankYou For Using Hotel Reservation System!!!");
    }

    private static void deleteReservation(Statement statement, Connection connection, Scanner scanner) {
        try {
            System.out.print("Enter reservation id to be deleted: ");
            int rid = scanner.nextInt();

            if (!reservationExists(statement, connection, rid)) {
                System.out.println("NO such reservation exists!");
                return;
            }

            String sql = "delete from reservations where reservation_id=" + rid + ";";

            try {
                int arow = statement.executeUpdate(sql);

                if(arow>0){
                    System.out.println("Deleted the reservation successfully!");
                }
                else{
                    System.out.println("Deletion failed!");
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    private static void updateReservation(Statement statement, Connection connection, Scanner scanner) {
        try{
            System.out.print("Enter reservation ID: ");
            int rid=scanner.nextInt();
            scanner.nextLine();

            if(!reservationExists(statement,connection, rid)){
                System.out.println("Reservation ID was invalid");
                return;
            }

            System.out.print("Enter new guest name: ");
            String ngname = scanner.nextLine();
            System.out.print("Enter new room number: ");
            int nrno = scanner.nextInt();
            System.out.print("Enter new contact number: ");
            String ncno = scanner.next();

            String sql="update reservations set guest_name='"+ngname+"', room_number="+nrno+", contact_number='"+ncno+"' where reservation_id="+rid+";";

            try{
                int arow=statement.executeUpdate(sql);

                if(arow>0)
                {
                    System.out.println("Reservation updated successfully");
                }
                else{
                    System.out.println("Reservation update failed");
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    private static boolean reservationExists(Statement statement,Connection connection, int reservationId) {
        try {
            String sql = "SELECT reservation_id FROM reservations WHERE reservation_id = " + reservationId;

            try (ResultSet resultSet = statement.executeQuery(sql)) {

                return resultSet.next(); // If there's a result, the reservation exists
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false; // Handle database errors as needed
        }
    }

    private static void getRoomNumber(Statement statement, Connection connection, Scanner scanner) throws SQLException {
        try{
            System.out.print("Enter rreservation id: ");
            int rid=scanner.nextInt();
            System.out.print("Enter guest name: ");
            String gname=scanner.next();

            String sql = "SELECT room_number FROM reservations " + "WHERE reservation_id = " + rid + " AND guest_name = '" + gname + "'";

            try( ResultSet res=statement.executeQuery(sql)){

                if(res.next()){
                    int rno=res.getInt("room_number");
                    System.out.println("Room number for Reservation ID: "+rid+" and Guest: "+gname+" is: "+rno);
                }
                else{
                    System.out.println("Reservation not found for the given ID and guest name");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private static void viewReservations(Statement statement, Connection connection) throws SQLException {
        String sql="select * from reservations";

        try(ResultSet res= statement.executeQuery(sql)){

            System.out.println("Current Reservations:");
            System.out.println("+----------------+-----------------+---------------+----------------------+-------------------------+");
            System.out.println("| Reservation ID | Guest           | Room Number   | Contact Number      | Reservation Date        |");
            System.out.println("+----------------+-----------------+---------------+----------------------+-------------------------+");

            while(res.next()){
                int id=res.getInt("reservation_id");
                String gname=res.getString("guest_name");
                int rno=res.getInt("room_number");
                String cno=res.getString("contact_number");
                String rdate=res.getTime("reservation_date").toString();

                System.out.printf("| %-14d | %-15s | %-13d | %-20s | %-19s   |\n",
                        id, gname, rno, cno, rdate);
            }

            System.out.println("+----------------+-----------------+---------------+----------------------+-------------------------+");

        }
    }

    private static void reserveRoom(Statement statement, Connection connection, Scanner scanner) {
        System.out.print("Enter guest name: ");
        String gname = scanner.next();
        scanner.nextLine();
        System.out.print("Enter room number: ");
        int rno = scanner.nextInt();
        System.out.print("Enter contact number");
        String contact = scanner.next();

        String sql = "insert into reservations (guest_name, room_number, contact_number) " + "values ('" +
                gname + "', " + rno + ", '" + contact + "');";

        try {
            int ar = statement.executeUpdate(sql);

            if (ar > 0) {
                System.out.println("reservation successful");
            } else {
                System.out.println("reservation failed!");
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    
}