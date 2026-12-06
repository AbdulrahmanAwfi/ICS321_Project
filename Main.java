import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import javafx.scene.layout.GridPane;
import java.sql.*;
public class Main extends Application {
    @Override
    public void start(Stage applicationStage) {
        try {
            // create connection
            Connection conn = createConnection();
            // Create Course table
            createTable(conn);

            // Insert rows to Course table
            insertCourse(conn, "ICS108", "Object-Oriented Programming", 4);
            insertCourse(conn, "ICS321", "Database Systems", 3);
            insertCourse(conn, "ICS104", "Python Programming", 3);

            Label codeLabel = new Label("Code");   
            Label nameLabel = new Label("Name");
            Label creditLabel = new Label("Credit Hours");
            TextField codeField = new TextField();
            codeField.setPrefColumnCount(8);
            TextField nameField = new TextField();
            nameField.setPrefColumnCount(20);
            nameField.setEditable(false);
            TextField creditField = new TextField();
            creditField.setPrefColumnCount(1);
            creditField.setEditable(false);
            Button btnRun = new Button("Run");
            btnRun.setOnAction(e -> {
                try {
                    String code = codeField.getText();
                    ResultSet result = selectCourse(conn, code);
                    if (result.next()) {
                        String name = result.getString("Name");
                        int creditHours = result.getInt("CreditHours");
                        nameField.setText(name);
                        creditField.setText(creditHours + "");
                    }
                    else {
                        nameField.setText("No such course");
                        creditField.setText("");
                    }
                } 
                catch(SQLException ex) {
                    System.out.println(ex.getMessage());
                }
            });
            GridPane gridPane = new GridPane();
            Insets gridPadding = new Insets(10, 10, 10, 10);
            gridPane.setPadding(gridPadding);
            gridPane.setHgap(10);
            gridPane.setVgap(10);
            gridPane.add(codeLabel, 0, 0);
            gridPane.add(nameLabel, 0, 1);
            gridPane.add(creditLabel, 0, 2);
            gridPane.add(codeField, 1, 0);
            gridPane.add(nameField, 1, 1);
            gridPane.add(creditField, 1, 2);
            gridPane.add(btnRun, 1, 3);
            
            Scene scene = new Scene(gridPane);
            applicationStage.setScene(scene);  
            applicationStage.setTitle("Courses");
            applicationStage.show();
        }
        catch(SQLException e) {
            System.out.println(e.getMessage());
        }

    }

    public static void main(String [] args) {
        launch(args); // Launch application
    }

    // Create a database connection
    // Returns Connection object
    public static Connection createConnection() throws SQLException {
        // db parameters
        String url       = "jdbc:mysql://localhost/zybooksdb";
        String user      = "root";
        String password  = "";
        // create a connection to the database
        Connection conn = DriverManager.getConnection(url, user, password);
        System.out.println("Connected to database " + conn.getCatalog() + "successfully");
        return conn;
    }
    // Create Course table
    public static void createTable(Connection conn) throws SQLException {
        String sql =
                "CREATE TABLE Course ("
                        + "Code VARCHAR(8),"
                        + "Name VARCHAR(30),"
                        + "CreditHours INT DEFAULT 3,"
                        + "PRIMARY KEY (Code));";
        Statement stmt = conn.createStatement();
        // Drop Course table, if it exists from a prior run
        stmt.execute("DROP TABLE IF EXISTS Course");
        // Create new Course table
        stmt.execute(sql);
        stmt.close();
        System.out.println("Table Course created");
    }

    // Insert row to Course table using paramenters
    public static void insertCourse(Connection conn, String code, String name, int creditHours) throws SQLException {
        String sql = "INSERT INTO Course VALUES (?, ?, ?)";
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setString(1, code);
        pstmt.setString(2, name);
        pstmt.setInt(3, creditHours);
        pstmt.executeUpdate();
        pstmt.close();
        System.out.println("one row inserted");
    }

    // Display details of a course
    public static ResultSet selectCourse(Connection conn, String code) throws SQLException {
        String sql = "SELECT Name, CreditHours FROM Course where Code = ?";
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setString(1, code);
        ResultSet rs = pstmt.executeQuery();
        return rs;
    }
}