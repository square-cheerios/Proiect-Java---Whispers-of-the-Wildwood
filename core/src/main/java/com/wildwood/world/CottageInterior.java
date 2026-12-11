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

/** Witch cottage: original sprite artwork, rustic alchemy corner and working interactions. */
public class CottageInterior {
    private static final float S=1.25f, X=96f, Y=30f, W=256f, H=176f;
    private final Texture room=load("room");
    private final Rectangle main=bounds(10,48,236,107);
    private final Rectangle threshold=bounds(49,149,32,22);
    private final Rectangle exit=bounds(45,151,40,22);
    private static Texture load(String name) {
        Texture t=new Texture(Gdx.files.internal("witch_cottage/"+name+".png"));
        t.setFilter(Texture.TextureFilter.Nearest,Texture.TextureFilter.Nearest);
        return t;
    }
    private static Rectangle bounds(float x,float y,float w,float h) {
        return new Rectangle(X+x*S,Y+(H-y-h)*S,w*S,h*S);
    }
    private static final class Prop {
        final Texture texture; final Rectangle art, solid;
        Prop(String n,int x,int y,int w,int h,int fx,int fy,int fw,int fh) {
            texture=load(n); art=bounds(x,y,w,h); solid=bounds(fx,fy,fw,fh);
        }
        void draw(SpriteBatch b) { b.draw(texture,art.x,art.y,art.width,art.height); }
    }
    private final Prop[] props={
        new Prop("alchemy_table", 18, 43, 58, 37, 20, 62, 54, 16),
        new Prop("books", 93, 41, 32, 32, 94, 63, 30, 9),
        new Prop("ingredients", 151, 42, 29, 30, 152, 62, 27, 9),
        new Prop("fireplace", 202, 13, 33, 48, 205, 52, 27, 9),
        new Prop("cauldron", 28, 92, 29, 26, 30, 104, 25, 12),
        new Prop("herb_plant", 12, 130, 15, 24, 13, 145, 13, 8),
        new Prop("chest", 109, 123, 27, 28, 110, 141, 25, 9),
        new Prop("bed", 210, 111, 24, 38, 212, 121, 20, 27),
        new Prop("nightstand", 184, 121, 19, 26, 185, 138, 17, 9),
        new Prop("chair", 161, 93, 23, 29, 162, 112, 21, 9),
        new Prop("tea_table", 198, 75, 27, 27, 199, 92, 25, 9),
        new Prop("plant", 239, 130, 13, 23, 240, 145, 11, 8)
    };
    private final Rectangle bed=bounds(212,121,20,27);
    private final Rectangle cauldron=bounds(30,104,25,12);
    public CottageInterior() { Arrays.sort(props,Comparator.comparingDouble((Prop p)->p.solid.y).reversed()); }
    public float spawnX() { return X+65*S-16f; }
    public float spawnY() { return Y+(H-144)*S-8f; }
    private boolean inside(float x,float y) { return main.contains(x,y)||threshold.contains(x,y); }
    public boolean blocked(Rectangle b) {
        if (!inside(b.x,b.y)||!inside(b.x+b.width,b.y)||!inside(b.x,b.y+b.height)||!inside(b.x+b.width,b.y+b.height)) return true;
        for (Prop p:props) if (p.solid.overlaps(b)) return true;
        return false;
    }
    public void render(SpriteBatch b,SpriteLibrary s,Player p) {
        b.setColor(Color.WHITE); b.draw(room,X,Y,W*S,H*S);
        boolean drawn=false;
        for (Prop prop:props) {
            if (!drawn && p.getHitbox().y>=prop.solid.y) { p.render(b); drawn=true; }
            prop.draw(b);
        }
        if (!drawn) p.render(b);
    }
    private static float distanceTo(Rectangle r,float x,float y) {
        float dx=Math.max(0f,Math.max(r.x-x,x-r.x-r.width));
        float dy=Math.max(0f,Math.max(r.y-y,y-r.y-r.height));
        return (float)Math.sqrt(dx*dx+dy*dy);
    }
    public String prompt(Player p) {
        Rectangle b=p.getHitbox(); float x=b.x+b.width/2f,y=b.y+b.height/2f;
        if (exit.contains(x,y)) return "[E] Iesi din casa";
        if (distanceTo(bed,x,y)<=17f) return "[E] Dormi pana dimineata";
        if (distanceTo(cauldron,x,y)<=17f) return "[E] Foloseste cazanul";
        return null;
    }
    public void dispose() { room.dispose(); for (Prop p:props) p.texture.dispose(); }
}
