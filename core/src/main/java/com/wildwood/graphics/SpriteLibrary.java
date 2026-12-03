package com.wildwood.graphics;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.Disposable;
import com.wildwood.items.ItemType;

import java.util.HashMap;
import java.util.Map;

/**
 * Genereaza sprite-uri pixel-art detaliate, cu contur, umbre si lumini.
 * NOTA Pixmap: y = 0 este SUS, y = height - 1 este JOS!
 */
public class SpriteLibrary implements Disposable {
    private final Map<String, Texture> textures = new HashMap<>();

    public SpriteLibrary() {
        loadFile("witch", "sprites/witch.png");
        loadFile("king", "sprites/king.png");

        // NPC-uri detaliate (24x32)
        textures.put("apothecary", makeApothecarySprite());
        textures.put("forester", makeForesterSprite());
        textures.put("child", makeChildSprite());
        textures.put("captain", makeGuardSprite());
        textures.put("deer", makeDeerSprite());

        // Animalutul vrajitoarei (pisica neagra/violet cu ochi aurii)
        textures.put("familiar", makeFamiliarCatSprite());

        // Obiecte interactive & unelte
        textures.put("cauldron", makeCauldronSprite());
        textures.put("watering_can", makeWateringCan());

        // Plante & ingrediente
        textures.put("moon_herb", makeHerbSprite(0x60a5faff, 0xe0f2feff, 0x1e40afff));
        textures.put("glow_mushroom", makeMushroomItemSprite());
        textures.put("wind_leaf", makeHerbSprite(0x34d399ff, 0xa7f3d0ff, 0x065f46ff));
        textures.put("amber_sap", makeCrystalSprite(0xf59e0bff, 0xfef08aff, 0x92400eff));
        textures.put("spring_water", makeFlaskSprite(0x38bdf8ff, 0xbae6fdff));

        // Seminte & stadii farming
        textures.put("seed", makeSeedSprite());
        textures.put("crop_sprout", makeSproutSprite());
        textures.put("crop_mature", makeMatureCropSprite());

        // Potiuni
        textures.put("potion_heal", makeFlaskSprite(0xf43f5eff, 0xfda4afff));
        textures.put("potion_swift", makeFlaskSprite(0x22d3eeff, 0xfef08aff));
        textures.put("potion_whisper", makeFlaskSprite(0xa855f7ff, 0xf5d0feff));

        textures.put("pixel", makePixel());
    }

    private void loadFile(String key, String path) {
        Texture t = new Texture(Gdx.files.internal(path));
        t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        textures.put(key, t);
    }

    public Texture get(String key) {
        return textures.getOrDefault(key, textures.get("pixel"));
    }

    public Texture getForItem(ItemType type) {
        if (type == null) return get("pixel");
        switch (type) {
            case WATERING_CAN: return get("watering_can");
            case MOON_SEED:
            case MUSHROOM_SPORE:
            case WIND_SEED: return get("seed");
            case MOON_HERB: return get("moon_herb");
            case GLOW_MUSHROOM: return get("glow_mushroom");
            case WIND_LEAF: return get("wind_leaf");
            case AMBER_SAP: return get("amber_sap");
            case SPRING_WATER: return get("spring_water");
            case HEALING_POTION: return get("potion_heal");
            case SWIFT_POTION: return get("potion_swift");
            case WHISPER_POTION: return get("potion_whisper");
            default: return get("pixel");
        }
    }

    private Texture finish(Pixmap pm) {
        Texture t = new Texture(pm);
        t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        pm.dispose();
        return t;
    }

    private Texture makePixel() {
        Pixmap pm = new Pixmap(4, 4, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        return finish(pm);
    }

    private void px(Pixmap pm, int x, int y, int hex) {
        pm.setColor(new Color(hex));
        pm.drawPixel(x, y);
    }

    private void rect(Pixmap pm, int x, int y, int w, int h, int hex) {
        pm.setColor(new Color(hex));
        pm.fillRectangle(x, y, w, h);
    }

    private Texture makeApothecarySprite() {
        Pixmap pm = new Pixmap(24, 32, Pixmap.Format.RGBA8888);
        // Contur & batic/par saten (SUS)
        rect(pm, 7, 3, 10, 4, 0x5c341fff);
        rect(pm, 6, 5, 12, 5, 0x7c4a2dff);
        rect(pm, 9, 2, 6, 2, 0xd8f3dcff); // fundita verde deschis
        // Fata draguta
        rect(pm, 7, 8, 10, 8, 0xf7cfa8ff);
        rect(pm, 6, 9, 1, 5, 0x7c4a2dff);
        rect(pm, 17, 9, 1, 5, 0x7c4a2dff);
        // Ochi expresivi cu luciu
        rect(pm, 9, 11, 2, 3, 0x2b1d14ff);
        rect(pm, 13, 11, 2, 3, 0x2b1d14ff);
        px(pm, 9, 11, 0xffffffff);
        px(pm, 13, 11, 0xffffffff);
        // Obraji rozalii
        px(pm, 8, 14, 0xf4a29eff);
        px(pm, 15, 14, 0xf4a29eff);
        // Rochie verde smarald + sort alb
        rect(pm, 6, 16, 12, 11, 0x2d6a4fff);
        rect(pm, 8, 17, 8, 9, 0xd8f3dcff);
        rect(pm, 7, 20, 10, 2, 0x1b4332ff); // curea
        rect(pm, 11, 20, 2, 2, 0xe0a938ff); // catarama aurie
        // Maini
        rect(pm, 4, 17, 2, 5, 0xf7cfa8ff);
        rect(pm, 18, 17, 2, 5, 0xf7cfa8ff);
        // Cizme (JOS)
        rect(pm, 7, 27, 4, 4, 0x3b2314ff);
        rect(pm, 13, 27, 4, 4, 0x3b2314ff);
        return finish(pm);
    }

    private Texture makeForesterSprite() {
        Pixmap pm = new Pixmap(24, 32, Pixmap.Format.RGBA8888);
        // Gluga verde de padurar (SUS)
        rect(pm, 8, 2, 8, 3, 0x1b4332ff);
        rect(pm, 6, 4, 12, 6, 0x2d6a4fff);
        // Fata + barba stufoasa
        rect(pm, 7, 8, 10, 6, 0xf0c097ff);
        rect(pm, 9, 10, 2, 2, 0x1f2937ff);
        rect(pm, 13, 10, 2, 2, 0x1f2937ff);
        rect(pm, 7, 13, 10, 4, 0x6b4226ff); // barba
        // Tunica piele + mantie
        rect(pm, 5, 17, 14, 10, 0x5c4033ff);
        rect(pm, 7, 17, 10, 9, 0x7f5539ff);
        rect(pm, 6, 22, 12, 2, 0x3b2314ff);
        // Maini
        rect(pm, 3, 18, 2, 5, 0xf0c097ff);
        rect(pm, 19, 18, 2, 5, 0xf0c097ff);
        // Cizme (JOS)
        rect(pm, 7, 27, 4, 4, 0x29170eff);
        rect(pm, 13, 27, 4, 4, 0x29170eff);
        return finish(pm);
    }

    private Texture makeChildSprite() {
        Pixmap pm = new Pixmap(22, 26, Pixmap.Format.RGBA8888);
        // Par blond ciufulit (SUS)
        rect(pm, 6, 2, 10, 5, 0xfacc15ff);
        rect(pm, 5, 4, 12, 3, 0xeab308ff);
        // Fata draguta
        rect(pm, 6, 6, 10, 7, 0xf9d5b5ff);
        rect(pm, 8, 8, 2, 3, 0x1e293bff);
        rect(pm, 12, 8, 2, 3, 0x1e293bff);
        px(pm, 8, 8, 0xffffffff);
        px(pm, 12, 8, 0xffffffff);
        px(pm, 7, 11, 0xfca5a5ff);
        px(pm, 14, 11, 0xfca5a5ff);
        // Tunica albastra + esarfa rosie
        rect(pm, 7, 13, 8, 2, 0xef4444ff);
        rect(pm, 6, 15, 10, 7, 0x3b82f6ff);
        rect(pm, 4, 16, 2, 4, 0xf9d5b5ff);
        rect(pm, 16, 16, 2, 4, 0xf9d5b5ff);
        // Pantaloni & ghete (JOS)
        rect(pm, 7, 22, 3, 3, 0x475569ff);
        rect(pm, 12, 22, 3, 3, 0x475569ff);
        return finish(pm);
    }

    private Texture makeGuardSprite() {
        Pixmap pm = new Pixmap(24, 32, Pixmap.Format.RGBA8888);
        // Pana rosie pe coif (SUS)
        rect(pm, 10, 1, 4, 4, 0xdc2626ff);
        // Coif otel
        rect(pm, 6, 4, 12, 6, 0x94a3b8ff);
        rect(pm, 7, 5, 10, 2, 0xcbd5e1ff);
        // Fata serioasa
        rect(pm, 7, 10, 10, 6, 0xf0c097ff);
        rect(pm, 8, 11, 3, 1, 0x1e293bff);
        rect(pm, 13, 11, 3, 1, 0x1e293bff);
        rect(pm, 9, 12, 2, 2, 0x1e293bff);
        rect(pm, 13, 12, 2, 2, 0x1e293bff);
        // Armura + mantie rosie
        rect(pm, 5, 16, 14, 11, 0x64748bff);
        rect(pm, 7, 17, 10, 7, 0x94a3b8ff);
        rect(pm, 6, 21, 12, 2, 0xd97706ff); // centura aurie
        rect(pm, 3, 17, 2, 5, 0x94a3b8ff);
        rect(pm, 19, 17, 2, 5, 0x94a3b8ff);
        // Cizme (JOS)
        rect(pm, 7, 27, 4, 4, 0x1e293bff);
        rect(pm, 13, 27, 4, 4, 0x1e293bff);
        return finish(pm);
    }

    private Texture makeDeerSprite() {
        Pixmap pm = new Pixmap(28, 28, Pixmap.Format.RGBA8888);
        // Coarne aurii (SUS)
        rect(pm, 16, 1, 2, 6, 0xe0a938ff);
        rect(pm, 22, 1, 2, 6, 0xe0a938ff);
        rect(pm, 14, 2, 3, 2, 0xfef08aff);
        rect(pm, 23, 2, 3, 2, 0xfef08aff);
        // Cap + urechi
        rect(pm, 16, 7, 8, 6, 0xc27c44ff);
        rect(pm, 22, 9, 4, 3, 0xd99b66ff);
        px(pm, 25, 10, 0x1e293bff); // nas
        px(pm, 19, 9, 0x38bdf8ff);  // ochi magic albastru
        // Gat & corp
        rect(pm, 15, 12, 5, 6, 0xb4733eff);
        rect(pm, 5, 14, 14, 7, 0xb4733eff);
        rect(pm, 7, 15, 10, 3, 0xc27c44ff);
        // Pete luminoase pe spate
        rect(pm, 8, 15, 2, 2, 0xfef08aff);
        rect(pm, 12, 16, 2, 2, 0xfef08aff);
        // Coada mica
        rect(pm, 3, 14, 2, 3, 0xfef3c7ff);
        // Picioare (JOS)
        rect(pm, 6, 21, 2, 6, 0x784b2aff);
        rect(pm, 10, 21, 2, 6, 0x784b2aff);
        rect(pm, 15, 21, 2, 6, 0x784b2aff);
        return finish(pm);
    }

    private Texture makeFamiliarCatSprite() {
        Pixmap pm = new Pixmap(20, 20, Pixmap.Format.RGBA8888);
        // Urechi ascutite (SUS)
        rect(pm, 5, 2, 3, 4, 0x2e1065ff);
        rect(pm, 12, 2, 3, 4, 0x2e1065ff);
        px(pm, 6, 4, 0xf472b6ff);
        px(pm, 13, 4, 0xf472b6ff);
        // Cap pisica neagra-violet
        rect(pm, 5, 5, 10, 7, 0x1e1b4bff);
        // Ochi aurii stralucitori
        rect(pm, 7, 8, 2, 2, 0xfacc15ff);
        rect(pm, 11, 8, 2, 2, 0xfacc15ff);
        px(pm, 9, 10, 0xf472b6ff); // nas roz
        // Zgarda aurie cu medalion
        rect(pm, 6, 12, 8, 2, 0xe0a938ff);
        px(pm, 9, 13, 0x38bdf8ff);
        // Corp & codita
        rect(pm, 6, 14, 8, 4, 0x1e1b4bff);
        rect(pm, 2, 11, 3, 2, 0x312e81ff);
        rect(pm, 3, 13, 3, 3, 0x1e1b4bff);
        // Labute (JOS)
        rect(pm, 6, 18, 2, 2, 0x4c1d95ff);
        rect(pm, 12, 18, 2, 2, 0x4c1d95ff);
        return finish(pm);
    }

    private Texture makeCauldronSprite() {
        Pixmap pm = new Pixmap(24, 24, Pixmap.Format.RGBA8888);
        // Bule magice (SUS)
        rect(pm, 8, 2, 2, 2, 0xf5d0feff);
        rect(pm, 13, 4, 2, 2, 0xd8b4feff);
        // Margine & lichid violet
        rect(pm, 4, 7, 16, 3, 0x52525bff);
        rect(pm, 6, 8, 12, 2, 0xa855f7ff);
        // Corp cazan
        rect(pm, 4, 10, 16, 10, 0x27272aff);
        rect(pm, 6, 12, 4, 5, 0x3f3f46ff); // luciu metalic
        // Picioare (JOS)
        rect(pm, 5, 20, 3, 3, 0x18181bff);
        rect(pm, 16, 20, 3, 3, 0x18181bff);
        return finish(pm);
    }

    private Texture makeWateringCan() {
        Pixmap pm = new Pixmap(16, 16, Pixmap.Format.RGBA8888);
        rect(pm, 5, 3, 5, 2, 0x93c5fdff); // maner SUS
        rect(pm, 4, 5, 7, 8, 0x3b82f6ff); // corp
        rect(pm, 11, 7, 4, 2, 0x60a5faff); // cioc
        px(pm, 14, 6, 0xbae6fdff);
        return finish(pm);
    }

    private Texture makeHerbSprite(int mainHex, int tipHex, int darkHex) {
        Pixmap pm = new Pixmap(16, 16, Pixmap.Format.RGBA8888);
        rect(pm, 6, 2, 4, 3, tipHex); // varf SUS
        rect(pm, 4, 5, 3, 4, mainHex);
        rect(pm, 9, 5, 3, 4, mainHex);
        rect(pm, 7, 5, 2, 9, darkHex); // tulpina JOS
        return finish(pm);
    }

    private Texture makeMushroomItemSprite() {
        Pixmap pm = new Pixmap(16, 16, Pixmap.Format.RGBA8888);
        // Palarie ciuperca (SUS)
        rect(pm, 4, 3, 8, 4, 0xa855f7ff);
        rect(pm, 3, 5, 10, 3, 0x9333eaff);
        rect(pm, 5, 4, 2, 2, 0xf5d0feff);
        rect(pm, 9, 5, 2, 2, 0xf5d0feff);
        // Picior (JOS)
        rect(pm, 6, 8, 4, 6, 0xe2e8f0ff);
        return finish(pm);
    }

    private Texture makeCrystalSprite(int baseHex, int shineHex, int darkHex) {
        Pixmap pm = new Pixmap(16, 16, Pixmap.Format.RGBA8888);
        rect(pm, 6, 2, 4, 2, shineHex);
        rect(pm, 5, 4, 6, 9, baseHex);
        rect(pm, 6, 5, 2, 6, shineHex);
        rect(pm, 5, 12, 6, 2, darkHex);
        return finish(pm);
    }

    private Texture makeFlaskSprite(int liquidHex, int glowHex) {
        Pixmap pm = new Pixmap(16, 16, Pixmap.Format.RGBA8888);
        rect(pm, 7, 2, 2, 2, 0x92400eff); // dop SUS
        rect(pm, 6, 4, 4, 2, 0xcbd5e1ff); // gat sticla
        rect(pm, 4, 6, 8, 7, liquidHex);  // corp sticla
        rect(pm, 5, 13, 6, 1, liquidHex);
        rect(pm, 5, 7, 2, 3, glowHex);    // luciu
        return finish(pm);
    }

    private Texture makeSeedSprite() {
        Pixmap pm = new Pixmap(16, 16, Pixmap.Format.RGBA8888);
        rect(pm, 7, 5, 2, 3, 0xd97706ff);
        rect(pm, 5, 7, 6, 5, 0x92400eff);
        return finish(pm);
    }

    private Texture makeSproutSprite() {
        Pixmap pm = new Pixmap(16, 16, Pixmap.Format.RGBA8888);
        rect(pm, 4, 6, 3, 2, 0x4ade80ff);
        rect(pm, 9, 5, 3, 2, 0x22c55eff);
        rect(pm, 7, 7, 2, 6, 0x16a34aff);
        return finish(pm);
    }

    private Texture makeMatureCropSprite() {
        Pixmap pm = new Pixmap(16, 16, Pixmap.Format.RGBA8888);
        rect(pm, 6, 2, 4, 4, 0xc084fcff); // floare SUS
        rect(pm, 7, 3, 2, 2, 0xfef08aff);
        rect(pm, 4, 7, 3, 3, 0x22c55eff);
        rect(pm, 9, 8, 3, 3, 0x22c55eff);
        rect(pm, 7, 6, 2, 8, 0x15803dff); // tulpina JOS
        return finish(pm);
    }

    @Override
    public void dispose() {
        for (Texture t : textures.values()) {
            t.dispose();
        }
    }
}
