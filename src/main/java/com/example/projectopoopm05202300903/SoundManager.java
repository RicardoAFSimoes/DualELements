package com.example.projectopoopm05202300903;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.media.AudioClip;
import javafx.util.Duration;

import java.util.HashMap;
import java.util.Map;

/**
 * Classe responsável pela gestão dos efeitos sonoros da aplicação.
 * Esta classe centraliza o carregamento e a reprodução dos sons utilizados no jogo,
 * evitando que a lógica de áudio fique repetida em várias partes do projeto.
 */
public class SoundManager {

    /**
     * Enumeração que identifica os diferentes tipos de sons utilizados no jogo.
     * Cada valor representa um momento específico onde pode ser reproduzido
     * um efeito sonoro.
     */
    public enum SoundType {
        OPENING,
        BUTTON_CLICK,
        PLAY_CARD,
        WIN,
        DEFEAT
    }

    private static final Map<SoundType, AudioClip> sounds = new HashMap<>();
    private static boolean loaded = false;

    /**
     * Carrega um ficheiro de som a partir da pasta de recursos da aplicação.
     * Caso o ficheiro não seja encontrado, é apresentada uma mensagem na consola.
     *
     * @param fileName nome do ficheiro de som a carregar
     * @return AudioClip correspondente ao ficheiro carregado, ou null caso não exista
     */
    private static AudioClip loadSound(String fileName) {
        var resource = SoundManager.class.getResource(
                "/com/example/projectopoopm05202300903/sounds/" + fileName
        );

        if (resource == null) {
            System.out.println("Sound file not found: " + fileName);
            return null;
        }

        return new AudioClip(resource.toExternalForm());
    }

    /**
     * Carrega todos os sons utilizados pela aplicação.
     * O carregamento só é feito uma vez, evitando que os mesmos ficheiros
     * sejam carregados repetidamente durante a execução do jogo.
     */
    public static void loadSounds() {
        if (loaded) return;

        sounds.put(SoundType.OPENING, loadSound("opening_sound.mp3"));
        sounds.put(SoundType.BUTTON_CLICK, loadSound("click_effect.mp3"));
        sounds.put(SoundType.PLAY_CARD, loadSound("play_card_sound.mp3"));
        sounds.put(SoundType.WIN, loadSound("winner_sound.mp3"));
        sounds.put(SoundType.DEFEAT, loadSound("defeat_sound.mp3"));

        loaded = true;
    }

    /**
     * Reproduz um som associado ao tipo indicado.
     * Antes da reprodução, garante que os sons já foram carregados.
     * Caso seja definido um tempo maior que zero, o som é interrompido
     * após esse número de segundos.
     *
     * @param soundType tipo de som a reproduzir
     * @param secondsToPlay duração máxima da reprodução em segundos
     */
    public static void playSound(SoundType soundType, double secondsToPlay) {
        loadSounds();

        AudioClip sound = sounds.get(soundType);

        if (sound == null) {
            System.out.println("Sound is null: " + soundType);
            return;
        }

        sound.play();

        if (secondsToPlay > 0) {
            Timeline stopTimer = new Timeline(
                    new KeyFrame(Duration.seconds(secondsToPlay), event -> sound.stop())
            );

            stopTimer.play();
        }
    }
}