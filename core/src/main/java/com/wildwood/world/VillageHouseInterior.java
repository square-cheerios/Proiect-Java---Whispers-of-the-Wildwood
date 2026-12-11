package com.wildwood.world;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.wildwood.entities.Player;
import com.wildwood.graphics.SpriteLibrary;

/** Interioare simple, proportionale, fara televizoare sau elemente moderne. */
public class VillageHouseInterior {
    private static final float X = 136f, Y = 24f, W = 240f, H = 206f;
    private final int variant;

    private final Texture bed = load("bed");
    private final Texture table = load("table");
    private final Texture chair = load("chair");
    private final Texture plant = load("plant");
    private final Texture shelf = load("shelf");
    private final Texture fireplace = load("fireplace");

    private static Texture load(String name) {
        Texture t = new Texture(Gdx.files.internal("retro/" + name + ".png"));
        t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        return t;
    }

    private final Rectangle room = new Rectangle(X, Y, W, H);
    private final Rectangle door = new Rectangle(X + 104f, Y, 32f, 22f);
    private final Rectangle bedZone;
    private final Rectangle[] solids;

    public VillageHouseInterior(int variant) {
        this.variant = variant;
        switch (variant % 4) {
            case 0 -> {
                bedZone = new Rectangle(X + 174f, Y + 58f, 38f, 48f);
                solids = new Rectangle[]{
                        new Rectangle(X + 150f, Y + 48f, 64f, 52f),
                        new Rectangle(X + 18f, Y + 128f, 40f, 34f),
                        new Rectangle(X + 70f, Y + 86f, 62f, 26f),
                        new Rectangle(X + 168f, Y + 132f, 34f, 30f)
                };
            }
            case 1 -> {
                bedZone = new Rectangle(X + 22f, Y + 64f, 38f, 48f);
                solids = new Rectangle[]{
                        new Rectangle(X + 16f, Y + 54f, 54f, 56f),
                        new Rectangle(X + 170f, Y + 124f, 40f, 34f),
                        new Rectangle(X + 92f, Y + 82f, 58f, 26f),
                        new Rectangle(X + 26f, Y + 146f, 32f, 24f)
                };
            }
            case 2 -> {
                bedZone = new Rectangle(X + 166f, Y + 120f, 38f, 48f);
                solids = new Rectangle[]{
                        new Rectangle(X + 156f, Y + 110f, 58f, 58f),
                        new Rectangle(X + 16f, Y + 126f, 42f, 34f),
                        new Rectangle(X + 82f, Y + 52f, 62f, 26f),
                        new Rectangle(X + 174f, Y + 42f, 34f, 28f)
                };
            }
            default -> {
                bedZone = new Rectangle(X + 28f, Y + 118f, 38f, 48f);
                solids = new Rectangle[]{
                        new Rectangle(X + 20f, Y + 108f, 56f, 58f),
                        new Rectangle(X + 172f, Y + 48f, 40f, 34f),
                        new Rectangle(X + 88f, Y + 78f, 62f, 26f),
                        new Rectangle(X + 22f, Y + 38f, 32f, 24f)
                };
            }
        }
    }

    public float spawnX() { return X + 112f; }
    public float spawnY() { return Y + 20f; }

    public boolean blocked(Rectangle b) {
        if (b.x < room.x + 8f || b.y < room.y + 4f || b.x + b.width > room.x + room.width - 8f || b.y + b.height > room.y + room.height - 8f) return true;
        for (Rectangle r : solids) if (r.overlaps(b)) return true;
        return false;
    }

    private void rect(SpriteBatch b, SpriteLibrary s, int rgba, float x, float y, float w, float h) {
        b.setColor(new Color(rgba));
        b.draw(s.get("pixel"), x, y, w, h);
        b.setColor(Color.WHITE);
    }

    private void drawWindow(SpriteBatch b, SpriteLibrary s, float x, float y) {
        rect(b, s, 0x845638ff, x, y, 26f, 34f);
        rect(b, s, 0xdceeffff, x + 3f, y + 3f, 20f, 28f);
        rect(b, s, 0x845638ff, x + 11f, y + 3f, 2f, 28f);
    }

    private void drawSofa(SpriteBatch b, SpriteLibrary s, float x, float y) {
        rect(b, s, 0x72492dff, x, y, 42f, 16f);
        rect(b, s, 0xbd9a62ff, x + 2f, y + 2f, 38f, 12f);
        rect(b, s, 0x72492dff, x + 3f, y + 16f, 36f, 10f);
        rect(b, s, 0xcebb7fff, x + 6f, y + 18f, 30f, 5f);
    }

    private void baseRoom(SpriteBatch b, SpriteLibrary s, int rugOuter, int rugInner) {
        rect(b, s, 0x5e3b26ff, X - 8f, Y - 8f, W + 16f, H + 16f);
        rect(b, s, 0xd59969ff, X, Y + 28f, W, H - 28f); // pereti
        rect(b, s, 0xa16d43ff, X, Y, W, 28f); // pardoseala lemn mai inchis
        for (int i = 0; i < 9; i++) rect(b, s, 0x8b5b37ff, X + i * 26f, Y, 2f, 28f);
        for (int i = 0; i < 6; i++) rect(b, s, 0xc98d5cff, X, Y + 50f + i * 24f, W, 2f);
        drawWindow(b, s, X + 24f, Y + 146f);
        drawWindow(b, s, X + W - 50f, Y + 146f);
        rect(b, s, rugOuter, X + 74f, Y + 38f, 92f, 52f);
        rect(b, s, rugInner, X + 82f, Y + 46f, 76f, 36f);
    }

    public void render(SpriteBatch b, SpriteLibrary s, Player p) {
        switch (variant % 4) {
            case 0 -> {
                baseRoom(b, s, 0x7d4a2eff, 0xae714bff);
                b.draw(shelf, X + 18f, Y + 124f, 34f, 46f);
                drawSofa(b, s, X + 160f, Y + 138f);
                b.draw(table, X + 76f, Y + 82f, 54f, 36f);
                b.draw(chair, X + 58f, Y + 86f, 20f, 28f);
                b.draw(plant, X + 172f, Y + 120f, 22f, 34f);
                b.draw(plant, X + 196f, Y + 46f, 20f, 30f);
                b.draw(bed, X + 166f, Y + 44f, 54f, 72f);
            }
            case 1 -> {
                baseRoom(b, s, 0x37556fff, 0x6d93b7ff);
                b.draw(fireplace, X + 166f, Y + 120f, 48f, 66f);
                drawSofa(b, s, X + 22f, Y + 140f);
                b.draw(table, X + 96f, Y + 80f, 52f, 34f);
                b.draw(chair, X + 150f, Y + 82f, 20f, 28f);
                b.draw(shelf, X + 24f, Y + 40f, 32f, 44f);
                b.draw(plant, X + 180f, Y + 38f, 22f, 34f);
                b.draw(bed, X + 14f, Y + 50f, 54f, 72f);
            }
            case 2 -> {
                baseRoom(b, s, 0x6e4f77ff, 0x9a7eb1ff);
                b.draw(shelf, X + 18f, Y + 124f, 34f, 46f);
                drawSofa(b, s, X + 168f, Y + 38f);
                b.draw(table, X + 86f, Y + 48f, 54f, 36f);
                b.draw(chair, X + 144f, Y + 52f, 20f, 28f);
                b.draw(plant, X + 172f, Y + 34f, 22f, 34f);
                b.draw(plant, X + 30f, Y + 112f, 20f, 30f);
                b.draw(bed, X + 158f, Y + 104f, 54f, 72f);
            }
            default -> {
                baseRoom(b, s, 0x5a703bff, 0x8ca764ff);
                b.draw(fireplace, X + 170f, Y + 44f, 48f, 66f);
                drawSofa(b, s, X + 24f, Y + 42f);
                b.draw(table, X + 92f, Y + 78f, 54f, 36f);
                b.draw(chair, X + 72f, Y + 80f, 20f, 28f);
                b.draw(shelf, X + 22f, Y + 134f, 34f, 46f);
                b.draw(plant, X + 178f, Y + 134f, 22f, 34f);
                b.draw(bed, X + 20f, Y + 104f, 54f, 72f);
            }
        }
        p.render(b);
    }

    public String prompt(Player p) {
        float x = p.getHitbox().x + p.getHitbox().width / 2f;
        float y = p.getHitbox().y + p.getHitbox().height / 2f;
        if (door.contains(x, y)) return "[E] Iesi din casa";
        if (bedZone.contains(x, y)) return "[E] Dormi pana dimineata";
        return null;
    }

    public void dispose() {
        bed.dispose(); table.dispose(); chair.dispose(); plant.dispose(); shelf.dispose(); fireplace.dispose();
    }
}
