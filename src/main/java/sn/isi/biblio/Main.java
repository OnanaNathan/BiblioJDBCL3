
package sn.isi.biblio;

import sn.isi.biblio.config.DatabaseConnection;
import java.sql.Connection;
import java.sql.SQLException;

public class Main {

    public static void main(String[] args) {

        try (Connection connection = DatabaseConnection.getConnection()) {

            System.out.println("Connexion à PostgreSQL réussie !");

        } catch (SQLException e) {

            System.out.println("Échec de la connexion !");
            System.out.println(e.getMessage());

        }
    }
}
