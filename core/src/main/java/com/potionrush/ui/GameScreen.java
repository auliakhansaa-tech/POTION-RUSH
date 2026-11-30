
package com.potionrush.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.potionrush.brewing.Cauldron;
import com.potionrush.brewing.CauldronState;
import com.potionrush.brewing.Ingredient;
import com.potionrush.core.GameWorld;
import com.potionrush.core.ScreenState;
import com.potionrush.customer.Customer;

import java.util.ArrayList;
import java.util.List;

public class GameScreen extends InputAdapter implements Screen {

    public static final int WIDTH = 1280;
    public static final int HEIGHT = 720;

    private static final int SCALE = 2;

    private static final float[] ADVENTURER_CENTER_X = {310, 510, 710};
    private static final float ADVENTURER_FEET_Y = 300;
    private static final float ADVENTURER_WIDTH = 96;
    private static final float ADVENTURER_HEIGHT = 128;

    private static final float BUBBLE_OFFSET_X = 34;
    private static final float BUBBLE_Y = 62;
    private static final float BUBBLE_WIDTH = 80;
    private static final float BUBBLE_HEIGHT = 124;

    private static final int CAULDRON_SCALE = 3;
    private static final float[] CAULDRON_CENTER_X = {340, 570};
    private static final float CAULDRON_BOTTOM_Y = 532;
    private static final float CAULDRON_WIDTH = 144;
    private static final float CAULDRON_HEIGHT = 192;

    private static final float CRATE_X = 187;
    private static final float CRATE_BOTTOM_Y = 650;
    private static final float CRATE_WIDTH = 80;
    private static final float CRATE_HEIGHT = 114;
    private static final float CRATE_GAP = 22;

    private static final float RECIPE_BOARD_X = 855;
    private static final float RECIPE_BOARD_Y = 110;

    private static final float UNDO_X = 700;
    private static final float UNDO_Y = 596;
    private static final float UNDO_WIDTH = 100;
    private static final float UNDO_HEIGHT = 40;

    private static final float MESSAGE_X = 835;
    private static final float MESSAGE_Y = 510;
    private static final float MESSAGE_WIDTH = 400;

    private static final float TITLE_X = 232;
    private static final float TITLE_Y = 50;
    private static final int TITLE_SCALE = 4;

    private static final float START_X = 571;
    private static final float START_Y = 620;
    private static final float START_WIDTH = 138;
    private static final float START_HEIGHT = 72;

    private static final float BUTTON_X = 490;
    private static final float BUTTON_Y = 500;
    private static final float BUTTON_WIDTH = 300;
    private static final float BUTTON_HEIGHT = 80;

    private static final float DEFAULT_FONT_SIZE = 15f;
    private static final float MAX_DELTA = 0.1f;

    private static final Color OVERLAY = new Color(0, 0, 0, 0.6f);
    private static final Color BUTTON_COLOR = Color.valueOf("7a5fb0");
    private static final Color BAR_BACKGROUND = Color.valueOf("1a1424");
    private static final Color UNDO_COLOR = Color.valueOf("6b2f3a");
    private static final Color TITLE_GREEN = Color.valueOf("7bd88f");
    private static final Color CRIMSON = Color.valueOf("dc143c");
    private static final Color LIME_GREEN = Color.valueOf("32cd32");
    private static final Color GOLD = Color.valueOf("ffd700");

    private final GameWorld world;
    private final GameAssets assets;
    private final SoundManager soundManager;
    private final MusicManager musicManager;

    private final FitViewport viewport;
    private final ShapeRenderer shapes;
    private final SpriteBatch batch;
    private final BitmapFont font;

    private float stateTime = 0;
    private boolean startPressed = false;

    public GameScreen(GameAssets assets) {
        this.assets = assets;
        world = new GameWorld();

        soundManager = new SoundManager(assets);
        world.addListener(soundManager);

        musicManager = new MusicManager();

        viewport = new FitViewport(WIDTH, HEIGHT);
        shapes = new ShapeRenderer();
        batch = new SpriteBatch();

        font = new BitmapFont();
        font.getRegion().getTexture().setFilter(
            Texture.TextureFilter.Linear,
            Texture.TextureFilter.Linear
        );
        font.setUseIntegerPositions(false);
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(this);
    }

    @Override
    public void render(float delta) {
        float step = Math.min(delta, MAX_DELTA);
        world.update(step);
        stateTime = stateTime + step;

        ScreenUtils.clear(Color.BLACK);
        viewport.apply();
        shapes.setProjectionMatrix(viewport.getCamera().combined);
        batch.setProjectionMatrix(viewport.getCamera().combined);

        ScreenState state = world.getLayar();

        if (state == ScreenState.MAIN) {
            musicManager.play();
        } else {
            musicManager.stop();
        }

        if (state == ScreenState.MENU) {
            drawMenu();
        } else if (state == ScreenState.MAIN) {
            drawMainScreen();
        } else if (state == ScreenState.RINGKASAN) {
            drawSummary();
        } else if (state == ScreenState.GAME_OVER) {
            drawGameOver();
        }
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void pause() {
        musicManager.stop();
    }

    @Override
    public void resume() {
        if (world.getLayar() == ScreenState.MAIN) {
            musicManager.play();
        }
    }

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
        musicManager.stop();
    }

    @Override
    public void dispose() {
        shapes.dispose();
        batch.dispose();
        font.dispose();
        soundManager.dispose();
        musicManager.dispose();
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        Vector2 point = viewport.unproject(new Vector2(screenX, screenY));
        handleClick(point.x, HEIGHT - point.y);
        return true;
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {
        if (startPressed) {
            startPressed = false;
            Vector2 point = viewport.unproject(new Vector2(screenX, screenY));

            if (isInsideStart(point.x, HEIGHT - point.y)) {
                world.mulai();
            }
        }

        return true;
    }

    private void handleClick(float clickX, float clickY) {
        ScreenState state = world.getLayar();

        if (state == ScreenState.MENU) {
            if (isInsideStart(clickX, clickY)) {
                startPressed = true;
            }
        } else if (state == ScreenState.MAIN) {
            handleMainClick(clickX, clickY);
        } else if (state == ScreenState.RINGKASAN) {
            if (isInsideButton(clickX, clickY)) {
                world.lanjutHari();
            }
        } else if (state == ScreenState.GAME_OVER) {
            if (isInsideButton(clickX, clickY)) {
                world.keMenu();
            }
        }
    }

    private void handleMainClick(float clickX, float clickY) {
        for (int i = 0; i < GameWorld.MAKS_PETUALANG; i++) {
            if (isInside(
                clickX,
                clickY,
                adventurerX(i),
                adventurerY(),
                ADVENTURER_WIDTH,
                ADVENTURER_HEIGHT
            )) {
                world.klikPetualang(i);
                return;
            }
        }

        for (int i = 0; i < world.getKuali().size(); i++) {
            if (isInside(
                clickX,
                clickY,
                cauldronX(i),
                cauldronY(),
                CAULDRON_WIDTH,
                CAULDRON_HEIGHT
            )) {
                world.klikKuali(i);
                return;
            }
        }

        Ingredient[] ingredients = Ingredient.values();

        for (int i = 0; i < ingredients.length; i++) {
            if (isInside(
                clickX,
                clickY,
                crateX(i),
                crateY(),
                CRATE_WIDTH,
                CRATE_HEIGHT
            )) {
                world.klikBahan(ingredients[i]);
                return;
            }
        }

        if (isInside(clickX, clickY, UNDO_X, UNDO_Y, UNDO_WIDTH, UNDO_HEIGHT)) {
            world.undo();
        }
    }

    private boolean isInside(
        float clickX,
        float clickY,
        float boxX,
        float boxY,
        float width,
        float height
    ) {
        boolean insideHorizontally = clickX >= boxX && clickX <= boxX + width;
        boolean insideVertically = clickY >= boxY && clickY <= boxY + height;

        return insideHorizontally && insideVertically;
    }

    private boolean isInsideButton(float clickX, float clickY) {
        return isInside(
            clickX,
            clickY,
            BUTTON_X,
            BUTTON_Y,
            BUTTON_WIDTH,
            BUTTON_HEIGHT
        );
    }

    private boolean isInsideStart(float clickX, float clickY) {
        return isInside(
            clickX,
            clickY,
            START_X,
            START_Y,
            START_WIDTH,
            START_HEIGHT
        );
    }

    private float adventurerX(int index) {
        return ADVENTURER_CENTER_X[index] - ADVENTURER_WIDTH / 2;
    }

    private float adventurerY() {
        return ADVENTURER_FEET_Y - ADVENTURER_HEIGHT;
    }

    private float cauldronX(int index) {
        return CAULDRON_CENTER_X[index] - CAULDRON_WIDTH / 2;
    }

    private float cauldronY() {
        return CAULDRON_BOTTOM_Y - CAULDRON_HEIGHT;
    }

    private float crateX(int index) {
        return CRATE_X + index * (CRATE_WIDTH + CRATE_GAP);
    }

    private float crateY() {
        return CRATE_BOTTOM_Y - CRATE_HEIGHT;
    }

    private void drawDarkBackground() {
        batch.begin();
        batch.draw(assets.getBackground(), 0, 0);
        batch.end();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapes.begin(ShapeRenderer.ShapeType.Filled);
        rect(0, 0, WIDTH, HEIGHT, OVERLAY);
        rect(BUTTON_X, BUTTON_Y, BUTTON_WIDTH, BUTTON_HEIGHT, BUTTON_COLOR);
        shapes.end();
    }

    private void drawMenu() {
        batch.begin();
        batch.draw(assets.getMenuBackground(), 0, 0);
        sprite(assets.getTitleLogo(), TITLE_X, TITLE_Y, TITLE_SCALE);
        sprite(assets.getStartButton(startPressed), START_X, START_Y, SCALE);
        batch.end();
    }

    private void drawSummary() {
        int day = world.getSession().getHari();
        drawDarkBackground();

        batch.begin();

        textCentered("DAY " + day + " COMPLETE", WIDTH / 2f, 170, 56, TITLE_GREEN);

        textCentered(
            "Coins today: " + world.getKoinHariIni() + " / " + world.getTargetHari(),
            WIDTH / 2f,
            260,
            26,
            Color.WHITE
        );

        textCentered(
            "Adventurers served: " + world.getDilayaniHariIni(),
            WIDTH / 2f,
            310,
            26,
            Color.WHITE
        );

        textCentered(
            "Adventurers who left: " + world.getPergiHariIni(),
            WIDTH / 2f,
            360,
            26,
            Color.WHITE
        );

        textCentered(
            "Total coins: " + world.getSession().getKoin(),
            WIDTH / 2f,
            410,
            26,
            Color.WHITE
        );

        buttonLabel("GO TO DAY " + (day + 1));

        batch.end();
    }

    private void drawGameOver() {
        drawDarkBackground();

        batch.begin();

        textCentered("GAME OVER", WIDTH / 2f, 200, 72, CRIMSON);
        textCentered(world.getAlasanGameOver(), WIDTH / 2f, 280, 26, Color.WHITE);

        textCentered(
            "You reached day " + world.getSession().getHari(),
            WIDTH / 2f,
            340,
            26,
            Color.WHITE
        );

        textCentered(
            "Total coins: " + world.getSession().getKoin(),
            WIDTH / 2f,
            390,
            26,
            Color.WHITE
        );

        buttonLabel("BACK TO MENU");

        batch.end();
    }

    private void buttonLabel(String label) {
        textCentered(
            label,
            BUTTON_X + BUTTON_WIDTH / 2f,
            BUTTON_Y + 50,
            24,
            Color.WHITE
        );
    }

    private void drawMainScreen() {
        batch.begin();
        batch.draw(assets.getBackground(), 0, 0);
        batch.end();

        shapes.begin(ShapeRenderer.ShapeType.Filled);
        drawPatienceBars();
        rect(UNDO_X, UNDO_Y, UNDO_WIDTH, UNDO_HEIGHT, UNDO_COLOR);
        shapes.end();

        batch.begin();

        sprite(assets.getRecipeBoard(), RECIPE_BOARD_X, RECIPE_BOARD_Y, 1);
        drawAdventurers();
        drawCauldrons();
        drawCrates();
        drawHud();

        textCentered(
            "UNDO",
            UNDO_X + UNDO_WIDTH / 2,
            UNDO_Y + 27,
            18,
            Color.WHITE
        );

        textWrapped(
            world.getPesan(),
            MESSAGE_X,
            MESSAGE_Y,
            14,
            MESSAGE_WIDTH,
            Color.WHITE
        );

        batch.end();
    }

    private void drawHud() {
        text("Day " + world.getSession().getHari(), 50, 45, 22, Color.WHITE);
        text("Time: " + (int) world.getSisaWaktuHari() + " s", 170, 45, 22, Color.WHITE);

        text(
            "Coins today: " + world.getKoinHariIni() + " / " + world.getTargetHari(),
            380,
            45,
            22,
            Color.WHITE
        );

        text("Total coins: " + world.getSession().getKoin(), 700, 45, 22, Color.WHITE);
        text("Reputation: " + world.getSession().getReputasi(), 920, 45, 22, Color.WHITE);
    }

    private void drawAdventurers() {
        ArrayList<Customer> adventurers = world.getPetualang();

        for (int i = 0; i < adventurers.size(); i++) {
            Customer adventurer = adventurers.get(i);

            TextureRegion body = assets.getAdventurerFrame(
                adventurer.getJenis(),
                stateTime
            );

            sprite(body, adventurerX(i), adventurerY(), SCALE);

            float bubbleX = ADVENTURER_CENTER_X[i] + BUBBLE_OFFSET_X;

            assets.getOrderBubble().draw(
                batch,
                bubbleX,
                toScreenY(BUBBLE_Y) - BUBBLE_HEIGHT,
                BUBBLE_WIDTH,
                BUBBLE_HEIGHT
            );

            TextureRegion order = assets.getPotionIcon(adventurer.getPesanan());

            sprite(order, bubbleX + 8, BUBBLE_Y - 2, SCALE);
        }
    }

    private void drawPatienceBars() {
        ArrayList<Customer> adventurers = world.getPetualang();

        for (int i = 0; i < adventurers.size(); i++) {
            Customer adventurer = adventurers.get(i);

            float barX = ADVENTURER_CENTER_X[i] - 32;
            float barY = ADVENTURER_FEET_Y - ADVENTURER_HEIGHT - 12;
            float fillWidth = 64 * (float) adventurer.getPersenKesabaran();

            rect(barX, barY, 64, 12, BAR_BACKGROUND);
            rect(
                barX,
                barY,
                fillWidth,
                12,
                patienceColor(adventurer.getTingkatKesabaran())
            );
        }
    }

    private Color patienceColor(String level) {
        if (level.equals("HIJAU")) {
            return LIME_GREEN;
        } else if (level.equals("KUNING")) {
            return GOLD;
        } else {
            return CRIMSON;
        }
    }

    private void drawCauldrons() {
        ArrayList<Cauldron> cauldrons = world.getKuali();

        for (int i = 0; i < cauldrons.size(); i++) {
            Cauldron cauldron = cauldrons.get(i);
            float x = cauldronX(i);

            sprite(assets.getCauldronFrame(cauldron), x, cauldronY(), CAULDRON_SCALE);

            List<Ingredient> contents = cauldron.getIsi();

            for (int j = 0; j < contents.size(); j++) {
                sprite(
                    assets.getIngredientIcon(contents.get(j)),
                    x + CAULDRON_WIDTH + 8,
                    CAULDRON_BOTTOM_Y - 120 + j * 36,
                    1
                );
            }

            if (cauldron.getStatus() == CauldronState.SIAP) {
                sprite(
                    assets.getPotionIcon(cauldron.getHasil()),
                    x + CAULDRON_WIDTH + 8,
                    CAULDRON_BOTTOM_Y - 96,
                    SCALE
                );
            }
        }
    }

    private void drawCrates() {
        Ingredient[] ingredients = Ingredient.values();

        for (int i = 0; i < ingredients.length; i++) {
            float y = crateY();

            if (ingredients[i] == world.getBahanDipegang()) {
                y = y - 8;
            }

            sprite(assets.getCrate(ingredients[i]), crateX(i), y, SCALE);
        }
    }

    private float toScreenY(float topY) {
        return HEIGHT - topY;
    }

    private void sprite(TextureRegion region, float x, float topY, int scale) {
        float width = region.getRegionWidth() * scale;
        float height = region.getRegionHeight() * scale;

        batch.draw(
            region,
            Math.round(x),
            Math.round(toScreenY(topY) - height),
            width,
            height
        );
    }

    private void rect(float x, float topY, float width, float height, Color color) {
        shapes.setColor(color);
        shapes.rect(x, toScreenY(topY) - height, width, height);
    }

    private void text(
        String content,
        float x,
        float baselineY,
        float size,
        Color color
    ) {
        applyFont(size, color);

        font.draw(
            batch,
            content,
            x,
            toScreenY(baselineY) + font.getCapHeight()
        );
    }

    private void textWrapped(
        String content,
        float x,
        float baselineY,
        float size,
        float width,
        Color color
    ) {
        applyFont(size, color);

        font.draw(
            batch,
            content,
            x,
            toScreenY(baselineY) + font.getCapHeight(),
            width,
            Align.left,
            true
        );
    }

    private void textCentered(
        String content,
        float centerX,
        float baselineY,
        float size,
        Color color
    ) {
        applyFont(size, color);

        float areaWidth = WIDTH;

        font.draw(
            batch,
            content,
            centerX - areaWidth / 2f,
            toScreenY(baselineY) + font.getCapHeight(),
            areaWidth,
            Align.center,
            false
        );
    }

    private void applyFont(float size, Color color) {
        font.getData().setScale(size / DEFAULT_FONT_SIZE);
        font.setColor(color);
    }
}
