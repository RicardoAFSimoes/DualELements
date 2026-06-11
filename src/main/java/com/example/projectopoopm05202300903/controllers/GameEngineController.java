package com.example.projectopoopm05202300903.controllers;

import com.example.projectopoopm05202300903.SoundManager;
import com.example.projectopoopm05202300903.SoundManager.SoundType;

import com.example.projectopoopm05202300903.models.card.Card;
import com.example.projectopoopm05202300903.models.card.UnitCard;
import com.example.projectopoopm05202300903.models.enums.PlayerType;
import com.example.projectopoopm05202300903.models.exceptions.EmptyDeckException;
import com.example.projectopoopm05202300903.models.exceptions.InsufficientManaException;
import com.example.projectopoopm05202300903.models.GameEngine;
import com.example.projectopoopm05202300903.views.CardView;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.scene.Node;

/**
 * Controlador responsável pela arena principal do jogo.
 * Esta classe faz a ligação entre a interface gráfica JavaFX e o motor do jogo.
 *
 * Gere a apresentação das cartas, dos jogadores, do tabuleiro, do temporizador,
 * do registo de combate, do menu de pausa e da página de fim de jogo.
 */
public class GameEngineController {

    private GameEngine engine;

    @FXML private Label aiNameLabel;
    @FXML private Label aiHpLabel;
    @FXML private Label aiManaLabel;
    @FXML private HBox  aiHandBox;
    @FXML private Label aiDeckCountLabel;
    @FXML private Label aiTimerLabel;


    @FXML private HBox aiBoardBox;
    @FXML private HBox playerBoardBox;

    @FXML private Label playerNameLabel;
    @FXML private Label playerHpLabel;
    @FXML private Label playerManaLabel;
    @FXML private HBox  playerHandBox;
    @FXML private Label playerDeckCountLabel;
    @FXML private Label playerTimerLabel;

    @FXML private TextArea combatLogArea;
    @FXML private Button   endTurnButton;

    @FXML private StackPane pauseOverlay;

    private CardView  selectedHandView  = null;
    private UnitCard  selectedBoardUnit = null;
    private CardView  selectedBoardView = null;

    private Timeline turnTimer;
    private int timeLeft = 30;

    private boolean gameOverShown = false;
    private boolean paused = false;


    /**
     * Método executado automaticamente quando o ficheiro FXML é carregado.
     * Inicializa o motor do jogo, começa a partida, atualiza a interface,
     * inicia o temporizador e ativa o atalho do menu de pausa.
     */
    @FXML
    public void initialize() {
        engine = new GameEngine("Jogador", this::logMessage);
        try {
            engine.startGame();
        } catch (EmptyDeckException ex) {
            logMessage("Erro ao iniciar o jogo: " + ex.getMessage());
        }
        updateUI();
        startTurnTimer();
        setupPauseMenuShortcut();

        SoundManager.playSound(SoundType.OPENING, 3);
    }

    /**
     * Atualiza todos os elementos visuais da arena de acordo com o estado atual do jogo.
     * Atualiza dados dos jogadores, cartas, tabuleiro, botão de fim de turno
     * e verifica se a página de fim de jogo deve ser apresentada.
     */
    private void updateUI() {
        var humanPlayer = engine.getHumanPlayer();
        var aiPlayer    = engine.getAiPlayer();

        playerNameLabel.setText(humanPlayer.getName());
        playerHpLabel.setText("HP: " + humanPlayer.getCurrentHp() + "/" + humanPlayer.getMaxHp());
        playerManaLabel.setText("Mana: " + humanPlayer.getCurrentMana() + "/" + humanPlayer.getManaLimit());
        playerDeckCountLabel.setText("Deck: " + humanPlayer.getDeck().size());

        aiNameLabel.setText(aiPlayer.getName());
        aiHpLabel.setText("HP: " + aiPlayer.getCurrentHp() + "/" + aiPlayer.getMaxHp());
        aiManaLabel.setText("Mana: " + aiPlayer.getCurrentMana() + "/" + aiPlayer.getManaLimit());
        aiDeckCountLabel.setText("Deck: " + aiPlayer.getDeck().size());

        renderHand();
        renderBoards();

        endTurnButton.setDisable(engine.isGameOver() || !engine.isHumanTurn());

        if (engine.isGameOver() && !gameOverShown) {
            gameOverShown = true;
            showGameOverPage();
        }
    }

    /**
     * Desenha as cartas da mão do jogador e da inteligência artificial.
     * As cartas do jogador são apresentadas viradas para cima, enquanto as cartas
     * da IA são apresentadas viradas para baixo.
     */

    private void renderHand() {
        playerHandBox.getChildren().clear();
        for (Card card : engine.getHumanPlayer().getHand().getCards()) {
            CardView cardView = new CardView(card, false, false);
            boolean canAfford = card.getManaCost() <= engine.getHumanPlayer().getCurrentMana();
            if (!canAfford) cardView.setOpacity(0.45);
            cardView.setOnMouseClicked(event -> onHandCardClicked(card, cardView));
            playerHandBox.getChildren().add(cardView);
        }

        aiHandBox.getChildren().clear();
        for (Card aiCard : engine.getAiPlayer().getHand().getCards()) {
            CardView cardView = new CardView(aiCard, true, false);
            cardView.setCursor(javafx.scene.Cursor.DEFAULT);
            aiHandBox.getChildren().add(cardView);
        }
    }

    /**
     * Desenha as unidades presentes no tabuleiro.
     * Também associa eventos de clique às unidades do jogador e às unidades inimigas.
     */
    private void renderBoards() {
        playerBoardBox.getChildren().clear();
        for (UnitCard unit : engine.getBoard().getUnits(PlayerType.PLAYER)) {
            CardView cardView = new CardView(unit, false, true);
            if (unit.hasAttackedThisTurn()) cardView.setOpacity(0.6);
            cardView.setOnMouseClicked(event -> onPlayerBoardUnitClicked(cardView, unit));
            playerBoardBox.getChildren().add(cardView);
        }

        aiBoardBox.getChildren().clear();
        for (UnitCard unit : engine.getBoard().getUnits(PlayerType.AI)) {
            CardView cardView = new CardView(unit, false, true);
            cardView.setOnMouseClicked(event -> onEnemyUnitClicked(unit));
            aiBoardBox.getChildren().add(cardView);
        }

        aiHpLabel.setOnMouseClicked(event -> onAttackAiPlayerDirect());
        aiHpLabel.setCursor(selectedBoardUnit != null
                ? javafx.scene.Cursor.HAND : javafx.scene.Cursor.DEFAULT);
    }

    /**
     * Processa o clique numa carta da mão do jogador.
     * Verifica se a carta pode ser jogada, executa a animação e depois chama
     * o motor do jogo para aplicar o efeito da carta.
     *
     * @param card carta selecionada
     * @param cardView representação visual da carta selecionada
     */
    private void onHandCardClicked(Card card, CardView cardView) {
        if (paused || !engine.isHumanTurn() || engine.isGameOver()) return;

        clearBoardSelection();

        if (card.getManaCost() > engine.getHumanPlayer().getCurrentMana()) {
            logMessage("Mana insuficiente!");
            return;
        }

        endTurnButton.setDisable(true);
        playerHandBox.setDisable(true);

        playCardAnimation(cardView, () -> {
            try {
                SoundManager.playSound(SoundType.PLAY_CARD, 3);
                engine.playCardFromHand(card);
            } catch (InsufficientManaException e) {
                logMessage("Mana insuficiente!");
            } finally {
                playerHandBox.setDisable(false);
                updateUI();
            }
        });
    }

    /**
     * Executa uma animação visual quando uma carta é jogada.
     * A carta desloca-se, aumenta ligeiramente de tamanho e desaparece parcialmente
     * antes de a jogada ser aplicada.
     *
     * @param cardNode elemento visual da carta
     * @param onFinished ação a executar após o fim da animação
     */
    private void playCardAnimation(Node cardNode, Runnable onFinished) {
        double cardSceneX = cardNode.localToScene(cardNode.getBoundsInLocal()).getMinX();
        double cardSceneY = cardNode.localToScene(cardNode.getBoundsInLocal()).getMinY();

        double boardSceneX = playerBoardBox.localToScene(playerBoardBox.getBoundsInLocal()).getMinX()
                + playerBoardBox.getWidth() / 2;

        double boardSceneY = playerBoardBox.localToScene(playerBoardBox.getBoundsInLocal()).getMinY()
                + playerBoardBox.getHeight() / 2;

        TranslateTransition move = new TranslateTransition(Duration.millis(400), cardNode);
        move.setByX(boardSceneX - cardSceneX);
        move.setByY(boardSceneY - cardSceneY);

        ScaleTransition scale = new ScaleTransition(Duration.millis(400), cardNode);
        scale.setToX(1.2);
        scale.setToY(1.2);

        FadeTransition fade = new FadeTransition(Duration.millis(400), cardNode);
        fade.setToValue(0.15);

        ParallelTransition animation = new ParallelTransition(move, scale, fade);

        animation.setOnFinished(event -> {
            cardNode.setTranslateX(0);
            cardNode.setTranslateY(0);
            cardNode.setScaleX(1);
            cardNode.setScaleY(1);
            cardNode.setOpacity(1);

            onFinished.run();
        });

        animation.play();
    }

    /**
     * Processa o clique numa unidade do jogador no tabuleiro.
     * Permite selecionar uma unidade para atacar ou remover a seleção atual.
     *
     * @param cardView representação visual da unidade
     * @param unit unidade selecionada
     */
    private void onPlayerBoardUnitClicked(CardView cardView, UnitCard unit) {
        if (paused || !engine.isHumanTurn() || engine.isGameOver()) return;
        if (unit.hasAttackedThisTurn()) {
            logMessage(unit.getName() + " já atacou este turno.");
            return;
        }
        if (selectedBoardView != null) selectedBoardView.setSelected(false);

        if (selectedBoardView == cardView) {
            selectedBoardUnit = null;
            selectedBoardView = null;
        } else {
            selectedBoardUnit = unit;
            selectedBoardView = cardView;
            cardView.setSelected(true);
            logMessage("Seleccionado: " + unit.getName() + ". Clique num inimigo para atacar.");
        }
        renderBoards();
    }

    /**
     * Processa o ataque a uma unidade inimiga.
     *
     * @param target unidade inimiga que será atacada
     */
    private void onEnemyUnitClicked(UnitCard target) {
        if (paused || selectedBoardUnit == null || engine.isGameOver()) return;
        engine.processAttack(selectedBoardUnit, target);
        clearBoardSelection();
        updateUI();
    }

    /**
     * Processa o ataque direto ao jogador controlado pela IA.
     * O ataque direto só é permitido quando a IA não possui unidades no tabuleiro.
     */
    private void onAttackAiPlayerDirect() {
        if (paused || selectedBoardUnit == null || engine.isGameOver()) return;
        if (!engine.getBoard().getUnits(PlayerType.AI).isEmpty()) {
            logMessage("Não pode atacar o PC directamente enquanto tiver unidades no campo!");
            return;
        }
        engine.processAttack(selectedBoardUnit, engine.getAiPlayer());
        clearBoardSelection();
        updateUI();
    }

    /**
     * Termina o turno do jogador humano.
     * Depois de terminar o turno, o motor do jogo processa automaticamente
     * o turno da inteligência artificial.
     */
    @FXML
    private void handleEndTurn() {
        if (paused) return;

        clearBoardSelection();
        engine.endHumanTurn();
        updateUI();
        SoundManager.playSound(SoundType.BUTTON_CLICK, 2);

        if (!engine.isGameOver()) {
            startTurnTimer();
        } else if (turnTimer != null) {
            turnTimer.stop();
        }
    }

    /**
     * Limpa a seleção atual de cartas ou unidades no tabuleiro.
     */
    private void clearBoardSelection() {
        if (selectedBoardView != null) selectedBoardView.setSelected(false);
        selectedBoardUnit = null;
        selectedBoardView = null;
        selectedHandView  = null;
    }

    /**
     * Adiciona uma mensagem ao registo de combate da interface.
     *
     * @param message mensagem a apresentar no registo de combate
     */
    private void logMessage(String message) {
        Platform.runLater(() -> {
            combatLogArea.appendText(message + "\n");
            combatLogArea.setScrollTop(Double.MAX_VALUE);
        });
    }

    /**
     * Apresenta a página de fim de jogo.
     * A página é configurada com base no vencedor da partida e no resultado
     * obtido pelo jogador humano.
     */
    private void showGameOverPage() {
        Platform.runLater(() -> {
            try {
                var fxmlUrl = getClass().getResource(
                        "/com/example/projectopoopm05202300903/views/game-over.fxml"
                );

                if (fxmlUrl == null) {
                    logMessage("Erro: ficheiro game-over-view.fxml não encontrado.");
                    return;
                }

                Stage stage = (Stage) playerNameLabel.getScene().getWindow();

                boolean wasFullScreen = stage.isFullScreen();
                boolean wasMaximized = stage.isMaximized();

                double currentWidth = stage.getWidth();
                double currentHeight = stage.getHeight();

                FXMLLoader loader = new FXMLLoader(fxmlUrl);
                Parent root = loader.load();

                GameOverController controller = loader.getController();

                String winnerName = engine.getWinnerName();
                boolean playerWon = engine.getHumanPlayer().getName().equals(winnerName);

                controller.setResult(
                        winnerName,
                        playerWon,
                        engine.getHumanPlayer().getCurrentHp(),
                        engine.getAiPlayer().getCurrentHp()
                );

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

                stage.setTitle("Elemental Duels - Fim de Jogo");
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
                logMessage("Erro ao abrir página de fim de jogo: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }

    /**
     * Inicia ou reinicia o temporizador do turno.
     * Quando o tempo chega a zero, o turno do jogador humano termina automaticamente.
     */
    private void startTurnTimer() {
        if (turnTimer != null) {
            turnTimer.stop();
        }

        timeLeft = 30;
        updateTimerLabels();

        turnTimer = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            timeLeft--;
            updateTimerLabels();

            if (timeLeft <= 0) {
                turnTimer.stop();

                if (engine.isHumanTurn() && !engine.isGameOver()) {
                    logMessage("Tempo esgotado! O teu turno terminou automaticamente.");
                    handleEndTurn();
                }
            }
        }));

        turnTimer.setCycleCount(Timeline.INDEFINITE);
        turnTimer.play();
    }

    /**
     * Atualiza os textos dos temporizadores apresentados na interface.
     */
    private void updateTimerLabels() {
        if (engine.isHumanTurn()) {
            playerTimerLabel.setText("Tempo: " + timeLeft + "s");
            aiTimerLabel.setText("Tempo: -");
        } else {
            aiTimerLabel.setText("Tempo: " + timeLeft + "s");
            playerTimerLabel.setText("Tempo: -");
        }
    }

    /**
     * Configura os atalhos de teclado da arena.
     * A tecla ESC abre ou fecha o menu de pausa.
     * A tecla F11 alterna entre modo normal e ecrã inteiro.
     */
    private void setupPauseMenuShortcut() {
        Platform.runLater(() -> {
            Scene scene = playerNameLabel.getScene();

            if (scene == null) return;

            Stage stage = (Stage) scene.getWindow();

            // Isto impede o JavaFX de usar ESC para sair automaticamente do fullscreen.
            stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
            stage.setFullScreenExitHint("");

            scene.addEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED, event -> {
                if (event.getCode() == KeyCode.ESCAPE) {
                    togglePauseMenu();
                    event.consume();
                }

                if (event.getCode() == KeyCode.F11) {
                    stage.setFullScreen(!stage.isFullScreen());
                    stage.setFullScreenExitHint("");
                    event.consume();
                }
            });
        });
    }

    /**
     * Alterna entre jogo pausado e jogo em execução.
     */
    private void togglePauseMenu() {
        if (engine.isGameOver()) return;

        if (paused) {
            resumeGame();
        } else {
            pauseGame();
        }
    }

    /**
     * Pausa o jogo, apresenta o menu de pausa e interrompe o temporizador.
     */
    private void pauseGame() {
        paused = true;

        pauseOverlay.setVisible(true);
        pauseOverlay.setManaged(true);
        pauseOverlay.toFront();

        if (turnTimer != null) {
            turnTimer.pause();
        }

        endTurnButton.setDisable(true);
    }

    /**
     * Retoma o jogo, esconde o menu de pausa e volta a ativar o temporizador.
     */
    private void resumeGame() {
        paused = false;

        pauseOverlay.setVisible(false);
        pauseOverlay.setManaged(false);

        if (turnTimer != null && !engine.isGameOver()) {
            turnTimer.play();
        }

        endTurnButton.setDisable(engine.isGameOver() || !engine.isHumanTurn());
    }

    /**
     * Retoma a partida a partir do menu de pausa.
     */
    @FXML
    private void handleResumeGame() {
        SoundManager.playSound(SoundType.BUTTON_CLICK, 1);
        resumeGame();
    }

    /**
     * Reinicia a partida a partir do menu de pausa.
     */
    @FXML
    private void handleRestartGame() {
        SoundManager.playSound(SoundType.BUTTON_CLICK, 1);
        changeScene("/com/example/projectopoopm05202300903/views/game-arena.fxml");
    }

    /**
     * Encerra a aplicação a partir do menu de pausa.
     */
    @FXML
    private void handleExitApplication() {
        Platform.exit();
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
            Stage stage = (Stage) playerNameLabel.getScene().getWindow();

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
            });

            stage.setScene(scene);
            stage.show();

            if (wasFullScreen) {
                stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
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