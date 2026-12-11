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

/** Four individual village homes, built from inspected Super Retro World sprites. */
public class VillageHouseInterior {
    private static final float S = 1.25f, X = 76f, Y = 30f, H = 176f, W = 288f;
    private final Texture room;
    private final Prop[] props;
    private final Rectangle main = bounds(10,48,268,107);
    private final Rectangle threshold = bounds(126,149,36,22);
    private final Rectangle exit = bounds(122,151,44,22);
    private final Rectangle bed;

    private static Texture load(String name) {
        Texture t = new Texture(Gdx.files.internal("village_interiors/" + name + ".png"));
        t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        return t;
    }
    private static Rectangle bounds(float x, float y, float w, float h) {
        return new Rectangle(X+x*S, Y+(H-y-h)*S, w*S, h*S);
    }
    private static final class Prop {
        final Texture texture;
        final Rectangle art, solid;
        final boolean bed;
        Prop(String name,int x,int y,int w,int h,int fx,int fy,int fw,int fh,boolean bed) {
            texture=load(name); art=bounds(x,y,w,h); solid=bounds(fx,fy,fw,fh); this.bed=bed;
        }
        void draw(SpriteBatch batch) { batch.draw(texture,art.x,art.y,art.width,art.height); }
        float groundY() { return solid.y; }
    }
    public VillageHouseInterior(int variant) {
        int v = Math.floorMod(variant, 4);
        room = load("room_" + v);
        switch(v) {
            case 0:
                props = new Prop[] {
                    new Prop("house_0_0", 31, 13, 33, 48, 34, 52, 27, 9, false),
                    new Prop("house_0_1", 13, 39, 16, 28, 14, 57, 14, 9, false),
                    new Prop("house_0_2", 68, 40, 15, 23, 69, 53, 13, 9, false),
                    new Prop("house_0_3", 140, 43, 30, 30, 141, 63, 28, 9, false),
                    new Prop("house_0_4", 213, 50, 24, 38, 215, 60, 20, 27, true),
                    new Prop("house_0_5", 244, 49, 19, 26, 245, 65, 17, 9, false),
                    new Prop("house_0_7", 24, 103, 23, 29, 25, 122, 21, 9, false),
                    new Prop("house_0_8", 107, 103, 23, 29, 108, 122, 21, 9, false),
                    new Prop("house_0_9", 62, 100, 30, 30, 63, 120, 28, 9, false),
                    new Prop("house_0_11", 219, 118, 32, 31, 220, 139, 30, 9, false),
                    new Prop("house_0_12", 16, 132, 15, 24, 17, 146, 13, 9, false),
                    new Prop("house_0_13", 258, 132, 11, 16, 259, 138, 9, 9, false)
                };
                break;
            case 1:
                props = new Prop[] {
                    new Prop("house_1_0", 17, 12, 33, 48, 20, 51, 27, 9, false),
                    new Prop("house_1_1", 63, 40, 30, 30, 64, 60, 28, 9, false),
                    new Prop("house_1_2", 116, 33, 37, 32, 117, 55, 35, 9, false),
                    new Prop("house_1_4", 180, 39, 29, 30, 181, 59, 27, 9, false),
                    new Prop("house_1_5", 237, 50, 24, 38, 239, 60, 20, 27, true),
                    new Prop("house_1_6", 120, 90, 52, 34, 122, 103, 48, 19, false),
                    new Prop("house_1_7", 99, 91, 16, 20, 100, 101, 14, 9, false),
                    new Prop("house_1_8", 99, 115, 16, 20, 100, 125, 14, 9, false),
                    new Prop("house_1_9", 176, 91, 16, 20, 177, 101, 14, 9, false),
                    new Prop("house_1_10", 176, 115, 16, 20, 177, 125, 14, 9, false),
                    new Prop("house_1_13", 20, 107, 39, 17, 21, 114, 37, 9, false),
                    new Prop("house_1_14", 16, 131, 15, 24, 17, 145, 13, 9, false),
                    new Prop("house_1_15", 239, 117, 30, 29, 240, 136, 28, 9, false),
                    new Prop("house_1_16", 224, 135, 10, 15, 225, 140, 8, 9, false)
                };
                break;
            case 2:
                props = new Prop[] {
                    new Prop("house_2_0", 25, 54, 24, 38, 27, 64, 20, 27, true),
                    new Prop("house_2_1", 59, 48, 26, 28, 60, 66, 24, 9, false),
                    new Prop("house_2_2", 117, 40, 32, 32, 118, 62, 30, 9, false),
                    new Prop("house_2_3", 153, 40, 32, 32, 154, 62, 30, 9, false),
                    new Prop("house_2_4", 233, 13, 33, 48, 236, 52, 27, 9, false),
                    new Prop("house_2_5", 209, 44, 15, 23, 210, 57, 13, 9, false),
                    new Prop("house_2_6", 158, 97, 23, 29, 159, 116, 21, 9, false),
                    new Prop("house_2_7", 196, 101, 28, 25, 197, 116, 26, 9, false),
                    new Prop("house_2_8", 237, 97, 23, 29, 238, 116, 21, 9, false),
                    new Prop("house_2_10", 18, 118, 30, 29, 19, 137, 28, 9, false),
                    new Prop("house_2_11", 53, 131, 15, 24, 54, 145, 13, 9, false),
                    new Prop("house_2_12", 84, 126, 30, 28, 85, 144, 28, 9, false),
                    new Prop("house_2_14", 260, 133, 14, 22, 261, 145, 12, 9, false)
                };
                break;
            case 3:
                props = new Prop[] {
                    new Prop("house_3_0", 18, 40, 32, 31, 19, 61, 30, 9, false),
                    new Prop("house_3_1", 57, 40, 29, 30, 58, 60, 27, 9, false),
                    new Prop("house_3_2", 125, 13, 33, 48, 128, 52, 27, 9, false),
                    new Prop("house_3_3", 219, 40, 29, 30, 220, 60, 27, 9, false),
                    new Prop("house_3_4", 254, 42, 15, 24, 255, 56, 13, 9, false),
                    new Prop("house_3_5", 27, 89, 51, 34, 29, 104, 47, 18, false),
                    new Prop("house_3_8", 84, 96, 16, 20, 85, 106, 14, 9, false),
                    new Prop("house_3_9", 23, 137, 38, 16, 24, 143, 36, 9, false),
                    new Prop("house_3_10", 77, 131, 15, 24, 78, 145, 13, 9, false),
                    new Prop("house_3_11", 184, 77, 30, 27, 185, 94, 28, 9, false),
                    new Prop("house_3_12", 165, 81, 16, 20, 166, 91, 14, 9, false),
                    new Prop("house_3_14", 229, 112, 24, 38, 231, 122, 20, 27, true),
                    new Prop("house_3_15", 199, 129, 21, 25, 200, 144, 19, 9, false)
                };
                break;
            default: throw new IllegalStateException("Invalid house variant");
        }
        Rectangle found = null;
        for (Prop p : props) if (p.bed) found = p.solid;
        bed = found;
        Arrays.sort(props, Comparator.comparingDouble(Prop::groundY).reversed());
    }
    public float spawnX() { return X + 144*S - 16f; }
    public float spawnY() { return Y + (H-144)*S - 8f; }
    private boolean inside(float x,float y) { return main.contains(x,y) || threshold.contains(x,y); }
    public boolean blocked(Rectangle b) {
        if (!inside(b.x,b.y) || !inside(b.x+b.width,b.y) || !inside(b.x,b.y+b.height) || !inside(b.x+b.width,b.y+b.height)) return true;
        for (Prop p : props) if (p.solid.overlaps(b)) return true;
        return false;
    }
    public void render(SpriteBatch batch, SpriteLibrary sprites, Player player) {
        batch.setColor(Color.WHITE);
        batch.draw(room,X,Y,W*S,H*S);
        boolean drawn = false;
        for (Prop p : props) {
            if (!drawn && player.getHitbox().y >= p.groundY()) { player.render(batch); drawn=true; }
            p.draw(batch);
        }
        if (!drawn) player.render(batch);
    }
    private static float distanceTo(Rectangle r, float x, float y) {
        float dx = Math.max(0f, Math.max(r.x-x, x-(r.x+r.width)));
        float dy = Math.max(0f, Math.max(r.y-y, y-(r.y+r.height)));
        return (float)Math.sqrt(dx*dx+dy*dy);
    }
    public String prompt(Player player) {
        Rectangle b = player.getHitbox();
        float cx=b.x+b.width/2f, cy=b.y+b.height/2f;
        if (exit.contains(cx,cy)) return "[E] Iesi din casa";
        if (bed != null && distanceTo(bed,cx,cy) <= 17f) return "[E] Dormi pana dimineata";
        return null;
    }
    public void dispose() {
        room.dispose();
        for (Prop p : props) p.texture.dispose();
    }
}
