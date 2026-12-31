package de.pvpfenster;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Das Fenster. Text wird mit der Minecraft-Schrift gezeichnet. */
public class FensterScreen extends Screen {
    private static final int B = 280, H = 220;
    private static final String[] TABS = {"Totem", "Boden", "Item Model", "Design"};
    private static int tab = 0, farbZiel = 0, seite = 0;
    private static String gewaehlt = null;

    private record Feld(int x, int y, int w, int h, Consumer<Double> aktion, boolean ziehen) {}
    private final List<Feld> felder = new ArrayList<>();
    private Feld aktiv;
    private boolean verschieben;
    private double griffX, griffY;
    private GuiGraphics g;
    private int zeileY;
    private final Config c = Config.INSTANCE;

    public FensterScreen() { super(Component.literal("MozoMo PvP Mod")); }

    private static int argb(int[] f) { return f[3] << 24 | f[0] << 16 | f[1] << 8 | f[2]; }

    private void text(String s, int x, int y) { g.drawString(font, s, x, y, argb(c.text), true); }

    private void knopf(String s, int x, int y, int w, boolean an, Runnable r) {
        g.fill(x, y, x + w, y + 14, an ? argb(c.akzent) : 0x60000000);
        text(s, x + (w - font.width(s)) / 2, y + 3);
        felder.add(new Feld(x, y, w, 14, f -> r.run(), false));
    }

    private void schalter(String s, boolean an, Runnable r) {
        text(s, c.fensterX + 10, zeileY + 3);
        knopf(an ? "AN" : "AUS", c.fensterX + B - 60, zeileY, 50, an, r);
        zeileY += 17;
    }

    private void regler(String s, float wert, float min, float max, Consumer<Float> setzen) {
        int x = c.fensterX + 130, w = B - 140;
        String zahl = max > 50 ? String.valueOf(Math.round(wert)) : String.format("%.2f", wert);
        text(s + ": " + zahl, c.fensterX + 10, zeileY + 3);
        g.fill(x, zeileY + 5, x + w, zeileY + 9, 0x80000000);
        int pos = x + (int) ((Math.clamp(wert, min, max) - min) / (max - min) * (w - 4));
        g.fill(pos, zeileY, pos + 4, zeileY + 14, argb(c.akzent));
        felder.add(new Feld(x, zeileY, w, 14, f -> setzen.accept(min + (max - min) * f.floatValue()), true));
        zeileY += 17;
    }

    @Override
    public void renderBackground(GuiGraphics gg, int mx, int my, float delta) {
        // kein Blur, damit die Transparenz sichtbar ist
    }

    @Override
    public void render(GuiGraphics gg, int mx, int my, float delta) {
        g = gg;
        felder.clear();
        int x = c.fensterX, y = c.fensterY;
        g.fill(x, y, x + B, y + H, argb(c.fenster));
        g.fill(x, y, x + B, y + 16, argb(c.akzent));
        text("MozoMo PvP Mod", x + 6, y + 4);
        for (int i = 0; i < TABS.length; i++) {
            int n = i;
            knopf(TABS[i], x + 4 + i * 69, y + 20, 65, tab == i, () -> tab = n);
        }
        zeileY = y + 40;
        switch (tab) {
            case 0 -> totem();
            case 1 -> boden();
            case 2 -> itemModel();
            default -> design();
        }
    }

    private void totem() {
        schalter("Totem-Pop ausblenden", c.totemAus, () -> c.totemAus = !c.totemAus);
        regler("Groesse", c.totemGroesse, 0.1f, 2f, v -> c.totemGroesse = v);
        regler("Links/Rechts", c.totemX, -3f, 3f, v -> c.totemX = v);
        regler("Unten/Oben", c.totemY, -3f, 3f, v -> c.totemY = v);
        regler("Drehung (Grad)", c.totemDrehung, -180f, 180f, v -> c.totemDrehung = v);
        schalter("Partikel ausblenden", c.partikelAus, () -> c.partikelAus = !c.partikelAus);
        schalter("Eigene Partikelfarbe", c.partikelFarbe, () -> c.partikelFarbe = !c.partikelFarbe);
        regler("Rot", c.pR, 0, 255, v -> c.pR = Math.round(v));
        regler("Gruen", c.pG, 0, 255, v -> c.pG = Math.round(v));
        regler("Blau", c.pB, 0, 255, v -> c.pB = Math.round(v));
    }

    private void boden() {
        String[] namen = {"Normal (Vanilla)", "Schaut zu dir", "Flach auf dem Boden"};
        for (int i = 0; i < 3; i++) {
            int n = i;
            knopf(namen[i], c.fensterX + 10, zeileY, B - 20, c.bodenModus == i, () -> c.bodenModus = n);
            zeileY += 18;
        }
        zeileY += 8;
        schalter("Small Items (alle klein)", c.smallItems, () -> c.smallItems = !c.smallItems);
    }

    private void itemModel() {
        knopf("Item aus der Hand hinzufuegen", c.fensterX + 10, zeileY, B - 20, false, () -> {
            if (minecraft.player == null) return;
            ItemStack stack = minecraft.player.getMainHandItem();
            if (stack.isEmpty()) return;
            gewaehlt = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
            c.itemGroessen.putIfAbsent(gewaehlt, 1f);
        });
        zeileY += 18;
        List<String> ids = new ArrayList<>(c.itemGroessen.keySet());
        if (ids.isEmpty()) {
            text("Nimm ein Item in die Hand und klick oben.", c.fensterX + 10, zeileY + 4);
            return;
        }
        int seiten = (ids.size() + 4) / 5;
        seite = Math.min(seite, seiten - 1);
        for (String id : ids.subList(seite * 5, Math.min(ids.size(), seite * 5 + 5))) {
            String kurz = id.replace("minecraft:", "");
            knopf(kurz, c.fensterX + 10, zeileY, B - 20, id.equals(gewaehlt), () -> gewaehlt = id);
            zeileY += 16;
        }
        if (seiten > 1) {
            knopf("Seite " + (seite + 1) + "/" + seiten, c.fensterX + 10, zeileY, 80, false,
                    () -> seite = (seite + 1) % seiten);
        }
        zeileY += 18;
        if (gewaehlt != null && c.itemGroessen.containsKey(gewaehlt)) {
            String id = gewaehlt;
            regler("Groesse", c.itemGroessen.get(id), 0.1f, 3f, v -> c.itemGroessen.put(id, v));
            knopf("Entfernen", c.fensterX + 10, zeileY, 80, false, () -> c.itemGroessen.remove(id));
        }
    }

    private void design() {
        String[] ziele = {"Fenster", "Akzent", "Schrift"};
        for (int i = 0; i < 3; i++) {
            int n = i;
            knopf(ziele[i], c.fensterX + 10 + i * 88, zeileY, 84, farbZiel == i, () -> farbZiel = n);
        }
        zeileY += 20;
        int[] f = farbZiel == 0 ? c.fenster : farbZiel == 1 ? c.akzent : c.text;
        String[] kanal = {"Rot", "Gruen", "Blau", "Deckkraft"};
        for (int i = 0; i < 4; i++) {
            int n = i;
            // Schrift bleibt immer mindestens leicht sichtbar
            int min = (i == 3 && farbZiel == 2) ? 60 : 0;
            regler(kanal[i], f[i], min, 255, v -> f[n] = Math.round(v));
        }
        int[][] farben = {{220, 50, 50}, {240, 140, 30}, {240, 220, 50}, {60, 200, 80}, {50, 200, 220},
                {60, 110, 255}, {160, 70, 230}, {240, 100, 180}, {255, 255, 255}, {128, 128, 128}, {0, 0, 0}};
        for (int i = 0; i < farben.length; i++) {
            int[] p = farben[i];
            int x = c.fensterX + 10 + i * 24;
            g.fill(x, zeileY, x + 20, zeileY + 14, 0xFF000000 | p[0] << 16 | p[1] << 8 | p[2]);
            felder.add(new Feld(x, zeileY, 20, 14, v -> System.arraycopy(p, 0, f, 0, 3), false));
        }
        zeileY += 18;
        knopf("Transparent", c.fensterX + 10, zeileY, 100, false, () -> c.fenster[3] = 60);
    }

    private void anwenden(Feld f, double mx) {
        f.aktion().accept(Math.clamp((mx - f.x()) / f.w(), 0.0, 1.0));
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean doppelt) {
        if (e.button() != 0) return false;
        for (Feld f : List.copyOf(felder)) {
            if (e.x() >= f.x() && e.x() < f.x() + f.w() && e.y() >= f.y() && e.y() < f.y() + f.h()) {
                if (f.ziehen()) aktiv = f;
                anwenden(f, e.x());
                return true;
            }
        }
        if (e.x() >= c.fensterX && e.x() < c.fensterX + B && e.y() >= c.fensterY && e.y() < c.fensterY + 16) {
            verschieben = true;
            griffX = e.x() - c.fensterX;
            griffY = e.y() - c.fensterY;
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
        if (aktiv != null) anwenden(aktiv, e.x());
        if (verschieben) {
            c.fensterX = (int) Math.clamp(e.x() - griffX, 0, Math.max(0, width - B));
            c.fensterY = (int) Math.clamp(e.y() - griffY, 0, Math.max(0, height - H));
        }
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent e) {
        aktiv = null;
        verschieben = false;
        return true;
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void removed() { Config.speichern(); }
}
