package com.wildwood.graphics;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;

/**
 * Gestioneaza animatia sprite-urilor:
 * 1. Animatie procedurala (idle breathing + walk bounce/tilt + umbra la sol)
 *    pentru sprite-uri statice.
 * 2. Suport pregatit pentru sprite-sheet-uri (Animation&lt;TextureRegion&gt;).
 */
public class SpriteAnimator implements Disposable {
    private final Texture shadowTexture;
    private float stateTime = 0f;

    public SpriteAnimator() {
        this.shadowTexture = createShadowTexture();
    }

    private Texture createShadowTexture() {
        Pixmap pm = new Pixmap(24, 10, Pixmap.Format.RGBA8888);
        pm.setColor(new Color(0f, 0f, 0f, 0.35f));
        pm.fillCircle(12, 5, 5);
        pm.fillRectangle(6, 2, 12, 6);
        Texture tex = new Texture(pm);
        tex.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        pm.dispose();
        return tex;
    }

    public void update(float delta) {
        stateTime += delta;
    }

    /**
     * Deseneaza un sprite cu umbra si animatie procedurala (mers sau repaus).
     */
    public void drawAnimated(
            SpriteBatch batch,
            Texture texture,
            float x,
            float y,
            float width,
            float height,
            boolean moving,
            boolean flipX
    ) {
        drawAnimatedRegion(
                batch,
                new TextureRegion(texture),
                x, y, width, height, moving, flipX
        );
    }

    /**
     * Deseneaza un TextureRegion (cadru din sprite-sheet) cu umbra si animatie procedurala.
     */
    public void drawAnimatedRegion(
            SpriteBatch batch,
            TextureRegion region,
            float x,
            float y,
            float width,
            float height,
            boolean moving,
            boolean flipX
    ) {
        float offsetY;
        float rotation;
        float scaleX = flipX ? -1f : 1f;
        float scaleY = 1f;

        if (moving) {
            float walkCycle = stateTime * 12f;
            offsetY = (float) Math.abs(Math.sin(walkCycle)) * 3.5f;
            rotation = (float) Math.cos(walkCycle) * 4.5f;
            scaleY = 1f + (float) Math.sin(walkCycle * 2f) * 0.03f;
        } else {
            float idleCycle = stateTime * 2.8f;
            offsetY = (float) Math.sin(idleCycle) * 0.8f;
            rotation = 0f;
            scaleY = 1f + (float) Math.sin(idleCycle) * 0.02f;
        }

        float shadowScale = 1f - (offsetY * 0.05f);
        float shadowW = width * 0.72f * shadowScale;
        float shadowH = 6f * shadowScale;
        batch.draw(shadowTexture, x + (width - shadowW) / 2f, y - 1f, shadowW, shadowH);

        batch.draw(
                region,
                x,
                y + offsetY,
                width / 2f,
                0f,
                width,
                height,
                scaleX,
                scaleY,
                rotation
        );
    }

    /**
     * Utilitar pregatit pentru etapele urmatoare cand se adauga sprite-sheet-uri.
     */
    public static Animation<TextureRegion> fromSpriteSheet(
            Texture sheet,
            int cols,
            int rows,
            float frameDuration
    ) {
        TextureRegion[][] tmp = TextureRegion.split(
                sheet,
                sheet.getWidth() / cols,
                sheet.getHeight() / rows
        );
        TextureRegion[] frames = new TextureRegion[cols * rows];
        int idx = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                frames[idx++] = tmp[r][c];
            }
        }
        return new Animation<>(frameDuration, frames);
    }

    @Override
    public void dispose() {
        shadowTexture.dispose();
    }
}
