
package com.potionrush.ui;

import com.badlogic.gdx.audio.Sound;
import com.potionrush.core.GameEvent;
import com.potionrush.core.GameEventListener;

public class SoundManager implements GameEventListener {

    private final GameAssets assets;
    private boolean soundEnabled = true;

    private static final float DEFAULT_VOLUME = 1.0f;
    private static final float LOUD_VOLUME = 1.0f;

    public SoundManager(GameAssets assets) {
        this.assets = assets;
    }

    @Override
    public void onGameEvent(GameEvent event) {
        if (!soundEnabled) {
            return;
        }

        Sound sound = assets.getSound(event);

        if (sound == null) {
            return;
        }

        float volume = getVolume(event);
        sound.play(volume);
    }

    private float getVolume(GameEvent event) {
        switch (event) {
            case BUTTON_CLICKED:
            case INGREDIENT_PICKED:
            case INGREDIENT_ADDED:
            case INGREDIENT_REMOVED:
            case ITEM_DISCARDED:
                return LOUD_VOLUME;

            case BOILING_STARTED:
            case CUSTOMER_ARRIVED:
            case CUSTOMER_LEFT:
            case MISTAKE:
                return LOUD_VOLUME;

            case POTION_READY:
            case CUSTOMER_SERVED:
            case DAY_COMPLETE:
            case GAME_OVER:
                return DEFAULT_VOLUME;

            default:
                return DEFAULT_VOLUME;
        }
    }

    public void setSoundEnabled(boolean enabled) {
        this.soundEnabled = enabled;
    }

    public boolean isSoundEnabled() {
        return soundEnabled;
    }

    public void dispose() {
        // Sound dikelola oleh GameAssets.
    }
}
