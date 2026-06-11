package com.example.projectopoopm05202300903.controllers;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Controlador responsável pelo menu inicial do jogo.
 * Esta classe gere as ações realizadas na primeira janela da aplicação,
 * nomeadamente iniciar uma nova partida ou sair do jogo.
 */
public class ElementalDuelsController {
    /**
     * Método executado quando o utilizador clica no botão para criar um novo jogo.
     * Carrega a interface da arena de jogo, mantém o tamanho atual da janela
     * e preserva o estado de ecrã inteiro ou maximizado, caso esteja ativo.
     *
     * @param event evento gerado pelo clique no botão
     */
    @FXML
    protected void onCreateNewGameClick(ActionEvent event) {
        try {
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

            boolean wasFullScreen = stage.isFullScreen();
            boolean wasMaximized = stage.isMaximized();

            double currentWidth = stage.getWidth();
            double currentHeight = stage.getHeight();

            FXMLLoader fxmlLoader = new FXMLLoader(
                    ElementalDuelsController.class.getResource(
                            "/com/example/projectopoopm05202300903/views/game-arena.fxml"
                    )
            );

            Parent root = fxmlLoader.load();

            Scene scene = new Scene(root, currentWidth, currentHeight);

            /*
             * Define atalhos de teclado para a arena:
             * F11 alterna entre modo normal e ecrã inteiro.
             * ESC sai do modo de ecrã inteiro, caso esteja ativo.
             */
            scene.setOnKeyPressed(keyEvent -> {
                if (keyEvent.getCode() == KeyCode.F11) {
                    stage.setFullScreen(!stage.isFullScreen());
                    stage.setFullScreenExitHint("");
                }
                else if (keyEvent.getCode() == KeyCode.ESCAPE) {
                    if (stage.isFullScreen()) {
                        stage.setFullScreen(false);
                    }
                }
            });

            stage.setTitle("Elemental Duels - Arena");
            stage.setScene(scene);
            stage.show();

            /*
             * Repõe o estado anterior da janela depois de carregar a nova cena.
             */
            if (wasFullScreen) {
                stage.setFullScreenExitHint("");
                stage.setFullScreen(true);
            } else if (wasMaximized) {
                Platform.runLater(() -> {
                    stage.setMaximized(false);
                    stage.setMaximized(true);
                });
            }

        } catch (IOException e) {
            System.err.println("Error loading GameArena.fxml: " + e.getMessage());
            e.printStackTrace();
        }
    }


    /**
     * Método executado quando o utilizador clica no botão para sair do jogo.
     * Encerra a aplicação JavaFX.
     *
     * @param event evento gerado pelo clique no botão
     */
    @FXML
    protected void onExitGameClick(ActionEvent event) {
        Platform.exit();
    }
}
