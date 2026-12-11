package com.wildwood.world;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.wildwood.entities.Player;
import com.wildwood.graphics.SpriteLibrary;
import java.util.Arrays;
import java.util.Comparator;

/** Royal hall: pixel-art assets with separate ground footprints and depth sorting. */
public class CastleInterior {
    private static final float S = 1.25f, X = 36f, Y = 30f, H = 180f;
    private final Texture room = load("room");
    private static Texture load(String name) {
        Texture texture = new Texture(Gdx.files.internal("royal_hall/" + name + ".png"));
        texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        return texture;
    }
    private static Rectangle bounds(float x, float y, float w, float h) {
        return new Rectangle(X+x*S, Y+(H-y-h)*S, w*S, h*S);
    }
    private static final class Prop {
        final Texture texture;
        final Rectangle art, solid;
        Prop(String name, int x, int y, int w, int h, int fx, int fy, int fw, int fh) {
            texture = load(name);
            art = bounds(x,y,w,h);
            solid = fw == 0 ? null : bounds(fx,fy,fw,fh);
        }
        void draw(SpriteBatch batch) { batch.draw(texture, art.x, art.y, art.width, art.height); }
        float groundY() { return solid == null ? art.y : solid.y; }
    }
    private final Prop[] props = {
        new Prop("throne_0", 144, 42, 28, 39, 146, 66, 24, 14),
        new Prop("throne_1", 180, 42, 28, 39, 182, 66, 24, 14),
        new Prop("banner_0", 87, 14, 20, 24, 0, 0, 0, 0),
        new Prop("banner_1", 249, 14, 20, 24, 0, 0, 0, 0),
        new Prop("torch_0", 10, 32, 7, 20, 0, 0, 0, 0),
        new Prop("torch_1", 98, 32, 7, 20, 0, 0, 0, 0),
        new Prop("torch_2", 247, 32, 7, 20, 0, 0, 0, 0),
        new Prop("torch_3", 334, 32, 7, 20, 0, 0, 0, 0),
        new Prop("armour_0", 92, 58, 17, 29, 94, 79, 13, 7),
        new Prop("armour_1", 244, 58, 17, 29, 246, 79, 13, 7),
        new Prop("crown", 219, 68, 14, 13, 220, 75, 12, 6),
        new Prop("bench_0", 35, 104, 36, 17, 36, 111, 34, 10),
        new Prop("bench_1", 281, 104, 36, 17, 282, 111, 34, 10),
        new Prop("side_table_0", 78, 113, 13, 12, 78, 117, 13, 8),
        new Prop("side_table_1", 263, 113, 13, 12, 263, 117, 13, 8),
        new Prop("plant_0", 14, 114, 18, 27, 18, 133, 10, 8),
        new Prop("plant_1", 322, 114, 18, 27, 326, 133, 10, 8),
        new Prop("statue_0", 22, 61, 15, 34, 24, 85, 11, 10),
        new Prop("statue_1", 312, 61, 15, 34, 314, 85, 11, 10)
    };
    private final Rectangle main = bounds(10,52,332,116);
    private final Rectangle threshold = bounds(159,162,34,14);
    private final Rectangle exit = bounds(156,155,40,22);
    private final Rectangle throneApproach = bounds(125,80,102,24);
    private final Rectangle[] columns = { bounds(106,84,17,7), bounds(234,84,17,7) };

    public CastleInterior() {
        Arrays.sort(props, Comparator.comparingDouble(Prop::groundY).reversed());
    }
    public float spawnX() { return X + 176*S - 16; }
    public float spawnY() { return Y + (H-151)*S - 8; }
    private boolean inside(float x,float y) { return main.contains(x,y) || threshold.contains(x,y); }
    public boolean blocked(Rectangle b) {
        if (!inside(b.x,b.y) || !inside(b.x+b.width,b.y) || !inside(b.x,b.y+b.height) || !inside(b.x+b.width,b.y+b.height)) return true;
        for (Rectangle column : columns) if (column.overlaps(b)) return true;
        for (Prop prop : props) if (prop.solid != null && prop.solid.overlaps(b)) return true;
        return false;
    }
    public void render(SpriteBatch batch, SpriteLibrary sprites, Player player) {
        batch.setColor(Color.WHITE);
        batch.draw(room,X,Y,352*S,H*S);
        // wall-mounted props are drawn before the actor, furniture is depth-sorted.
        for (Prop prop : props) if (prop.solid == null) prop.draw(batch);
        boolean playerDrawn = false;
        for (Prop prop : props) {
            if (prop.solid == null) continue;
            if (!playerDrawn && player.getHitbox().y >= prop.groundY()) {
                player.render(batch);
                playerDrawn = true;
            }
            prop.draw(batch);
        }
        if (!playerDrawn) player.render(batch);
    }
    public String prompt(Player player) {
        Rectangle hitbox = player.getHitbox();
        float cx = hitbox.x + hitbox.width/2f, cy = hitbox.y + hitbox.height/2f;
        if (exit.contains(cx,cy)) return "[E] Iesi din castel";
        if (throneApproach.contains(cx,cy)) return "[E] Admira tronul regal";
        return null;
    }
    public void dispose() {
        room.dispose();
        for (Prop prop : props) prop.texture.dispose();
    }
}
