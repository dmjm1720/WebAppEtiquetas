package com.etiquetas.qrsys.bean;

import java.awt.event.ActionEvent;
import java.io.Serializable;

import javax.faces.application.FacesMessage;

import javax.enterprise.context.SessionScoped;
import javax.faces.context.FacesContext;

import org.primefaces.context.RequestContext;

import com.etiquetas.qrsys.dao.UsuarioDao;
import com.etiquetas.qrsys.dao.UsuarioDaoImp;
import com.etiquetas.qrsys.e.model.Usuario;
import com.etiquetas.qrsys.util.EnviarCorreoToken;
import com.etiquetas.qrsys.util.RandomCodeGenerator;
import com.etiquetas.qrsys.util.VigenciaToken;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.faces.context.ExternalContext;
import javax.inject.Named;
import javax.mail.MessagingException;

@Named(value = "loginBean")
@SessionScoped
public class LoginBean implements Serializable {

    private static final long serialVersionUID = 1L;
    private Usuario usuario;
    private String nombre;
    private String password;
    private final String llave = "58ef111e55611ac385c35fc7ca6ae5fd290111cac2286bd5fb023ae96aa48c2f47c98ae894cb11ef7f72eb20f843fd13f814cad94757b86509c274f0a040aca8";

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public LoginBean() {
        this.usuario = new Usuario();
    }

    public void validarPrimerIngreso() throws MessagingException, SQLException {
        //si usuario y password son correctos se manda el token
        UsuarioDao uDao = new UsuarioDaoImp();
        this.usuario.setPassword(llave + this.usuario.getPassword());
        this.usuario = uDao.loginPrimeraValidacion(this.usuario);
        if (this.usuario != null) {
            FacesMessage tokenMsg = null;
            tokenMsg = new FacesMessage(FacesMessage.SEVERITY_INFO, "¡Token enviado!", "Revisa tu correo electrónico");
            FacesContext.getCurrentInstance().addMessage(null, tokenMsg);
            //RandomCodeGenerator.generaCodigo();
            String token = RandomCodeGenerator.generaCodigo();
            System.out.println("*********************************");
            System.out.println("Se envia el token: " + token);
            System.out.println("*********************************");
            EnviarCorreoToken.correoToken(this.usuario.getCorreo(), token);
            VigenciaToken vt = new VigenciaToken();
            // Obtener la fecha y hora actual
            LocalDateTime fechaHoraActual = LocalDateTime.now();

            // Formatear la fecha y hora en un formato específico
            DateTimeFormatter formato = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            String fechaVigencia = fechaHoraActual.format(formato);
            vt.actualizarFechaVigenciaToken(token, fechaVigencia.substring(0, 19), this.usuario.getNombre());
            this.usuario.setToken("");
            RequestContext req = RequestContext.getCurrentInstance();
            req.execute("PF('dlgTokenUsr').show()");
        } else {
            FacesMessage errorMsg = null;
            errorMsg = new FacesMessage(FacesMessage.SEVERITY_ERROR, "¡Error de sesión!", "Usuario o password incorrectos...");
            FacesContext.getCurrentInstance().addMessage(null, errorMsg);
            this.usuario = new Usuario();
        }
    }

    public void login() throws IOException {
        RequestContext context = RequestContext.getCurrentInstance();
        @SuppressWarnings("UnusedAssignment")
        FacesMessage message = null;
        @SuppressWarnings("UnusedAssignment")
        boolean loggedIn = false;
        String ruta = "";

        UsuarioDao uDao = new UsuarioDaoImp();
        this.usuario.setPassword(llave + this.usuario.getPassword());
        this.usuario = uDao.login(this.usuario);

        if (this.usuario != null) {
            loggedIn = true;
            FacesContext.getCurrentInstance().getExternalContext().getSessionMap().put("usuario", this.usuario);
            message = new FacesMessage(FacesMessage.SEVERITY_INFO, "Bienvenido", this.usuario.getNombre());
            switch (this.usuario.getPerfil().getIdperfil()) {
                case 1:
                    //ruta = "/Views/Home.jsf";
                    ruta = "/WebAppEtiquetas/Views/Home.jsf";
                    break;
                case 2:
                    //ruta = "/Views/Sae.jsf";
                    ruta = "/WebAppEtiquetas/Views/Sae.jsf";
                    break;
                default:
                    //ruta = "/Views/Home.jsf";
                    ruta = "/WebAppEtiquetas/Views/Home.jsf";
                    break;

            }
            FacesContext.getCurrentInstance().addMessage(null, message);
            context.addCallbackParam("loggedIn", loggedIn);
            ExternalContext con = FacesContext.getCurrentInstance().getExternalContext();
            con.redirect(ruta);

        } else {
            loggedIn = false;
            message = new FacesMessage(FacesMessage.SEVERITY_WARN, "¡Error de sesión!", "Token incorrecto");
            FacesContext.getCurrentInstance().addMessage(null, message);
            this.usuario = new Usuario();

        }

        //context.addCallbackParam("ruta", ruta);
    }

    public void cerrarSesion() {
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
    }

}
