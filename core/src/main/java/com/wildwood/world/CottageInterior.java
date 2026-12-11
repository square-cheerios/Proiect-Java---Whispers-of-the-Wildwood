package com.wildwood.world;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.wildwood.entities.Player;
import com.wildwood.graphics.SpriteLibrary;
import java.util.ArrayList;
import java.util.Comparator;

/** Interiorul casei vrajitoarei - revenit la varianta cozy placuta, fara televizor. */
public class CottageInterior {
    private static final float S = 1.3f, X = 131f, Y = 28f, H = 176f;
    private final Texture room = load("cottage_room");
    private static Texture load(String name) {
        Texture t = new Texture(Gdx.files.internal("retro/" + name + ".png"));
        t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        return t;
    }
    private static Rectangle bounds(float x, float y, float w, float h) {
        return new Rectangle(X+x*S, Y+(H-y-h)*S, w*S, h*S);
    }
    private static final class Prop {
        final Texture texture;
        final Rectangle art, solid;
        Prop(String name,int x,int y,int w,int h,int fx,int fy,int fw,int fh) {
            texture=load(name); art=bounds(x,y,w,h); solid=bounds(fx,fy,fw,fh);
        }
        void draw(SpriteBatch b) { b.draw(texture,art.x,art.y,art.width,art.height); }
    }
    private final Prop[] props = {
        new Prop("fireplace", 145, 5, 32, 55, 146, 43, 30, 17),
        new Prop("table", 70, 53, 43, 31, 71, 68, 41, 15),
        new Prop("chair", 54, 54, 15, 22, 55, 68, 13, 8),
        new Prop("bed", 151, 115, 29, 39, 152, 121, 27, 32),
        new Prop("plant", 12, 130, 16, 26, 13, 146, 14, 9),
        new Prop("shelf", 118, 42, 22, 32, 119, 61, 20, 12),
        new Prop("cauldron", 18, 83, 17, 22, 18, 96, 17, 9)
    };
    private final Rectangle main = bounds(8,41,176,112);
    private final Rectangle door = bounds(39,146,26,23);
    public float spawnX() { return X+52*S-16; }
    public float spawnY() { return Y+(H-145)*S-2; }
    public boolean blocked(Rectangle b) {
        if (!inside(b.x,b.y) || !inside(b.x+b.width,b.y) || !inside(b.x,b.y+b.height) || !inside(b.x+b.width,b.y+b.height)) return true;
        for (Prop p : props) if (p.solid.overlaps(b)) return true;
        return false;
    }
    private boolean inside(float x,float y) { return main.contains(x,y)||door.contains(x,y); }
    public void render(SpriteBatch b, SpriteLibrary s, Player p) {
        b.setColor(Color.WHITE);
        b.draw(room,X,Y,192*S,H*S);

        // Acoperim doar zona "televizorului" si o inlocuim cu un dulap / raft rustic,
        // pastrand exact atmosfera versiunii vechi pe care userul a placut-o.
        b.setColor(new Color(0xdfd1b9ff));
        b.draw(s.get("pixel"), X + 12f*S, Y + 96f*S, 28f*S, 36f*S);
        b.setColor(new Color(0x9f6e47ff));
        b.draw(s.get("pixel"), X + 14f*S, Y + 98f*S, 24f*S, 32f*S);
        b.setColor(new Color(0xc28a58ff));
        b.draw(s.get("pixel"), X + 16f*S, Y + 100f*S, 20f*S, 28f*S);
        b.setColor(new Color(0x8c5d3cff));
        b.draw(s.get("pixel"), X + 16f*S, Y + 110f*S, 20f*S, 2f*S);
        b.draw(s.get("pixel"), X + 16f*S, Y + 120f*S, 20f*S, 2f*S);
        b.setColor(Color.WHITE);
        b.draw(s.get("shelf"), X + 16f*S, Y + 99f*S, 20f*S, 28f*S);

        ArrayList<Prop> sorted=new ArrayList<>();
        for(Prop prop:props) sorted.add(prop);
        sorted.sort(Comparator.comparingDouble((Prop prop)->prop.solid.y).reversed());
        boolean drawn=false;
        for(Prop prop:sorted){
            if(!drawn && p.getHitbox().y>=prop.solid.y){ p.render(b); drawn=true; }
            prop.draw(b);
        }
        if(!drawn) p.render(b);
    }
    public String prompt(Player p) {
        float x=p.getHitbox().x+p.getHitbox().width/2, y=p.getHitbox().y+p.getHitbox().height/2;
        if (bounds(32,140,40,30).contains(x,y)) return "[E] Iesi din casa";
        if (bounds(135,108,49,45).contains(x,y)) return "[E] Dormi pana dimineata";
        if (bounds(8,76,45,38).contains(x,y)) return "[E] Foloseste cazanul";
        return null;
    }
    public void dispose(){room.dispose(); for(Prop p:props)p.texture.dispose();}
}
