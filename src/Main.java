import com.microsoft.sqlserver.jdbc.SQLServerDataSource;

import java.sql.*;
import java.util.Scanner;

public class Main {

    private static SQLServerDataSource dataSource;

    public static void main(String[] args) {

        dataSource = createDataSource();

        Scanner scanner = new Scanner(System.in);
        int izbor = 0;

        do {
            ispisiIzbornik();
            izbor = scanner.nextInt();
            scanner.nextLine();

            switch (izbor) {
                case 1:
                    novaDrzava(scanner);
                    break;
                case 2:
                    izmijeniDrzavu(scanner);
                    break;
                case 3:
                    obrisiDrzavu(scanner);
                    break;
                case 4:
                    prikazDrzava();
                    break;
                case 5:
                    System.out.println("Izašli ste iz Aplikacije.");
                    break;
                default:
                    System.out.println("Neispravan odabir.");
                    break;
            }

        } while (izbor != 5);
    }

    //  DATA SOURCE metoda
    private static SQLServerDataSource createDataSource() {
        // Kreiranje novog SQLServerDataSource objekta
        SQLServerDataSource ds = new SQLServerDataSource();
        ds.setServerName("localhost");
        ds.setDatabaseName("AdventureWorksOBP");
        ds.setUser("sa");
        ds.setPassword("SQL");
        ds.setEncrypt(false);
        return ds;
    }

    //Ispis opcija Izbornika
    private static void ispisiIzbornik() {
        System.out.println("\n--- IZBORNIK ---");
        System.out.println("1 - Unos nove Države");
        System.out.println("2 - Izmjena postojeće države");
        System.out.println("3 - Brisanje postojeće države");
        System.out.println("4 - Prikaz svih država (sortirano po Nazivu)");
        System.out.println("5 - Izlaz iz Aplikacije /Kraj Unosa");
        System.out.print("Molimo odaberite jednu od ponuđenih opcija: ");
    }

    // Unos nove Države
    private static void novaDrzava(Scanner scanner) {
        System.out.println("Unesite naziv nove države: ");
        String naziv = scanner.nextLine();
        //Definiranje SQL naredba za unos nove države gdje se koristi unešeni Naziv od korisnika
        String sql = "INSERT INTO Drzava (Naziv) VALUES ('" + naziv + "')";

        try {
            Connection con = dataSource.getConnection();
            Statement stmt = con.createStatement();

            stmt.executeUpdate(sql);
            System.out.println("Država\t" + naziv + "\tuspješno dodana.");

            stmt.close();
            // Zatvaranje konekcije prema bazi
            con.close();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Update Države
    private static void izmijeniDrzavu(Scanner scanner) {
        System.out.print("Unesite ID države: ");
        int id = scanner.nextInt();
        scanner.nextLine();
        //Stavljeno je da je ID 9 jer je toliko bilo zapisa u BAZI prije
        if (id <= 9) {
            System.out.println("Dozvoljena izmjena samo za ID > 9!");
            return;
        }

        System.out.print("Unesite novi naziv: ");
        String naziv = scanner.nextLine();

        String sql = "UPDATE Drzava SET Naziv = '" + naziv +
                "' WHERE IdDrzava = " + id;

        try {
            Connection con = dataSource.getConnection();
            Statement stmt = con.createStatement();

            int redoviObuhvaceni = stmt.executeUpdate(sql);

            if (redoviObuhvaceni > 0) {
                System.out.println("Država\t" + naziv + "\t uspješno ažuriana.");
            } else {
                System.out.println("Država ne postoji.");
            }

            stmt.close();
            con.close();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Brisanje Države
    private static void obrisiDrzavu(Scanner scanner) {
        System.out.print("Unesite ID države za Brisanje: ");
        int id = scanner.nextInt();
        //Stavljeno je da je ID 9 jer je toliko bilo zapisa u BAZI prije
        if (id <= 9) {
            System.out.println("Dozvoljeno brisanje samo za ID > 9!");
            return;
        }

        String sql = "DELETE FROM Drzava WHERE IdDrzava = " + id;

        try {
            Connection con = dataSource.getConnection();
            Statement stmt = con.createStatement();
            //Koristimo executeUpdate jer je DELETE koji vraća broj zahvaćenih redaka
            int rowsAffected = stmt.executeUpdate(sql);

            if (rowsAffected > 0) {
                System.out.println("Država\t" + id + "\t obrisana.");
            } else {
                System.out.println("Država ne postoji.");
            }

            stmt.close();
            con.close();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    //Prikaz svih Država
    private static void prikazDrzava() {
        String sql = "SELECT IdDrzava, Naziv FROM Drzava ORDER BY Naziv";

        try {
            Connection con = dataSource.getConnection();
            Statement stmt = con.createStatement();
            //Koristimo executeQuery koji vraća ResultSet
            ResultSet rs = stmt.executeQuery(sql);

            System.out.println("\n--- Popis Država sortiranih po NAZIVU ---");
            while (rs.next()) {
                System.out.println(
                        rs.getInt("IdDrzava") + " - " +
                                rs.getString("Naziv")
                );
            }

            rs.close();
            stmt.close();
            con.close();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
