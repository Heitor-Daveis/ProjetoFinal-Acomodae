package br.edu.ifpr.pgua.eic.tads.service;

import br.edu.ifpr.pgua.eic.tads.models.entities.Usuario;
import br.edu.ifpr.pgua.eic.tads.models.entities.Usuario.TipoUsuario;
import io.javalin.http.Context;

public class AuthHandler {
    public boolean isLogged(Context ctx){
        Usuario usuario = ctx.sessionAttribute("usuario");
        return usuario != null;
    }

    public boolean isAnfitriao(Context ctx){
        Usuario usuario = ctx.sessionAttribute("usuario");

        if(usuario!= null){
            return usuario.getTipoUsuario() == TipoUsuario.Anfitriao;
        }
        return false;
    }
}
