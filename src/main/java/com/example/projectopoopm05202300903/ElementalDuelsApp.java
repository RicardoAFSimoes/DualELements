package com.example.projectopoopm05202300903;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;

import java.io.IOException;


/**
 * Classe principal da aplicação JavaFX Elemental Duels.
 * Esta classe é responsável por carregar a interface inicial do jogo
 * e definir a janela principal da aplicação.
 */
public class ElementalDuelsApp extends Application {
    /**
     * Método chamado automaticamente pelo JavaFX ao iniciar a aplicação.
     * Carrega o ficheiro FXML do menu inicial, cria a cena principal
     * e define os atalhos de teclado para o modo de ecrã inteiro.
     *
     * @param stage janela principal da aplicação
     * @throws IOException caso ocorra um erro ao carregar o ficheiro FXML
     */
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(
                ElementalDuelsApp.class.getResource("/com/example/projectopoopm05202300903/views/main-menu.fxml")
        );

        Scene scene = new Scene(fxmlLoader.load(), 600, 400);

        /*
         * Define atalhos de teclado para a janela principal:
         * F11 alterna entre modo normal e ecrã inteiro.
         * ESC sai do modo de ecrã inteiro, caso esteja ativo.
         */
        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.F11) {
                stage.setFullScreenExitHint("");
                stage.setFullScreen(!stage.isFullScreen());
            }
            else if (event.getCode() == KeyCode.ESCAPE) {
                if (stage.isFullScreen()) {
                    stage.setFullScreen(false);
                }
            }
        });

        stage.setTitle("Elemental Duels - Menu");
        stage.setScene(scene);
        stage.show();
    }
}
