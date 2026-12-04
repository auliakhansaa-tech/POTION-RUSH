package com.potionrush.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.assets.loaders.BitmapFontLoader;
import com.badlogic.gdx.assets.loaders.TextureLoader;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.potionrush.brewing.Cauldron;
import com.potionrush.brewing.CauldronState;
import com.potionrush.brewing.Ingredient;
import com.potionrush.brewing.PotionType;
import com.potionrush.core.GameEvent;

public class GameAssets {

    private final AssetManager manager = new AssetManager();

    private TextureRegion background;

    private TextureRegion[] knightFrames;
    private TextureRegion[] thiefFrames;
    private TextureRegion[] wizardFrames;

    private TextureRegion[] cauldronFrames;

    private TextureRegion bone;
    private TextureRegion crystal;
    private TextureRegion flower;
    private TextureRegion leaf;
    private TextureRegion mushroom;

    private TextureRegion healing;
    private TextureRegion strength;
    private TextureRegion poison;
    private TextureRegion invisibility;
    private TextureRegion failed;

    private TextureRegion boneCrate;
    private TextureRegion crystalCrate;
    private TextureRegion flowerCrate;
    private TextureRegion leafCrate;
    private TextureRegion mushroomCrate;

    private TextureRegion recipeBoard;
    private NinePatch orderBubble;
    private NinePatch woodButton;
    private NinePatch woodButtonPressed;

    private TextureRegion menuBackground;
    private TextureRegion titleLogo;
    private TextureRegion startButton;
    private TextureRegion startButtonPressed;
    private TextureRegion undoArrow;
    private TextureRegion discardBucket;
    private TextureRegion discardBucketOpen;

    private BitmapFont font;

    private Sound clickSound;
    private Sound addSound;
    private Sound boilSound;
    private Sound readySound;
    private Sound failSound;
    private Sound coinSound;
    private Sound arriveSound;
    private Sound leaveSound;
    private Sound undoSound;
    private Sound dayCompleteSound;
    private Sound gameOverSound;

    public GameAssets() {
        load("images/latar/shop_background.png");
        load("images/petualang/knight_idle.png");
        load("images/petualang/thief_idle.png");
        load("images/petualang/wizard_idle.png");
        load("images/kuali/cauldron_states.png");
        load("images/bahan/bone.png");
        load("images/bahan/crystal.png");
        load("images/bahan/flower.png");
        load("images/bahan/leaf.png");
        load("images/bahan/mushroom.png");
        load("images/ramuan/healing.png");
        load("images/ramuan/strength.png");
        load("images/ramuan/poison.png");
        load("images/ramuan/invisibility.png");
        load("images/ramuan/failed.png");
        load("images/bahan/crate_bone.png");
        load("images/bahan/crate_crystal.png");
        load("images/bahan/crate_flower.png");
        load("images/bahan/crate_leaf.png");
        load("images/bahan/crate_mushroom.png");
        load("images/ui/recipe_board.png");
        load("images/ui/bubble_order.png");
        load("images/latar/menu_background.png");
        load("images/latar/title_logo.png");
        load("images/ui/btn_start.png");
        load("images/ui/btn_start_pressed.png");
        load("images/ui/btn_wood.png");
        load("images/ui/btn_wood_dark.png");
        load("images/ui/undo_arrow.png");
        load("images/ui/btn_discard.png");
        load("images/ui/btn_discard_active.png");

        manager.load("sfx/sfx-klik.wav", Sound.class);
        manager.load("sfx/sfx-masuk-bahan.wav", Sound.class);
        manager.load("sfx/sfx-mendidih.wav", Sound.class);
        manager.load("sfx/sfx-siap.wav", Sound.class);
        manager.load("sfx/sfx-gagal.wav", Sound.class);
        manager.load("sfx/sfx-koin.wav", Sound.class);
        manager.load("sfx/sfx-datang.wav", Sound.class);
        manager.load("sfx/sfx-pergi.wav", Sound.class);
        manager.load("sfx/sfx-undo.wav", Sound.class);
        manager.load("sfx/sfx-hari-selesai.wav", Sound.class);
        manager.load("sfx/sfx-game-over.wav", Sound.class);

        BitmapFontLoader.BitmapFontParameter fontParameter = new BitmapFontLoader.BitmapFontParameter();
        fontParameter.minFilter = Texture.TextureFilter.Linear;
        fontParameter.magFilter = Texture.TextureFilter.Linear;
        manager.load("fonts/jersey10-56.fnt", BitmapFont.class, fontParameter);

        manager.finishLoading();

        background = region("images/latar/shop_background.png");

        knightFrames = frames("images/petualang/knight_idle.png");
        thiefFrames = frames("images/petualang/thief_idle.png");
        wizardFrames = frames("images/petualang/wizard_idle.png");
        cauldronFrames = frames("images/kuali/cauldron_states.png");

        bone = region("images/bahan/bone.png");
        crystal = region("images/bahan/crystal.png");
        flower = region("images/bahan/flower.png");
        leaf = region("images/bahan/leaf.png");
        mushroom = region("images/bahan/mushroom.png");

        healing = region("images/ramuan/healing.png");
        strength = region("images/ramuan/strength.png");
        poison = region("images/ramuan/poison.png");
        invisibility = region("images/ramuan/invisibility.png");
        failed = region("images/ramuan/failed.png");

        boneCrate = region("images/bahan/crate_bone.png");
        crystalCrate = region("images/bahan/crate_crystal.png");
        flowerCrate = region("images/bahan/crate_flower.png");
        leafCrate = region("images/bahan/crate_leaf.png");
        mushroomCrate = region("images/bahan/crate_mushroom.png");

        recipeBoard = region("images/ui/recipe_board.png");

        Texture bubbleTexture = manager.get("images/ui/bubble_order.png", Texture.class);
        orderBubble = new NinePatch(bubbleTexture, 12, 4, 4, 8);
        orderBubble.scale(2, 2);

        Texture woodTexture = manager.get("images/ui/btn_wood.png", Texture.class);
        woodButton = new NinePatch(woodTexture, 10, 8, 10, 10);
        woodButton.scale(2, 2);

        Texture woodPressedTexture = manager.get("images/ui/btn_wood_dark.png", Texture.class);
        woodButtonPressed = new NinePatch(woodPressedTexture, 10, 8, 10, 10);
        woodButtonPressed.scale(2, 2);

        menuBackground = region("images/latar/menu_background.png");
        titleLogo = region("images/latar/title_logo.png");
        startButton = region("images/ui/btn_start.png");
        startButtonPressed = region("images/ui/btn_start_pressed.png");
        undoArrow = region("images/ui/undo_arrow.png");
        discardBucket = region("images/ui/btn_discard.png");
        discardBucketOpen = region("images/ui/btn_discard_active.png");

        font = manager.get("fonts/jersey10-56.fnt", BitmapFont.class);

        clickSound = manager.get("sfx/sfx-klik.wav", Sound.class);
        addSound = manager.get("sfx/sfx-masuk-bahan.wav", Sound.class);
        boilSound = manager.get("sfx/sfx-mendidih.wav", Sound.class);
        readySound = manager.get("sfx/sfx-siap.wav", Sound.class);
        failSound = manager.get("sfx/sfx-gagal.wav", Sound.class);
        coinSound = manager.get("sfx/sfx-koin.wav", Sound.class);
        arriveSound = manager.get("sfx/sfx-datang.wav", Sound.class);
        leaveSound = manager.get("sfx/sfx-pergi.wav", Sound.class);
        undoSound = manager.get("sfx/sfx-undo.wav", Sound.class);
        dayCompleteSound = manager.get("sfx/sfx-hari-selesai.wav", Sound.class);
        gameOverSound = manager.get("sfx/sfx-game-over.wav", Sound.class);

        Gdx.app.log("GameAssets", "Loaded " + manager.getLoadedAssets() + " assets");
    }

    private void load(String path) {
        TextureLoader.TextureParameter parameter = new TextureLoader.TextureParameter();
        parameter.minFilter = Texture.TextureFilter.Nearest;
        parameter.magFilter = Texture.TextureFilter.Nearest;
        manager.load(path, Texture.class, parameter);
    }

    private TextureRegion region(String path) {
        Texture texture = manager.get(path, Texture.class);
        return new TextureRegion(texture);
    }

    private TextureRegion[] frames(String path) {
        Texture texture = manager.get(path, Texture.class);
        TextureRegion[][] grid = TextureRegion.split(texture, 48, 64);
        return grid[0];
    }

    public TextureRegion getBackground() {
        return background;
    }

    public TextureRegion getAdventurerFrame(String type, float stateTime) {
        int frameIndex = (int) (stateTime / 0.5f) % 2;

        if (type.equals("Knight")) {
            return knightFrames[frameIndex];
        } else if (type.equals("Thief")) {
            return thiefFrames[frameIndex];
        } else {
            return wizardFrames[frameIndex];
        }
    }

    public TextureRegion getCauldronFrame(Cauldron cauldron) {
        CauldronState state = cauldron.getStatus();

        if (state == CauldronState.KOSONG) {
            return cauldronFrames[0];
        } else if (state == CauldronState.DIISI) {
            return cauldronFrames[1];
        } else if (state == CauldronState.SIAP) {
            return cauldronFrames[5];
        }

        double timeLeft = cauldron.getSisaWaktuMendidih();
        double total = Cauldron.WAKTU_MENDIDIH;

        if (timeLeft > total * 2 / 3) {
            return cauldronFrames[2];
        } else if (timeLeft > total / 3) {
            return cauldronFrames[3];
        } else {
            return cauldronFrames[4];
        }
    }

    public TextureRegion getIngredientIcon(Ingredient ingredient) {
        if (ingredient == Ingredient.TULANG) {
            return bone;
        } else if (ingredient == Ingredient.KRISTAL) {
            return crystal;
        } else if (ingredient == Ingredient.BUNGA) {
            return flower;
        } else if (ingredient == Ingredient.DAUN) {
            return leaf;
        } else {
            return mushroom;
        }
    }

    public TextureRegion getCrate(Ingredient ingredient) {
        if (ingredient == Ingredient.TULANG) {
            return boneCrate;
        } else if (ingredient == Ingredient.KRISTAL) {
            return crystalCrate;
        } else if (ingredient == Ingredient.BUNGA) {
            return flowerCrate;
        } else if (ingredient == Ingredient.DAUN) {
            return leafCrate;
        } else {
            return mushroomCrate;
        }
    }

    public TextureRegion getRecipeBoard() {
        return recipeBoard;
    }

    public NinePatch getOrderBubble() {
        return orderBubble;
    }

    public TextureRegion getMenuBackground() {
        return menuBackground;
    }

    public TextureRegion getTitleLogo() {
        return titleLogo;
    }

    public NinePatch getWoodButton(boolean pressed) {
        if (pressed) {
            return woodButtonPressed;
        }
        return woodButton;
    }

    public TextureRegion getUndoArrow() {
        return undoArrow;
    }

    public TextureRegion getDiscardBucket(boolean open) {
        if (open) {
            return discardBucketOpen;
        }
        return discardBucket;
    }

    public TextureRegion getStartButton(boolean pressed) {
        if (pressed) {
            return startButtonPressed;
        }
        return startButton;
    }

    public TextureRegion getPotionIcon(PotionType potion) {
        if (potion == PotionType.PENYEMBUH) {
            return healing;
        } else if (potion == PotionType.KEKUATAN) {
            return strength;
        } else if (potion == PotionType.RACUN) {
            return poison;
        } else if (potion == PotionType.TAK_TERLIHAT) {
            return invisibility;
        } else {
            return failed;
        }
    }

    public BitmapFont getFont() {
        return font;
    }

    public Sound getSound(GameEvent event) {
        if (event == GameEvent.BUTTON_CLICKED || event == GameEvent.INGREDIENT_PICKED) {
            return clickSound;
        } else if (event == GameEvent.INGREDIENT_ADDED) {
            return addSound;
        } else if (event == GameEvent.INGREDIENT_REMOVED || event == GameEvent.ITEM_DISCARDED) {
            return undoSound;
        } else if (event == GameEvent.BOILING_STARTED) {
            return boilSound;
        } else if (event == GameEvent.POTION_READY) {
            return readySound;
        } else if (event == GameEvent.CUSTOMER_ARRIVED) {
            return arriveSound;
        } else if (event == GameEvent.CUSTOMER_SERVED) {
            return coinSound;
        } else if (event == GameEvent.CUSTOMER_LEFT) {
            return leaveSound;
        } else if (event == GameEvent.MISTAKE) {
            return failSound;
        } else if (event == GameEvent.DAY_COMPLETE) {
            return dayCompleteSound;
        } else {
            return gameOverSound;
        }
    }

    public void dispose() {
        manager.dispose();
    }
}
