package br.edu.ifpr.pgua.eic.tads;

import br.edu.ifpr.pgua.eic.tads.controllers.HospedagemController;
import br.edu.ifpr.pgua.eic.tads.controllers.IndexController;
import br.edu.ifpr.pgua.eic.tads.controllers.ReservaController;
import br.edu.ifpr.pgua.eic.tads.controllers.UsuarioController;
import br.edu.ifpr.pgua.eic.tads.models.FabricaConexoes;
import br.edu.ifpr.pgua.eic.tads.models.daos.HospedagemDao;
import br.edu.ifpr.pgua.eic.tads.models.daos.HospedagemDaoImpl;
import br.edu.ifpr.pgua.eic.tads.models.daos.ReservaDao;
import br.edu.ifpr.pgua.eic.tads.models.daos.ReservaDaoImpl;
import br.edu.ifpr.pgua.eic.tads.models.daos.UsuarioDao;
import br.edu.ifpr.pgua.eic.tads.models.daos.UsuarioDaoImpl;
import br.edu.ifpr.pgua.eic.tads.models.repositories.HospedagemRepository;
import br.edu.ifpr.pgua.eic.tads.models.repositories.HospedagemRepositoryImpl;
import br.edu.ifpr.pgua.eic.tads.models.repositories.ReservaRepository;
import br.edu.ifpr.pgua.eic.tads.models.repositories.ReservaRepositoryImpl;
import br.edu.ifpr.pgua.eic.tads.models.repositories.UsuarioRepository;
import br.edu.ifpr.pgua.eic.tads.models.repositories.UsuarioRepositoryImpl;
import br.edu.ifpr.pgua.eic.tads.service.AuthHandler;
import br.edu.ifpr.pgua.eic.tads.utils.JavalinUtils;
import io.javalin.Javalin;

/**
 * Hello world!
 *
 */
public class App {

    public static void main( String[] args ){
        var app = JavalinUtils.makeApp(8181);
        IndexController indexController = new IndexController(); 

        UsuarioDao usuarioDao = new UsuarioDaoImpl(FabricaConexoes.getInstance());
        HospedagemDao hospedagemDao = new HospedagemDaoImpl(FabricaConexoes.getInstance());
        ReservaDao reservaDao = new ReservaDaoImpl(FabricaConexoes.getInstance());

        UsuarioRepository usuarioRepository = new UsuarioRepositoryImpl(usuarioDao);
        HospedagemRepository hospedagemRepository = new HospedagemRepositoryImpl(hospedagemDao, usuarioDao);
        ReservaRepository reservaRepository = new ReservaRepositoryImpl(reservaDao, hospedagemDao, usuarioDao);

        UsuarioController usuarioController = new UsuarioController(usuarioRepository, usuarioDao);
        HospedagemController hospedagemController = new HospedagemController(hospedagemRepository, usuarioRepository);
        ReservaController reservaController = new ReservaController(reservaRepository, hospedagemRepository);


        AuthHandler authHandler = new AuthHandler();

        app.before("/hospedagens/cadastro", ctx -> {
            if(!authHandler.isAnfitriao(ctx)) {
                ctx.status(403).redirect("/usuarios/login");
                ctx.skipRemainingHandlers();
            }
        });

        app.before("/usuarios/lista", ctx -> {
            if(!authHandler.isAnfitriao(ctx)) {
                ctx.redirect("/usuarios/login");
                ctx.skipRemainingHandlers();
            }
        });

        app.get("/", indexController::get);
        app.get("/hospedagens/hospedagem", hospedagemController::listar);

        app.get("/usuarios/cadastro", usuarioController::get);
        app.post("/usuarios/cadastro", usuarioController::post);
        app.get("/usuarios/login", usuarioController::paginaLogin);
        app.post("/usuarios/login", usuarioController::autenticar);
        app.get("/usuarios/logout", usuarioController::getLogout);

        app.get("/usuarios/atualizar", usuarioController::getAtualizar);
        app.post("/usuarios/atualizar", usuarioController::postAtualizar);
        app.get("/usuarios/remover", usuarioController::getRemover);
        
        app.get("/usuarios/lista", usuarioController::listar);
        app.get("/hospedagens/cadastro", hospedagemController::get);
        app.post("/hospedagens/cadastro", hospedagemController::post);

        app.get("/hospedagens/atualizar/{id}", hospedagemController::getAtualizar);
        app.post("/hospedagens/atualizar/{id}", hospedagemController::postAtualizar);
        app.get("/hospedagens/remover/{id}", hospedagemController::getRemover);

        app.get("/reservas/cadastro", reservaController::get);
        app.post("/reservas/cadastro", reservaController::post);
        app.get("/reservas/lista", reservaController::listar);

        app.post("/reservas/status/{id}", reservaController::postAtualizarStatus);
        app.get("/reservas/remover/{id}", reservaController::getRemover);
    
    }

}
