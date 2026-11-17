package ru.mipt.bit.platformer.graphics;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.tiles.StaticTiledMapTile;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.FitViewport;

import ru.mipt.bit.platformer.model.GameObject;
import ru.mipt.bit.platformer.model.LevelObserver;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;
import java.util.function.Function;

import static com.badlogic.gdx.graphics.GL20.GL_COLOR_BUFFER_BIT;

/**
 * Graphics adapter. Receives events from LevelObserver and draws the level with libGDX.
 */
public class LevelGraphics implements Disposable, LevelObserver {

    private static final int TILE_SIZE = 128;
    private static final String GRASS_LIGHT = "images/tileGrass1.png";
    private static final String GRASS_DARK = "images/tileGrass2.png";

    private final Batch batch;
    private final TiledMap tiledMap;
    private final OrthogonalTiledMapRenderer tiledMapRenderer;
    private final TiledMapTileLayer groundLayer;
    private final OrthographicCamera camera = new OrthographicCamera();
    private final FitViewport viewport;
    private final Map<GameObject, Renderable> renderables = new LinkedHashMap<>();
    private final Map<Class<?>, Function<GameObject, Renderable>> graphicsFactories = new LinkedHashMap<>();

    public LevelGraphics(int widthInTiles, int heightInTiles) {
        batch = new SpriteBatch();
        groundLayer = new TiledMapTileLayer(widthInTiles, heightInTiles, TILE_SIZE, TILE_SIZE);
        tiledMap = createGroundMap(groundLayer);
        tiledMapRenderer = new OrthogonalTiledMapRenderer(tiledMap, batch);
        viewport = new FitViewport((float) widthInTiles * TILE_SIZE, (float) heightInTiles * TILE_SIZE, camera);
        resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    private static TiledMap createGroundMap(TiledMapTileLayer layer) {
        Texture lightGrass = new Texture(GRASS_LIGHT);
        Texture darkGrass = new Texture(GRASS_DARK);
        StaticTiledMapTile lightTile = new StaticTiledMapTile(new TextureRegion(lightGrass));
        StaticTiledMapTile darkTile = new StaticTiledMapTile(new TextureRegion(darkGrass));
        Random pattern = new Random(0);
        for (int x = 0; x < layer.getWidth(); x++) {
            for (int y = 0; y < layer.getHeight(); y++) {
                layer.setCell(x, y, new TiledMapTileLayer.Cell().setTile(pattern.nextBoolean() ? lightTile : darkTile));
            }
        }
        TiledMap map = new TiledMap();
        map.getLayers().add(layer);
        map.setOwnedResources(Array.with(lightGrass, darkGrass));
        return map;
    }

    public <T extends GameObject> LevelGraphics register(Class<T> type, Function<T, Renderable> factory) {
        graphicsFactories.put(type, object -> factory.apply(type.cast(object)));
        return this;
    }

    @Override
    public void onObjectAdded(GameObject object) {
        renderables.put(object, createRenderable(object));
    }

    @Override
    public void onObjectRemoved(GameObject object) {
        Renderable renderable = renderables.remove(object);
        if (renderable != null) {
            renderable.dispose();
        }
    }

    public TiledMapTileLayer getGroundLayer() {
        return groundLayer;
    }

    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    public void render() {
        clearScreen();

        viewport.apply();
        tiledMapRenderer.setView(camera);
        tiledMapRenderer.render();

        batch.begin();
        for (Renderable renderable : renderables.values()) {
            renderable.render(batch);
        }
        batch.end();
    }

    private Renderable createRenderable(GameObject object) {
        Function<GameObject, Renderable> factory = graphicsFactories.get(object.getClass());
        if (factory == null) {
            throw new IllegalStateException("No graphics registered for " + object.getClass().getName());
        }
        return factory.apply(object);
    }

    private void clearScreen() {
        Gdx.gl.glClearColor(0f, 0f, 0.2f, 1f);
        Gdx.gl.glClear(GL_COLOR_BUFFER_BIT);
    }

    @Override
    public void dispose() {
        for (Renderable renderable : renderables.values()) {
            renderable.dispose();
        }
        renderables.clear();
        tiledMap.dispose();
        batch.dispose();
    }
}
