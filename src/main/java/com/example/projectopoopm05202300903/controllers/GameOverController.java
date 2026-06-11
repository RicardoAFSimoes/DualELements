package com.example.projectopoopm05202300903.controllers;

import com.example.projectopoopm05202300903.SoundManager;
import com.example.projectopoopm05202300903.SoundManager.SoundType;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Controlador responsável pela página de fim de jogo.
 * Esta classe apresenta o resultado da partida, indicando se o jogador venceu
 * ou perdeu, mostra informação final sobre os pontos de vida e permite
 * jogar novamente ou voltar ao menu inicial.
 */
public class GameOverController {
    @FXML private Label resultTitleLabel;
    @FXML private Label resultMessageLabel;
    @FXML private Label winnerLabel;
    @FXML private Label playerHpLabel;
    @FXML private Label aiHpLabel;

    private boolean playerWon;

    /**
     * Define e apresenta o resultado final da partida.
     * O texto, a cor do título e o som reproduzido dependem do resultado
     * obtido pelo jogador humano.
     *
     * @param winnerName nome do vencedor da partida
     * @param playerWon true se o jogador humano venceu, false caso contrário
     * @param playerHp pontos de vida finais do jogador humano
     * @param aiHp pontos de vida finais da inteligência artificial
     */
    public void setResult(String winnerName, boolean playerWon, int playerHp, int aiHp) {
        this.playerWon = playerWon;

        if (playerWon) {
            SoundManager.playSound(SoundType.WIN, 3);
            resultTitleLabel.setText("VITÓRIA!");
            resultTitleLabel.setTextFill(javafx.scene.paint.Color.web("#51cf66"));
            resultMessageLabel.setText("Parabéns, " + winnerName + "! Venceste o duelo!");
        } else {
            SoundManager.playSound(SoundType.DEFEAT, 3);
            resultTitleLabel.setText("DERROTA!");
            resultTitleLabel.setTextFill(javafx.scene.paint.Color.web("#ff6b6b"));
            resultMessageLabel.setText("O PC venceu desta vez...");
        }

        winnerLabel.setText("Vencedor: " + winnerName);
        playerHpLabel.setText("HP Jogador: " + playerHp);
        aiHpLabel.setText("HP PC: " + aiHp);
    }

    /**
     * Inicia uma nova partida a partir da página de fim de jogo.
     */
    @FXML
    private void handlePlayAgain() {
        SoundManager.playSound(SoundType.BUTTON_CLICK, 2);
        changeScene("/com/example/projectopoopm05202300903/views/game-arena.fxml");
    }

    /**
     * Volta para o menu inicial a partir da página de fim de jogo.
     */
    @FXML
    private void handleBackToMenu() {
        SoundManager.playSound(SoundType.BUTTON_CLICK, 2);
        changeScene("/com/example/projectopoopm05202300903/views/main-menu.fxml");
    }

    /**
     * Muda a cena atual para o ficheiro FXML indicado.
     * Mantém o tamanho da janela e tenta preservar o estado de ecrã inteiro
     * ou maximizado.
     *
     * @param fxmlPath caminho do ficheiro FXML a carregar
     */
    private void changeScene(String fxmlPath) {
        try {
            Stage stage = (Stage) resultTitleLabel.getScene().getWindow();

            boolean wasFullScreen = stage.isFullScreen();
            boolean wasMaximized = stage.isMaximized();

            double currentWidth = stage.getWidth();
            double currentHeight = stage.getHeight();

            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            Scene scene = new Scene(root, currentWidth, currentHeight);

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

            stage.setScene(scene);
            stage.show();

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
            System.out.println("Erro ao mudar de página: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
