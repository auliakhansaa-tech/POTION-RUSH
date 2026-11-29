package com.potionrush;

import com.badlogic.gdx.Game;
import com.potionrush.ui.GameAssets;
import com.potionrush.ui.GameScreen;

public class PotionRushGame extends Game {

    private GameAssets assets;
    private GameScreen gameScreen;

    @Override
    public void create() {
        assets = new GameAssets();

        gameScreen = new GameScreen(assets);
        setScreen(gameScreen);
    }

    @Override
    public void dispose() {
        super.dispose();
        if (gameScreen != null) {
            gameScreen.dispose();
        }
        if (assets != null) {
            assets.dispose();
        }
    }
}
