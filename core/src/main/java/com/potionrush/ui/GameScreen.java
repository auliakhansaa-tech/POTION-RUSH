package com.potionrush.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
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
import com.potionrush.core.GameEvent;
import com.potionrush.core.GameEventListener;
import com.potionrush.core.GameWorld;
import com.potionrush.core.ScreenState;
import com.potionrush.customer.Customer;
import com.potionrush.network.AuthValidator;
import com.potionrush.network.BackendClient;
import com.potionrush.network.LeaderboardEntry;
import com.potionrush.network.PlayerData;

import java.util.ArrayList;
import java.util.List;

public class GameScreen extends InputAdapter implements Screen, GameEventListener {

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
    private static final float UNDO_Y = 618;
    private static final float UNDO_WIDTH = 90;
    private static final float UNDO_HEIGHT = 30;

    // Tombol buang item (ramuan/bahan) diletakkan tepat di dekat tombol UNDO
    private static final float DISCARD_X = 708;
    private static final float DISCARD_Y = 488;
    private static final float DISCARD_WIDTH = 96;
    private static final float DISCARD_HEIGHT = 104;

    private static final float MESSAGE_X = 835;
    private static final float MESSAGE_Y = 510;
    private static final float MESSAGE_WIDTH = 400;

    private static final float TITLE_X = 232;
    private static final float TITLE_Y = 50;
    private static final int TITLE_SCALE = 4;

    private static final float MENU_BUTTON_W = 190;
    private static final float MENU_LEFT_X = 444;
    private static final float MENU_RIGHT_X = 646;
    private static final float MENU_CENTER_X = 545;
    private static final float MENU_TOP_Y = 592;
    private static final float MENU_TOP_H = 52;
    private static final float MENU_BOTTOM_Y = 652;
    private static final float MENU_BOTTOM_H = 44;

    private static final float LOGIN_CARD_X = 365;
    private static final float LOGIN_CARD_Y = 105;
    private static final float LOGIN_CARD_W = 550;
    private static final float LOGIN_CARD_H = 515;

    private static final float USER_INPUT_X = 420;
    private static final float USER_INPUT_Y = 225;
    private static final float USER_INPUT_W = 440;
    private static final float USER_INPUT_H = 46;

    private static final float PASS_INPUT_X = 420;
    private static final float PASS_INPUT_Y = 320;
    private static final float PASS_INPUT_W = 358;
    private static final float PASS_INPUT_H = 46;

    private static final float PASS_TOGGLE_X = 786;
    private static final float PASS_TOGGLE_Y = 320;
    private static final float PASS_TOGGLE_W = 74;
    private static final float PASS_TOGGLE_H = 46;

    private static final float LOGIN_SUBMIT_X = 420;
    private static final float LOGIN_SUBMIT_Y = 485;
    private static final float LOGIN_SUBMIT_W = 205;
    private static final float LOGIN_SUBMIT_H = 48;

    private static final float REGISTER_SUBMIT_X = 655;
    private static final float REGISTER_SUBMIT_Y = 485;
    private static final float REGISTER_SUBMIT_W = 205;
    private static final float REGISTER_SUBMIT_H = 48;

    private static final float LOGIN_BACK_X = 540;
    private static final float LOGIN_BACK_Y = 552;
    private static final float LOGIN_BACK_W = 200;
    private static final float LOGIN_BACK_H = 42;

    private static final float LB_PANEL_X = 215;
    private static final float LB_PANEL_Y = 60;
    private static final float LB_PANEL_W = 850;
    private static final float LB_PANEL_H = 600;

    private static final float LB_REFRESH_X = 410;
    private static final float LB_REFRESH_Y = 588;
    private static final float LB_REFRESH_W = 200;
    private static final float LB_REFRESH_H = 46;

    private static final float LB_BACK_X = 670;
    private static final float LB_BACK_Y = 588;
    private static final float LB_BACK_W = 200;
    private static final float LB_BACK_H = 46;

    private static final float BUTTON_X = 490;
    private static final float BUTTON_Y = 480;
    private static final float BUTTON_WIDTH = 300;
    private static final float BUTTON_HEIGHT = 72;

    private static final float SECONDARY_BTN_X = 530;
    private static final float SECONDARY_BTN_Y = 576;
    private static final float SECONDARY_BTN_W = 220;
    private static final float SECONDARY_BTN_H = 48;

    private static final float PAUSE_X = 1192;
    private static final float PAUSE_Y = 12;
    private static final float PAUSE_W = 72;
    private static final float PAUSE_H = 40;
    private static final float PAUSE_RESUME_Y = 330;
    private static final float PAUSE_MENU_Y = 426;

    private static final float SUMMARY_LEADERBOARD_X = 430;
    private static final float SUMMARY_MENU_X = 650;
    private static final float SUMMARY_ROW_Y = 576;
    private static final float SUMMARY_ROW_W = 200;
    private static final float SUMMARY_ROW_H = 48;

    private static final float DEFAULT_FONT_SIZE = 38f;
    private static final float MAX_DELTA = 0.1f;
    private static final int LEADERBOARD_LIMIT = 10;

    private static final Color OVERLAY = new Color(0, 0, 0, 0.65f);
    private static final Color PANEL_BG = Color.valueOf("3a271a");
    private static final Color INPUT_BG = Color.valueOf("1f150e");
    private static final Color INPUT_ACTIVE = Color.valueOf("3d2a1c");
    private static final Color ROW_ALT = new Color(1f, 1f, 1f, 0.05f);
    private static final Color ROW_SELF = new Color(0.85f, 0.6f, 0.2f, 0.25f);
    private static final Color BUTTON_COLOR = Color.valueOf("b5673a");
    private static final Color BUTTON_SECONDARY = Color.valueOf("5c3a24");
    private static final Color BUTTON_GREEN = Color.valueOf("4f7a3a");
    private static final Color BAR_BACKGROUND = Color.valueOf("1a1424");
    private static final Color TITLE_GREEN = Color.valueOf("7bd88f");
    private static final Color CRIMSON = Color.valueOf("dc143c");
    private static final Color SOFT_RED = Color.valueOf("ff6b6b");
    private static final Color LIME_GREEN = Color.valueOf("32cd32");
    private static final Color GOLD = Color.valueOf("ffd700");
    private static final Color SILVER = Color.valueOf("d0d7de");
    private static final Color BRONZE = Color.valueOf("e09145");
    private static final Color MUTED_TEXT = Color.valueOf("c4bdd6");
    private static final Color BUTTON_TEXT = Color.valueOf("fff1d6");
    private static final Color BUTTON_OUTLINE = Color.valueOf("2b1d14");

    private final GameWorld world;
    private final GameAssets assets;
    private final SoundManager soundManager;
    private final MusicManager musicManager;
    private final BackendClient backendClient;

    private final FitViewport viewport;
    private final ShapeRenderer shapes;
    private final SpriteBatch batch;
    private final BitmapFont font;

    private float stateTime = 0;
    private boolean startPressed = false;

    // Auth & online progress state
    private PlayerData currentPlayer = null;
    private final StringBuilder usernameInput = new StringBuilder();
    private final StringBuilder passwordInput = new StringBuilder();
    private boolean editingPassword = false;
    private boolean showPassword = false;
    private boolean authBusy = false;
    private String authStatusMessage = "";
    private Color authStatusColor = MUTED_TEXT;

    // Save status & leaderboard state
    private String saveStatusMessage = "";
    private Color saveStatusColor = MUTED_TEXT;
    private List<LeaderboardEntry> leaderboardEntries = new ArrayList<>();
    private boolean leaderboardLoading = false;
    private String leaderboardMessage = "";

    public GameScreen(GameAssets assets) {
        this.assets = assets;
        world = new GameWorld();

        soundManager = new SoundManager(assets);
        world.addListener(soundManager);
        world.addListener(this);

        musicManager = new MusicManager();
        backendClient = new BackendClient();

        viewport = new FitViewport(WIDTH, HEIGHT);
        shapes = new ShapeRenderer();
        batch = new SpriteBatch();

        font = assets.getFont();
        font.setUseIntegerPositions(false);
    }

    @Override
    public void onGameEvent(GameEvent event) {
        if (event == GameEvent.DAY_COMPLETE) {
            handleAutoSaveOnDayComplete();
        } else if (event == GameEvent.GAME_OVER) {
            handleGameOverOnline();
        }
    }

    private void handleAutoSaveOnDayComplete() {
        if (currentPlayer == null) {
            saveStatusMessage = "Guest mode - login from Menu to save progress & join leaderboard.";
            saveStatusColor = MUTED_TEXT;
            return;
        }

        int completedDay = world.getSession().getHari();
        int dayCoins = world.getKoinHariIni();
        int totalCoins = world.getSession().getKoin();
        int reputation = world.getSession().getReputasi();

        saveStatusMessage = "Auto-saving progress...";
        saveStatusColor = GOLD;

        backendClient.saveProgress(
            currentPlayer.getUsername(),
            completedDay,
            dayCoins,
            totalCoins,
            reputation,
            new BackendClient.ApiCallback<PlayerData>() {
                @Override
                public void onSuccess(PlayerData updated) {
                    currentPlayer = updated;
                    saveStatusMessage = "Progress auto-saved! Best: Day "
                        + updated.getHighestDay()
                        + " (" + updated.getHighestDayCoins() + " coins)";
                    saveStatusColor = TITLE_GREEN;
                }

                @Override
                public void onError(String message) {
                    saveStatusMessage = "Auto-save failed: " + message;
                    saveStatusColor = SOFT_RED;
                }
            }
        );
    }

    private void handleGameOverOnline() {
        if (currentPlayer == null) {
            saveStatusMessage = "";
            return;
        }

        saveStatusMessage = "Run ended. Only completed days count on the leaderboard.";
        saveStatusColor = MUTED_TEXT;

        backendClient.clearProgress(
            currentPlayer.getUsername(),
            new BackendClient.ApiCallback<PlayerData>() {
                @Override
                public void onSuccess(PlayerData updated) {
                    currentPlayer = updated;
                }

                @Override
                public void onError(String message) {
                    // Keep gameplay responsive even if backend is unreachable
                }
            }
        );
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
        } else if (state == ScreenState.PAUSE) {
            musicManager.pause();
        } else {
            musicManager.stop();
        }

        if (state == ScreenState.MENU) {
            drawMenu();
        } else if (state == ScreenState.LOGIN) {
            drawLoginScreen();
        } else if (state == ScreenState.LEADERBOARD) {
            drawLeaderboardScreen();
        } else if (state == ScreenState.MAIN) {
            drawMainScreen();
        } else if (state == ScreenState.PAUSE) {
            drawPauseScreen();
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
        soundManager.dispose();
        musicManager.dispose();
    }

    @Override
    public boolean keyDown(int keycode) {
        if (world.getLayar() == ScreenState.LOGIN) {
            if (keycode == Input.Keys.ESCAPE) {
                world.keMenu();
                return true;
            }
            if (authBusy) {
                return true;
            }
            if (keycode == Input.Keys.TAB) {
                editingPassword = !editingPassword;
                return true;
            }
            if (keycode == Input.Keys.BACKSPACE) {
                StringBuilder active = editingPassword ? passwordInput : usernameInput;
                if (active.length() > 0) {
                    active.deleteCharAt(active.length() - 1);
                }
                return true;
            }
            if (keycode == Input.Keys.ENTER) {
                if (!editingPassword) {
                    editingPassword = true;
                } else {
                    submitAuth(false);
                }
                return true;
            }
            return true;
        }

        if (world.getLayar() == ScreenState.LEADERBOARD && keycode == Input.Keys.ESCAPE) {
            closeLeaderboard();
            return true;
        }

        return false;
    }

    @Override
    public boolean keyTyped(char character) {
        if (world.getLayar() != ScreenState.LOGIN || authBusy) {
            return false;
        }

        if (character == ' ') {
            authStatusMessage = "Spaces are not allowed in username or password.";
            authStatusColor = SOFT_RED;
            return true;
        }

        if (character >= 33 && character <= 126) {
            StringBuilder active = editingPassword ? passwordInput : usernameInput;
            int maxLen = editingPassword
                ? AuthValidator.MAX_PASSWORD_LENGTH
                : AuthValidator.MAX_USERNAME_LENGTH;

            if (active.length() < maxLen) {
                active.append(character);
                authStatusMessage = "";
            }
            return true;
        }

        return false;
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
                saveStatusMessage = "";
                world.mulai();
            }
        }

        return true;
    }

    private void handleClick(float clickX, float clickY) {
        ScreenState state = world.getLayar();

        if (state == ScreenState.MENU) {
            handleMenuClick(clickX, clickY);
        } else if (state == ScreenState.LOGIN) {
            handleLoginClick(clickX, clickY);
        } else if (state == ScreenState.LEADERBOARD) {
            handleLeaderboardClick(clickX, clickY);
        } else if (state == ScreenState.MAIN) {
            handleMainClick(clickX, clickY);
        } else if (state == ScreenState.PAUSE) {
            handlePauseClick(clickX, clickY);
        } else if (state == ScreenState.RINGKASAN) {
            handleSummaryClick(clickX, clickY);
        } else if (state == ScreenState.GAME_OVER) {
            handleGameOverClick(clickX, clickY);
        }
    }

    private void handleMenuClick(float clickX, float clickY) {
        if (isInsideStart(clickX, clickY)) {
            startPressed = true;
            return;
        }

        if (hasSave() && isInside(clickX, clickY, MENU_RIGHT_X, MENU_TOP_Y, MENU_BUTTON_W, MENU_TOP_H)) {
            saveStatusMessage = "";
            world.lanjutkanProgress(
                currentPlayer.getSavedDay(),
                currentPlayer.getSavedTotalCoins(),
                currentPlayer.getSavedReputation()
            );
            return;
        }

        if (isInside(clickX, clickY, MENU_LEFT_X, MENU_BOTTOM_Y, MENU_BUTTON_W, MENU_BOTTOM_H)) {
            openLeaderboard();
            return;
        }

        if (isInside(clickX, clickY, MENU_RIGHT_X, MENU_BOTTOM_Y, MENU_BUTTON_W, MENU_BOTTOM_H)) {
            if (currentPlayer == null) {
                openLoginScreen();
            } else {
                currentPlayer = null;
                saveStatusMessage = "";
                world.keMenu();
            }
        }
    }

    private boolean hasSave() {
        return currentPlayer != null && currentPlayer.hasSavedGame();
    }

    private float menuStartX() {
        if (hasSave()) {
            return MENU_LEFT_X;
        }
        return MENU_CENTER_X;
    }

    private void handleLoginClick(float clickX, float clickY) {
        if (isInside(clickX, clickY, LOGIN_BACK_X, LOGIN_BACK_Y, LOGIN_BACK_W, LOGIN_BACK_H)) {
            world.keMenu();
            return;
        }

        if (authBusy) {
            return;
        }

        if (isInside(clickX, clickY, USER_INPUT_X, USER_INPUT_Y, USER_INPUT_W, USER_INPUT_H)) {
            editingPassword = false;
        } else if (isInside(clickX, clickY, PASS_INPUT_X, PASS_INPUT_Y, PASS_INPUT_W, PASS_INPUT_H)) {
            editingPassword = true;
        } else if (isInside(clickX, clickY, PASS_TOGGLE_X, PASS_TOGGLE_Y, PASS_TOGGLE_W, PASS_TOGGLE_H)) {
            showPassword = !showPassword;
        } else if (isInside(clickX, clickY, LOGIN_SUBMIT_X, LOGIN_SUBMIT_Y, LOGIN_SUBMIT_W, LOGIN_SUBMIT_H)) {
            submitAuth(false);
        } else if (isInside(clickX, clickY, REGISTER_SUBMIT_X, REGISTER_SUBMIT_Y, REGISTER_SUBMIT_W, REGISTER_SUBMIT_H)) {
            submitAuth(true);
        }
    }

    private void handleLeaderboardClick(float clickX, float clickY) {
        if (isInside(clickX, clickY, LB_REFRESH_X, LB_REFRESH_Y, LB_REFRESH_W, LB_REFRESH_H)) {
            refreshLeaderboard();
        } else if (isInside(clickX, clickY, LB_BACK_X, LB_BACK_Y, LB_BACK_W, LB_BACK_H)) {
            closeLeaderboard();
        }
    }

    private void handleSummaryClick(float clickX, float clickY) {
        if (isInsideButton(clickX, clickY)) {
            saveStatusMessage = "";
            world.lanjutHari();
        } else if (isInside(clickX, clickY, SUMMARY_LEADERBOARD_X, SUMMARY_ROW_Y, SUMMARY_ROW_W, SUMMARY_ROW_H)) {
            openLeaderboard();
        } else if (isInside(clickX, clickY, SUMMARY_MENU_X, SUMMARY_ROW_Y, SUMMARY_ROW_W, SUMMARY_ROW_H)) {
            world.keMenu();
        }
    }

    private void handleGameOverClick(float clickX, float clickY) {
        if (isInsideButton(clickX, clickY)) {
            world.keMenu();
        } else if (isInside(clickX, clickY, SECONDARY_BTN_X, SECONDARY_BTN_Y, SECONDARY_BTN_W, SECONDARY_BTN_H)) {
            openLeaderboard();
        }
    }

    private void openLoginScreen() {
        usernameInput.setLength(0);
        passwordInput.setLength(0);
        editingPassword = false;
        showPassword = false;
        authBusy = false;
        authStatusMessage = "";
        authStatusColor = MUTED_TEXT;
        world.keLogin();
    }

    private void submitAuth(boolean isRegister) {
        String username = usernameInput.toString();
        String password = passwordInput.toString();

        String validationError = AuthValidator.validateCredentials(username, password);
        if (validationError != null) {
            authStatusMessage = validationError;
            authStatusColor = SOFT_RED;
            return;
        }

        authBusy = true;
        authStatusMessage = isRegister ? "Creating account..." : "Logging in...";
        authStatusColor = GOLD;

        BackendClient.ApiCallback<PlayerData> callback = new BackendClient.ApiCallback<PlayerData>() {
            @Override
            public void onSuccess(PlayerData result) {
                authBusy = false;
                currentPlayer = result;
                passwordInput.setLength(0);
                authStatusMessage = "";
                world.keMenu();
            }

            @Override
            public void onError(String message) {
                authBusy = false;
                authStatusMessage = message;
                authStatusColor = SOFT_RED;
            }
        };

        if (isRegister) {
            backendClient.register(username, password, callback);
        } else {
            backendClient.login(username, password, callback);
        }
    }

    private void openLeaderboard() {
        world.keLeaderboard();
        refreshLeaderboard();
    }

    private void closeLeaderboard() {
        world.tutupLeaderboard();
    }

    private void refreshLeaderboard() {
        leaderboardLoading = true;
        leaderboardMessage = "Loading online leaderboard...";

        backendClient.fetchLeaderboard(
            LEADERBOARD_LIMIT,
            new BackendClient.ApiCallback<List<LeaderboardEntry>>() {
                @Override
                public void onSuccess(List<LeaderboardEntry> result) {
                    leaderboardLoading = false;
                    leaderboardEntries = result;
                    if (result.isEmpty()) {
                        leaderboardMessage = "No completed days recorded yet. Complete Day 1 to appear here!";
                    } else {
                        leaderboardMessage = "";
                    }
                }

                @Override
                public void onError(String message) {
                    leaderboardLoading = false;
                    leaderboardEntries = new ArrayList<>();
                    leaderboardMessage = message;
                }
            }
        );
    }

    private void handleMainClick(float clickX, float clickY) {
        if (isInside(clickX, clickY, PAUSE_X, PAUSE_Y, PAUSE_W, PAUSE_H)) {
            world.jeda();
            return;
        }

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

        if (isInside(clickX, clickY, DISCARD_X, DISCARD_Y, DISCARD_WIDTH, DISCARD_HEIGHT)) {
            world.buang();
            return;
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
        return isInside(clickX, clickY, menuStartX(), MENU_TOP_Y, MENU_BUTTON_W, MENU_TOP_H);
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

    private void handlePauseClick(float clickX, float clickY) {
        if (isInside(clickX, clickY, BUTTON_X, PAUSE_RESUME_Y, BUTTON_WIDTH, BUTTON_HEIGHT)) {
            world.lanjutkan();
        } else if (isInside(clickX, clickY, SECONDARY_BTN_X, PAUSE_MENU_Y, SECONDARY_BTN_W, SECONDARY_BTN_H)) {
            world.keMenu();
        }
    }

    private void enableBlend() {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
    }

    private void drawDarkBackground() {
        batch.begin();
        batch.draw(assets.getBackground(), 0, 0);
        batch.end();

        enableBlend();

        shapes.begin(ShapeRenderer.ShapeType.Filled);
        rect(0, 0, WIDTH, HEIGHT, OVERLAY);
        shapes.end();
    }

    private void drawMenu() {
        batch.begin();
        batch.draw(assets.getMenuBackground(), 0, 0);
        sprite(assets.getTitleLogo(), TITLE_X, TITLE_Y, TITLE_SCALE);
        batch.end();

        if (currentPlayer != null) {
            enableBlend();
            shapes.begin(ShapeRenderer.ShapeType.Filled);
            pixelBox(952, 10, 312, 58, PANEL_BG, BUTTON_OUTLINE);
            shapes.end();
        }

        batch.begin();
        woodButton("START", menuStartX(), MENU_TOP_Y, MENU_BUTTON_W, MENU_TOP_H, 26, startPressed);

        if (hasSave()) {
            woodButton("CONTINUE", MENU_RIGHT_X, MENU_TOP_Y, MENU_BUTTON_W, MENU_TOP_H, 22, false);
        }

        woodButton("LEADERBOARD", MENU_LEFT_X, MENU_BOTTOM_Y, MENU_BUTTON_W, MENU_BOTTOM_H, 18, false);

        if (currentPlayer == null) {
            woodButton("LOGIN", MENU_RIGHT_X, MENU_BOTTOM_Y, MENU_BUTTON_W, MENU_BOTTOM_H, 18, false);
            textCentered("Playing as Guest", 1180, 48, 15, MUTED_TEXT);
        } else {
            woodButton("LOGOUT", MENU_RIGHT_X, MENU_BOTTOM_Y, MENU_BUTTON_W, MENU_BOTTOM_H, 18, false);

            text("Player: " + currentPlayer.getUsername(), 968, 34, 17, TITLE_GREEN);

            String infoText = currentPlayer.getHighestDay() > 0
                ? "Best: Day " + currentPlayer.getHighestDay()
                + " (" + currentPlayer.getHighestDayCoins() + " coins)"
                : "Best: No completed day";

            if (hasSave()) {
                infoText = infoText + "   Saved: Day " + currentPlayer.getSavedDay();
            }

            text(infoText, 968, 57, 14, MUTED_TEXT);
        }
        batch.end();
    }

    private void drawLoginScreen() {
        batch.begin();
        batch.draw(assets.getMenuBackground(), 0, 0);
        batch.end();

        enableBlend();
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        rect(0, 0, WIDTH, HEIGHT, OVERLAY);
        pixelBox(LOGIN_CARD_X, LOGIN_CARD_Y, LOGIN_CARD_W, LOGIN_CARD_H, PANEL_BG, BUTTON_OUTLINE);

        if (editingPassword) {
            pixelBox(USER_INPUT_X, USER_INPUT_Y, USER_INPUT_W, USER_INPUT_H, INPUT_BG, BUTTON_OUTLINE);
            pixelBox(PASS_INPUT_X, PASS_INPUT_Y, PASS_INPUT_W, PASS_INPUT_H, INPUT_ACTIVE, GOLD);
        } else {
            pixelBox(USER_INPUT_X, USER_INPUT_Y, USER_INPUT_W, USER_INPUT_H, INPUT_ACTIVE, GOLD);
            pixelBox(PASS_INPUT_X, PASS_INPUT_Y, PASS_INPUT_W, PASS_INPUT_H, INPUT_BG, BUTTON_OUTLINE);
        }

        pixelBox(PASS_TOGGLE_X, PASS_TOGGLE_Y, PASS_TOGGLE_W, PASS_TOGGLE_H, BUTTON_SECONDARY, BUTTON_OUTLINE);
        pixelBox(LOGIN_SUBMIT_X, LOGIN_SUBMIT_Y, LOGIN_SUBMIT_W, LOGIN_SUBMIT_H, BUTTON_COLOR, BUTTON_OUTLINE);
        pixelBox(REGISTER_SUBMIT_X, REGISTER_SUBMIT_Y, REGISTER_SUBMIT_W, REGISTER_SUBMIT_H, BUTTON_GREEN, BUTTON_OUTLINE);
        pixelBox(LOGIN_BACK_X, LOGIN_BACK_Y, LOGIN_BACK_W, LOGIN_BACK_H, BUTTON_SECONDARY, BUTTON_OUTLINE);
        shapes.end();

        boolean showCursor = ((int) (stateTime * 2) % 2) == 0;
        String userDisplay = usernameInput.toString() + (!editingPassword && showCursor ? "|" : "");
        String rawPass = showPassword ? passwordInput.toString() : maskPassword(passwordInput.length());
        String passDisplay = rawPass + (editingPassword && showCursor ? "|" : "");

        batch.begin();
        textCentered("PLAYER ACCOUNT", WIDTH / 2f, 162, 34, TITLE_GREEN);

        text("Username", USER_INPUT_X, USER_INPUT_Y - 10, 17, Color.WHITE);
        text(userDisplay, USER_INPUT_X + 12, USER_INPUT_Y + 30, 19, Color.WHITE);

        text("Password", PASS_INPUT_X, PASS_INPUT_Y - 10, 17, Color.WHITE);
        text(passDisplay, PASS_INPUT_X + 12, PASS_INPUT_Y + 30, 19, Color.WHITE);

        textCentered(
            showPassword ? "HIDE" : "SHOW",
            PASS_TOGGLE_X + PASS_TOGGLE_W / 2f,
            PASS_TOGGLE_Y + 29,
            14,
            BUTTON_TEXT
        );

        textWrapped(
            "Min 4 characters, no spaces (letters, numbers, symbols allowed). Press Tab to switch field.",
            USER_INPUT_X,
            392,
            13,
            USER_INPUT_W,
            MUTED_TEXT
        );

        if (!authStatusMessage.isEmpty()) {
            textWrapped(authStatusMessage, USER_INPUT_X, 444, 15, USER_INPUT_W, authStatusColor);
        }

        textCentered(
            "LOGIN",
            LOGIN_SUBMIT_X + LOGIN_SUBMIT_W / 2f,
            LOGIN_SUBMIT_Y + 31,
            20,
            BUTTON_TEXT
        );
        textCentered(
            "REGISTER",
            REGISTER_SUBMIT_X + REGISTER_SUBMIT_W / 2f,
            REGISTER_SUBMIT_Y + 31,
            20,
            BUTTON_TEXT
        );
        textCentered(
            "BACK",
            LOGIN_BACK_X + LOGIN_BACK_W / 2f,
            LOGIN_BACK_Y + 27,
            17,
            BUTTON_TEXT
        );
        batch.end();
    }

    private String maskPassword(int length) {
        StringBuilder masked = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            masked.append('*');
        }
        return masked.toString();
    }

    private void drawLeaderboardScreen() {
        batch.begin();
        batch.draw(assets.getMenuBackground(), 0, 0);
        batch.end();

        enableBlend();
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        rect(0, 0, WIDTH, HEIGHT, OVERLAY);
        pixelBox(LB_PANEL_X, LB_PANEL_Y, LB_PANEL_W, LB_PANEL_H, PANEL_BG, BUTTON_OUTLINE);

        // Table header bar
        rect(LB_PANEL_X + 30, 175, LB_PANEL_W - 60, 36, BUTTON_SECONDARY);

        // Row backgrounds
        for (int i = 0; i < leaderboardEntries.size() && i < LEADERBOARD_LIMIT; i++) {
            LeaderboardEntry entry = leaderboardEntries.get(i);
            float rowY = 216 + i * 35;
            boolean isSelf = currentPlayer != null
                && currentPlayer.getUsername().equalsIgnoreCase(entry.getUsername());

            if (isSelf) {
                rect(LB_PANEL_X + 30, rowY, LB_PANEL_W - 60, 32, ROW_SELF);
            } else if (i % 2 == 1) {
                rect(LB_PANEL_X + 30, rowY, LB_PANEL_W - 60, 32, ROW_ALT);
            }
        }

        pixelBox(LB_REFRESH_X, LB_REFRESH_Y, LB_REFRESH_W, LB_REFRESH_H, BUTTON_COLOR, BUTTON_OUTLINE);
        pixelBox(LB_BACK_X, LB_BACK_Y, LB_BACK_W, LB_BACK_H, BUTTON_SECONDARY, BUTTON_OUTLINE);
        shapes.end();

        batch.begin();
        textCentered("ONLINE LEADERBOARD", WIDTH / 2f, 114, 38, GOLD);
        textCentered(
            "Sorted by Highest Completed Day, then Coins Earned on That Day",
            WIDTH / 2f,
            152,
            16,
            MUTED_TEXT
        );

        text("RANK", LB_PANEL_X + 55, 200, 16, GOLD);
        text("USERNAME", LB_PANEL_X + 170, 200, 16, GOLD);
        text("HIGHEST DAY", LB_PANEL_X + 510, 200, 16, GOLD);
        text("DAY COINS", LB_PANEL_X + 690, 200, 16, GOLD);

        if (leaderboardLoading || !leaderboardMessage.isEmpty()) {
            textCentered(
                leaderboardMessage,
                WIDTH / 2f,
                360,
                20,
                leaderboardLoading ? GOLD : MUTED_TEXT
            );
        } else {
            for (int i = 0; i < leaderboardEntries.size() && i < LEADERBOARD_LIMIT; i++) {
                LeaderboardEntry entry = leaderboardEntries.get(i);
                float textY = 239 + i * 35;
                Color rankColor = Color.WHITE;
                if (entry.getRank() == 1) {
                    rankColor = GOLD;
                } else if (entry.getRank() == 2) {
                    rankColor = SILVER;
                } else if (entry.getRank() == 3) {
                    rankColor = BRONZE;
                }

                text("#" + entry.getRank(), LB_PANEL_X + 55, textY, 17, rankColor);
                text(entry.getUsername(), LB_PANEL_X + 170, textY, 17, Color.WHITE);
                text("Day " + entry.getHighestDay(), LB_PANEL_X + 510, textY, 17, TITLE_GREEN);
                text(entry.getHighestDayCoins() + " coins", LB_PANEL_X + 690, textY, 17, GOLD);
            }
        }

        textCentered(
            "REFRESH",
            LB_REFRESH_X + LB_REFRESH_W / 2f,
            LB_REFRESH_Y + 30,
            19,
            BUTTON_TEXT
        );
        textCentered(
            "BACK",
            LB_BACK_X + LB_BACK_W / 2f,
            LB_BACK_Y + 30,
            19,
            BUTTON_TEXT
        );
        batch.end();
    }

    private void drawSummary() {
        int day = world.getSession().getHari();
        drawDarkBackground();

        batch.begin();

        textCentered("DAY " + day + " COMPLETE", WIDTH / 2f, 160, 56, TITLE_GREEN);

        textCentered(
            "Coins today: " + world.getKoinHariIni() + " / " + world.getTargetHari(),
            WIDTH / 2f,
            245,
            26,
            Color.WHITE
        );

        textCentered(
            "Adventurers served: " + world.getDilayaniHariIni(),
            WIDTH / 2f,
            295,
            26,
            Color.WHITE
        );

        textCentered(
            "Adventurers who left: " + world.getPergiHariIni(),
            WIDTH / 2f,
            345,
            26,
            Color.WHITE
        );

        textCentered(
            "Total coins: " + world.getSession().getKoin(),
            WIDTH / 2f,
            395,
            26,
            Color.WHITE
        );

        if (!saveStatusMessage.isEmpty()) {
            textCentered(saveStatusMessage, WIDTH / 2f, 452, 18, saveStatusColor);
        }

        woodButton("NEXT DAY", BUTTON_X, BUTTON_Y, BUTTON_WIDTH, BUTTON_HEIGHT, 30, false);
        woodButton("LEADERBOARD", SUMMARY_LEADERBOARD_X, SUMMARY_ROW_Y, SUMMARY_ROW_W, SUMMARY_ROW_H, 20, false);
        woodButton("MENU", SUMMARY_MENU_X, SUMMARY_ROW_Y, SUMMARY_ROW_W, SUMMARY_ROW_H, 20, false);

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

        if (!saveStatusMessage.isEmpty()) {
            textCentered(saveStatusMessage, WIDTH / 2f, 445, 17, saveStatusColor);
        }

        woodButton("BACK TO MENU", BUTTON_X, BUTTON_Y, BUTTON_WIDTH, BUTTON_HEIGHT, 30, false);
        woodButton("LEADERBOARD", SECONDARY_BTN_X, SECONDARY_BTN_Y, SECONDARY_BTN_W, SECONDARY_BTN_H, 20, false);

        batch.end();
    }

    private void pixelBox(float x, float y, float width, float height, Color fill, Color outline) {
        rect(x + 4, y, width - 8, height, outline);
        rect(x, y + 4, width, height - 8, outline);
        rect(x + 2, y + 2, width - 4, height - 4, outline);

        rect(x + 4, y + 2, width - 8, height - 4, fill);
        rect(x + 2, y + 4, width - 4, height - 8, fill);

        rect(x + 4, y + 2, width - 8, 2, new Color(fill).lerp(Color.WHITE, 0.2f));
        rect(x + 4, y + height - 4, width - 8, 2, new Color(fill).lerp(Color.BLACK, 0.25f));
    }

    private void woodButton(
        String label,
        float x,
        float y,
        float width,
        float height,
        float size,
        boolean pressed
    ) {
        assets.getWoodButton(pressed).draw(batch, x, toScreenY(y) - height, width, height);

        applyFont(size, BUTTON_TEXT);
        float baselineY = y + height / 2f + font.getCapHeight() / 2f;

        outlinedText(label, x + width / 2f, baselineY, size);
    }

    private void outlinedText(String content, float centerX, float baselineY, float size) {
        for (int dx = -2; dx <= 2; dx += 2) {
            for (int dy = -2; dy <= 2; dy += 2) {
                if (dx != 0 || dy != 0) {
                    textCentered(content, centerX + dx, baselineY + dy, size, BUTTON_OUTLINE);
                }
            }
        }

        textCentered(content, centerX, baselineY, size, BUTTON_TEXT);
    }

    private void drawPauseScreen() {
        drawMainScreen();

        enableBlend();
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        rect(0, 0, WIDTH, HEIGHT, OVERLAY);
        shapes.end();

        batch.begin();
        textCentered("PAUSED", WIDTH / 2f, 260, 64, GOLD);
        woodButton("RESUME", BUTTON_X, PAUSE_RESUME_Y, BUTTON_WIDTH, BUTTON_HEIGHT, 30, false);
        woodButton("BACK TO MENU", SECONDARY_BTN_X, PAUSE_MENU_Y, SECONDARY_BTN_W, SECONDARY_BTN_H, 20, false);
        batch.end();
    }

    private void drawMainScreen() {
        batch.begin();
        batch.draw(assets.getBackground(), 0, 0);
        batch.end();

        shapes.begin(ShapeRenderer.ShapeType.Filled);
        drawPatienceBars();
        shapes.end();

        batch.begin();

        sprite(assets.getRecipeBoard(), RECIPE_BOARD_X, RECIPE_BOARD_Y, 1);
        drawAdventurers();
        drawCauldrons();
        drawCrates();
        drawHud();

        sprite(assets.getDiscardBucket(world.isMemegangItem()), DISCARD_X, DISCARD_Y, SCALE);

        sprite(assets.getUndoArrow(), UNDO_X, UNDO_Y, 1);
        outlinedText("UNDO", UNDO_X + 37 + (UNDO_WIDTH - 37) / 2f, UNDO_Y + 24, 20);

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

        if (currentPlayer != null) {
            text(currentPlayer.getUsername(), 1090, 43, 17, TITLE_GREEN);
        }

        woodButton("PAUSE", PAUSE_X, PAUSE_Y, PAUSE_W, PAUSE_H, 16, false);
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
