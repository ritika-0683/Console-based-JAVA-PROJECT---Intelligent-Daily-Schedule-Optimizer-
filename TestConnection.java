public class TestConnection {

    public static void main(String[] args) {

        try {
            DBConnection.getConnection().close();

            System.out.println("SUCCESS!");
            System.out.println("Java is connected to MySQL!");

        } catch (Exception e) {

            System.out.println("CONNECTION FAILED!");
            System.out.println(e.getMessage());
        }
    }
}