
package com.etiquetas.qrsys.util;

import com.etiquetas.qrsys.dao.Conexion;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class VigenciaToken extends Conexion {

    public void actualizarFechaVigenciaToken(String token, String vigencia, String nombre) throws SQLException {
        this.ConectarQr();
        try (PreparedStatement ps = getCnqr().prepareStatement("UPDATE USUARIO SET TOKEN = ?, TOKEN_VIGENCIA = ? WHERE NOMBRE = ?")) {
            ps.setString(1, token);
            ps.setString(2, vigencia); // Conversion si es necesario
            ps.setString(3, nombre);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error al actualizar los datos del usuario: " + e.getMessage());
            
            e.printStackTrace();
        }
        CerrarQr();

    }
}
